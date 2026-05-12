<template>
  <div class="ai-analysis-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Search /></el-icon>
        智能分析
      </h2>
    </div>

    <!-- 分析统计 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6" v-for="stat in statistics" :key="stat.title">
        <div class="stat-card" :style="{ backgroundColor: stat.color }">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 分析内容 -->
    <el-row :gutter="20">
      <!-- 设备健康度分析 -->
      <el-col :xs="24" :md="12">
        <el-card class="analysis-card">
          <template #header>
            <span>设备健康度分析</span>
          </template>
          <div class="chart-container" ref="healthChartRef"></div>
        </el-card>
      </el-col>

      <!-- 故障预测 -->
      <el-col :xs="24" :md="12">
        <el-card class="analysis-card">
          <template #header>
            <span>故障预测</span>
          </template>
          <div class="chart-container" ref="faultChartRef"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 分析报表 -->
    <el-card class="report-card">
      <template #header>
        <span>智能分析报告</span>
      </template>
      <el-table :data="analysisReports" stripe>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="healthScore" label="健康度评分" width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.healthScore" :color="getScoreColor(row.healthScore)" />
          </template>
        </el-table-column>
        <el-table-column prop="faultRisk" label="故障风险" width="120">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.faultRisk)" size="small">
              {{ row.faultRisk }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="suggestion" label="优化建议" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">查看详情</el-button>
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
  { label: '分析设备数', value: '1,258', color: '#409EFF' },
  { label: '健康设备', value: '986', color: '#67C23A' },
  { label: '亚健康设备', value: '198', color: '#E6A23C' },
  { label: '高风险设备', value: '74', color: '#F56C6C' }
])

// 分析报告
const analysisReports = ref([
  { deviceName: '空压机A1', healthScore: 92, faultRisk: '低', suggestion: '设备运行正常，建议定期保养' },
  { deviceName: '注塑机B3', healthScore: 78, faultRisk: '中', suggestion: '注意监测压力参数' },
  { deviceName: '传送带C2', healthScore: 65, faultRisk: '高', suggestion: '建议立即进行检修' },
  { deviceName: '烘干机D1', healthScore: 85, faultRisk: '低', suggestion: '设备状态良好' }
])

// 图表引用
const healthChartRef = ref(null)
const faultChartRef = ref(null)
let healthChart = null
let faultChart = null

/**
 * 获取评分颜色
 */
const getScoreColor = (score) => {
  if (score >= 80) return '#67C23A'
  if (score >= 60) return '#E6A23C'
  return '#F56C6C'
}

/**
 * 获取风险类型
 */
const getRiskType = (risk) => {
  const typeMap = { '低': 'success', '中': 'warning', '高': 'danger' }
  return typeMap[risk] || 'info'
}

/**
 * 查看详情
 */
const handleViewDetail = (row) => {
  ElMessage.info(`查看设备分析详情：${row.deviceName}`)
}

/**
 * 初始化健康度图表
 */
const initHealthChart = () => {
  if (!healthChartRef.value) return

  healthChart = echarts.init(healthChartRef.value)

  const option = {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { value: 986, name: '健康', itemStyle: { color: '#67C23A' } },
          { value: 198, name: '亚健康', itemStyle: { color: '#E6A23C' } },
          { value: 74, name: '高风险', itemStyle: { color: '#F56C6C' } }
        ]
      }
    ]
  }

  healthChart.setOption(option)
}

/**
 * 初始化故障预测图表
 */
const initFaultChart = () => {
  if (!faultChartRef.value) return

  faultChart = echarts.init(faultChartRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: [{ type: 'value', name: '故障次数' }],
    series: [
      { name: '预测故障', type: 'line', data: [12, 15, 18, 14, 20, 22], smooth: true },
      { name: '实际故障', type: 'line', data: [10, 14, 16, 15, 18, 20], smooth: true }
    ]
  }

  faultChart.setOption(option)
}

onMounted(() => {
  initHealthChart()
  initFaultChart()
  window.addEventListener('resize', () => {
    healthChart && healthChart.resize()
    faultChart && faultChart.resize()
  })
})

onUnmounted(() => {
  if (healthChart) healthChart.dispose()
  if (faultChart) faultChart.dispose()
})
</script>

<style lang="scss" scoped>
.ai-analysis-container {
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

.analysis-card,
.report-card {
  margin-bottom: 20px;

  .chart-container {
    width: 100%;
    height: 250px;
  }
}
</style>