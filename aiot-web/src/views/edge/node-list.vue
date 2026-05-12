<template>
  <div class="edge-node-list">
    <div class="page-header">
      <h2>边缘节点管理</h2>
      <el-button type="primary" @click="showAddModal = true">
        <el-icon><Plus /></el-icon> 添加节点
      </el-button>
    </div>

    <el-card class="search-card">
      <el-form :inline="true" class="search-form">
        <el-form-item label="节点名称">
          <el-input v-model="searchForm.nodeName" placeholder="请输入节点名称" style="width: 200px" />
        </el-form-item>
        <el-form-item label="节点状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" style="width: 150px">
            <el-option label="全部" value="" />
            <el-option label="在线" value="ONLINE" />
            <el-option label="离线" value="OFFLINE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadNodes">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="stats-card">
      <div class="stats-grid">
        <div class="stat-item">
          <div class="stat-icon online">
            <el-icon><Signal /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.onlineCount }}</div>
            <div class="stat-label">在线节点</div>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon offline">
            <el-icon><Disconnect /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.offlineCount }}</div>
            <div class="stat-label">离线节点</div>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon sync">
            <el-icon><Refresh /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.syncPending }}</div>
            <div class="stat-label">待同步</div>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon total">
            <el-icon><Server /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalCount }}</div>
            <div class="stat-label">总节点数</div>
          </div>
        </div>
      </div>
    </el-card>

    <el-card>
      <el-table :data="nodeList" border stripe>
        <el-table-column prop="nodeName" label="节点名称" />
        <el-table-column prop="nodeCode" label="节点编码" />
        <el-table-column prop="nodeType" label="节点类型" />
        <el-table-column prop="ipAddress" label="IP地址" />
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ONLINE' ? 'success' : 'danger'">
              {{ scope.row.status === 'ONLINE' ? '在线' : '离线' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="syncStatus" label="同步状态">
          <template #default="scope">
            <el-tag :type="getSyncStatusType(scope.row.syncStatus)">
              {{ getSyncStatusText(scope.row.syncStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastHeartbeat" label="最后心跳" />
        <el-table-column prop="lastSyncTime" label="最后同步" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="viewDetail(scope.row.id)">详情</el-button>
            <el-button size="small" @click="editNode(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteNode(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        :current-page="pagination.page"
        :page-size="pagination.size"
        :total="pagination.total"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        layout="total, prev, pager, next, jumper"
      />
    </el-card>

    <el-dialog title="添加/编辑边缘节点" v-model="showAddModal" width="600px">
      <el-form :model="formData" label-width="120px">
        <el-form-item label="节点名称" required>
          <el-input v-model="formData.nodeName" placeholder="请输入节点名称" />
        </el-form-item>
        <el-form-item label="节点编码" required>
          <el-input v-model="formData.nodeCode" placeholder="请输入节点编码" :disabled="!!formData.id" />
        </el-form-item>
        <el-form-item label="节点类型">
          <el-select v-model="formData.nodeType" placeholder="请选择节点类型">
            <el-option label="网关" value="GATEWAY" />
            <el-option label="边缘服务器" value="EDGE_SERVER" />
            <el-option label="边缘网关" value="EDGE_GATEWAY" />
          </el-select>
        </el-form-item>
        <el-form-item label="IP地址">
          <el-input v-model="formData.ipAddress" placeholder="请输入IP地址" />
        </el-form-item>
        <el-form-item label="端口">
          <el-input v-model.number="formData.port" type="number" placeholder="请输入端口" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="formData.location" placeholder="请输入节点位置" />
        </el-form-item>
        <el-form-item label="描述">
          <el-textarea v-model="formData.description" placeholder="请输入节点描述" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveNode">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Search, Signal, Disconnect, Refresh, Server } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()

const showAddModal = ref(false)
const searchForm = reactive({
  nodeName: '',
  status: ''
})
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})
const stats = reactive({
  onlineCount: 0,
  offlineCount: 0,
  syncPending: 0,
  totalCount: 0
})
const formData = reactive({
  id: null,
  nodeName: '',
  nodeCode: '',
  nodeType: '',
  ipAddress: '',
  port: 8080,
  location: '',
  description: ''
})

const nodeList = ref([
  {
    id: 1,
    nodeName: '车间A边缘节点',
    nodeCode: 'EDGE-001',
    nodeType: 'EDGE_GATEWAY',
    ipAddress: '192.168.1.101',
    port: 8080,
    status: 'ONLINE',
    syncStatus: 'SYNCED',
    location: '车间A',
    description: '负责车间A设备数据采集',
    lastHeartbeat: '2024-01-15 10:30:00',
    lastSyncTime: '2024-01-15 10:25:00'
  },
  {
    id: 2,
    nodeName: '车间B边缘节点',
    nodeCode: 'EDGE-002',
    nodeType: 'EDGE_GATEWAY',
    ipAddress: '192.168.1.102',
    port: 8080,
    status: 'ONLINE',
    syncStatus: 'PENDING',
    location: '车间B',
    description: '负责车间B设备数据采集',
    lastHeartbeat: '2024-01-15 10:28:00',
    lastSyncTime: '2024-01-15 10:00:00'
  },
  {
    id: 3,
    nodeName: '仓储区边缘节点',
    nodeCode: 'EDGE-003',
    nodeType: 'GATEWAY',
    ipAddress: '192.168.1.103',
    port: 8080,
    status: 'OFFLINE',
    syncStatus: 'SYNCED',
    location: '仓储区',
    description: '负责仓储区设备监控',
    lastHeartbeat: '2024-01-15 09:00:00',
    lastSyncTime: '2024-01-15 08:55:00'
  }
])

onMounted(() => {
  loadStats()
})

const loadNodes = () => {
  pagination.total = nodeList.value.length
}

const loadStats = () => {
  stats.totalCount = nodeList.value.length
  stats.onlineCount = nodeList.value.filter(n => n.status === 'ONLINE').length
  stats.offlineCount = nodeList.value.filter(n => n.status === 'OFFLINE').length
  stats.syncPending = nodeList.value.filter(n => n.syncStatus === 'PENDING').length
}

const resetSearch = () => {
  searchForm.nodeName = ''
  searchForm.status = ''
  loadNodes()
}

const handleSizeChange = (size) => {
  pagination.size = size
  loadNodes()
}

const handlePageChange = (page) => {
  pagination.page = page
  loadNodes()
}

const getSyncStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'SYNCING': 'info',
    'SYNCED': 'success',
    'FAILED': 'danger'
  }
  return types[status] || 'info'
}

const getSyncStatusText = (status) => {
  const texts = {
    'PENDING': '待同步',
    'SYNCING': '同步中',
    'SYNCED': '已同步',
    'FAILED': '同步失败'
  }
  return texts[status] || status
}

const viewDetail = (id) => {
  router.push(`/edge/detail/${id}`)
}

const editNode = (row) => {
  Object.assign(formData, row)
  showAddModal.value = true
}

const deleteNode = (id) => {
  ElMessage.warning('删除功能开发中')
}

const saveNode = () => {
  if (!formData.nodeName || !formData.nodeCode) {
    ElMessage.error('请填写必填字段')
    return
  }
  
  if (formData.id) {
    const index = nodeList.value.findIndex(n => n.id === formData.id)
    if (index !== -1) {
      nodeList.value[index] = { ...formData }
    }
    ElMessage.success('节点信息更新成功')
  } else {
    const newId = nodeList.value.length + 1
    nodeList.value.push({
      ...formData,
      id: newId,
      status: 'OFFLINE',
      syncStatus: 'PENDING',
      lastHeartbeat: '-',
      lastSyncTime: '-'
    })
    ElMessage.success('节点添加成功')
  }
  
  loadStats()
  showAddModal.value = false
  resetForm()
}

const resetForm = () => {
  formData.id = null
  formData.nodeName = ''
  formData.nodeCode = ''
  formData.nodeType = ''
  formData.ipAddress = ''
  formData.port = 8080
  formData.location = ''
  formData.description = ''
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  align-items: center;
}

.stats-card {
  margin-bottom: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
}

.stat-icon.online {
  background: #e8f5e9;
  color: #22c55e;
}

.stat-icon.offline {
  background: #ffebee;
  color: #ef4444;
}

.stat-icon.sync {
  background: #e3f2fd;
  color: #3b82f6;
}

.stat-icon.total {
  background: #fff3e0;
  color: #f59e0b;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.el-table {
  margin-bottom: 20px;
}
</style>