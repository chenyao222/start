<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>面试管理</h2>
        <p>管理面试流程和状态</p>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="createInterview">
          <el-icon><Plus /></el-icon>
          创建面试
        </el-button>
      </div>
    </div>
    
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
        <el-form-item label="候选人">
          <el-input
            v-model="filterForm.candidateName"
            placeholder="请输入候选人姓名"
            style="width: 150px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="岗位">
          <el-select v-model="filterForm.positionId" placeholder="请选择岗位" style="width: 200px" clearable>
            <el-option 
              v-for="position in positionOptions" 
              :key="position.id" 
              :label="position.positionName" 
              :value="position.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="面试状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" style="width: 120px" clearable>
            <el-option label="待确认" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="面试类型">
          <el-select v-model="filterForm.interviewType" placeholder="请选择类型" style="width: 120px" clearable>
            <el-option label="线下面试" :value="1" />
            <el-option label="视频面试" :value="2" />
            <el-option label="电话面试" :value="3" />
            <el-option label="在线笔试" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="面试时间">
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
    
    <!-- 面试流程看板 -->
    <el-card class="kanban-card">
      <template #header>
        <div class="card-header">
          <span>面试流程看板</span>
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button label="kanban">看板视图</el-radio-button>
            <el-radio-button label="list">列表视图</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <!-- 看板视图 -->
      <div v-if="viewMode === 'kanban'" class="kanban-view">
        <div class="kanban-columns">
          <div v-for="column in kanbanColumns" :key="column.status" class="kanban-column">
            <div class="column-header">
              <h3>{{ column.title }}</h3>
              <el-badge :value="column.count" class="column-badge" />
            </div>
            
            <div class="column-content">
              <div 
                v-for="interview in column.interviews" 
                :key="interview.id" 
                class="interview-card"
                @click="viewInterview(interview)"
              >
                <div class="card-header">
                  <div class="candidate-info">
                    <h4>{{ interview.candidateName }}</h4>
                    <span class="position-name">{{ interview.positionName }}</span>
                  </div>
                  <el-tag :type="getTypeColor(interview.interviewType)" size="small">
                    {{ getInterviewTypeText(interview.interviewType) }}
                  </el-tag>
                </div>
                
                <div class="card-content">
                  <div class="interview-time">
                    <el-icon><Clock /></el-icon>
                    <span>{{ interview.interviewTime }}</span>
                  </div>
                  <div class="interview-location" v-if="interview.interviewLocation">
                    <el-icon><LocationInformation /></el-icon>
                    <span>{{ interview.interviewLocation }}</span>
                  </div>
                  <div class="interviewer" v-if="interview.interviewer">
                    <el-icon><User /></el-icon>
                    <span>{{ interview.interviewer }}</span>
                  </div>
                </div>
                
                <div class="card-actions">
                  <el-button size="small" @click.stop="editInterview(interview)">编辑</el-button>
                  <el-dropdown @command="(command) => handleInterviewAction(command, interview)" @click.stop>
                    <el-button size="small">
                      更多
                      <el-icon><ArrowDown /></el-icon>
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item command="confirm" v-if="interview.status === 1">确认面试</el-dropdown-item>
                        <el-dropdown-item command="complete" v-if="interview.status === 2">完成面试</el-dropdown-item>
                        <el-dropdown-item command="cancel">取消面试</el-dropdown-item>
                        <el-dropdown-item command="reschedule">重新安排</el-dropdown-item>
                        <el-dropdown-item command="feedback" v-if="interview.status === 3">查看反馈</el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </div>
              </div>
              
              <div v-if="column.interviews.length === 0" class="empty-column">
                暂无面试
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 列表视图 -->
      <div v-else class="list-view">
        <el-table :data="interviewList" style="width: 100%">
          <el-table-column prop="candidateName" label="候选人" width="120" />
          <el-table-column prop="positionName" label="岗位" width="150" />
          <el-table-column prop="interviewTime" label="面试时间" width="180" />
          <el-table-column prop="interviewType" label="面试类型" width="100">
            <template #default="{ row }">
              {{ getInterviewTypeText(row.interviewType) }}
            </template>
          </el-table-column>
          <el-table-column prop="interviewer" label="面试官" width="120" />
          <el-table-column prop="interviewLocation" label="面试地点" width="150" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="viewInterview(row)">查看</el-button>
              <el-button size="small" @click="editInterview(row)">编辑</el-button>
              <el-dropdown @command="(command) => handleInterviewAction(command, row)">
                <el-button size="small">
                  更多
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="confirm" v-if="row.status === 1">确认面试</el-dropdown-item>
                    <el-dropdown-item command="complete" v-if="row.status === 2">完成面试</el-dropdown-item>
                    <el-dropdown-item command="cancel">取消面试</el-dropdown-item>
                    <el-dropdown-item command="reschedule">重新安排</el-dropdown-item>
                    <el-dropdown-item command="feedback" v-if="row.status === 3">查看反馈</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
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
      </div>
    </el-card>
    
    <!-- 面试详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="面试详情" width="70%">
      <div class="interview-detail" v-if="currentInterview">
        <div class="detail-header">
          <h2>{{ currentInterview.candidateName }} - {{ currentInterview.positionName }}</h2>
          <el-tag :type="getStatusType(currentInterview.status)">
            {{ getStatusText(currentInterview.status) }}
          </el-tag>
        </div>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="面试时间">
            {{ currentInterview.interviewTime }}
          </el-descriptions-item>
          <el-descriptions-item label="面试时长">
            {{ currentInterview.duration || '约1小时' }}
          </el-descriptions-item>
          <el-descriptions-item label="面试类型">
            {{ getInterviewTypeText(currentInterview.interviewType) }}
          </el-descriptions-item>
          <el-descriptions-item label="面试官">
            {{ currentInterview.interviewer || '待确定' }}
          </el-descriptions-item>
          <el-descriptions-item label="面试地点" :span="2">
            {{ currentInterview.interviewLocation || '线上面试' }}
          </el-descriptions-item>
          <el-descriptions-item label="联系方式" :span="2">
            {{ currentInterview.contactInfo || '无' }}
          </el-descriptions-item>
          <el-descriptions-item label="面试要求" :span="2">
            {{ currentInterview.requirements || '无特殊要求' }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            {{ currentInterview.remarks || '无' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <div class="detail-section" v-if="currentInterview.feedback">
          <h3>面试反馈</h3>
          <div class="feedback-content">
            <p><strong>面试评价：</strong>{{ currentInterview.feedback.evaluation }}</p>
            <p><strong>技能评估：</strong>{{ currentInterview.feedback.skillAssessment }}</p>
            <p><strong>综合建议：</strong>{{ currentInterview.feedback.recommendation }}</p>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="editInterview(currentInterview)">编辑面试</el-button>
      </template>
    </el-dialog>
    
    <!-- 面试编辑对话框 -->
    <el-dialog 
      v-model="showEditDialog" 
      :title="editMode === 'create' ? '创建面试' : '编辑面试'" 
      width="600px"
    >
      <el-form ref="interviewFormRef" :model="interviewForm" :rules="interviewRules" label-width="100px">
        <el-form-item label="候选人" prop="candidateId" required>
          <el-select v-model="interviewForm.candidateId" placeholder="请选择候选人" style="width: 100%">
            <el-option 
              v-for="candidate in candidateOptions" 
              :key="candidate.id" 
              :label="candidate.name" 
              :value="candidate.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="应聘岗位" prop="positionId" required>
          <el-select v-model="interviewForm.positionId" placeholder="请选择岗位" style="width: 100%">
            <el-option 
              v-for="position in positionOptions" 
              :key="position.id" 
              :label="position.positionName" 
              :value="position.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="面试时间" prop="interviewTime" required>
          <el-date-picker
            v-model="interviewForm.interviewTime"
            type="datetime"
            placeholder="请选择面试时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="面试时长" prop="duration">
          <el-input v-model="interviewForm.duration" placeholder="如：1小时" />
        </el-form-item>
        
        <el-form-item label="面试类型" prop="interviewType" required>
          <el-select v-model="interviewForm.interviewType" placeholder="请选择面试类型" style="width: 100%">
            <el-option label="线下面试" :value="1" />
            <el-option label="视频面试" :value="2" />
            <el-option label="电话面试" :value="3" />
            <el-option label="在线笔试" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="面试地点" prop="interviewLocation">
          <el-input v-model="interviewForm.interviewLocation" placeholder="请输入面试地点" />
        </el-form-item>
        
        <el-form-item label="面试官" prop="interviewer">
          <el-input v-model="interviewForm.interviewer" placeholder="请输入面试官姓名" />
        </el-form-item>
        
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="interviewForm.contactInfo" placeholder="请输入联系方式" />
        </el-form-item>
        
        <el-form-item label="面试要求" prop="requirements">
          <el-input 
            v-model="interviewForm.requirements" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入面试要求和注意事项"
          />
        </el-form-item>
        
        <el-form-item label="备注" prop="remarks">
          <el-input 
            v-model="interviewForm.remarks" 
            type="textarea" 
            :rows="2" 
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSaveInterview">
          {{ editMode === 'create' ? '创建面试' : '保存修改' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 面试反馈对话框 -->
    <el-dialog v-model="showFeedbackDialog" title="面试反馈" width="600px">
      <div class="feedback-detail" v-if="currentInterview && currentInterview.feedback">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="候选人">
            {{ currentInterview.candidateName }}
          </el-descriptions-item>
          <el-descriptions-item label="面试时间">
            {{ currentInterview.interviewTime }}
          </el-descriptions-item>
          <el-descriptions-item label="面试体验评分">
            <el-rate :value="currentInterview.feedback.experience" disabled />
          </el-descriptions-item>
          <el-descriptions-item label="面试难度">
            {{ getDifficultyText(currentInterview.feedback.difficulty) }}
          </el-descriptions-item>
          <el-descriptions-item label="面试内容">
            {{ currentInterview.feedback.content }}
          </el-descriptions-item>
          <el-descriptions-item label="建议意见">
            {{ currentInterview.feedback.suggestions || '无' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      
      <template #footer>
        <el-button @click="showFeedbackDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { 
  Plus, 
  Search, 
  Refresh, 
  ArrowDown, 
  Clock, 
  LocationInformation, 
  User 
} from '@element-plus/icons-vue'
import * as companyApi from '@/api/company'
import type { InterviewInfo, JobPosition, CandidateOption } from '@/types'

// 筛选表单
const filterForm = reactive({
  candidateName: '',
  positionId: undefined as number | undefined,
  status: undefined as number | undefined,
  interviewType: undefined as number | undefined,
  dateRange: [] as string[]
})

// 面试列表
const interviewList = ref<InterviewInfo[]>([])
const positionOptions = ref<JobPosition[]>([])
const candidateOptions = ref<CandidateOption[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 视图模式
const viewMode = ref('kanban')

// 对话框状态
const showDetailDialog = ref(false)
const showEditDialog = ref(false)
const showFeedbackDialog = ref(false)

// 编辑模式
const editMode = ref<'create' | 'edit'>('create')
const saving = ref(false)

// 表单引用
const interviewFormRef = ref<FormInstance>()

// 当前操作的面试
const currentInterview = ref<InterviewInfo | null>(null)

// 面试表单
const interviewForm = reactive<InterviewInfo>({
  candidateId: undefined,
  positionId: undefined,
  interviewTime: '',
  duration: '',
  interviewType: 1,
  interviewLocation: '',
  interviewer: '',
  contactInfo: '',
  requirements: '',
  remarks: '',
  status: 1
})

// 表单验证规则
const interviewRules: FormRules = {
  candidateId: [
    { required: true, message: '请选择候选人', trigger: 'change' }
  ],
  positionId: [
    { required: true, message: '请选择岗位', trigger: 'change' }
  ],
  interviewTime: [
    { required: true, message: '请选择面试时间', trigger: 'change' }
  ],
  interviewType: [
    { required: true, message: '请选择面试类型', trigger: 'change' }
  ]
}

// 看板列数据
const kanbanColumns = computed(() => {
  const columns = [
    { status: 1, title: '待确认', count: 0, interviews: [] as InterviewInfo[] },
    { status: 2, title: '已确认', count: 0, interviews: [] as InterviewInfo[] },
    { status: 3, title: '已完成', count: 0, interviews: [] as InterviewInfo[] },
    { status: 4, title: '已取消', count: 0, interviews: [] as InterviewInfo[] }
  ]
  
  interviewList.value.forEach(interview => {
    const column = columns.find(col => col.status === interview.status)
    if (column) {
      column.interviews.push(interview)
      column.count++
    }
  })
  
  return columns
})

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
    1: '待确认',
    2: '已确认',
    3: '已完成',
    4: '已取消'
  }
  return map[status] || '未知'
}

// 获取面试类型文本
const getInterviewTypeText = (type: number) => {
  const map: Record<number, string> = {
    1: '线下面试',
    2: '视频面试',
    3: '电话面试',
    4: '在线笔试'
  }
  return map[type] || '面试'
}

// 获取类型颜色
const getTypeColor = (type: number) => {
  const map: Record<number, string> = {
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'info'
  }
  return map[type] || 'default'
}

// 获取难度文本
const getDifficultyText = (difficulty: number) => {
  const map: Record<number, string> = {
    1: '很简单',
    2: '简单',
    3: '一般',
    4: '困难',
    5: '很困难'
  }
  return map[difficulty] || '未知'
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  loadInterviewList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    candidateName: '',
    positionId: undefined,
    status: undefined,
    interviewType: undefined,
    dateRange: []
  })
  handleSearch()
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

// 创建面试
const createInterview = () => {
  editMode.value = 'create'
  Object.assign(interviewForm, {
    candidateId: undefined,
    positionId: undefined,
    interviewTime: '',
    duration: '',
    interviewType: 1,
    interviewLocation: '',
    interviewer: '',
    contactInfo: '',
    requirements: '',
    remarks: '',
    status: 1
  })
  showEditDialog.value = true
}

// 编辑面试
const editInterview = (interview: InterviewInfo) => {
  editMode.value = 'edit'
  Object.assign(interviewForm, interview)
  showEditDialog.value = true
}

// 查看面试详情
const viewInterview = (interview: InterviewInfo) => {
  currentInterview.value = interview
  showDetailDialog.value = true
}

// 保存面试
const handleSaveInterview = async () => {
  if (!interviewFormRef.value) return
  
  try {
    await interviewFormRef.value.validate()
    saving.value = true
    
    if (editMode.value === 'create') {
      await companyApi.createInterview(interviewForm)
      ElMessage.success('面试创建成功')
    } else {
      await companyApi.updateInterview(interviewForm.id!, interviewForm)
      ElMessage.success('面试修改成功')
    }
    
    showEditDialog.value = false
    loadInterviewList()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 处理面试操作
const handleInterviewAction = async (command: string, interview: InterviewInfo) => {
  currentInterview.value = interview
  
  switch (command) {
    case 'confirm':
      await confirmInterview(interview)
      break
    case 'complete':
      await completeInterview(interview)
      break
    case 'cancel':
      await cancelInterview(interview)
      break
    case 'reschedule':
      editInterview(interview)
      break
    case 'feedback':
      showFeedbackDialog.value = true
      break
  }
}

// 确认面试
const confirmInterview = async (interview: InterviewInfo) => {
  try {
    await companyApi.updateInterviewStatus(interview.id!, 2)
    interview.status = 2
    ElMessage.success('面试已确认')
  } catch (error) {
    console.error('确认失败:', error)
  }
}

// 完成面试
const completeInterview = async (interview: InterviewInfo) => {
  try {
    await companyApi.updateInterviewStatus(interview.id!, 3)
    interview.status = 3
    ElMessage.success('面试已完成')
  } catch (error) {
    console.error('操作失败:', error)
  }
}

// 取消面试
const cancelInterview = async (interview: InterviewInfo) => {
  try {
    await ElMessageBox.confirm('确定要取消这场面试吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await companyApi.updateInterviewStatus(interview.id!, 4)
    interview.status = 4
    ElMessage.success('面试已取消')
  } catch (error) {
    console.error('取消失败:', error)
  }
}

// 加载面试列表
const loadInterviewList = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...filterForm
    }
    
    const response = await companyApi.getInterviewList(params)
    interviewList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载面试列表失败:', error)
    ElMessage.error('加载面试列表失败')
  }
}

// 加载选项数据
const loadOptions = async () => {
  try {
    // 加载岗位选项
    const positionResponse = await companyApi.getPositionList({ current: 1, size: 100, status: 2 })
    positionOptions.value = positionResponse.records
    
    // 加载候选人选项
    candidateOptions.value = await companyApi.getCandidateOptions()
  } catch (error) {
    console.error('加载选项数据失败:', error)
  }
}

onMounted(() => {
  loadInterviewList()
  loadOptions()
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

.kanban-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .kanban-view {
    .kanban-columns {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 20px;
      
      .kanban-column {
        background: #f8f9fa;
        border-radius: 8px;
        padding: 16px;
        min-height: 400px;
        
        .column-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 16px;
          
          h3 {
            margin: 0;
            font-size: 16px;
            color: #333;
          }
          
          .column-badge {
            :deep(.el-badge__content) {
              background-color: #409eff;
            }
          }
        }
        
        .column-content {
          .interview-card {
            background: white;
            border-radius: 8px;
            padding: 16px;
            margin-bottom: 12px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
            cursor: pointer;
            transition: all 0.3s;
            
            &:hover {
              box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
            }
            
            .card-header {
              display: flex;
              justify-content: space-between;
              align-items: flex-start;
              margin-bottom: 12px;
              
              .candidate-info {
                h4 {
                  margin: 0 0 4px 0;
                  font-size: 14px;
                  color: #333;
                }
                
                .position-name {
                  font-size: 12px;
                  color: #666;
                }
              }
            }
            
            .card-content {
              margin-bottom: 12px;
              
              > div {
                display: flex;
                align-items: center;
                margin-bottom: 6px;
                font-size: 12px;
                color: #666;
                
                .el-icon {
                  margin-right: 6px;
                  color: #409eff;
                }
              }
            }
            
            .card-actions {
              display: flex;
              justify-content: space-between;
              align-items: center;
            }
          }
          
          .empty-column {
            text-align: center;
            color: #999;
            font-size: 14px;
            padding: 20px 0;
          }
        }
      }
    }
  }
  
  .list-view {
    .pagination-container {
      text-align: center;
      margin-top: 32px;
    }
  }
}

.interview-detail {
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
    
    .feedback-content {
      p {
        margin: 8px 0;
        line-height: 1.6;
        color: #666;
      }
    }
  }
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
  
  .kanban-columns {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}

@media (max-width: 480px) {
  .kanban-columns {
    grid-template-columns: 1fr;
  }
}
</style>
