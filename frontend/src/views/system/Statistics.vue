<template>
  <div class="statistics-page">
    <div class="page-header">
      <div class="header-left">
        <h2>数据统计</h2>
        <p>系统数据分析与统计报告</p>
      </div>
      <div class="header-right">
        <el-button @click="refreshAllData">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-button type="primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
      </div>
    </div>
    
    <!-- 实时数据 -->
    <div class="realtime-section">
      <el-card>
        <template #header>
          <div class="card-header">
            <h3>实时数据</h3>
            <div class="realtime-status">
              <div class="status-dot" :class="realtimeData.systemStatus"></div>
              <span>{{ getStatusText(realtimeData.systemStatus) }}</span>
            </div>
          </div>
        </template>
        
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="realtime-card">
              <div class="realtime-icon online">
                <el-icon><User /></el-icon>
              </div>
              <div class="realtime-content">
                <div class="realtime-number">{{ realtimeData.onlineUsers }}</div>
                <div class="realtime-label">在线用户</div>
              </div>
            </div>
          </el-col>
          
          <el-col :span="6">
            <div class="realtime-card">
              <div class="realtime-icon visits">
                <el-icon><View /></el-icon>
              </div>
              <div class="realtime-content">
                <div class="realtime-number">{{ formatNumber(realtimeData.todayVisits) }}</div>
                <div class="realtime-label">今日访问</div>
              </div>
            </div>
          </el-col>
          
          <el-col :span="6">
            <div class="realtime-card">
              <div class="realtime-icon registrations">
                <el-icon><UserFilled /></el-icon>
              </div>
              <div class="realtime-content">
                <div class="realtime-number">{{ realtimeData.todayRegistrations }}</div>
                <div class="realtime-label">今日注册</div>
              </div>
            </div>
          </el-col>
          
          <el-col :span="6">
            <div class="realtime-card">
              <div class="realtime-icon applications">
                <el-icon><Document /></el-icon>
              </div>
              <div class="realtime-content">
                <div class="realtime-number">{{ realtimeData.todayApplications }}</div>
                <div class="realtime-label">今日申请</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </div>
    
    <!-- 系统概览 -->
    <div class="overview-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="overview-card users">
            <div class="card-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="card-content">
              <div class="card-number">{{ formatNumber(overview.totalUsers) }}</div>
              <div class="card-label">总用户数</div>
              <div class="card-growth" :class="{ positive: overview.userGrowthRate > 0 }">
                {{ formatGrowthRate(overview.userGrowthRate) }}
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
              <div class="card-number">{{ formatNumber(overview.totalJobs) }}</div>
              <div class="card-label">岗位总数</div>
              <div class="card-growth" :class="{ positive: overview.jobGrowthRate > 0 }">
                {{ formatGrowthRate(overview.jobGrowthRate) }}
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
              <div class="card-number">{{ formatNumber(overview.totalApplications) }}</div>
              <div class="card-label">申请总数</div>
              <div class="card-growth" :class="{ positive: overview.applicationGrowthRate > 0 }">
                {{ formatGrowthRate(overview.applicationGrowthRate) }}
              </div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="overview-card companies">
            <div class="card-icon">
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <div class="card-content">
              <div class="card-number">{{ formatNumber(overview.totalCompanies) }}</div>
              <div class="card-label">企业总数</div>
              <div class="card-growth positive">
                +{{ overview.todayNewUsers }}
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 趋势图表 -->
    <div class="trends-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card>
            <StatisticsChart
              title="用户增长趋势"
              chart-type="line"
              :data="userTrendData"
              :x-axis-data="trendDates"
              :series-data="userTrendSeries"
              :time-range-options="timeRangeOptions"
              @time-range-change="handleUserTrendTimeChange"
              @refresh="loadUserTrendData"
            />
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card>
            <StatisticsChart
              title="岗位发布趋势"
              chart-type="bar"
              :data="jobTrendData"
              :x-axis-data="trendDates"
              :colors="['#67C23A']"
              :time-range-options="timeRangeOptions"
              @time-range-change="handleJobTrendTimeChange"
              @refresh="loadJobTrendData"
            />
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 分布图表 -->
    <div class="distribution-section">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card>
            <StatisticsChart
              title="用户类型分布"
              chart-type="pie"
              :data="userTypeDistribution"
              show-legend
              @refresh="loadUserTypeDistribution"
            />
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card>
            <StatisticsChart
              title="薪资分布"
              chart-type="bar"
              :data="salaryDistributionData"
              :x-axis-data="salaryRanges"
              :colors="['#E6A23C']"
              @refresh="loadSalaryDistribution"
            />
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card>
            <StatisticsChart
              title="申请状态分布"
              chart-type="pie"
              :data="applicationStatusDistribution"
              show-legend
              @refresh="loadApplicationStatusDistribution"
            />
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 就业统计 -->
    <div class="employment-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card>
            <template #header>
              <h3>就业率统计</h3>
            </template>
            
            <div class="employment-stats">
              <div class="employment-rate">
                <StatisticsChart
                  chart-type="gauge"
                  :data="[{ value: employmentRate.employmentRate, name: '就业率' }]"
                  height="200px"
                />
              </div>
              
              <div class="employment-details">
                <div class="detail-item">
                  <span class="detail-label">总毕业生数：</span>
                  <span class="detail-value">{{ formatNumber(employmentRate.totalGraduates) }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">已就业人数：</span>
                  <span class="detail-value">{{ formatNumber(employmentRate.employedCount) }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">未就业人数：</span>
                  <span class="detail-value">{{ formatNumber(employmentRate.unemployedCount) }}</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card>
            <template #header>
              <h3>专业就业统计</h3>
            </template>
            
            <div class="major-employment">
              <div v-for="major in majorEmploymentStats" :key="major.major" class="major-item">
                <div class="major-info">
                  <span class="major-name">{{ major.major }}</span>
                  <span class="major-rate">{{ formatPercentage(major.employmentRate) }}</span>
                </div>
                <el-progress 
                  :percentage="major.employmentRate" 
                  :color="getProgressColor(major.employmentRate)"
                  :show-text="false"
                />
                <div class="major-details">
                  <span>{{ major.employedStudents }}/{{ major.totalStudents }}</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 热门数据 -->
    <div class="hot-data-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card>
            <template #header>
              <h3>热门岗位</h3>
            </template>
            
            <div class="hot-jobs">
              <div v-for="(job, index) in hotJobs" :key="job.positionName" class="hot-item">
                <div class="hot-rank">{{ index + 1 }}</div>
                <div class="hot-info">
                  <div class="hot-name">{{ job.positionName }}</div>
                  <div class="hot-company">{{ job.companyName }}</div>
                </div>
                <div class="hot-stats">
                  <div class="hot-stat">
                    <span class="stat-value">{{ job.viewCount }}</span>
                    <span class="stat-label">浏览</span>
                  </div>
                  <div class="hot-stat">
                    <span class="stat-value">{{ job.applicationCount }}</span>
                    <span class="stat-label">申请</span>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card>
            <template #header>
              <h3>活跃企业</h3>
            </template>
            
            <div class="active-companies">
              <div v-for="(company, index) in activeCompanies" :key="company.companyName" class="company-item">
                <div class="company-rank">{{ index + 1 }}</div>
                <div class="company-info">
                  <div class="company-name">{{ company.companyName }}</div>
                  <div class="company-jobs">{{ company.activeJobs }} 个在招岗位</div>
                </div>
                <div class="company-stats">
                  <div class="company-stat">
                    <span class="stat-value">{{ company.totalApplications }}</span>
                    <span class="stat-label">申请数</span>
                  </div>
                  <div class="company-stat">
                    <span class="stat-value">{{ formatPercentage(company.responseRate) }}</span>
                    <span class="stat-label">响应率</span>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Refresh,
  Download,
  User,
  UserFilled,
  View,
  Document,
  Briefcase,
  OfficeBuilding
} from '@element-plus/icons-vue'
import StatisticsChart from '@/components/StatisticsChart.vue'
import * as statisticsApi from '@/api/statistics'
import type {
  SystemOverview,
  TrendData,
  DistributionData,
  EmploymentRateStats,
  MajorEmploymentStats,
  HotJobStats,
  ActiveCompanyStats,
  RealTimeStats
} from '@/api/statistics'

// 响应式数据
const loading = ref(false)

// 实时数据
const realtimeData = reactive<RealTimeStats>({
  timestamp: 0,
  onlineUsers: 0,
  todayVisits: 0,
  todayRegistrations: 0,
  todayApplications: 0,
  systemStatus: 'normal'
})

// 系统概览
const overview = reactive<SystemOverview>({
  totalUsers: 0,
  totalStudents: 0,
  totalCompanies: 0,
  totalJobs: 0,
  totalApplications: 0,
  totalResumes: 0,
  todayNewUsers: 0,
  todayNewJobs: 0,
  todayNewApplications: 0,
  userGrowthRate: 0,
  jobGrowthRate: 0,
  applicationGrowthRate: 0
})

// 趋势数据
const userTrendData = ref<TrendData[]>([])
const jobTrendData = ref<number[]>([])
const trendDates = ref<string[]>([])
const userTrendSeries = ref([
  {
    name: '学生',
    type: 'line',
    data: [] as number[],
    smooth: true
  },
  {
    name: '企业',
    type: 'line',
    data: [] as number[],
    smooth: true
  },
  {
    name: '总计',
    type: 'line',
    data: [] as number[],
    smooth: true
  }
])

// 分布数据
const userTypeDistribution = ref<DistributionData[]>([])
const salaryDistributionData = ref<number[]>([])
const salaryRanges = ref<string[]>([])
const applicationStatusDistribution = ref<DistributionData[]>([])

// 就业数据
const employmentRate = reactive<EmploymentRateStats>({
  totalGraduates: 0,
  employedCount: 0,
  employmentRate: 0,
  unemployedCount: 0
})

const majorEmploymentStats = ref<MajorEmploymentStats[]>([])

// 热门数据
const hotJobs = ref<HotJobStats[]>([])
const activeCompanies = ref<ActiveCompanyStats[]>([])

// 时间范围选项
const timeRangeOptions = [
  { label: '近7天', value: '7' },
  { label: '近30天', value: '30' },
  { label: '近90天', value: '90' }
]

// 定时器
let realtimeTimer: number | null = null

// 格式化函数
const formatNumber = statisticsApi.formatNumber
const formatPercentage = statisticsApi.formatPercentage
const formatGrowthRate = statisticsApi.formatGrowthRate
const getStatusText = statisticsApi.getStatusText

// 获取进度条颜色
const getProgressColor = (percentage: number) => {
  if (percentage >= 90) return '#67c23a'
  if (percentage >= 70) return '#e6a23c'
  return '#f56c6c'
}

// 加载实时数据
const loadRealtimeData = async () => {
  try {
    const response = await statisticsApi.getRealTimeStatistics()
    Object.assign(realtimeData, response.data)
  } catch (error) {
    console.error('加载实时数据失败:', error)
  }
}

// 加载系统概览
const loadSystemOverview = async () => {
  try {
    const response = await statisticsApi.getSystemOverview()
    Object.assign(overview, response.data)
  } catch (error) {
    console.error('加载系统概览失败:', error)
  }
}

// 加载用户趋势数据
const loadUserTrendData = async (days: number = 30) => {
  try {
    const response = await statisticsApi.getUserGrowthTrend(days)
    userTrendData.value = response.data
    
    // 处理图表数据
    trendDates.value = response.data.map(item => item.date)
    userTrendSeries.value[0].data = response.data.map(item => item.students || 0)
    userTrendSeries.value[1].data = response.data.map(item => item.companies || 0)
    userTrendSeries.value[2].data = response.data.map(item => item.total || 0)
  } catch (error) {
    console.error('加载用户趋势数据失败:', error)
  }
}

// 加载岗位趋势数据
const loadJobTrendData = async (days: number = 30) => {
  try {
    const response = await statisticsApi.getJobPublishTrend(days)
    jobTrendData.value = response.data.map(item => item.count || 0)
  } catch (error) {
    console.error('加载岗位趋势数据失败:', error)
  }
}

// 加载用户类型分布
const loadUserTypeDistribution = async () => {
  try {
    const response = await statisticsApi.getUserTypeDistribution()
    userTypeDistribution.value = response.data
  } catch (error) {
    console.error('加载用户类型分布失败:', error)
  }
}

// 加载薪资分布
const loadSalaryDistribution = async () => {
  try {
    const response = await statisticsApi.getSalaryDistribution()
    salaryRanges.value = response.data.map(item => item.range || '')
    salaryDistributionData.value = response.data.map(item => item.count || 0)
  } catch (error) {
    console.error('加载薪资分布失败:', error)
  }
}

// 加载申请状态分布
const loadApplicationStatusDistribution = async () => {
  try {
    const response = await statisticsApi.getApplicationStatusDistribution()
    applicationStatusDistribution.value = response.data
  } catch (error) {
    console.error('加载申请状态分布失败:', error)
  }
}

// 加载就业率统计
const loadEmploymentRateStatistics = async () => {
  try {
    const response = await statisticsApi.getEmploymentRateStatistics()
    Object.assign(employmentRate, response.data)
  } catch (error) {
    console.error('加载就业率统计失败:', error)
  }
}

// 加载专业就业统计
const loadMajorEmploymentStatistics = async () => {
  try {
    const response = await statisticsApi.getMajorEmploymentStatistics()
    majorEmploymentStats.value = response.data
  } catch (error) {
    console.error('加载专业就业统计失败:', error)
  }
}

// 加载热门岗位
const loadHotJobs = async () => {
  try {
    const response = await statisticsApi.getHotJobStatistics(5)
    hotJobs.value = response.data
  } catch (error) {
    console.error('加载热门岗位失败:', error)
  }
}

// 加载活跃企业
const loadActiveCompanies = async () => {
  try {
    const response = await statisticsApi.getActiveCompanyStatistics(5)
    activeCompanies.value = response.data
  } catch (error) {
    console.error('加载活跃企业失败:', error)
  }
}

// 处理用户趋势时间变化
const handleUserTrendTimeChange = (value: string) => {
  loadUserTrendData(parseInt(value))
}

// 处理岗位趋势时间变化
const handleJobTrendTimeChange = (value: string) => {
  loadJobTrendData(parseInt(value))
}

// 刷新所有数据
const refreshAllData = async () => {
  loading.value = true
  
  try {
    await Promise.all([
      loadRealtimeData(),
      loadSystemOverview(),
      loadUserTrendData(),
      loadJobTrendData(),
      loadUserTypeDistribution(),
      loadSalaryDistribution(),
      loadApplicationStatusDistribution(),
      loadEmploymentRateStatistics(),
      loadMajorEmploymentStatistics(),
      loadHotJobs(),
      loadActiveCompanies()
    ])
    
    ElMessage.success('数据刷新成功')
  } catch (error) {
    ElMessage.error('数据刷新失败')
  } finally {
    loading.value = false
  }
}

// 导出报告
const exportReport = () => {
  const params = {
    type: 'comprehensive',
    timestamp: Date.now()
  }
  
  statisticsApi.downloadStatisticsReport(params, '综合统计报告.xlsx')
}

// 启动实时数据定时器
const startRealtimeTimer = () => {
  realtimeTimer = window.setInterval(() => {
    loadRealtimeData()
  }, 30000) // 30秒刷新一次
}

// 停止实时数据定时器
const stopRealtimeTimer = () => {
  if (realtimeTimer) {
    clearInterval(realtimeTimer)
    realtimeTimer = null
  }
}

onMounted(() => {
  refreshAllData()
  startRealtimeTimer()
})

onUnmounted(() => {
  stopRealtimeTimer()
})
</script>

<style lang="scss" scoped>
.statistics-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    margin-bottom: 24px;
    
    .header-left {
      h2 {
        margin: 0 0 8px 0;
        font-size: 24px;
        color: #333;
      }
      
      p {
        margin: 0;
        color: #666;
        font-size: 14px;
      }
    }
    
    .header-right {
      display: flex;
      gap: 12px;
    }
  }
  
  .realtime-section,
  .overview-section,
  .trends-section,
  .distribution-section,
  .employment-section,
  .hot-data-section {
    margin-bottom: 24px;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    h3 {
      margin: 0;
      color: #333;
    }
    
    .realtime-status {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      
      .status-dot {
        width: 8px;
        height: 8px;
        border-radius: 50%;
        
        &.normal {
          background-color: #67c23a;
        }
        
        &.warning {
          background-color: #e6a23c;
        }
        
        &.error {
          background-color: #f56c6c;
        }
      }
    }
  }
  
  .realtime-card {
    display: flex;
    align-items: center;
    padding: 20px;
    border-radius: 8px;
    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    
    .realtime-icon {
      width: 48px;
      height: 48px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 16px;
      
      .el-icon {
        font-size: 20px;
        color: white;
      }
      
      &.online {
        background: #67c23a;
      }
      
      &.visits {
        background: #409eff;
      }
      
      &.registrations {
        background: #e6a23c;
      }
      
      &.applications {
        background: #f56c6c;
      }
    }
    
    .realtime-content {
      .realtime-number {
        font-size: 24px;
        font-weight: 600;
        color: #333;
        line-height: 1;
        margin-bottom: 4px;
      }
      
      .realtime-label {
        font-size: 14px;
        color: #666;
      }
    }
  }
  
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
      
      .card-growth {
        font-size: 12px;
        color: #f56c6c;
        
        &.positive {
          color: #67c23a;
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
    
    &.companies .card-icon {
      background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
    }
  }
  
  .employment-stats {
    display: flex;
    align-items: center;
    gap: 24px;
    
    .employment-rate {
      flex: 1;
    }
    
    .employment-details {
      flex: 1;
      
      .detail-item {
        display: flex;
        justify-content: space-between;
        margin-bottom: 12px;
        
        .detail-label {
          color: #666;
        }
        
        .detail-value {
          font-weight: 600;
          color: #333;
        }
      }
    }
  }
  
  .major-employment {
    .major-item {
      margin-bottom: 20px;
      
      .major-info {
        display: flex;
        justify-content: space-between;
        margin-bottom: 8px;
        
        .major-name {
          font-weight: 500;
          color: #333;
        }
        
        .major-rate {
          font-weight: 600;
          color: #409eff;
        }
      }
      
      .major-details {
        text-align: right;
        font-size: 12px;
        color: #999;
        margin-top: 4px;
      }
    }
  }
  
  .hot-jobs,
  .active-companies {
    .hot-item,
    .company-item {
      display: flex;
      align-items: center;
      padding: 16px 0;
      border-bottom: 1px solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .hot-rank,
      .company-rank {
        width: 32px;
        height: 32px;
        border-radius: 50%;
        background: #409eff;
        color: white;
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: 600;
        margin-right: 16px;
      }
      
      .hot-info,
      .company-info {
        flex: 1;
        
        .hot-name,
        .company-name {
          font-weight: 500;
          color: #333;
          margin-bottom: 4px;
        }
        
        .hot-company,
        .company-jobs {
          font-size: 12px;
          color: #999;
        }
      }
      
      .hot-stats,
      .company-stats {
        display: flex;
        gap: 16px;
        
        .hot-stat,
        .company-stat {
          text-align: center;
          
          .stat-value {
            display: block;
            font-weight: 600;
            color: #333;
            margin-bottom: 2px;
          }
          
          .stat-label {
            font-size: 12px;
            color: #999;
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .statistics-page {
    .page-header {
      flex-direction: column;
      align-items: flex-start;
      gap: 16px;
    }
    
    .realtime-section,
    .overview-section,
    .trends-section,
    .distribution-section,
    .employment-section,
    .hot-data-section {
      .el-col {
        margin-bottom: 16px;
      }
    }
    
    .realtime-card,
    .overview-card {
      padding: 16px;
      
      .realtime-icon,
      .card-icon {
        width: 40px;
        height: 40px;
        margin-right: 12px;
        
        .el-icon {
          font-size: 16px;
        }
      }
      
      .realtime-number,
      .card-number {
        font-size: 20px !important;
      }
    }
    
    .employment-stats {
      flex-direction: column;
      align-items: stretch;
    }
  }
}
</style>

