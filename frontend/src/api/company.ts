import request from '@/utils/request'
import type { 
  CompanyInfo, 
  JobPosition, 
  ResumeApplication, 
  TalentInfo, 
  TalentTag,
  InterviewInfo,
  PresentationInfo,
  ParticipantInfo,
  CandidateOption
} from '@/types'

// 企业信息管理
export const getCompanyInfo = () => {
  return request.get<CompanyInfo>('/company/profile')
}

export const updateCompanyInfo = (data: CompanyInfo) => {
  return request.put('/company/profile', data)
}

export const submitAudit = () => {
  return request.post('/company/audit/submit')
}

// 岗位管理
export const getPositionList = (params: any) => {
  return request.get<{ records: JobPosition[], total: number }>('/company/positions', { params })
}

export const createPosition = (data: JobPosition) => {
  return request.post('/company/positions', data)
}

export const updatePosition = (id: number, data: JobPosition) => {
  return request.put(`/company/positions/${id}`, data)
}

export const deletePosition = (id: number) => {
  return request.delete(`/company/positions/${id}`)
}

export const updatePositionStatus = (id: number, status: number) => {
  return request.put(`/company/positions/${id}/status`, { status })
}

// 简历管理
export const getResumeApplications = (params: any) => {
  return request.get<{ records: ResumeApplication[], total: number }>('/company/resumes', { params })
}

export const updateApplicationStatus = (id: number, status: number, remark?: string) => {
  return request.put(`/company/resumes/${id}/status`, { status, remark })
}

export const batchUpdateApplicationStatus = (ids: number[], status: number, remark?: string) => {
  return request.put('/company/resumes/batch-status', { ids, status, remark })
}

// 人才库管理
export const getTalentPool = (params: any) => {
  return request.get<{ records: TalentInfo[], total: number }>('/company/talent-pool', { params })
}

export const addToTalentPool = (resumeId: number) => {
  return request.post('/company/talent-pool', { resumeId })
}

export const removeFromTalentPool = (id: number) => {
  return request.delete(`/company/talent-pool/${id}`)
}

export const batchAddToTalentPool = (resumeIds: number[]) => {
  return request.post('/company/talent-pool/batch', { resumeIds })
}

export const updateTalentTags = (id: number, tagIds: number[]) => {
  return request.put(`/company/talent-pool/${id}/tags`, { tagIds })
}

export const updateTalentNote = (id: number, note: string) => {
  return request.put(`/company/talent-pool/${id}/note`, { note })
}

// 标签管理
export const getTalentTags = () => {
  return request.get<TalentTag[]>('/company/talent-tags')
}

export const createTalentTag = (data: { name: string, color: string }) => {
  return request.post<TalentTag>('/company/talent-tags', data)
}

export const deleteTalentTag = (id: number) => {
  return request.delete(`/company/talent-tags/${id}`)
}

// 面试管理
export const getInterviewList = (params: any) => {
  return request.get<{ records: InterviewInfo[], total: number }>('/company/interviews', { params })
}

export const createInterview = (data: InterviewInfo) => {
  return request.post('/company/interviews', data)
}

export const updateInterview = (id: number, data: InterviewInfo) => {
  return request.put(`/company/interviews/${id}`, data)
}

export const updateInterviewStatus = (id: number, status: number) => {
  return request.put(`/company/interviews/${id}/status`, { status })
}

export const getCandidateOptions = () => {
  return request.get<CandidateOption[]>('/company/candidates/options')
}

// 宣讲会管理
export const getPresentationList = (params: any) => {
  return request.get<{ records: PresentationInfo[], total: number }>('/company/presentations', { params })
}

export const createPresentation = (data: PresentationInfo) => {
  return request.post('/company/presentations', data)
}

export const updatePresentation = (id: number, data: PresentationInfo) => {
  return request.put(`/company/presentations/${id}`, data)
}

export const updatePresentationStatus = (id: number, status: number) => {
  return request.put(`/company/presentations/${id}/status`, { status })
}

export const getPresentationParticipants = (id: number) => {
  return request.get<ParticipantInfo[]>(`/company/presentations/${id}/participants`)
}

export const removeParticipant = (presentationId: number, participantId: number) => {
  return request.delete(`/company/presentations/${presentationId}/participants/${participantId}`)
}

// 数据统计
export const getDashboardStats = () => {
  return request.get('/company/dashboard/stats')
}

export const getPositionStats = (params: any) => {
  return request.get('/company/statistics/positions', { params })
}

export const getResumeStats = (params: any) => {
  return request.get('/company/statistics/resumes', { params })
}

export const getInterviewStats = (params: any) => {
  return request.get('/company/statistics/interviews', { params })
}

// 文件上传
export const uploadFile = (file: File, type: string) => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('type', type)
  
  return request.post<{ url: string }>('/company/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 导出功能
export const exportResumes = (params: any) => {
  return request.get('/company/export/resumes', { 
    params,
    responseType: 'blob'
  })
}

export const exportTalents = (params: any) => {
  return request.get('/company/export/talents', { 
    params,
    responseType: 'blob'
  })
}

export const exportInterviews = (params: any) => {
  return request.get('/company/export/interviews', { 
    params,
    responseType: 'blob'
  })
}

// 系统设置
export const getCompanySettings = () => {
  return request.get('/company/settings')
}

export const updateCompanySettings = (data: any) => {
  return request.put('/company/settings', data)
}

// 通知管理
export const getNotifications = (params: any) => {
  return request.get('/company/notifications', { params })
}

export const markNotificationAsRead = (id: number) => {
  return request.put(`/company/notifications/${id}/read`)
}

export const markAllNotificationsAsRead = () => {
  return request.put('/company/notifications/read-all')
}

// 企业认证
export const getAuditStatus = () => {
  return request.get('/company/audit/status')
}

export const uploadAuditFile = (file: File, type: string) => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('type', type)
  
  return request.post('/company/audit/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 招聘流程模板
export const getProcessTemplates = () => {
  return request.get('/company/process-templates')
}

export const createProcessTemplate = (data: any) => {
  return request.post('/company/process-templates', data)
}

export const updateProcessTemplate = (id: number, data: any) => {
  return request.put(`/company/process-templates/${id}`, data)
}

export const deleteProcessTemplate = (id: number) => {
  return request.delete(`/company/process-templates/${id}`)
}

// 邀请码管理
export const getInviteCodes = (params: any) => {
  return request.get('/company/invite-codes', { params })
}

export const createInviteCode = (data: any) => {
  return request.post('/company/invite-codes', data)
}

export const disableInviteCode = (id: number) => {
  return request.put(`/company/invite-codes/${id}/disable`)
}

// 团队成员管理
export const getTeamMembers = (params: any) => {
  return request.get('/company/team-members', { params })
}

export const inviteTeamMember = (data: any) => {
  return request.post('/company/team-members/invite', data)
}

export const updateMemberRole = (id: number, role: string) => {
  return request.put(`/company/team-members/${id}/role`, { role })
}

export const removeMember = (id: number) => {
  return request.delete(`/company/team-members/${id}`)
}

// 权限管理
export const getRolePermissions = () => {
  return request.get('/company/permissions/roles')
}

export const updateRolePermissions = (role: string, permissions: string[]) => {
  return request.put('/company/permissions/roles', { role, permissions })
}

// 消息模板
export const getMessageTemplates = (type: string) => {
  return request.get('/company/message-templates', { params: { type } })
}

export const updateMessageTemplate = (id: number, data: any) => {
  return request.put(`/company/message-templates/${id}`, data)
}

// 自动化规则
export const getAutomationRules = () => {
  return request.get('/company/automation-rules')
}

export const createAutomationRule = (data: any) => {
  return request.post('/company/automation-rules', data)
}

export const updateAutomationRule = (id: number, data: any) => {
  return request.put(`/company/automation-rules/${id}`, data)
}

export const toggleAutomationRule = (id: number, enabled: boolean) => {
  return request.put(`/company/automation-rules/${id}/toggle`, { enabled })
}

export const deleteAutomationRule = (id: number) => {
  return request.delete(`/company/automation-rules/${id}`)
}
