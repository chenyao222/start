<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>智能推荐</h2>
        <p>基于您的专业背景和求职偏好，为您推荐合适的岗位</p>
      </div>
      <div class="header-right">
        <el-button @click="refreshRecommendations" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新推荐
        </el-button>
      </div>
    </div>
    
    <!-- 推荐设置 -->
    <el-card class="settings-card">
      <template #header>
        <div class="card-header">
          <span>推荐设置</span>
          <el-button type="text" @click="showSettings = !showSettings">
            {{ showSettings ? '收起' : '展开' }}设置
          </el-button>
        </div>
      </template>
      
      <el-collapse-transition>
        <div v-show="showSettings" class="settings-content">
          <el-form :model="recommendationSettings" :inline="true" label-width="100px">
            <el-form-item label="期望岗位">
              <el-input 
                v-model="recommendationSettings.preferredPosition" 
                placeholder="如：前端开发、产品经理"
                style="width: 200px"
              />
            </el-form-item>
            
            <el-form-item label="期望城市">
              <el-select 
                v-model="recommendationSettings.preferredCities" 
                multiple 
                placeholder="请选择期望城市"
                style="width: 200px"
              >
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
            
            <el-form-item label="期望薪资">
              <el-select 
                v-model="recommendationSettings.expectedSalary" 
                placeholder="请选择期望薪资"
                style="width: 150px"
              >
                <el-option label="3K-5K" value="3000-5000" />
                <el-option label="5K-8K" value="5000-8000" />
                <el-option label="8K-12K" value="8000-12000" />
                <el-option label="12K-20K" value="12000-20000" />
                <el-option label="20K以上" value="20000-999999" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="工作性质">
              <el-checkbox-group v-model="recommendationSettings.workTypes">
                <el-checkbox :label="1">全职</el-checkbox>
                <el-checkbox :label="2">兼职</el-checkbox>
                <el-checkbox :label="3">实习</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="updateSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-collapse-transition>
    </el-card>
    
    <!-- 推荐统计 -->
    <div class="recommendation-stats">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.totalRecommendations }}</div>
              <div class="stat-label">今日推荐</div>
            </div>
            <el-icon class="stat-icon"><TrendCharts /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.highMatchCount }}</div>
              <div class="stat-label">高匹配度</div>
            </div>
            <el-icon class="stat-icon"><Star /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.appliedCount }}</div>
              <div class="stat-label">已申请</div>
            </div>
            <el-icon class="stat-icon"><Check /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.favoriteCount }}</div>
              <div class="stat-label">已收藏</div>
            </div>
            <el-icon class="stat-icon"><Collection /></el-icon>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 推荐岗位列表 -->
    <div class="recommendations-list">
      <div class="list-header">
        <h3>为您推荐</h3>
        <div class="sort-options">
          <span>排序：</span>
          <el-radio-group v-model="sortBy" size="small" @change="handleSort">
            <el-radio-button label="match">匹配度</el-radio-button>
            <el-radio-button label="salary">薪资</el-radio-button>
            <el-radio-button label="time">时间</el-radio-button>
          </el-radio-group>
        </div>
      </div>
      
      <div class="job-cards">
        <el-card v-for="recommendation in recommendationList" :key="recommendation.id" class="job-card">
          <div class="job-header">
            <div class="job-title">
              <h4 @click="viewJobDetail(recommendation.position)">
                {{ recommendation.position.positionName }}
              </h4>
              <div class="match-score">
                <el-progress 
                  :percentage="recommendation.matchScore" 
                  :color="getMatchColor(recommendation.matchScore)"
                  :show-text="false"
                  :stroke-width="6"
                />
                <span class="score-text">{{ recommendation.matchScore }}% 匹配</span>
              </div>
            </div>
            <div class="job-salary">{{ recommendation.position.salaryRange }}</div>
          </div>
          
          <div class="job-info">
            <div class="company-info">
              <span class="company-name">{{ recommendation.position.companyName }}</span>
              <span class="location">{{ recommendation.position.workLocation }}</span>
              <span class="experience">{{ recommendation.position.experienceRequirement }}</span>
            </div>
            <div class="recommend-time">{{ recommendation.createdTime }}</div>
          </div>
          
          <div class="job-description">
            {{ recommendation.position.jobDescription }}
          </div>
          
          <!-- 匹配原因 -->
          <div class="match-reasons" v-if="recommendation.matchReasons && recommendation.matchReasons.length">
            <div class="reasons-title">推荐理由：</div>
            <div class="reasons-list">
              <el-tag 
                v-for="reason in recommendation.matchReasons" 
                :key="reason" 
                size="small" 
                class="reason-tag"
              >
                {{ reason }}
              </el-tag>
            </div>
          </div>
          
          <!-- 技能匹配 -->
          <div class="skill-match" v-if="recommendation.skillMatch && recommendation.skillMatch.length">
            <div class="skill-title">技能匹配：</div>
            <div class="skill-list">
              <el-tag 
                v-for="skill in recommendation.skillMatch" 
                :key="skill" 
                type="success" 
                size="small" 
                class="skill-tag"
              >
                {{ skill }}
              </el-tag>
            </div>
          </div>
          
          <div class="job-actions">
            <div class="job-stats">
              <span>{{ recommendation.position.viewCount }} 人浏览</span>
              <span>{{ recommendation.position.applicationCount }} 人申请</span>
            </div>
            <div class="action-buttons">
              <el-button
                size="small"
                :icon="isFavorite(recommendation.position.id) ? 'StarFilled' : 'Star'"
                :type="isFavorite(recommendation.position.id) ? 'warning' : 'default'"
                @click="toggleFavorite(recommendation.position)"
              >
                {{ isFavorite(recommendation.position.id) ? '已收藏' : '收藏' }}
              </el-button>
              <el-button type="primary" size="small" @click="applyJob(recommendation.position)">
                立即申请
              </el-button>
            </div>
          </div>
        </el-card>
      </div>
      
      <el-empty v-if="recommendationList.length === 0 && !loading" description="暂无推荐岗位" />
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
        </div>
        
        <div class="detail-section">
          <h3>岗位描述</h3>
          <div class="content">{{ currentJob.jobDescription }}</div>
        </div>
        
        <div class="detail-section">
          <h3>任职要求</h3>
          <div class="content">{{ currentJob.jobRequirements }}</div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showJobDetail = false">关闭</el-button>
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
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { 
  Refresh, 
  TrendCharts, 
  Star, 
  Check, 
  Collection,
  StarFilled
} from '@element-plus/icons-vue'
import * as studentApi from '@/api/student'
import type { JobPosition, ResumeInfo, JobRecommendation } from '@/types'

// 加载状态
const loading = ref(false)

// 设置显示状态
const showSettings = ref(false)

// 推荐设置
const recommendationSettings = reactive({
  preferredPosition: '',
  preferredCities: [] as string[],
  expectedSalary: '',
  workTypes: [] as number[]
})

// 推荐统计
const stats = reactive({
  totalRecommendations: 0,
  highMatchCount: 0,
  appliedCount: 0,
  favoriteCount: 0
})

// 排序方式
const sortBy = ref('match')

// 推荐列表
const recommendationList = ref<JobRecommendation[]>([])

// 收藏列表
const favoriteList = ref<number[]>([])

// 简历列表
const resumeList = ref<ResumeInfo[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 对话框状态
const showJobDetail = ref(false)
const showApplyDialog = ref(false)
const currentJob = ref<JobPosition | null>(null)

// 申请状态
const applying = ref(false)

// 申请表单
const applyFormRef = ref<FormInstance>()
const applyForm = reactive({
  resumeId: undefined as number | undefined,
  coverLetter: ''
})

const applyRules: FormRules = {
  resumeId: [
    { required: true, message: '请选择简历', trigger: 'change' }
  ]
}

// 匹配度颜色
const getMatchColor = (score: number) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

// 判断是否收藏
const isFavorite = (jobId?: number) => {
  return jobId ? favoriteList.value.includes(jobId) : false
}

// 刷新推荐
const refreshRecommendations = async () => {
  loading.value = true
  try {
    await loadRecommendations()
    ElMessage.success('推荐已刷新')
  } finally {
    loading.value = false
  }
}

// 更新设置
const updateSettings = async () => {
  try {
    await studentApi.updateRecommendationSettings(recommendationSettings)
    ElMessage.success('设置已保存')
    loadRecommendations()
  } catch (error) {
    console.error('保存设置失败:', error)
  }
}

// 排序
const handleSort = () => {
  loadRecommendations()
}

// 查看岗位详情
const viewJobDetail = (job: JobPosition) => {
  currentJob.value = job
  showJobDetail.value = true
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
      stats.favoriteCount--
      ElMessage.success('已取消收藏')
    } else {
      await studentApi.addFavorite(job.id)
      favoriteList.value.push(job.id)
      stats.favoriteCount++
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
    
    // 更新统计
    stats.appliedCount++
    
    // 重置表单
    applyForm.resumeId = undefined
    applyForm.coverLetter = ''
  } catch (error) {
    console.error('申请提交失败:', error)
  } finally {
    applying.value = false
  }
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadRecommendations()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadRecommendations()
}

// 加载推荐列表
const loadRecommendations = async () => {
  try {
    const response = await studentApi.getJobRecommendations({
      current: pagination.current,
      size: pagination.size,
      sortBy: sortBy.value,
      ...recommendationSettings
    })
    
    recommendationList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载推荐列表失败:', error)
    ElMessage.error('加载推荐列表失败')
  }
}

// 加载推荐统计
const loadStats = async () => {
  try {
    const data = await studentApi.getRecommendationStats()
    Object.assign(stats, data)
  } catch (error) {
    console.error('加载统计数据失败:', error)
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

// 加载推荐设置
const loadSettings = async () => {
  try {
    const settings = await studentApi.getRecommendationSettings()
    Object.assign(recommendationSettings, settings)
  } catch (error) {
    console.error('加载推荐设置失败:', error)
  }
}

onMounted(() => {
  loadSettings()
  loadRecommendations()
  loadStats()
  loadFavoriteList()
  loadResumeList()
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

.settings-card {
  margin-bottom: 24px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .settings-content {
    padding-top: 16px;
  }
}

.recommendation-stats {
  margin-bottom: 24px;
  
  .stat-card {
    text-align: center;
    position: relative;
    overflow: hidden;
    
    .stat-content {
      .stat-number {
        font-size: 32px;
        font-weight: 600;
        color: #409eff;
        margin-bottom: 8px;
      }
      
      .stat-label {
        font-size: 14px;
        color: #666;
      }
    }
    
    .stat-icon {
      position: absolute;
      right: 16px;
      top: 50%;
      transform: translateY(-50%);
      font-size: 32px;
      color: #e4e7ed;
    }
  }
}

.recommendations-list {
  .list-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      margin: 0;
      color: #333;
    }
    
    .sort-options {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      color: #666;
    }
  }
  
  .job-cards {
    .job-card {
      margin-bottom: 16px;
      
      .job-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 12px;
        
        .job-title {
          flex: 1;
          
          h4 {
            margin: 0 0 8px 0;
            font-size: 16px;
            color: #409eff;
            cursor: pointer;
            
            &:hover {
              text-decoration: underline;
            }
          }
          
          .match-score {
            display: flex;
            align-items: center;
            gap: 8px;
            
            .el-progress {
              flex: 1;
              max-width: 120px;
            }
            
            .score-text {
              font-size: 12px;
              color: #666;
              white-space: nowrap;
            }
          }
        }
        
        .job-salary {
          font-size: 18px;
          font-weight: 600;
          color: #f56c6c;
          margin-left: 16px;
        }
      }
      
      .job-info {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;
        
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
        
        .recommend-time {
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
      
      .match-reasons,
      .skill-match {
        margin-bottom: 12px;
        
        .reasons-title,
        .skill-title {
          font-size: 12px;
          color: #666;
          margin-bottom: 8px;
        }
        
        .reasons-list,
        .skill-list {
          display: flex;
          flex-wrap: wrap;
          gap: 6px;
        }
        
        .reason-tag {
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
  
  .recommendation-stats {
    .el-col {
      margin-bottom: 16px;
    }
  }
  
  .list-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .job-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .company-info {
    flex-wrap: wrap;
    gap: 8px !important;
  }
}
</style>
