<template>
  <div class="device-list-container">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Monitor /></el-icon>
        设备列表
      </h2>
    </div>

    <el-card class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="设备名称">
          <el-input v-model="searchForm.deviceName" placeholder="请输入设备名称" clearable />
        </el-form-item>
        <el-form-item label="设备状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="离线" :value="0" />
            <el-option label="在线" :value="1" />
            <el-option label="禁用" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备分组">
          <el-tree-select v-model="searchForm.groupId" :data="groupTree" placeholder="请选择分组" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="data-table">
      <div class="toolbar">
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          新增设备
        </el-button>
        <el-button type="danger" @click="handleBatchDelete" :disabled="selectedRows.length === 0">
          <el-icon><Delete /></el-icon>
          批量删除
        </el-button>
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="deviceName" label="设备名称" width="150" />
        <el-table-column prop="deviceSn" label="设备序列号" width="180" />
        <el-table-column prop="deviceType" label="设备类型" width="120" />
        <el-table-column prop="protocolType" label="协议类型" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="groupName" label="所属分组" width="120" />
        <el-table-column prop="lastActiveTime" label="最后活跃" width="180" />
        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <DeviceForm
      v-model:visible="formVisible"
      :data="currentDevice"
      :group-tree="groupTree"
      @success="handleFormSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import DeviceForm from './components/DeviceForm.vue'
import { listDevices, deleteDevice, batchDeleteDevices, listDeviceGroups, exportDevices } from '@/api/device'

const router = useRouter()

const loading = ref(false)
const formVisible = ref(false)
const currentDevice = ref(null)
const selectedRows = ref([])

const searchForm = reactive({
  deviceName: '',
  status: null,
  groupId: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const groupTree = ref([])

const tableData = ref([
  { id: 1, deviceName: '空压机A1', deviceSn: 'AIR-2024-001', deviceType: '空压机', protocolType: 'MQTT', status: 1, groupName: '生产车间A区', lastActiveTime: '2024-01-15 14:30:25' },
  { id: 2, deviceName: '注塑机B3', deviceSn: 'INJ-2024-003', deviceType: '注塑机', protocolType: 'Modbus', status: 1, groupName: '生产车间B区', lastActiveTime: '2024-01-15 14:25:10' },
  { id: 3, deviceName: '传送带C2', deviceSn: 'CON-2024-002', deviceType: '传送带', protocolType: 'HTTP', status: 0, groupName: '物流仓储区', lastActiveTime: '2024-01-15 14:20:05' },
  { id: 4, deviceName: '烘干机D1', deviceSn: 'DRY-2024-001', deviceType: '烘干机', protocolType: 'OPCUA', status: 2, groupName: '生产车间C区', lastActiveTime: '2024-01-15 14:15:30' },
  { id: 5, deviceName: '包装机E2', deviceSn: 'PKG-2024-002', deviceType: '包装机', protocolType: 'MQTT', status: 1, groupName: '包装车间', lastActiveTime: '2024-01-15 14:10:15' },
  { id: 6, deviceName: 'CNC机床F1', deviceSn: 'CNC-2024-001', deviceType: 'CNC机床', protocolType: 'OPCUA', status: 1, groupName: '精密加工区', lastActiveTime: '2024-01-15 14:05:00' },
  { id: 7, deviceName: '焊接机器人G1', deviceSn: 'ROB-2024-001', deviceType: '机器人', protocolType: 'MQTT', status: 0, groupName: '焊接车间', lastActiveTime: '2024-01-15 13:55:20' },
  { id: 8, deviceName: '温度传感器H1', deviceSn: 'SEN-2024-001', deviceType: '传感器', protocolType: 'CoAP', status: 1, groupName: '生产车间A区', lastActiveTime: '2024-01-15 13:50:15' }
])

const getStatusType = (status) => {
  const typeMap = { 0: 'danger', 1: 'success', 2: 'info' }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = { 0: '离线', 1: '在线', 2: '禁用' }
  return textMap[status] || '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    console.log('加载设备列表，参数：', params)
    pagination.total = tableData.value.length
  } catch (error) {
    ElMessage.error('加载设备列表失败')
  } finally {
    loading.value = false
  }
}

const loadGroups = async () => {
  try {
    groupTree.value = [
      { id: 1, groupName: '生产车间A区', children: [
        { id: 11, groupName: '空压机组' },
        { id: 12, groupName: '干燥机组' }
      ]},
      { id: 2, groupName: '生产车间B区', children: [
        { id: 21, groupName: '注塑机组' }
      ]},
      { id: 3, groupName: '生产车间C区', children: [] },
      { id: 4, groupName: '物流仓储区', children: [
        { id: 41, groupName: '传送设备组' }
      ]},
      { id: 5, groupName: '包装车间', children: [] },
      { id: 6, groupName: '精密加工区', children: [] },
      { id: 7, groupName: '焊接车间', children: [] }
    ]
  } catch (error) {
    console.error('加载分组失败', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.deviceName = ''
  searchForm.status = null
  searchForm.groupId = null
  pagination.pageNum = 1
  loadData()
  ElMessage.info('已重置搜索条件')
}

const handleCreate = () => {
  currentDevice.value = null
  formVisible.value = true
}

const handleEdit = (row) => {
  currentDevice.value = { ...row }
  formVisible.value = true
}

const handleDetail = (row) => {
  router.push(`/device/detail/${row.id}`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除设备"${row.deviceName}"吗？删除后将无法恢复。`,
      '删除确认',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 用户取消操作
  }
}

const handleBatchDelete = async () => {
  const names = selectedRows.value.map(r => r.deviceName).join('、')
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedRows.value.length} 个设备吗？删除后将无法恢复。`,
      '批量删除确认',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    ElMessage.success('批量删除成功')
    loadData()
  } catch {
    // 用户取消操作
  }
}

const handleExport = () => {
  ElMessage.info('正在导出设备数据...')
}

const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadData()
}

const handlePageChange = (page) => {
  pagination.pageNum = page
  loadData()
}

const handleFormSuccess = () => {
  loadData()
}

onMounted(() => {
  loadData()
  loadGroups()
})
</script>

<style lang="scss" scoped>
.device-list-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;

  .page-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 20px;
    font-weight: bold;
    color: #333;
    margin: 0;
  }
}

.search-bar {
  margin-bottom: 20px;
}

.data-table {
  .toolbar {
    margin-bottom: 20px;
    display: flex;
    gap: 10px;
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
