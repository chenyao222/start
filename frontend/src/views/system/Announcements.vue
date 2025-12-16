<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>系统公告管理</h2>
        <p>发布和管理系统公告通知</p>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="createAnnouncement">
          <el-icon><Plus /></el-icon>
          发布公告
        </el-button>
      </div>
    </div>
    
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
        <el-form-item label="公告标题">
          <el-input
            v-model="filterForm.title"
            placeholder="请输入公告标题"
            style="width: 200px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="公告类型">
          <el-select v-model="filterForm.announcementType" placeholder="请选择类型" style="width: 120px" clearable>
            <el-option label="系统通知" :value="1" />
            <el-option label="重要公告" :value="2" />
            <el-option label="活动通知" :value="3" />
            <el-option label="维护通知" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="目标用户">
          <el-select v-model="filterForm.targetType" placeholder="请选择用户" style="width: 120px" clearable>
            <el-option label="全部用户" :value="0" />
            <el-option label="学生" :value="1" />
            <el-option label="企业" :value="2" />
            <el-option label="学校管理员" :value="3" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="优先级">
          <el-select v-model="filterForm.priorityLevel" placeholder="请选择优先级" style="width: 120px" clearable>
            <el-option label="低" :value="1" />
            <el-option label="中" :value="2" />
            <el-option label="高" :value="3" />
            <el-option label="紧急" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" style="width: 120px" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下线" :value="2" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="发布时间">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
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
    </el-card>
    
    <!-- 公告统计 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card draft">
            <div class="stat-icon">
              <el-icon><EditPen /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ announcementStats.draft }}</div>
              <div class="stat-label">草稿</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card published">
            <div class="stat-icon">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ announcementStats.published }}</div>
              <div class="stat-label">已发布</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card offline">
            <div class="stat-icon">
              <el-icon><Close /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ announcementStats.offline }}</div>
              <div class="stat-label">已下线</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-icon">
              <el-icon><Bell /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ announcementStats.total }}</div>
              <div class="stat-label">总计</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 公告列表 -->
    <el-card class="announcements-card">
      <div class="announcements-header">
        <div class="header-left">
          <span class="result-count">共 {{ pagination.total }} 条公告</span>
        </div>
        <div class="header-right">
          <el-button @click="batchPublish" :disabled="selectedAnnouncements.length === 0">
            批量发布
          </el-button>
          <el-button @click="batchOffline" :disabled="selectedAnnouncements.length === 0">
            批量下线
          </el-button>
        </div>
      </div>
      
      <div class="announcements-list">
        <div v-for="announcement in announcementList" :key="announcement.id" class="announcement-card">
          <div class="announcement-header">
            <div class="announcement-select">
              <el-checkbox 
                v-model="selectedAnnouncements" 
                :label="announcement.id"
                @change="handleSelectChange"
              />
            </div>
            <div class="announcement-info">
              <h3>{{ announcement.title }}</h3>
              <div class="announcement-meta">
                <el-tag :type="getTypeColor(announcement.announcementType)" size="small">
                  {{ getAnnouncementTypeText(announcement.announcementType) }}
                </el-tag>
                <el-tag :type="getTargetColor(announcement.targetType)" size="small">
                  {{ getTargetTypeText(announcement.targetType) }}
                </el-tag>
                <el-tag :type="getPriorityColor(announcement.priorityLevel)" size="small">
                  {{ getPriorityText(announcement.priorityLevel) }}
                </el-tag>
              </div>
            </div>
            <div class="announcement-status">
              <el-tag :type="getStatusType(announcement.status)">
                {{ getStatusText(announcement.status) }}
              </el-tag>
            </div>
          </div>
          
          <div class="announcement-content">
            <div class="announcement-summary">
              <p>{{ announcement.content }}</p>
            </div>
            
            <div class="announcement-stats">
              <div class="stat-item">
                <span class="stat-number">{{ announcement.readCount || 0 }}</span>
                <span class="stat-label">阅读量</span>
              </div>
              <div class="stat-item" v-if="announcement.publishTime">
                <span class="stat-time">{{ announcement.publishTime }}</span>
                <span class="stat-label">发布时间</span>
              </div>
              <div class="stat-item" v-if="announcement.expireTime">
                <span class="stat-time">{{ announcement.expireTime }}</span>
                <span class="stat-label">过期时间</span>
              </div>
            </div>
          </div>
          
          <div class="announcement-actions">
            <div class="action-left">
              <span class="create-time">创建时间：{{ announcement.createdTime }}</span>
            </div>
            <div class="action-right">
              <el-button size="small" @click="viewAnnouncement(announcement)">查看</el-button>
              <el-button size="small" @click="editAnnouncement(announcement)">编辑</el-button>
              <el-button 
                v-if="announcement.status === 0" 
                size="small" 
                type="success" 
                @click="publishAnnouncement(announcement)"
              >
                发布
              </el-button>
              <el-button 
                v-if="announcement.status === 1" 
                size="small" 
                type="warning" 
                @click="offlineAnnouncement(announcement)"
              >
                下线
              </el-button>
              <el-dropdown @command="(command) => handleAnnouncementAction(command, announcement)">
                <el-button size="small">
                  更多
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="copy">复制公告</el-dropdown-item>
                    <el-dropdown-item command="readers">查看阅读者</el-dropdown-item>
                    <el-dropdown-item command="statistics">数据统计</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除公告</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </div>
        
        <el-empty v-if="announcementList.length === 0" description="暂无公告数据" />
      </div>
      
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
    
    <!-- 公告详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="公告详情" width="70%">
      <div class="announcement-detail" v-if="currentAnnouncement">
        <div class="detail-header">
          <h2>{{ currentAnnouncement.title }}</h2>
          <div class="detail-meta">
            <el-tag :type="getTypeColor(currentAnnouncement.announcementType)">
              {{ getAnnouncementTypeText(currentAnnouncement.announcementType) }}
            </el-tag>
            <el-tag :type="getTargetColor(currentAnnouncement.targetType)">
              {{ getTargetTypeText(currentAnnouncement.targetType) }}
            </el-tag>
            <el-tag :type="getPriorityColor(currentAnnouncement.priorityLevel)">
              {{ getPriorityText(currentAnnouncement.priorityLevel) }}
            </el-tag>
            <el-tag :type="getStatusType(currentAnnouncement.status)">
              {{ getStatusText(currentAnnouncement.status) }}
            </el-tag>
          </div>
        </div>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="发布时间">{{ currentAnnouncement.publishTime || '未发布' }}</el-descriptions-item>
          <el-descriptions-item label="过期时间">{{ currentAnnouncement.expireTime || '无限制' }}</el-descriptions-item>
          <el-descriptions-item label="阅读量">{{ currentAnnouncement.readCount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="创建人">{{ currentAnnouncement.creatorName || '系统管理员' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ currentAnnouncement.createdTime }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="detail-section">
          <h3>公告内容</h3>
          <div class="content" v-html="currentAnnouncement.content"></div>
        </div>
        
        <div class="detail-section" v-if="currentAnnouncement.attachmentUrl">
          <h3>附件</h3>
          <div class="attachment-list">
            <div class="attachment-item">
              <el-icon><Document /></el-icon>
              <span>公告附件.pdf</span>
              <el-button size="small" @click="downloadAttachment(currentAnnouncement.attachmentUrl)">下载</el-button>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="editAnnouncement(currentAnnouncement)">编辑公告</el-button>
      </template>
    </el-dialog>
    
    <!-- 公告编辑对话框 -->
    <el-dialog 
      v-model="showEditDialog" 
      :title="editMode === 'create' ? '发布公告' : '编辑公告'" 
      width="80%"
      top="5vh"
    >
      <el-form ref="announcementFormRef" :model="announcementForm" :rules="announcementRules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="公告标题" prop="title" required>
              <el-input v-model="announcementForm.title" placeholder="请输入公告标题" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公告类型" prop="announcementType" required>
              <el-select v-model="announcementForm.announcementType" placeholder="请选择类型" style="width: 100%">
                <el-option label="系统通知" :value="1" />
                <el-option label="重要公告" :value="2" />
                <el-option label="活动通知" :value="3" />
                <el-option label="维护通知" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="目标用户" prop="targetType" required>
              <el-select v-model="announcementForm.targetType" placeholder="请选择用户" style="width: 100%">
                <el-option label="全部用户" :value="0" />
                <el-option label="学生" :value="1" />
                <el-option label="企业" :value="2" />
                <el-option label="学校管理员" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优先级" prop="priorityLevel" required>
              <el-select v-model="announcementForm.priorityLevel" placeholder="请选择优先级" style="width: 100%">
                <el-option label="低" :value="1" />
                <el-option label="中" :value="2" />
                <el-option label="高" :value="3" />
                <el-option label="紧急" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发布时间" prop="publishTime">
              <el-date-picker
                v-model="announcementForm.publishTime"
                type="datetime"
                placeholder="请选择发布时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="过期时间" prop="expireTime">
              <el-date-picker
                v-model="announcementForm.expireTime"
                type="datetime"
                placeholder="请选择过期时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="公告内容" prop="content" required>
          <div ref="editorRef" class="editor-container"></div>
        </el-form-item>
        
        <el-form-item label="附件上传" prop="attachmentUrl">
          <el-upload
            ref="uploadRef"
            class="upload-demo"
            :action="uploadAction"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :limit="1"
            accept=".pdf,.doc,.docx,.jpg,.png"
          >
            <el-button size="small" type="primary">
              <el-icon><Upload /></el-icon>
              点击上传
            </el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持 PDF、Word、图片格式，文件大小不超过 10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button @click="handleSaveDraft">保存草稿</el-button>
        <el-button type="primary" :loading="saving" @click="handleSaveAnnouncement">
          {{ editMode === 'create' ? '发布公告' : '保存修改' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { 
  Plus, 
  Search, 
  Refresh, 
  EditPen, 
  Check, 
  Close, 
  Bell,
  ArrowDown,
  Document,
  Upload
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as systemApi from '@/api/system'
import type { SystemAnnouncement } from '@/types'

const userStore = useUserStore()

// 筛选表单
const filterForm = reactive({
  title: '',
  announcementType: undefined as number | undefined,
  targetType: undefined as number | undefined,
  priorityLevel: undefined as number | undefined,
  status: undefined as number | undefined,
  dateRange: [] as string[]
})

// 公告列表
const announcementList = ref<SystemAnnouncement[]>([])
const selectedAnnouncements = ref<number[]>([])
const loading = ref(false)

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 公告统计
const announcementStats = reactive({
  draft: 0,
  published: 0,
  offline: 0,
  total: 0
})

// 对话框状态
const showDetailDialog = ref(false)
const showEditDialog = ref(false)

// 编辑模式
const editMode = ref<'create' | 'edit'>('create')
const saving = ref(false)

// 表单引用
const announcementFormRef = ref<FormInstance>()
const uploadRef = ref()
const editorRef = ref()

// 当前操作的公告
const currentAnnouncement = ref<SystemAnnouncement | null>(null)

// 公告表单
const announcementForm = reactive<SystemAnnouncement>({
  title: '',
  content: '',
  announcementType: 1,
  targetType: 0,
  priorityLevel: 2,
  publishTime: '',
  expireTime: '',
  attachmentUrl: '',
  status: 0
})

// 表单验证规则
const announcementRules: FormRules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' }
  ],
  announcementType: [
    { required: true, message: '请选择公告类型', trigger: 'change' }
  ],
  targetType: [
    { required: true, message: '请选择目标用户', trigger: 'change' }
  ],
  priorityLevel: [
    { required: true, message: '请选择优先级', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' }
  ]
}

// 上传配置
const uploadAction = '/api/system/announcements/upload'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

// 获取公告类型文本
const getAnnouncementTypeText = (type: number) => {
  const map: Record<number, string> = {
    1: '系统通知',
    2: '重要公告',
    3: '活动通知',
    4: '维护通知'
  }
  return map[type] || '未知'
}

// 获取目标用户文本
const getTargetTypeText = (type: number) => {
  const map: Record<number, string> = {
    0: '全部用户',
    1: '学生',
    2: '企业',
    3: '学校管理员'
  }
  return map[type] || '未知'
}

// 获取优先级文本
const getPriorityText = (level: number) => {
  const map: Record<number, string> = {
    1: '低',
    2: '中',
    3: '高',
    4: '紧急'
  }
  return map[level] || '中'
}

// 获取状态文本
const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '草稿',
    1: '已发布',
    2: '已下线'
  }
  return map[status] || '未知'
}

// 获取类型颜色
const getTypeColor = (type: number) => {
  const map: Record<number, string> = {
    1: 'info',
    2: 'danger',
    3: 'success',
    4: 'warning'
  }
  return map[type] || 'default'
}

// 获取目标颜色
const getTargetColor = (type: number) => {
  const map: Record<number, string> = {
    0: 'primary',
    1: 'success',
    2: 'warning',
    3: 'info'
  }
  return map[type] || 'default'
}

// 获取优先级颜色
const getPriorityColor = (level: number) => {
  const map: Record<number, string> = {
    1: 'info',
    2: 'primary',
    3: 'warning',
    4: 'danger'
  }
  return map[level] || 'default'
}

// 获取状态类型
const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    0: 'info',
    1: 'success',
    2: 'danger'
  }
  return map[status] || 'default'
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  loadAnnouncementList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    title: '',
    announcementType: undefined,
    targetType: undefined,
    priorityLevel: undefined,
    status: undefined,
    dateRange: []
  })
  handleSearch()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadAnnouncementList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadAnnouncementList()
}

// 选择变化处理
const handleSelectChange = () => {
  // 处理选择变化逻辑
}

// 创建公告
const createAnnouncement = () => {
  editMode.value = 'create'
  Object.assign(announcementForm, {
    title: '',
    content: '',
    announcementType: 1,
    targetType: 0,
    priorityLevel: 2,
    publishTime: '',
    expireTime: '',
    attachmentUrl: '',
    status: 0
  })
  showEditDialog.value = true
  
  nextTick(() => {
    initEditor()
  })
}

// 编辑公告
const editAnnouncement = (announcement: SystemAnnouncement) => {
  editMode.value = 'edit'
  Object.assign(announcementForm, announcement)
  showEditDialog.value = true
  
  nextTick(() => {
    initEditor()
  })
}

// 查看公告详情
const viewAnnouncement = (announcement: SystemAnnouncement) => {
  currentAnnouncement.value = announcement
  showDetailDialog.value = true
}

// 初始化编辑器
const initEditor = () => {
  // 这里可以集成富文本编辑器，如 TinyMCE 或 Quill
  // 暂时使用简单的 textarea
}

// 保存草稿
const handleSaveDraft = async () => {
  try {
    saving.value = true
    announcementForm.status = 0
    
    if (editMode.value === 'create') {
      await systemApi.createAnnouncement(announcementForm)
      ElMessage.success('草稿保存成功')
    } else {
      await systemApi.updateAnnouncement(announcementForm.id!, announcementForm)
      ElMessage.success('修改保存成功')
    }
    
    showEditDialog.value = false
    loadAnnouncementList()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 保存公告
const handleSaveAnnouncement = async () => {
  if (!announcementFormRef.value) return
  
  try {
    await announcementFormRef.value.validate()
    saving.value = true
    
    announcementForm.status = 1 // 发布状态
    
    if (editMode.value === 'create') {
      await systemApi.createAnnouncement(announcementForm)
      ElMessage.success('公告发布成功')
    } else {
      await systemApi.updateAnnouncement(announcementForm.id!, announcementForm)
      ElMessage.success('公告修改成功')
    }
    
    showEditDialog.value = false
    loadAnnouncementList()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 发布公告
const publishAnnouncement = async (announcement: SystemAnnouncement) => {
  try {
    await systemApi.publishAnnouncement(announcement.id!)
    announcement.status = 1
    announcement.publishTime = new Date().toLocaleString()
    ElMessage.success('公告发布成功')
    
    // 更新统计
    announcementStats.draft--
    announcementStats.published++
  } catch (error) {
    console.error('发布失败:', error)
  }
}

// 下线公告
const offlineAnnouncement = async (announcement: SystemAnnouncement) => {
  try {
    await ElMessageBox.confirm('确定要下线这个公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await systemApi.offlineAnnouncement(announcement.id!)
    announcement.status = 2
    ElMessage.success('公告已下线')
    
    // 更新统计
    announcementStats.published--
    announcementStats.offline++
  } catch (error) {
    console.error('下线失败:', error)
  }
}

// 批量发布
const batchPublish = async () => {
  try {
    await ElMessageBox.confirm(`确定要批量发布选中的 ${selectedAnnouncements.value.length} 个公告吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await systemApi.batchPublishAnnouncements(selectedAnnouncements.value)
    ElMessage.success('批量发布成功')
    selectedAnnouncements.value = []
    loadAnnouncementList()
    loadAnnouncementStats()
  } catch (error) {
    console.error('批量发布失败:', error)
  }
}

// 批量下线
const batchOffline = async () => {
  try {
    await ElMessageBox.confirm(`确定要批量下线选中的 ${selectedAnnouncements.value.length} 个公告吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await systemApi.batchOfflineAnnouncements(selectedAnnouncements.value)
    ElMessage.success('批量下线成功')
    selectedAnnouncements.value = []
    loadAnnouncementList()
    loadAnnouncementStats()
  } catch (error) {
    console.error('批量下线失败:', error)
  }
}

// 处理公告操作
const handleAnnouncementAction = async (command: string, announcement: SystemAnnouncement) => {
  switch (command) {
    case 'copy':
      await copyAnnouncement(announcement)
      break
    case 'readers':
      ElMessage.info('查看阅读者功能开发中')
      break
    case 'statistics':
      ElMessage.info('数据统计功能开发中')
      break
    case 'delete':
      await deleteAnnouncement(announcement)
      break
  }
}

// 复制公告
const copyAnnouncement = async (announcement: SystemAnnouncement) => {
  try {
    const newAnnouncement = {
      ...announcement,
      title: `${announcement.title} - 副本`,
      status: 0
    }
    delete newAnnouncement.id
    
    await systemApi.createAnnouncement(newAnnouncement)
    ElMessage.success('公告复制成功')
    loadAnnouncementList()
  } catch (error) {
    console.error('复制失败:', error)
  }
}

// 删除公告
const deleteAnnouncement = async (announcement: SystemAnnouncement) => {
  try {
    await ElMessageBox.confirm(`确定要删除公告"${announcement.title}"吗？删除后无法恢复。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await systemApi.deleteAnnouncement(announcement.id!)
    
    // 更新本地数据
    const index = announcementList.value.findIndex(item => item.id === announcement.id)
    if (index > -1) {
      announcementList.value.splice(index, 1)
      pagination.total--
    }
    
    ElMessage.success('公告删除成功')
    loadAnnouncementStats()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

// 文件上传成功
const handleUploadSuccess = (response: any) => {
  announcementForm.attachmentUrl = response.url
  ElMessage.success('文件上传成功')
}

// 文件上传失败
const handleUploadError = () => {
  ElMessage.error('文件上传失败')
}

// 文件上传前验证
const beforeUpload = (file: File) => {
  const isValidType = ['application/pdf', 'application/msword', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'image/jpeg', 'image/png'].includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isValidType) {
    ElMessage.error('文件格式不支持!')
  }
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB!')
  }
  return isValidType && isLt10M
}

// 下载附件
const downloadAttachment = (url: string) => {
  const link = document.createElement('a')
  link.href = url
  link.download = url.split('/').pop() || 'attachment'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

// 加载公告列表
const loadAnnouncementList = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...filterForm
    }
    
    const response = await systemApi.getAnnouncementList(params)
    announcementList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载公告列表失败:', error)
    ElMessage.error('加载公告列表失败')
  } finally {
    loading.value = false
  }
}

// 加载公告统计
const loadAnnouncementStats = async () => {
  try {
    const stats = await systemApi.getAnnouncementStats()
    Object.assign(announcementStats, stats)
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadAnnouncementList()
  loadAnnouncementStats()
})
</script>

<style lang="scss" scoped>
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
}

.filter-card {
  margin-bottom: 20px;
  
  .filter-form {
    margin-bottom: 0;
  }
}

.stats-section {
  margin-bottom: 20px;
  
  .stat-card {
    background: white;
    border-radius: 8px;
    padding: 20px;
    display: flex;
    align-items: center;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    
    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 50%;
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
    
    &.draft .stat-icon {
      background: #909399;
    }
    
    &.published .stat-icon {
      background: #67c23a;
    }
    
    &.offline .stat-icon {
      background: #f56c6c;
    }
    
    &.total .stat-icon {
      background: #409eff;
    }
  }
}

.announcements-card {
  .announcements-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
    
    .result-count {
      font-size: 14px;
      color: #666;
    }
    
    .header-right {
      display: flex;
      gap: 12px;
    }
  }
  
  .announcements-list {
    .announcement-card {
      border: 1px solid #ebeef5;
      border-radius: 8px;
      padding: 20px;
      margin-bottom: 16px;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      .announcement-header {
        display: flex;
        align-items: flex-start;
        margin-bottom: 16px;
        
        .announcement-select {
          margin-right: 16px;
          margin-top: 4px;
        }
        
        .announcement-info {
          flex: 1;
          
          h3 {
            margin: 0 0 8px 0;
            font-size: 18px;
            color: #333;
          }
          
          .announcement-meta {
            display: flex;
            gap: 8px;
            flex-wrap: wrap;
          }
        }
        
        .announcement-status {
          margin-left: 16px;
        }
      }
      
      .announcement-content {
        margin-bottom: 16px;
        
        .announcement-summary {
          margin-bottom: 12px;
          
          p {
            margin: 0;
            font-size: 14px;
            color: #666;
            line-height: 1.5;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 3;
            -webkit-box-orient: vertical;
          }
        }
        
        .announcement-stats {
          display: flex;
          gap: 24px;
          
          .stat-item {
            text-align: center;
            
            .stat-number,
            .stat-time {
              display: block;
              font-size: 16px;
              font-weight: 500;
              color: #333;
              margin-bottom: 4px;
            }
            
            .stat-time {
              font-size: 14px;
              color: #666;
            }
            
            .stat-label {
              font-size: 12px;
              color: #999;
            }
          }
        }
      }
      
      .announcement-actions {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-top: 16px;
        border-top: 1px solid #ebeef5;
        
        .create-time {
          font-size: 12px;
          color: #999;
        }
        
        .action-right {
          display: flex;
          gap: 8px;
        }
      }
    }
  }
}

.announcement-detail {
  .detail-header {
    margin-bottom: 24px;
    
    h2 {
      margin: 0 0 12px 0;
      color: #333;
    }
    
    .detail-meta {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
    }
  }
  
  .detail-section {
    margin: 24px 0;
    
    h3 {
      margin: 0 0 12px 0;
      color: #333;
      font-size: 16px;
    }
    
    .content {
      line-height: 1.6;
      color: #666;
    }
    
    .attachment-list {
      .attachment-item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px;
        border: 1px solid #ebeef5;
        border-radius: 4px;
        
        .el-icon {
          color: #409eff;
        }
        
        span {
          flex: 1;
          color: #333;
        }
      }
    }
  }
}

.editor-container {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  min-height: 200px;
  padding: 12px;
}

.pagination-container {
  text-align: center;
  margin-top: 32px;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .filter-form {
    .el-form-item {
      margin-bottom: 16px;
    }
  }
  
  .stats-section {
    .el-col {
      margin-bottom: 16px;
    }
  }
  
  .announcements-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .announcement-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .announcement-meta {
    gap: 4px !important;
  }
  
  .announcement-stats {
    flex-wrap: wrap;
    gap: 16px !important;
  }
  
  .announcement-actions {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .action-right {
    flex-wrap: wrap;
  }
}
</style>
