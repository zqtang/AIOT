<template>
  <div class="system-config-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Tools /></el-icon>
        系统配置
      </h2>
      <el-button type="primary" @click="handleSave">
        <el-icon><Check /></el-icon>
        保存配置
      </el-button>
    </div>

    <!-- 配置内容 -->
    <el-card class="config-card">
      <el-tabs v-model="activeTab" type="border-card">
        <!-- 基本配置 -->
        <el-tab-pane label="基本配置" name="basic">
          <el-form :model="basicConfig" label-width="120px">
            <el-form-item label="系统名称">
              <el-input v-model="basicConfig.systemName" placeholder="请输入系统名称" />
            </el-form-item>
            <el-form-item label="系统Logo">
              <el-input v-model="basicConfig.logo" placeholder="请输入Logo URL" />
            </el-form-item>
            <el-form-item label="系统描述">
              <el-input v-model="basicConfig.description" type="textarea" placeholder="请输入系统描述" />
            </el-form-item>
            <el-form-item label="版权信息">
              <el-input v-model="basicConfig.copyright" placeholder="请输入版权信息" />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 告警配置 -->
        <el-tab-pane label="告警配置" name="alert">
          <el-form :model="alertConfig" label-width="120px">
            <el-form-item label="告警声音">
              <el-switch v-model="alertConfig.soundEnabled" />
            </el-form-item>
            <el-form-item label="告警邮箱">
              <el-input v-model="alertConfig.email" placeholder="请输入告警接收邮箱" />
            </el-form-item>
            <el-form-item label="告警手机">
              <el-input v-model="alertConfig.phone" placeholder="请输入告警接收手机" />
            </el-form-item>
            <el-form-item label="告警阈值">
              <el-input-number v-model="alertConfig.threshold" :min="1" :max="100" />
              <span class="form-tip">温度超过此值将触发告警</span>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 数据配置 -->
        <el-tab-pane label="数据配置" name="data">
          <el-form :model="dataConfig" label-width="120px">
            <el-form-item label="数据采集间隔">
              <el-input-number v-model="dataConfig.interval" :min="1" :max="60" />
              <span class="form-tip">单位：秒</span>
            </el-form-item>
            <el-form-item label="数据保留天数">
              <el-input-number v-model="dataConfig.retentionDays" :min="1" :max="365" />
              <span class="form-tip">超过此天数的数据将自动清理</span>
            </el-form-item>
            <el-form-item label="数据备份">
              <el-switch v-model="dataConfig.backupEnabled" />
            </el-form-item>
            <el-form-item label="备份周期" v-if="dataConfig.backupEnabled">
              <el-select v-model="dataConfig.backupCycle">
                <el-option label="每天" value="daily" />
                <el-option label="每周" value="weekly" />
                <el-option label="每月" value="monthly" />
              </el-select>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 安全配置 -->
        <el-tab-pane label="安全配置" name="security">
          <el-form :model="securityConfig" label-width="120px">
            <el-form-item label="登录限制">
              <el-switch v-model="securityConfig.loginLimit" />
            </el-form-item>
            <el-form-item label="最大登录次数" v-if="securityConfig.loginLimit">
              <el-input-number v-model="securityConfig.maxLoginAttempts" :min="3" :max="10" />
              <span class="form-tip">超过此次数将锁定账户</span>
            </el-form-item>
            <el-form-item label="密码复杂度">
              <el-switch v-model="securityConfig.passwordComplexity" />
            </el-form-item>
            <el-form-item label="会话超时">
              <el-input-number v-model="securityConfig.sessionTimeout" :min="5" :max="120" />
              <span class="form-tip">单位：分钟</span>
            </el-form-item>
            <el-form-item label="操作日志">
              <el-switch v-model="securityConfig.operationLog" />
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

// 当前激活的标签页
const activeTab = ref('basic')

// 基本配置
const basicConfig = reactive({
  systemName: 'AIOT工业物联网平台',
  logo: '/logo.png',
  description: '工业物联网设备管理平台',
  copyright: '© 2024 AIOT工业物联网平台'
})

// 告警配置
const alertConfig = reactive({
  soundEnabled: true,
  email: 'alert@aiot.com',
  phone: '13800138000',
  threshold: 85
})

// 数据配置
const dataConfig = reactive({
  interval: 5,
  retentionDays: 90,
  backupEnabled: true,
  backupCycle: 'daily'
})

// 安全配置
const securityConfig = reactive({
  loginLimit: true,
  maxLoginAttempts: 5,
  passwordComplexity: true,
  sessionTimeout: 30,
  operationLog: true
})

/**
 * 保存配置
 */
const handleSave = () => {
  ElMessage.success('配置保存成功')
}
</script>

<style lang="scss" scoped>
.system-config-container {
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

.config-card {
  .form-tip {
    margin-left: 10px;
    color: #999;
    font-size: 12px;
  }
}
</style>