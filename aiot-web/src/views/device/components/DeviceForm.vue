<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑设备' : '新增设备'"
    width="600px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-form-item label="设备名称" prop="deviceName">
        <el-input v-model="formData.deviceName" placeholder="请输入设备名称" maxlength="50" />
      </el-form-item>

      <el-form-item label="设备类型" prop="deviceType">
        <el-select v-model="formData.deviceType" placeholder="请选择设备类型" style="width: 100%">
          <el-option label="空压机" value="空压机" />
          <el-option label="注塑机" value="注塑机" />
          <el-option label="传送带" value="传送带" />
          <el-option label="烘干机" value="烘干机" />
          <el-option label="包装机" value="包装机" />
          <el-option label="CNC机床" value="CNC机床" />
          <el-option label="机器人" value="机器人" />
          <el-option label="传感器" value="传感器" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>

      <el-form-item label="协议类型" prop="protocolType">
        <el-select v-model="formData.protocolType" placeholder="请选择协议类型" style="width: 100%">
          <el-option label="MQTT" value="MQTT" />
          <el-option label="HTTP" value="HTTP" />
          <el-option label="Modbus" value="Modbus" />
          <el-option label="OPCUA" value="OPCUA" />
          <el-option label="CoAP" value="CoAP" />
          <el-option label="WebSocket" value="WebSocket" />
        </el-select>
      </el-form-item>

      <el-form-item label="设备序列号" prop="deviceSn">
        <el-input v-model="formData.deviceSn" placeholder="请输入设备序列号" maxlength="64" />
      </el-form-item>

      <el-form-item label="所属分组" prop="groupId">
        <el-tree-select
          v-model="formData.groupId"
          :data="groupTree"
          :props="{ label: 'groupName', value: 'id', children: 'children' }"
          placeholder="请选择所属分组"
          check-strictly
          :render-after-expand="false"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="设备型号" prop="model">
        <el-input v-model="formData.model" placeholder="请输入设备型号" maxlength="64" />
      </el-form-item>

      <el-form-item label="生产厂商" prop="manufacturer">
        <el-input v-model="formData.manufacturer" placeholder="请输入生产厂商" maxlength="100" />
      </el-form-item>

      <el-form-item label="安装位置" prop="location">
        <el-input v-model="formData.location" placeholder="请输入安装位置" maxlength="100" />
      </el-form-item>

      <el-form-item label="设备标签" prop="tags">
        <el-select
          v-model="formData.tags"
          multiple
          filterable
          allow-create
          default-first-option
          placeholder="请输入标签后回车添加"
          style="width: 100%"
        >
          <el-option
            v-for="tag in availableTags"
            :key="tag"
            :label="tag"
            :value="tag"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="备注" prop="remark">
        <el-input
          v-model="formData.remark"
          type="textarea"
          :rows="3"
          placeholder="请输入备注信息"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  data: {
    type: Object,
    default: null
  },
  groupTree: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:visible', 'success'])

const formRef = ref(null)
const submitLoading = ref(false)

const isEdit = computed(() => !!props.data?.id)

const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
})

const formData = reactive({
  deviceName: '',
  deviceType: '',
  protocolType: '',
  deviceSn: '',
  groupId: null,
  model: '',
  manufacturer: '',
  location: '',
  tags: [],
  remark: ''
})

const availableTags = ref([
  '关键设备', '生产设备', '辅助设备', '环保设备', '安全设备',
  '高能耗', '精密设备', '通用设备'
])

const formRules = {
  deviceName: [
    { required: true, message: '请输入设备名称', trigger: 'blur' },
    { min: 2, max: 50, message: '设备名称长度为2-50个字符', trigger: 'blur' }
  ],
  deviceType: [
    { required: true, message: '请选择设备类型', trigger: 'change' }
  ],
  protocolType: [
    { required: true, message: '请选择协议类型', trigger: 'change' }
  ],
  deviceSn: [
    { required: true, message: '请输入设备序列号', trigger: 'blur' },
    { min: 8, max: 64, message: '设备序列号长度为8-64个字符', trigger: 'blur' }
  ]
}

watch(() => props.visible, (val) => {
  if (val) {
    if (props.data) {
      Object.assign(formData, props.data)
    } else {
      resetForm()
    }
  }
})

const resetForm = () => {
  formData.deviceName = ''
  formData.deviceType = ''
  formData.protocolType = ''
  formData.deviceSn = ''
  formData.groupId = null
  formData.model = ''
  formData.manufacturer = ''
  formData.location = ''
  formData.tags = []
  formData.remark = ''
  formRef.value?.clearValidate()
}

const handleClose = () => {
  dialogVisible.value = false
  resetForm()
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    emit('success', { ...formData })
    ElMessage.success(isEdit.value ? '编辑成功' : '创建成功')
    handleClose()
  } catch (error) {
    console.error('表单校验失败', error)
  } finally {
    submitLoading.value = false
  }
}

defineExpose({
  resetForm
})
</script>
