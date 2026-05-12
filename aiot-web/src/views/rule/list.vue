<template>
  <div class="rule-list-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><DocumentCopy /></el-icon>
        规则列表
      </h2>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        创建规则
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="toolbar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="规则名称">
          <el-input v-model="searchForm.name" placeholder="请输入规则名称" clearable />
        </el-form-item>
        <el-form-item label="规则状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="启用" value="enabled" />
            <el-option label="禁用" value="disabled" />
          </el-select>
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
    </div>

    <!-- 数据表格 -->
    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="规则ID" width="100" />
        <el-table-column prop="name" label="规则名称" min-width="150" />
        <el-table-column prop="type" label="规则类型" width="120" />
        <el-table-column prop="description" label="规则描述" min-width="200" />
        <el-table-column prop="triggerCount" label="触发次数" width="100" />
        <el-table-column prop="lastTrigger" label="最后触发" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              active-text="启用"
              inactive-text="禁用"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

// 加载状态
const loading = ref(false)

// 搜索表单
const searchForm = reactive({
  name: '',
  status: ''
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref([
  { id: 'R001', name: '温度告警规则', type: '告警规则', description: '当设备温度超过85°C时触发告警', triggerCount: 156, lastTrigger: '2024-01-15 14:30:25', status: true },
  { id: 'R002', name: '压力异常规则', type: '告警规则', description: '当设备压力超出0.2MPa范围时触发', triggerCount: 89, lastTrigger: '2024-01-15 14:25:10', status: true },
  { id: 'R003', name: '定时数据采集', type: '数据规则', description: '每5分钟采集一次设备运行数据', triggerCount: 12580, lastTrigger: '2024-01-15 14:25:00', status: true },
  { id: 'R004', name: '设备离线通知', type: '通知规则', description: '设备离线超过10分钟发送通知', triggerCount: 45, lastTrigger: '2024-01-15 10:15:30', status: false }
])

/**
 * 搜索
 */
const handleSearch = () => {
  ElMessage.success('搜索功能开发中')
}

/**
 * 重置
 */
const handleReset = () => {
  searchForm.name = ''
  searchForm.status = ''
  ElMessage.info('已重置')
}

/**
 * 创建规则
 */
const handleCreate = () => {
  router.push('/rule/create')
}

/**
 * 编辑规则
 */
const handleEdit = (row) => {
  ElMessage.info(`编辑规则：${row.name}`)
}

/**
 * 删除规则
 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除规则"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

/**
 * 状态变更
 */
const handleStatusChange = (row) => {
  ElMessage.success(`${row.name}已${row.status ? '启用' : '禁用'}`)
}

/**
 * 分页大小改变
 */
const handleSizeChange = (size) => {
  pagination.size = size
}

/**
 * 页码改变
 */
const handlePageChange = (page) => {
  pagination.page = page
}
</script>

<style lang="scss" scoped>
.rule-list-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.toolbar {
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
}

.data-table {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>