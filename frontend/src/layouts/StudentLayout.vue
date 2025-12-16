<template>
  <el-container class="student-layout">
    <!-- 侧边栏 -->
    <el-aside :width="sidebarWidth" class="sidebar">
      <div class="logo">
        <el-icon><User /></el-icon>
        <span v-if="!appStore.sidebarCollapsed">学生端</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        :collapse="appStore.sidebarCollapsed"
        router
        unique-opened
      >
        <el-menu-item index="/student/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>工作台</template>
        </el-menu-item>
        
        <el-menu-item index="/student/profile">
          <el-icon><User /></el-icon>
          <template #title>个人信息</template>
        </el-menu-item>
        
        <el-menu-item index="/student/resume">
          <el-icon><Document /></el-icon>
          <template #title>简历管理</template>
        </el-menu-item>
        
        <el-menu-item index="/student/jobs">
          <el-icon><Search /></el-icon>
          <template #title>岗位浏览</template>
        </el-menu-item>
        
        <el-menu-item index="/student/applications">
          <el-icon><List /></el-icon>
          <template #title>申请记录</template>
        </el-menu-item>
        
        <el-menu-item index="/student/favorites">
          <el-icon><Star /></el-icon>
          <template #title>收藏岗位</template>
        </el-menu-item>
        
        <el-menu-item index="/student/interviews">
          <el-icon><ChatDotRound /></el-icon>
          <template #title>面试通知</template>
        </el-menu-item>
        
        <el-menu-item index="/student/recommendations">
          <el-icon><MagicStick /></el-icon>
          <template #title>智能推荐</template>
        </el-menu-item>
        
        <el-menu-item index="/student/practice">
          <el-icon><EditPen /></el-icon>
          <template #title>模拟面试</template>
        </el-menu-item>
        
        <el-menu-item index="/student/presentations">
          <el-icon><VideoCamera /></el-icon>
          <template #title>宣讲会</template>
        </el-menu-item>
        
        <el-menu-item index="/student/notifications">
          <el-icon><Bell /></el-icon>
          <template #title>消息通知</template>
          <el-badge v-if="unreadCount > 0" :value="unreadCount" class="notification-badge" />
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区 -->
    <el-container>
      <!-- 头部 -->
      <el-header class="header">
        <div class="header-left">
          <el-button 
            type="text" 
            @click="appStore.toggleSidebar"
            class="sidebar-toggle"
          >
            <el-icon><Expand v-if="appStore.sidebarCollapsed" /><Fold v-else /></el-icon>
          </el-button>
          
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/student' }">学生端</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentPageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <!-- 搜索 -->
          <div class="search-box">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索岗位..."
              size="small"
              style="width: 200px"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
          
          <!-- 通知 -->
          <el-dropdown @command="handleNotificationCommand" class="notification-dropdown">
            <el-button circle size="small">
              <el-icon><Bell /></el-icon>
              <el-badge v-if="unreadCount > 0" :value="unreadCount" />
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item 
                  v-for="notification in recentNotifications" 
                  :key="notification.id"
                  :command="notification.id"
                  :class="{ 'is-unread': !notification.read }"
                >
                  <div class="notification-item">
                    <div class="notification-title">{{ notification.title }}</div>
                    <div class="notification-time">{{ notification.time }}</div>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided command="viewAll">
                  查看全部消息
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          
          <!-- 主题切换 -->
          <el-button circle size="small" @click="appStore.toggleTheme">
            <el-icon><Sunny v-if="appStore.isDark" /><Moon v-else /></el-icon>
          </el-button>
          
          <!-- 用户信息 -->
          <el-dropdown @command="handleUserCommand" class="user-dropdown">
            <div class="user-info">
              <el-avatar :src="userStore.userAvatar" size="small">
                {{ userStore.userName.charAt(0) || 'U' }}
              </el-avatar>
              <span class="username">{{ userStore.userName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人设置
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>
                  修改密码
                </el-dropdown-item>
                <el-dropdown-item command="help">
                  <el-icon><QuestionFilled /></el-icon>
                  帮助中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 主体内容 -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="400px">
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            placeholder="请输入原密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" :loading="changingPassword" @click="handleChangePassword">
          确定
        </el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  User, Document, Search, List, Star, EditPen, VideoCamera, Bell,
  Expand, Fold, ArrowDown, Lock, QuestionFilled, SwitchButton,
  Sunny, Moon, ChatDotRound, MagicStick, HomeFilled
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import type { NotificationMessage } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

// 响应式数据
const searchKeyword = ref('')
const unreadCount = ref(3)
const showPasswordDialog = ref(false)
const changingPassword = ref(false)
const passwordFormRef = ref<FormInstance>()

// 计算属性
const activeMenu = computed(() => route.path)
const sidebarWidth = computed(() => appStore.sidebarCollapsed ? '64px' : '240px')

const currentPageTitle = computed(() => {
  const titleMap: Record<string, string> = {
    '/student/dashboard': '工作台',
    '/student/profile': '个人信息',
    '/student/resume': '简历管理',
    '/student/jobs': '岗位浏览',
    '/student/applications': '申请记录',
    '/student/favorites': '收藏岗位',
    '/student/interviews': '面试通知',
    '/student/recommendations': '智能推荐',
    '/student/practice': '模拟面试',
    '/student/presentations': '宣讲会',
    '/student/notifications': '消息通知'
  }
  return titleMap[route.path] || '学生端'
})

// 通知数据
const recentNotifications = ref<NotificationMessage[]>([
  {
    id: 1,
    title: '面试通知',
    content: '您申请的前端开发工程师岗位已通过初筛',
    type: 'info',
    time: '2小时前',
    read: false
  },
  {
    id: 2,
    title: '简历被查看',
    content: '腾讯科技有限公司查看了您的简历',
    type: 'success',
    time: '1天前',
    read: false
  },
  {
    id: 3,
    title: '系统通知',
    content: '就业服务平台将于本周末进行系统维护',
    type: 'warning',
    time: '2天前',
    read: true
  }
])

// 修改密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 搜索处理
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/student/jobs',
      query: { keyword: searchKeyword.value }
    })
  }
}

// 通知处理
const handleNotificationCommand = (command: string | number) => {
  if (command === 'viewAll') {
    router.push('/student/notifications')
  } else {
    // 标记单个通知为已读
    const notification = recentNotifications.value.find(n => n.id === command)
    if (notification && !notification.read) {
      notification.read = true
      unreadCount.value--
    }
  }
}

// 用户操作处理
const handleUserCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/student/profile')
      break
    case 'password':
      showPasswordDialog.value = true
      break
    case 'help':
      ElMessage.info('帮助中心功能开发中')
      break
    case 'logout':
      handleLogout()
      break
  }
}

// 修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    changingPassword.value = true
    
    await userStore.changePassword(passwordForm.oldPassword, passwordForm.newPassword)
    
    showPasswordDialog.value = false
    Object.assign(passwordForm, {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    // 跳转到登录页
    router.push('/login')
  } catch (error) {
    console.error('密码修改失败:', error)
  } finally {
    changingPassword.value = false
  }
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await userStore.logout()
    router.push('/login')
  })
}

// 加载未读消息数量
const loadUnreadCount = async () => {
  try {
    // TODO: 调用API获取未读消息数量
    unreadCount.value = recentNotifications.value.filter(n => !n.read).length
  } catch (error) {
    console.error('获取未读消息数量失败:', error)
  }
}

onMounted(() => {
  loadUnreadCount()
})
</script>

<style lang="scss" scoped>
.student-layout {
  height: 100vh;
}

.sidebar {
  background: #304156;
  color: #fff;
  transition: width 0.3s ease;
  
  .logo {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 60px;
    font-size: 18px;
    font-weight: 600;
    border-bottom: 1px solid #434a50;
    
    .el-icon {
      margin-right: 8px;
      font-size: 24px;
    }
  }
  
  .sidebar-menu {
    border: none;
    background: transparent;
    
    :deep(.el-menu-item) {
      color: #bfcbd9;
      
      &:hover {
        background-color: #263445;
        color: #fff;
      }
      
      &.is-active {
        background-color: #409eff;
        color: #fff;
        
        &::before {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          bottom: 0;
          width: 3px;
          background-color: #fff;
        }
      }
    }
    
    :deep(.el-menu-item.is-active .el-icon) {
      color: #fff;
    }
  }
}

.header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  
  .header-left {
    display: flex;
    align-items: center;
    
    .sidebar-toggle {
      margin-right: 16px;
      font-size: 18px;
      
      &:hover {
        background: #f5f7fa;
      }
    }
    
    .breadcrumb {
      font-size: 14px;
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .search-box {
      .el-input {
        :deep(.el-input__wrapper) {
          border-radius: 20px;
        }
      }
    }
    
    .notification-dropdown {
      position: relative;
      
      .el-badge {
        :deep(.el-badge__content) {
          top: 5px;
          right: 5px;
        }
      }
    }
    
    .user-dropdown {
      .user-info {
        display: flex;
        align-items: center;
        gap: 8px;
        cursor: pointer;
        padding: 8px 12px;
        border-radius: 6px;
        transition: background-color 0.3s;
        
        &:hover {
          background: #f5f7fa;
        }
        
        .username {
          font-size: 14px;
          color: #333;
          max-width: 100px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }
    }
  }
}

.main-content {
  background: #f5f5f5;
  padding: 0;
  overflow-y: auto;
}

// 通知下拉菜单样式
:deep(.notification-dropdown .el-dropdown-menu) {
  width: 300px;
  max-height: 400px;
  overflow-y: auto;
  
  .el-dropdown-menu__item {
    height: auto;
    padding: 12px 16px;
    
    &.is-unread {
      background-color: #f0f9ff;
      
      &::before {
        content: '';
        position: absolute;
        left: 8px;
        top: 50%;
        transform: translateY(-50%);
        width: 6px;
        height: 6px;
        border-radius: 50%;
        background-color: #409eff;
      }
    }
    
    .notification-item {
      .notification-title {
        font-size: 14px;
        color: #333;
        margin-bottom: 4px;
        font-weight: 500;
      }
      
      .notification-time {
        font-size: 12px;
        color: #999;
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .header {
    padding: 0 10px;
    
    .header-left {
      .breadcrumb {
        display: none;
      }
    }
    
    .header-right {
      gap: 8px;
      
      .search-box {
        display: none;
      }
      
      .user-info .username {
        display: none;
      }
    }
  }
}

// 过渡动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>