<template>
  <div class="system-layout">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar">
      <div class="logo-container">
        <div class="logo">
          <img v-if="!isCollapse" src="/logo.png" alt="Logo" class="logo-img" />
          <span v-if="!isCollapse" class="logo-text">就业服务平台</span>
          <img v-else src="/logo-mini.png" alt="Logo" class="logo-mini" />
        </div>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/system/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>系统概览</template>
        </el-menu-item>
        
        <el-sub-menu index="user-management">
          <template #title>
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </template>
          <el-menu-item index="/system/users">
            <el-icon><UserFilled /></el-icon>
            <template #title>用户列表</template>
          </el-menu-item>
          <el-menu-item index="/system/roles">
            <el-icon><Avatar /></el-icon>
            <template #title>角色管理</template>
          </el-menu-item>
          <el-menu-item index="/system/permissions">
            <el-icon><Key /></el-icon>
            <template #title>权限管理</template>
          </el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="content-management">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>内容管理</span>
          </template>
          <el-menu-item index="/system/announcements">
            <el-icon><Bell /></el-icon>
            <template #title>系统公告</template>
          </el-menu-item>
          <el-menu-item index="/system/logs">
            <el-icon><List /></el-icon>
            <template #title>操作日志</template>
          </el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="system-management">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/config">
            <el-icon><Tools /></el-icon>
            <template #title>系统配置</template>
          </el-menu-item>
          <el-menu-item index="/system/monitor">
            <el-icon><Monitor /></el-icon>
            <template #title>系统监控</template>
          </el-menu-item>
          <el-menu-item index="/system/backup">
            <el-icon><FolderOpened /></el-icon>
            <template #title>数据备份</template>
          </el-menu-item>
          <el-menu-item index="/system/cache">
            <el-icon><Cpu /></el-icon>
            <template #title>缓存管理</template>
          </el-menu-item>
          <el-menu-item index="/system/jobs">
            <el-icon><Timer /></el-icon>
            <template #title>定时任务</template>
          </el-menu-item>
        </el-sub-menu>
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
            <el-breadcrumb-item :to="{ path: '/system/dashboard' }">系统管理</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbList" :key="item.path" :to="{ path: item.path }">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <!-- 系统状态指示器 -->
          <div class="system-status">
            <el-tooltip content="系统运行状态" placement="bottom">
              <div class="status-indicator">
                <div class="status-dot" :class="systemStatus"></div>
                <span class="status-text">{{ systemStatusText }}</span>
              </div>
            </el-tooltip>
          </div>
          
          <!-- 通知 -->
          <el-dropdown @command="handleNotificationCommand">
            <div class="notification-btn">
              <el-badge :value="unreadCount" :hidden="unreadCount === 0">
                <el-icon><Bell /></el-icon>
              </el-badge>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="view-all">
                  <div class="notification-header">
                    <span>通知消息</span>
                    <el-badge :value="unreadCount" class="notification-badge" />
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided v-for="notification in recentNotifications" :key="notification.id">
                  <div class="notification-item">
                    <div class="notification-title">{{ notification.title }}</div>
                    <div class="notification-time">{{ notification.time }}</div>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item command="view-all" divided>
                  <div class="view-all">查看全部</div>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          
          <!-- 用户信息 -->
          <el-dropdown @command="handleUserCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userInfo.avatar">
                {{ getUserInitial(userInfo) }}
              </el-avatar>
              <span class="username">{{ userInfo.realName || userInfo.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人资料
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  账户设置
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
      
      <!-- 页面内容 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  Odometer,
  User,
  UserFilled,
  Avatar,
  Key,
  Document,
  Bell,
  List,
  Setting,
  Tools,
  Monitor,
  FolderOpened,
  Cpu,
  Timer,
  Expand,
  Fold,
  ArrowDown,
  SwitchButton
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import type { NotificationMessage } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

// 侧边栏折叠状态
const isCollapse = computed(() => appStore.sidebar.collapsed)

// 当前激活的菜单
const activeMenu = computed(() => route.path)

// 用户信息
const userInfo = computed(() => userStore.userInfo)

// 系统状态
const systemStatus = ref('normal') // normal, warning, error
const systemStatusText = computed(() => {
  const statusMap = {
    normal: '正常',
    warning: '警告',
    error: '异常'
  }
  return statusMap[systemStatus.value as keyof typeof statusMap] || '未知'
})

// 通知相关
const unreadCount = ref(5)
const recentNotifications = ref<NotificationMessage[]>([
  {
    id: 1,
    title: '系统维护通知',
    content: '系统将于今晚22:00-24:00进行维护',
    type: 'warning',
    time: '2小时前',
    read: false
  },
  {
    id: 2,
    title: '新用户注册',
    content: '有3个新用户完成注册',
    type: 'info',
    time: '5小时前',
    read: false
  },
  {
    id: 3,
    title: '数据备份完成',
    content: '今日数据备份已完成',
    type: 'success',
    time: '1天前',
    read: false
  }
])

// 面包屑导航
const breadcrumbList = computed(() => {
  const pathArray = route.path.split('/').filter(item => item)
  const breadcrumbs = []
  
  // 根据路径生成面包屑
  if (pathArray.length > 2) {
    const routeMap: Record<string, string> = {
      'users': '用户列表',
      'roles': '角色管理',
      'permissions': '权限管理',
      'announcements': '系统公告',
      'logs': '操作日志',
      'config': '系统配置',
      'monitor': '系统监控',
      'backup': '数据备份',
      'cache': '缓存管理',
      'jobs': '定时任务'
    }
    
    const currentPage = pathArray[pathArray.length - 1]
    if (routeMap[currentPage]) {
      breadcrumbs.push({
        path: route.path,
        title: routeMap[currentPage]
      })
    }
  }
  
  return breadcrumbs
})

// 切换侧边栏
const toggleSidebar = () => {
  appStore.toggleSidebar()
}

// 处理通知命令
const handleNotificationCommand = (command: string) => {
  switch (command) {
    case 'view-all':
      router.push('/system/notifications')
      break
  }
}

// 处理用户命令
const handleUserCommand = async (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/system/profile')
      break
    case 'settings':
      router.push('/system/settings')
      break
    case 'logout':
      await handleLogout()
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
    ElMessage.success('退出登录成功')
    router.push('/login')
  } catch (error) {
    // 用户取消操作
  }
}

// 监听系统状态
const checkSystemStatus = () => {
  // 这里可以调用API检查系统状态
  // 模拟系统状态检查
  const statuses = ['normal', 'warning', 'error']
  const randomStatus = statuses[Math.floor(Math.random() * statuses.length)]
  systemStatus.value = randomStatus
}

// 加载通知数据
const loadNotifications = () => {
  // 这里可以调用API加载通知数据
  // 模拟数据已在上面定义
}

// 获取用户头像首字母
const getUserInitial = (user: any) => {
  if (user.realName && user.realName.charAt(0)) {
    return user.realName.charAt(0)
  }
  if (user.username && user.username.charAt(0)) {
    return user.username.charAt(0)
  }
  return 'U'
}

onMounted(() => {
  checkSystemStatus()
  loadNotifications()
  
  // 定期检查系统状态
  setInterval(checkSystemStatus, 30000) // 30秒检查一次
})

// 监听路由变化，更新面包屑
watch(() => route.path, () => {
  // 路由变化时的处理逻辑
})
</script>

<style lang="scss" scoped>
.system-layout {
  height: 100vh;
  display: flex;
  
  .sidebar {
    background-color: #304156;
    transition: width 0.3s;
    overflow: hidden;
    
    .logo-container {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-bottom: 1px solid #434a50;
      
      .logo {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .logo-img {
          height: 32px;
          width: auto;
        }
        
        .logo-mini {
          height: 32px;
          width: 32px;
        }
        
        .logo-text {
          color: #fff;
          font-size: 16px;
          font-weight: 600;
        }
      }
    }
    
    .sidebar-menu {
      border: none;
      height: calc(100vh - 60px);
      overflow-y: auto;
      
      &:not(.el-menu--collapse) {
        width: 240px;
      }
    }
  }
  
  .main-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    
    .header {
      background: #fff;
      border-bottom: 1px solid #e4e7ed;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 20px;
      height: 60px;
      
      .header-left {
        display: flex;
        align-items: center;
        gap: 20px;
        
        .collapse-btn {
          font-size: 18px;
          color: #5a5e66;
          
          &:hover {
            color: #409eff;
          }
        }
        
        .breadcrumb {
          font-size: 14px;
        }
      }
      
      .header-right {
        display: flex;
        align-items: center;
        gap: 20px;
        
        .system-status {
          .status-indicator {
            display: flex;
            align-items: center;
            gap: 6px;
            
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
            
            .status-text {
              font-size: 12px;
              color: #606266;
            }
          }
        }
        
        .notification-btn {
          cursor: pointer;
          font-size: 18px;
          color: #5a5e66;
          
          &:hover {
            color: #409eff;
          }
        }
        
        .user-info {
          display: flex;
          align-items: center;
          gap: 8px;
          cursor: pointer;
          padding: 8px 12px;
          border-radius: 4px;
          transition: background-color 0.3s;
          
          &:hover {
            background-color: #f5f7fa;
          }
          
          .username {
            font-size: 14px;
            color: #303133;
          }
          
          .el-icon {
            font-size: 12px;
            color: #909399;
          }
        }
      }
    }
    
    .main-content {
      background-color: #f0f2f5;
      padding: 20px;
      overflow-y: auto;
    }
  }
}

// 通知下拉菜单样式
:deep(.el-dropdown-menu) {
  .notification-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
    
    .notification-badge {
      margin-left: 8px;
    }
  }
  
  .notification-item {
    .notification-title {
      font-size: 14px;
      color: #303133;
      margin-bottom: 4px;
    }
    
    .notification-time {
      font-size: 12px;
      color: #909399;
    }
  }
  
  .view-all {
    text-align: center;
    color: #409eff;
    font-size: 14px;
  }
}

@media (max-width: 768px) {
  .system-layout {
    .sidebar {
      position: fixed;
      top: 0;
      left: 0;
      height: 100vh;
      z-index: 1000;
    }
    
    .main-container {
      margin-left: 0;
      
      .header {
        padding: 0 16px;
        
        .header-left {
          gap: 12px;
        }
        
        .header-right {
          gap: 12px;
          
          .username {
            display: none;
          }
        }
      }
      
      .main-content {
        padding: 16px;
      }
    }
  }
}
</style>
