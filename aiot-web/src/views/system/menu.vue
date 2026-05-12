<template>
  <div class="system-menu-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Menu /></el-icon>
        菜单管理
      </h2>
    </div>

    <!-- 菜单树 -->
    <el-card class="menu-card">
      <div class="menu-tree">
        <el-tree
          :data="menuTreeData"
          :props="treeProps"
          node-key="id"
          default-expand-all
          @node-click="handleNodeClick"
        >
          <template #default="{ node, data }">
            <span class="tree-node">
              <span class="node-icon">
                <el-icon><component :is="data.icon || 'Folder'" /></el-icon>
              </span>
              <span class="node-label">{{ data.name }}</span>
              <span class="node-path">{{ data.path }}</span>
              <span class="node-actions">
                <el-button type="primary" link size="small" @click.stop="handleAddChild(data)">添加</el-button>
                <el-button type="primary" link size="small" @click.stop="handleEdit(data)">编辑</el-button>
                <el-button type="danger" link size="small" @click.stop="handleDelete(data)">删除</el-button>
              </span>
            </span>
          </template>
        </el-tree>
      </div>
    </el-card>

    <!-- 菜单配置对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="menuForm" label-width="100px">
        <el-form-item label="菜单类型">
          <el-radio-group v-model="menuForm.type">
            <el-radio label="menu">菜单</el-radio>
            <el-radio label="button">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称">
          <el-input v-model="menuForm.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="菜单图标" v-if="menuForm.type === 'menu'">
          <el-input v-model="menuForm.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="menuForm.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="menuForm.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="menuForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="menuForm.status" />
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

// 对话框可见性
const dialogVisible = ref(false)

// 对话框标题
const dialogTitle = ref('添加菜单')

// 菜单表单
const menuForm = reactive({
  type: 'menu',
  name: '',
  icon: '',
  path: '',
  component: '',
  sort: 0,
  status: true
})

// 树形结构配置
const treeProps = {
  children: 'children',
  label: 'name'
}

// 菜单树数据
const menuTreeData = ref([
  {
    id: 1,
    name: '首页',
    path: '/home',
    icon: 'HomeFilled',
    children: []
  },
  {
    id: 2,
    name: '设备管理',
    path: '/device',
    icon: 'Monitor',
    children: [
      { id: 21, name: '设备列表', path: '/device/list', icon: 'List' },
      { id: 22, name: '设备详情', path: '/device/detail/:id', icon: 'View' }
    ]
  },
  {
    id: 3,
    name: '监控大屏',
    path: '/monitor',
    icon: 'DataLine',
    children: [
      { id: 31, name: '监控大屏', path: '/monitor/screen', icon: 'Monitor' },
      { id: 32, name: '实时监控', path: '/monitor/real-time', icon: 'VideoPlay' }
    ]
  },
  {
    id: 4,
    name: '规则引擎',
    path: '/rule',
    icon: 'Setting',
    children: [
      { id: 41, name: '规则列表', path: '/rule/list', icon: 'DocumentCopy' }
    ]
  },
  {
    id: 5,
    name: '报表中心',
    path: '/report',
    icon: 'DataAnalysis',
    children: [
      { id: 51, name: '报表概览', path: '/report/index', icon: 'PieChart' },
      { id: 52, name: '设备报表', path: '/report/device', icon: 'Document' }
    ]
  },
  {
    id: 6,
    name: '系统管理',
    path: '/system',
    icon: 'Tools',
    children: [
      { id: 61, name: '用户管理', path: '/system/user', icon: 'User' },
      { id: 62, name: '角色管理', path: '/system/role', icon: 'Key' },
      { id: 63, name: '菜单管理', path: '/system/menu', icon: 'Menu' }
    ]
  },
  {
    id: 7,
    name: 'AI分析',
    path: '/ai',
    icon: 'Cpu',
    children: [
      { id: 71, name: '智能分析', path: '/ai/analysis', icon: 'Search' },
      { id: 72, name: '设备预测', path: '/ai/prediction', icon: 'TrendCharts' }
    ]
  }
])

/**
 * 节点点击
 */
const handleNodeClick = (data) => {
  console.log('点击节点：', data)
}

/**
 * 添加子菜单
 */
const handleAddChild = (data) => {
  dialogTitle.value = '添加子菜单'
  menuForm.type = 'menu'
  menuForm.name = ''
  menuForm.icon = ''
  menuForm.path = ''
  menuForm.component = ''
  menuForm.sort = 0
  menuForm.status = true
  dialogVisible.value = true
}

/**
 * 编辑菜单
 */
const handleEdit = (data) => {
  dialogTitle.value = '编辑菜单'
  menuForm.name = data.name
  menuForm.path = data.path
  menuForm.icon = data.icon || ''
  menuForm.status = true
  dialogVisible.value = true
}

/**
 * 删除菜单
 */
const handleDelete = async (data) => {
  try {
    await ElMessageBox.confirm(`确定要删除菜单"${data.name}"吗？`, '提示', {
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
.system-menu-container {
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

.menu-card {
  .menu-tree {
    padding: 10px;
  }

  .tree-node {
    display: flex;
    align-items: center;
    flex: 1;
    gap: 8px;

    .node-icon {
      color: #409EFF;
    }

    .node-label {
      font-weight: 500;
    }

    .node-path {
      color: #999;
      font-size: 12px;
    }

    .node-actions {
      margin-left: auto;
      display: none;
    }

    &:hover .node-actions {
      display: block;
    }
  }
}
</style>