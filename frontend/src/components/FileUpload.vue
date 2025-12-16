<template>
  <div class="file-upload-container">
    <el-upload
      ref="uploadRef"
      :class="uploadClass"
      :action="uploadAction"
      :headers="uploadHeaders"
      :data="uploadData"
      :multiple="multiple"
      :limit="limit"
      :file-list="fileList"
      :accept="accept"
      :before-upload="beforeUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-progress="handleProgress"
      :on-remove="handleRemove"
      :on-exceed="handleExceed"
      :auto-upload="autoUpload"
      :show-file-list="showFileList"
      :drag="drag"
      :disabled="disabled"
    >
      <template v-if="drag">
        <div class="upload-drag-area">
          <el-icon class="upload-icon"><UploadFilled /></el-icon>
          <div class="upload-text">
            <span class="upload-title">{{ dragText || '将文件拖拽到此处' }}</span>
            <div class="upload-hint">{{ dragHint || '或点击选择文件' }}</div>
          </div>
        </div>
      </template>
      
      <template v-else>
        <el-button :type="buttonType" :size="buttonSize" :loading="uploading" :disabled="disabled">
          <el-icon><Upload /></el-icon>
          {{ buttonText || '选择文件' }}
        </el-button>
      </template>
      
      <template #tip v-if="showTip">
        <div class="upload-tip">
          <div v-if="tipText">{{ tipText }}</div>
          <div v-else>
            <span>支持格式：{{ allowedTypesText }}</span>
            <span v-if="maxSize">，文件大小不超过 {{ maxSizeText }}</span>
          </div>
        </div>
      </template>
    </el-upload>
    
    <!-- 文件预览 -->
    <div v-if="showPreview && previewFiles.length > 0" class="file-preview">
      <div class="preview-title">已上传文件</div>
      <div class="preview-list">
        <div 
          v-for="file in previewFiles" 
          :key="file.id || file.uid" 
          class="preview-item"
        >
          <div class="preview-info">
            <el-icon class="file-icon">
              <Document v-if="isDocumentFile(file)" />
              <Picture v-else-if="isImageFile(file)" />
              <VideoPlay v-else-if="isVideoFile(file)" />
              <Headset v-else-if="isAudioFile(file)" />
              <Files v-else />
            </el-icon>
            <div class="file-details">
              <div class="file-name" :title="file.name || file.originalName">
                {{ file.name || file.originalName }}
              </div>
              <div class="file-size">{{ formatFileSize(file.size || file.fileSize) }}</div>
            </div>
          </div>
          
          <div class="preview-actions">
            <el-button 
              v-if="canPreview(file)" 
              size="small" 
              text 
              @click="previewFile(file)"
            >
              预览
            </el-button>
            <el-button 
              size="small" 
              text 
              @click="downloadFile(file)"
            >
              下载
            </el-button>
            <el-button 
              v-if="!disabled" 
              size="small" 
              text 
              type="danger" 
              @click="removeFile(file)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 文件预览对话框 -->
    <el-dialog v-model="showPreviewDialog" :title="previewTitle" width="80%" top="5vh">
      <div class="file-preview-content">
        <img 
          v-if="previewType === 'image'" 
          :src="previewUrl" 
          alt="预览图片" 
          class="preview-image"
        />
        <iframe 
          v-else-if="previewType === 'pdf'" 
          :src="previewUrl" 
          class="preview-iframe"
        />
        <video 
          v-else-if="previewType === 'video'" 
          :src="previewUrl" 
          controls 
          class="preview-video"
        />
        <audio 
          v-else-if="previewType === 'audio'" 
          :src="previewUrl" 
          controls 
          class="preview-audio"
        />
        <div v-else class="preview-unsupported">
          <el-icon><Warning /></el-icon>
          <span>该文件类型不支持预览</span>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showPreviewDialog = false">关闭</el-button>
        <el-button type="primary" @click="downloadCurrentFile">下载文件</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { UploadInstance, UploadProps, UploadUserFile } from 'element-plus'
import {
  Upload,
  UploadFilled,
  Document,
  Picture,
  VideoPlay,
  Headset,
  Files,
  Warning
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as fileApi from '@/api/file'

// Props定义
interface Props {
  // 基础配置
  businessType?: string
  businessId?: number
  multiple?: boolean
  limit?: number
  maxSize?: number // MB
  accept?: string
  allowedTypes?: string[]
  autoUpload?: boolean
  
  // 样式配置
  drag?: boolean
  showFileList?: boolean
  showPreview?: boolean
  showTip?: boolean
  disabled?: boolean
  
  // 按钮配置
  buttonType?: 'primary' | 'success' | 'warning' | 'danger' | 'info' | 'text'
  buttonSize?: 'large' | 'default' | 'small'
  buttonText?: string
  
  // 拖拽配置
  dragText?: string
  dragHint?: string
  
  // 提示配置
  tipText?: string
  
  // 初始文件列表
  modelValue?: any[]
}

const props = withDefaults(defineProps<Props>(), {
  multiple: false,
  limit: 1,
  maxSize: 10,
  autoUpload: true,
  drag: false,
  showFileList: true,
  showPreview: true,
  showTip: true,
  disabled: false,
  buttonType: 'primary',
  buttonSize: 'default',
  allowedTypes: () => ['jpg', 'jpeg', 'png', 'gif', 'pdf', 'doc', 'docx', 'xls', 'xlsx']
})

// Emits定义
const emit = defineEmits<{
  'update:modelValue': [files: any[]]
  'success': [file: any, fileList: any[]]
  'error': [error: Error, file: any, fileList: any[]]
  'progress': [event: any, file: any, fileList: any[]]
  'remove': [file: any, fileList: any[]]
  'exceed': [files: any[], fileList: any[]]
}>()

const userStore = useUserStore()

// 响应式数据
const uploadRef = ref<UploadInstance>()
const uploading = ref(false)
const fileList = ref<UploadUserFile[]>([])
const previewFiles = ref<any[]>([])

// 预览相关
const showPreviewDialog = ref(false)
const previewTitle = ref('')
const previewUrl = ref('')
const previewType = ref('')
const currentPreviewFile = ref<any>(null)

// 计算属性
const uploadAction = computed(() => {
  if (props.businessType) {
    return `/api/files/upload/${props.businessType}`
  }
  return '/api/files/upload'
})

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const uploadData = computed(() => ({
  businessType: props.businessType,
  businessId: props.businessId
}))

const uploadClass = computed(() => ({
  'upload-drag': props.drag,
  'upload-button': !props.drag,
  'upload-disabled': props.disabled
}))

const allowedTypesText = computed(() => {
  return props.allowedTypes?.join('、') || '所有类型'
})

const maxSizeText = computed(() => {
  return `${props.maxSize}MB`
})

// 监听modelValue变化
watch(() => props.modelValue, (newValue) => {
  if (newValue && Array.isArray(newValue)) {
    previewFiles.value = [...newValue]
    fileList.value = newValue.map((file, index) => ({
      uid: file.id || index,
      name: file.originalName || file.name,
      status: 'success',
      url: file.fileUrl || file.url
    }))
  }
}, { immediate: true, deep: true })

// 上传前验证
const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  // 验证文件类型
  if (props.allowedTypes && props.allowedTypes.length > 0) {
    const fileExtension = getFileExtension(file.name)
    if (!props.allowedTypes.includes(fileExtension)) {
      ElMessage.error(`不支持的文件类型，请选择 ${allowedTypesText.value} 格式的文件`)
      return false
    }
  }
  
  // 验证文件大小
  if (props.maxSize && file.size > props.maxSize * 1024 * 1024) {
    ElMessage.error(`文件大小不能超过 ${maxSizeText.value}`)
    return false
  }
  
  uploading.value = true
  return true
}

// 上传成功
const handleSuccess: UploadProps['onSuccess'] = (response, file, fileList) => {
  uploading.value = false
  
  if (response.code === 200) {
    const fileInfo = response.data
    previewFiles.value.push(fileInfo)
    
    emit('update:modelValue', [...previewFiles.value])
    emit('success', fileInfo, previewFiles.value)
    
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error(response.message || '文件上传失败')
    handleError(new Error(response.message), file, fileList)
  }
}

// 上传失败
const handleError: UploadProps['onError'] = (error, file, fileList) => {
  uploading.value = false
  ElMessage.error('文件上传失败: ' + error.message)
  emit('error', error, file, fileList)
}

// 上传进度
const handleProgress: UploadProps['onProgress'] = (event, file, fileList) => {
  emit('progress', event, file, fileList)
}

// 移除文件
const handleRemove: UploadProps['onRemove'] = (file, fileList) => {
  const index = previewFiles.value.findIndex(f => f.id === file.uid || f.uid === file.uid)
  if (index > -1) {
    previewFiles.value.splice(index, 1)
    emit('update:modelValue', [...previewFiles.value])
    emit('remove', file, previewFiles.value)
  }
}

// 超出限制
const handleExceed: UploadProps['onExceed'] = (files, fileList) => {
  ElMessage.warning(`最多只能上传 ${props.limit} 个文件`)
  emit('exceed', files, fileList)
}

// 删除文件
const removeFile = async (file: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这个文件吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    if (file.id) {
      await fileApi.deleteFile(file.id)
    }
    
    const index = previewFiles.value.findIndex(f => f.id === file.id || f.uid === file.uid)
    if (index > -1) {
      previewFiles.value.splice(index, 1)
      emit('update:modelValue', [...previewFiles.value])
    }
    
    ElMessage.success('文件删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('文件删除失败')
    }
  }
}

// 下载文件
const downloadFile = (file: any) => {
  if (file.id) {
    window.open(`/api/files/download/${file.id}`, '_blank')
  } else if (file.url) {
    window.open(file.url, '_blank')
  }
}

// 预览文件
const previewFile = (file: any) => {
  currentPreviewFile.value = file
  previewTitle.value = file.originalName || file.name
  
  if (file.id) {
    previewUrl.value = `/api/files/view/${file.id}`
  } else if (file.url) {
    previewUrl.value = file.url
  }
  
  const fileExtension = getFileExtension(file.originalName || file.name)
  
  if (isImageFile({ name: file.originalName || file.name })) {
    previewType.value = 'image'
  } else if (fileExtension === 'pdf') {
    previewType.value = 'pdf'
  } else if (isVideoFile({ name: file.originalName || file.name })) {
    previewType.value = 'video'
  } else if (isAudioFile({ name: file.originalName || file.name })) {
    previewType.value = 'audio'
  } else {
    previewType.value = 'unsupported'
  }
  
  showPreviewDialog.value = true
}

// 下载当前预览文件
const downloadCurrentFile = () => {
  if (currentPreviewFile.value) {
    downloadFile(currentPreviewFile.value)
  }
}

// 判断是否可以预览
const canPreview = (file: any) => {
  const fileName = file.originalName || file.name
  const fileExtension = getFileExtension(fileName)
  const previewableTypes = ['jpg', 'jpeg', 'png', 'gif', 'pdf', 'mp4', 'webm', 'mp3', 'wav']
  return previewableTypes.includes(fileExtension)
}

// 文件类型判断
const isImageFile = (file: any) => {
  const fileName = file.originalName || file.name
  const imageTypes = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp']
  return imageTypes.includes(getFileExtension(fileName))
}

const isDocumentFile = (file: any) => {
  const fileName = file.originalName || file.name
  const docTypes = ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt']
  return docTypes.includes(getFileExtension(fileName))
}

const isVideoFile = (file: any) => {
  const fileName = file.originalName || file.name
  const videoTypes = ['mp4', 'avi', 'mov', 'wmv', 'flv', 'webm']
  return videoTypes.includes(getFileExtension(fileName))
}

const isAudioFile = (file: any) => {
  const fileName = file.originalName || file.name
  const audioTypes = ['mp3', 'wav', 'flac', 'aac', 'ogg']
  return audioTypes.includes(getFileExtension(fileName))
}

// 获取文件扩展名
const getFileExtension = (fileName: string) => {
  return fileName.split('.').pop()?.toLowerCase() || ''
}

// 格式化文件大小
const formatFileSize = (size: number) => {
  if (!size) return '0 B'
  
  const units = ['B', 'KB', 'MB', 'GB']
  let unitIndex = 0
  let fileSize = size
  
  while (fileSize >= 1024 && unitIndex < units.length - 1) {
    fileSize /= 1024
    unitIndex++
  }
  
  return `${fileSize.toFixed(2)} ${units[unitIndex]}`
}

// 暴露方法给父组件
defineExpose({
  upload: () => uploadRef.value?.submit(),
  clearFiles: () => {
    uploadRef.value?.clearFiles()
    previewFiles.value = []
    emit('update:modelValue', [])
  },
  abort: () => uploadRef.value?.abort()
})
</script>

<style lang="scss" scoped>
.file-upload-container {
  .upload-drag-area {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 40px 20px;
    border: 2px dashed #d9d9d9;
    border-radius: 6px;
    background-color: #fafafa;
    transition: border-color 0.3s;
    
    &:hover {
      border-color: #409eff;
    }
    
    .upload-icon {
      font-size: 48px;
      color: #c0c4cc;
      margin-bottom: 16px;
    }
    
    .upload-text {
      text-align: center;
      
      .upload-title {
        font-size: 16px;
        color: #606266;
        display: block;
        margin-bottom: 8px;
      }
      
      .upload-hint {
        font-size: 14px;
        color: #909399;
      }
    }
  }
  
  .upload-tip {
    margin-top: 8px;
    font-size: 12px;
    color: #909399;
    line-height: 1.5;
  }
  
  .file-preview {
    margin-top: 16px;
    
    .preview-title {
      font-size: 14px;
      color: #303133;
      margin-bottom: 12px;
      font-weight: 500;
    }
    
    .preview-list {
      .preview-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 12px;
        border: 1px solid #ebeef5;
        border-radius: 4px;
        margin-bottom: 8px;
        transition: all 0.3s;
        
        &:hover {
          background-color: #f5f7fa;
          border-color: #c6e2ff;
        }
        
        .preview-info {
          display: flex;
          align-items: center;
          flex: 1;
          
          .file-icon {
            font-size: 24px;
            color: #409eff;
            margin-right: 12px;
          }
          
          .file-details {
            flex: 1;
            
            .file-name {
              font-size: 14px;
              color: #303133;
              margin-bottom: 4px;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
              max-width: 300px;
            }
            
            .file-size {
              font-size: 12px;
              color: #909399;
            }
          }
        }
        
        .preview-actions {
          display: flex;
          gap: 8px;
        }
      }
    }
  }
  
  .file-preview-content {
    text-align: center;
    
    .preview-image {
      max-width: 100%;
      max-height: 60vh;
      object-fit: contain;
    }
    
    .preview-iframe {
      width: 100%;
      height: 60vh;
      border: none;
    }
    
    .preview-video {
      max-width: 100%;
      max-height: 60vh;
    }
    
    .preview-audio {
      width: 100%;
    }
    
    .preview-unsupported {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      height: 200px;
      color: #909399;
      
      .el-icon {
        font-size: 48px;
        margin-bottom: 16px;
      }
    }
  }
}

:deep(.el-upload) {
  &.upload-disabled {
    .el-upload-dragger {
      cursor: not-allowed;
      background-color: #f5f7fa;
      border-color: #e4e7ed;
      
      .upload-icon {
        color: #c0c4cc;
      }
      
      .upload-text {
        color: #c0c4cc;
      }
    }
  }
}

@media (max-width: 768px) {
  .file-upload-container {
    .upload-drag-area {
      padding: 30px 15px;
      
      .upload-icon {
        font-size: 36px;
        margin-bottom: 12px;
      }
      
      .upload-title {
        font-size: 14px !important;
      }
      
      .upload-hint {
        font-size: 12px !important;
      }
    }
    
    .preview-item {
      flex-direction: column;
      align-items: flex-start;
      gap: 12px;
      
      .preview-actions {
        align-self: stretch;
        justify-content: flex-end;
      }
    }
    
    .file-preview-content {
      .preview-image,
      .preview-iframe,
      .preview-video {
        max-height: 40vh;
      }
    }
  }
}
</style>

