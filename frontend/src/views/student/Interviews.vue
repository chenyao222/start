<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>面试通知</h2>
        <p>查看和管理您的面试安排</p>
      </div>
      <div class="header-right">
        <el-select v-model="statusFilter" placeholder="筛选状态" style="width: 120px" @change="loadInterviewList">
          <el-option label="全部" value="" />
          <el-option label="待确认" :value="1" />
          <el-option label="已确认" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>
      </div>
    </div>
    
    <!-- 面试通知列表 -->
    <div class="interviews-list">
      <el-card v-for="interview in interviewList" :key="interview.id" class="interview-card">
        <div class="interview-header">
          <div class="interview-info">
            <h3>{{ interview.position.positionName }}</h3>
            <div class="company-info">
              <span class="company-name">{{ interview.position.companyName }}</span>
              <span class="location">{{ interview.position.workLocation }}</span>
            </div>
          </div>
          <div class="interview-status">
            <el-tag :type="getStatusType(interview.status)">
              {{ getStatusText(interview.status) }}
            </el-tag>
          </div>
        </div>
        
        <div class="interview-details">
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="detail-item">
                <el-icon><Calendar /></el-icon>
                <div class="detail-content">
                  <div class="label">面试时间</div>
                  <div class="value">{{ interview.interviewTime }}</div>
                </div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="detail-item">
                <el-icon><Clock /></el-icon>
                <div class="detail-content">
                  <div class="label">面试时长</div>
                  <div class="value">{{ interview.duration || '约1小时' }}</div>
                </div>
              </div>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="detail-item">
                <el-icon><LocationInformation /></el-icon>
                <div class="detail-content">
                  <div class="label">面试地点</div>
                  <div class="value">{{ interview.interviewLocation || '线上面试' }}</div>
                </div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="detail-item">
                <el-icon><User /></el-icon>
                <div class="detail-content">
                  <div class="label">面试官</div>
                  <div class="value">{{ interview.interviewer || '待确定' }}</div>
                </div>
              </div>
            </el-col>
          </el-row>
          
          <div class="detail-item" v-if="interview.interviewType">
            <el-icon><VideoCamera /></el-icon>
            <div class="detail-content">
              <div class="label">面试形式</div>
              <div class="value">{{ getInterviewTypeText(interview.interviewType) }}</div>
            </div>
          </div>
          
          <div class="detail-item" v-if="interview.requirements">
            <el-icon><Document /></el-icon>
            <div class="detail-content">
              <div class="label">面试要求</div>
              <div class="value">{{ interview.requirements }}</div>
            </div>
          </div>
          
          <div class="detail-item" v-if="interview.contactInfo">
            <el-icon><Phone /></el-icon>
            <div class="detail-content">
              <div class="label">联系方式</div>
              <div class="value">{{ interview.contactInfo }}</div>
            </div>
          </div>
        </div>
        
        <div class="interview-actions">
          <div class="action-left">
            <span class="notify-time">通知时间：{{ interview.createdTime }}</span>
          </div>
          <div class="action-right">
            <el-button 
              v-if="interview.status === 1" 
              size="small" 
              @click="confirmInterview(interview)"
            >
              确认参加
            </el-button>
            <el-button 
              v-if="interview.status === 1" 
              size="small" 
              type="danger" 
              @click="rejectInterview(interview)"
            >
              拒绝面试
            </el-button>
            <el-button 
              v-if="interview.status === 2" 
              size="small" 
              type="warning" 
              @click="requestReschedule(interview)"
            >
              申请改期
            </el-button>
            <el-button 
              v-if="interview.status === 3" 
              size="small" 
              type="primary" 
              @click="submitFeedback(interview)"
            >
              面试反馈
            </el-button>
            <el-button size="small" @click="viewDetails(interview)">查看详情</el-button>
          </div>
        </div>
      </el-card>
      
      <el-empty v-if="interviewList.length === 0" description="暂无面试通知" />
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
    
    <!-- 面试详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="面试详情" width="600px">
      <div class="interview-detail" v-if="currentInterview">
        <div class="detail-header">
          <h3>{{ currentInterview.position.positionName }}</h3>
          <p>{{ currentInterview.position.companyName }}</p>
        </div>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="面试时间">
            {{ currentInterview.interviewTime }}
          </el-descriptions-item>
          <el-descriptions-item label="面试时长">
            {{ currentInterview.duration || '约1小时' }}
          </el-descriptions-item>
          <el-descriptions-item label="面试地点">
            {{ currentInterview.interviewLocation || '线上面试' }}
          </el-descriptions-item>
          <el-descriptions-item label="面试官">
            {{ currentInterview.interviewer || '待确定' }}
          </el-descriptions-item>
          <el-descriptions-item label="面试形式">
            {{ getInterviewTypeText(currentInterview.interviewType) }}
          </el-descriptions-item>
          <el-descriptions-item label="联系方式">
            {{ currentInterview.contactInfo || '无' }}
          </el-descriptions-item>
          <el-descriptions-item label="面试要求" :span="2">
            {{ currentInterview.requirements || '无特殊要求' }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            {{ currentInterview.remarks || '无' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 申请改期对话框 -->
    <el-dialog v-model="showRescheduleDialog" title="申请改期" width="500px">
      <el-form ref="rescheduleFormRef" :model="rescheduleForm" :rules="rescheduleRules" label-width="100px">
        <el-form-item label="改期原因" prop="reason" required>
          <el-input 
            v-model="rescheduleForm.reason" 
            type="textarea" 
            :rows="3" 
            placeholder="请说明改期原因"
          />
        </el-form-item>
        <el-form-item label="期望时间" prop="preferredTime">
          <el-date-picker
            v-model="rescheduleForm.preferredTime"
            type="datetime"
            placeholder="请选择期望的面试时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="rescheduleForm.contactInfo" placeholder="请输入您的联系方式" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showRescheduleDialog = false">取消</el-button>
        <el-button type="primary" :loading="submittingReschedule" @click="handleSubmitReschedule">
          提交申请
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 面试反馈对话框 -->
    <el-dialog v-model="showFeedbackDialog" title="面试反馈" width="600px">
      <el-form ref="feedbackFormRef" :model="feedbackForm" :rules="feedbackRules" label-width="100px">
        <el-form-item label="面试体验" prop="experience" required>
          <el-rate v-model="feedbackForm.experience" :max="5" show-text />
        </el-form-item>
        <el-form-item label="面试难度" prop="difficulty" required>
          <el-select v-model="feedbackForm.difficulty" placeholder="请选择面试难度" style="width: 100%">
            <el-option label="很简单" :value="1" />
            <el-option label="简单" :value="2" />
            <el-option label="一般" :value="3" />
            <el-option label="困难" :value="4" />
            <el-option label="很困难" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="面试内容" prop="content">
          <el-input 
            v-model="feedbackForm.content" 
            type="textarea" 
            :rows="4" 
            placeholder="请描述面试内容和问题"
          />
        </el-form-item>
        <el-form-item label="建议意见" prop="suggestions">
          <el-input 
            v-model="feedbackForm.suggestions" 
            type="textarea" 
            :rows="3" 
            placeholder="对面试流程的建议（选填）"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showFeedbackDialog = false">取消</el-button>
        <el-button type="primary" :loading="submittingFeedback" @click="handleSubmitFeedback">
          提交反馈
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { 
  Calendar, 
  Clock, 
  LocationInformation, 
  User, 
  VideoCamera, 
  Document, 
  Phone 
} from '@element-plus/icons-vue'
import * as studentApi from '@/api/student'
import type { InterviewNotification } from '@/types'

// 筛选状态
const statusFilter = ref('')

// 面试列表
const interviewList = ref<InterviewNotification[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 对话框状态
const showDetailDialog = ref(false)
const showRescheduleDialog = ref(false)
const showFeedbackDialog = ref(false)

// 当前操作的面试
const currentInterview = ref<InterviewNotification | null>(null)

// 申请改期表单
const rescheduleFormRef = ref<FormInstance>()
const submittingReschedule = ref(false)
const rescheduleForm = reactive({
  reason: '',
  preferredTime: '',
  contactInfo: ''
})

const rescheduleRules: FormRules = {
  reason: [
    { required: true, message: '请输入改期原因', trigger: 'blur' }
  ]
}

// 面试反馈表单
const feedbackFormRef = ref<FormInstance>()
const submittingFeedback = ref(false)
const feedbackForm = reactive({
  experience: 0,
  difficulty: undefined as number | undefined,
  content: '',
  suggestions: ''
})

const feedbackRules: FormRules = {
  experience: [
    { required: true, message: '请评价面试体验', trigger: 'change' }
  ],
  difficulty: [
    { required: true, message: '请选择面试难度', trigger: 'change' }
  ]
}

// 状态文本映射
const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '待确认',
    2: '已确认',
    3: '已完成',
    4: '已取消'
  }
  return map[status] || '未知'
}

// 状态类型映射
const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    1: 'warning',
    2: 'success',
    3: 'info',
    4: 'danger'
  }
  return map[status] || 'default'
}

// 面试形式文本映射
const getInterviewTypeText = (type?: number) => {
  const map: Record<number, string> = {
    1: '线下面试',
    2: '视频面试',
    3: '电话面试',
    4: '在线笔试'
  }
  return type ? map[type] : '面试'
}

// 确认面试
const confirmInterview = async (interview: InterviewNotification) => {
  try {
    await ElMessageBox.confirm('确定要确认参加这场面试吗？', '确认面试', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await studentApi.confirmInterview(interview.id!, { status: 2 })
    
    interview.status = 2
    ElMessage.success('面试确认成功')
  } catch (error) {
    console.error('确认面试失败:', error)
  }
}

// 拒绝面试
const rejectInterview = async (interview: InterviewNotification) => {
  try {
    await ElMessageBox.confirm('确定要拒绝这场面试吗？', '拒绝面试', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await studentApi.confirmInterview(interview.id!, { status: 4 })
    
    interview.status = 4
    ElMessage.success('已拒绝面试')
  } catch (error) {
    console.error('拒绝面试失败:', error)
  }
}

// 申请改期
const requestReschedule = (interview: InterviewNotification) => {
  currentInterview.value = interview
  rescheduleForm.reason = ''
  rescheduleForm.preferredTime = ''
  rescheduleForm.contactInfo = ''
  showRescheduleDialog.value = true
}

// 提交改期申请
const handleSubmitReschedule = async () => {
  if (!rescheduleFormRef.value || !currentInterview.value) return
  
  try {
    await rescheduleFormRef.value.validate()
    submittingReschedule.value = true
    
    await studentApi.requestReschedule(currentInterview.value.id!, rescheduleForm)
    
    ElMessage.success('改期申请已提交')
    showRescheduleDialog.value = false
  } catch (error) {
    console.error('提交改期申请失败:', error)
  } finally {
    submittingReschedule.value = false
  }
}

// 提交面试反馈
const submitFeedback = (interview: InterviewNotification) => {
  currentInterview.value = interview
  Object.assign(feedbackForm, {
    experience: 0,
    difficulty: undefined,
    content: '',
    suggestions: ''
  })
  showFeedbackDialog.value = true
}

// 提交反馈
const handleSubmitFeedback = async () => {
  if (!feedbackFormRef.value || !currentInterview.value) return
  
  try {
    await feedbackFormRef.value.validate()
    submittingFeedback.value = true
    
    await studentApi.submitInterviewFeedback(currentInterview.value.id!, feedbackForm)
    
    ElMessage.success('反馈提交成功')
    showFeedbackDialog.value = false
  } catch (error) {
    console.error('提交反馈失败:', error)
  } finally {
    submittingFeedback.value = false
  }
}

// 查看详情
const viewDetails = (interview: InterviewNotification) => {
  currentInterview.value = interview
  showDetailDialog.value = true
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadInterviewList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadInterviewList()
}

// 加载面试列表
const loadInterviewList = async () => {
  try {
    const response = await studentApi.getInterviewList({
      current: pagination.current,
      size: pagination.size,
      status: statusFilter.value || undefined
    })
    
    interviewList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载面试列表失败:', error)
    ElMessage.error('加载面试列表失败')
  }
}

onMounted(() => {
  loadInterviewList()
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

.interviews-list {
  .interview-card {
    margin-bottom: 20px;
    
    .interview-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 20px;
      
      .interview-info {
        h3 {
          margin: 0 0 8px 0;
          font-size: 18px;
          color: #333;
        }
        
        .company-info {
          display: flex;
          gap: 16px;
          font-size: 14px;
          color: #666;
          
          .company-name {
            color: #409eff;
            font-weight: 500;
          }
        }
      }
    }
    
    .interview-details {
      margin-bottom: 20px;
      
      .detail-item {
        display: flex;
        align-items: flex-start;
        margin-bottom: 12px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .el-icon {
          margin-right: 8px;
          margin-top: 2px;
          color: #409eff;
          font-size: 16px;
        }
        
        .detail-content {
          flex: 1;
          
          .label {
            font-size: 12px;
            color: #999;
            margin-bottom: 2px;
          }
          
          .value {
            font-size: 14px;
            color: #333;
            line-height: 1.4;
          }
        }
      }
    }
    
    .interview-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 16px;
      border-top: 1px solid #ebeef5;
      
      .action-left {
        .notify-time {
          font-size: 12px;
          color: #999;
        }
      }
      
      .action-right {
        display: flex;
        gap: 8px;
      }
    }
  }
}

.interview-detail {
  .detail-header {
    text-align: center;
    margin-bottom: 24px;
    
    h3 {
      margin: 0 0 8px 0;
      color: #333;
    }
    
    p {
      margin: 0;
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
  
  .interview-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .company-info {
    flex-wrap: wrap;
    gap: 8px !important;
  }
  
  .interview-actions {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .action-right {
    flex-wrap: wrap;
  }
}
</style>
