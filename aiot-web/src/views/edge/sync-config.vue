<template>
  <div class="sync-config">
    <div class="page-header">
      <h2>配置同步管理</h2>
    </div>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card title="待同步节点">
          <div class="sync-list">
            <div 
              v-for="node in pendingNodes" 
              :key="node.id" 
              class="sync-item"
            >
              <div class="sync-item-header">
                <span class="node-name">{{ node.nodeName }}</span>
                <el-tag type="warning">待同步</el-tag>
              </div>
              <div class="sync-item-info">
                <span>{{ node.nodeCode }}</span>
                <span>{{ node.status === 'ONLINE' ? '在线' : '离线' }}</span>
              </div>
              <div class="sync-item-actions">
                <el-button size="small" @click="syncNode(node.id)">立即同步</el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card title="同步配置">
          <el-form :model="syncConfig" label-width="120px">
            <el-form-item label="同步间隔(秒)">
              <el-input v-model.number="syncConfig.interval" type="number" />
            </el-form-item>
            <el-form-item label="批量大小">
              <el-input v-model.number="syncConfig.batchSize" type="number" />
            </el-form-item>
            <el-form-item label="数据保留天数">
              <el-input v-model.number="syncConfig.retentionDays" type="number" />
            </el-form-item>
            <el-form-item label="自动重试">
              <el-switch v-model="syncConfig.autoRetry" />
            </el-form-item>
            <el-form-item label="最大重试次数">
              <el-input v-model.number="syncConfig.maxRetry" type="number" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveConfig">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <el-card title="同步任务列表">
      <div class="task-tabs">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="进行中" name="running">
            <el-table :data="runningTasks" border>
              <el-table-column prop="taskName" label="任务名称" />
              <el-table-column prop="nodeName" label="目标节点" />
              <el-table-column prop="progress" label="进度">
                <template #default="scope">
                  <el-progress :percentage="scope.row.progress" :show-text="false" />
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态">
                <template #default="scope">
                  <el-tag type="info">同步中</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="startTime" label="开始时间" />
              <el-table-column label="操作">
                <template #default="scope">
                  <el-button size="small" type="danger">取消</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="已完成" name="completed">
            <el-table :data="completedTasks" border>
              <el-table-column prop="taskName" label="任务名称" />
              <el-table-column prop="nodeName" label="目标节点" />
              <el-table-column prop="status" label="状态">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'SUCCESS' ? 'success' : 'danger'">
                    {{ scope.row.status === 'SUCCESS' ? '成功' : '失败' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="startTime" label="开始时间" />
              <el-table-column prop="endTime" label="结束时间" />
              <el-table-column prop="duration" label="耗时" />
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-card>

    <el-card title="缓存数据统计">
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon pending">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ cacheStats.pending }}</div>
            <div class="stat-label">待上传</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon uploaded">
            <el-icon><CheckCircle /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ cacheStats.uploaded }}</div>
            <div class="stat-label">已上传</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon failed">
            <el-icon><XCircle /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ cacheStats.failed }}</div>
            <div class="stat-label">失败</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon total">
            <el-icon><Database /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ cacheStats.total }}</div>
            <div class="stat-label">总计</div>
          </div>
        </div>
      </div>
      <div class="action-buttons">
        <el-button @click="uploadAll">上传全部缓存数据</el-button>
        <el-button @click="retryFailed">重试失败数据</el-button>
        <el-button type="danger" @click="cleanOldData">清理历史数据</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Clock, CheckCircle, XCircle, Database } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('running')

const syncConfig = reactive({
  interval: 300,
  batchSize: 1000,
  retentionDays: 30,
  autoRetry: true,
  maxRetry: 5
})

const pendingNodes = ref([
  { id: 2, nodeName: '车间B边缘节点', nodeCode: 'EDGE-002', status: 'ONLINE' },
  { id: 4, nodeName: '质检区边缘节点', nodeCode: 'EDGE-004', status: 'ONLINE' }
])

const runningTasks = ref([
  { id: 1, taskName: '规则同步', nodeName: '车间B边缘节点', progress: 65, startTime: '2024-01-15 10:35:00' },
  { id: 2, taskName: '配置同步', nodeName: '质检区边缘节点', progress: 30, startTime: '2024-01-15 10:36:00' }
])

const completedTasks = ref([
  { id: 3, taskName: '规则同步', nodeName: '车间A边缘节点', status: 'SUCCESS', startTime: '2024-01-15 10:20:00', endTime: '2024-01-15 10:22:00', duration: '2分钟' },
  { id: 4, taskName: '数据同步', nodeName: '仓储区边缘节点', status: 'FAILED', startTime: '2024-01-15 09:00:00', endTime: '2024-01-15 09:05:00', duration: '5分钟' }
])

const cacheStats = reactive({
  pending: 156,
  uploaded: 2340,
  failed: 8,
  total: 2504
})

const syncNode = (nodeId) => {
  const node = pendingNodes.value.find(n => n.id === nodeId)
  if (node) {
    ElMessage.info(`正在同步节点: ${node.nodeName}`)
    setTimeout(() => {
      pendingNodes.value = pendingNodes.value.filter(n => n.id !== nodeId)
      ElMessage.success(`节点 ${node.nodeName} 同步成功`)
    }, 2000)
  }
}

const saveConfig = () => {
  ElMessage.success('同步配置保存成功')
}

const uploadAll = () => {
  ElMessage.info('正在上传缓存数据...')
  setTimeout(() => {
    cacheStats.uploaded += cacheStats.pending
    cacheStats.pending = 0
    ElMessage.success('缓存数据上传完成')
  }, 1500)
}

const retryFailed = () => {
  ElMessage.info('正在重试失败数据...')
  setTimeout(() => {
    cacheStats.uploaded += cacheStats.failed
    cacheStats.failed = 0
    ElMessage.success('重试完成')
  }, 1000)
}

const cleanOldData = () => {
  ElMessage.info('正在清理历史数据...')
  setTimeout(() => {
    cacheStats.uploaded = 0
    ElMessage.success('历史数据清理完成')
  }, 1000)
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.sync-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.sync-item {
  padding: 15px;
  background: #fff3e0;
  border-radius: 8px;
  border-left: 4px solid #f59e0b;
}

.sync-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.node-name {
  font-weight: 500;
  color: #333;
}

.sync-item-info {
  display: flex;
  gap: 15px;
  font-size: 13px;
  color: #666;
  margin-bottom: 10px;
}

.sync-item-actions {
  display: flex;
  justify-content: flex-end;
}

.task-tabs {
  width: 100%;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
}

.stat-icon.pending {
  background: #fff3e0;
  color: #f59e0b;
}

.stat-icon.uploaded {
  background: #e8f5e9;
  color: #22c55e;
}

.stat-icon.failed {
  background: #ffebee;
  color: #ef4444;
}

.stat-icon.total {
  background: #e3f2fd;
  color: #3b82f6;
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 13px;
  color: #999;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.el-card {
  margin-bottom: 20px;
}
</style>