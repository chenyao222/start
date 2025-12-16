import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import Cookies from 'js-cookie'
import * as authApi from '@/api/auth'
import type { LoginRequest, UserInfo, UserType } from '@/types'

const TOKEN_KEY = 'employment_token'
const USER_INFO_KEY = 'employment_user_info'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>('')
  const userInfo = ref<UserInfo | null>(null)
  const isLoggedIn = ref<boolean>(false)

  // 计算属性
  const userType = computed(() => userInfo.value?.userType)
  const isStudent = computed(() => userType.value === 1)
  const isCompany = computed(() => userType.value === 2)
  const isSchoolAdmin = computed(() => userType.value === 3)
  const isSystemAdmin = computed(() => userType.value === 4)
  const userName = computed(() => userInfo.value?.realName || userInfo.value?.username || '')
  const userAvatar = computed(() => userInfo.value?.avatar || '')

  // 登录
  const login = async (loginData: LoginRequest) => {
    try {
      const response = await authApi.login(loginData)
      
      // 保存token和用户信息
      token.value = response.accessToken
      userInfo.value = response.userInfo
      isLoggedIn.value = true
      
      // 持久化存储
      if (loginData.rememberMe) {
        Cookies.set(TOKEN_KEY, response.accessToken, { expires: 7 })
        Cookies.set(USER_INFO_KEY, JSON.stringify(response.userInfo), { expires: 7 })
      } else {
        Cookies.set(TOKEN_KEY, response.accessToken)
        Cookies.set(USER_INFO_KEY, JSON.stringify(response.userInfo))
      }
      
      ElMessage.success('登录成功')
      return response
    } catch (error) {
      console.error('登录失败:', error)
      throw error
    }
  }

  // 登出
  const logout = async (showMessage = true) => {
    try {
      if (token.value) {
        await authApi.logout()
      }
    } catch (error) {
      console.error('登出请求失败:', error)
    } finally {
      // 清除状态
      token.value = ''
      userInfo.value = null
      isLoggedIn.value = false
      
      // 清除本地存储
      Cookies.remove(TOKEN_KEY)
      Cookies.remove(USER_INFO_KEY)
      
      if (showMessage) {
        ElMessage.success('已退出登录')
      }
    }
  }

  // 检查登录状态
  const checkLoginStatus = async () => {
    const savedToken = Cookies.get(TOKEN_KEY)
    const savedUserInfo = Cookies.get(USER_INFO_KEY)
    
    if (savedToken && savedUserInfo) {
      try {
        // 验证token有效性
        const currentUser = await authApi.getCurrentUser()
        
        token.value = savedToken
        userInfo.value = currentUser
        isLoggedIn.value = true
        
        return true
      } catch (error) {
        console.error('Token验证失败:', error)
        // 清除无效的本地存储
        Cookies.remove(TOKEN_KEY)
        Cookies.remove(USER_INFO_KEY)
        return false
      }
    }
    return false
  }

  // 更新用户信息
  const updateUserInfo = (newUserInfo: Partial<UserInfo>) => {
    if (userInfo.value) {
      userInfo.value = { ...userInfo.value, ...newUserInfo }
      Cookies.set(USER_INFO_KEY, JSON.stringify(userInfo.value))
    }
  }

  // 刷新Token
  const refreshToken = async (refreshTokenValue: string) => {
    try {
      const response = await authApi.refreshToken(refreshTokenValue)
      
      token.value = response.accessToken
      userInfo.value = response.userInfo
      
      Cookies.set(TOKEN_KEY, response.accessToken)
      Cookies.set(USER_INFO_KEY, JSON.stringify(response.userInfo))
      
      return response
    } catch (error) {
      console.error('Token刷新失败:', error)
      await logout(false)
      throw error
    }
  }

  // 修改密码
  const changePassword = async (oldPassword: string, newPassword: string) => {
    try {
      await authApi.changePassword({ oldPassword, newPassword })
      ElMessage.success('密码修改成功，请重新登录')
      await logout(false)
      return true
    } catch (error) {
      console.error('密码修改失败:', error)
      throw error
    }
  }

  // 获取用户权限
  const getUserPermissions = () => {
    const permissions: string[] = []
    
    if (isStudent.value) {
      permissions.push('student:read', 'student:write')
    }
    
    if (isCompany.value) {
      permissions.push('company:read', 'company:write')
    }
    
    if (isSchoolAdmin.value) {
      permissions.push('school:read', 'school:write', 'audit:company', 'audit:position')
    }
    
    if (isSystemAdmin.value) {
      permissions.push('system:read', 'system:write', 'user:manage', 'log:view')
    }
    
    return permissions
  }

  // 检查权限
  const hasPermission = (permission: string) => {
    const permissions = getUserPermissions()
    return permissions.includes(permission)
  }

  // 检查角色
  const hasRole = (roles: UserType | UserType[]) => {
    if (!userType.value) return false
    
    const roleArray = Array.isArray(roles) ? roles : [roles]
    return roleArray.includes(userType.value)
  }

  return {
    // 状态
    token,
    userInfo,
    isLoggedIn,
    
    // 计算属性
    userType,
    isStudent,
    isCompany,
    isSchoolAdmin,
    isSystemAdmin,
    userName,
    userAvatar,
    
    // 方法
    login,
    logout,
    checkLoginStatus,
    updateUserInfo,
    refreshToken,
    changePassword,
    getUserPermissions,
    hasPermission,
    hasRole
  }
})