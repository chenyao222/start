<template>
  <div class="page-container">
    <!-- 搜索筛选区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入岗位名称或公司名称"
            style="width: 250px"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="工作地点">
          <el-select v-model="searchForm.location" placeholder="请选择工作地点" style="width: 150px" clearable>
            <el-option label="北京" value="北京" />
            <el-option label="上海" value="上海" />
            <el-option label="广州" value="广州" />
            <el-option label="深圳" value="深圳" />
            <el-option label="杭州" value="杭州" />
            <el-option label="成都" value="成都" />
            <el-option label="武汉" value="武汉" />
            <el-option label="西安" value="西安" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="薪资范围">
          <el-select v-model="searchForm.salary" placeholder="请选择薪资范围" style="width: 150px" clearable>
            <el-option label="3K以下" value="0-3000" />
            <el-option label="3K-5K" value="3000-5000" />
            <el-option label="5K-8K" value="5000-8000" />
            <el-option label="8K-12K" value="8000-12000" />
            <el-option label="12K-20K" value="12000-20000" />
            <el-option label="20K以上" value="20000-999999" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="学历要求">
          <el-select v-model="searchForm.education" placeholder="请选择学历要求" style="width: 120px" clearable>
            <el-option label="专科" :value="1" />
            <el-option label="本科" :value="2" />
            <el-option label="硕士" :value="3" />
            <el-option label="博士" :value="4" />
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
      
      <!-- 高级筛选 -->
      <div class="advanced-filter">
        <el-button type="text" @click="showAdvancedFilter = !showAdvancedFilter">
          {{ showAdvancedFilter ? '收起' : '展开' }}高级筛选
          <el-icon>
            <component :is="showAdvancedFilter ? 'ArrowUp' : 'ArrowDown'" />
          </el-icon>
        </el-button>
      </div>
      
      <el-collapse-transition>
        <div v-show="showAdvancedFilter" class="advanced-form">
          <el-form :model="advancedForm" :inline="true">
            <el-form-item label="工作性质">
              <el-checkbox-group v-model="advancedForm.workTypes">
                <el-checkbox :label="1">全职</el-checkbox>
                <el-checkbox :label="2">兼职</el-checkbox>
                <el-checkbox :label="3">实习</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item label="公司规模">
              <el-checkbox-group v-model="advancedForm.companySizes">
                <el-checkbox :label="1">50人以下</el-checkbox>
                <el-checkbox :label="2">50-200人</el-checkbox>
                <el-checkbox :label="3">200-1000人</el-checkbox>
                <el-checkbox :label="4">1000人以上</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item label="发布时间">
              <el-radio-group v-model="advancedForm.publishTime">
                <el-radio label="today">今天</el-radio>
                <el-radio label="week">一周内</el-radio>
                <el-radio label="month">一个月内</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-form>
        </div>
      </el-collapse-transition>
    </el-card>
    
    <!-- 排序和统计 -->
    <div class="result-header">
      <div class="result-info">
        共找到 <span class="highlight">{{ pagination.total }}</span> 个岗位
      </div>
      <div class="sort-options">
        <span>排序：</span>
        <el-radio-group v-model="sortBy" size="small" @change="handleSort">
          <el-radio-button label="default">默认</el-radio-button>
          <el-radio-button label="salary">薪资</el-radio-button>
          <el-radio-button label="time">时间</el-radio-button>
          <el-radio-button label="hot">热度</el-radio-button>
        </el-radio-group>
      </div>
    </div>
    
    <!-- 岗位列表 -->
    <div class="jobs-list">
      <el-card v-for="job in jobList" :key="job.id" class="job-card" @click="viewJobDetail(job)">
        <div class="job-header">
          <div class="job-title">
            <h3>{{ job.positionName }}</h3>
            <div class="job-tags">
              <el-tag v-if="job.urgencyLevel === 3" type="danger" size="small"> 紧急招聘 </el-tag>
              <el-tag v-if="job.workType === 3" type="warning" size="small"> 实习 </el-tag>
            </div>
          </div>
          <div class="job-salary">{{ job.salaryRange }}</div>
        </div>
        
        <div class="job-info">
          <div class="job-meta">
            <span class="company-name">{{ job.companyName }}</span>
            <span class="location">{{ job.workLocation }}</span>
            <span class="experience">{{ job.experienceRequirement }}</span>
            <span class="education">{{ getEducationText(job.educationRequirement) }}</span>
          </div>
          <div class="job-time">{{ job.createdTime }}</div>
        </div>
        
        <div class="job-description">
          {{ job.jobDescription }}
        </div>
        
        <div class="job-skills" v-if="job.skillTags">
          <el-tag v-for="skill in job.skillTags.split(',')" :key="skill" size="small" class="skill-tag">
            {{ skill.trim() }}
          </el-tag>
        </div>
        
        <div class="job-actions">
          <div class="job-stats">
            <span>{{ job.viewCount }} 人浏览</span>
            <span>{{ job.applicationCount }} 人申请</span>
          </div>
          <div class="action-buttons">
            <el-button
              size="small"
              :icon="isFavorite(job.id) ? 'StarFilled' : 'Star'"
              :type="isFavorite(job.id) ? 'warning' : 'default'"
              @click.stop="toggleFavorite(job)"
            >
              {{ isFavorite(job.id) ? '已收藏' : '收藏' }}
            </el-button>
            <el-button type="primary" size="small" @click.stop="applyJob(job)"> 立即申请 </el-button>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 分页 -->
    <div class="pagination-container">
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
    
    <!-- 岗位详情对话框 -->
    <el-dialog v-model="showJobDetail" title="岗位详情" width="80%" top="5vh">
      <div class="job-detail" v-if="currentJob">
        <div class="detail-header">
          <h2>{{ currentJob.positionName }}</h2>
          <div class="salary">{{ currentJob.salaryRange }}</div>
        </div>
        
        <div class="detail-info">
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="info-item">
                <span class="label">公司名称：</span>
                <span>{{ currentJob.companyName }}</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <span class="label">工作地点：</span>
                <span>{{ currentJob.workLocation }}</span>
              </div>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="info-item">
                <span class="label">经验要求：</span>
                <span>{{ currentJob.experienceRequirement }}</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <span class="label">学历要求：</span>
                <span>{{ getEducationText(currentJob.educationRequirement) }}</span>
              </div>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="info-item">
                <span class="label">招聘人数：</span>
                <span>{{ currentJob.recruitCount }}人</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <span class="label">工作性质：</span>
                <span>{{ getWorkTypeText(currentJob.workType) }}</span>
              </div>
            </el-col>
          </el-row>
        </div>
        
        <div class="detail-section">
          <h3>岗位描述</h3>
          <div class="content">{{ currentJob.jobDescription }}</div>
        </div>
        
        <div class="detail-section">
          <h3>任职要求</h3>
          <div class="content">{{ currentJob.jobRequirements }}</div>
        </div>
        
        <div class="detail-section" v-if="currentJob.welfareBenefits">
          <h3>福利待遇</h3>
          <div class="content">{{ currentJob.welfareBenefits }}</div>
        </div>
        
        <div class="detail-section" v-if="currentJob.skillTags">
          <h3>技能要求</h3>
          <div class="skill-tags">
            <el-tag v-for="skill in currentJob.skillTags.split(',')" :key="skill" class="skill-tag">
              {{ skill.trim() }}
            </el-tag>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showJobDetail = false">关闭</el-button>
        <el-button 
          :type="isFavorite(currentJob && currentJob.id) ? 'warning' : 'default'"
          @click="currentJob && toggleFavorite(currentJob)"
        >
          {{ isFavorite(currentJob && currentJob.id) ? '已收藏' : '收藏' }}
        </el-button>
        <el-button type="primary" @click="currentJob && applyJob(currentJob)">立即申请</el-button>
      </template>
    </el-dialog>
    
    <!-- 申请岗位对话框 -->
    <el-dialog v-model="showApplyDialog" title="申请岗位" width="600px">
      <div v-if="currentJob">
        <div class="apply-job-info">
          <h3>{{ currentJob.positionName }}</h3>
          <p>{{ currentJob.companyName }} · {{ currentJob.workLocation }}</p>
        </div>
        
        <el-form ref="applyFormRef" :model="applyForm" :rules="applyRules" label-width="100px">
          <el-form-item label="选择简历" prop="resumeId" required>
            <el-select v-model="applyForm.resumeId" placeholder="请选择简历" style="width: 100%">
              <el-option 
                v-for="resume in resumeList" 
                :key="resume.id" 
                :label="resume.resumeName" 
                :value="resume.id"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item label="求职信" prop="coverLetter">
            <el-input 
              v-model="applyForm.coverLetter" 
              type="textarea" 
              :rows="4" 
              placeholder="请输入求职信（选填）"
            />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="showApplyDialog = false">取消</el-button>
        <el-button type="primary" :loading="applying" @click="handleSubmitApplication">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, ArrowUp, ArrowDown, Star, StarFilled } from '@element-plus/icons-vue'
import * as studentApi from '@/api/student'
import type { JobPosition, ResumeInfo, PageRequest } from '@/types'

const route = useRoute()

// 搜索表单
const searchForm = reactive({
  keyword: '',
  location: '',
  salary: '',
  education: undefined as number | undefined
})

// 高级筛选
const showAdvancedFilter = ref(false)
const advancedForm = reactive({
  workTypes: [] as number[],
  companySizes: [] as number[],
  publishTime: ''
})

// 排序
const sortBy = ref('default')

// 分页
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 岗位列表
const jobList = ref<JobPosition[]>([])

// 收藏列表
const favoriteList = ref<number[]>([])

// 简历列表
const resumeList = ref<ResumeInfo[]>([])

// 对话框状态
const showJobDetail = ref(false)
const showApplyDialog = ref(false)
const currentJob = ref<JobPosition | null>(null)

// 申请表单
const applyFormRef = ref<FormInstance>()
const applying = ref(false)
const applyForm = reactive({
  resumeId: undefined as number | undefined,
  coverLetter: ''
})

const applyRules: FormRules = {
  resumeId: [
    { required: true, message: '请选择简历', trigger: 'change' }
  ]
}

// 学历文本映射
const getEducationText = (level?: number) => {
  const map: Record<number, string> = {
    1: '专科',
    2: '本科',
    3: '硕士',
    4: '博士'
  }
  return level ? map[level] : '不限'
}

// 工作性质文本映射
const getWorkTypeText = (type?: number) => {
  const map: Record<number, string> = {
    1: '全职',
    2: '兼职',
    3: '实习'
  }
  return type ? map[type] : '全职'
}

// 判断是否收藏
const isFavorite = (jobId?: number) => {
  return jobId ? favoriteList.value.includes(jobId) : false
}

// 搜索岗位
const handleSearch = () => {
  pagination.current = 1
  loadJobList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(searchForm, {
    keyword: '',
    location: '',
    salary: '',
    education: undefined
  })
  Object.assign(advancedForm, {
    workTypes: [],
    companySizes: [],
    publishTime: ''
  })
  sortBy.value = 'default'
  handleSearch()
}

// 排序
const handleSort = () => {
  loadJobList()
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadJobList()
}

// 当前页改变
const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadJobList()
}

// 查看岗位详情
const viewJobDetail = (job: JobPosition) => {
  currentJob.value = job
  showJobDetail.value = true
  
  // 增加浏览次数
  if (job.viewCount !== undefined) {
    job.viewCount++
  }
}

// 切换收藏状态
const toggleFavorite = async (job: JobPosition) => {
  if (!job.id) return
  
  try {
    const isFav = isFavorite(job.id)
    
    if (isFav) {
      await studentApi.removeFavorite(job.id)
      const index = favoriteList.value.indexOf(job.id)
      if (index > -1) {
        favoriteList.value.splice(index, 1)
      }
      ElMessage.success('已取消收藏')
    } else {
      await studentApi.addFavorite(job.id)
      favoriteList.value.push(job.id)
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
  }
}

// 申请岗位
const applyJob = (job: JobPosition) => {
  currentJob.value = job
  applyForm.resumeId = resumeList.value.find(r => r.isDefault)?.id
  showApplyDialog.value = true
}

// 提交申请
const handleSubmitApplication = async () => {
  if (!applyFormRef.value || !currentJob.value) return
  
  try {
    await applyFormRef.value.validate()
    applying.value = true
    
    await studentApi.applyJob({
      positionId: currentJob.value.id!,
      resumeId: applyForm.resumeId!,
      coverLetter: applyForm.coverLetter
    })
    
    ElMessage.success('申请提交成功')
    showApplyDialog.value = false
    
    // 更新申请次数
    if (currentJob.value.applicationCount !== undefined) {
      currentJob.value.applicationCount++
    }
    
    // 重置表单
    applyForm.resumeId = undefined
    applyForm.coverLetter = ''
  } catch (error) {
    console.error('申请提交失败:', error)
  } finally {
    applying.value = false
  }
}

// 加载岗位列表
const loadJobList = async () => {
  try {
    const params: PageRequest & any = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm,
      ...advancedForm,
      sortBy: sortBy.value
    }
    
    const response = await studentApi.getJobList(params)
    jobList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载岗位列表失败:', error)
    ElMessage.error('加载岗位列表失败')
  }
}

// 加载收藏列表
const loadFavoriteList = async () => {
  try {
    const response = await studentApi.getFavoriteList({ current: 1, size: 1000 })
    favoriteList.value = response.records.map(item => item.positionId)
  } catch (error) {
    console.error('加载收藏列表失败:', error)
  }
}

// 加载简历列表
const loadResumeList = async () => {
  try {
    resumeList.value = await studentApi.getResumeList()
  } catch (error) {
    console.error('加载简历列表失败:', error)
  }
}

onMounted(() => {
  // 检查URL参数
  if (route.query.keyword) {
    searchForm.keyword = route.query.keyword as string
  }
  
  loadJobList()
  loadFavoriteList()
  loadResumeList()
})
</script>

<style lang="scss" scoped>
.search-card {
  margin-bottom: 20px;
  
  .search-form {
    margin-bottom: 0;
  }
  
  .advanced-filter {
    text-align: center;
    padding-top: 16px;
    border-top: 1px solid #ebeef5;
    margin-top: 16px;
  }
  
  .advanced-form {
    padding-top: 16px;
  }
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  
  .result-info {
    font-size: 14px;
    color: #666;
    
    .highlight {
      color: #409eff;
      font-weight: 600;
    }
  }
  
  .sort-options {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    color: #666;
  }
}

.jobs-list {
  .job-card {
    margin-bottom: 16px;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }
    
    .job-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 12px;
      
      .job-title {
        display: flex;
        align-items: center;
        gap: 12px;
        
        h3 {
          margin: 0;
          font-size: 18px;
          color: #333;
        }
        
        .job-tags {
          display: flex;
          gap: 8px;
        }
      }
      
      .job-salary {
        font-size: 18px;
        font-weight: 600;
        color: #f56c6c;
      }
    }
    
    .job-info {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      
      .job-meta {
        display: flex;
        gap: 16px;
        font-size: 14px;
        color: #666;
        
        .company-name {
          color: #409eff;
          font-weight: 500;
        }
      }
      
      .job-time {
        font-size: 12px;
        color: #999;
      }
    }
    
    .job-description {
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
    
    .job-skills {
      margin-bottom: 16px;
      
      .skill-tag {
        margin-right: 8px;
        margin-bottom: 4px;
      }
    }
    
    .job-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .job-stats {
        display: flex;
        gap: 16px;
        font-size: 12px;
        color: #999;
      }
      
      .action-buttons {
        display: flex;
        gap: 8px;
      }
    }
  }
}

.pagination-container {
  text-align: center;
  margin-top: 32px;
}

.job-detail {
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
    
    .salary {
      font-size: 24px;
      font-weight: 600;
      color: #f56c6c;
    }
  }
  
  .detail-info {
    margin-bottom: 24px;
    
    .info-item {
      margin-bottom: 8px;
      
      .label {
        font-weight: 500;
        color: #666;
      }
    }
  }
  
  .detail-section {
    margin-bottom: 24px;
    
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
    
    .skill-tags {
      .skill-tag {
        margin-right: 8px;
        margin-bottom: 8px;
      }
    }
  }
}

.apply-job-info {
  margin-bottom: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 4px;
  
  h3 {
    margin: 0 0 8px 0;
    color: #333;
  }
  
  p {
    margin: 0;
    color: #666;
    font-size: 14px;
  }
}

@media (max-width: 768px) {
  .search-form {
    .el-form-item {
      margin-bottom: 16px;
    }
  }
  
  .result-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .job-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .job-info .job-meta {
    flex-wrap: wrap;
    gap: 8px;
  }
}
</style>