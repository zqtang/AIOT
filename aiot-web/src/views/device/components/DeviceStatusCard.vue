<template>
  <el-card class="device-status-card" shadow="hover">
    <div class="card-header">
      <div class="device-info">
        <div class="status-indicator" :class="statusClass"></div>
        <span class="device-name">{{ deviceName }}</span>
      </div>
      <el-tag :type="statusTagType" size="small">{{ statusText }}</el-tag>
    </div>

    <div class="card-body">
      <div class="status-detail">
        <div class="status-item">
          <span class="label">在线时长</span>
          <span class="value">{{ onlineTime }}</span>
        </div>
        <div class="status-item">
          <span class="label">最后活跃</span>
          <span class="value">{{ lastActiveTime }}</span>
        </div>
      </div>

      <div class="activity-chart" ref="chartRef"></div>

      <div class="quick-stats">
        <div class="stat-item">
          <div class="stat-value" :style="{ color: '#409EFF' }">{{ stats.todayActive }}</div>
          <div class="stat-label">今日活跃(次)</div>
        </div>
        <div class="stat-item">
          <div class="stat-value" :style="{ color: '#67C23A' }">{{ stats.onlineRate }}%</div>
          <div class="stat-label">在线率</div>
        </div>
        <div class="stat-item">
          <div class="stat-value" :style="{ color: '#E6A23C' }">{{ stats.alertCount }}</div>
          <div class="stat-label">告警(次)</div>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  deviceName: {
    type: String,
    default: '未知设备'
  },
  status: {
    type: Number,
    default: 0
  },
  onlineTime: {
    type: String,
    default: '0小时'
  },
  lastActiveTime: {
    type: String,
    default: '-'
  },
  activityData: {
    type: Array,
    default: () => []
  }
})

const chartRef = ref(null)
let chart = null

const stats = reactive({
  todayActive: 0,
  onlineRate: 0,
  alertCount: 0
})

const statusClass = computed(() => {
  const classMap = {
    0: 'offline',
    1: 'online',
    2: 'disabled'
  }
  return classMap[props.status] || 'offline'
})

const statusTagType = computed(() => {
  const typeMap = {
    0: 'danger',
    1: 'success',
    2: 'info'
  }
  return typeMap[props.status] || 'info'
})

const statusText = computed(() => {
  const textMap = {
    0: '离线',
    1: '在线',
    2: '禁用'
  }
  return textMap[props.status] || '未知'
})

const initChart = () => {
  if (!chartRef.value) return

  chart = echarts.init(chartRef.value)

  const defaultData = [120, 200, 150, 80, 70, 110, 130]

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}: {c}次'
    },
    grid: {
      left: '10%',
      right: '10%',
      top: '10%',
      bottom: '10%'
    },
    xAxis: {
      type: 'category',
      data: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00'],
      show: false
    },
    yAxis: {
      type: 'value',
      show: false
    },
    series: [{
      type: 'line',
      data: props.activityData.length > 0 ? props.activityData : defaultData,
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: {
        color: '#409EFF',
        width: 2
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ])
      },
      itemStyle: {
        color: '#409EFF'
      }
    }]
  }

  chart.setOption(option)
}

const updateStats = () => {
  const defaultActivityData = [120, 200, 150, 80, 70, 110, 130]
  const data = props.activityData.length > 0 ? props.activityData : defaultActivityData

  stats.todayActive = data.reduce((sum, val) => sum + val, 0)
  stats.onlineRate = Math.round(85 + Math.random() * 15)
  stats.alertCount = Math.floor(Math.random() * 10)
}

const handleResize = () => {
  if (chart) {
    chart.resize()
  }
}

onMounted(() => {
  updateStats()
  initChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (chart) {
    chart.dispose()
    chart = null
  }
  window.removeEventListener('resize', handleResize)
})

watch(() => props.activityData, () => {
  if (chart) {
    updateStats()
    const defaultData = [120, 200, 150, 80, 70, 110, 130]
    chart.setOption({
      series: [{
        data: props.activityData.length > 0 ? props.activityData : defaultData
      }]
    })
  }
}, { deep: true })
</script>

<style lang="scss" scoped>
.device-status-card {
  height: 100%;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;

    .device-info {
      display: flex;
      align-items: center;
      gap: 8px;

      .status-indicator {
        width: 10px;
        height: 10px;
        border-radius: 50%;

        &.online {
          background-color: #67C23A;
          box-shadow: 0 0 6px #67C23A;
        }

        &.offline {
          background-color: #F56C6C;
          box-shadow: 0 0 6px #F56C6C;
        }

        &.disabled {
          background-color: #909399;
        }
      }

      .device-name {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
    }
  }

  .card-body {
    .status-detail {
      display: flex;
      justify-content: space-between;
      margin-bottom: 15px;

      .status-item {
        display: flex;
        flex-direction: column;
        gap: 4px;

        .label {
          font-size: 12px;
          color: #999;
        }

        .value {
          font-size: 14px;
          color: #333;
          font-weight: 500;
        }
      }
    }

    .activity-chart {
      width: 100%;
      height: 80px;
      margin-bottom: 15px;
    }

    .quick-stats {
      display: flex;
      justify-content: space-between;
      padding-top: 15px;
      border-top: 1px solid #eee;

      .stat-item {
        text-align: center;
        flex: 1;

        .stat-value {
          font-size: 20px;
          font-weight: bold;
          margin-bottom: 4px;
        }

        .stat-label {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
}
</style>
