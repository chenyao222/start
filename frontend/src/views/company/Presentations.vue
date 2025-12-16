<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>宣讲会管理</h2>
        <p>创建和管理线上宣讲会</p>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="createPresentation">
          <el-icon><Plus /></el-icon>
          创建宣讲会
        </el-button>
      </div>
    </div>
    
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
        <el-form-item label="宣讲会名称">
          <el-input
            v-model="filterForm.title"
            placeholder="请输入宣讲会名称"
            style="width: 200px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" style="width: 120px" clearable>
            <el-option label="待开始" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已结束" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="宣讲时间">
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
    
    <!-- 宣讲会列表 -->
    <el-card class="presentations-card">
      <div class="presentations-list">
        <div v-for="presentation in presentationList" :key="presentation.id" class="presentation-card">
          <div class="presentation-header">
            <div class="presentation-info">
              <h3>{{ presentation.title }}</h3>
              <div class="presentation-meta">
                <span class="time">{{ presentation.startTime }} - {{ presentation.endTime }}</span>
                <span class="participants">{{ presentation.participantCount || 0 }} 人报名</span>
                <span class="capacity">限制 {{ presentation.maxParticipants }} 人</span>
              </div>
            </div>
            <div class="presentation-status">
              <el-tag :type="getStatusType(presentation.status)">
                {{ getStatusText(presentation.status) }}
              </el-tag>
            </div>
          </div>
          
          <div class="presentation-content">
            <div class="presentation-description">
              {{ presentation.description }}
            </div>
            
            <div class="presentation-details">
              <div class="detail-item">
                <el-icon><VideoCamera /></el-icon>
                <span>{{ presentation.platform || '在线会议' }}</span>
              </div>
              <div class="detail-item" v-if="presentation.speaker">
                <el-icon><User /></el-icon>
                <span>主讲人：{{ presentation.speaker }}</span>
              </div>
              <div class="detail-item" v-if="presentation.contactInfo">
                <el-icon><Phone /></el-icon>
                <span>联系方式：{{ presentation.contactInfo }}</span>
              </div>
            </div>
          </div>
          
          <div class="presentation-actions">
            <div class="action-left">
              <span class="create-time">创建时间：{{ presentation.createdTime }}</span>
            </div>
            <div class="action-right">
              <el-button size="small" @click="viewPresentation(presentation)">查看详情</el-button>
              <el-button size="small" @click="editPresentation(presentation)">编辑</el-button>
              <el-button 
                v-if="presentation.status === 1" 
                size="small" 
                type="success" 
                @click="startPresentation(presentation)"
              >
                开始宣讲
              </el-button>
              <el-button 
                v-if="presentation.status === 2" 
                size="small" 
                type="warning" 
                @click="endPresentation(presentation)"
              >
                结束宣讲
              </el-button>
              <el-dropdown @command="(command) => handlePresentationAction(command, presentation)">
                <el-button size="small">
                  更多
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="participants">参与者管理</el-dropdown-item>
                    <el-dropdown-item command="statistics">数据统计</el-dropdown-item>
                    <el-dropdown-item command="copy">复制宣讲会</el-dropdown-item>
                    <el-dropdown-item command="cancel" divided>取消宣讲会</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </div>
        
        <el-empty v-if="presentationList.length === 0" description="暂无宣讲会数据" />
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
    
    <!-- 宣讲会详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="宣讲会详情" width="70%">
      <div class="presentation-detail" v-if="currentPresentation">
        <div class="detail-header">
          <h2>{{ currentPresentation.title }}</h2>
          <el-tag :type="getStatusType(currentPresentation.status)">
            {{ getStatusText(currentPresentation.status) }}
          </el-tag>
        </div>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="宣讲时间">
            {{ currentPresentation.startTime }} - {{ currentPresentation.endTime }}
          </el-descriptions-item>
          <el-descriptions-item label="参与方式">
            {{ currentPresentation.platform || '在线会议' }}
          </el-descriptions-item>
          <el-descriptions-item label="主讲人">
            {{ currentPresentation.speaker || '待确定' }}
          </el-descriptions-item>
          <el-descriptions-item label="参与人数">
            {{ currentPresentation.participantCount || 0 }} / {{ currentPresentation.maxParticipants }}
          </el-descriptions-item>
          <el-descriptions-item label="会议链接" :span="2">
            <el-link :href="currentPresentation.meetingUrl" target="_blank" type="primary">
              {{ currentPresentation.meetingUrl || '暂未设置' }}
            </el-link>
          </el-descriptions-item>
          <el-descriptions-item label="联系方式" :span="2">
            {{ currentPresentation.contactInfo || '无' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <div class="detail-section">
          <h3>宣讲会介绍</h3>
          <div class="content">{{ currentPresentation.description }}</div>
        </div>
        
        <div class="detail-section" v-if="currentPresentation.agenda">
          <h3>宣讲议程</h3>
          <div class="content">{{ currentPresentation.agenda }}</div>
        </div>
        
        <div class="detail-section" v-if="currentPresentation.requirements">
          <h3>参与要求</h3>
          <div class="content">{{ currentPresentation.requirements }}</div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="editPresentation(currentPresentation)">编辑宣讲会</el-button>
      </template>
    </el-dialog>
    
    <!-- 宣讲会编辑对话框 -->
    <el-dialog 
      v-model="showEditDialog" 
      :title="editMode === 'create' ? '创建宣讲会' : '编辑宣讲会'" 
      width="70%"
    >
      <el-form ref="presentationFormRef" :model="presentationForm" :rules="presentationRules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="宣讲会名称" prop="title" required>
              <el-input v-model="presentationForm.title" placeholder="请输入宣讲会名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主讲人" prop="speaker">
              <el-input v-model="presentationForm.speaker" placeholder="请输入主讲人姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime" required>
              <el-date-picker
                v-model="presentationForm.startTime"
                type="datetime"
                placeholder="请选择开始时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime" required>
              <el-date-picker
                v-model="presentationForm.endTime"
                type="datetime"
                placeholder="请选择结束时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="参与方式" prop="platform">
              <el-select v-model="presentationForm.platform" placeholder="请选择参与方式" style="width: 100%">
                <el-option label="腾讯会议" value="腾讯会议" />
                <el-option label="钉钉会议" value="钉钉会议" />
                <el-option label="Zoom会议" value="Zoom会议" />
                <el-option label="企业微信" value="企业微信" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="参与人数限制" prop="maxParticipants" required>
              <el-input-number 
                v-model="presentationForm.maxParticipants" 
                :min="1" 
                :max="9999" 
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="会议链接" prop="meetingUrl">
          <el-input v-model="presentationForm.meetingUrl" placeholder="请输入会议链接" />
        </el-form-item>
        
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="presentationForm.contactInfo" placeholder="请输入联系方式" />
        </el-form-item>
        
        <el-form-item label="宣讲会介绍" prop="description" required>
          <el-input 
            v-model="presentationForm.description" 
            type="textarea" 
            :rows="4" 
            placeholder="请详细介绍宣讲会内容和亮点"
          />
        </el-form-item>
        
        <el-form-item label="宣讲议程" prop="agenda">
          <el-input 
            v-model="presentationForm.agenda" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入宣讲会议程安排"
          />
        </el-form-item>
        
        <el-form-item label="参与要求" prop="requirements">
          <el-input 
            v-model="presentationForm.requirements" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入参与要求和注意事项"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSavePresentation">
          {{ editMode === 'create' ? '创建宣讲会' : '保存修改' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 参与者管理对话框 -->
    <el-dialog v-model="showParticipantsDialog" title="参与者管理" width="80%">
      <div class="participants-management" v-if="currentPresentation">
        <div class="participants-header">
          <h3>{{ currentPresentation.title }} - 参与者列表</h3>
          <div class="participants-stats">
            <span>已报名：{{ participantList.length }} 人</span>
            <span>限制人数：{{ currentPresentation.maxParticipants }} 人</span>
          </div>
        </div>
        
        <el-table :data="participantList" style="width: 100%">
          <el-table-column prop="studentName" label="姓名" width="120" />
          <el-table-column prop="studentNo" label="学号" width="120" />
          <el-table-column prop="major" label="专业" width="150" />
          <el-table-column prop="phone" label="联系电话" width="130" />
          <el-table-column prop="email" label="邮箱" width="180" />
          <el-table-column prop="registrationTime" label="报名时间" width="150" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'warning'">
                {{ row.status === 1 ? '已确认' : '待确认' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="contactParticipant(row)">联系</el-button>
              <el-button size="small" type="danger" @click="removeParticipant(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <template #footer>
        <el-button @click="showParticipantsDialog = false">关闭</el-button>
        <el-button type="primary" @click="exportParticipants">导出名单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { 
  Plus, 
  Search, 
  Refresh, 
  ArrowDown, 
  VideoCamera, 
  User, 
  Phone 
} from '@element-plus/icons-vue'
import * as companyApi from '@/api/company'
import type { PresentationInfo, ParticipantInfo } from '@/types'

// 筛选表单
const filterForm = reactive({
  title: '',
  status: undefined as number | undefined,
  dateRange: [] as string[]
})

// 宣讲会列表
const presentationList = ref<PresentationInfo[]>([])
const participantList = ref<ParticipantInfo[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 对话框状态
const showDetailDialog = ref(false)
const showEditDialog = ref(false)
const showParticipantsDialog = ref(false)

// 编辑模式
const editMode = ref<'create' | 'edit'>('create')
const saving = ref(false)

// 表单引用
const presentationFormRef = ref<FormInstance>()

// 当前操作的宣讲会
const currentPresentation = ref<PresentationInfo | null>(null)

// 宣讲会表单
const presentationForm = reactive<PresentationInfo>({
  title: '',
  speaker: '',
  startTime: '',
  endTime: '',
  platform: '',
  maxParticipants: 100,
  meetingUrl: '',
  contactInfo: '',
  description: '',
  agenda: '',
  requirements: '',
  status: 1
})

// 表单验证规则
const presentationRules: FormRules = {
  title: [
    { required: true, message: '请输入宣讲会名称', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  maxParticipants: [
    { required: true, message: '请输入参与人数限制', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入宣讲会介绍', trigger: 'blur' }
  ]
}

// 获取状态类型
const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    1: 'warning',
    2: 'success',
    3: 'info',
    4: 'danger'
  }
  return map[status] || 'default'
}

// 获取状态文本
const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '待开始',
    2: '进行中',
    3: '已结束',
    4: '已取消'
  }
  return map[status] || '未知'
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  loadPresentationList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    title: '',
    status: undefined,
    dateRange: []
  })
  handleSearch()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadPresentationList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadPresentationList()
}

// 创建宣讲会
const createPresentation = () => {
  editMode.value = 'create'
  Object.assign(presentationForm, {
    title: '',
    speaker: '',
    startTime: '',
    endTime: '',
    platform: '',
    maxParticipants: 100,
    meetingUrl: '',
    contactInfo: '',
    description: '',
    agenda: '',
    requirements: '',
    status: 1
  })
  showEditDialog.value = true
}

// 编辑宣讲会
const editPresentation = (presentation: PresentationInfo) => {
  editMode.value = 'edit'
  Object.assign(presentationForm, presentation)
  showEditDialog.value = true
}

// 查看宣讲会详情
const viewPresentation = (presentation: PresentationInfo) => {
  currentPresentation.value = presentation
  showDetailDialog.value = true
}

// 保存宣讲会
const handleSavePresentation = async () => {
  if (!presentationFormRef.value) return
  
  try {
    await presentationFormRef.value.validate()
    saving.value = true
    
    if (editMode.value === 'create') {
      await companyApi.createPresentation(presentationForm)
      ElMessage.success('宣讲会创建成功')
    } else {
      await companyApi.updatePresentation(presentationForm.id!, presentationForm)
      ElMessage.success('宣讲会修改成功')
    }
    
    showEditDialog.value = false
    loadPresentationList()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 开始宣讲
const startPresentation = async (presentation: PresentationInfo) => {
  try {
    await companyApi.updatePresentationStatus(presentation.id!, 2)
    presentation.status = 2
    ElMessage.success('宣讲会已开始')
  } catch (error) {
    console.error('操作失败:', error)
  }
}

// 结束宣讲
const endPresentation = async (presentation: PresentationInfo) => {
  try {
    await companyApi.updatePresentationStatus(presentation.id!, 3)
    presentation.status = 3
    ElMessage.success('宣讲会已结束')
  } catch (error) {
    console.error('操作失败:', error)
  }
}

// 处理宣讲会操作
const handlePresentationAction = async (command: string, presentation: PresentationInfo) => {
  currentPresentation.value = presentation
  
  switch (command) {
    case 'participants':
      await loadParticipants(presentation.id!)
      showParticipantsDialog.value = true
      break
    case 'statistics':
      ElMessage.info('数据统计功能开发中')
      break
    case 'copy':
      await copyPresentation(presentation)
      break
    case 'cancel':
      await cancelPresentation(presentation)
      break
  }
}

// 复制宣讲会
const copyPresentation = async (presentation: PresentationInfo) => {
  try {
    const newPresentation = {
      ...presentation,
      title: `${presentation.title} - 副本`,
      status: 1
    }
    delete newPresentation.id
    
    await companyApi.createPresentation(newPresentation)
    ElMessage.success('宣讲会复制成功')
    loadPresentationList()
  } catch (error) {
    console.error('复制失败:', error)
  }
}

// 取消宣讲会
const cancelPresentation = async (presentation: PresentationInfo) => {
  try {
    await ElMessageBox.confirm('确定要取消这个宣讲会吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await companyApi.updatePresentationStatus(presentation.id!, 4)
    presentation.status = 4
    ElMessage.success('宣讲会已取消')
  } catch (error) {
    console.error('取消失败:', error)
  }
}

// 联系参与者
const contactParticipant = (participant: ParticipantInfo) => {
  ElMessage.info(`联系 ${participant.studentName}：${participant.phone}`)
}

// 移除参与者
const removeParticipant = async (participant: ParticipantInfo) => {
  try {
    await ElMessageBox.confirm(`确定要移除参与者"${participant.studentName}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await companyApi.removeParticipant(currentPresentation.value!.id!, participant.id!)
    
    const index = participantList.value.findIndex(item => item.id === participant.id)
    if (index > -1) {
      participantList.value.splice(index, 1)
    }
    
    ElMessage.success('参与者已移除')
  } catch (error) {
    console.error('移除失败:', error)
  }
}

// 导出参与者名单
const exportParticipants = () => {
  ElMessage.info('导出功能开发中')
}

// 加载宣讲会列表
const loadPresentationList = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...filterForm
    }
    
    const response = await companyApi.getPresentationList(params)
    presentationList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载宣讲会列表失败:', error)
    ElMessage.error('加载宣讲会列表失败')
  }
}

// 加载参与者列表
const loadParticipants = async (presentationId: number) => {
  try {
    participantList.value = await companyApi.getPresentationParticipants(presentationId)
  } catch (error) {
    console.error('加载参与者列表失败:', error)
    ElMessage.error('加载参与者列表失败')
  }
}

onMounted(() => {
  loadPresentationList()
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

.presentations-card {
  .presentations-list {
    .presentation-card {
      border: 1px solid #ebeef5;
      border-radius: 8px;
      padding: 20px;
      margin-bottom: 16px;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      .presentation-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 16px;
        
        .presentation-info {
          flex: 1;
          
          h3 {
            margin: 0 0 8px 0;
            font-size: 18px;
            color: #333;
          }
          
          .presentation-meta {
            display: flex;
            gap: 16px;
            font-size: 14px;
            color: #666;
            
            .time {
              color: #409eff;
              font-weight: 500;
            }
          }
        }
      }
      
      .presentation-content {
        margin-bottom: 16px;
        
        .presentation-description {
          font-size: 14px;
          color: #666;
          line-height: 1.5;
          margin-bottom: 12px;
          overflow: hidden;
          text-overflow: ellipsis;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
        }
        
        .presentation-details {
          display: flex;
          gap: 24px;
          
          .detail-item {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 14px;
            color: #666;
            
            .el-icon {
              color: #409eff;
            }
          }
        }
      }
      
      .presentation-actions {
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

.presentation-detail {
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
    
    h2 {
      margin: 0;
      color: #333;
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
      white-space: pre-wrap;
    }
  }
}

.participants-management {
  .participants-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      margin: 0;
      color: #333;
    }
    
    .participants-stats {
      display: flex;
      gap: 16px;
      font-size: 14px;
      color: #666;
    }
  }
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
  
  .presentation-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .presentation-meta {
    flex-wrap: wrap;
    gap: 8px !important;
  }
  
  .presentation-details {
    flex-direction: column;
    gap: 8px !important;
  }
  
  .presentation-actions {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .action-right {
    flex-wrap: wrap;
  }
  
  .participants-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>
