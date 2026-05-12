<template>
  <div class="monitor-screen-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Monitor /></el-icon>
        监控大屏
      </h2>
      <div class="header-actions">
        <el-button type="primary" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-button type="primary" @click="handleFullscreen">
          <el-icon><FullScreen /></el-icon>
          全屏
        </el-button>
      </div>
    </div>

    <!-- 统计数据 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6" v-for="stat in stats" :key="stat.title">
        <div class="stat-card" :style="{ backgroundColor: stat.color }">
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
          <div class="stat-icon">
            <el-icon :size="48"><component :is="stat.icon" /></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 监控内容区 -->
    <el-row :gutter="20" class="monitor-content">
      <!-- 左侧设备列表 -->
      <el-col :xs="24" :md="8">
        <el-card class="device-list-card">
          <template #header>
            <span>设备列表</span>
          </template>
          <div class="device-list">
            <div
              v-for="device in deviceList"
              :key="device.id"
              class="device-item"
              :class="{ active: selectedDevice === device.id }"
              @click="handleSelectDevice(device.id)"
            >
              <div class="device-info">
                <el-icon :size="20" :color="getStatusColor(device.status)">
                  <component :is="getStatusIcon(device.status)" />
                </el-icon>
                <span class="device-name">{{ device.name }}</span>
              </div>
              <div class="device-status">
                <el-tag :type="getStatusType(device.status)" size="small">
                  {{ device.statusText }}
                </el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 中间图表区域 -->
      <el-col :xs="24" :md="10">
        <el-card class="chart-card">
          <template #header>
            <span>实时监控</span>
          </template>
          <div class="chart-container" ref="mainChartRef"></div>
        </el-card>
      </el-col>

      <!-- 右侧告警信息 -->
      <el-col :xs="24" :md="6">
        <el-card class="alert-card">
          <template #header>
            <span>实时告警</span>
          </template>
          <div class="alert-list">
            <div v-for="alert in alerts" :key="alert.id" class="alert-item">
              <div class="alert-header">
                <el-tag :type="getAlertType(alert.level)" size="small">
                  {{ alert.levelText }}
                </el-tag>
                <span class="alert-time">{{ alert.time }}</span>
              </div>
              <div class="alert-device">{{ alert.device }}</div>
              <div class="alert-message">{{ alert.message }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

// 统计数据
const stats = reactive([
  { label: '设备总数', value: '1,258', icon: 'Monitor', color: '#409EFF' },
  { label: '在线设备', value: '1,086', icon: 'CircleCheck', color: '#67C23A' },
  { label: '今日告警', value: '23', icon: 'Warning', color: '#E6A23C' },
  { label: '离线设备', value: '172', icon: 'CircleClose', color: '#F56C6C' }
])

// 设备列表
const deviceList = ref([
  { id: 1, name: '空压机A1', status: 'online', statusText: '正常' },
  { id: 2, name: '注塑机B3', status: 'online', statusText: '正常' },
  { id: 3, name: '传送带C2', status: 'alert', statusText: '告警' },
  { id: 4, name: '烘干机D1', status: 'offline', statusText: '离线' },
  { id: 5, name: '包装机E2', status: 'online', statusText: '正常' }
])

// 选中的设备
const selectedDevice = ref(1)

// 告警列表
const alerts = ref([
  { id: 1, level: 'critical', levelText: '紧急', device: '空压机A1', message: '温度超过阈值', time: '14:30:25' },
  { id: 2, level: 'important', levelText: '重要', device: '注塑机B3', message: '压力异常', time: '14:25:10' },
  { id: 3, level: 'general', levelText: '一般', device: '传送带C2', message: '振动超标', time: '14:20:05' }
])

// 图表引用
const mainChartRef = ref(null)
let mainChart = null

/**
 * 获取状态颜色
 */
const getStatusColor = (status) => {
  const colorMap = { online: '#67C23A', offline: '#F56C6C', alert: '#E6A23C' }
  return colorMap[status] || '#909399'
}

/**
 * 获取状态图标
 */
const getStatusIcon = (status) => {
  const iconMap = { online: 'CircleCheck', offline: 'CircleClose', alert: 'Warning' }
  return iconMap[status] || 'QuestionFilled'
}

/**
 * 获取状态类型
 */
const getStatusType = (status) => {
  const typeMap = { online: 'success', offline: 'danger', alert: 'warning' }
  return typeMap[status] || 'info'
}

/**
 * 获取告警类型
 */
const getAlertType = (level) => {
  const typeMap = { critical: 'danger', important: 'warning', general: 'info' }
  return typeMap[level] || 'info'
}

/**
 * 刷新数据
 */
const handleRefresh = () => {
  ElMessage.success('数据已刷新')
}

/**
 * 全屏切换
 */
const handleFullscreen = () => {
  ElMessage.info('全屏功能开发中')
}

/**
 * 选择设备
 */
const handleSelectDevice = (id) => {
  selectedDevice.value = id
  updateChart()
}

/**
 * 初始化图表
 */
const initChart = () => {
  if (!mainChartRef.value) return

  mainChart = echarts.init(mainChartRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['温度', '压力', '流量'], bottom: 0 },
    xAxis: {
      type: 'category',
      data: ['00:00', '02:00', '04:00', '06:00', '08:00', '10:00', '12:00', '14:00']
    },
    yAxis: [
      { type: 'value', name: '温度/压力' },
      { type: 'value', name: '流量' }
    ],
    series: [
      { name: '温度', type: 'line', data: [65, 68, 72, 70, 75, 73, 72, 74], smooth: true },
      { name: '压力', type: 'line', data: [0.80, 0.82, 0.85, 0.84, 0.86, 0.85, 0.84, 0.85], smooth: true },
      { name: '流量', type: 'line', yAxisIndex: 1, data: [120, 125, 128, 130, 132, 128, 126, 128], smooth: true }
    ]
  }

  mainChart.setOption(option)
}

/**
 * 更新图表
 */
const updateChart = () => {
  if (mainChart) {
    mainChart.setOption({
      title: { text: `设备${selectedDevice.value}监控数据` }
    })
  }
}

onMounted(() => {
  initChart()
  window.addEventListener('resize', () => mainChart && mainChart.resize())
})

onUnmounted(() => {
  if (mainChart) mainChart.dispose()
})
</script>

<style lang="scss" scoped>
.monitor-screen-container {
  padding: 20px;
  background-color: #f0f2f5;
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

  .header-actions {
    display: flex;
    gap: 10px;
  }
}

.stats-row {
  margin-bottom: 20px;

  .stat-card {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 25px;
    border-radius: 12px;
    color: #fff;
    margin-bottom: 20px;

    .stat-value {
      font-size: 32px;
      font-weight: bold;
    }

    .stat-label {
      font-size: 14px;
      opacity: 0.9;
    }
  }
}

.monitor-content {
  .device-list-card,
  .chart-card,
  .alert-card {
    margin-bottom: 20px;
    height: 100%;
  }
}

.device-list {
  .device-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px;
    border-radius: 8px;
    margin-bottom: 10px;
    cursor: pointer;
    transition: background-color 0.3s;

    &:hover {
      background-color: #f5f7fa;
    }

    &.active {
      background-color: #ecf5ff;
    }

    .device-info {
      display: flex;
      align-items: center;
      gap: 10px;

      .device-name {
        font-size: 14px;
        color: #333;
      }
    }
  }
}

.chart-container {
  width: 100%;
  height: 350px;
}

.alert-list {
  .alert-item {
    padding: 12px;
    background-color: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 10px;

    .alert-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;

      .alert-time {
        font-size: 12px;
        color: #999;
      }
    }

    .alert-device {
      font-size: 14px;
      font-weight: bold;
      color: #333;
      margin-bottom: 4px;
    }

    .alert-message {
      font-size: 12px;
      color: #666;
    }
  }
}
</style>