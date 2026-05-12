<template>
  <div class="rule-create-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Plus /></el-icon>
        创建规则
      </h2>
      <div class="header-actions">
        <el-button @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </div>
    </div>

    <!-- 规则配置表单 -->
    <el-card class="form-card">
      <el-form :model="ruleForm" :rules="ruleRules" ref="ruleFormRef" label-width="120px">
        <!-- 基本信息 -->
        <div class="form-section">
          <h3 class="section-title">基本信息</h3>
          <el-form-item label="规则名称" prop="name">
            <el-input v-model="ruleForm.name" placeholder="请输入规则名称" />
          </el-form-item>
          <el-form-item label="规则类型" prop="type">
            <el-select v-model="ruleForm.type" placeholder="请选择规则类型">
              <el-option label="告警规则" value="alert" />
              <el-option label="数据规则" value="data" />
              <el-option label="通知规则" value="notification" />
              <el-option label="控制规则" value="control" />
            </el-select>
          </el-form-item>
          <el-form-item label="规则描述" prop="description">
            <el-input v-model="ruleForm.description" type="textarea" placeholder="请输入规则描述" />
          </el-form-item>
        </div>

        <!-- 触发条件 -->
        <div class="form-section">
          <h3 class="section-title">触发条件</h3>
          <el-form-item label="设备选择" prop="device">
            <el-select v-model="ruleForm.device" placeholder="请选择设备" multiple>
              <el-option label="空压机A1" value="D001" />
              <el-option label="注塑机B3" value="D002" />
              <el-option label="传送带C2" value="D003" />
            </el-select>
          </el-form-item>
          <el-form-item label="数据指标" prop="metric">
            <el-select v-model="ruleForm.metric" placeholder="请选择数据指标">
              <el-option label="温度" value="temperature" />
              <el-option label="压力" value="pressure" />
              <el-option label="流量" value="flow" />
              <el-option label="功率" value="power" />
            </el-select>
          </el-form-item>
          <el-form-item label="条件表达式" prop="expression">
            <el-input v-model="ruleForm.expression" placeholder="例如: value > 85">
              <template #prepend>当</template>
              <template #append>时触发</template>
            </el-input>
          </el-form-item>
        </div>

        <!-- 执行动作 -->
        <div class="form-section">
          <h3 class="section-title">执行动作</h3>
          <el-form-item label="动作类型" prop="action">
            <el-checkbox-group v-model="ruleForm.actions">
              <el-checkbox label="sendAlert">发送告警</el-checkbox>
              <el-checkbox label="sendNotification">发送通知</el-checkbox>
              <el-checkbox label="logData">记录日志</el-checkbox>
              <el-checkbox label="executeControl">执行控制</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          <el-form-item label="告警级别" v-if="ruleForm.actions.includes('sendAlert')">
            <el-radio-group v-model="ruleForm.alertLevel">
              <el-radio label="critical">紧急</el-radio>
              <el-radio label="important">重要</el-radio>
              <el-radio label="general">一般</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="通知方式" v-if="ruleForm.actions.includes('sendNotification')">
            <el-checkbox-group v-model="ruleForm.notifyTypes">
              <el-checkbox label="sms">短信</el-checkbox>
              <el-checkbox label="email">邮件</el-checkbox>
              <el-checkbox label="wechat">微信</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
        </div>

        <!-- 提交按钮 -->
        <div class="form-actions">
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            保存规则
          </el-button>
          <el-button @click="handleSaveAndContinue">
            保存并继续
          </el-button>
          <el-button @click="handleBack">
            取消
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 表单引用
const ruleFormRef = ref(null)

// 提交状态
const submitting = ref(false)

// 规则表单
const ruleForm = reactive({
  name: '',
  type: '',
  description: '',
  device: [],
  metric: '',
  expression: '',
  actions: [],
  alertLevel: 'general',
  notifyTypes: []
})

// 表单验证规则
const ruleRules = {
  name: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择规则类型', trigger: 'change' }],
  device: [{ required: true, message: '请选择设备', trigger: 'change' }],
  metric: [{ required: true, message: '请选择数据指标', trigger: 'change' }],
  expression: [{ required: true, message: '请输入条件表达式', trigger: 'blur' }]
}

/**
 * 返回列表
 */
const handleBack = () => {
  router.back()
}

/**
 * 提交表单
 */
const handleSubmit = async () => {
  if (!ruleFormRef.value) return

  await ruleFormRef.value.validate((valid) => {
    if (!valid) return

    submitting.value = true

    setTimeout(() => {
      ElMessage.success('规则创建成功')
      submitting.value = false
      router.push('/rule/list')
    }, 1000)
  })
}

/**
 * 保存并继续
 */
const handleSaveAndContinue = () => {
  ElMessage.info('保存并继续功能开发中')
}
</script>

<style lang="scss" scoped>
.rule-create-container {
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

.form-card {
  .form-section {
    margin-bottom: 30px;
    padding-bottom: 20px;
    border-bottom: 1px solid #eee;

    &:last-of-type {
      border-bottom: none;
    }

    .section-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
      margin: 0 0 20px 0;
      padding-left: 10px;
      border-left: 4px solid #409EFF;
    }
  }

  .form-actions {
    display: flex;
    gap: 10px;
    justify-content: center;
    padding-top: 20px;
  }
}
</style>