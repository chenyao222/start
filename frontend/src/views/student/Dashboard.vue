<template>
  <div class="page-container">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <el-card class="welcome-card">
        <div class="welcome-content">
          <div class="welcome-text">
            <h2>欢迎回来，{{ userStore.userName }}！</h2>
            <p>今天是您求职路上的新一天，继续加油！</p>
          </div>
          <div class="welcome-stats">
            <div class="stat-item">
              <div class="stat-number">{{ stats.totalApplications }}</div>
              <div class="stat-label">投递简历</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">{{ stats.interviewInvites }}</div>
              <div class="stat-label">面试邀请</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">{{ stats.favoriteJobs }}</div>
              <div class="stat-label">收藏岗位</div>
            </div>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h3>快捷操作</h3>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="action-card" @click="$router.push('/student/resume')">
            <div class="action-content">
              <el-icon class="action-icon"><Document /></el-icon>
              <h4>管理简历</h4>
              <p>创建和编辑您的简历</p>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="action-card" @click="$router.push('/student/jobs')">
            <div class="action-content">
              <el-icon class="action-icon"><Search /></el-icon>
              <h4>浏览岗位</h4>
              <p>发现适合您的工作机会</p>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="action-card" @click="$router.push('/student/recommendations')">
            <div class="action-content">
              <el-icon class="action-icon"><MagicStick /></el-icon>
              <h4>智能推荐</h4>
              <p>基于您的背景推荐岗位</p>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="action-card" @click="$router.push('/student/practice')">
            <div class="action-content">
              <el-icon class="action-icon"><EditPen /></el-icon>
              <h4>模拟面试</h4>
              <p>提升您的面试技能</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 最新动态 -->
    <el-row :gutter="20">
      <!-- 最新岗位推荐 -->
      <el-col :span="12">
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span>最新岗位推荐</span>
              <el-button type="text" @click="$router.push('/student/recommendations')">查看更多</el-button>
            </div>
          </template>
          
          <div class="job-list">
            <div v-for="job in recommendedJobs" :key="job.id" class="job-item" @click="viewJobDetail(job)">
              <div class="job-info">
                <h4>{{ job.positionName }}</h4>
                <p>{{ job.companyName }} · {{ job.workLocation }}</p>
                <div class="job-tags">
                  <el-tag size="small">{{ job.salaryRange }}</el-tag>
                  <el-tag size="small" type="success">{{ job.matchScore }}% 匹配</el-tag>
                </div>
              </div>
              <div class="job-actions">
                <el-button size="small" type="primary">立即申请</el-button>
              </div>
            </div>
            
            <el-empty v-if="recommendedJobs.length === 0" description="暂无推荐岗位" />
          </div>
        </el-card>
      </el-col>
      
      <!-- 最新通知 -->
      <el-col :span="12">
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span>最新通知</span>
              <el-button type="text" @click="$router.push('/student/notifications')">查看更多</el-button>
            </div>
          </template>
          
          <div class="notification-list">
            <div v-for="notification in recentNotifications" :key="notification.id" class="notification-item">
              <div class="notification-icon">
                <el-icon>
                  <Bell v-if="notification.type === 'interview'" />
                  <Star v-else-if="notification.type === 'favorite'" />
                  <Document v-else />
                </el-icon>
              </div>
              <div class="notification-content">
                <h4>{{ notification.title }}</h4>
                <p>{{ notification.content }}</p>
                <span class="notification-time">{{ notification.time }}</span>
              </div>
              <div class="notification-status">
                <el-badge v-if="!notification.read" is-dot />
              </div>
            </div>
            
            <el-empty v-if="recentNotifications.length === 0" description="暂无新通知" />
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 申请进度 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>最近申请进度</span>
          <el-button type="text" @click="$router.push('/student/applications')">查看全部</el-button>
        </div>
      </template>
      
      <div class="application-timeline">
        <el-timeline>
          <el-timeline-item
            v-for="application in recentApplications"
            :key="application.id"
            :timestamp="application.time"
            :type="getApplicationStatusType(application.status)"
          >
            <div class="timeline-content">
              <h4>{{ application.positionName }}</h4>
              <p>{{ application.companyName }}</p>
              <el-tag :type="getApplicationStatusType(application.status)" size="small">
                {{ getApplicationStatusText(application.status) }}
              </el-tag>
            </div>
          </el-timeline-item>
        </el-timeline>
        
        <el-empty v-if="recentApplications.length === 0" description="暂无申请记录" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Document, Search, MagicStick, EditPen, Bell, Star } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as studentApi from '@/api/student'
import type { JobPosition, NotificationMessage, ApplicationRecord } from '@/types'

const router = useRouter()
const userStore = useUserStore()

// 统计数据
const stats = reactive({
  totalApplications: 0,
  interviewInvites: 0,
  favoriteJobs: 0
})

// 推荐岗位
const recommendedJobs = ref<(JobPosition & { matchScore: number })[]>([])

// 最新通知
const recentNotifications = ref<NotificationMessage[]>([])

// 最近申请
const recentApplications = ref<ApplicationRecord[]>([])

// 获取申请状态类型
const getApplicationStatusType = (status: number) => {
  const map: Record<number, string> = {
    1: 'warning',
    2: 'success',
    3: 'danger',
    4: 'info'
  }
  return map[status] || 'default'
}

// 获取申请状态文本
const getApplicationStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '待审核',
    2: '已通过',
    3: '已拒绝',
    4: '已撤回'
  }
  return map[status] || '未知'
}

// 查看岗位详情
const viewJobDetail = (job: JobPosition) => {
  router.push(`/student/jobs/${job.id}`)
}

// 加载统计数据
const loadStats = async () => {
  try {
    const data = await studentApi.getDashboardStats()
    Object.assign(stats, data)
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载推荐岗位
const loadRecommendedJobs = async () => {
  try {
    const response = await studentApi.getJobRecommendations({ current: 1, size: 5 })
    recommendedJobs.value = response.records
  } catch (error) {
    console.error('加载推荐岗位失败:', error)
  }
}

// 加载最新通知
const loadRecentNotifications = async () => {
  try {
    const response = await studentApi.getNotifications({ current: 1, size: 5 })
    recentNotifications.value = response.records
  } catch (error) {
    console.error('加载通知失败:', error)
  }
}

// 加载最近申请
const loadRecentApplications = async () => {
  try {
    const response = await studentApi.getApplicationList({ current: 1, size: 5 })
    recentApplications.value = response.records
  } catch (error) {
    console.error('加载申请记录失败:', error)
  }
}

onMounted(() => {
  loadStats()
  loadRecommendedJobs()
  loadRecentNotifications()
  loadRecentApplications()
})
</script>

<style lang="scss" scoped>
.welcome-section {
  margin-bottom: 24px;
  
  .welcome-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    
    :deep(.el-card__body) {
      padding: 32px;
    }
    
    .welcome-content {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .welcome-text {
        h2 {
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
      
      .welcome-stats {
        display: flex;
        gap: 32px;
        
        .stat-item {
          text-align: center;
          
          .stat-number {
            font-size: 32px;
            font-weight: 600;
            margin-bottom: 4px;
          }
          
          .stat-label {
            font-size: 14px;
            opacity: 0.8;
          }
        }
      }
    }
  }
}

.quick-actions {
  margin-bottom: 24px;
  
  h3 {
    margin: 0 0 16px 0;
    color: #333;
  }
  
  .action-card {
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    }
    
    .action-content {
      text-align: center;
      padding: 16px;
      
      .action-icon {
        font-size: 48px;
        color: #409eff;
        margin-bottom: 16px;
      }
      
      h4 {
        margin: 0 0 8px 0;
        color: #333;
      }
      
      p {
        margin: 0;
        color: #666;
        font-size: 14px;
      }
    }
  }
}

.content-card {
  margin-bottom: 24px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
  }
  
  .job-list {
    .job-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px 0;
      border-bottom: 1px solid #ebeef5;
      cursor: pointer;
      transition: background-color 0.3s;
      
      &:hover {
        background-color: #f5f7fa;
      }
      
      &:last-child {
        border-bottom: none;
      }
      
      .job-info {
        flex: 1;
        
        h4 {
          margin: 0 0 8px 0;
          color: #333;
        }
        
        p {
          margin: 0 0 8px 0;
          color: #666;
          font-size: 14px;
        }
        
        .job-tags {
          display: flex;
          gap: 8px;
        }
      }
      
      .job-actions {
        margin-left: 16px;
      }
    }
  }
  
  .notification-list {
    .notification-item {
      display: flex;
      align-items: flex-start;
      padding: 16px 0;
      border-bottom: 1px solid #ebeef5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .notification-icon {
        margin-right: 12px;
        margin-top: 4px;
        
        .el-icon {
          font-size: 20px;
          color: #409eff;
        }
      }
      
      .notification-content {
        flex: 1;
        
        h4 {
          margin: 0 0 4px 0;
          font-size: 14px;
          color: #333;
        }
        
        p {
          margin: 0 0 4px 0;
          font-size: 13px;
          color: #666;
          line-height: 1.4;
        }
        
        .notification-time {
          font-size: 12px;
          color: #999;
        }
      }
      
      .notification-status {
        margin-left: 12px;
        margin-top: 8px;
      }
    }
  }
  
  .application-timeline {
    .timeline-content {
      h4 {
        margin: 0 0 4px 0;
        color: #333;
      }
      
      p {
        margin: 0 0 8px 0;
        color: #666;
        font-size: 14px;
      }
    }
  }
}

@media (max-width: 768px) {
  .welcome-content {
    flex-direction: column;
    text-align: center;
    gap: 24px;
  }
  
  .welcome-stats {
    justify-content: center;
  }
  
  .quick-actions {
    .el-col {
      margin-bottom: 16px;
    }
  }
}
</style>
