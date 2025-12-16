<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>岗位管理</h2>
        <p>发布和管理您的招聘岗位</p>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="createPosition">
          <el-icon><Plus /></el-icon>
          发布岗位
        </el-button>
      </div>
    </div>
    
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
        <el-form-item label="岗位名称">
          <el-input
            v-model="filterForm.positionName"
            placeholder="请输入岗位名称"
            style="width: 200px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="岗位状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" style="width: 120px" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="待审核" :value="1" />
            <el-option label="已发布" :value="2" />
            <el-option label="已下线" :value="3" />
            <el-option label="已拒绝" :value="4" />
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
    
    <!-- 岗位列表 -->
    <el-card class="positions-card">
      <div class="positions-list">
        <div v-for="position in positionList" :key="position.id" class="position-card">
          <div class="position-header">
            <div class="position-info">
              <h3>{{ position.positionName }}</h3>
              <div class="position-meta">
                <span class="salary">{{ position.salaryRange }}</span>
                <span class="location">{{ position.workLocation }}</span>
                <span class="experience">{{ position.experienceRequirement }}</span>
                <span class="education">{{ getEducationText(position.educationRequirement) }}</span>
              </div>
            </div>
            <div class="position-status">
              <el-tag :type="getStatusType(position.status)">
                {{ getStatusText(position.status) }}
              </el-tag>
            </div>
          </div>
          
          <div class="position-content">
            <div class="position-description">
              {{ position.jobDescription }}
            </div>
            
            <div class="position-stats">
              <div class="stat-item">
                <span class="stat-number">{{ position.viewCount || 0 }}</span>
                <span class="stat-label">浏览量</span>
              </div>
              <div class="stat-item">
                <span class="stat-number">{{ position.applicationCount || 0 }}</span>
                <span class="stat-label">申请人数</span>
              </div>
              <div class="stat-item">
                <span class="stat-number">{{ position.recruitCount || 1 }}</span>
                <span class="stat-label">招聘人数</span>
              </div>
            </div>
          </div>
          
          <div class="position-footer">
            <div class="position-time">
              <span>发布时间：{{ position.createdTime }}</span>
              <span v-if="position.updatedTime">更新时间：{{ position.updatedTime }}</span>
            </div>
            <div class="position-actions">
              <el-button size="small" @click="viewPosition(position)">查看</el-button>
              <el-button size="small" @click="editPosition(position)">编辑</el-button>
              <el-button 
                v-if="position.status === 2" 
                size="small" 
                type="warning" 
                @click="offlinePosition(position)"
              >
                下线
              </el-button>
              <el-button 
                v-if="position.status === 3" 
                size="small" 
                type="success" 
                @click="onlinePosition(position)"
              >
                上线
              </el-button>
              <el-button 
                v-if="position.status === 0" 
                size="small" 
                type="primary" 
                @click="publishPosition(position)"
              >
                发布
              </el-button>
              <el-dropdown @command="(command) => handlePositionAction(command, position)">
                <el-button size="small">
                  更多
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="copy">复制岗位</el-dropdown-item>
                    <el-dropdown-item command="applications">查看申请</el-dropdown-item>
                    <el-dropdown-item command="statistics">数据统计</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除岗位</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </div>
        
        <el-empty v-if="positionList.length === 0" description="暂无岗位数据" />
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
    
    <!-- 岗位编辑对话框 -->
    <el-dialog 
      v-model="showEditDialog" 
      :title="editMode === 'create' ? '发布岗位' : '编辑岗位'" 
      width="80%" 
      top="5vh"
    >
      <div class="position-editor">
        <el-form ref="positionFormRef" :model="currentPosition" :rules="positionRules" label-width="120px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="岗位名称" prop="positionName" required>
                <el-input v-model="currentPosition.positionName" placeholder="请输入岗位名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="工作地点" prop="workLocation" required>
                <el-input v-model="currentPosition.workLocation" placeholder="请输入工作地点" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="薪资范围" prop="salaryRange" required>
                <el-input v-model="currentPosition.salaryRange" placeholder="如：8K-12K" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="招聘人数" prop="recruitCount" required>
                <el-input-number 
                  v-model="currentPosition.recruitCount" 
                  :min="1" 
                  :max="999" 
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="工作性质" prop="workType" required>
                <el-select v-model="currentPosition.workType" placeholder="请选择工作性质" style="width: 100%">
                  <el-option label="全职" :value="1" />
                  <el-option label="兼职" :value="2" />
                  <el-option label="实习" :value="3" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="经验要求" prop="experienceRequirement" required>
                <el-select v-model="currentPosition.experienceRequirement" placeholder="请选择经验要求" style="width: 100%">
                  <el-option label="不限" value="不限" />
                  <el-option label="应届毕业生" value="应届毕业生" />
                  <el-option label="1年以下" value="1年以下" />
                  <el-option label="1-3年" value="1-3年" />
                  <el-option label="3-5年" value="3-5年" />
                  <el-option label="5-10年" value="5-10年" />
                  <el-option label="10年以上" value="10年以上" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="学历要求" prop="educationRequirement" required>
                <el-select v-model="currentPosition.educationRequirement" placeholder="请选择学历要求" style="width: 100%">
                  <el-option label="不限" :value="0" />
                  <el-option label="专科" :value="1" />
                  <el-option label="本科" :value="2" />
                  <el-option label="硕士" :value="3" />
                  <el-option label="博士" :value="4" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="紧急程度" prop="urgencyLevel">
                <el-select v-model="currentPosition.urgencyLevel" placeholder="请选择紧急程度" style="width: 100%">
                  <el-option label="普通" :value="1" />
                  <el-option label="较急" :value="2" />
                  <el-option label="紧急" :value="3" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="技能要求" prop="skillTags">
            <el-input 
              v-model="currentPosition.skillTags" 
              placeholder="请输入技能要求，用逗号分隔，如：Java,Spring,MySQL"
            />
          </el-form-item>
          
          <el-form-item label="岗位描述" prop="jobDescription" required>
            <el-input 
              v-model="currentPosition.jobDescription" 
              type="textarea" 
              :rows="4" 
              placeholder="请详细描述岗位职责和工作内容"
            />
          </el-form-item>
          
          <el-form-item label="任职要求" prop="jobRequirements" required>
            <el-input 
              v-model="currentPosition.jobRequirements" 
              type="textarea" 
              :rows="4" 
              placeholder="请详细描述任职要求"
            />
          </el-form-item>
          
          <el-form-item label="福利待遇" prop="welfareBenefits">
            <el-input 
              v-model="currentPosition.welfareBenefits" 
              type="textarea" 
              :rows="3" 
              placeholder="请描述福利待遇，如：五险一金、带薪年假、弹性工作等"
            />
          </el-form-item>
          
          <el-form-item label="联系方式" prop="contactInfo">
            <el-input v-model="currentPosition.contactInfo" placeholder="请输入联系方式" />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button @click="handleSaveDraft">保存草稿</el-button>
        <el-button type="primary" :loading="saving" @click="handleSavePosition">
          {{ editMode === 'create' ? '发布岗位' : '保存修改' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 岗位详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="岗位详情" width="70%">
      <div class="position-detail" v-if="currentPosition">
        <div class="detail-header">
          <h2>{{ currentPosition.positionName }}</h2>
          <div class="detail-meta">
            <span class="salary">{{ currentPosition.salaryRange }}</span>
            <span class="location">{{ currentPosition.workLocation }}</span>
            <el-tag :type="getStatusType(currentPosition.status)">
              {{ getStatusText(currentPosition.status) }}
            </el-tag>
          </div>
        </div>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="工作性质">
            {{ getWorkTypeText(currentPosition.workType) }}
          </el-descriptions-item>
          <el-descriptions-item label="招聘人数">
            {{ currentPosition.recruitCount }}人
          </el-descriptions-item>
          <el-descriptions-item label="经验要求">
            {{ currentPosition.experienceRequirement }}
          </el-descriptions-item>
          <el-descriptions-item label="学历要求">
            {{ getEducationText(currentPosition.educationRequirement) }}
          </el-descriptions-item>
          <el-descriptions-item label="技能要求" :span="2">
            {{ currentPosition.skillTags }}
          </el-descriptions-item>
        </el-descriptions>
        
        <div class="detail-section">
          <h3>岗位描述</h3>
          <div class="content">{{ currentPosition.jobDescription }}</div>
        </div>
        
        <div class="detail-section">
          <h3>任职要求</h3>
          <div class="content">{{ currentPosition.jobRequirements }}</div>
        </div>
        
        <div class="detail-section" v-if="currentPosition.welfareBenefits">
          <h3>福利待遇</h3>
          <div class="content">{{ currentPosition.welfareBenefits }}</div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="editPosition(currentPosition)">编辑岗位</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Plus, Search, Refresh, ArrowDown } from '@element-plus/icons-vue'
import * as companyApi from '@/api/company'
import type { JobPosition } from '@/types'

const router = useRouter()

// 筛选表单
const filterForm = reactive({
  positionName: '',
  status: undefined as number | undefined,
  dateRange: [] as string[]
})

// 岗位列表
const positionList = ref<JobPosition[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 对话框状态
const showEditDialog = ref(false)
const showDetailDialog = ref(false)

// 编辑模式
const editMode = ref<'create' | 'edit'>('create')
const saving = ref(false)

// 表单引用
const positionFormRef = ref<FormInstance>()

// 当前操作的岗位
const currentPosition = ref<JobPosition>({
  companyId: 1,
  positionName: '',
  workLocation: '',
  salaryRange: '',
  recruitCount: 1,
  workType: 1,
  experienceRequirement: '',
  educationRequirement: 0,
  urgencyLevel: 1,
  skillTags: '',
  jobDescription: '',
  jobRequirements: '',
  welfareBenefits: '',
  contactInfo: '',
  status: 0
})

// 表单验证规则
const positionRules: FormRules = {
  positionName: [
    { required: true, message: '请输入岗位名称', trigger: 'blur' }
  ],
  workLocation: [
    { required: true, message: '请输入工作地点', trigger: 'blur' }
  ],
  salaryRange: [
    { required: true, message: '请输入薪资范围', trigger: 'blur' }
  ],
  recruitCount: [
    { required: true, message: '请输入招聘人数', trigger: 'blur' }
  ],
  workType: [
    { required: true, message: '请选择工作性质', trigger: 'change' }
  ],
  experienceRequirement: [
    { required: true, message: '请选择经验要求', trigger: 'change' }
  ],
  educationRequirement: [
    { required: true, message: '请选择学历要求', trigger: 'change' }
  ],
  jobDescription: [
    { required: true, message: '请输入岗位描述', trigger: 'blur' }
  ],
  jobRequirements: [
    { required: true, message: '请输入任职要求', trigger: 'blur' }
  ]
}

// 获取状态类型
const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'danger',
    4: 'danger'
  }
  return map[status] || 'default'
}

// 获取状态文本
const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '草稿',
    1: '待审核',
    2: '已发布',
    3: '已下线',
    4: '已拒绝'
  }
  return map[status] || '未知'
}

// 获取学历文本
const getEducationText = (level: number) => {
  const map: Record<number, string> = {
    0: '不限',
    1: '专科',
    2: '本科',
    3: '硕士',
    4: '博士'
  }
  return map[level] || '不限'
}

// 获取工作性质文本
const getWorkTypeText = (type: number) => {
  const map: Record<number, string> = {
    1: '全职',
    2: '兼职',
    3: '实习'
  }
  return map[type] || '全职'
}

// 搜索岗位
const handleSearch = () => {
  pagination.current = 1
  loadPositionList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    positionName: '',
    status: undefined,
    dateRange: []
  })
  handleSearch()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadPositionList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadPositionList()
}

// 创建岗位
const createPosition = () => {
  editMode.value = 'create'
  currentPosition.value = {
    companyId: 1,
    positionName: '',
    workLocation: '',
    salaryRange: '',
    recruitCount: 1,
    workType: 1,
    experienceRequirement: '',
    educationRequirement: 0,
    urgencyLevel: 1,
    skillTags: '',
    jobDescription: '',
    jobRequirements: '',
    welfareBenefits: '',
    contactInfo: '',
    status: 0
  }
  showEditDialog.value = true
}

// 编辑岗位
const editPosition = (position: JobPosition) => {
  editMode.value = 'edit'
  currentPosition.value = { ...position }
  showEditDialog.value = true
}

// 查看岗位
const viewPosition = (position: JobPosition) => {
  currentPosition.value = position
  showDetailDialog.value = true
}

// 保存草稿
const handleSaveDraft = async () => {
  try {
    saving.value = true
    currentPosition.value.status = 0
    
    if (editMode.value === 'create') {
      await companyApi.createPosition(currentPosition.value)
      ElMessage.success('草稿保存成功')
    } else {
      await companyApi.updatePosition(currentPosition.value.id!, currentPosition.value)
      ElMessage.success('修改保存成功')
    }
    
    showEditDialog.value = false
    loadPositionList()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 保存岗位
const handleSavePosition = async () => {
  if (!positionFormRef.value) return
  
  try {
    await positionFormRef.value.validate()
    saving.value = true
    
    currentPosition.value.status = 1 // 待审核状态
    
    if (editMode.value === 'create') {
      await companyApi.createPosition(currentPosition.value)
      ElMessage.success('岗位发布成功，等待审核')
    } else {
      await companyApi.updatePosition(currentPosition.value.id!, currentPosition.value)
      ElMessage.success('岗位修改成功')
    }
    
    showEditDialog.value = false
    loadPositionList()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 下线岗位
const offlinePosition = async (position: JobPosition) => {
  try {
    await ElMessageBox.confirm('确定要下线这个岗位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await companyApi.updatePositionStatus(position.id!, 3)
    position.status = 3
    ElMessage.success('岗位已下线')
  } catch (error) {
    console.error('下线失败:', error)
  }
}

// 上线岗位
const onlinePosition = async (position: JobPosition) => {
  try {
    await companyApi.updatePositionStatus(position.id!, 2)
    position.status = 2
    ElMessage.success('岗位已上线')
  } catch (error) {
    console.error('上线失败:', error)
  }
}

// 发布岗位
const publishPosition = async (position: JobPosition) => {
  try {
    await companyApi.updatePositionStatus(position.id!, 1)
    position.status = 1
    ElMessage.success('岗位已提交审核')
  } catch (error) {
    console.error('发布失败:', error)
  }
}

// 处理岗位操作
const handlePositionAction = async (command: string, position: JobPosition) => {
  switch (command) {
    case 'copy':
      await copyPosition(position)
      break
    case 'applications':
      router.push(`/company/resumes?positionId=${position.id}`)
      break
    case 'statistics':
      ElMessage.info('数据统计功能开发中')
      break
    case 'delete':
      await deletePosition(position)
      break
  }
}

// 复制岗位
const copyPosition = async (position: JobPosition) => {
  try {
    const newPosition = {
      ...position,
      positionName: `${position.positionName} - 副本`,
      status: 0
    }
    delete newPosition.id
    
    await companyApi.createPosition(newPosition)
    ElMessage.success('岗位复制成功')
    loadPositionList()
  } catch (error) {
    console.error('复制失败:', error)
  }
}

// 删除岗位
const deletePosition = async (position: JobPosition) => {
  try {
    await ElMessageBox.confirm('确定要删除这个岗位吗？删除后无法恢复。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await companyApi.deletePosition(position.id!)
    
    // 更新本地数据
    const index = positionList.value.findIndex(item => item.id === position.id)
    if (index > -1) {
      positionList.value.splice(index, 1)
      pagination.total--
    }
    
    ElMessage.success('岗位删除成功')
  } catch (error) {
    console.error('删除失败:', error)
  }
}

// 加载岗位列表
const loadPositionList = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...filterForm
    }
    
    const response = await companyApi.getPositionList(params)
    positionList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载岗位列表失败:', error)
    ElMessage.error('加载岗位列表失败')
  }
}

onMounted(() => {
  loadPositionList()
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

.positions-card {
  .positions-list {
    .position-card {
      border: 1px solid #ebeef5;
      border-radius: 8px;
      padding: 20px;
      margin-bottom: 16px;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      .position-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 16px;
        
        .position-info {
          flex: 1;
          
          h3 {
            margin: 0 0 8px 0;
            font-size: 18px;
            color: #333;
          }
          
          .position-meta {
            display: flex;
            gap: 16px;
            font-size: 14px;
            color: #666;
            
            .salary {
              color: #f56c6c;
              font-weight: 600;
            }
          }
        }
      }
      
      .position-content {
        margin-bottom: 16px;
        
        .position-description {
          font-size: 14px;
          color: #666;
          line-height: 1.5;
          margin-bottom: 16px;
          overflow: hidden;
          text-overflow: ellipsis;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
        }
        
        .position-stats {
          display: flex;
          gap: 24px;
          
          .stat-item {
            text-align: center;
            
            .stat-number {
              display: block;
              font-size: 20px;
              font-weight: 600;
              color: #409eff;
              margin-bottom: 4px;
            }
            
            .stat-label {
              font-size: 12px;
              color: #999;
            }
          }
        }
      }
      
      .position-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-top: 16px;
        border-top: 1px solid #ebeef5;
        
        .position-time {
          display: flex;
          flex-direction: column;
          gap: 4px;
          font-size: 12px;
          color: #999;
        }
        
        .position-actions {
          display: flex;
          gap: 8px;
        }
      }
    }
  }
}

.position-editor {
  max-height: 60vh;
  overflow-y: auto;
}

.position-detail {
  .detail-header {
    margin-bottom: 24px;
    
    h2 {
      margin: 0 0 12px 0;
      color: #333;
    }
    
    .detail-meta {
      display: flex;
      align-items: center;
      gap: 16px;
      
      .salary {
        font-size: 18px;
        font-weight: 600;
        color: #f56c6c;
      }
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
  
  .position-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .position-meta {
    flex-wrap: wrap;
    gap: 8px !important;
  }
  
  .position-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .position-actions {
    flex-wrap: wrap;
  }
}
</style>
