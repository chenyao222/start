import request from '@/utils/request'
import type { 
  StudentInfo, 
  CompanyInfo, 
  JobPosition, 
  EmploymentAgreement 
} from '@/types'

// 学生管理
export const getStudentList = (params: any) => {
  return request.get<{ records: StudentInfo[], total: number }>('/school/students', { params })
}

export const createStudent = (data: StudentInfo) => {
  return request.post('/school/students', data)
}

export const updateStudent = (id: number, data: StudentInfo) => {
  return request.put(`/school/students/${id}`, data)
}

export const verifyStudent = (id: number) => {
  return request.put(`/school/students/${id}/verify`)
}

export const unverifyStudent = (id: number) => {
  return request.put(`/school/students/${id}/unverify`)
}

export const resetStudentPassword = (id: number) => {
  return request.post<string>(`/school/students/${id}/reset-password`)
}

export const disableStudent = (id: number) => {
  return request.put(`/school/students/${id}/disable`)
}

export const importStudents = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  
  return request.post('/school/students/import', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const exportStudents = (params: any) => {
  return request.get('/school/students/export', { 
    params,
    responseType: 'blob'
  })
}

// 企业管理
export const getCompanyList = (params: any) => {
  return request.get<{ records: CompanyInfo[], total: number }>('/school/companies', { params })
}

export const auditCompany = (id: number, data: { status: number, remark: string }) => {
  return request.put(`/school/companies/${id}/audit`, data)
}

export const batchAuditCompanies = (ids: number[], data: { status: number, remark: string }) => {
  return request.put('/school/companies/batch-audit', { ids, ...data })
}

export const disableCompany = (id: number) => {
  return request.put(`/school/companies/${id}/disable`)
}

export const getCompanyAuditStats = () => {
  return request.get<{
    pending: number
    approved: number
    rejected: number
    total: number
  }>('/school/companies/audit-stats')
}

// 岗位管理
export const getPositionList = (params: any) => {
  return request.get<{ records: JobPosition[], total: number }>('/school/positions', { params })
}

export const auditPosition = (id: number, data: { status: number, remark: string }) => {
  return request.put(`/school/positions/${id}/audit`, data)
}

export const batchAuditPositions = (ids: number[], data: { status: number, remark: string }) => {
  return request.put('/school/positions/batch-audit', { ids, ...data })
}

export const disablePosition = (id: number) => {
  return request.put(`/school/positions/${id}/disable`)
}

export const getPositionAuditStats = () => {
  return request.get<{
    pending: number
    approved: number
    rejected: number
    total: number
  }>('/school/positions/audit-stats')
}

// 就业协议管理
export const getAgreementList = (params: any) => {
  return request.get<{ records: EmploymentAgreement[], total: number }>('/school/agreements', { params })
}

export const auditAgreement = (id: number, data: { status: number, remark: string }) => {
  return request.put(`/school/agreements/${id}/audit`, data)
}

export const batchAuditAgreements = (ids: number[], data: { status: number, remark: string }) => {
  return request.put('/school/agreements/batch-audit', { ids, ...data })
}

export const getAgreementAuditStats = () => {
  return request.get<{
    pending: number
    approved: number
    rejected: number
    total: number
  }>('/school/agreements/audit-stats')
}

// 就业统计
export const getEmploymentStatistics = (params: any) => {
  return request.get('/school/statistics/employment', { params })
}

export const getEmploymentTrend = (params: any) => {
  return request.get('/school/statistics/trend', { params })
}

export const getMajorStatistics = (params: any) => {
  return request.get('/school/statistics/major', { params })
}

export const getSalaryDistribution = (params: any) => {
  return request.get('/school/statistics/salary', { params })
}

export const getIndustryDistribution = (params: any) => {
  return request.get('/school/statistics/industry', { params })
}

export const getEmploymentReport = (params: any) => {
  return request.get('/school/statistics/report', { 
    params,
    responseType: 'blob'
  })
}

// 公告管理
export const getAnnouncementList = (params: any) => {
  return request.get('/school/announcements', { params })
}

export const createAnnouncement = (data: any) => {
  return request.post('/school/announcements', data)
}

export const updateAnnouncement = (id: number, data: any) => {
  return request.put(`/school/announcements/${id}`, data)
}

export const deleteAnnouncement = (id: number) => {
  return request.delete(`/school/announcements/${id}`)
}

export const publishAnnouncement = (id: number) => {
  return request.put(`/school/announcements/${id}/publish`)
}

export const unpublishAnnouncement = (id: number) => {
  return request.put(`/school/announcements/${id}/unpublish`)
}

// 数据导出
export const exportCompanies = (params: any) => {
  return request.get('/school/companies/export', { 
    params,
    responseType: 'blob'
  })
}

export const exportPositions = (params: any) => {
  return request.get('/school/positions/export', { 
    params,
    responseType: 'blob'
  })
}

export const exportAgreements = (params: any) => {
  return request.get('/school/agreements/export', { 
    params,
    responseType: 'blob'
  })
}

// 系统设置
export const getSchoolSettings = () => {
  return request.get('/school/settings')
}

export const updateSchoolSettings = (data: any) => {
  return request.put('/school/settings', data)
}

// 权限管理
export const getSchoolPermissions = () => {
  return request.get('/school/permissions')
}

export const updateSchoolPermissions = (data: any) => {
  return request.put('/school/permissions', data)
}

// 操作日志
export const getOperationLogs = (params: any) => {
  return request.get('/school/logs', { params })
}

export const exportOperationLogs = (params: any) => {
  return request.get('/school/logs/export', { 
    params,
    responseType: 'blob'
  })
}

// 数据备份
export const createDataBackup = () => {
  return request.post('/school/backup/create')
}

export const getBackupList = () => {
  return request.get('/school/backup/list')
}

export const restoreDataBackup = (backupId: string) => {
  return request.post(`/school/backup/restore/${backupId}`)
}

export const deleteDataBackup = (backupId: string) => {
  return request.delete(`/school/backup/${backupId}`)
}

// 系统监控
export const getSystemStatus = () => {
  return request.get('/school/monitor/status')
}

export const getSystemMetrics = (params: any) => {
  return request.get('/school/monitor/metrics', { params })
}

// 消息通知
export const getNotificationTemplates = () => {
  return request.get('/school/notifications/templates')
}

export const updateNotificationTemplate = (id: number, data: any) => {
  return request.put(`/school/notifications/templates/${id}`, data)
}

export const sendNotification = (data: any) => {
  return request.post('/school/notifications/send', data)
}

export const getNotificationHistory = (params: any) => {
  return request.get('/school/notifications/history', { params })
}

// 审核流程
export const getAuditWorkflows = () => {
  return request.get('/school/audit/workflows')
}

export const createAuditWorkflow = (data: any) => {
  return request.post('/school/audit/workflows', data)
}

export const updateAuditWorkflow = (id: number, data: any) => {
  return request.put(`/school/audit/workflows/${id}`, data)
}

export const deleteAuditWorkflow = (id: number) => {
  return request.delete(`/school/audit/workflows/${id}`)
}

// 数据分析
export const getAnalyticsData = (params: any) => {
  return request.get('/school/analytics', { params })
}

export const getEmploymentAnalytics = (params: any) => {
  return request.get('/school/analytics/employment', { params })
}

export const getCompanyAnalytics = (params: any) => {
  return request.get('/school/analytics/companies', { params })
}

export const getStudentAnalytics = (params: any) => {
  return request.get('/school/analytics/students', { params })
}

// 质量评估
export const getQualityAssessment = (params: any) => {
  return request.get('/school/quality/assessment', { params })
}

export const createQualityReport = (data: any) => {
  return request.post('/school/quality/reports', data)
}

export const getQualityReports = (params: any) => {
  return request.get('/school/quality/reports', { params })
}

// 合规检查
export const getComplianceChecks = (params: any) => {
  return request.get('/school/compliance/checks', { params })
}

export const createComplianceCheck = (data: any) => {
  return request.post('/school/compliance/checks', data)
}

export const updateComplianceCheck = (id: number, data: any) => {
  return request.put(`/school/compliance/checks/${id}`, data)
}

// 风险预警
export const getRiskAlerts = (params: any) => {
  return request.get('/school/risk/alerts', { params })
}

export const createRiskAlert = (data: any) => {
  return request.post('/school/risk/alerts', data)
}

export const handleRiskAlert = (id: number, data: any) => {
  return request.put(`/school/risk/alerts/${id}/handle`, data)
}
