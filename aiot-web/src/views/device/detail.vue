<template>
  <div class="device-detail-container">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Monitor /></el-icon>
        设备详情
      </h2>
      <div class="header-actions">
        <el-button @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <el-button type="primary" @click="handleEdit">
          <el-icon><Edit /></el-icon>
          编辑
        </el-button>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="24" :lg="16">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>基本信息</span>
              <el-tag :type="getStatusType(deviceInfo.status)">
                {{ getStatusText(deviceInfo.status) }}
              </el-tag>
            </div>
          </template>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="设备ID">{{ deviceInfo.id }}</el-descriptions-item>
            <el-descriptions-item label="设备名称">{{ deviceInfo.deviceName }}</el-descriptions-item>
            <el-descriptions-item label="设备类型">{{ deviceInfo.deviceType }}</el-descriptions-item>
            <el-descriptions-item label="设备序列号">{{ deviceInfo.deviceSn }}</el-descriptions-item>
            <el-descriptions-item label="协议类型">{{ deviceInfo.protocolType }}</el-descriptions-item>
            <el-descriptions-item label="所属分组">{{ deviceInfo.groupName }}</el-descriptions-item>
            <el-descriptions-item label="设备型号">{{ deviceInfo.model || '-' }}</el-descriptions-item>
            <el-descriptions-item label="生产厂商">{{ deviceInfo.manufacturer || '-' }}</el-descriptions-item>
            <el-descriptions-item label="安装位置">{{ deviceInfo.location || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ deviceInfo.createTime }}</el-descriptions-item>
            <el-descriptions-item label="最后活跃">{{ deviceInfo.lastActiveTime }}</el-descriptions-item>
            <el-descriptions-item label="设备标签">
              <el-tag v-for="tag in deviceInfo.tags" :key="tag" size="small" style="margin-right: 5px">{{ tag }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>实时数据</span>
              <el-switch v-model="autoRefresh" active-text="自动刷新" inactive-text="停止刷新" />
            </div>
          </template>
          <el-row :gutter="20">
            <el-col :xs="12" :sm="8" :md="6" v-for="data in realTimeData" :key="data.name">
              <div class="data-item">
                <div class="data-label">{{ data.name }}</div>
                <div class="data-value" :style="{ color: data.color }">
                  {{ data.value }}
                  <span class="data-unit">{{ data.unit }}</span>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>

        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>遥测曲线</span>
              <el-select v-model="selectedMetric" placeholder="选择指标" style="width: 150px">
                <el-option label="温度" value="temperature" />
                <el-option label="压力" value="pressure" />
                <el-option label="流量" value="flow" />
                <el-option label="功率" value="power" />
              </el-select>
            </div>
          </template>
          <div class="chart-container" ref="telemetryChartRef"></div>
        </el-card>

        <el-card class="info-card">
          <template #header>
            <span>设备事件</span>
          </template>
          <el-table :data="deviceEvents" stripe>
            <el-table-column prop="eventTime" label="事件时间" width="180" />
            <el-table-column prop="eventType" label="事件类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getEventType(row.eventType)" size="small">{{ row.eventType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="eventLevel" label="级别" width="80">
              <template #default="{ row }">
                <el-tag :type="getEventLevel(row.eventLevel)" size="small">{{ row.eventLevel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="eventContent" label="事件内容" />
          </el-table>
          <div class="pagination">
            <el-pagination
              v-model:current-page="eventsPagination.page"
              v-model:page-size="eventsPagination.size"
              :total="eventsPagination.total"
              :page-sizes="[5, 10, 20]"
              layout="total, sizes, prev, pager, next"
              @size-change="loadEvents"
              @current-change="loadEvents"
            />
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="24" :lg="8">
        <DeviceStatusCard
          :device-name="deviceInfo.deviceName"
          :status="deviceInfo.status"
          :online-time="deviceInfo.onlineTime"
          :last-active-time="deviceInfo.lastActiveTime"
          :activity-data="activityData"
        />

        <el-card class="info-card">
          <template #header>
            <span>操作记录</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="(log, index) in operationLogs"
              :key="index"
              :timestamp="log.time"
              :type="log.type"
              : hollow="true"
            >
              <div class="log-item">
                <div class="log-operator">{{ log.operator }}</div>
                <div class="log-action">{{ log.action }}</div>
                <div class="log-detail">{{ log.detail }}</div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import DeviceStatusCard from './components/DeviceStatusCard.vue'

const route = useRoute()
const router = useRouter()

const deviceId = route.params.id

const autoRefresh = ref(true)
const selectedMetric = ref('temperature')

const deviceInfo = reactive({
  id: deviceId,
  deviceName: '空压机A1',
  deviceSn: 'AIR-2024-001',
  deviceType: '空压机',
  protocolType: 'MQTT',
  groupName: '生产车间A区',
  model: 'LU355-8',
  manufacturer: '上海压缩机有限公司',
  location: '生产车间A区',
  createTime: '2024-01-10 09:30:00',
  lastActiveTime: '2024-01-15 14:30:25',
  onlineTime: '120小时30分',
  status: 1,
  tags: ['关键设备', '生产设备']
})

const realTimeData = reactive([
  { name: '温度', value: '72', unit: '°C', color: '#409EFF' },
  { name: '压力', value: '0.85', unit: 'MPa', color: '#67C23A' },
  { name: '流量', value: '128', unit: 'm³/min', color: '#E6A23C' },
  { name: '功率', value: '355', unit: 'kW', color: '#F56C6C' },
  { name: '振动', value: '2.5', unit: 'mm/s', color: '#909399' },
  { name: '能耗', value: '286', unit: 'kWh', color: '#7C3AED' }
])

const deviceEvents = ref([
  { eventTime: '2024-01-15 14:30:25', eventType: '上线', eventLevel: '信息', eventContent: '设备成功连接云平台' },
  { eventTime: '2024-01-15 10:15:30', eventType: '告警', eventLevel: '警告', eventContent: '温度超过70°C阈值' },
  { eventTime: '2024-01-14 18:00:00', eventType: '下线', eventLevel: '信息', eventContent: '设备正常关机' },
  { eventTime: '2024-01-14 09:30:15', eventType: '故障', eventLevel: '错误', eventContent: '温度传感器异常' },
  { eventTime: '2024-01-13 16:45:00', eventType: '参数', eventLevel: '信息', eventContent: '运行参数调整' }
])

const eventsPagination = reactive({
  page: 1,
  size: 5,
  total: 0
})

const operationLogs = ref([
  { time: '2024-01-15 14:30:25', operator: '张三', action: '参数调整', detail: '调整运行压力从0.8MPa到0.85MPa', type: 'primary' },
  { time: '2024-01-15 10:15:30', operator: '李四', action: '设备启动', detail: '远程启动设备', type: 'success' },
  { time: '2024-01-14 18:00:00', operator: '王五', action: '设备停机', detail: '正常停机维护', type: 'info' },
  { time: '2024-01-14 09:30:15', operator: '张三', action: '故障维修', detail: '更换温度传感器', type: 'warning' },
  { time: '2024-01-13 15:20:00', operator: '李四', action: '固件升级', detail: '升级设备固件到v2.1.5', type: 'primary' }
])

const activityData = ref([120, 200, 150, 80, 70, 110, 130])

const telemetryChartRef = ref(null)
let telemetryChart = null
let refreshTimer = null

const getStatusType = (status) => {
  const typeMap = { 0: 'danger', 1: 'success', 2: 'info' }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = { 0: '离线', 1: '在线', 2: '禁用' }
  return textMap[status] || '未知'
}

const getEventType = (type) => {
  const typeMap = { '上线': 'success', '下线': 'info', '告警': 'warning', '故障': 'danger', '参数': 'primary' }
  return typeMap[type] || 'info'
}

const getEventLevel = (level) => {
  const typeMap = { '信息': 'info', '警告': 'warning', '错误': 'danger', '成功': 'success' }
  return typeMap[level] || 'info'
}

const initTelemetryChart = () => {
  if (!telemetryChartRef.value) return

  telemetryChart = echarts.init(telemetryChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>{c} {unit}'
    },
    legend: {
      data: ['温度'],
      bottom: 0
    },
    grid: {
      left: '10%',
      right: '10%',
      top: '5%',
      bottom: '15%'
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['00:00', '02:00', '04:00', '06:00', '08:00', '10:00', '12:00', '14:00', '16:00', '18:00', '20:00', '22:00', '24:00']
    },
    yAxis: {
      type: 'value',
      name: '°C',
      nameTextStyle: {
        padding: [0, 0, 0, 30]
      }
    },
    series: [{
      name: '温度',
      type: 'line',
      data: [65, 68, 66, 64, 68, 72, 75, 73, 70, 68, 69, 71, 72],
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: {
        width: 3,
        color: '#409EFF'
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.4)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ])
      },
      itemStyle: {
        color: '#409EFF'
      }
    }]
  }

  telemetryChart.setOption(option)
}

const updateTelemetryData = () => {
  if (!telemetryChart) return

  const baseTemp = 70
  const newData = Array.from({ length: 13 }, () => baseTemp + Math.random() * 10 - 5)

  telemetryChart.setOption({
    series: [{ data: newData }]
  })

  realTimeData[0].value = newData[11].toFixed(1)
}

const loadEvents = () => {
  eventsPagination.total = deviceEvents.value.length
}

const handleBack = () => {
  router.back()
}

const handleEdit = () => {
  ElMessage.info('编辑设备功能开发中')
}

const handleResize = () => {
  if (telemetryChart) {
    telemetryChart.resize()
  }
}

onMounted(() => {
  initTelemetryChart()
  loadEvents()

  refreshTimer = setInterval(() => {
    if (autoRefresh.value) {
      updateTelemetryData()
    }
  }, 5000)

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (telemetryChart) {
    telemetryChart.dispose()
    telemetryChart = null
  }
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
  window.removeEventListener('resize', handleResize)
})

watch(selectedMetric, () => {
  ElMessage.info(`切换到${selectedMetric.value}指标`)
})
</script>

<style lang="scss" scoped>
.device-detail-container {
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
  }
}

.info-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.data-item {
  text-align: center;
  padding: 20px 10px;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 15px;

  .data-label {
    font-size: 14px;
    color: #666;
    margin-bottom: 8px;
  }

  .data-value {
    font-size: 28px;
    font-weight: bold;

    .data-unit {
      font-size: 14px;
      font-weight: normal;
    }
  }
}

.chart-container {
  width: 100%;
  height: 300px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.log-item {
  .log-operator {
    font-weight: bold;
    color: #333;
  }

  .log-action {
    color: #666;
    margin: 4px 0;
  }

  .log-detail {
    font-size: 12px;
    color: #999;
  }
}
</style>
