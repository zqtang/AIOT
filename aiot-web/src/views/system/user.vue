<template>
  <div class="system-user-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><User /></el-icon>
        用户管理
      </h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加用户
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="toolbar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="用户状态">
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
        <el-table-column prop="id" label="用户ID" width="100" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="role" label="角色" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'enabled' ? 'success' : 'danger'" size="small">
              {{ row.status === 'enabled' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleResetPwd(row)">重置密码</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'

// 加载状态
const loading = ref(false)

// 搜索表单
const searchForm = reactive({
  username: '',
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
  { id: 1, username: 'admin', realName: '系统管理员', phone: '13800138000', email: 'admin@aiot.com', role: '超级管理员', status: 'enabled', createTime: '2023-01-01 10:00:00' },
  { id: 2, username: 'zhangsan', realName: '张三', phone: '13800138001', email: 'zhangsan@aiot.com', role: '运维人员', status: 'enabled', createTime: '2023-06-15 14:30:00' },
  { id: 3, username: 'lisi', realName: '李四', phone: '13800138002', email: 'lisi@aiot.com', role: '操作员', status: 'enabled', createTime: '2023-08-20 09:15:00' },
  { id: 4, username: 'wangwu', realName: '王五', phone: '13800138003', email: 'wangwu@aiot.com', role: '操作员', status: 'disabled', createTime: '2023-09-10 16:45:00' }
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
  searchForm.username = ''
  searchForm.status = ''
  ElMessage.info('已重置')
}

/**
 * 添加用户
 */
const handleAdd = () => {
  ElMessage.info('添加用户功能开发中')
}

/**
 * 编辑用户
 */
const handleEdit = (row) => {
  ElMessage.info(`编辑用户：${row.username}`)
}

/**
 * 重置密码
 */
const handleResetPwd = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要重置用户"${row.username}"的密码吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('密码已重置为默认密码')
  } catch {
    // 用户取消
  }
}

/**
 * 删除用户
 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户"${row.username}"吗？`, '提示', {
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
.system-user-container {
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