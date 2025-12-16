<template>
  <div class="system-dashboard">
    <!-- 系统概览卡片 -->
    <div class="overview-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="overview-card users">
            <div class="card-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="card-content">
              <div class="card-number">{{ systemStats.totalUsers }}</div>
              <div class="card-label">总用户数</div>
              <div class="card-trend">
                <span class="trend-text">较昨日</span>
                <span class="trend-number" :class="{ positive: systemStats.userGrowth > 0 }">
                  {{ systemStats.userGrowth > 0 ? '+' : '' }}{{ systemStats.userGrowth }}
                </span>
              </div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="overview-card jobs">
            <div class="card-icon">
              <el-icon><Briefcase /></el-icon>
            </div>
            <div class="card-content">
              <div class="card-number">{{ systemStats.totalJobs }}</div>
              <div class="card-label">岗位总数</div>
              <div class="card-trend">
                <span class="trend-text">较昨日</span>
                <span class="trend-number" :class="{ positive: systemStats.jobGrowth > 0 }">
                  {{ systemStats.jobGrowth > 0 ? '+' : '' }}{{ systemStats.jobGrowth }}
                </span>
              </div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="overview-card applications">
            <div class="card-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="card-content">
              <div class="card-number">{{ systemStats.totalApplications }}</div>
              <div class="card-label">申请总数</div>
              <div class="card-trend">
                <span class="trend-text">较昨日</span>
                <span class="trend-number" :class="{ positive: systemStats.applicationGrowth > 0 }">
                  {{ systemStats.applicationGrowth > 0 ? '+' : '' }}{{ systemStats.applicationGrowth }}
                </span>
              </div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="overview-card employment">
            <div class="card-icon">
              <el-icon><Trophy /></el-icon>
            </div>
            <div class="card-content">
              <div class="card-number">{{ systemStats.employmentRate }}%</div>
              <div class="card-label">就业率</div>
              <div class="card-trend">
                <span class="trend-text">较上月</span>
                <span class="trend-number" :class="{ positive: systemStats.employmentGrowth > 0 }">
                  {{ systemStats.employmentGrowth > 0 ? '+' : '' }}{{ systemStats.employmentGrowth }}%
                </span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 系统监控 -->
    <div class="monitor-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="monitor-card">
            <template #header>
              <div class="card-header">
                <h3>系统资源监控</h3>
                <el-button size="small" @click="refreshMonitorData">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </template>
            
            <div class="resource-monitors">
              <div class="monitor-item">
                <div class="monitor-label">
                  <el-icon><Cpu /></el-icon>
                  <span>CPU使用率</span>
                </div>
                <div class="monitor-progress">
                  <el-progress 
                    :percentage="monitorData.cpu.usage" 
                    :color="getProgressColor(monitorData.cpu.usage)"
                    :show-text="false"
                  />
                  <span class="progress-text">{{ monitorData.cpu.usage }}%</span>
                </div>
              </div>
              
              <div class="monitor-item">
                <div class="monitor-label">
                  <el-icon><Monitor /></el-icon>
                  <span>内存使用率</span>
                </div>
                <div class="monitor-progress">
                  <el-progress 
                    :percentage="monitorData.memory.usage" 
                    :color="getProgressColor(monitorData.memory.usage)"
                    :show-text="false"
                  />
                  <span class="progress-text">{{ monitorData.memory.usage }}%</span>
                </div>
              </div>
              
              <div class="monitor-item">
                <div class="monitor-label">
                  <el-icon><FolderOpened /></el-icon>
                  <span>磁盘使用率</span>
                </div>
                <div class="monitor-progress">
                  <el-progress 
                    :percentage="monitorData.disk.usage" 
                    :color="getProgressColor(monitorData.disk.usage)"
                    :show-text="false"
                  />
                  <span class="progress-text">{{ monitorData.disk.usage }}%</span>
                </div>
              </div>
              
              <div class="monitor-item">
                <div class="monitor-label">
                  <el-icon><Connection /></el-icon>
                  <span>数据库连接</span>
                </div>
                <div class="monitor-progress">
                  <el-progress 
                    :percentage="(monitorData.database.connections / monitorData.database.maxConnections) * 100" 
                    :color="getProgressColor((monitorData.database.connections / monitorData.database.maxConnections) * 100)"
                    :show-text="false"
                  />
                  <span class="progress-text">{{ monitorData.database.connections }}/{{ monitorData.database.maxConnections }}</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card class="monitor-card">
            <template #header>
              <div class="card-header">
                <h3>实时活动</h3>
                <el-tag :type="getStatusType(systemStatus)" size="small">
                  {{ getStatusText(systemStatus) }}
                </el-tag>
              </div>
            </template>
            
            <div class="activity-list">
              <div v-for="activity in recentActivities" :key="activity.id" class="activity-item">
                <div class="activity-icon" :class="activity.type">
                  <el-icon>
                    <User v-if="activity.type === 'user'" />
                    <Document v-else-if="activity.type === 'application'" />
                    <Briefcase v-else-if="activity.type === 'job'" />
                    <Warning v-else-if="activity.type === 'warning'" />
                    <Check v-else />
                  </el-icon>
                </div>
                <div class="activity-content">
                  <div class="activity-title">{{ activity.title }}</div>
                  <div class="activity-time">{{ activity.time }}</div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 数据图表 -->
    <div class="charts-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <h3>用户增长趋势</h3>
                <el-radio-group v-model="userChartRange" @change="loadUserTrendData">
                  <el-radio-button label="7">近7天</el-radio-button>
                  <el-radio-button label="30">近30天</el-radio-button>
                  <el-radio-button label="90">近90天</el-radio-button>
                </el-radio-group>
              </div>
            </template>
            <div ref="userTrendChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <h3>用户类型分布</h3>
                <el-button size="small" @click="loadUserDistributionData">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </template>
            <div ref="userDistributionChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 系统信息 -->
    <div class="info-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="info-card">
            <template #header>
              <h3>系统信息</h3>
            </template>
            
            <el-descriptions :column="1" border>
              <el-descriptions-item label="系统版本">{{ systemInfo.version }}</el-descriptions-item>
              <el-descriptions-item label="构建时间">{{ systemInfo.buildTime }}</el-descriptions-item>
              <el-descriptions-item label="Java版本">{{ systemInfo.javaVersion }}</el-descriptions-item>
              <el-descriptions-item label="操作系统">{{ systemInfo.osName }} {{ systemInfo.osVersion }}</el-descriptions-item>
              <el-descriptions-item label="CPU核心数">{{ systemInfo.cpuCores }}核</el-descriptions-item>
              <el-descriptions-item label="总内存">{{ systemInfo.totalMemory }}</el-descriptions-item>
              <el-descriptions-item label="系统运行时间">{{ systemInfo.uptime }}</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card class="info-card">
            <template #header>
              <h3>快捷操作</h3>
            </template>
            
            <div class="quick-actions">
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-button type="primary" class="action-btn" @click="goToUserManagement">
                    <el-icon><User /></el-icon>
                    用户管理
                  </el-button>
                </el-col>
                <el-col :span="12">
                  <el-button type="success" class="action-btn" @click="goToAnnouncements">
                    <el-icon><Bell /></el-icon>
                    发布公告
                  </el-button>
                </el-col>
                <el-col :span="12">
                  <el-button type="warning" class="action-btn" @click="goToSystemConfig">
                    <el-icon><Setting /></el-icon>
                    系统配置
                  </el-button>
                </el-col>
                <el-col :span="12">
                  <el-button type="info" class="action-btn" @click="goToBackup">
                    <el-icon><FolderOpened /></el-icon>
                    数据备份
                  </el-button>
                </el-col>
              </el-row>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  User,
  Briefcase,
  Document,
  Trophy,
  Refresh,
  Cpu,
  Monitor,
  FolderOpened,
  Connection,
  Warning,
  Check,
  Bell,
  Setting
} from '@element-plus/icons-vue'
import * as systemApi from '@/api/system'
import type { SystemInfo, SystemMonitor } from '@/types'
import * as echarts from 'echarts'

const router = useRouter()

// 系统统计数据
const systemStats = reactive({
  totalUsers: 12580,
  userGrowth: 125,
  totalJobs: 3420,
  jobGrowth: 45,
  totalApplications: 8760,
  applicationGrowth: 230,
  employmentRate: 85.6,
  employmentGrowth: 2.3
})

// 系统监控数据
const monitorData = reactive<SystemMonitor>({
  cpu: { usage: 45, cores: 8 },
  memory: { total: 16, used: 8.5, free: 7.5, usage: 53 },
  disk: { total: 500, used: 320, free: 180, usage: 64 },
  network: { bytesReceived: 0, bytesSent: 0 },
  database: { connections: 25, maxConnections: 100, queries: 0, slowQueries: 0 },
  redis: { connections: 5, usedMemory: 0, keys: 0, hits: 0, misses: 0 }
})

// 系统状态
const systemStatus = ref('normal') // normal, warning, error

// 最近活动
const recentActivities = ref([
  {
    id: 1,
    type: 'user',
    title: '新用户注册：张三（学生）',
    time: '2分钟前'
  },
  {
    id: 2,
    type: 'application',
    title: '收到新的岗位申请',
    time: '5分钟前'
  },
  {
    id: 3,
    type: 'job',
    title: '企业发布新岗位：前端开发工程师',
    time: '10分钟前'
  },
  {
    id: 4,
    type: 'warning',
    title: '系统内存使用率较高',
    time: '15分钟前'
  },
  {
    id: 5,
    type: 'success',
    title: '数据备份完成',
    time: '1小时前'
  }
])

// 系统信息
const systemInfo = reactive<SystemInfo>({
  version: 'v1.0.0',
  buildTime: '2024-01-15 10:30:00',
  javaVersion: 'OpenJDK 17.0.2',
  osName: 'Linux',
  osVersion: 'Ubuntu 20.04.3 LTS',
  cpuCores: 8,
  totalMemory: '16GB',
  freeMemory: '7.5GB',
  diskSpace: '500GB',
  freeDiskSpace: '180GB',
  uptime: '15天 8小时 32分钟',
  activeUsers: 1250,
  totalUsers: 12580,
  totalJobs: 3420,
  totalApplications: 8760
})

// 图表相关
const userTrendChartRef = ref()
const userDistributionChartRef = ref()
const userChartRange = ref('7')
let userTrendChart: echarts.ECharts | null = null
let userDistributionChart: echarts.ECharts | null = null

// 获取进度条颜色
const getProgressColor = (percentage: number) => {
  if (percentage < 50) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  return '#f56c6c'
}

// 获取状态类型
const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    normal: 'success',
    warning: 'warning',
    error: 'danger'
  }
  return map[status] || 'info'
}

// 获取状态文本
const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    normal: '运行正常',
    warning: '运行警告',
    error: '运行异常'
  }
  return map[status] || '未知状态'
}

// 刷新监控数据
const refreshMonitorData = async () => {
  try {
    const response = await systemApi.getSystemMonitor()
    Object.assign(monitorData, response.data)
    ElMessage.success('监控数据刷新成功')
  } catch (error) {
    console.error('刷新监控数据失败:', error)
    ElMessage.error('刷新监控数据失败')
  }
}

// 初始化用户趋势图表
const initUserTrendChart = () => {
  if (!userTrendChartRef.value) return
  
  userTrendChart = echarts.init(userTrendChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['学生', '企业', '总计']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: []
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '学生',
        type: 'line',
        data: [],
        smooth: true,
        itemStyle: { color: '#409EFF' }
      },
      {
        name: '企业',
        type: 'line',
        data: [],
        smooth: true,
        itemStyle: { color: '#67C23A' }
      },
      {
        name: '总计',
        type: 'line',
        data: [],
        smooth: true,
        itemStyle: { color: '#E6A23C' }
      }
    ]
  }
  
  userTrendChart.setOption(option)
}

// 初始化用户分布图表
const initUserDistributionChart = () => {
  if (!userDistributionChartRef.value) return
  
  userDistributionChart = echarts.init(userDistributionChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '用户类型',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '18',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: []
      }
    ]
  }
  
  userDistributionChart.setOption(option)
}

// 加载用户趋势数据
const loadUserTrendData = async () => {
  try {
    // 模拟数据
    const dates = []
    const studentData = []
    const companyData = []
    const totalData = []
    
    const days = parseInt(userChartRange.value)
    for (let i = days - 1; i >= 0; i--) {
      const date = new Date()
      date.setDate(date.getDate() - i)
      dates.push(date.toLocaleDateString())
      
      studentData.push(Math.floor(Math.random() * 100) + 50)
      companyData.push(Math.floor(Math.random() * 30) + 10)
      totalData.push(studentData[studentData.length - 1] + companyData[companyData.length - 1])
    }
    
    if (userTrendChart) {
      userTrendChart.setOption({
        xAxis: { data: dates },
        series: [
          { data: studentData },
          { data: companyData },
          { data: totalData }
        ]
      })
    }
  } catch (error) {
    console.error('加载用户趋势数据失败:', error)
  }
}

// 加载用户分布数据
const loadUserDistributionData = async () => {
  try {
    // 模拟数据
    const data = [
      { value: 8500, name: '学生' },
      { value: 3200, name: '企业' },
      { value: 680, name: '学校管理员' },
      { value: 200, name: '系统管理员' }
    ]
    
    if (userDistributionChart) {
      userDistributionChart.setOption({
        series: [{ data }]
      })
    }
  } catch (error) {
    console.error('加载用户分布数据失败:', error)
  }
}

// 快捷操作
const goToUserManagement = () => {
  router.push('/system/users')
}

const goToAnnouncements = () => {
  router.push('/system/announcements')
}

const goToSystemConfig = () => {
  router.push('/system/config')
}

const goToBackup = () => {
  router.push('/system/backup')
}

// 加载系统信息
const loadSystemInfo = async () => {
  try {
    const response = await systemApi.getSystemInfo()
    Object.assign(systemInfo, response.data)
  } catch (error) {
    console.error('加载系统信息失败:', error)
  }
}

onMounted(() => {
  loadSystemInfo()
  refreshMonitorData()
  
  nextTick(() => {
    initUserTrendChart()
    initUserDistributionChart()
    loadUserTrendData()
    loadUserDistributionData()
  })
  
  // 定期刷新监控数据
  setInterval(refreshMonitorData, 30000) // 30秒刷新一次
})
</script>

<style lang="scss" scoped>
.system-dashboard {
  .overview-section {
    margin-bottom: 24px;
    
    .overview-card {
      background: white;
      border-radius: 8px;
      padding: 24px;
      display: flex;
      align-items: center;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      transition: transform 0.3s, box-shadow 0.3s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
      }
      
      .card-icon {
        width: 64px;
        height: 64px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 20px;
        
        .el-icon {
          font-size: 28px;
          color: white;
        }
      }
      
      .card-content {
        flex: 1;
        
        .card-number {
          font-size: 32px;
          font-weight: 600;
          color: #333;
          line-height: 1;
          margin-bottom: 8px;
        }
        
        .card-label {
          font-size: 14px;
          color: #666;
          margin-bottom: 8px;
        }
        
        .card-trend {
          display: flex;
          align-items: center;
          gap: 8px;
          
          .trend-text {
            font-size: 12px;
            color: #999;
          }
          
          .trend-number {
            font-size: 12px;
            color: #f56c6c;
            
            &.positive {
              color: #67c23a;
            }
          }
        }
      }
      
      &.users .card-icon {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      
      &.jobs .card-icon {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      
      &.applications .card-icon {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
      
      &.employment .card-icon {
        background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      }
    }
  }
  
  .monitor-section,
  .charts-section,
  .info-section {
    margin-bottom: 24px;
    
    .monitor-card,
    .chart-card,
    .info-card {
      height: 100%;
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        h3 {
          margin: 0;
          color: #333;
          font-size: 16px;
        }
      }
    }
  }
  
  .resource-monitors {
    .monitor-item {
      display: flex;
      align-items: center;
      margin-bottom: 20px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .monitor-label {
        display: flex;
        align-items: center;
        gap: 8px;
        width: 120px;
        font-size: 14px;
        color: #333;
        
        .el-icon {
          color: #409eff;
        }
      }
      
      .monitor-progress {
        flex: 1;
        display: flex;
        align-items: center;
        gap: 12px;
        
        .el-progress {
          flex: 1;
        }
        
        .progress-text {
          font-size: 14px;
          color: #666;
          min-width: 50px;
          text-align: right;
        }
      }
    }
  }
  
  .activity-list {
    max-height: 300px;
    overflow-y: auto;
    
    .activity-item {
      display: flex;
      align-items: flex-start;
      padding: 12px 0;
      border-bottom: 1px solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .activity-icon {
        width: 32px;
        height: 32px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 12px;
        
        .el-icon {
          font-size: 14px;
          color: white;
        }
        
        &.user {
          background: #409eff;
        }
        
        &.application {
          background: #67c23a;
        }
        
        &.job {
          background: #e6a23c;
        }
        
        &.warning {
          background: #f56c6c;
        }
        
        &.success {
          background: #67c23a;
        }
      }
      
      .activity-content {
        flex: 1;
        
        .activity-title {
          font-size: 14px;
          color: #333;
          margin-bottom: 4px;
        }
        
        .activity-time {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
  
  .chart-container {
    height: 300px;
  }
  
  .quick-actions {
    .action-btn {
      width: 100%;
      height: 60px;
      margin-bottom: 16px;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      
      .el-icon {
        font-size: 20px;
      }
    }
  }
}

@media (max-width: 768px) {
  .system-dashboard {
    .overview-section {
      .el-col {
        margin-bottom: 16px;
      }
      
      .overview-card {
        padding: 16px;
        
        .card-icon {
          width: 48px;
          height: 48px;
          margin-right: 16px;
          
          .el-icon {
            font-size: 20px;
          }
        }
        
        .card-number {
          font-size: 24px !important;
        }
      }
    }
    
    .monitor-section,
    .charts-section,
    .info-section {
      .el-col {
        margin-bottom: 16px;
      }
    }
    
    .resource-monitors {
      .monitor-item {
        flex-direction: column;
        align-items: flex-start;
        gap: 8px;
        
        .monitor-label {
          width: auto;
        }
        
        .monitor-progress {
          width: 100%;
        }
      }
    }
    
    .chart-container {
      height: 250px;
    }
  }
}
</style>
