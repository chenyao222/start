import { request } from '@/utils/request'
import type { LoginRequest, LoginResponse, UserInfo, RegisterRequest } from '@/types'

// 用户登录
export function login(data: LoginRequest): Promise<LoginResponse> {
  return request.post('/auth/login', data)
}

// 用户注册
export function register(data: RegisterRequest): Promise<void> {
  return request.post('/auth/register', data)
}

// 用户登出
export function logout(): Promise<void> {
  return request.post('/auth/logout')
}

// 刷新Token
export function refreshToken(refreshToken: string): Promise<LoginResponse> {
  return request.post('/auth/refresh', { refreshToken })
}

// 获取当前用户信息
export function getCurrentUser(): Promise<UserInfo> {
  return request.get('/auth/user/info')
}

// 修改密码
export function changePassword(data: {
  oldPassword: string
  newPassword: string
}): Promise<void> {
  return request.post('/auth/change-password', data)
}

// 发送短信验证码
export function sendSmsCode(data: {
  phone: string
  type: number
}): Promise<void> {
  return request.post('/auth/sms/send', data)
}

// 验证短信验证码
export function verifySmsCode(data: {
  phone: string
  code: string
  type: number
}): Promise<void> {
  return request.post('/auth/sms/verify', data)
}

// 重置密码
export function resetPassword(data: {
  phone: string
  code: string
  newPassword: string
}): Promise<void> {
  return request.post('/auth/reset-password', data)
}