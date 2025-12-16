// 用户类型枚举
export enum UserType {
  STUDENT = 1,
  COMPANY = 2,
  SCHOOL_ADMIN = 3,
  SYSTEM_ADMIN = 4
}

// 用户状态枚举
export enum UserStatus {
  DISABLED = 0,
  ENABLED = 1
}

// 审核状态枚举
export enum AuditStatus {
  PENDING = 0,
  APPROVED = 1,
  REJECTED = 2
}

// 申请状态枚举
export enum ApplicationStatus {
  SUBMITTED = 1,
  SCREENING = 2,
  WRITTEN_TEST = 3,
  INTERVIEW = 4,
  HIRED = 5,
  REJECTED = 6
}

// 基础实体接口
export interface BaseEntity {
  id?: number
  createdTime?: string
  updatedTime?: string
  deleted?: number
}

// 用户信息接口
export interface UserInfo extends BaseEntity {
  userId: number
  username: string
  realName?: string
  phone?: string
  email?: string
  avatar?: string
  userType: UserType
  userTypeDesc: string
  status?: UserStatus
  lastLoginTime?: string
  lastLoginIp?: string
}

// 登录请求接口
export interface LoginRequest {
  username: string
  password: string
  verifyCode?: string
  verifyKey?: string
  rememberMe?: boolean
}

// 注册请求接口
export interface RegisterRequest {
  username: string
  password: string
  confirmPassword: string
  phone: string
  email: string
  userType: UserType
  studentNo?: string
  companyName?: string
  agreement: boolean
}

// 登录响应接口
export interface LoginResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
  userInfo: UserInfo
}

// API响应接口
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

// 分页请求接口
export interface PageRequest {
  current: number
  size: number
  [key: string]: any
}

// 分页响应接口
export interface PageResponse<T = any> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

// 学生信息接口
export interface StudentInfo extends BaseEntity {
  userId: number
  studentNo: string
  schoolName?: string
  college?: string
  major?: string
  className?: string
  grade?: string
  educationLevel?: number
  graduationDate?: string
  idCard?: string
  gender?: number
  birthDate?: string
  politicalStatus?: string
  nativePlace?: string
  address?: string
  emergencyContact?: string
  emergencyPhone?: string
  verified?: number
}

// 企业信息接口
export interface CompanyInfo extends BaseEntity {
  userId: number
  companyName: string
  companyCode?: string
  legalPerson?: string
  businessLicense?: string
  companyType?: number
  industry?: string
  companySize?: number
  registeredCapital?: number
  establishmentDate?: string
  companyAddress?: string
  companyWebsite?: string
  companyDescription?: string
  contactPerson?: string
  contactPhone?: string
  contactEmail?: string
  auditStatus?: AuditStatus
  auditRemark?: string
  auditTime?: string
  auditorId?: number
}

// 岗位信息接口
export interface JobPosition extends BaseEntity {
  companyId: number
  companyName?: string
  positionName: string
  positionType?: string
  department?: string
  workLocation?: string
  salaryRange?: string
  educationRequirement?: number
  experienceRequirement?: string
  jobDescription?: string
  jobRequirements?: string
  welfareBenefits?: string
  recruitCount?: number
  workType?: number
  urgencyLevel?: number
  skillTags?: string
  contactPerson?: string
  contactPhone?: string
  contactEmail?: string
  applicationDeadline?: string
  status?: number
  auditStatus?: AuditStatus
  auditRemark?: string
  auditTime?: string
  auditorId?: number
  viewCount?: number
  applicationCount?: number
}

// 简历信息接口
export interface ResumeInfo extends BaseEntity {
  studentId: number
  resumeName: string
  isDefault?: number
  personalSummary?: string
  jobIntention?: string
  expectedSalary?: string
  expectedCity?: string
  workExperience?: WorkExperience[]
  projectExperience?: ProjectExperience[]
  educationExperience?: EducationExperience[]
  skillTags?: string
  certificateInfo?: CertificateInfo[]
  languageAbility?: LanguageAbility[]
  hobbySpecialty?: string
  selfEvaluation?: string
  attachmentUrl?: string
  viewCount?: number
  downloadCount?: number
}

// 工作经历接口
export interface WorkExperience {
  id?: number
  companyName: string
  position: string
  startDate: string
  endDate?: string
  isCurrent: boolean
  workContent: string
  achievements?: string
}

// 项目经历接口
export interface ProjectExperience {
  id?: number
  projectName: string
  role: string
  startDate: string
  endDate?: string
  projectDescription: string
  technologies: string
  achievements?: string
  projectUrl?: string
}

// 教育经历接口
export interface EducationExperience {
  id?: number
  schoolName: string
  major: string
  degree: string
  startDate: string
  endDate?: string
  gpa?: string
  mainCourses?: string
  honors?: string
}

// 证书信息接口
export interface CertificateInfo {
  id?: number
  certificateName: string
  issuingOrganization: string
  issueDate: string
  expiryDate?: string
  certificateNumber?: string
  certificateUrl?: string
}

// 语言能力接口
export interface LanguageAbility {
  id?: number
  language: string
  proficiency: string
  certificateLevel?: string
}

// 岗位申请记录接口
export interface JobApplication extends BaseEntity {
  studentId: number
  positionId: number
  resumeId: number
  coverLetter?: string
  applicationStatus?: ApplicationStatus
  hrRemark?: string
  interviewTime?: string
  interviewLocation?: string
  interviewType?: number
  interviewFeedback?: string
  rejectionReason?: string
  // 关联信息
  studentInfo?: StudentInfo
  positionInfo?: JobPosition
  resumeInfo?: ResumeInfo
}

// 岗位收藏接口
export interface JobFavorite extends BaseEntity {
  studentId: number
  positionId: number
  positionInfo?: JobPosition
}

// 企业人才库接口
export interface CompanyTalentPool extends BaseEntity {
  companyId: number
  studentId: number
  resumeId: number
  tags?: string
  remark?: string
  rating?: number
  studentInfo?: StudentInfo
  resumeInfo?: ResumeInfo
}

// 面试题目接口
export interface InterviewQuestion extends BaseEntity {
  category: string
  positionType?: string
  questionType: number
  questionTitle: string
  questionContent?: string
  options?: string
  correctAnswer?: string
  analysis?: string
  difficultyLevel?: number
  usageCount?: number
  creatorId?: number
  status?: number
}

// 学生练习记录接口
export interface StudentPracticeRecord extends BaseEntity {
  studentId: number
  questionId: number
  studentAnswer?: string
  isCorrect?: number
  answerTime?: number
  practiceDate?: string
  questionInfo?: InterviewQuestion
}

// 线上宣讲会接口
export interface OnlinePresentation extends BaseEntity {
  companyId: number
  title: string
  description?: string
  presenter?: string
  startTime: string
  endTime: string
  meetingUrl?: string
  meetingPassword?: string
  maxParticipants?: number
  currentParticipants?: number
  registrationDeadline?: string
  status?: number
  companyInfo?: CompanyInfo
}

// 宣讲会报名接口
export interface PresentationRegistration extends BaseEntity {
  presentationId: number
  studentId: number
  registrationTime?: string
  attendanceStatus?: number
  presentationInfo?: OnlinePresentation
}

// 就业协议接口
export interface EmploymentAgreement extends BaseEntity {
  studentId: number
  companyId: number
  positionId?: number
  agreementNo?: string
  agreementType?: number
  salary?: number
  workLocation?: string
  startDate?: string
  endDate?: string
  agreementContent?: string
  attachmentUrl?: string
  studentSignature?: number
  companySignature?: number
  schoolAudit?: AuditStatus
  auditRemark?: string
  auditTime?: string
  auditorId?: number
  status?: number
  // 关联信息
  studentInfo?: StudentInfo
  companyInfo?: CompanyInfo
  positionInfo?: JobPosition
}

// 系统公告接口
export interface SystemAnnouncement extends BaseEntity {
  title: string
  content: string
  announcementType?: number
  targetType?: number
  priorityLevel?: number
  publishTime?: string
  expireTime?: string
  attachmentUrl?: string
  readCount?: number
  status?: number
  creatorId?: number
}

// 公告阅读记录接口
export interface AnnouncementReadRecord extends BaseEntity {
  announcementId: number
  userId: number
  readTime?: string
}

// 系统操作日志接口
export interface SystemOperationLog extends BaseEntity {
  userId?: number
  username?: string
  operationType?: string
  operationDesc?: string
  requestMethod?: string
  requestUrl?: string
  requestParams?: string
  responseResult?: string
  ipAddress?: string
  userAgent?: string
  executionTime?: number
  operationTime?: string
}

// 文件信息接口
export interface FileInfo extends BaseEntity {
  fileName: string
  originalName?: string
  filePath?: string
  fileUrl?: string
  fileSize?: number
  fileType?: string
  mimeType?: string
  md5Hash?: string
  uploaderId?: number
  businessType?: string
  businessId?: number
  downloadCount?: number
  isTemp?: number
}

// 短信验证码接口
export interface SmsVerifyCode extends BaseEntity {
  phone: string
  verifyCode: string
  codeType?: number
  expireTime: string
  used?: number
  ipAddress?: string
}

// 学籍信息预置接口
export interface StudentEnrollmentInfo extends BaseEntity {
  studentNo: string
  realName: string
  idCard?: string
  schoolName: string
  college?: string
  major?: string
  className?: string
  grade?: string
  educationLevel?: number
  enrollmentDate?: string
  graduationDate?: string
  status?: number
}

// 统计数据接口
export interface StatisticsData {
  totalStudents?: number
  totalCompanies?: number
  totalPositions?: number
  totalApplications?: number
  employmentRate?: number
  monthlyData?: MonthlyStatistics[]
  categoryData?: CategoryStatistics[]
}

// 月度统计接口
export interface MonthlyStatistics {
  month: string
  studentCount: number
  companyCount: number
  positionCount: number
  applicationCount: number
}

// 分类统计接口
export interface CategoryStatistics {
  category: string
  count: number
  percentage: number
}

// 表单验证规则类型
export interface FormRules {
  [key: string]: Array<{
    required?: boolean
    message?: string
    trigger?: string | string[]
    min?: number
    max?: number
    pattern?: RegExp
    validator?: (rule: any, value: any, callback: any) => void
  }>
}

// 菜单项接口
export interface MenuItem {
  path: string
  name: string
  icon?: string
  children?: MenuItem[]
  meta?: {
    title: string
    requiresAuth?: boolean
    roles?: UserType[]
  }
}

// 通知消息接口
export interface NotificationMessage {
  id: number
  title: string
  content: string
  type: 'info' | 'success' | 'warning' | 'error'
  time: string
  read: boolean
  url?: string
}

// 搜索表单接口
export interface SearchForm {
  keyword?: string
  [key: string]: any
}

// 上传文件响应接口
export interface UploadResponse {
  url: string
  fileName: string
  fileSize: number
}

// 简历申请记录接口（企业端视角）
export interface ResumeApplication extends BaseEntity {
  id?: number
  candidateName: string
  age?: number
  education: number
  workExperience: string
  location: string
  phone: string
  email: string
  expectedSalary: string
  positionName: string
  positionId: number
  personalSummary: string
  skills?: string
  highlights?: string[]
  matchScore?: number
  status: number // 1-待审核 2-已通过 3-已拒绝 4-已撤回
  applyTime: string
  resumeUrl?: string
  isCollected?: boolean
}

// 人才信息接口
export interface TalentInfo extends BaseEntity {
  id?: number
  candidateName: string
  age?: number
  education: number
  workExperience: string
  location: string
  phone: string
  email: string
  expectedSalary: string
  personalSummary: string
  skills?: string
  avatar?: string
  tags?: TalentTag[]
  notes?: string
  collectedTime?: string
}

// 人才标签接口
export interface TalentTag {
  id: number
  name: string
  color: string
  count?: number
}

// 面试信息接口（企业端）
export interface InterviewInfo {
  id?: number
  candidateId?: number
  candidateName?: string
  positionId?: number
  positionName?: string
  interviewTime: string
  duration?: string
  interviewType: number // 1-线下 2-视频 3-电话 4-在线笔试
  interviewLocation?: string
  interviewer?: string
  contactInfo?: string
  requirements?: string
  remarks?: string
  status: number // 1-待确认 2-已确认 3-已完成 4-已取消
  feedback?: {
    evaluation?: string
    skillAssessment?: string
    recommendation?: string
    experience?: number
    difficulty?: number
    content?: string
    suggestions?: string
  }
  createdTime?: string
  updatedTime?: string
}

// 宣讲会信息接口
export interface PresentationInfo {
  id?: number
  companyId?: number
  title: string
  speaker?: string
  startTime: string
  endTime: string
  platform?: string
  maxParticipants: number
  participantCount?: number
  meetingUrl?: string
  contactInfo?: string
  description: string
  agenda?: string
  requirements?: string
  status: number // 1-待开始 2-进行中 3-已结束 4-已取消
  createdTime?: string
  updatedTime?: string
}

// 参与者信息接口
export interface ParticipantInfo {
  id?: number
  studentId: number
  studentName: string
  studentNo: string
  major: string
  phone: string
  email: string
  registrationTime: string
  status: number // 1-已确认 2-待确认
}

// 候选人选项接口
export interface CandidateOption {
  id: number
  name: string
  positionName?: string
}

// ==================== 系统管理相关类型 ====================

// 系统公告接口（扩展）
export interface SystemAnnouncement extends BaseEntity {
  title: string
  content: string
  announcementType: number // 1-系统通知 2-重要公告 3-活动通知 4-维护通知
  targetType: number // 0-全部用户 1-学生 2-企业 3-学校管理员
  priorityLevel: number // 1-低 2-中 3-高 4-紧急
  publishTime?: string
  expireTime?: string
  attachmentUrl?: string
  readCount?: number
  status: number // 0-草稿 1-已发布 2-已下线
  creatorId?: number
  creatorName?: string
}

// 操作日志接口
export interface OperationLog extends BaseEntity {
  operatorId?: number
  operatorName?: string
  userType?: number
  module?: string // 操作模块
  operationType?: string // 操作类型：VIEW, CREATE, UPDATE, DELETE, LOGIN, LOGOUT, EXPORT, IMPORT
  operationDescription?: string // 操作描述
  operationDetails?: string // 操作详情（JSON格式）
  requestMethod?: string
  requestUrl?: string
  requestParams?: string
  responseResult?: string
  ipAddress?: string
  location?: string // 地理位置
  userAgent?: string
  executionTime?: number // 执行时间（毫秒）
  status?: number // 1-成功 0-失败
  errorMessage?: string
  operationTime?: string
  operatorAvatar?: string
}

// 系统用户接口
export interface SystemUser extends BaseEntity {
  username: string
  realName?: string
  phone?: string
  email?: string
  avatar?: string
  userType: UserType
  status: UserStatus
  lastLoginTime?: string
  lastLoginIp?: string
  loginCount?: number
  roleIds?: number[]
  roles?: SystemRole[]
  permissions?: string[]
}

// 系统角色接口
export interface SystemRole extends BaseEntity {
  roleName: string
  roleCode: string
  description?: string
  status: number
  permissions?: SystemPermission[]
  userCount?: number
}

// 系统权限接口
export interface SystemPermission extends BaseEntity {
  permissionName: string
  permissionCode: string
  permissionType: number // 1-菜单 2-按钮 3-接口
  parentId?: number
  path?: string
  component?: string
  icon?: string
  sortOrder?: number
  status: number
  children?: SystemPermission[]
}

// 系统配置接口
export interface SystemConfig {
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
}

// 系统信息接口
export interface SystemInfo {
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
}

// 系统监控接口
export interface SystemMonitor {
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
}

// 数据备份接口
export interface DataBackup extends BaseEntity {
  backupName: string
  description?: string
  backupType: number // 1-全量备份 2-增量备份
  backupSize: number
  backupPath: string
  status: number // 1-备份中 2-备份成功 3-备份失败
  startTime: string
  endTime?: string
  creatorId: number
  creatorName: string
}

// 定时任务接口
export interface ScheduledJob extends BaseEntity {
  jobName: string
  jobGroup: string
  jobClass: string
  cronExpression: string
  description?: string
  status: number // 1-启用 0-禁用
  lastExecuteTime?: string
  nextExecuteTime?: string
  executeCount: number
  failCount: number
  creatorId: number
}

// 任务执行日志接口
export interface JobExecutionLog extends BaseEntity {
  jobId: number
  jobName: string
  executeTime: string
  executeResult: number // 1-成功 0-失败
  executeMessage?: string
  executeDuration: number
}

// 缓存信息接口
export interface CacheInfo {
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
}

// 通用结果类型
export interface Result<T = any> {
  code: number
  message: string
  data: T
  success: boolean
}

// 分页结果类型
export interface PageResult<T = any> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}