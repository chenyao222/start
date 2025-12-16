import request from '@/utils/request'
import type { Result } from '@/types'

// 统计数据类型定义
export interface SystemOverview {
  totalUsers: number
  totalStudents: number
  totalCompanies: number
  totalJobs: number
  totalApplications: number
  totalResumes: number
  todayNewUsers: number
  todayNewJobs: number
  todayNewApplications: number
  userGrowthRate: number
  jobGrowthRate: number
  applicationGrowthRate: number
}

export interface TrendData {
  date: string
  students?: number
  companies?: number
  total?: number
  count?: number
}

export interface DistributionData {
  name: string
  value: number
  type?: number
  range?: string
  count?: number
  education?: string
}

export interface EmploymentRateStats {
  totalGraduates: number
  employedCount: number
  employmentRate: number
  unemployedCount: number
}

export interface MajorEmploymentStats {
  major: string
  totalStudents: number
  employedStudents: number
  employmentRate: number
}

export interface CompanyRecruitmentStats {
  companyName: string
  totalJobs: number
  totalApplications: number
  hiredCount: number
}

export interface HotJobStats {
  positionName: string
  companyName: string
  viewCount: number
  applicationCount: number
}

export interface ActiveCompanyStats {
  companyName: string
  activeJobs: number
  totalApplications: number
  responseRate: number
}

export interface SystemActivityStats {
  todayActiveUsers: number
  todayOperations: number
  onlineUsers: number
  systemLoad: number
}

export interface RealTimeStats {
  timestamp: number
  onlineUsers: number
  todayVisits: number
  todayRegistrations: number
  todayApplications: number
  systemStatus: string
}

/**
 * 获取系统概览统计
 */
export function getSystemOverview(): Promise<Result<SystemOverview>> {
  return request({
    url: '/statistics/overview',
    method: 'get'
  })
}

/**
 * 获取用户统计数据
 */
export function getUserStatistics(): Promise<Result<any>> {
  return request({
    url: '/statistics/users',
    method: 'get'
  })
}

/**
 * 获取岗位统计数据
 */
export function getJobStatistics(): Promise<Result<any>> {
  return request({
    url: '/statistics/jobs',
    method: 'get'
  })
}

/**
 * 获取申请统计数据
 */
export function getApplicationStatistics(): Promise<Result<any>> {
  return request({
    url: '/statistics/applications',
    method: 'get'
  })
}

/**
 * 获取就业统计数据
 */
export function getEmploymentStatistics(): Promise<Result<any>> {
  return request({
    url: '/statistics/employment',
    method: 'get'
  })
}

/**
 * 获取用户增长趋势
 */
export function getUserGrowthTrend(days: number = 30): Promise<Result<TrendData[]>> {
  return request({
    url: '/statistics/trends/users',
    method: 'get',
    params: { days }
  })
}

/**
 * 获取岗位发布趋势
 */
export function getJobPublishTrend(days: number = 30): Promise<Result<TrendData[]>> {
  return request({
    url: '/statistics/trends/jobs',
    method: 'get',
    params: { days }
  })
}

/**
 * 获取申请提交趋势
 */
export function getApplicationTrend(days: number = 30): Promise<Result<TrendData[]>> {
  return request({
    url: '/statistics/trends/applications',
    method: 'get',
    params: { days }
  })
}

/**
 * 获取用户类型分布
 */
export function getUserTypeDistribution(): Promise<Result<DistributionData[]>> {
  return request({
    url: '/statistics/distribution/user-types',
    method: 'get'
  })
}

/**
 * 获取岗位类型分布
 */
export function getJobTypeDistribution(): Promise<Result<DistributionData[]>> {
  return request({
    url: '/statistics/distribution/job-types',
    method: 'get'
  })
}

/**
 * 获取行业分布统计
 */
export function getIndustryDistribution(): Promise<Result<DistributionData[]>> {
  return request({
    url: '/statistics/distribution/industries',
    method: 'get'
  })
}

/**
 * 获取地区分布统计
 */
export function getLocationDistribution(): Promise<Result<DistributionData[]>> {
  return request({
    url: '/statistics/distribution/locations',
    method: 'get'
  })
}

/**
 * 获取薪资分布统计
 */
export function getSalaryDistribution(): Promise<Result<DistributionData[]>> {
  return request({
    url: '/statistics/distribution/salaries',
    method: 'get'
  })
}

/**
 * 获取学历要求分布
 */
export function getEducationDistribution(): Promise<Result<DistributionData[]>> {
  return request({
    url: '/statistics/distribution/education',
    method: 'get'
  })
}

/**
 * 获取申请状态分布
 */
export function getApplicationStatusDistribution(): Promise<Result<DistributionData[]>> {
  return request({
    url: '/statistics/distribution/application-status',
    method: 'get'
  })
}

/**
 * 获取就业率统计
 */
export function getEmploymentRateStatistics(): Promise<Result<EmploymentRateStats>> {
  return request({
    url: '/statistics/employment/rate',
    method: 'get'
  })
}

/**
 * 获取专业就业统计
 */
export function getMajorEmploymentStatistics(): Promise<Result<MajorEmploymentStats[]>> {
  return request({
    url: '/statistics/employment/majors',
    method: 'get'
  })
}

/**
 * 获取企业招聘统计
 */
export function getCompanyRecruitmentStatistics(): Promise<Result<CompanyRecruitmentStats[]>> {
  return request({
    url: '/statistics/companies/recruitment',
    method: 'get'
  })
}

/**
 * 获取热门岗位统计
 */
export function getHotJobStatistics(limit: number = 10): Promise<Result<HotJobStats[]>> {
  return request({
    url: '/statistics/jobs/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取活跃企业统计
 */
export function getActiveCompanyStatistics(limit: number = 10): Promise<Result<ActiveCompanyStats[]>> {
  return request({
    url: '/statistics/companies/active',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取系统活跃度统计
 */
export function getSystemActivityStatistics(): Promise<Result<SystemActivityStats>> {
  return request({
    url: '/statistics/system/activity',
    method: 'get'
  })
}

/**
 * 获取文件统计数据
 */
export function getFileStatistics(): Promise<Result<any>> {
  return request({
    url: '/statistics/files',
    method: 'get'
  })
}

/**
 * 获取操作日志统计
 */
export function getOperationLogStatistics(): Promise<Result<any>> {
  return request({
    url: '/statistics/logs',
    method: 'get'
  })
}

/**
 * 获取实时数据统计
 */
export function getRealTimeStatistics(): Promise<Result<RealTimeStats>> {
  return request({
    url: '/statistics/realtime',
    method: 'get'
  })
}

/**
 * 获取月度统计报告
 */
export function getMonthlyReport(month: string): Promise<Result<any>> {
  return request({
    url: '/statistics/reports/monthly',
    method: 'get',
    params: { month }
  })
}

/**
 * 获取年度统计报告
 */
export function getAnnualReport(year: string): Promise<Result<any>> {
  return request({
    url: '/statistics/reports/annual',
    method: 'get',
    params: { year }
  })
}

/**
 * 导出统计报告
 */
export function exportStatisticsReport(params: any): Promise<Blob> {
  return request({
    url: '/statistics/export',
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}

/**
 * 下载统计报告
 */
export function downloadStatisticsReport(params: any, filename: string = 'statistics_report.xlsx'): void {
  exportStatisticsReport(params).then(blob => {
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = filename
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  }).catch(error => {
    console.error('下载统计报告失败:', error)
  })
}

/**
 * 格式化数字
 */
export function formatNumber(num: number): string {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  } else if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num.toString()
}

/**
 * 格式化百分比
 */
export function formatPercentage(num: number, decimals: number = 2): string {
  return num.toFixed(decimals) + '%'
}

/**
 * 格式化增长率
 */
export function formatGrowthRate(rate: number): string {
  const sign = rate >= 0 ? '+' : ''
  return sign + rate.toFixed(2) + '%'
}

/**
 * 获取增长率颜色
 */
export function getGrowthRateColor(rate: number): string {
  if (rate > 0) return '#67c23a' // 绿色
  if (rate < 0) return '#f56c6c' // 红色
  return '#909399' // 灰色
}

/**
 * 获取状态颜色
 */
export function getStatusColor(status: string): string {
  const colorMap: Record<string, string> = {
    normal: '#67c23a',
    warning: '#e6a23c',
    error: '#f56c6c',
    info: '#409eff'
  }
  return colorMap[status] || '#909399'
}

/**
 * 获取状态文本
 */
export function getStatusText(status: string): string {
  const textMap: Record<string, string> = {
    normal: '正常',
    warning: '警告',
    error: '异常',
    info: '信息'
  }
  return textMap[status] || '未知'
}

