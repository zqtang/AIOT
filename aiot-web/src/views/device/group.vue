<template>
  <div class="device-group-container">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Grid /></el-icon>
        设备分组管理
      </h2>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="8">
        <el-card class="group-tree-card">
          <template #header>
            <div class="card-header">
              <span>分组列表</span>
              <el-button type="primary" size="small" @click="handleAddGroup(null)">
                <el-icon><Plus /></el-icon>
                新增
              </el-button>
            </div>
          </template>

          <el-tree
            ref="treeRef"
            :data="groupTreeData"
            :props="treeProps"
            node-key="id"
            default-expand-all
            :expand-on-click-node="false"
            highlight-current
            draggable
            @node-click="handleNodeClick"
            @node-drop="handleDrop"
          >
            <template #default="{ node, data }">
              <span class="tree-node">
                <span class="node-label">
                  <el-icon><Folder /></el-icon>
                  {{ node.label }}
                </span>
                <span class="node-actions">
                  <el-button link type="primary" size="small" @click.stop="handleAddGroup(data)">
                    <el-icon><Plus /></el-icon>
                  </el-button>
                  <el-button link type="primary" size="small" @click.stop="handleEditGroup(data)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button link type="danger" size="small" @click.stop="handleDeleteGroup(data)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </span>
              </span>
            </template>
          </el-tree>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="16">
        <el-card class="group-info-card">
          <template #header>
            <div class="card-header">
              <span>分组信息</span>
            </div>
          </template>

          <el-form v-if="currentGroup" :model="currentGroup" label-width="100px">
            <el-form-item label="分组名称">
              <el-input v-model="currentGroup.groupName" placeholder="请输入分组名称" />
            </el-form-item>
            <el-form-item label="上级分组">
              <el-tree-select
                v-model="currentGroup.parentId"
                :data="groupTreeData"
                :props="treeProps"
                placeholder="请选择上级分组"
                clearable
                check-strictly
                :render-after-expand="false"
              />
            </el-form-item>
            <el-form-item label="分组编码">
              <el-input v-model="currentGroup.groupCode" placeholder="请输入分组编码" />
            </el-form-item>
            <el-form-item label="排序">
              <el-input-number v-model="currentGroup.sort" :min="0" :max="999" />
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="currentGroup.remark" type="textarea" :rows="3" placeholder="请输入备注" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveGroup">保存</el-button>
              <el-button @click="currentGroup = null">取消</el-button>
            </el-form-item>
          </el-form>

          <el-empty v-else description="请从左侧选择分组或新增分组" />
        </el-card>

        <el-card class="group-devices-card" v-if="currentGroup">
          <template #header>
            <div class="card-header">
              <span>分组设备</span>
              <span class="device-count">共 {{ groupDevices.length }} 台设备</span>
            </div>
          </template>

          <el-table :data="groupDevices" stripe>
            <el-table-column prop="deviceName" label="设备名称" />
            <el-table-column prop="deviceSn" label="设备序列号" />
            <el-table-column prop="deviceType" label="设备类型" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleViewDevice(row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分组' : '新增分组'"
      width="500px"
      :close-on-click-modal="false"
      @close="handleDialogClose"
    >
      <el-form ref="formRef" :model="groupForm" :rules="formRules" label-width="100px">
        <el-form-item label="分组名称" prop="groupName">
          <el-input v-model="groupForm.groupName" placeholder="请输入分组名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="上级分组" prop="parentId">
          <el-tree-select
            v-model="groupForm.parentId"
            :data="groupTreeData"
            :props="treeProps"
            placeholder="请选择上级分组"
            clearable
            check-strictly
            :render-after-expand="false"
          />
        </el-form-item>
        <el-form-item label="分组编码" prop="groupCode">
          <el-input v-model="groupForm.groupCode" placeholder="请输入分组编码" maxlength="50" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="groupForm.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="groupForm.remark" type="textarea" :rows="3" placeholder="请输入备注" maxlength="200" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const treeRef = ref(null)
const formRef = ref(null)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentParentId = ref(null)

const treeProps = {
  label: 'groupName',
  children: 'children',
  value: 'id'
}

const groupTreeData = ref([
  {
    id: 1,
    groupName: '生产车间A区',
    groupCode: 'PROD_A',
    parentId: null,
    sort: 1,
    remark: '主要生产车间',
    children: [
      { id: 11, groupName: '空压机组', groupCode: 'PROD_A_01', parentId: 1, sort: 1 },
      { id: 12, groupName: '干燥机组', groupCode: 'PROD_A_02', parentId: 1, sort: 2 }
    ]
  },
  {
    id: 2,
    groupName: '生产车间B区',
    groupCode: 'PROD_B',
    parentId: null,
    sort: 2,
    remark: '注塑生产车间',
    children: [
      { id: 21, groupName: '注塑机组', groupCode: 'PROD_B_01', parentId: 2, sort: 1 }
    ]
  },
  {
    id: 3,
    groupName: '生产车间C区',
    groupCode: 'PROD_C',
    parentId: null,
    sort: 3,
    children: []
  },
  {
    id: 4,
    groupName: '物流仓储区',
    groupCode: 'LOGISTICS',
    parentId: null,
    sort: 4,
    children: [
      { id: 41, groupName: '传送设备组', groupCode: 'LOG_01', parentId: 4, sort: 1 }
    ]
  },
  {
    id: 5,
    groupName: '包装车间',
    groupCode: 'PACKAGE',
    parentId: null,
    sort: 5,
    children: []
  },
  {
    id: 6,
    groupName: '精密加工区',
    groupCode: 'PRECISION',
    parentId: null,
    sort: 6,
    children: []
  },
  {
    id: 7,
    groupName: '焊接车间',
    groupCode: 'WELDING',
    parentId: null,
    sort: 7,
    children: []
  }
])

const currentGroup = ref(null)

const groupDevices = ref([
  { id: 1, deviceName: '空压机A1', deviceSn: 'AIR-2024-001', deviceType: '空压机', status: 1 },
  { id: 8, deviceName: '温度传感器H1', deviceSn: 'SEN-2024-001', deviceType: '传感器', status: 1 }
])

const groupForm = reactive({
  groupName: '',
  parentId: null,
  groupCode: '',
  sort: 0,
  remark: ''
})

const formRules = {
  groupName: [
    { required: true, message: '请输入分组名称', trigger: 'blur' },
    { min: 2, max: 50, message: '分组名称长度为2-50个字符', trigger: 'blur' }
  ],
  groupCode: [
    { required: true, message: '请输入分组编码', trigger: 'blur' }
  ]
}

const getStatusType = (status) => {
  const typeMap = { 0: 'danger', 1: 'success', 2: 'info' }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = { 0: '离线', 1: '在线', 2: '禁用' }
  return textMap[status] || '未知'
}

const handleNodeClick = (data) => {
  currentGroup.value = { ...data }
  loadGroupDevices(data.id)
}

const loadGroupDevices = (groupId) => {
  groupDevices.value = [
    { id: 1, deviceName: '空压机A1', deviceSn: 'AIR-2024-001', deviceType: '空压机', status: 1 },
    { id: 8, deviceName: '温度传感器H1', deviceSn: 'SEN-2024-001', deviceType: '传感器', status: 1 }
  ]
}

const handleAddGroup = (parentData) => {
  isEdit.value = false
  currentParentId.value = parentData ? parentData.id : null
  groupForm.groupName = ''
  groupForm.parentId = parentData ? parentData.id : null
  groupForm.groupCode = ''
  groupForm.sort = 0
  groupForm.remark = ''
  dialogVisible.value = true
}

const handleEditGroup = (data) => {
  isEdit.value = true
  groupForm.groupName = data.groupName
  groupForm.parentId = data.parentId
  groupForm.groupCode = data.groupCode
  groupForm.sort = data.sort
  groupForm.remark = data.remark || ''
  dialogVisible.value = true
}

const handleDeleteGroup = async (data) => {
  const hasChildren = data.children && data.children.length > 0
  const message = hasChildren
    ? `分组"${data.groupName}"下有${data.children.length}个子分组，确定要删除吗？删除后将同时删除所有子分组。`
    : `确定要删除分组"${data.groupName}"吗？`

  try {
    await ElMessageBox.confirm(message, '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

const handleDialogClose = () => {
  formRef.value?.clearValidate()
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true

    if (isEdit.value) {
      ElMessage.success('编辑成功')
    } else {
      ElMessage.success('新增成功')
    }

    dialogVisible.value = false
  } catch (error) {
    console.error('表单校验失败', error)
  } finally {
    submitLoading.value = false
  }
}

const handleSaveGroup = () => {
  ElMessage.success('保存成功')
  currentGroup.value = null
}

const handleDrop = (draggingNode, dropNode, dropType) => {
  ElMessage.success(`已将"${draggingNode.label}"移动到"${dropNode.label}"下`)
}

const handleViewDevice = (row) => {
  router.push(`/device/detail/${row.id}`)
}

onMounted(() => {
  // 初始化
})
</script>

<style lang="scss" scoped>
.device-group-container {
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

.group-tree-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.group-info-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.group-devices-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .device-count {
      font-size: 14px;
      color: #999;
    }
  }
}

.tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding-right: 10px;

  .node-label {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .node-actions {
    display: flex;
    gap: 5px;
    opacity: 0;
    transition: opacity 0.3s;
  }

  &:hover .node-actions {
    opacity: 1;
  }
}
</style>
