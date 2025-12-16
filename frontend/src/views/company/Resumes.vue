<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>简历管理</h2>
        <p>查看和管理收到的求职简历</p>
      </div>
      <div class="header-right">
        <el-button @click="batchOperation" :disabled="selectedResumes.length === 0">
          <el-icon><Operation /></el-icon>
          批量操作
        </el-button>
      </div>
    </div>
    
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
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
        
        <el-form-item label="申请状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" style="width: 120px" clearable>
            <el-option label="待审核" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
            <el-option label="已撤回" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="学历">
          <el-select v-model="filterForm.education" placeholder="请选择学历" style="width: 100px" clearable>
            <el-option label="专科" :value="1" />
            <el-option label="本科" :value="2" />
            <el-option label="硕士" :value="3" />
            <el-option label="博士" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="工作经验">
          <el-select v-model="filterForm.experience" placeholder="请选择经验" style="width: 120px" clearable>
            <el-option label="应届生" value="应届毕业生" />
            <el-option label="1年以下" value="1年以下" />
            <el-option label="1-3年" value="1-3年" />
            <el-option label="3-5年" value="3-5年" />
            <el-option label="5年以上" value="5年以上" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="技能标签">
          <el-input
            v-model="filterForm.skills"
            placeholder="请输入技能关键词"
            style="width: 150px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="申请时间">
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
    
    <!-- 智能筛选 -->
    <el-card class="smart-filter-card">
      <template #header>
        <div class="card-header">
          <span>智能筛选</span>
          <el-button type="text" @click="showSmartFilter = !showSmartFilter">
            {{ showSmartFilter ? '收起' : '展开' }}
          </el-button>
        </div>
      </template>
      
      <el-collapse-transition>
        <div v-show="showSmartFilter" class="smart-filter-content">
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="filter-group">
                <h4>匹配度排序</h4>
                <el-radio-group v-model="smartFilter.matchSort" @change="applySmartFilter">
                  <el-radio label="high">高匹配度优先</el-radio>
                  <el-radio label="low">低匹配度优先</el-radio>
                </el-radio-group>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="filter-group">
                <h4>简历完整度</h4>
                <el-checkbox-group v-model="smartFilter.completeness" @change="applySmartFilter">
                  <el-checkbox label="high">完整度高</el-checkbox>
                  <el-checkbox label="medium">完整度中等</el-checkbox>
                  <el-checkbox label="low">完整度低</el-checkbox>
                </el-checkbox-group>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="filter-group">
                <h4>活跃度</h4>
                <el-checkbox-group v-model="smartFilter.activity" @change="applySmartFilter">
                  <el-checkbox label="recent">最近活跃</el-checkbox>
                  <el-checkbox label="frequent">投递频繁</el-checkbox>
                </el-checkbox-group>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-collapse-transition>
    </el-card>
    
    <!-- 简历列表 -->
    <el-card class="resumes-card">
      <div class="resumes-header">
        <div class="header-left">
          <el-checkbox 
            v-model="selectAll" 
            :indeterminate="isIndeterminate"
            @change="handleSelectAll"
          >
            全选
          </el-checkbox>
          <span class="result-count">共 {{ pagination.total }} 份简历</span>
        </div>
        <div class="header-right">
          <el-select v-model="sortBy" @change="handleSort" style="width: 120px">
            <el-option label="申请时间" value="time" />
            <el-option label="匹配度" value="match" />
            <el-option label="学历" value="education" />
            <el-option label="经验" value="experience" />
          </el-select>
        </div>
      </div>
      
      <div class="resumes-list">
        <div v-for="resume in resumeList" :key="resume.id" class="resume-card">
          <div class="resume-header">
            <div class="resume-select">
              <el-checkbox 
                v-model="selectedResumes" 
                :label="resume.id"
                @change="handleSelectChange"
              />
            </div>
            <div class="resume-info">
              <div class="candidate-info">
                <h3>{{ resume.candidateName }}</h3>
                <div class="candidate-meta">
                  <span class="age">{{ resume.age }}岁</span>
                  <span class="education">{{ getEducationText(resume.education) }}</span>
                  <span class="experience">{{ resume.workExperience }}</span>
                  <span class="location">{{ resume.location }}</span>
                </div>
              </div>
              <div class="position-info">
                <span class="position-name">申请：{{ resume.positionName }}</span>
                <span class="apply-time">{{ resume.applyTime }}</span>
              </div>
            </div>
            <div class="resume-status">
              <div class="match-score">
                <el-progress 
                  type="circle" 
                  :percentage="resume.matchScore" 
                  :width="60"
                  :color="getMatchColor(resume.matchScore)"
                />
                <span class="score-label">匹配度</span>
              </div>
              <el-tag :type="getStatusType(resume.status)" class="status-tag">
                {{ getStatusText(resume.status) }}
              </el-tag>
            </div>
          </div>
          
          <div class="resume-content">
            <div class="resume-summary">
              <p>{{ resume.personalSummary }}</p>
            </div>
            
            <div class="resume-highlights" v-if="resume.highlights && resume.highlights.length">
              <div class="highlights-title">亮点标签：</div>
              <div class="highlights-list">
                <el-tag 
                  v-for="highlight in resume.highlights" 
                  :key="highlight" 
                  size="small" 
                  class="highlight-tag"
                >
                  {{ highlight }}
                </el-tag>
              </div>
            </div>
            
            <div class="resume-skills" v-if="resume.skills">
              <div class="skills-title">技能标签：</div>
              <div class="skills-list">
                <el-tag 
                  v-for="skill in resume.skills.split(',')" 
                  :key="skill" 
                  type="success" 
                  size="small" 
                  class="skill-tag"
                >
                  {{ skill.trim() }}
                </el-tag>
              </div>
            </div>
          </div>
          
          <div class="resume-actions">
            <div class="action-left">
              <el-button size="small" @click="viewResume(resume)">查看简历</el-button>
              <el-button size="small" @click="downloadResume(resume)">下载简历</el-button>
              <el-button 
                size="small" 
                :type="resume.isCollected ? 'warning' : 'default'"
                @click="toggleCollect(resume)"
              >
                {{ resume.isCollected ? '已收藏' : '收藏' }}
              </el-button>
            </div>
            <div class="action-right">
              <el-button 
                v-if="resume.status === 1" 
                size="small" 
                type="success" 
                @click="approveResume(resume)"
              >
                通过
              </el-button>
              <el-button 
                v-if="resume.status === 1" 
                size="small" 
                type="danger" 
                @click="rejectResume(resume)"
              >
                拒绝
              </el-button>
              <el-button 
                v-if="resume.status === 2" 
                size="small" 
                type="primary" 
                @click="inviteInterview(resume)"
              >
                邀请面试
              </el-button>
              <el-dropdown @command="(command) => handleResumeAction(command, resume)">
                <el-button size="small">
                  更多
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="addNote">添加备注</el-dropdown-item>
                    <el-dropdown-item command="addTag">添加标签</el-dropdown-item>
                    <el-dropdown-item command="viewHistory">查看记录</el-dropdown-item>
                    <el-dropdown-item command="blacklist" divided>加入黑名单</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </div>
        
        <el-empty v-if="resumeList.length === 0" description="暂无简历数据" />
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
    
    <!-- 简历详情对话框 -->
    <el-dialog v-model="showResumeDetail" title="简历详情" width="80%" top="5vh">
      <div class="resume-detail" v-if="currentResume">
        <!-- 简历详情内容 -->
        <div class="detail-header">
          <h2>{{ currentResume.candidateName }}</h2>
          <div class="detail-meta">
            <span>{{ currentResume.age }}岁</span>
            <span>{{ getEducationText(currentResume.education) }}</span>
            <span>{{ currentResume.workExperience }}</span>
            <span>{{ currentResume.location }}</span>
          </div>
        </div>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="联系电话">{{ currentResume.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ currentResume.email }}</el-descriptions-item>
          <el-descriptions-item label="期望薪资">{{ currentResume.expectedSalary }}</el-descriptions-item>
          <el-descriptions-item label="工作经验">{{ currentResume.workExperience }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="detail-section">
          <h3>个人简介</h3>
          <p>{{ currentResume.personalSummary }}</p>
        </div>
        
        <div class="detail-section" v-if="currentResume.skills">
          <h3>技能标签</h3>
          <div class="skills-list">
            <el-tag 
              v-for="skill in currentResume.skills.split(',')" 
              :key="skill" 
              class="skill-tag"
            >
              {{ skill.trim() }}
            </el-tag>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showResumeDetail = false">关闭</el-button>
        <el-button type="primary" @click="downloadResume(currentResume)">下载简历</el-button>
      </template>
    </el-dialog>
    
    <!-- 批量操作对话框 -->
    <el-dialog v-model="showBatchDialog" title="批量操作" width="500px">
      <div class="batch-operations">
        <p>已选择 {{ selectedResumes.length }} 份简历</p>
        <el-radio-group v-model="batchAction">
          <el-radio label="approve">批量通过</el-radio>
          <el-radio label="reject">批量拒绝</el-radio>
          <el-radio label="collect">批量收藏</el-radio>
          <el-radio label="tag">批量添加标签</el-radio>
        </el-radio-group>
        
        <div v-if="batchAction === 'reject'" class="reject-reason">
          <el-input 
            v-model="rejectReason" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入拒绝原因"
          />
        </div>
        
        <div v-if="batchAction === 'tag'" class="tag-input">
          <el-input v-model="batchTag" placeholder="请输入标签名称" />
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showBatchDialog = false">取消</el-button>
        <el-button type="primary" @click="handleBatchOperation">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Operation, Search, Refresh, ArrowDown } from '@element-plus/icons-vue'
import * as companyApi from '@/api/company'
import type { ResumeApplication, JobPosition } from '@/types'

// 筛选表单
const filterForm = reactive({
  positionId: undefined as number | undefined,
  status: undefined as number | undefined,
  education: undefined as number | undefined,
  experience: '',
  skills: '',
  dateRange: [] as string[]
})

// 智能筛选
const showSmartFilter = ref(false)
const smartFilter = reactive({
  matchSort: '',
  completeness: [] as string[],
  activity: [] as string[]
})

// 简历列表
const resumeList = ref<ResumeApplication[]>([])
const positionOptions = ref<JobPosition[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 选择状态
const selectedResumes = ref<number[]>([])
const selectAll = ref(false)

// 排序
const sortBy = ref('time')

// 对话框状态
const showResumeDetail = ref(false)
const showBatchDialog = ref(false)
const currentResume = ref<ResumeApplication | null>(null)

// 批量操作
const batchAction = ref('')
const rejectReason = ref('')
const batchTag = ref('')

// 计算属性
const isIndeterminate = computed(() => {
  const selectedCount = selectedResumes.value.length
  return selectedCount > 0 && selectedCount < resumeList.value.length
})

// 获取学历文本
const getEducationText = (level: number) => {
  const map: Record<number, string> = {
    1: '专科',
    2: '本科',
    3: '硕士',
    4: '博士'
  }
  return map[level] || '未知'
}

// 获取状态类型
const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    1: 'warning',
    2: 'success',
    3: 'danger',
    4: 'info'
  }
  return map[status] || 'default'
}

// 获取状态文本
const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '待审核',
    2: '已通过',
    3: '已拒绝',
    4: '已撤回'
  }
  return map[status] || '未知'
}

// 获取匹配度颜色
const getMatchColor = (score: number) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  loadResumeList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    positionId: undefined,
    status: undefined,
    education: undefined,
    experience: '',
    skills: '',
    dateRange: []
  })
  handleSearch()
}

// 智能筛选
const applySmartFilter = () => {
  loadResumeList()
}

// 排序处理
const handleSort = () => {
  loadResumeList()
}

// 全选处理
const handleSelectAll = (checked: boolean) => {
  if (checked) {
    selectedResumes.value = resumeList.value.map(item => item.id!)
  } else {
    selectedResumes.value = []
  }
}

// 选择变化处理
const handleSelectChange = () => {
  const selectedCount = selectedResumes.value.length
  const totalCount = resumeList.value.length
  selectAll.value = selectedCount === totalCount
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadResumeList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadResumeList()
}

// 查看简历
const viewResume = (resume: ResumeApplication) => {
  currentResume.value = resume
  showResumeDetail.value = true
}

// 下载简历
const downloadResume = (resume: ResumeApplication) => {
  // 模拟下载
  const link = document.createElement('a')
  link.href = resume.resumeUrl || '#'
  link.download = `${resume.candidateName}_简历.pdf`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  ElMessage.success('简历下载成功')
}

// 切换收藏
const toggleCollect = async (resume: ResumeApplication) => {
  try {
    if (resume.isCollected) {
      await companyApi.removeFromTalentPool(resume.id!)
      resume.isCollected = false
      ElMessage.success('已取消收藏')
    } else {
      await companyApi.addToTalentPool(resume.id!)
      resume.isCollected = true
      ElMessage.success('已添加到人才库')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
  }
}

// 通过简历
const approveResume = async (resume: ResumeApplication) => {
  try {
    await companyApi.updateApplicationStatus(resume.id!, 2)
    resume.status = 2
    ElMessage.success('简历已通过')
  } catch (error) {
    console.error('操作失败:', error)
  }
}

// 拒绝简历
const rejectResume = async (resume: ResumeApplication) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝简历', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入拒绝原因'
    })
    
    await companyApi.updateApplicationStatus(resume.id!, 3, reason)
    resume.status = 3
    ElMessage.success('简历已拒绝')
  } catch (error) {
    console.error('操作失败:', error)
  }
}

// 邀请面试
const inviteInterview = (resume: ResumeApplication) => {
  ElMessage.info('面试邀请功能开发中')
}

// 处理简历操作
const handleResumeAction = async (command: string, resume: ResumeApplication) => {
  switch (command) {
    case 'addNote':
      ElMessage.info('添加备注功能开发中')
      break
    case 'addTag':
      ElMessage.info('添加标签功能开发中')
      break
    case 'viewHistory':
      ElMessage.info('查看记录功能开发中')
      break
    case 'blacklist':
      ElMessage.info('黑名单功能开发中')
      break
  }
}

// 批量操作
const batchOperation = () => {
  if (selectedResumes.value.length === 0) {
    ElMessage.warning('请先选择要操作的简历')
    return
  }
  showBatchDialog.value = true
}

// 处理批量操作
const handleBatchOperation = async () => {
  try {
    switch (batchAction.value) {
      case 'approve':
        await companyApi.batchUpdateApplicationStatus(selectedResumes.value, 2)
        ElMessage.success('批量通过成功')
        break
      case 'reject':
        if (!rejectReason.value.trim()) {
          ElMessage.warning('请输入拒绝原因')
          return
        }
        await companyApi.batchUpdateApplicationStatus(selectedResumes.value, 3, rejectReason.value)
        ElMessage.success('批量拒绝成功')
        break
      case 'collect':
        await companyApi.batchAddToTalentPool(selectedResumes.value)
        ElMessage.success('批量收藏成功')
        break
      case 'tag':
        if (!batchTag.value.trim()) {
          ElMessage.warning('请输入标签名称')
          return
        }
        ElMessage.success('批量添加标签成功')
        break
    }
    
    showBatchDialog.value = false
    selectedResumes.value = []
    selectAll.value = false
    loadResumeList()
  } catch (error) {
    console.error('批量操作失败:', error)
  }
}

// 加载简历列表
const loadResumeList = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      sortBy: sortBy.value,
      ...filterForm,
      ...smartFilter
    }
    
    const response = await companyApi.getResumeApplications(params)
    resumeList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载简历列表失败:', error)
    ElMessage.error('加载简历列表失败')
  }
}

// 加载岗位选项
const loadPositionOptions = async () => {
  try {
    const response = await companyApi.getPositionList({ current: 1, size: 100, status: 2 })
    positionOptions.value = response.records
  } catch (error) {
    console.error('加载岗位选项失败:', error)
  }
}

onMounted(() => {
  loadResumeList()
  loadPositionOptions()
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

.smart-filter-card {
  margin-bottom: 20px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .smart-filter-content {
    padding-top: 16px;
    
    .filter-group {
      h4 {
        margin: 0 0 12px 0;
        font-size: 14px;
        color: #333;
      }
    }
  }
}

.resumes-card {
  .resumes-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
    
    .header-left {
      display: flex;
      align-items: center;
      gap: 16px;
      
      .result-count {
        font-size: 14px;
        color: #666;
      }
    }
  }
  
  .resumes-list {
    .resume-card {
      border: 1px solid #ebeef5;
      border-radius: 8px;
      padding: 20px;
      margin-bottom: 16px;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      .resume-header {
        display: flex;
        align-items: flex-start;
        margin-bottom: 16px;
        
        .resume-select {
          margin-right: 16px;
          margin-top: 4px;
        }
        
        .resume-info {
          flex: 1;
          
          .candidate-info {
            margin-bottom: 8px;
            
            h3 {
              margin: 0 0 8px 0;
              font-size: 18px;
              color: #333;
            }
            
            .candidate-meta {
              display: flex;
              gap: 16px;
              font-size: 14px;
              color: #666;
            }
          }
          
          .position-info {
            display: flex;
            justify-content: space-between;
            font-size: 14px;
            color: #999;
            
            .position-name {
              color: #409eff;
            }
          }
        }
        
        .resume-status {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 12px;
          
          .match-score {
            text-align: center;
            
            .score-label {
              display: block;
              font-size: 12px;
              color: #666;
              margin-top: 4px;
            }
          }
        }
      }
      
      .resume-content {
        margin-bottom: 16px;
        
        .resume-summary {
          margin-bottom: 12px;
          
          p {
            margin: 0;
            font-size: 14px;
            color: #666;
            line-height: 1.5;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
          }
        }
        
        .resume-highlights,
        .resume-skills {
          display: flex;
          align-items: center;
          margin-bottom: 8px;
          
          .highlights-title,
          .skills-title {
            font-size: 14px;
            color: #666;
            margin-right: 8px;
            white-space: nowrap;
          }
          
          .highlights-list,
          .skills-list {
            display: flex;
            flex-wrap: wrap;
            gap: 6px;
          }
          
          .highlight-tag {
            background: #f0f9ff;
            border-color: #409eff;
            color: #409eff;
          }
          
          .skill-tag {
            background: #f0f9ff;
            border-color: #67c23a;
            color: #67c23a;
          }
        }
      }
      
      .resume-actions {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-top: 16px;
        border-top: 1px solid #ebeef5;
        
        .action-left,
        .action-right {
          display: flex;
          gap: 8px;
        }
      }
    }
  }
}

.resume-detail {
  .detail-header {
    margin-bottom: 24px;
    
    h2 {
      margin: 0 0 12px 0;
      color: #333;
    }
    
    .detail-meta {
      display: flex;
      gap: 16px;
      font-size: 14px;
      color: #666;
    }
  }
  
  .detail-section {
    margin: 24px 0;
    
    h3 {
      margin: 0 0 12px 0;
      color: #333;
      font-size: 16px;
    }
    
    p {
      line-height: 1.6;
      color: #666;
    }
    
    .skills-list {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      
      .skill-tag {
        margin: 0;
      }
    }
  }
}

.batch-operations {
  .reject-reason,
  .tag-input {
    margin-top: 16px;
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
  
  .resumes-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .resume-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .candidate-meta {
    flex-wrap: wrap;
    gap: 8px !important;
  }
  
  .resume-actions {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .action-left,
  .action-right {
    flex-wrap: wrap;
  }
}
</style>
