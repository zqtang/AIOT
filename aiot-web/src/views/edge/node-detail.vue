<template>
  <div class="edge-node-detail">
    <div class="page-header">
      <el-button @click="goBack">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h2>边缘节点详情</h2>
      <el-button type="primary" @click="syncNow">
        <el-icon><Refresh /></el-icon> 立即同步
      </el-button>
    </div>

    <el-card class="info-card">
      <div class="info-header">
        <div class="status-badge" :class="nodeData.status.toLowerCase()">
          <span class="status-dot"></span>
          {{ nodeData.status === 'ONLINE' ? '在线' : '离线' }}
        </div>
        <h3>{{ nodeData.nodeName }}</h3>
      </div>

      <el-row :gutter="20" class="info-grid">
        <el-col :span="8">
          <div class="info-item">
            <span class="info-label">节点编码</span>
            <span class="info-value">{{ nodeData.nodeCode }}</span>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <span class="info-label">节点类型</span>
            <span class="info-value">{{ getNodeTypeText(nodeData.nodeType) }}</span>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <span class="info-label">位置</span>
            <span class="info-value">{{ nodeData.location }}</span>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <span class="info-label">IP地址</span>
            <span class="info-value">{{ nodeData.ipAddress }}</span>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <span class="info-label">端口</span>
            <span class="info-value">{{ nodeData.port }}</span>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <span class="info-label">同步状态</span>
            <el-tag :type="getSyncStatusType(nodeData.syncStatus)">
              {{ getSyncStatusText(nodeData.syncStatus) }}
            </el-tag>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <span class="info-label">最后心跳</span>
            <span class="info-value">{{ nodeData.lastHeartbeat }}</span>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <span class="info-label">最后同步</span>
            <span class="info-value">{{ nodeData.lastSyncTime }}</span>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <span class="info-label">创建时间</span>
            <span class="info-value">{{ nodeData.createdTime }}</span>
          </div>
        </el-col>
      </el-row>

      <div class="description-section">
        <span class="info-label">描述</span>
        <p class="description-text">{{ nodeData.description }}</p>
      </div>
    </el-card>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card title="关联设备">
          <el-table :data="deviceList" border>
            <el-table-column prop="deviceName" label="设备名称" />
            <el-table-column prop="deviceCode" label="设备编码" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="scope.row.status === 'ONLINE' ? 'success' : 'danger'">
                  {{ scope.row.status === 'ONLINE' ? '在线' : '离线' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card title="本地规则">
          <el-table :data="ruleList" border>
            <el-table-column prop="ruleName" label="规则名称" />
            <el-table-column prop="ruleType" label="规则类型" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="scope.row.status === 'ENABLED' ? 'success' : 'warning'">
                  {{ scope.row.status === 'ENABLED' ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="syncStatus" label="同步状态">
              <template #default="scope">
                <el-tag :type="getSyncStatusType(scope.row.syncStatus)">
                  {{ getSyncStatusText(scope.row.syncStatus) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card title="同步日志">
      <el-table :data="syncLogList" border>
        <el-table-column prop="time" label="时间" />
        <el-table-column prop="type" label="类型">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'SYNC' ? 'info' : scope.row.type === 'SUCCESS' ? 'success' : 'danger'">
              {{ getLogTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="日志内容" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { ArrowLeft, Refresh } from '@element-plus/icons-vue'
import { ElMessage, useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const nodeData = reactive({
  id: null,
  nodeName: '',
  nodeCode: '',
  nodeType: '',
  ipAddress: '',
  port: 8080,
  status: 'OFFLINE',
  syncStatus: 'SYNCED',
  location: '',
  description: '',
  lastHeartbeat: '-',
  lastSyncTime: '-',
  createdTime: '-'
})

const deviceList = reactive([
  { id: 1, deviceName: '温度传感器-01', deviceCode: 'DEV-001', status: 'ONLINE' },
  { id: 2, deviceName: '湿度传感器-01', deviceCode: 'DEV-002', status: 'ONLINE' },
  { id: 3, deviceName: '压力传感器-01', deviceCode: 'DEV-003', status: 'OFFLINE' }
])

const ruleList = reactive([
  { id: 1, ruleName: '温度异常告警', ruleType: 'THRESHOLD', status: 'ENABLED', syncStatus: 'SYNCED' },
  { id: 2, ruleName: '数据采集规则', ruleType: 'COLLECTION', status: 'ENABLED', syncStatus: 'SYNCED' },
  { id: 3, ruleName: '设备离线检测', ruleType: 'MONITOR', status: 'DISABLED', syncStatus: 'PENDING' }
])

const syncLogList = reactive([
  { time: '2024-01-15 10:30:00', type: 'SUCCESS', message: '规则配置同步成功' },
  { time: '2024-01-15 10:25:00', type: 'SYNC', message: '开始同步设备配置' },
  { time: '2024-01-15 10:20:00', type: 'SUCCESS', message: '遥测数据同步完成' },
  { time: '2024-01-15 09:15:00', type: 'ERROR', message: '同步失败，网络超时' },
  { time: '2024-01-15 09:10:00', type: 'SYNC', message: '开始同步配置' }
])

onMounted(() => {
  const nodeId = route.params.id
  loadNodeDetail(nodeId)
})

const loadNodeDetail = (id) => {
  const mockData = {
    id: parseInt(id),
    nodeName: '车间A边缘节点',
    nodeCode: 'EDGE-001',
    nodeType: 'EDGE_GATEWAY',
    ipAddress: '192.168.1.101',
    port: 8080,
    status: 'ONLINE',
    syncStatus: 'SYNCED',
    location: '车间A',
    description: '负责车间A设备数据采集和本地边缘计算',
    lastHeartbeat: '2024-01-15 10:35:00',
    lastSyncTime: '2024-01-15 10:30:00',
    createdTime: '2024-01-01 08:00:00'
  }
  Object.assign(nodeData, mockData)
}

const goBack = () => {
  router.push('/edge/nodes')
}

const syncNow = () => {
  ElMessage.info('正在同步配置...')
  setTimeout(() => {
    nodeData.syncStatus = 'SYNCED'
    nodeData.lastSyncTime = new Date().toLocaleString()
    ElMessage.success('配置同步成功')
  }, 1500)
}

const getNodeTypeText = (type) => {
  const texts = {
    'GATEWAY': '网关',
    'EDGE_SERVER': '边缘服务器',
    'EDGE_GATEWAY': '边缘网关'
  }
  return texts[type] || type
}

const getSyncStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'SYNCING': 'info',
    'SYNCED': 'success',
    'FAILED': 'danger'
  }
  return types[status] || 'info'
}

const getSyncStatusText = (status) => {
  const texts = {
    'PENDING': '待同步',
    'SYNCING': '同步中',
    'SYNCED': '已同步',
    'FAILED': '同步失败'
  }
  return texts[status] || status
}

const getLogTypeText = (type) => {
  const texts = {
    'SYNC': '同步中',
    'SUCCESS': '成功',
    'ERROR': '错误'
  }
  return texts[type] || type
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.info-card {
  margin-bottom: 20px;
}

.info-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.status-badge {
  display: flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 14px;
  margin-right: 15px;
}

.status-badge.online {
  background: #e8f5e9;
  color: #22c55e;
}

.status-badge.offline {
  background: #ffebee;
  color: #ef4444;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 6px;
  background: currentColor;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.info-grid {
  margin-bottom: 15px;
}

.info-item {
  display: flex;
  flex-direction: column;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
}

.info-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 5px;
}

.info-value {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.description-section {
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.description-text {
  margin: 0;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
  color: #666;
  line-height: 1.6;
}

.el-card {
  margin-bottom: 20px;
}

.el-table {
  margin-bottom: 0;
}
</style>