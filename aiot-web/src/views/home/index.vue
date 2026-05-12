<template>
  <div class="home-container">
    <!-- 欢迎信息 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1 class="welcome-title">欢迎使用AIOT工业物联网平台</h1>
        <p class="welcome-desc">实时监控、智能分析、高效管理 — 让工业设备连接更简单</p>
      </div>
      <div class="welcome-time">
        <el-icon class="time-icon"><Clock /></el-icon>
        <span>{{ currentTime }}</span>
      </div>
    </div>

    <!-- 统计卡片区域 -->
    <el-row :gutter="20" class="statistics-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="stat in statistics" :key="stat.title">
        <div class="stat-card" :style="{ backgroundColor: stat.color }">
          <div class="stat-icon">
            <el-icon :size="40"><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-title">{{ stat.title }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <div class="quick-entry">
      <h2 class="section-title">
        <el-icon><Flash /></el-icon>
        快捷入口
      </h2>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="entry in quickEntries" :key="entry.path">
          <div class="entry-card" @click="handleEntryClick(entry.path)">
            <div class="entry-icon">
              <el-icon :size="32"><component :is="entry.icon" /></el-icon>
            </div>
            <div class="entry-name">{{ entry.name }}</div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 系统概览 -->
    <div class="system-overview">
      <h2 class="section-title">
        <el-icon><DataLine /></el-icon>
        系统概览
      </h2>
      <el-row :gutter="20">
        <!-- 设备状态分布 -->
        <el-col :xs="24" :md="12">
          <div class="overview-card">
            <div class="card-title">设备状态分布</div>
            <div class="card-content">
              <div class="status-chart" ref="statusChartRef"></div>
            </div>
          </div>
        </el-col>

        <!-- 告警统计 -->
        <el-col :xs="24" :md="12">
          <div class="overview-card">
            <div class="card-title">今日告警统计</div>
            <div class="card-content">
              <div class="alert-list">
                <div class="alert-item" v-for="alert in alertStats" :key="alert.type">
                  <div class="alert-info">
                    <el-icon :size="20" :color="alert.color"><component :is="alert.icon" /></el-icon>
                    <span class="alert-name">{{ alert.name }}</span>
                  </div>
                  <div class="alert-count">{{ alert.count }} <span class="alert-unit">条</span></div>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 最新告警 -->
    <div class="latest-alerts">
      <h2 class="section-title">
        <el-icon><Bell /></el-icon>
        最新告警
      </h2>
      <el-table :data="latestAlerts" stripe style="width: 100%">
        <el-table-column prop="time" label="告警时间" width="180" />
        <el-table-column prop="device" label="设备名称" />
        <el-table-column prop="type" label="告警类型" width="120" />
        <el-table-column prop="level" label="告警级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getAlertLevelType(row.level)" size="small">
              {{ row.level }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="告警信息" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewAlert(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const router = useRouter()

// 当前时间
const currentTime = ref(dayjs().format('YYYY年MM月DD日 HH:mm:ss'))
let timeInterval = null

// 统计数据
const statistics = reactive([
  { title: '设备总数', value: '1,258', icon: 'Monitor', color: '#409EFF' },
  { title: '在线设备', value: '1,086', icon: 'CircleCheck', color: '#67C23A' },
  { title: '离线设备', value: '172', icon: 'CircleClose', color: '#F56C6C' },
  { title: '今日告警', value: '23', icon: 'Warning', color: '#E6A23C' }
])

// 快捷入口
const quickEntries = reactive([
  { name: '设备列表', path: '/device/list', icon: 'List' },
  { name: '监控大屏', path: '/monitor/screen', icon: 'Monitor' },
  { name: '规则配置', path: '/rule/list', icon: 'Setting' },
  { name: '数据报表', path: '/report/index', icon: 'DataAnalysis' },
  { name: '用户管理', path: '/system/user', icon: 'User' },
  { name: 'AI分析', path: '/ai/analysis', icon: 'Cpu' }
])

// 告警统计数据
const alertStats = reactive([
  { name: '紧急告警', count: 3, icon: 'CircleClose', color: '#F56C6C' },
  { name: '重要告警', count: 8, icon: 'Warning', color: '#E6A23C' },
  { name: '一般告警', count: 12, icon: 'InfoFilled', color: '#909399' }
])

// 最新告警列表
const latestAlerts = reactive([
  { time: '2024-01-15 14:30:25', device: '空压机A1', type: '温度异常', level: '紧急', message: '设备温度超过阈值85°C，当前温度92°C' },
  { time: '2024-01-15 14:25:10', device: '注塑机B3', type: '压力异常', level: '重要', message: '工作压力低于设定值0.2MPa' },
  { time: '2024-01-15 14:20:05', device: '传送带C2', type: '振动异常', level: '一般', message: '振动频率超出正常范围' },
  { time: '2024-01-15 14:15:30', device: '烘干机D1', type: '能耗异常', level: '一般', message: '能耗较昨日同期增长15%' },
  { time: '2024-01-15 14:10:15', device: '包装机E2', type: '运行超时', level: '重要', message: '设备连续运行超过8小时' }
])

// 设备状态图表引用
const statusChartRef = ref(null)
let statusChart = null

/**
 * 获取告警级别对应的Tag类型
 */
const getAlertLevelType = (level) => {
  const typeMap = {
    '紧急': 'danger',
    '重要': 'warning',
    '一般': 'info'
  }
  return typeMap[level] || 'info'
}

/**
 * 处理快捷入口点击
 */
const handleEntryClick = (path) => {
  router.push(path)
}

/**
 * 处理查看告警详情
 */
const handleViewAlert = (alert) => {
  console.log('查看告警详情：', alert)
}

/**
 * 初始化设备状态图表
 */
const initStatusChart = () => {
  if (!statusChartRef.value) return

  statusChart = echarts.init(statusChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      top: 'middle'
    },
    series: [
      {
        name: '设备状态',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: 1086, name: '在线', itemStyle: { color: '#67C23A' } },
          { value: 172, name: '离线', itemStyle: { color: '#F56C6C' } }
        ]
      }
    ]
  }

  statusChart.setOption(option)
}

/**
 * 更新当前时间
 */
const updateTime = () => {
  currentTime.value = dayjs().format('YYYY年MM月DD日 HH:mm:ss')
}

onMounted(() => {
  // 启动时钟
  updateTime()
  timeInterval = setInterval(updateTime, 1000)

  // 初始化图表
  initStatusChart()

  // 监听窗口resize事件
  window.addEventListener('resize', () => {
    statusChart && statusChart.resize()
  })
})

onUnmounted(() => {
  // 清除定时器
  if (timeInterval) {
    clearInterval(timeInterval)
  }

  // 销毁图表实例
  if (statusChart) {
    statusChart.dispose()
  }
})
</script>

<style lang="scss" scoped>
.home-container {
  padding: 20px;
}

// 欢迎区域
.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  margin-bottom: 20px;
  color: #fff;

  .welcome-title {
    font-size: 28px;
    font-weight: bold;
    margin: 0 0 10px 0;
  }

  .welcome-desc {
    font-size: 14px;
    margin: 0;
    opacity: 0.9;
  }

  .welcome-time {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
  }
}

// 统计卡片
.statistics-row {
  margin-bottom: 20px;

  .stat-card {
    display: flex;
    align-items: center;
    padding: 25px;
    border-radius: 12px;
    color: #fff;
    margin-bottom: 20px;
    cursor: pointer;
    transition: transform 0.3s;

    &:hover {
      transform: translateY(-5px);
    }

    .stat-icon {
      margin-right: 20px;
      opacity: 0.9;
    }

    .stat-info {
      .stat-value {
        font-size: 32px;
        font-weight: bold;
        line-height: 1;
      }

      .stat-title {
        font-size: 14px;
        margin-top: 8px;
        opacity: 0.9;
      }
    }
  }
}

// 区块标题
.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin: 0 0 20px 0;
  padding-bottom: 10px;
  border-bottom: 2px solid #409EFF;
}

// 快捷入口
.quick-entry {
  margin-bottom: 20px;

  .entry-card {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 30px 20px;
    background-color: #fff;
    border-radius: 12px;
    margin-bottom: 20px;
    cursor: pointer;
    transition: all 0.3s;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);

      .entry-icon {
        color: #409EFF;
      }
    }

    .entry-icon {
      color: #666;
      margin-bottom: 15px;
      transition: color 0.3s;
    }

    .entry-name {
      font-size: 14px;
      color: #333;
    }
  }
}

// 系统概览
.system-overview {
  margin-bottom: 20px;

  .overview-card {
    background-color: #fff;
    border-radius: 12px;
    padding: 20px;
    margin-bottom: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

    .card-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
      margin-bottom: 20px;
      padding-bottom: 10px;
      border-bottom: 1px solid #eee;
    }

    .card-content {
      min-height: 200px;
    }

    .status-chart {
      width: 100%;
      height: 200px;
    }

    .alert-list {
      .alert-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 15px;
        border-radius: 8px;
        margin-bottom: 10px;
        background-color: #f5f7fa;
        transition: background-color 0.3s;

        &:hover {
          background-color: #ecf5ff;
        }

        .alert-info {
          display: flex;
          align-items: center;
          gap: 10px;

          .alert-name {
            font-size: 14px;
            color: #333;
          }
        }

        .alert-count {
          font-size: 24px;
          font-weight: bold;
          color: #333;

          .alert-unit {
            font-size: 12px;
            font-weight: normal;
            color: #999;
          }
        }
      }
    }
  }
}

// 最新告警
.latest-alerts {
  background-color: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}
</style>