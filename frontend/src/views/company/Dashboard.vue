<template>
  <div class="dashboard-container">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1>欢迎回来，{{ companyInfo.companyName || '企业用户' }}！</h1>
        <p>今天是 {{ currentDate }}，祝您工作愉快</p>
      </div>
      <div class="welcome-actions">
        <el-button type="primary" @click="$router.push('/company/positions')">
          <el-icon><Plus /></el-icon>
          发布岗位
        </el-button>
        <el-button @click="$router.push('/company/resumes')">
          <el-icon><Files /></el-icon>
          查看简历
        </el-button>
      </div>
    </div>
    
    <!-- 数据统计卡片 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6" :md="6" :lg="6">
          <div class="stat-card">
            <div class="stat-icon positions">
              <el-icon><Suitcase /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ stats.totalPositions }}</div>
              <div class="stat-label">发布岗位</div>
            </div>
          </div>
        </el-col>
        
        <el-col :xs="12" :sm="6" :md="6" :lg="6">
          <div class="stat-card">
            <div class="stat-icon resumes">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ stats.totalResumes }}</div>
              <div class="stat-label">收到简历</div>
            </div>
          </div>
        </el-col>
        
        <el-col :xs="12" :sm="6" :md="6" :lg="6">
          <div class="stat-card">
            <div class="stat-icon interviews">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ stats.totalInterviews }}</div>
              <div class="stat-label">面试安排</div>
            </div>
          </div>
        </el-col>
        
        <el-col :xs="12" :sm="6" :md="6" :lg="6">
          <div class="stat-card">
            <div class="stat-icon talents">
              <el-icon><UserFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ stats.totalTalents }}</div>
              <div class="stat-label">人才库</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 主要内容区域 -->
    <el-row :gutter="20" class="main-content">
      <!-- 左侧内容 -->
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <!-- 最新简历 -->
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">最新简历</span>
              <el-button type="text" @click="$router.push('/company/resumes')">
                查看全部
              </el-button>
            </div>
          </template>
          
          <div class="resume-list">
            <div v-for="resume in recentResumes" :key="resume.id" class="resume-item">
              <div class="resume-avatar">
                <el-avatar size="small">{{ resume.candidateName.charAt(0) }}</el-avatar>
              </div>
              <div class="resume-info">
                <div class="resume-name">{{ resume.candidateName }}</div>
                <div class="resume-position">申请：{{ resume.positionName }}</div>
              </div>
              <div class="resume-meta">
                <div class="resume-time">{{ resume.applyTime }}</div>
                <el-tag :type="getStatusType(resume.status)" size="small">
                  {{ getStatusText(resume.status) }}
                </el-tag>
              </div>
              <div class="resume-actions">
                <el-button size="small" @click="viewResume(resume)">查看</el-button>
              </div>
            </div>
            
            <el-empty v-if="recentResumes.length === 0" description="暂无新简历" />
          </div>
        </el-card>
        
        <!-- 面试安排 -->
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">今日面试</span>
              <el-button type="text" @click="$router.push('/company/interviews')">
                查看全部
              </el-button>
            </div>
          </template>
          
          <div class="interview-list">
            <div v-for="interview in todayInterviews" :key="interview.id" class="interview-item">
              <div class="interview-time">
                <div class="time">{{ interview.time }}</div>
                <div class="duration">{{ interview.duration }}</div>
              </div>
              <div class="interview-info">
                <div class="interview-candidate">{{ interview.candidateName }}</div>
                <div class="interview-position">{{ interview.positionName }}</div>
                <div class="interview-location">{{ interview.location }}</div>
              </div>
              <div class="interview-status">
                <el-tag :type="getInterviewStatusType(interview.status)" size="small">
                  {{ getInterviewStatusText(interview.status) }}
                </el-tag>
              </div>
              <div class="interview-actions">
                <el-button size="small" @click="viewInterview(interview)">详情</el-button>
              </div>
            </div>
            
            <el-empty v-if="todayInterviews.length === 0" description="今日无面试安排" />
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧内容 -->
      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <!-- 快捷操作 -->
        <el-card class="content-card">
          <template #header>
            <span class="card-title">快捷操作</span>
          </template>
          
          <div class="quick-actions">
            <div class="action-item" @click="$router.push('/company/positions')">
              <div class="action-icon">
                <el-icon><Plus /></el-icon>
              </div>
              <div class="action-text">发布岗位</div>
            </div>
            
            <div class="action-item" @click="$router.push('/company/interviews')">
              <div class="action-icon">
                <el-icon><Calendar /></el-icon>
              </div>
              <div class="action-text">安排面试</div>
            </div>
            
            <div class="action-item" @click="$router.push('/company/presentations')">
              <div class="action-icon">
                <el-icon><VideoCamera /></el-icon>
              </div>
              <div class="action-text">创建宣讲会</div>
            </div>
            
            <div class="action-item" @click="$router.push('/company/talent-pool')">
              <div class="action-icon">
                <el-icon><UserFilled /></el-icon>
              </div>
              <div class="action-text">人才库</div>
            </div>
          </div>
        </el-card>
        
        <!-- 系统通知 -->
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">系统通知</span>
              <el-button type="text" @click="viewAllNotifications">
                查看全部
              </el-button>
            </div>
          </template>
          
          <div class="notification-list">
            <div v-for="notification in notifications" :key="notification.id" class="notification-item">
              <div class="notification-icon">
                <el-icon><Bell /></el-icon>
              </div>
              <div class="notification-content">
                <div class="notification-title">{{ notification.title }}</div>
                <div class="notification-time">{{ notification.time }}</div>
              </div>
            </div>
            
            <el-empty v-if="notifications.length === 0" description="暂无通知" />
          </div>
        </el-card>
        
        <!-- 数据趋势 -->
        <el-card class="content-card">
          <template #header>
            <span class="card-title">本月数据</span>
          </template>
          
          <div class="trend-stats">
            <div class="trend-item">
              <div class="trend-label">新增简历</div>
              <div class="trend-value">
                <span class="number">{{ monthlyStats.newResumes }}</span>
                <span class="change positive">+{{ monthlyStats.resumeGrowth }}%</span>
              </div>
            </div>
            
            <div class="trend-item">
              <div class="trend-label">面试完成</div>
              <div class="trend-value">
                <span class="number">{{ monthlyStats.completedInterviews }}</span>
                <span class="change positive">+{{ monthlyStats.interviewGrowth }}%</span>
              </div>
            </div>
            
            <div class="trend-item">
              <div class="trend-label">岗位浏览</div>
              <div class="trend-value">
                <span class="number">{{ monthlyStats.positionViews }}</span>
                <span class="change positive">+{{ monthlyStats.viewGrowth }}%</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Plus,
  Files,
  Suitcase,
  Document,
  Calendar,
  UserFilled,
  VideoCamera,
  Bell
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as companyApi from '@/api/company'

const router = useRouter()
const userStore = useUserStore()

// 企业信息
const companyInfo = computed(() => userStore.userInfo || {})

// 当前日期
const currentDate = computed(() => {
  return new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

// 统计数据
const stats = reactive({
  totalPositions: 12,
  totalResumes: 156,
  totalInterviews: 8,
  totalTalents: 45
})

// 最新简历
const recentResumes = ref([
  {
    id: 1,
    candidateName: '张三',
    positionName: '前端开发工程师',
    applyTime: '2小时前',
    status: 1
  },
  {
    id: 2,
    candidateName: '李四',
    positionName: 'Java开发工程师',
    applyTime: '4小时前',
    status: 1
  },
  {
    id: 3,
    candidateName: '王五',
    positionName: '产品经理',
    applyTime: '6小时前',
    status: 2
  }
])

// 今日面试
const todayInterviews = ref([
  {
    id: 1,
    candidateName: '赵六',
    positionName: 'UI设计师',
    time: '14:00',
    duration: '1小时',
    location: '会议室A',
    status: 2
  },
  {
    id: 2,
    candidateName: '钱七',
    positionName: '后端开发工程师',
    time: '16:30',
    duration: '1小时',
    location: '线上面试',
    status: 1
  }
])

// 系统通知
const notifications = ref([
  {
    id: 1,
    title: '新的简历投递通知',
    time: '10分钟前'
  },
  {
    id: 2,
    title: '面试提醒：今天下午3点',
    time: '1小时前'
  },
  {
    id: 3,
    title: '岗位审核通过通知',
    time: '2小时前'
  }
])

// 月度统计
const monthlyStats = reactive({
  newResumes: 89,
  resumeGrowth: 15,
  completedInterviews: 23,
  interviewGrowth: 8,
  positionViews: 1250,
  viewGrowth: 22
})

// 获取简历状态类型
const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    1: 'warning',
    2: 'success',
    3: 'danger'
  }
  return map[status] || 'default'
}

// 获取简历状态文本
const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '待审核',
    2: '已通过',
    3: '已拒绝'
  }
  return map[status] || '未知'
}

// 获取面试状态类型
const getInterviewStatusType = (status: number) => {
  const map: Record<number, string> = {
    1: 'warning',
    2: 'success',
    3: 'info'
  }
  return map[status] || 'default'
}

// 获取面试状态文本
const getInterviewStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '待确认',
    2: '已确认',
    3: '已完成'
  }
  return map[status] || '未知'
}

// 查看简历
const viewResume = (resume: any) => {
  router.push(`/company/resumes?id=${resume.id}`)
}

// 查看面试
const viewInterview = (interview: any) => {
  router.push(`/company/interviews?id=${interview.id}`)
}

// 查看所有通知
const viewAllNotifications = () => {
  ElMessage.info('通知中心功能开发中')
}

// 加载数据
const loadDashboardData = async () => {
  try {
    // 这里可以调用API获取实际数据
    // const data = await companyApi.getDashboardData()
    // Object.assign(stats, data.stats)
    // recentResumes.value = data.recentResumes
    // todayInterviews.value = data.todayInterviews
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

onMounted(() => {
  loadDashboardData()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .welcome-section {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 12px;
    padding: 32px;
    margin-bottom: 24px;
    color: white;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .welcome-content {
      h1 {
        margin: 0 0 8px 0;
        font-size: 28px;
        font-weight: 600;
      }
      
      p {
        margin: 0;
        font-size: 16px;
        opacity: 0.9;
      }
    }
    
    .welcome-actions {
      display: flex;
      gap: 12px;
      
      .el-button {
        background: rgba(255, 255, 255, 0.2);
        border-color: rgba(255, 255, 255, 0.3);
        color: white;
        
        &:hover {
          background: rgba(255, 255, 255, 0.3);
          border-color: rgba(255, 255, 255, 0.5);
        }
      }
    }
  }
  
  .stats-section {
    margin-bottom: 24px;
    
    .stat-card {
      background: white;
      border-radius: 8px;
      padding: 24px;
      display: flex;
      align-items: center;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      transition: transform 0.3s;
      
      &:hover {
        transform: translateY(-2px);
      }
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
        
        .el-icon {
          font-size: 24px;
          color: white;
        }
        
        &.positions {
          background: linear-gradient(135deg, #667eea, #764ba2);
        }
        
        &.resumes {
          background: linear-gradient(135deg, #f093fb, #f5576c);
        }
        
        &.interviews {
          background: linear-gradient(135deg, #4facfe, #00f2fe);
        }
        
        &.talents {
          background: linear-gradient(135deg, #43e97b, #38f9d7);
        }
      }
      
      .stat-content {
        .stat-number {
          font-size: 32px;
          font-weight: 600;
          color: #333;
          line-height: 1;
          margin-bottom: 4px;
        }
        
        .stat-label {
          font-size: 14px;
          color: #666;
        }
      }
    }
  }
  
  .main-content {
    .content-card {
      margin-bottom: 20px;
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .card-title {
          font-size: 16px;
          font-weight: 600;
          color: #333;
        }
      }
      
      .resume-list {
        .resume-item {
          display: flex;
          align-items: center;
          padding: 16px 0;
          border-bottom: 1px solid #f0f0f0;
          
          &:last-child {
            border-bottom: none;
          }
          
          .resume-avatar {
            margin-right: 12px;
          }
          
          .resume-info {
            flex: 1;
            
            .resume-name {
              font-weight: 500;
              color: #333;
              margin-bottom: 4px;
            }
            
            .resume-position {
              font-size: 14px;
              color: #666;
            }
          }
          
          .resume-meta {
            text-align: center;
            margin-right: 12px;
            
            .resume-time {
              font-size: 12px;
              color: #999;
              margin-bottom: 4px;
            }
          }
        }
      }
      
      .interview-list {
        .interview-item {
          display: flex;
          align-items: center;
          padding: 16px 0;
          border-bottom: 1px solid #f0f0f0;
          
          &:last-child {
            border-bottom: none;
          }
          
          .interview-time {
            width: 80px;
            text-align: center;
            margin-right: 16px;
            
            .time {
              font-size: 16px;
              font-weight: 600;
              color: #333;
            }
            
            .duration {
              font-size: 12px;
              color: #666;
            }
          }
          
          .interview-info {
            flex: 1;
            
            .interview-candidate {
              font-weight: 500;
              color: #333;
              margin-bottom: 4px;
            }
            
            .interview-position {
              font-size: 14px;
              color: #666;
              margin-bottom: 2px;
            }
            
            .interview-location {
              font-size: 12px;
              color: #999;
            }
          }
          
          .interview-status {
            margin-right: 12px;
          }
        }
      }
      
      .quick-actions {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 16px;
        
        .action-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 20px;
          border: 1px solid #e8e8e8;
          border-radius: 8px;
          cursor: pointer;
          transition: all 0.3s;
          
          &:hover {
            border-color: #1890ff;
            background-color: #f0f9ff;
          }
          
          .action-icon {
            width: 48px;
            height: 48px;
            border-radius: 50%;
            background: linear-gradient(135deg, #667eea, #764ba2);
            display: flex;
            align-items: center;
            justify-content: center;
            margin-bottom: 12px;
            
            .el-icon {
              font-size: 20px;
              color: white;
            }
          }
          
          .action-text {
            font-size: 14px;
            color: #333;
          }
        }
      }
      
      .notification-list {
        .notification-item {
          display: flex;
          align-items: center;
          padding: 12px 0;
          border-bottom: 1px solid #f0f0f0;
          
          &:last-child {
            border-bottom: none;
          }
          
          .notification-icon {
            width: 32px;
            height: 32px;
            border-radius: 50%;
            background-color: #f0f9ff;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 12px;
            
            .el-icon {
              font-size: 14px;
              color: #1890ff;
            }
          }
          
          .notification-content {
            flex: 1;
            
            .notification-title {
              font-size: 14px;
              color: #333;
              margin-bottom: 4px;
            }
            
            .notification-time {
              font-size: 12px;
              color: #999;
            }
          }
        }
      }
      
      .trend-stats {
        .trend-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 16px 0;
          border-bottom: 1px solid #f0f0f0;
          
          &:last-child {
            border-bottom: none;
          }
          
          .trend-label {
            font-size: 14px;
            color: #666;
          }
          
          .trend-value {
            display: flex;
            align-items: center;
            gap: 8px;
            
            .number {
              font-size: 18px;
              font-weight: 600;
              color: #333;
            }
            
            .change {
              font-size: 12px;
              padding: 2px 6px;
              border-radius: 4px;
              
              &.positive {
                background-color: #f6ffed;
                color: #52c41a;
              }
              
              &.negative {
                background-color: #fff2f0;
                color: #ff4d4f;
              }
            }
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .welcome-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
    padding: 24px !important;
    
    .welcome-actions {
      width: 100%;
      justify-content: center;
    }
  }
  
  .stats-section {
    .el-col {
      margin-bottom: 16px;
    }
  }
  
  .quick-actions {
    grid-template-columns: 1fr !important;
  }
}
</style>
