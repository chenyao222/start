<template>
  <div class="page-container">
    <el-tabs v-model="activeTab" class="favorites-tabs">
      <!-- 收藏的岗位 -->
      <el-tab-pane label="收藏的岗位" name="favorites">
        <div class="tab-content">
          <div class="content-header">
            <div class="header-info">
              <h3>我的收藏</h3>
              <p>共收藏了 {{ favoriteList.length }} 个岗位</p>
            </div>
            <div class="header-actions">
              <el-button @click="clearAllFavorites" :disabled="favoriteList.length === 0">
                清空收藏
              </el-button>
            </div>
          </div>
          
          <div class="favorites-list">
            <el-card v-for="favorite in favoriteList" :key="favorite.id" class="favorite-card">
              <div class="favorite-header">
                <div class="job-info">
                  <h4 @click="viewJobDetail(favorite.position)">{{ favorite.position.positionName }}</h4>
                  <div class="job-meta">
                    <span class="company">{{ favorite.position.companyName }}</span>
                    <span class="location">{{ favorite.position.workLocation }}</span>
                    <span class="salary">{{ favorite.position.salaryRange }}</span>
                  </div>
                </div>
                <div class="favorite-time">
                  收藏于 {{ favorite.createdTime }}
                </div>
              </div>
              
              <div class="job-description">
                {{ favorite.position.jobDescription }}
              </div>
              
              <div class="favorite-actions">
                <el-button size="small" @click="viewJobDetail(favorite.position)">查看详情</el-button>
                <el-button size="small" type="primary" @click="applyJob(favorite.position)">立即申请</el-button>
                <el-button 
                  size="small" 
                  type="danger" 
                  @click="removeFavorite(favorite)"
                >
                  取消收藏
                </el-button>
              </div>
            </el-card>
            
            <el-empty v-if="favoriteList.length === 0" description="暂无收藏的岗位" />
          </div>
          
          <div class="pagination-container" v-if="favoritePagination.total > 0">
        <el-pagination
          :current-page="favoritePagination.current"
          :page-size="favoritePagination.size"
              :page-sizes="[10, 20, 50]"
              :total="favoritePagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleFavoriteSizeChange"
              @current-change="handleFavoriteCurrentChange"
            />
          </div>
        </div>
      </el-tab-pane>
      
      <!-- 申请记录 -->
      <el-tab-pane label="申请记录" name="applications">
        <div class="tab-content">
          <div class="content-header">
            <div class="header-info">
              <h3>申请记录</h3>
              <p>共申请了 {{ applicationList.length }} 个岗位</p>
            </div>
            <div class="header-filters">
              <el-select v-model="applicationFilter" placeholder="筛选状态" style="width: 120px" @change="loadApplicationList">
                <el-option label="全部" value="" />
                <el-option label="待审核" :value="1" />
                <el-option label="已通过" :value="2" />
                <el-option label="已拒绝" :value="3" />
                <el-option label="已撤回" :value="4" />
              </el-select>
            </div>
          </div>
          
          <div class="applications-list">
            <el-card v-for="application in applicationList" :key="application.id" class="application-card">
              <div class="application-header">
                <div class="job-info">
                  <h4 @click="viewJobDetail(application.position)">{{ application.position.positionName }}</h4>
                  <div class="job-meta">
                    <span class="company">{{ application.position.companyName }}</span>
                    <span class="location">{{ application.position.workLocation }}</span>
                    <span class="salary">{{ application.position.salaryRange }}</span>
                  </div>
                </div>
                <div class="application-status">
                  <el-tag :type="getStatusType(application.status)">
                    {{ getStatusText(application.status) }}
                  </el-tag>
                </div>
              </div>
              
              <div class="application-info">
                <div class="info-row">
                  <span class="label">申请时间：</span>
                  <span>{{ application.createdTime }}</span>
                </div>
                <div class="info-row" v-if="application.resumeName">
                  <span class="label">使用简历：</span>
                  <span>{{ application.resumeName }}</span>
                </div>
                <div class="info-row" v-if="application.coverLetter">
                  <span class="label">求职信：</span>
                  <span>{{ application.coverLetter }}</span>
                </div>
                <div class="info-row" v-if="application.rejectReason">
                  <span class="label">拒绝原因：</span>
                  <span class="reject-reason">{{ application.rejectReason }}</span>
                </div>
              </div>
              
              <div class="application-actions">
                <el-button size="small" @click="viewJobDetail(application.position)">查看岗位</el-button>
                <el-button 
                  v-if="application.status === 1" 
                  size="small" 
                  type="warning" 
                  @click="withdrawApplication(application)"
                >
                  撤回申请
                </el-button>
                <el-button 
                  v-if="application.status === 3" 
                  size="small" 
                  type="primary" 
                  @click="reapplyJob(application.position)"
                >
                  重新申请
                </el-button>
              </div>
            </el-card>
            
            <el-empty v-if="applicationList.length === 0" description="暂无申请记录" />
          </div>
          
          <div class="pagination-container" v-if="applicationPagination.total > 0">
            <el-pagination
              :current-page="applicationPagination.current"
              :page-size="applicationPagination.size"
              :page-sizes="[10, 20, 50]"
              :total="applicationPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleApplicationSizeChange"
              @current-change="handleApplicationCurrentChange"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
    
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import * as studentApi from '@/api/student'
import type { JobPosition, ResumeInfo, FavoriteRecord, ApplicationRecord } from '@/types'

// 当前选中的标签页
const activeTab = ref('favorites')

// 对话框状态
const showJobDetail = ref(false)
const showApplyDialog = ref(false)
const currentJob = ref<JobPosition | null>(null)

// 申请状态
const applying = ref(false)

// 收藏列表
const favoriteList = ref<FavoriteRecord[]>([])
const favoritePagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 申请记录列表
const applicationList = ref<ApplicationRecord[]>([])
const applicationPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})
const applicationFilter = ref('')

// 简历列表
const resumeList = ref<ResumeInfo[]>([])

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

// 申请状态文本映射
const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '待审核',
    2: '已通过',
    3: '已拒绝',
    4: '已撤回'
  }
  return map[status] || '未知'
}

// 申请状态类型映射
const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    1: 'warning',
    2: 'success',
    3: 'danger',
    4: 'info'
  }
  return map[status] || 'default'
}

// 查看岗位详情
const viewJobDetail = (job: JobPosition) => {
  currentJob.value = job
  showJobDetail.value = true
}

// 申请岗位
const applyJob = (job: JobPosition) => {
  currentJob.value = job
  applyForm.resumeId = resumeList.value.find(r => r.isDefault)?.id
  showApplyDialog.value = true
}

// 重新申请岗位
const reapplyJob = (job: JobPosition) => {
  applyJob(job)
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
    
    // 重新加载申请记录
    loadApplicationList()
    
    // 重置表单
    applyForm.resumeId = undefined
    applyForm.coverLetter = ''
  } catch (error) {
    console.error('申请提交失败:', error)
  } finally {
    applying.value = false
  }
}

// 取消收藏
const removeFavorite = async (favorite: FavoriteRecord) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏这个岗位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await studentApi.removeFavorite(favorite.positionId)
    
    // 更新本地数据
    const index = favoriteList.value.findIndex(item => item.id === favorite.id)
    if (index > -1) {
      favoriteList.value.splice(index, 1)
      favoritePagination.total--
    }
    
    ElMessage.success('已取消收藏')
  } catch (error) {
    console.error('取消收藏失败:', error)
  }
}

// 清空所有收藏
const clearAllFavorites = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await studentApi.clearAllFavorites()
    
    favoriteList.value = []
    favoritePagination.total = 0
    
    ElMessage.success('已清空收藏')
  } catch (error) {
    console.error('清空收藏失败:', error)
  }
}

// 撤回申请
const withdrawApplication = async (application: ApplicationRecord) => {
  try {
    await ElMessageBox.confirm('确定要撤回这个申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await studentApi.withdrawApplication(application.id!)
    
    // 更新本地数据
    application.status = 4
    
    ElMessage.success('申请已撤回')
  } catch (error) {
    console.error('撤回申请失败:', error)
  }
}

// 收藏分页处理
const handleFavoriteSizeChange = (size: number) => {
  favoritePagination.size = size
  loadFavoriteList()
}

const handleFavoriteCurrentChange = (current: number) => {
  favoritePagination.current = current
  loadFavoriteList()
}

// 申请记录分页处理
const handleApplicationSizeChange = (size: number) => {
  applicationPagination.size = size
  loadApplicationList()
}

const handleApplicationCurrentChange = (current: number) => {
  applicationPagination.current = current
  loadApplicationList()
}

// 加载收藏列表
const loadFavoriteList = async () => {
  try {
    const response = await studentApi.getFavoriteList({
      current: favoritePagination.current,
      size: favoritePagination.size
    })
    
    favoriteList.value = response.records
    favoritePagination.total = response.total
  } catch (error) {
    console.error('加载收藏列表失败:', error)
    ElMessage.error('加载收藏列表失败')
  }
}

// 加载申请记录列表
const loadApplicationList = async () => {
  try {
    const response = await studentApi.getApplicationList({
      current: applicationPagination.current,
      size: applicationPagination.size,
      status: applicationFilter.value || undefined
    })
    
    applicationList.value = response.records
    applicationPagination.total = response.total
  } catch (error) {
    console.error('加载申请记录失败:', error)
    ElMessage.error('加载申请记录失败')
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
  loadFavoriteList()
  loadApplicationList()
  loadResumeList()
})
</script>

<style lang="scss" scoped>
.favorites-tabs {
  :deep(.el-tabs__content) {
    padding: 0;
  }
}

.tab-content {
  .content-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    margin-bottom: 24px;
    
    .header-info {
      h3 {
        margin: 0 0 8px 0;
        font-size: 20px;
        color: #333;
      }
      
      p {
        margin: 0;
        color: #666;
        font-size: 14px;
      }
    }
    
    .header-actions,
    .header-filters {
      display: flex;
      gap: 12px;
    }
  }
}

.favorite-card,
.application-card {
  margin-bottom: 16px;
  
  .favorite-header,
  .application-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 12px;
    
    .job-info {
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
      
      .job-meta {
        display: flex;
        gap: 16px;
        font-size: 14px;
        color: #666;
        
        .company {
          color: #409eff;
          font-weight: 500;
        }
        
        .salary {
          color: #f56c6c;
          font-weight: 500;
        }
      }
    }
    
    .favorite-time {
      font-size: 12px;
      color: #999;
    }
    
    .application-status {
      margin-left: 16px;
    }
  }
  
  .job-description {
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
  
  .application-info {
    margin-bottom: 16px;
    
    .info-row {
      display: flex;
      margin-bottom: 8px;
      font-size: 14px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .label {
        min-width: 80px;
        color: #666;
        font-weight: 500;
      }
      
      .reject-reason {
        color: #f56c6c;
      }
    }
  }
  
  .favorite-actions,
  .application-actions {
    display: flex;
    gap: 8px;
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
  .content-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .favorite-header,
  .application-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .job-meta {
    flex-wrap: wrap;
    gap: 8px !important;
  }
}
</style>