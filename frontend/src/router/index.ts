import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import { ElMessage } from 'element-plus'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

// 配置NProgress
NProgress.configure({ 
  showSpinner: false,
  minimum: 0.2,
  easing: 'ease',
  speed: 500
})

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/dashboard'
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: {
        title: '登录',
        requiresAuth: false,
        hideInMenu: true
      }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue'),
      meta: {
        title: '注册',
        requiresAuth: false,
        hideInMenu: true
      }
    },
    {
      path: '/forgot-password',
      name: 'ForgotPassword',
      component: () => import('@/views/ForgotPassword.vue'),
      meta: {
        title: '忘记密码',
        requiresAuth: false,
        hideInMenu: true
      }
    },
    {
      path: '/dashboard',
      name: 'Dashboard',
      component: () => import('@/views/Dashboard.vue'),
      meta: {
        title: '控制台',
        requiresAuth: true,
        icon: 'HomeFilled'
      }
    },
    // 学生端路由
    {
      path: '/student',
      name: 'Student',
      component: () => import('@/layouts/StudentLayout.vue'),
      meta: {
        title: '学生端',
        requiresAuth: true,
        roles: [1]
      },
      children: [
        {
          path: '',
          redirect: '/student/dashboard'
        },
        {
          path: 'dashboard',
          name: 'StudentDashboard',
          component: () => import('@/views/student/Dashboard.vue'),
          meta: { 
            title: '工作台',
            icon: 'HomeFilled'
          }
        },
        {
          path: 'profile',
          name: 'StudentProfile',
          component: () => import('@/views/student/Profile.vue'),
          meta: { 
            title: '个人信息',
            icon: 'User'
          }
        },
        {
          path: 'resume',
          name: 'StudentResume',
          component: () => import('@/views/student/Resume.vue'),
          meta: { 
            title: '简历管理',
            icon: 'Document'
          }
        },
        {
          path: 'resume/create',
          name: 'StudentResumeCreate',
          component: () => import('@/views/student/ResumeEditor.vue'),
          meta: { 
            title: '创建简历',
            hideInMenu: true
          }
        },
        {
          path: 'resume/edit/:id',
          name: 'StudentResumeEdit',
          component: () => import('@/views/student/ResumeEditor.vue'),
          meta: { 
            title: '编辑简历',
            hideInMenu: true
          }
        },
        {
          path: 'jobs',
          name: 'StudentJobs',
          component: () => import('@/views/student/Jobs.vue'),
          meta: { 
            title: '岗位浏览',
            icon: 'Search'
          }
        },
        {
          path: 'jobs/:id',
          name: 'StudentJobDetail',
          component: () => import('@/views/student/JobDetail.vue'),
          meta: { 
            title: '岗位详情',
            hideInMenu: true
          }
        },
        {
          path: 'applications',
          name: 'StudentApplications',
          component: () => import('@/views/student/Applications.vue'),
          meta: { 
            title: '申请记录',
            icon: 'List'
          }
        },
        {
          path: 'favorites',
          name: 'StudentFavorites',
          component: () => import('@/views/student/Favorites.vue'),
          meta: { 
            title: '收藏岗位',
            icon: 'Star'
          }
        },
        {
          path: 'interviews',
          name: 'StudentInterviews',
          component: () => import('@/views/student/Interviews.vue'),
          meta: { 
            title: '面试通知',
            icon: 'ChatDotRound'
          }
        },
        {
          path: 'recommendations',
          name: 'StudentRecommendations',
          component: () => import('@/views/student/Recommendations.vue'),
          meta: { 
            title: '智能推荐',
            icon: 'MagicStick'
          }
        },
        {
          path: 'practice',
          name: 'StudentPractice',
          component: () => import('@/views/student/Practice.vue'),
          meta: { 
            title: '模拟面试',
            icon: 'EditPen'
          }
        },
        {
          path: 'presentations',
          name: 'StudentPresentations',
          component: () => import('@/views/student/Presentations.vue'),
          meta: { 
            title: '宣讲会',
            icon: 'VideoCamera'
          }
        },
        {
          path: 'notifications',
          name: 'StudentNotifications',
          component: () => import('@/views/student/Notifications.vue'),
          meta: { 
            title: '消息通知',
            icon: 'Bell'
          }
        }
      ]
    },
    // 企业端路由
    {
      path: '/company',
      name: 'Company',
      component: () => import('@/layouts/CompanyLayout.vue'),
      meta: {
        title: '企业端',
        requiresAuth: true,
        roles: [2]
      },
      children: [
        {
          path: '',
          redirect: '/company/dashboard'
        },
        {
          path: 'dashboard',
          name: 'CompanyDashboard',
          component: () => import('@/views/company/Dashboard.vue'),
          meta: { 
            title: '工作台',
            icon: 'HomeFilled'
          }
        },
        {
          path: 'profile',
          name: 'CompanyProfile',
          component: () => import('@/views/company/Profile.vue'),
          meta: { 
            title: '企业信息',
            icon: 'OfficeBuilding'
          }
        },
        {
          path: 'positions',
          name: 'CompanyPositions',
          component: () => import('@/views/company/Positions.vue'),
          meta: { 
            title: '岗位管理',
            icon: 'Briefcase'
          }
        },
        {
          path: 'positions/create',
          name: 'CompanyPositionCreate',
          component: () => import('@/views/company/PositionEditor.vue'),
          meta: { 
            title: '发布岗位',
            hideInMenu: true
          }
        },
        {
          path: 'positions/edit/:id',
          name: 'CompanyPositionEdit',
          component: () => import('@/views/company/PositionEditor.vue'),
          meta: { 
            title: '编辑岗位',
            hideInMenu: true
          }
        },
        {
          path: 'resumes',
          name: 'CompanyResumes',
          component: () => import('@/views/company/Resumes.vue'),
          meta: { 
            title: '简历管理',
            icon: 'Document'
          }
        },
        {
          path: 'talent-pool',
          name: 'CompanyTalentPool',
          component: () => import('@/views/company/TalentPool.vue'),
          meta: { 
            title: '人才库',
            icon: 'UserFilled'
          }
        },
        {
          path: 'interviews',
          name: 'CompanyInterviews',
          component: () => import('@/views/company/Interviews.vue'),
          meta: { 
            title: '面试管理',
            icon: 'Calendar'
          }
        },
        {
          path: 'presentations',
          name: 'CompanyPresentations',
          component: () => import('@/views/company/Presentations.vue'),
          meta: { 
            title: '宣讲会管理',
            icon: 'VideoCamera'
          }
        },
        {
          path: 'statistics',
          name: 'CompanyStatistics',
          component: () => import('@/views/company/Statistics.vue'),
          meta: { 
            title: '数据统计',
            icon: 'DataAnalysis'
          }
        }
      ]
    },
    // 学校管理端路由
    {
      path: '/school',
      name: 'School',
      component: () => import('@/layouts/SchoolLayout.vue'),
      meta: {
        title: '学校管理端',
        requiresAuth: true,
        roles: [3]
      },
      children: [
        {
          path: '',
          redirect: '/school/students'
        },
        {
          path: 'students',
          name: 'SchoolStudents',
          component: () => import('@/views/school/Students.vue'),
          meta: { 
            title: '学生管理',
            icon: 'User'
          }
        },
        {
          path: 'companies',
          name: 'SchoolCompanies',
          component: () => import('@/views/school/Companies.vue'),
          meta: { 
            title: '企业审核',
            icon: 'OfficeBuilding'
          }
        },
        {
          path: 'positions',
          name: 'SchoolPositions',
          component: () => import('@/views/school/Positions.vue'),
          meta: { 
            title: '岗位审核',
            icon: 'Briefcase'
          }
        },
        {
          path: 'agreements',
          name: 'SchoolAgreements',
          component: () => import('@/views/school/Agreements.vue'),
          meta: { 
            title: '就业协议',
            icon: 'Document'
          }
        },
        {
          path: 'statistics',
          name: 'SchoolStatistics',
          component: () => import('@/views/school/Statistics.vue'),
          meta: { 
            title: '数据统计',
            icon: 'DataAnalysis'
          }
        },
        {
          path: 'announcements',
          name: 'SchoolAnnouncements',
          component: () => import('@/views/school/Announcements.vue'),
          meta: { 
            title: '公告管理',
            icon: 'Bell'
          }
        }
      ]
    },
    // 系统管理端路由
    {
      path: '/system',
      name: 'System',
      component: () => import('@/layouts/SystemLayout.vue'),
      meta: {
        title: '系统管理端',
        requiresAuth: true,
        roles: [4]
      },
      children: [
        {
          path: '',
          redirect: '/system/users'
        },
        {
          path: 'users',
          name: 'SystemUsers',
          component: () => import('@/views/system/Users.vue'),
          meta: { 
            title: '用户管理',
            icon: 'User'
          }
        },
        {
          path: 'roles',
          name: 'SystemRoles',
          component: () => import('@/views/system/Roles.vue'),
          meta: { 
            title: '角色管理',
            icon: 'Avatar'
          }
        },
        {
          path: 'permissions',
          name: 'SystemPermissions',
          component: () => import('@/views/system/Permissions.vue'),
          meta: { 
            title: '权限管理',
            icon: 'Key'
          }
        },
        {
          path: 'announcements',
          name: 'SystemAnnouncements',
          component: () => import('@/views/system/Announcements.vue'),
          meta: { 
            title: '公告管理',
            icon: 'Bell'
          }
        },
        {
          path: 'logs',
          name: 'SystemLogs',
          component: () => import('@/views/system/Logs.vue'),
          meta: { 
            title: '操作日志',
            icon: 'Document'
          }
        },
        {
          path: 'settings',
          name: 'SystemSettings',
          component: () => import('@/views/system/Settings.vue'),
          meta: { 
            title: '系统设置',
            icon: 'Setting'
          }
        },
        {
          path: 'monitor',
          name: 'SystemMonitor',
          component: () => import('@/views/system/Monitor.vue'),
          meta: { 
            title: '系统监控',
            icon: 'Monitor'
          }
        }
      ]
    },
    // 系统管理端路由
    {
      path: '/system',
      name: 'System',
      component: () => import('@/layouts/SystemLayout.vue'),
      meta: {
        title: '系统管理',
        requiresAuth: true,
        roles: [4] // 系统管理员
      },
      children: [
        {
          path: '',
          redirect: '/system/dashboard'
        },
        {
          path: 'dashboard',
          name: 'SystemDashboard',
          component: () => import('@/views/system/Dashboard.vue'),
          meta: { 
            title: '系统概览',
            icon: 'Odometer'
          }
        },
        // 用户管理
        {
          path: 'users',
          name: 'SystemUsers',
          component: () => import('@/views/system/Users.vue'),
          meta: { 
            title: '用户管理',
            icon: 'User'
          }
        },
        {
          path: 'roles',
          name: 'SystemRoles',
          component: () => import('@/views/system/Roles.vue'),
          meta: { 
            title: '角色管理',
            icon: 'Avatar'
          }
        },
        {
          path: 'permissions',
          name: 'SystemPermissions',
          component: () => import('@/views/system/Permissions.vue'),
          meta: { 
            title: '权限管理',
            icon: 'Key'
          }
        },
        // 内容管理
        {
          path: 'announcements',
          name: 'SystemAnnouncements',
          component: () => import('@/views/system/Announcements.vue'),
          meta: { 
            title: '系统公告',
            icon: 'Bell'
          }
        },
        {
          path: 'logs',
          name: 'SystemLogs',
          component: () => import('@/views/system/OperationLogs.vue'),
          meta: { 
            title: '操作日志',
            icon: 'List'
          }
        },
        // 系统管理
        {
          path: 'config',
          name: 'SystemConfig',
          component: () => import('@/views/system/Config.vue'),
          meta: { 
            title: '系统配置',
            icon: 'Tools'
          }
        },
        {
          path: 'monitor',
          name: 'SystemMonitor',
          component: () => import('@/views/system/Monitor.vue'),
          meta: { 
            title: '系统监控',
            icon: 'Monitor'
          }
        },
        {
          path: 'backup',
          name: 'SystemBackup',
          component: () => import('@/views/system/Backup.vue'),
          meta: { 
            title: '数据备份',
            icon: 'FolderOpened'
          }
        },
        {
          path: 'cache',
          name: 'SystemCache',
          component: () => import('@/views/system/Cache.vue'),
          meta: { 
            title: '缓存管理',
            icon: 'Cpu'
          }
        },
        {
          path: 'jobs',
          name: 'SystemJobs',
          component: () => import('@/views/system/Jobs.vue'),
          meta: { 
            title: '定时任务',
            icon: 'Timer'
          }
        }
      ]
    },
    // 404页面
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/NotFound.vue'),
      meta: {
        title: '页面不存在',
        requiresAuth: false,
        hideInMenu: true
      }
    }
  ]
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  NProgress.start()
  
  const userStore = useUserStore()
  const appStore = useAppStore()
  
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 就业服务平台` : '就业服务平台'
  
  // 设置页面加载状态
  appStore.setPageLoading(true)
  
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    // 如果未登录，先尝试检查登录状态
    if (!userStore.isLoggedIn) {
      const hasValidToken = await userStore.checkLoginStatus()
      if (!hasValidToken) {
        ElMessage.warning('请先登录')
        next('/login')
        return
      }
    }
    
    // 检查角色权限
    if (to.meta.roles && Array.isArray(to.meta.roles)) {
      if (!userStore.hasRole(to.meta.roles)) {
        ElMessage.error('权限不足')
        // 根据用户类型重定向到对应页面
        const redirectPath = getRedirectPath(userStore.userType)
        next(redirectPath)
        return
      }
    }
  }
  
  // 已登录用户访问登录页面，重定向到控制台
  if ((to.path === '/login' || to.path === '/register') && userStore.isLoggedIn) {
    const redirectPath = getRedirectPath(userStore.userType)
    next(redirectPath)
    return
  }
  
  next()
})

router.afterEach(() => {
  NProgress.done()
  
  const appStore = useAppStore()
  appStore.setPageLoading(false)
})

// 根据用户类型获取重定向路径
function getRedirectPath(userType?: number): string {
  switch (userType) {
    case 1:
      return '/student/profile'
    case 2:
      return '/company/profile'
    case 3:
      return '/school/students'
    case 4:
      return '/system/users'
    default:
      return '/dashboard'
  }
}

export default router