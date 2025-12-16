<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>岗位内容审核</h2>
        <p>审核企业发布的招聘岗位信息</p>
      </div>
      <div class="header-right">
        <el-button @click="exportPositions">
          <el-icon><Download /></el-icon>
          导出数据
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
        
        <el-form-item label="企业名称">
          <el-input
            v-model="filterForm.companyName"
            placeholder="请输入企业名称"
            style="width: 200px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="审核状态">
          <el-select v-model="filterForm.auditStatus" placeholder="请选择状态" style="width: 120px" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="审核拒绝" :value="2" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="工作性质">
          <el-select v-model="filterForm.workType" placeholder="请选择性质" style="width: 120px" clearable>
            <el-option label="全职" :value="1" />
            <el-option label="兼职" :value="2" />
            <el-option label="实习" :value="3" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="紧急程度">
          <el-select v-model="filterForm.urgencyLevel" placeholder="请选择程度" style="width: 120px" clearable>
            <el-option label="普通" :value="1" />
            <el-option label="较急" :value="2" />
            <el-option label="紧急" :value="3" />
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
    
    <!-- 审核统计 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card pending">
            <div class="stat-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ auditStats.pending }}</div>
              <div class="stat-label">待审核</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card approved">
            <div class="stat-icon">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ auditStats.approved }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card rejected">
            <div class="stat-icon">
              <el-icon><Close /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ auditStats.rejected }}</div>
              <div class="stat-label">已拒绝</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-icon">
              <el-icon><Suitcase /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ auditStats.total }}</div>
              <div class="stat-label">总计</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 岗位列表 -->
    <el-card class="positions-card">
      <div class="positions-header">
        <div class="header-left">
          <span class="result-count">共 {{ pagination.total }} 个岗位</span>
        </div>
        <div class="header-right">
          <el-button @click="batchApprove" :disabled="selectedPositions.length === 0">
            批量通过
          </el-button>
          <el-button @click="batchReject" :disabled="selectedPositions.length === 0">
            批量拒绝
          </el-button>
        </div>
      </div>
      
      <div class="positions-list">
        <div v-for="position in positionList" :key="position.id" class="position-card">
          <div class="position-header">
            <div class="position-select">
              <el-checkbox 
                v-model="selectedPositions" 
                :label="position.id"
                @change="handleSelectChange"
              />
            </div>
            <div class="position-info">
              <h3>{{ position.positionName }}</h3>
              <div class="position-meta">
                <span class="company">{{ position.companyName }}</span>
                <span class="salary">{{ position.salaryRange }}</span>
                <span class="location">{{ position.workLocation }}</span>
                <span class="type">{{ getWorkTypeText(position.workType) }}</span>
              </div>
            </div>
            <div class="position-status">
              <el-tag :type="getAuditStatusType(position.auditStatus)">
                {{ getAuditStatusText(position.auditStatus) }}
              </el-tag>
              <el-tag v-if="position.urgencyLevel > 1" :type="getUrgencyType(position.urgencyLevel)" size="small">
                {{ getUrgencyText(position.urgencyLevel) }}
              </el-tag>
            </div>
          </div>
          
          <div class="position-content">
            <div class="position-description">
              <h4>岗位描述</h4>
              <p>{{ position.jobDescription }}</p>
            </div>
            
            <div class="position-requirements">
              <h4>任职要求</h4>
              <p>{{ position.jobRequirements }}</p>
            </div>
            
            <div class="position-details">
              <div class="detail-item">
                <span class="label">招聘人数：</span>
                <span class="value">{{ position.recruitCount }}人</span>
              </div>
              <div class="detail-item">
                <span class="label">经验要求：</span>
                <span class="value">{{ position.experienceRequirement }}</span>
              </div>
              <div class="detail-item">
                <span class="label">学历要求：</span>
                <span class="value">{{ getEducationText(position.educationRequirement) }}</span>
              </div>
              <div class="detail-item" v-if="position.skillTags">
                <span class="label">技能标签：</span>
                <div class="skill-tags">
                  <el-tag 
                    v-for="skill in position.skillTags.split(',')" 
                    :key="skill" 
                    size="small"
                  >
                    {{ skill.trim() }}
                  </el-tag>
                </div>
              </div>
            </div>
            
            <div class="position-welfare" v-if="position.welfareBenefits">
              <h4>福利待遇</h4>
              <p>{{ position.welfareBenefits }}</p>
            </div>
          </div>
          
          <div class="position-footer">
            <div class="position-time">
              <span>发布时间：{{ position.createdTime }}</span>
              <span v-if="position.auditTime">审核时间：{{ position.auditTime }}</span>
            </div>
            <div class="position-actions">
              <el-button size="small" @click="viewPosition(position)">查看详情</el-button>
              <el-button 
                v-if="position.auditStatus === 0" 
                size="small" 
                type="success" 
                @click="approvePosition(position)"
              >
                通过
              </el-button>
              <el-button 
                v-if="position.auditStatus === 0" 
                size="small" 
                type="danger" 
                @click="rejectPosition(position)"
              >
                拒绝
              </el-button>
              <el-dropdown @command="(command) => handlePositionAction(command, position)">
                <el-button size="small">
                  更多
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="view-applications">查看申请</el-dropdown-item>
                    <el-dropdown-item command="contact-company">联系企业</el-dropdown-item>
                    <el-dropdown-item command="audit-history">审核记录</el-dropdown-item>
                    <el-dropdown-item command="disable" divided>下线岗位</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
          
          <div class="audit-remark" v-if="position.auditRemark">
            <div class="remark-title">审核意见：</div>
            <div class="remark-content">{{ position.auditRemark }}</div>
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
    
    <!-- 岗位详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="岗位详情" width="80%" top="5vh">
      <div class="position-detail" v-if="currentPosition">
        <div class="detail-header">
          <h2>{{ currentPosition.positionName }}</h2>
          <div class="detail-meta">
            <span>{{ currentPosition.companyName }}</span>
            <span>{{ currentPosition.salaryRange }}</span>
            <span>{{ currentPosition.workLocation }}</span>
            <el-tag :type="getAuditStatusType(currentPosition.auditStatus)">
              {{ getAuditStatusText(currentPosition.auditStatus) }}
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
          <el-descriptions-item label="紧急程度">
            {{ getUrgencyText(currentPosition.urgencyLevel) }}
          </el-descriptions-item>
          <el-descriptions-item label="联系人">
            {{ currentPosition.contactPerson || '未填写' }}
          </el-descriptions-item>
          <el-descriptions-item label="联系电话">
            {{ currentPosition.contactPhone || '未填写' }}
          </el-descriptions-item>
          <el-descriptions-item label="联系邮箱">
            {{ currentPosition.contactEmail || '未填写' }}
          </el-descriptions-item>
          <el-descriptions-item label="技能标签" :span="2">
            {{ currentPosition.skillTags || '无' }}
          </el-descriptions-item>
          <el-descriptions-item label="申请截止时间" :span="2">
            {{ currentPosition.applicationDeadline || '无限制' }}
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
        
        <div class="detail-section" v-if="currentPosition.auditRemark">
          <h3>审核意见</h3>
          <div class="content">{{ currentPosition.auditRemark }}</div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button 
          v-if="currentPosition && currentPosition.auditStatus === 0" 
          type="success" 
          @click="approvePosition(currentPosition)"
        >
          审核通过
        </el-button>
        <el-button 
          v-if="currentPosition && currentPosition.auditStatus === 0" 
          type="danger" 
          @click="rejectPosition(currentPosition)"
        >
          审核拒绝
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 审核对话框 -->
    <el-dialog v-model="showAuditDialog" :title="auditType === 'approve' ? '审核通过' : '审核拒绝'" width="500px">
      <div class="audit-content">
        <p v-if="auditType === 'approve'">
          确定要通过岗位"{{ currentPosition?.positionName }}"的审核吗？
        </p>
        <div v-else>
          <p>请选择拒绝原因或填写自定义原因：</p>
          <el-radio-group v-model="rejectReason" direction="vertical">
            <el-radio label="岗位信息不完整">岗位信息不完整</el-radio>
            <el-radio label="薪资待遇不合理">薪资待遇不合理</el-radio>
            <el-radio label="岗位要求过于苛刻">岗位要求过于苛刻</el-radio>
            <el-radio label="涉嫌虚假招聘">涉嫌虚假招聘</el-radio>
            <el-radio label="违反相关法规">违反相关法规</el-radio>
            <el-radio label="其他">其他</el-radio>
          </el-radio-group>
          
          <el-input 
            v-if="rejectReason === '其他'"
            v-model="customReason" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入具体原因"
            style="margin-top: 12px"
          />
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showAuditDialog = false">取消</el-button>
        <el-button type="primary" :loading="auditing" @click="handleAudit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Download, 
  Search, 
  Refresh, 
  Clock, 
  Check, 
  Close, 
  Suitcase,
  ArrowDown
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as schoolApi from '@/api/school'
import type { JobPosition } from '@/types'

const userStore = useUserStore()

// 筛选表单
const filterForm = reactive({
  positionName: '',
  companyName: '',
  auditStatus: undefined as number | undefined,
  workType: undefined as number | undefined,
  urgencyLevel: undefined as number | undefined,
  dateRange: [] as string[]
})

// 岗位列表
const positionList = ref<JobPosition[]>([])
const selectedPositions = ref<number[]>([])
const loading = ref(false)

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 审核统计
const auditStats = reactive({
  pending: 0,
  approved: 0,
  rejected: 0,
  total: 0
})

// 对话框状态
const showDetailDialog = ref(false)
const showAuditDialog = ref(false)

// 审核相关
const auditType = ref<'approve' | 'reject'>('approve')
const rejectReason = ref('')
const customReason = ref('')
const auditing = ref(false)

// 当前操作的岗位
const currentPosition = ref<JobPosition | null>(null)

// 计算属性
const isIndeterminate = computed(() => {
  const selectedCount = selectedPositions.value.length
  return selectedCount > 0 && selectedCount < positionList.value.length
})

// 获取工作性质文本
const getWorkTypeText = (type: number) => {
  const map: Record<number, string> = {
    1: '全职',
    2: '兼职',
    3: '实习'
  }
  return map[type] || '全职'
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

// 获取紧急程度文本
const getUrgencyText = (level: number) => {
  const map: Record<number, string> = {
    1: '普通',
    2: '较急',
    3: '紧急'
  }
  return map[level] || '普通'
}

// 获取紧急程度类型
const getUrgencyType = (level: number) => {
  const map: Record<number, string> = {
    1: 'info',
    2: 'warning',
    3: 'danger'
  }
  return map[level] || 'info'
}

// 获取审核状态类型
const getAuditStatusType = (status: number) => {
  const map: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return map[status] || 'default'
}

// 获取审核状态文本
const getAuditStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '待审核',
    1: '审核通过',
    2: '审核拒绝'
  }
  return map[status] || '未知'
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  loadPositionList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    positionName: '',
    companyName: '',
    auditStatus: undefined,
    workType: undefined,
    urgencyLevel: undefined,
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

// 选择变化处理
const handleSelectChange = () => {
  // 处理选择变化逻辑
}

// 查看岗位详情
const viewPosition = (position: JobPosition) => {
  currentPosition.value = position
  showDetailDialog.value = true
}

// 审核通过
const approvePosition = (position: JobPosition) => {
  currentPosition.value = position
  auditType.value = 'approve'
  showAuditDialog.value = true
}

// 审核拒绝
const rejectPosition = (position: JobPosition) => {
  currentPosition.value = position
  auditType.value = 'reject'
  rejectReason.value = ''
  customReason.value = ''
  showAuditDialog.value = true
}

// 处理审核
const handleAudit = async () => {
  if (!currentPosition.value) return
  
  if (auditType.value === 'reject' && !rejectReason.value) {
    ElMessage.warning('请选择拒绝原因')
    return
  }
  
  if (auditType.value === 'reject' && rejectReason.value === '其他' && !customReason.value.trim()) {
    ElMessage.warning('请填写具体原因')
    return
  }
  
  try {
    auditing.value = true
    
    const status = auditType.value === 'approve' ? 1 : 2
    const remark = auditType.value === 'approve' ? '审核通过' : 
                  (rejectReason.value === '其他' ? customReason.value : rejectReason.value)
    
    await schoolApi.auditPosition(currentPosition.value.id!, {
      status,
      remark
    })
    
    // 更新本地数据
    currentPosition.value.auditStatus = status
    currentPosition.value.auditRemark = remark
    currentPosition.value.auditTime = new Date().toLocaleString()
    
    // 更新统计数据
    if (auditType.value === 'approve') {
      auditStats.pending--
      auditStats.approved++
    } else {
      auditStats.pending--
      auditStats.rejected++
    }
    
    ElMessage.success(`审核${auditType.value === 'approve' ? '通过' : '拒绝'}成功`)
    showAuditDialog.value = false
    showDetailDialog.value = false
    loadPositionList()
  } catch (error) {
    console.error('审核失败:', error)
  } finally {
    auditing.value = false
  }
}

// 批量通过
const batchApprove = async () => {
  try {
    await ElMessageBox.confirm(`确定要批量通过选中的 ${selectedPositions.value.length} 个岗位吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await schoolApi.batchAuditPositions(selectedPositions.value, { status: 1, remark: '批量审核通过' })
    
    ElMessage.success('批量审核通过成功')
    selectedPositions.value = []
    loadPositionList()
    loadAuditStats()
  } catch (error) {
    console.error('批量审核失败:', error)
  }
}

// 批量拒绝
const batchReject = async () => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入拒绝原因', '批量拒绝', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入拒绝原因'
    })
    
    await schoolApi.batchAuditPositions(selectedPositions.value, { status: 2, remark: reason })
    
    ElMessage.success('批量审核拒绝成功')
    selectedPositions.value = []
    loadPositionList()
    loadAuditStats()
  } catch (error) {
    console.error('批量审核失败:', error)
  }
}

// 处理岗位操作
const handlePositionAction = (command: string, position: JobPosition) => {
  switch (command) {
    case 'view-applications':
      ElMessage.info('查看申请功能开发中')
      break
    case 'contact-company':
      ElMessage.info(`联系企业：${position.contactPhone}`)
      break
    case 'audit-history':
      ElMessage.info('审核记录功能开发中')
      break
    case 'disable':
      disablePosition(position)
      break
  }
}

// 下线岗位
const disablePosition = async (position: JobPosition) => {
  try {
    await ElMessageBox.confirm(`确定要下线岗位"${position.positionName}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await schoolApi.disablePosition(position.id!)
    ElMessage.success('岗位已下线')
    loadPositionList()
  } catch (error) {
    console.error('下线失败:', error)
  }
}

// 导出岗位数据
const exportPositions = () => {
  ElMessage.info('导出功能开发中')
}

// 加载岗位列表
const loadPositionList = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...filterForm
    }
    
    const response = await schoolApi.getPositionList(params)
    positionList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载岗位列表失败:', error)
    ElMessage.error('加载岗位列表失败')
  } finally {
    loading.value = false
  }
}

// 加载审核统计
const loadAuditStats = async () => {
  try {
    const stats = await schoolApi.getPositionAuditStats()
    Object.assign(auditStats, stats)
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadPositionList()
  loadAuditStats()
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
    
    &.pending .stat-icon {
      background: #e6a23c;
    }
    
    &.approved .stat-icon {
      background: #67c23a;
    }
    
    &.rejected .stat-icon {
      background: #f56c6c;
    }
    
    &.total .stat-icon {
      background: #409eff;
    }
  }
}

.positions-card {
  .positions-header {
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
        align-items: flex-start;
        margin-bottom: 16px;
        
        .position-select {
          margin-right: 16px;
          margin-top: 4px;
        }
        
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
        
        .position-status {
          display: flex;
          flex-direction: column;
          align-items: flex-end;
          gap: 8px;
        }
      }
      
      .position-content {
        margin-bottom: 16px;
        
        h4 {
          margin: 0 0 8px 0;
          font-size: 14px;
          color: #333;
          font-weight: 600;
        }
        
        p {
          margin: 0 0 16px 0;
          font-size: 14px;
          color: #666;
          line-height: 1.5;
          overflow: hidden;
          text-overflow: ellipsis;
          display: -webkit-box;
          -webkit-line-clamp: 3;
          -webkit-box-orient: vertical;
        }
        
        .position-details {
          display: grid;
          grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
          gap: 12px;
          margin-bottom: 16px;
          
          .detail-item {
            display: flex;
            align-items: center;
            font-size: 14px;
            
            .label {
              color: #666;
              margin-right: 8px;
            }
            
            .value {
              color: #333;
            }
            
            .skill-tags {
              display: flex;
              flex-wrap: wrap;
              gap: 6px;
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
      
      .audit-remark {
        margin-top: 16px;
        padding: 12px;
        background-color: #fff2f0;
        border-left: 4px solid #ff4d4f;
        border-radius: 4px;
        
        .remark-title {
          font-size: 14px;
          font-weight: 600;
          color: #ff4d4f;
          margin-bottom: 4px;
        }
        
        .remark-content {
          font-size: 14px;
          color: #666;
          line-height: 1.5;
        }
      }
    }
  }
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
  
  .stats-section {
    .el-col {
      margin-bottom: 16px;
    }
  }
  
  .positions-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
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
  
  .position-details {
    grid-template-columns: 1fr !important;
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
