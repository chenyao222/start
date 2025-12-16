import request from '@/utils/request'
import type { 
  SystemAnnouncement, 
  OperationLog, 
  Result, 
  PageResult 
} from '@/types'

// ==================== 系统公告管理 ====================

/**
 * 获取公告列表
 */
export function getAnnouncementList(params: {
  current: number
  size: number
  title?: string
  announcementType?: number
  targetType?: number
  priorityLevel?: number
  status?: number
  dateRange?: string[]
}): Promise<PageResult<SystemAnnouncement>> {
  return request({
    url: '/system/announcements',
    method: 'get',
    params
  })
}

/**
 * 获取公告详情
 */
export function getAnnouncementDetail(id: number): Promise<Result<SystemAnnouncement>> {
  return request({
    url: `/system/announcements/${id}`,
    method: 'get'
  })
}

/**
 * 创建公告
 */
export function createAnnouncement(data: SystemAnnouncement): Promise<Result<SystemAnnouncement>> {
  return request({
    url: '/system/announcements',
    method: 'post',
    data
  })
}

/**
 * 更新公告
 */
export function updateAnnouncement(id: number, data: SystemAnnouncement): Promise<Result<SystemAnnouncement>> {
  return request({
    url: `/system/announcements/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除公告
 */
export function deleteAnnouncement(id: number): Promise<Result<void>> {
  return request({
    url: `/system/announcements/${id}`,
    method: 'delete'
  })
}

/**
 * 发布公告
 */
export function publishAnnouncement(id: number): Promise<Result<void>> {
  return request({
    url: `/system/announcements/${id}/publish`,
    method: 'post'
  })
}

/**
 * 下线公告
 */
export function offlineAnnouncement(id: number): Promise<Result<void>> {
  return request({
    url: `/system/announcements/${id}/offline`,
    method: 'post'
  })
}

/**
 * 批量发布公告
 */
export function batchPublishAnnouncements(ids: number[]): Promise<Result<void>> {
  return request({
    url: '/system/announcements/batch/publish',
    method: 'post',
    data: { ids }
  })
}

/**
 * 批量下线公告
 */
export function batchOfflineAnnouncements(ids: number[]): Promise<Result<void>> {
  return request({
    url: '/system/announcements/batch/offline',
    method: 'post',
    data: { ids }
  })
}

/**
 * 获取公告统计
 */
export function getAnnouncementStats(): Promise<Result<{
  draft: number
  published: number
  offline: number
  total: number
}>> {
  return request({
    url: '/system/announcements/stats',
    method: 'get'
  })
}

/**
 * 上传公告附件
 */
export function uploadAnnouncementAttachment(file: File): Promise<Result<{ url: string }>> {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/system/announcements/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// ==================== 操作日志管理 ====================

/**
 * 获取操作日志列表
 */
export function getLogList(params: {
  current: number
  size: number
  operatorName?: string
  userType?: number
  module?: string
  operationType?: string
  status?: number
  ipAddress?: string
  dateRange?: string[]
  sortField?: string
  sortOrder?: string
}): Promise<PageResult<OperationLog>> {
  return request({
    url: '/system/logs',
    method: 'get',
    params
  })
}

/**
 * 获取操作日志详情
 */
export function getLogDetail(id: number): Promise<Result<OperationLog>> {
  return request({
    url: `/system/logs/${id}`,
    method: 'get'
  })
}

/**
 * 获取日志统计
 */
export function getLogStats(): Promise<Result<{
  today: number
  success: number
  failed: number
  total: number
}>> {
  return request({
    url: '/system/logs/stats',
    method: 'get'
  })
}

/**
 * 获取日志趋势数据
 */
export function getLogTrend(days: number): Promise<Result<{
  dates: string[]
  totalCounts: number[]
  successCounts: number[]
  failedCounts: number[]
}>> {
  return request({
    url: '/system/logs/trend',
    method: 'get',
    params: { days }
  })
}

/**
 * 导出操作日志
 */
export function exportLogs(params: {
  operatorName?: string
  userType?: number
  module?: string
  operationType?: string
  status?: number
  ipAddress?: string
  dateRange?: string[]
  sortField?: string
  sortOrder?: string
}): Promise<Blob> {
  return request({
    url: '/system/logs/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

/**
 * 导出日志详情
 */
export function exportLogDetail(id: number): Promise<Blob> {
  return request({
    url: `/system/logs/${id}/export`,
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 清理历史日志
 */
export function clearLogs(keepDays: number): Promise<Result<void>> {
  return request({
    url: '/system/logs/clear',
    method: 'post',
    data: { keepDays }
  })
}

/**
 * 获取相关日志
 */
export function getRelatedLogs(params: {
  operatorId?: number
  module?: string
  operationType?: string
  timeRange?: string[]
}): Promise<Result<OperationLog[]>> {
  return request({
    url: '/system/logs/related',
    method: 'get',
    params
  })
}

// ==================== 系统设置管理 ====================

/**
 * 获取系统配置
 */
export function getSystemConfig(): Promise<Result<{
  siteName: string
  siteDescription: string
  siteKeywords: string
  siteLogo: string
  contactEmail: string
  contactPhone: string
  recordNumber: string
  maxFileSize: number
  allowedFileTypes: string[]
  emailConfig: {
    host: string
    port: number
    username: string
    password: string
    secure: boolean
  }
  smsConfig: {
    accessKeyId: string
    accessKeySecret: string
    signName: string
    templateCode: string
  }
  ossConfig: {
    endpoint: string
    accessKeyId: string
    accessKeySecret: string
    bucketName: string
    domain: string
  }
  securityConfig: {
    passwordMinLength: number
    passwordComplexity: boolean
    loginMaxAttempts: number
    lockoutDuration: number
    sessionTimeout: number
    enableCaptcha: boolean
  }
}>> {
  return request({
    url: '/system/config',
    method: 'get'
  })
}

/**
 * 更新系统配置
 */
export function updateSystemConfig(data: any): Promise<Result<void>> {
  return request({
    url: '/system/config',
    method: 'put',
    data
  })
}

/**
 * 获取系统信息
 */
export function getSystemInfo(): Promise<Result<{
  version: string
  buildTime: string
  javaVersion: string
  osName: string
  osVersion: string
  cpuCores: number
  totalMemory: string
  freeMemory: string
  diskSpace: string
  freeDiskSpace: string
  uptime: string
  activeUsers: number
  totalUsers: number
  totalJobs: number
  totalApplications: number
}>> {
  return request({
    url: '/system/info',
    method: 'get'
  })
}

/**
 * 获取系统监控数据
 */
export function getSystemMonitor(): Promise<Result<{
  cpu: {
    usage: number
    cores: number
  }
  memory: {
    total: number
    used: number
    free: number
    usage: number
  }
  disk: {
    total: number
    used: number
    free: number
    usage: number
  }
  network: {
    bytesReceived: number
    bytesSent: number
  }
  database: {
    connections: number
    maxConnections: number
    queries: number
    slowQueries: number
  }
  redis: {
    connections: number
    usedMemory: number
    keys: number
    hits: number
    misses: number
  }
}>> {
  return request({
    url: '/system/monitor',
    method: 'get'
  })
}

// ==================== 用户管理 ====================

/**
 * 获取用户列表
 */
export function getUserList(params: {
  current: number
  size: number
  username?: string
  userType?: number
  status?: number
  dateRange?: string[]
}): Promise<PageResult<any>> {
  return request({
    url: '/system/users',
    method: 'get',
    params
  })
}

/**
 * 获取用户详情
 */
export function getUserDetail(id: number): Promise<Result<any>> {
  return request({
    url: `/system/users/${id}`,
    method: 'get'
  })
}

/**
 * 创建用户
 */
export function createUser(data: any): Promise<Result<any>> {
  return request({
    url: '/system/users',
    method: 'post',
    data
  })
}

/**
 * 更新用户
 */
export function updateUser(id: number, data: any): Promise<Result<any>> {
  return request({
    url: `/system/users/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除用户
 */
export function deleteUser(id: number): Promise<Result<void>> {
  return request({
    url: `/system/users/${id}`,
    method: 'delete'
  })
}

/**
 * 重置用户密码
 */
export function resetUserPassword(id: number, newPassword: string): Promise<Result<void>> {
  return request({
    url: `/system/users/${id}/password/reset`,
    method: 'post',
    data: { newPassword }
  })
}

/**
 * 禁用/启用用户
 */
export function toggleUserStatus(id: number, status: number): Promise<Result<void>> {
  return request({
    url: `/system/users/${id}/status`,
    method: 'post',
    data: { status }
  })
}

/**
 * 批量删除用户
 */
export function batchDeleteUsers(ids: number[]): Promise<Result<void>> {
  return request({
    url: '/system/users/batch/delete',
    method: 'post',
    data: { ids }
  })
}

/**
 * 导出用户数据
 */
export function exportUsers(params: any): Promise<Blob> {
  return request({
    url: '/system/users/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// ==================== 权限管理 ====================

/**
 * 获取角色列表
 */
export function getRoleList(): Promise<Result<any[]>> {
  return request({
    url: '/system/roles',
    method: 'get'
  })
}

/**
 * 创建角色
 */
export function createRole(data: any): Promise<Result<any>> {
  return request({
    url: '/system/roles',
    method: 'post',
    data
  })
}

/**
 * 更新角色
 */
export function updateRole(id: number, data: any): Promise<Result<any>> {
  return request({
    url: `/system/roles/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除角色
 */
export function deleteRole(id: number): Promise<Result<void>> {
  return request({
    url: `/system/roles/${id}`,
    method: 'delete'
  })
}

/**
 * 获取权限列表
 */
export function getPermissionList(): Promise<Result<any[]>> {
  return request({
    url: '/system/permissions',
    method: 'get'
  })
}

/**
 * 获取用户权限
 */
export function getUserPermissions(userId: number): Promise<Result<string[]>> {
  return request({
    url: `/system/users/${userId}/permissions`,
    method: 'get'
  })
}

/**
 * 分配用户权限
 */
export function assignUserPermissions(userId: number, permissions: string[]): Promise<Result<void>> {
  return request({
    url: `/system/users/${userId}/permissions`,
    method: 'post',
    data: { permissions }
  })
}

// ==================== 数据备份与恢复 ====================

/**
 * 获取备份列表
 */
export function getBackupList(): Promise<Result<any[]>> {
  return request({
    url: '/system/backup/list',
    method: 'get'
  })
}

/**
 * 创建数据备份
 */
export function createBackup(data: {
  name: string
  description?: string
  tables?: string[]
}): Promise<Result<any>> {
  return request({
    url: '/system/backup/create',
    method: 'post',
    data
  })
}

/**
 * 恢复数据备份
 */
export function restoreBackup(backupId: number): Promise<Result<void>> {
  return request({
    url: `/system/backup/${backupId}/restore`,
    method: 'post'
  })
}

/**
 * 删除备份
 */
export function deleteBackup(backupId: number): Promise<Result<void>> {
  return request({
    url: `/system/backup/${backupId}`,
    method: 'delete'
  })
}

/**
 * 下载备份文件
 */
export function downloadBackup(backupId: number): Promise<Blob> {
  return request({
    url: `/system/backup/${backupId}/download`,
    method: 'get',
    responseType: 'blob'
  })
}

// ==================== 系统缓存管理 ====================

/**
 * 获取缓存信息
 */
export function getCacheInfo(): Promise<Result<{
  redis: {
    version: string
    uptime: string
    connectedClients: number
    usedMemory: string
    maxMemory: string
    memoryUsage: number
    keyspaceHits: number
    keyspaceMisses: number
    hitRate: number
  }
  caches: Array<{
    name: string
    size: number
    hitCount: number
    missCount: number
    hitRate: number
  }>
}>> {
  return request({
    url: '/system/cache/info',
    method: 'get'
  })
}

/**
 * 清除缓存
 */
export function clearCache(cacheNames?: string[]): Promise<Result<void>> {
  return request({
    url: '/system/cache/clear',
    method: 'post',
    data: { cacheNames }
  })
}

/**
 * 刷新缓存
 */
export function refreshCache(cacheName: string): Promise<Result<void>> {
  return request({
    url: `/system/cache/${cacheName}/refresh`,
    method: 'post'
  })
}

// ==================== 系统任务管理 ====================

/**
 * 获取定时任务列表
 */
export function getScheduledJobList(): Promise<Result<any[]>> {
  return request({
    url: '/system/jobs',
    method: 'get'
  })
}

/**
 * 创建定时任务
 */
export function createScheduledJob(data: any): Promise<Result<any>> {
  return request({
    url: '/system/jobs',
    method: 'post',
    data
  })
}

/**
 * 更新定时任务
 */
export function updateScheduledJob(id: number, data: any): Promise<Result<any>> {
  return request({
    url: `/system/jobs/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除定时任务
 */
export function deleteScheduledJob(id: number): Promise<Result<void>> {
  return request({
    url: `/system/jobs/${id}`,
    method: 'delete'
  })
}

/**
 * 启动/停止定时任务
 */
export function toggleScheduledJob(id: number, status: number): Promise<Result<void>> {
  return request({
    url: `/system/jobs/${id}/toggle`,
    method: 'post',
    data: { status }
  })
}

/**
 * 立即执行定时任务
 */
export function executeScheduledJob(id: number): Promise<Result<void>> {
  return request({
    url: `/system/jobs/${id}/execute`,
    method: 'post'
  })
}

/**
 * 获取任务执行日志
 */
export function getJobExecutionLogs(jobId: number): Promise<Result<any[]>> {
  return request({
    url: `/system/jobs/${jobId}/logs`,
    method: 'get'
  })
}

