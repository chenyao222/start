import { request } from '@/utils/request'
import type { 
  StudentInfo, 
  ResumeInfo, 
  JobPosition, 
  JobApplication, 
  JobFavorite,
  InterviewQuestion,
  StudentPracticeRecord,
  OnlinePresentation,
  PresentationRegistration,
  PageRequest,
  PageResponse
} from '@/types'

// 学生信息相关
export function getStudentInfo(): Promise<StudentInfo> {
  return request.get('/student/profile')
}

export function updateStudentInfo(data: StudentInfo): Promise<void> {
  return request.put('/student/profile', data)
}

export function verifyStudentInfo(data: {
  studentNo: string
  realName: string
  phone: string
}): Promise<void> {
  return request.post('/student/verify', data)
}

// 简历管理相关
export function getResumeList(): Promise<ResumeInfo[]> {
  return request.get('/student/resumes')
}

export function getResumeDetail(id: number): Promise<ResumeInfo> {
  return request.get(`/student/resumes/${id}`)
}

export function createResume(data: ResumeInfo): Promise<ResumeInfo> {
  return request.post('/student/resumes', data)
}

export function updateResume(id: number, data: ResumeInfo): Promise<void> {
  return request.put(`/student/resumes/${id}`, data)
}

export function deleteResume(id: number): Promise<void> {
  return request.delete(`/student/resumes/${id}`)
}

export function setDefaultResume(id: number): Promise<void> {
  return request.post(`/student/resumes/${id}/default`)
}

export function downloadResume(id: number, format: 'pdf' | 'word' = 'pdf'): Promise<void> {
  return request.download(`/student/resumes/${id}/download`, { format })
}

// 岗位浏览相关
export function getJobList(params: PageRequest & {
  keyword?: string
  location?: string
  salary?: string
  education?: number
  workType?: number[]
  companySize?: number[]
  publishTime?: string
}): Promise<PageResponse<JobPosition>> {
  return request.get('/student/jobs', params)
}

export function getJobDetail(id: number): Promise<JobPosition> {
  return request.get(`/student/jobs/${id}`)
}

export function searchJobs(params: {
  keyword: string
  filters?: any
}): Promise<JobPosition[]> {
  return request.get('/student/jobs/search', params)
}

export function getRecommendedJobs(): Promise<JobPosition[]> {
  return request.get('/student/jobs/recommended')
}

// 岗位申请相关
export function getApplicationList(params: PageRequest): Promise<PageResponse<JobApplication>> {
  return request.get('/student/applications', params)
}

export function applyJob(data: {
  positionId: number
  resumeId: number
  coverLetter?: string
}): Promise<void> {
  return request.post('/student/applications', data)
}

export function getApplicationDetail(id: number): Promise<JobApplication> {
  return request.get(`/student/applications/${id}`)
}

export function cancelApplication(id: number): Promise<void> {
  return request.delete(`/student/applications/${id}`)
}

// 岗位收藏相关
export function getFavoriteList(params: PageRequest): Promise<PageResponse<JobFavorite>> {
  return request.get('/student/favorites', params)
}

export function addFavorite(positionId: number): Promise<void> {
  return request.post('/student/favorites', { positionId })
}

export function removeFavorite(positionId: number): Promise<void> {
  return request.delete(`/student/favorites/${positionId}`)
}

export function checkFavorite(positionId: number): Promise<boolean> {
  return request.get(`/student/favorites/check/${positionId}`)
}

// 模拟面试相关
export function getQuestionCategories(): Promise<string[]> {
  return request.get('/student/practice/categories')
}

export function getQuestionsByCategory(params: {
  category: string
  positionType?: string
  difficulty?: number
  limit?: number
}): Promise<InterviewQuestion[]> {
  return request.get('/student/practice/questions', params)
}

export function submitPracticeAnswer(data: {
  questionId: number
  answer: string
  answerTime: number
}): Promise<{
  isCorrect: boolean
  correctAnswer: string
  analysis: string
}> {
  return request.post('/student/practice/submit', data)
}

export function getPracticeHistory(params: PageRequest): Promise<PageResponse<StudentPracticeRecord>> {
  return request.get('/student/practice/history', params)
}

export function getPracticeStatistics(): Promise<{
  totalQuestions: number
  correctCount: number
  accuracy: number
  categoryStats: Array<{
    category: string
    total: number
    correct: number
    accuracy: number
  }>
}> {
  return request.get('/student/practice/statistics')
}

// 宣讲会相关
export function getPresentationList(params: PageRequest & {
  status?: number
  companyName?: string
}): Promise<PageResponse<OnlinePresentation>> {
  return request.get('/student/presentations', params)
}

export function getPresentationDetail(id: number): Promise<OnlinePresentation> {
  return request.get(`/student/presentations/${id}`)
}

export function registerPresentation(presentationId: number): Promise<void> {
  return request.post('/student/presentations/register', { presentationId })
}

export function cancelPresentationRegistration(presentationId: number): Promise<void> {
  return request.delete(`/student/presentations/register/${presentationId}`)
}

export function getMyPresentationRegistrations(params: PageRequest): Promise<PageResponse<PresentationRegistration>> {
  return request.get('/student/presentations/my-registrations', params)
}

// 通知消息相关
export function getNotifications(params: PageRequest): Promise<PageResponse<any>> {
  return request.get('/student/notifications', params)
}

export function markNotificationAsRead(id: number): Promise<void> {
  return request.post(`/student/notifications/${id}/read`)
}

export function getUnreadNotificationCount(): Promise<number> {
  return request.get('/student/notifications/unread-count')
}

// 文件上传相关
export function uploadAvatar(file: File): Promise<{ url: string }> {
  const formData = new FormData()
  formData.append('file', file)
  return request.upload('/student/upload/avatar', formData)
}

export function uploadResume(file: File): Promise<{ url: string }> {
  const formData = new FormData()
  formData.append('file', file)
  return request.upload('/student/upload/resume', formData)
}

export function uploadCertificate(file: File): Promise<{ url: string }> {
  const formData = new FormData()
  formData.append('file', file)
  return request.upload('/student/upload/certificate', formData)
}
