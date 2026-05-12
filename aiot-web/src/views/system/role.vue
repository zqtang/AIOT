<template>
  <div class="system-role-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Key /></el-icon>
        角色管理
      </h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加角色
      </el-button>
    </div>

    <!-- 数据表格 -->
    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="角色ID" width="100" />
        <el-table-column prop="name" label="角色名称" width="150" />
        <el-table-column prop="code" label="角色编码" width="150" />
        <el-table-column prop="description" label="角色描述" min-width="200" />
        <el-table-column prop="userCount" label="用户数量" width="100" />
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
            <el-button type="primary" link @click="handlePermission(row)">权限配置</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 角色配置对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="roleForm" label-width="100px">
        <el-form-item label="角色名称">
          <el-input v-model="roleForm.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码">
          <el-input v-model="roleForm.code" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="角色描述">
          <el-input v-model="roleForm.description" type="textarea" placeholder="请输入角色描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="roleForm.status" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 加载状态
const loading = ref(false)

// 对话框可见性
const dialogVisible = ref(false)

// 对话框标题
const dialogTitle = ref('添加角色')

// 角色表单
const roleForm = reactive({
  name: '',
  code: '',
  description: '',
  status: true
})

// 表格数据
const tableData = ref([
  { id: 1, name: '超级管理员', code: 'SUPER_ADMIN', description: '系统超级管理员，拥有所有权限', userCount: 1, status: 'enabled', createTime: '2023-01-01 10:00:00' },
  { id: 2, name: '运维人员', code: 'OPERATION', description: '负责系统运维和监控', userCount: 5, status: 'enabled', createTime: '2023-03-15 14:30:00' },
  { id: 3, name: '操作员', code: 'OPERATOR', description: '负责日常设备操作', userCount: 12, status: 'enabled', createTime: '2023-05-20 09:15:00' },
  { id: 4, name: '访客', code: 'GUEST', description: '仅可查看数据，无操作权限', userCount: 8, status: 'disabled', createTime: '2023-07-10 16:45:00' }
])

/**
 * 添加角色
 */
const handleAdd = () => {
  dialogTitle.value = '添加角色'
  dialogVisible.value = true
}

/**
 * 编辑角色
 */
const handleEdit = (row) => {
  dialogTitle.value = '编辑角色'
  roleForm.name = row.name
  roleForm.code = row.code
  roleForm.description = row.description
  roleForm.status = row.status === 'enabled'
  dialogVisible.value = true
}

/**
 * 权限配置
 */
const handlePermission = (row) => {
  ElMessage.info(`权限配置：${row.name}`)
}

/**
 * 删除角色
 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除角色"${row.name}"吗？`, '提示', {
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
 * 保存
 */
const handleSave = () => {
  ElMessage.success('保存成功')
  dialogVisible.value = false
}
</script>

<style lang="scss" scoped>
.system-role-container {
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

.data-table {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
}
</style>