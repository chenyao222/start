<template>
  <div class="company-layout">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar">
      <div class="sidebar-header">
        <div v-if="!isCollapse" class="logo-section">
          <img src="/logo.png" alt="Logo" class="logo" />
          <span class="title">企业管理中心</span>
        </div>
        <div v-else class="logo-collapsed">
          <img src="/logo.png" alt="Logo" class="logo-mini" />
        </div>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        class="sidebar-menu"
        router
      >
        <el-menu-item index="/company/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>工作台</template>
        </el-menu-item>
        
        <el-menu-item index="/company/profile">
          <el-icon><OfficeBuilding /></el-icon>
          <template #title>企业信息</template>
        </el-menu-item>
        
        <el-sub-menu index="positions">
          <template #title>
            <el-icon><Suitcase /></el-icon>
            <span>招聘管理</span>
          </template>
          <el-menu-item index="/company/positions">
            <el-icon><Document /></el-icon>
            <template #title>岗位管理</template>
          </el-menu-item>
          <el-menu-item index="/company/resumes">
            <el-icon><Files /></el-icon>
            <template #title>简历管理</template>
          </el-menu-item>
          <el-menu-item index="/company/talent-pool">
            <el-icon><UserFilled /></el-icon>
            <template #title>人才库</template>
          </el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="interview">
          <template #title>
            <el-icon><ChatDotRound /></el-icon>
            <span>面试管理</span>
          </template>
          <el-menu-item index="/company/interviews">
            <el-icon><Calendar /></el-icon>
            <template #title>面试安排</template>
          </el-menu-item>
          <el-menu-item index="/company/presentations">
            <el-icon><VideoCamera /></el-icon>
            <template #title>宣讲会</template>
          </el-menu-item>
        </el-sub-menu>
        
        <el-menu-item index="/company/statistics">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>数据统计</template>
        </el-menu-item>
        
        <el-menu-item index="/company/settings">
          <el-icon><Setting /></el-icon>
          <template #title>系统设置</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区 -->
    <el-container class="main-container">
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <el-button
            type="text"
            @click="toggleSidebar"
            class="collapse-btn"
          >
            <el-icon>
              <Expand v-if="isCollapse" />
              <Fold v-else />
            </el-icon>
          </el-button>
          
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item 
              v-for="item in breadcrumbList" 
              :key="item.path"
              :to="item.path"
            >
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <!-- 通知 -->
          <el-badge :value="notificationCount" :hidden="notificationCount === 0" class="notification-badge">
            <el-button type="text" @click="showNotifications">
              <el-icon><Bell /></el-icon>
            </el-button>
          </el-badge>
          
          <!-- 用户菜单 -->
          <el-dropdown @command="handleUserCommand" class="user-dropdown">
            <div class="user-info">
              <el-avatar :src="userInfo.avatar" size="small">
                {{ (userInfo.companyName && userInfo.companyName.charAt(0)) || 'C' }}
              </el-avatar>
              <span class="username">{{ userInfo.companyName || '企业用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  企业信息
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  账户设置
                </el-dropdown-item>
                <el-dropdown-item command="help">
                  <el-icon><QuestionFilled /></el-icon>
                  帮助中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 主要内容 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
    
    <!-- 通知抽屉 -->
    <el-drawer v-model="showNotificationDrawer" title="通知消息" size="400px">
      <div class="notifications-list">
        <div v-for="notification in notifications" :key="notification.id" class="notification-item">
          <div class="notification-header">
            <span class="notification-title">{{ notification.title }}</span>
            <span class="notification-time">{{ notification.time }}</span>
          </div>
          <div class="notification-content">{{ notification.content }}</div>
          <div class="notification-actions">
            <el-button size="small" type="primary" @click="markAsRead(notification)">
              标记已读
            </el-button>
          </div>
        </div>
        
        <el-empty v-if="notifications.length === 0" description="暂无通知" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Odometer,
  OfficeBuilding,
  Suitcase,
  Document,
  Files,
  UserFilled,
  ChatDotRound,
  Calendar,
  VideoCamera,
  DataAnalysis,
  Setting,
  Expand,
  Fold,
  Bell,
  User,
  QuestionFilled,
  SwitchButton,
  ArrowDown
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

// 侧边栏折叠状态
const isCollapse = computed(() => appStore.sidebarCollapsed)

// 当前激活的菜单
const activeMenu = computed(() => route.path)

// 用户信息
const userInfo = computed(() => userStore.userInfo || {})

// 通知相关
const showNotificationDrawer = ref(false)
const notificationCount = ref(3)
const notifications = ref([
  {
    id: 1,
    title: '新的简历投递',
    content: '张三投递了"前端开发工程师"岗位',
    time: '2024-01-15 10:30',
    read: false
  },
  {
    id: 2,
    title: '面试提醒',
    content: '今天下午3点有一场面试，请及时参加',
    time: '2024-01-15 09:00',
    read: false
  },
  {
    id: 3,
    title: '宣讲会报名',
    content: '您的宣讲会已有50人报名参加',
    time: '2024-01-14 16:20',
    read: false
  }
])

// 面包屑导航
const breadcrumbList = computed(() => {
  const pathMap: Record<string, string> = {
    '/company': '企业中心',
    '/company/dashboard': '工作台',
    '/company/profile': '企业信息',
    '/company/positions': '岗位管理',
    '/company/resumes': '简历管理',
    '/company/talent-pool': '人才库',
    '/company/interviews': '面试安排',
    '/company/presentations': '宣讲会',
    '/company/statistics': '数据统计',
    '/company/settings': '系统设置'
  }
  
  const pathSegments = route.path.split('/').filter(Boolean)
  const breadcrumbs = []
  let currentPath = ''
  
  for (const segment of pathSegments) {
    currentPath += `/${segment}`
    const title = pathMap[currentPath]
    if (title) {
      breadcrumbs.push({
        path: currentPath,
        title
      })
    }
  }
  
  return breadcrumbs
})

// 切换侧边栏
const toggleSidebar = () => {
  appStore.toggleSidebar()
}

// 显示通知
const showNotifications = () => {
  showNotificationDrawer.value = true
}

// 标记通知为已读
const markAsRead = (notification: any) => {
  notification.read = true
  notificationCount.value = Math.max(0, notificationCount.value - 1)
  ElMessage.success('已标记为已读')
}

// 处理用户菜单命令
const handleUserCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/company/profile')
      break
    case 'settings':
      router.push('/company/settings')
      break
    case 'help':
      ElMessage.info('帮助中心功能开发中')
      break
    case 'logout':
      handleLogout()
      break
  }
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await userStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  } catch (error) {
    // 用户取消退出
  }
}

onMounted(() => {
  // 初始化数据
})
</script>

<style lang="scss" scoped>
.company-layout {
  display: flex;
  height: 100vh;
  background-color: #f0f2f5;
}

.sidebar {
  background-color: #001529;
  transition: width 0.3s;
  overflow: hidden;
  
  .sidebar-header {
    height: 64px;
    display: flex;
    align-items: center;
    padding: 0 16px;
    border-bottom: 1px solid #1f2937;
    
    .logo-section {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .logo {
        width: 32px;
        height: 32px;
        border-radius: 4px;
      }
      
      .title {
        color: white;
        font-size: 16px;
        font-weight: 600;
        white-space: nowrap;
      }
    }
    
    .logo-collapsed {
      display: flex;
      justify-content: center;
      width: 100%;
      
      .logo-mini {
        width: 32px;
        height: 32px;
        border-radius: 4px;
      }
    }
  }
  
  .sidebar-menu {
    border-right: none;
    background-color: #001529;
    
    :deep(.el-menu-item) {
      color: #bfbfbf;
      
      &:hover {
        background-color: #1890ff;
        color: white;
      }
      
      &.is-active {
        background-color: #1890ff;
        color: white;
      }
    }
    
    :deep(.el-sub-menu) {
      .el-sub-menu__title {
        color: #bfbfbf;
        
        &:hover {
          background-color: #1f2937;
          color: white;
        }
      }
      
      .el-menu-item {
        background-color: #0c1116;
        
        &:hover {
          background-color: #1890ff;
        }
        
        &.is-active {
          background-color: #1890ff;
        }
      }
    }
  }
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: white;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .collapse-btn {
      font-size: 18px;
      color: #666;
      
      &:hover {
        color: #1890ff;
      }
    }
    
    .breadcrumb {
      :deep(.el-breadcrumb__item) {
        .el-breadcrumb__inner {
          color: #666;
          
          &:hover {
            color: #1890ff;
          }
        }
        
        &:last-child {
          .el-breadcrumb__inner {
            color: #333;
            font-weight: 500;
          }
        }
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .notification-badge {
      .el-button {
        font-size: 18px;
        color: #666;
        
        &:hover {
          color: #1890ff;
        }
      }
    }
    
    .user-dropdown {
      .user-info {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 8px 12px;
        border-radius: 4px;
        cursor: pointer;
        transition: background-color 0.3s;
        
        &:hover {
          background-color: #f5f5f5;
        }
        
        .username {
          font-size: 14px;
          color: #333;
        }
        
        .el-icon {
          font-size: 12px;
          color: #666;
        }
      }
    }
  }
}

.main-content {
  padding: 24px;
  background-color: #f0f2f5;
  overflow-y: auto;
}

.notifications-list {
  .notification-item {
    padding: 16px;
    border-bottom: 1px solid #ebeef5;
    
    &:last-child {
      border-bottom: none;
    }
    
    .notification-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;
      
      .notification-title {
        font-weight: 500;
        color: #333;
      }
      
      .notification-time {
        font-size: 12px;
        color: #999;
      }
    }
    
    .notification-content {
      font-size: 14px;
      color: #666;
      line-height: 1.5;
      margin-bottom: 12px;
    }
    
    .notification-actions {
      text-align: right;
    }
  }
}

@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    top: 0;
    left: 0;
    z-index: 1000;
    height: 100vh;
  }
  
  .main-container {
    margin-left: 0;
  }
  
  .header {
    padding: 0 16px;
    
    .header-left {
      gap: 12px;
    }
    
    .breadcrumb {
      display: none;
    }
  }
  
  .main-content {
    padding: 16px;
  }
}
</style>
