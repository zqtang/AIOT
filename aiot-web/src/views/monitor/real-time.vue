<template>
  <div class="real-time-monitor-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><VideoPlay /></el-icon>
        实时监控
      </h2>
      <div class="header-actions">
        <el-select v-model="selectedDevice" placeholder="选择设备" class="device-select">
          <el-option
            v-for="device in deviceList"
            :key="device.id"
            :label="device.name"
            :value="device.id"
          />
        </el-select>
        <el-button type="primary" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <!-- 监控数据卡片 -->
    <el-row :gutter="20" class="monitor-cards">
      <el-col :xs="12" :sm="8" :md="6" v-for="item in monitorData" :key="item.name">
        <div class="monitor-card">
          <div class="card-header">
            <span class="card-title">{{ item.name }}</span>
            <el-icon :size="20" :color="item.color"><component :is="item.icon" /></el-icon>
          </div>
          <div class="card-value" :style="{ color: item.color }">
            {{ item.value }}
            <span class="card-unit">{{ item.unit }}</span>
          </div>
          <div class="card-footer">
            <span class="card-status" :class="{ warning: item.warning }">
              {{ item.warning ? '告警' : '正常' }}
            </span>
            <span class="card-range">阈值：{{ item.threshold }}{{ item.unit }}</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 趋势图表 -->
    <el-card class="chart-card">
      <template #header>
        <span>数据趋势</span>
      </template>
      <div class="chart-container" ref="chartRef"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

// 设备列表
const deviceList = ref([
  { id: 1, name: '空压机A1' },
  { id: 2, name: '注塑机B3' },
  { id: 3, name: '传送带C2' }
])

// 选中的设备
const selectedDevice = ref(1)

// 监控数据
const monitorData = reactive([
  { name: '温度', value: '72', unit: '°C', icon: 'Thermometer', color: '#409EFF', threshold: '85', warning: false },
  { name: '压力', value: '0.85', unit: 'MPa', icon: 'Odometer', color: '#67C23A', threshold: '1.0', warning: false },
  { name: '流量', value: '128', unit: 'm³/min', icon: 'Wind', color: '#E6A23C', threshold: '150', warning: false },
  { name: '功率', value: '355', unit: 'kW', icon: 'Lightning', color: '#F56C6C', threshold: '400', warning: true }
])

// 图表引用
const chartRef = ref(null)
let chart = null

/**
 * 刷新数据
 */
const handleRefresh = () => {
  ElMessage.success('数据已刷新')
}

/**
 * 初始化图表
 */
const initChart = () => {
  if (!chartRef.value) return

  chart = echarts.init(chartRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['温度', '压力', '流量'], bottom: 0 },
    xAxis: {
      type: 'category',
      data: ['00:00', '01:00', '02:00', '03:00', '04:00', '05:00', '06:00', '07:00', '08:00', '09:00', '10:00', '11:00', '12:00', '13:00', '14:00']
    },
    yAxis: [
      { type: 'value', name: '数值' }
    ],
    series: [
      { name: '温度', type: 'line', data: [65, 68, 72, 70, 75, 73, 72, 74, 76, 75, 73, 72, 71, 73, 72], smooth: true },
      { name: '压力', type: 'line', data: [0.80, 0.82, 0.85, 0.84, 0.86, 0.85, 0.84, 0.83, 0.84, 0.85, 0.86, 0.85, 0.84, 0.85, 0.85], smooth: true },
      { name: '流量', type: 'line', data: [120, 125, 128, 130, 132, 128, 126, 128, 130, 132, 130, 128, 126, 128, 128], smooth: true }
    ]
  }

  chart.setOption(option)
}

onMounted(() => {
  initChart()
  window.addEventListener('resize', () => chart && chart.resize())
})

onUnmounted(() => {
  if (chart) chart.dispose()
})
</script>

<style lang="scss" scoped>
.real-time-monitor-container {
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

  .header-actions {
    display: flex;
    gap: 10px;

    .device-select {
      width: 200px;
    }
  }
}

.monitor-cards {
  margin-bottom: 20px;

  .monitor-card {
    background-color: #fff;
    border-radius: 12px;
    padding: 20px;
    margin-bottom: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;

      .card-title {
        font-size: 16px;
        color: #666;
      }
    }

    .card-value {
      font-size: 36px;
      font-weight: bold;
      margin-bottom: 15px;

      .card-unit {
        font-size: 16px;
        font-weight: normal;
      }
    }

    .card-footer {
      display: flex;
      justify-content: space-between;
      font-size: 14px;

      .card-status {
        color: #67C23A;

        &.warning {
          color: #F56C6C;
        }
      }

      .card-range {
        color: #999;
      }
    }
  }
}

.chart-card {
  .chart-container {
    width: 100%;
    height: 400px;
  }
}
</style>