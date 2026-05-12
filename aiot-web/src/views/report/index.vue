<template>
  <div class="report-index-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><PieChart /></el-icon>
        报表概览
      </h2>
      <el-button type="primary" @click="handleExport">
        <el-icon><Download /></el-icon>
        导出报表
      </el-button>
    </div>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6" v-for="stat in statistics" :key="stat.title">
        <div class="stat-card" :style="{ backgroundColor: stat.color }">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 报表内容 -->
    <el-row :gutter="20">
      <!-- 设备运行统计 -->
      <el-col :xs="24" :md="12">
        <el-card class="report-card">
          <template #header>
            <span>设备运行统计</span>
          </template>
          <div class="chart-container" ref="runChartRef"></div>
        </el-card>
      </el-col>

      <!-- 能耗分析 -->
      <el-col :xs="24" :md="12">
        <el-card class="report-card">
          <template #header>
            <span>能耗分析</span>
          </template>
          <div class="chart-container" ref="energyChartRef"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 报表列表 -->
    <el-card class="report-list-card">
      <template #header>
        <span>报表列表</span>
      </template>
      <el-table :data="reportList" stripe>
        <el-table-column prop="name" label="报表名称" />
        <el-table-column prop="type" label="报表类型" width="120" />
        <el-table-column prop="period" label="统计周期" width="120" />
        <el-table-column prop="createTime" label="生成时间" width="180" />
        <el-table-column prop="creator" label="创建人" width="100" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="primary" link @click="handleDownload(row)">下载</el-button>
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
  { label: '设备运行率', value: '96.5%', color: '#409EFF' },
  { label: '告警总数', value: '1,258', color: '#E6A23C' },
  { label: '总能耗(kWh)', value: '125,680', color: '#67C23A' },
  { label: '维保次数', value: '45', color: '#F56C6C' }
])

// 报表列表
const reportList = ref([
  { name: '设备月度运行报告', type: '运行报告', period: '2024年1月', createTime: '2024-01-15 10:00:00', creator: '系统' },
  { name: '能耗统计分析', type: '能耗报告', period: '2024年1月', createTime: '2024-01-15 09:30:00', creator: '系统' },
  { name: '告警汇总报表', type: '告警报告', period: '2024年1月', createTime: '2024-01-15 09:00:00', creator: '系统' }
])

// 图表引用
const runChartRef = ref(null)
const energyChartRef = ref(null)
let runChart = null
let energyChart = null

/**
 * 导出报表
 */
const handleExport = () => {
  ElMessage.info('导出报表功能开发中')
}

/**
 * 查看报表
 */
const handleView = (row) => {
  ElMessage.info(`查看报表：${row.name}`)
}

/**
 * 下载报表
 */
const handleDownload = (row) => {
  ElMessage.info(`下载报表：${row.name}`)
}

/**
 * 初始化设备运行图表
 */
const initRunChart = () => {
  if (!runChartRef.value) return

  runChart = echarts.init(runChartRef.value)

  const option = {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { value: 1086, name: '运行中', itemStyle: { color: '#67C23A' } },
          { value: 120, name: '待机', itemStyle: { color: '#E6A23C' } },
          { value: 52, name: '维护中', itemStyle: { color: '#409EFF' } }
        ]
      }
    ]
  }

  runChart.setOption(option)
}

/**
 * 初始化能耗图表
 */
const initEnergyChart = () => {
  if (!energyChartRef.value) return

  energyChart = echarts.init(energyChartRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: [{ type: 'value', name: 'kWh' }],
    series: [
      { name: '能耗', type: 'bar', data: [21000, 22500, 19800, 21500, 23200, 22800] }
    ]
  }

  energyChart.setOption(option)
}

onMounted(() => {
  initRunChart()
  initEnergyChart()
  window.addEventListener('resize', () => {
    runChart && runChart.resize()
    energyChart && energyChart.resize()
  })
})

onUnmounted(() => {
  if (runChart) runChart.dispose()
  if (energyChart) energyChart.dispose()
})
</script>

<style lang="scss" scoped>
.report-index-container {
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

.report-card,
.report-list-card {
  margin-bottom: 20px;

  .chart-container {
    width: 100%;
    height: 250px;
  }
}
</style>