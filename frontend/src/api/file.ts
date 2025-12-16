import request from '@/utils/request'
import type { Result, PageResult } from '@/types'

// 文件信息接口
export interface FileInfo {
  id?: number
  fileName: string
  originalName: string
  filePath: string
  fileUrl: string
  fileSize: number
  fileType: string
  mimeType: string
  md5Hash: string
  uploaderId: number
  businessType: string
  businessId?: number
  downloadCount: number
  isTemp: number
  storageType: string
  createdTime?: string
  updatedTime?: string
}

// 文件上传响应
export interface FileUploadResponse {
  id: number
  fileName: string
  originalName: string
  fileUrl: string
  fileSize: number
  fileType: string
}

/**
 * 通用文件上传
 */
export function uploadFile(file: File, businessType?: string, businessId?: number): Promise<Result<FileInfo>> {
  const formData = new FormData()
  formData.append('file', file)
  if (businessType) formData.append('businessType', businessType)
  if (businessId) formData.append('businessId', businessId.toString())
  
  return request({
    url: '/files/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 上传头像
 */
export function uploadAvatar(file: File): Promise<Result<FileInfo>> {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/files/upload/avatar',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 上传简历
 */
export function uploadResume(file: File): Promise<Result<FileInfo>> {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/files/upload/resume',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 上传营业执照
 */
export function uploadBusinessLicense(file: File): Promise<Result<FileInfo>> {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/files/upload/license',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 上传公告附件
 */
export function uploadAnnouncementAttachment(file: File, announcementId: number): Promise<Result<FileInfo>> {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('announcementId', announcementId.toString())
  
  return request({
    url: '/files/upload/announcement',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 删除文件
 */
export function deleteFile(fileId: number): Promise<Result<boolean>> {
  return request({
    url: `/files/${fileId}`,
    method: 'delete'
  })
}

/**
 * 批量删除文件
 */
export function batchDeleteFiles(fileIds: number[]): Promise<Result<boolean>> {
  return request({
    url: '/files/batch',
    method: 'delete',
    data: fileIds
  })
}

/**
 * 获取文件信息
 */
export function getFileInfo(fileId: number): Promise<Result<FileInfo>> {
  return request({
    url: `/files/info/${fileId}`,
    method: 'get'
  })
}

/**
 * 分页查询文件列表
 */
export function getFileList(params: {
  current: number
  size: number
  businessType?: string
  businessId?: number
  fileType?: string
  uploaderId?: number
}): Promise<Result<PageResult<FileInfo>>> {
  return request({
    url: '/files/list',
    method: 'get',
    params
  })
}

/**
 * 根据业务查询文件列表
 */
export function getFilesByBusiness(businessType: string, businessId: number): Promise<Result<FileInfo[]>> {
  return request({
    url: `/files/business/${businessType}/${businessId}`,
    method: 'get'
  })
}

/**
 * 查询我的文件
 */
export function getMyFiles(): Promise<Result<FileInfo[]>> {
  return request({
    url: '/files/my',
    method: 'get'
  })
}

/**
 * 获取文件统计信息
 */
export function getFileStatistics(): Promise<Result<{
  totalFiles: number
  totalSize: number
  totalSizeFormatted: string
}>> {
  return request({
    url: '/files/statistics',
    method: 'get'
  })
}

/**
 * 按文件类型统计
 */
export function countFilesByType(): Promise<Result<Array<{
  fileType: string
  count: number
}>>> {
  return request({
    url: '/files/statistics/type',
    method: 'get'
  })
}

/**
 * 按业务类型统计
 */
export function countFilesByBusinessType(): Promise<Result<Array<{
  businessType: string
  count: number
}>>> {
  return request({
    url: '/files/statistics/business',
    method: 'get'
  })
}

/**
 * 清理临时文件
 */
export function cleanupTempFiles(): Promise<Result<number>> {
  return request({
    url: '/files/cleanup/temp',
    method: 'post'
  })
}

/**
 * 清理孤儿文件
 */
export function cleanupOrphanFiles(): Promise<Result<number>> {
  return request({
    url: '/files/cleanup/orphan',
    method: 'post'
  })
}

/**
 * 获取文件下载URL
 */
export function getFileDownloadUrl(fileId: number): string {
  return `/api/files/download/${fileId}`
}

/**
 * 获取文件预览URL
 */
export function getFileViewUrl(fileId: number): string {
  return `/api/files/view/${fileId}`
}

/**
 * 下载文件
 */
export function downloadFile(fileId: number, fileName?: string): void {
  const link = document.createElement('a')
  link.href = getFileDownloadUrl(fileId)
  link.download = fileName || 'download'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

/**
 * 预览文件
 */
export function previewFile(fileId: number): void {
  window.open(getFileViewUrl(fileId), '_blank')
}

/**
 * 验证文件类型
 */
export function validateFileType(file: File, allowedTypes: string[]): boolean {
  const fileExtension = getFileExtension(file.name)
  return allowedTypes.includes(fileExtension)
}

/**
 * 验证文件大小
 */
export function validateFileSize(file: File, maxSizeMB: number): boolean {
  const maxSizeBytes = maxSizeMB * 1024 * 1024
  return file.size <= maxSizeBytes
}

/**
 * 获取文件扩展名
 */
export function getFileExtension(fileName: string): string {
  return fileName.split('.').pop()?.toLowerCase() || ''
}

/**
 * 格式化文件大小
 */
export function formatFileSize(size: number): string {
  if (size === 0) return '0 B'
  
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  let unitIndex = 0
  let fileSize = size
  
  while (fileSize >= 1024 && unitIndex < units.length - 1) {
    fileSize /= 1024
    unitIndex++
  }
  
  return `${fileSize.toFixed(2)} ${units[unitIndex]}`
}

/**
 * 判断是否为图片文件
 */
export function isImageFile(fileName: string): boolean {
  const imageTypes = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp']
  return imageTypes.includes(getFileExtension(fileName))
}

/**
 * 判断是否为文档文件
 */
export function isDocumentFile(fileName: string): boolean {
  const docTypes = ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt']
  return docTypes.includes(getFileExtension(fileName))
}

/**
 * 判断是否为视频文件
 */
export function isVideoFile(fileName: string): boolean {
  const videoTypes = ['mp4', 'avi', 'mov', 'wmv', 'flv', 'webm']
  return videoTypes.includes(getFileExtension(fileName))
}

/**
 * 判断是否为音频文件
 */
export function isAudioFile(fileName: string): boolean {
  const audioTypes = ['mp3', 'wav', 'flac', 'aac', 'ogg']
  return audioTypes.includes(getFileExtension(fileName))
}

/**
 * 获取文件图标类型
 */
export function getFileIconType(fileName: string): string {
  if (isImageFile(fileName)) return 'image'
  if (isDocumentFile(fileName)) return 'document'
  if (isVideoFile(fileName)) return 'video'
  if (isAudioFile(fileName)) return 'audio'
  return 'file'
}

