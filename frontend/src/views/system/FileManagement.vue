<template>
  <div class="file-management">
    <div class="page-header">
      <div class="header-left">
        <h2>文件管理</h2>
        <p>系统文件上传、下载和管理</p>
      </div>
      <div class="header-right">
        <el-button @click="cleanupTempFiles">
          <el-icon><Delete /></el-icon>
          清理临时文件
        </el-button>
        <el-button @click="cleanupOrphanFiles">
          <el-icon><Delete /></el-icon>
          清理孤儿文件
        </el-button>
      </div>
    </div>
    
    <!-- 文件统计 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon><Files /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ fileStats.totalFiles }}</div>
              <div class="stat-label">总文件数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon><FolderOpened /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ fileStats.totalSizeFormatted }}</div>
              <div class="stat-label">总文件大小</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 文件上传示例 -->
    <el-card class="upload-section">
      <template #header>
        <h3>文件上传示例</h3>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="头像上传" name="avatar">
          <div class="upload-demo">
            <h4>头像上传</h4>
            <FileUpload
              business-type="avatar"
              :max-size="5"
              :allowed-types="['jpg', 'jpeg', 'png', 'gif']"
              button-text="选择头像"
              tip-text="支持 JPG、PNG、GIF 格式，文件大小不超过 5MB"
              @success="handleUploadSuccess"
            />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="简历上传" name="resume">
          <div class="upload-demo">
            <h4>简历上传</h4>
            <FileUpload
              business-type="resume"
              :max-size="10"
              :allowed-types="['pdf', 'doc', 'docx']"
              button-text="选择简历"
              tip-text="支持 PDF、Word 格式，文件大小不超过 10MB"
              @success="handleUploadSuccess"
            />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="拖拽上传" name="drag">
          <div class="upload-demo">
            <h4>拖拽上传</h4>
            <FileUpload
              drag
              :multiple="true"
              :limit="5"
              :max-size="20"
              drag-text="将文件拖拽到此处上传"
              drag-hint="或点击选择文件，支持多文件上传"
              @success="handleUploadSuccess"
            />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="营业执照" name="license">
          <div class="upload-demo">
            <h4>营业执照上传</h4>
            <FileUpload
              business-type="license"
              :max-size="10"
              :allowed-types="['jpg', 'jpeg', 'png', 'pdf']"
              button-text="选择营业执照"
              tip-text="支持图片和PDF格式，文件大小不超过 10MB"
              @success="handleUploadSuccess"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 文件列表 -->
    <el-card class="file-list-section">
      <template #header>
        <div class="card-header">
          <h3>文件列表</h3>
          <el-button @click="loadFileList">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>
      
      <!-- 筛选条件 -->
      <div class="filter-section">
        <el-form :model="filterForm" :inline="true">
          <el-form-item label="业务类型">
            <el-select v-model="filterForm.businessType" placeholder="请选择" clearable style="width: 120px">
              <el-option label="头像" value="avatar" />
              <el-option label="简历" value="resume" />
              <el-option label="营业执照" value="license" />
              <el-option label="公告附件" value="announcement" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="文件类型">
            <el-select v-model="filterForm.fileType" placeholder="请选择" clearable style="width: 120px">
              <el-option label="图片" value="image" />
              <el-option label="文档" value="document" />
              <el-option label="视频" value="video" />
              <el-option label="音频" value="audio" />
            </el-select>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 文件表格 -->
      <el-table :data="fileList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        
        <el-table-column prop="originalName" label="文件名" min-width="200">
          <template #default="{ row }">
            <div class="file-name-cell">
              <el-icon class="file-icon">
                <Picture v-if="isImageFile(row.originalName)" />
                <Document v-else-if="isDocumentFile(row.originalName)" />
                <VideoPlay v-else-if="isVideoFile(row.originalName)" />
                <Headset v-else-if="isAudioFile(row.originalName)" />
                <Files v-else />
              </el-icon>
              <span :title="row.originalName">{{ row.originalName }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="fileType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small">{{ row.fileType.toUpperCase() }}</el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="fileSize" label="大小" width="100">
          <template #default="{ row }">
            {{ formatFileSize(row.fileSize) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="businessType" label="业务类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getBusinessTypeColor(row.businessType)" size="small">
              {{ getBusinessTypeText(row.businessType) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="downloadCount" label="下载次数" width="100" />
        
        <el-table-column prop="createdTime" label="上传时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createdTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="previewFile(row)">预览</el-button>
            <el-button size="small" @click="downloadFile(row)">下载</el-button>
            <el-button size="small" type="danger" @click="deleteFile(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container" v-if="pagination.total > 0">
        <el-pagination
          :current-page="pagination.current"
          :page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 文件统计图表 -->
    <el-row :gutter="20" class="chart-section">
      <el-col :span="12">
        <el-card>
          <template #header>
            <h3>文件类型分布</h3>
          </template>
          <div ref="typeChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <h3>业务类型分布</h3>
          </template>
          <div ref="businessChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Delete,
  Files,
  FolderOpened,
  Refresh,
  Search,
  Picture,
  Document,
  VideoPlay,
  Headset
} from '@element-plus/icons-vue'
import FileUpload from '@/components/FileUpload.vue'
import * as fileApi from '@/api/file'
import type { FileInfo } from '@/api/file'
import * as echarts from 'echarts'

// 响应式数据
const activeTab = ref('avatar')
const loading = ref(false)
const fileList = ref<FileInfo[]>([])

// 筛选表单
const filterForm = reactive({
  businessType: '',
  fileType: ''
})

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 文件统计
const fileStats = reactive({
  totalFiles: 0,
  totalSize: 0,
  totalSizeFormatted: '0 B'
})

// 图表引用
const typeChartRef = ref()
const businessChartRef = ref()
let typeChart: echarts.ECharts | null = null
let businessChart: echarts.ECharts | null = null

// 处理上传成功
const handleUploadSuccess = (file: any) => {
  ElMessage.success(`文件 ${file.originalName} 上传成功`)
  loadFileList()
  loadFileStats()
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  loadFileList()
}

// 重置搜索
const handleReset = () => {
  filterForm.businessType = ''
  filterForm.fileType = ''
  handleSearch()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadFileList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadFileList()
}

// 预览文件
const previewFile = (file: FileInfo) => {
  window.open(`/api/files/view/${file.id}`, '_blank')
}

// 下载文件
const downloadFile = (file: FileInfo) => {
  window.open(`/api/files/download/${file.id}`, '_blank')
}

// 删除文件
const deleteFile = async (file: FileInfo) => {
  try {
    await ElMessageBox.confirm(`确定要删除文件 "${file.originalName}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await fileApi.deleteFile(file.id!)
    ElMessage.success('文件删除成功')
    
    loadFileList()
    loadFileStats()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('文件删除失败')
    }
  }
}

// 清理临时文件
const cleanupTempFiles = async () => {
  try {
    await ElMessageBox.confirm('确定要清理临时文件吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const result = await fileApi.cleanupTempFiles()
    ElMessage.success(`清理完成，共清理 ${result.data} 个临时文件`)
    
    loadFileList()
    loadFileStats()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清理临时文件失败')
    }
  }
}

// 清理孤儿文件
const cleanupOrphanFiles = async () => {
  try {
    await ElMessageBox.confirm('确定要清理孤儿文件吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const result = await fileApi.cleanupOrphanFiles()
    ElMessage.success(`清理完成，共清理 ${result.data} 个孤儿文件`)
    
    loadFileList()
    loadFileStats()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清理孤儿文件失败')
    }
  }
}

// 获取业务类型文本
const getBusinessTypeText = (type: string) => {
  const map: Record<string, string> = {
    avatar: '头像',
    resume: '简历',
    license: '营业执照',
    announcement: '公告附件'
  }
  return map[type] || type
}

// 获取业务类型颜色
const getBusinessTypeColor = (type: string) => {
  const map: Record<string, string> = {
    avatar: 'success',
    resume: 'primary',
    license: 'warning',
    announcement: 'info'
  }
  return map[type] || 'default'
}

// 文件类型判断
const isImageFile = (fileName: string) => {
  return fileApi.isImageFile(fileName)
}

const isDocumentFile = (fileName: string) => {
  return fileApi.isDocumentFile(fileName)
}

const isVideoFile = (fileName: string) => {
  return fileApi.isVideoFile(fileName)
}

const isAudioFile = (fileName: string) => {
  return fileApi.isAudioFile(fileName)
}

// 格式化文件大小
const formatFileSize = (size: number) => {
  return fileApi.formatFileSize(size)
}

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  return new Date(dateTime).toLocaleString()
}

// 初始化图表
const initCharts = () => {
  if (typeChartRef.value) {
    typeChart = echarts.init(typeChartRef.value)
  }
  
  if (businessChartRef.value) {
    businessChart = echarts.init(businessChartRef.value)
  }
}

// 加载文件列表
const loadFileList = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...filterForm
    }
    
    const response = await fileApi.getFileList(params)
    fileList.value = response.data.records
    pagination.total = response.data.total
  } catch (error) {
    console.error('加载文件列表失败:', error)
    ElMessage.error('加载文件列表失败')
  } finally {
    loading.value = false
  }
}

// 加载文件统计
const loadFileStats = async () => {
  try {
    const response = await fileApi.getFileStatistics()
    Object.assign(fileStats, response.data)
  } catch (error) {
    console.error('加载文件统计失败:', error)
  }
}

// 加载图表数据
const loadChartData = async () => {
  try {
    // 加载文件类型统计
    const typeResponse = await fileApi.countFilesByType()
    if (typeChart) {
      const typeOption = {
        title: {
          text: '文件类型分布',
          left: 'center'
        },
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        series: [
          {
            name: '文件类型',
            type: 'pie',
            radius: '60%',
            data: typeResponse.data.map(item => ({
              name: item.fileType.toUpperCase(),
              value: item.count
            }))
          }
        ]
      }
      typeChart.setOption(typeOption)
    }
    
    // 加载业务类型统计
    const businessResponse = await fileApi.countFilesByBusinessType()
    if (businessChart) {
      const businessOption = {
        title: {
          text: '业务类型分布',
          left: 'center'
        },
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        series: [
          {
            name: '业务类型',
            type: 'pie',
            radius: '60%',
            data: businessResponse.data.map(item => ({
              name: getBusinessTypeText(item.businessType),
              value: item.count
            }))
          }
        ]
      }
      businessChart.setOption(businessOption)
    }
  } catch (error) {
    console.error('加载图表数据失败:', error)
  }
}

onMounted(() => {
  loadFileList()
  loadFileStats()
  
  nextTick(() => {
    initCharts()
    loadChartData()
  })
})
</script>

<style lang="scss" scoped>
.file-management {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    margin-bottom: 24px;
    
    .header-left {
      h2 {
        margin: 0 0 8px 0;
        font-size: 24px;
        color: #333;
      }
      
      p {
        margin: 0;
        color: #666;
        font-size: 14px;
      }
    }
    
    .header-right {
      display: flex;
      gap: 12px;
    }
  }
  
  .stats-section {
    margin-bottom: 24px;
    
    .stat-card {
      background: white;
      border-radius: 8px;
      padding: 24px;
      display: flex;
      align-items: center;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      
      .stat-icon {
        width: 48px;
        height: 48px;
        border-radius: 50%;
        background: #409eff;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
        
        .el-icon {
          font-size: 20px;
          color: white;
        }
      }
      
      .stat-content {
        .stat-number {
          font-size: 24px;
          font-weight: 600;
          color: #333;
          line-height: 1;
          margin-bottom: 4px;
        }
        
        .stat-label {
          font-size: 14px;
          color: #666;
        }
      }
    }
  }
  
  .upload-section,
  .file-list-section {
    margin-bottom: 24px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h3 {
        margin: 0;
        color: #333;
      }
    }
    
    .upload-demo {
      margin-bottom: 24px;
      
      h4 {
        margin: 0 0 16px 0;
        color: #333;
        font-size: 16px;
      }
    }
  }
  
  .filter-section {
    margin-bottom: 20px;
    padding: 16px;
    background: #f8f9fa;
    border-radius: 4px;
  }
  
  .file-name-cell {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .file-icon {
      color: #409eff;
    }
    
    span {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
  
  .pagination-container {
    text-align: center;
    margin-top: 24px;
  }
  
  .chart-section {
    .chart-container {
      height: 300px;
    }
  }
}

@media (max-width: 768px) {
  .file-management {
    .page-header {
      flex-direction: column;
      align-items: flex-start;
      gap: 16px;
    }
    
    .stats-section {
      .el-col {
        margin-bottom: 16px;
      }
    }
    
    .filter-section {
      .el-form-item {
        margin-bottom: 16px;
      }
    }
    
    .chart-section {
      .el-col {
        margin-bottom: 20px;
      }
    }
  }
}
</style>

