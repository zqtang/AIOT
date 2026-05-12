<template>
  <div class="ai-prediction-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><TrendCharts /></el-icon>
        设备预测
      </h2>
      <el-button type="primary" @click="handleRefresh">
        <el-icon><Refresh /></el-icon>
        刷新预测
      </el-button>
    </div>

    <!-- 预测统计 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6" v-for="stat in statistics" :key="stat.title">
        <div class="stat-card" :style="{ backgroundColor: stat.color }">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 预测内容 -->
    <el-row :gutter="20">
      <!-- 设备寿命预测 -->
      <el-col :xs="24" :md="12">
        <el-card class="prediction-card">
          <template #header>
            <span>设备寿命预测</span>
          </template>
          <div class="chart-container" ref="lifespanChartRef"></div>
        </el-card>
      </el-col>

      <!-- 能耗预测 -->
      <el-col :xs="24" :md="12">
        <el-card class="prediction-card">
          <template #header>
            <span>能耗趋势预测</span>
          </template>
          <div class="chart-container" ref="energyChartRef"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 预测详情 -->
    <el-card class="detail-card">
      <template #header>
        <span>预测分析详情</span>
      </template>
      <el-table :data="predictionDetails" stripe>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="currentLife" label="当前寿命(%)" width="140">
          <template #default="{ row }">
            <el-progress :percentage="row.currentLife" :color="getLifeColor(row.currentLife)" />
          </template>
        </el-table-column>
        <el-table-column prop="remainingLife" label="剩余寿命" width="120" />
        <el-table-column prop="predictedFailure" label="预计故障时间" width="140" />
        <el-table-column prop="maintenanceWindow" label="最佳维保时间" width="140" />
        <el-table-column prop="confidence" label="预测置信度" width="120">
          <template #default="{ row }">
            <el-tag type="success">{{ row.confidence }}%</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

// 统计数据
const statistics = reactive([
  { label: '预测设备', value: '256', color: '#409EFF' },
  { label: '寿命预警', value: '18', color: '#E6A23C' },
  { label: '能耗异常', value: '12', color: '#F56C6C' },
  { label: '维保建议', value: '45', color: '#67C23A' }
])

// 预测详情
const predictionDetails = ref([
  { deviceName: '空压机A1', currentLife: 72, remainingLife: '3.5年', predictedFailure: '2027-06-15', maintenanceWindow: '2024-02-01', confidence: 95 },
  { deviceName: '注塑机B3', currentLife: 58, remainingLife: '5.2年', predictedFailure: '2029-03-20', maintenanceWindow: '2024-02-15', confidence: 92 },
  { deviceName: '传送带C2', currentLife: 85, remainingLife: '1.8年', predictedFailure: '2025-11-30', maintenanceWindow: '2024-01-20', confidence: 88 },
  { deviceName: '烘干机D1', currentLife: 45, remainingLife: '6.8年', predictedFailure: '2030-09-10', maintenanceWindow: '2024-03-01', confidence: 94 }
])

// 图表引用
const lifespanChartRef = ref(null)
const energyChartRef = ref(null)
let lifespanChart = null
let energyChart = null

/**
 * 刷新预测
 */
const handleRefresh = () => {
  ElMessage.success('预测数据已刷新')
}

/**
 * 查看详情
 */
const handleViewDetail = (row) => {
  ElMessage.info(`查看预测详情：${row.deviceName}`)
}

/**
 * 获取寿命颜色
 */
const getLifeColor = (life) => {
  if (life < 50) return '#67C23A'
  if (life < 80) return '#E6A23C'
  return '#F56C6C'
}

/**
 * 初始化寿命图表
 */
const initLifespanChart = () => {
  if (!lifespanChartRef.value) return

  lifespanChart = echarts.init(lifespanChartRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['空压机A1', '注塑机B3', '传送带C2', '烘干机D1'] },
    yAxis: { type: 'value', name: '寿命(%)' },
    series: [
      { name: '当前寿命', type: 'bar', data: [72, 58, 85, 45] },
      { name: '预警阈值', type: 'line', data: [80, 80, 80, 80], linestyle: { type: 'dashed' } }
    ]
  }

  lifespanChart.setOption(option)
}

/**
 * 初始化能耗图表
 */
const initEnergyChart = () => {
  if (!energyChartRef.value) return

  energyChart = echarts.init(energyChartRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['历史能耗', '预测能耗'], bottom: 0 },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月'] },
    yAxis: { type: 'value', name: 'kWh' },
    series: [
      { name: '历史能耗', type: 'bar', data: [12500, 13200, 11800, 13500, 14200, 13800, 0, 0] },
      { name: '预测能耗', type: 'bar', data: [0, 0, 0, 0, 0, 13800, 14500, 14200] }
    ]
  }

  energyChart.setOption(option)
}

onMounted(() => {
  initLifespanChart()
  initEnergyChart()
  window.addEventListener('resize', () => {
    lifespanChart && lifespanChart.resize()
    energyChart && energyChart.resize()
  })
})

onUnmounted(() => {
  if (lifespanChart) lifespanChart.dispose()
  if (energyChart) energyChart.dispose()
})
</script>

<style lang="scss" scoped>
.ai-prediction-container {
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

.stats-row {
  margin-bottom: 20px;

  .stat-card {
    padding: 25px;
    border-radius: 12px;
    color: #fff;
    text-align: center;
    margin-bottom: 20px;

    .stat-value {
      font-size: 32px;
      font-weight: bold;
    }

    .stat-label {
      font-size: 14px;
      opacity: 0.9;
      margin-top: 8px;
    }
  }
}

.prediction-card,
.detail-card {
  margin-bottom: 20px;

  .chart-container {
    width: 100%;
    height: 250px;
  }
}
</style>