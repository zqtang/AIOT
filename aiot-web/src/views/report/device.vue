<template>
  <div class="report-device-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Document /></el-icon>
        设备报表
      </h2>
      <div class="header-actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          class="date-picker"
        />
        <el-button type="primary" @click="handleQuery">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button type="success" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </div>
    </div>

    <!-- 设备选择 -->
    <el-card class="device-select-card">
      <el-form :inline="true">
        <el-form-item label="设备类型">
          <el-select v-model="filters.type" placeholder="请选择" clearable>
            <el-option label="空压机" value="compressor" />
            <el-option label="注塑机" value="injection" />
            <el-option label="传送带" value="conveyor" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称">
          <el-input v-model="filters.name" placeholder="请输入" clearable />
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 运行数据报表 -->
    <el-card class="report-card">
      <template #header>
        <span>设备运行数据</span>
      </template>
      <el-table :data="runData" stripe>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="deviceType" label="设备类型" />
        <el-table-column prop="location" label="安装位置" />
        <el-table-column prop="runTime" label="运行时长(h)" />
        <el-table-column prop="stopTime" label="停机时长(h)" />
        <el-table-column prop="runRate" label="运行率(%)" />
        <el-table-column prop="alerts" label="告警次数" />
      </el-table>
    </el-card>

    <!-- 能耗报表 -->
    <el-card class="report-card">
      <template #header>
        <span>能耗数据</span>
      </template>
      <div class="chart-container" ref="energyChartRef"></div>
    </el-card>

    <!-- 维保报表 -->
    <el-card class="report-card">
      <template #header>
        <span>维保记录</span>
      </template>
      <el-table :data="maintenanceData" stripe>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="maintenanceType" label="维保类型" />
        <el-table-column prop="maintenanceDate" label="维保日期" />
        <el-table-column prop="maintenancePerson" label="维保人员" />
        <el-table-column prop="description" label="维保内容" />
        <el-table-column prop="result" label="结果">
          <template #default="{ row }">
            <el-tag :type="row.result === '正常' ? 'success' : 'warning'" size="small">
              {{ row.result }}
            </el-tag>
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

// 日期范围
const dateRange = ref([])

// 筛选条件
const filters = reactive({
  type: '',
  name: ''
})

// 运行数据
const runData = ref([
  { deviceName: '空压机A1', deviceType: '空压机', location: '生产车间A区', runTime: 720, stopTime: 48, runRate: 93.75, alerts: 5 },
  { deviceName: '注塑机B3', deviceType: '注塑机', location: '生产车间B区', runTime: 680, stopTime: 88, runRate: 88.54, alerts: 3 },
  { deviceName: '传送带C2', deviceType: '传送带', location: '物流仓储区', runTime: 700, stopTime: 68, runRate: 91.15, alerts: 8 }
])

// 维保数据
const maintenanceData = ref([
  { deviceName: '空压机A1', maintenanceType: '定期保养', maintenanceDate: '2024-01-10', maintenancePerson: '张三', description: '更换润滑油，清洁空气滤芯', result: '正常' },
  { deviceName: '注塑机B3', maintenanceType: '故障维修', maintenanceDate: '2024-01-12', maintenancePerson: '李四', description: '更换磨损配件', result: '正常' },
  { deviceName: '传送带C2', maintenanceType: '定期保养', maintenanceDate: '2024-01-08', maintenancePerson: '王五', description: '调整张紧度，润滑轴承', result: '正常' }
])

// 能耗图表引用
const energyChartRef = ref(null)
let energyChart = null

/**
 * 查询
 */
const handleQuery = () => {
  ElMessage.success('查询功能开发中')
}

/**
 * 导出
 */
const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

/**
 * 初始化能耗图表
 */
const initEnergyChart = () => {
  if (!energyChartRef.value) return

  energyChart = echarts.init(energyChartRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['有功功率', '无功功率'], bottom: 0 },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: [{ type: 'value', name: 'kWh' }],
    series: [
      { name: '有功功率', type: 'bar', data: [12500, 13200, 11800, 13500, 14200, 13800] },
      { name: '无功功率', type: 'bar', data: [3200, 3500, 3100, 3600, 3800, 3500] }
    ]
  }

  energyChart.setOption(option)
}

onMounted(() => {
  initEnergyChart()
  window.addEventListener('resize', () => energyChart && energyChart.resize())
})

onUnmounted(() => {
  if (energyChart) energyChart.dispose()
})
</script>

<style lang="scss" scoped>
.report-device-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 15px;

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
    flex-wrap: wrap;

    .date-picker {
      width: 280px;
    }
  }
}

.device-select-card,
.report-card {
  margin-bottom: 20px;

  .chart-container {
    width: 100%;
    height: 300px;
  }
}
</style>