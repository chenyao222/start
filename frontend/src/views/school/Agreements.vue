<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>就业协议验证</h2>
        <p>审核和验证学生就业协议</p>
      </div>
      <div class="header-right">
        <el-button @click="exportAgreements">
          <el-icon><Download /></el-icon>
          导出数据
        </el-button>
      </div>
    </div>
    
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
        <el-form-item label="学生姓名">
          <el-input
            v-model="filterForm.studentName"
            placeholder="请输入学生姓名"
            style="width: 150px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="学号">
          <el-input
            v-model="filterForm.studentNo"
            placeholder="请输入学号"
            style="width: 150px"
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
        
        <el-form-item label="协议类型">
          <el-select v-model="filterForm.agreementType" placeholder="请选择类型" style="width: 120px" clearable>
            <el-option label="就业协议" :value="1" />
            <el-option label="实习协议" :value="2" />
            <el-option label="劳动合同" :value="3" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="签约时间">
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
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ auditStats.total }}</div>
              <div class="stat-label">总计</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 协议列表 -->
    <el-card class="agreements-card">
      <div class="agreements-header">
        <div class="header-left">
          <span class="result-count">共 {{ pagination.total }} 份协议</span>
        </div>
        <div class="header-right">
          <el-button @click="batchApprove" :disabled="selectedAgreements.length === 0">
            批量通过
          </el-button>
          <el-button @click="batchReject" :disabled="selectedAgreements.length === 0">
            批量拒绝
          </el-button>
        </div>
      </div>
      
      <el-table 
        :data="agreementList" 
        style="width: 100%" 
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        
        <el-table-column prop="agreementNo" label="协议编号" width="150" fixed="left">
          <template #default="{ row }">
            <el-link type="primary" @click="viewAgreement(row)">{{ row.agreementNo }}</el-link>
          </template>
        </el-table-column>
        
        <el-table-column prop="studentName" label="学生姓名" width="100" />
        
        <el-table-column prop="studentNo" label="学号" width="120" />
        
        <el-table-column prop="major" label="专业" width="150" />
        
        <el-table-column prop="companyName" label="企业名称" width="200" />
        
        <el-table-column prop="positionName" label="岗位名称" width="150" />
        
        <el-table-column prop="agreementType" label="协议类型" width="100">
          <template #default="{ row }">
            {{ getAgreementTypeText(row.agreementType) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="salary" label="薪资(K)" width="100" align="center" />
        
        <el-table-column prop="workLocation" label="工作地点" width="120" />
        
        <el-table-column prop="startDate" label="入职时间" width="120" />
        
        <el-table-column prop="auditStatus" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getAuditStatusType(row.auditStatus)">
              {{ getAuditStatusText(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="createdTime" label="提交时间" width="150" />
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewAgreement(row)">查看</el-button>
            <el-button 
              v-if="row.auditStatus === 0" 
              size="small" 
              type="success" 
              @click="approveAgreement(row)"
            >
              通过
            </el-button>
            <el-button 
              v-if="row.auditStatus === 0" 
              size="small" 
              type="danger" 
              @click="rejectAgreement(row)"
            >
              拒绝
            </el-button>
            <el-dropdown @command="(command) => handleAgreementAction(command, row)">
              <el-button size="small">
                更多
                <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="download">下载协议</el-dropdown-item>
                  <el-dropdown-item command="contact-student">联系学生</el-dropdown-item>
                  <el-dropdown-item command="contact-company">联系企业</el-dropdown-item>
                  <el-dropdown-item command="history">审核记录</el-dropdown-item>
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
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 协议详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="就业协议详情" width="80%" top="5vh">
      <div class="agreement-detail" v-if="currentAgreement">
        <div class="detail-header">
          <h3>{{ currentAgreement.agreementNo }}</h3>
          <el-tag :type="getAuditStatusType(currentAgreement.auditStatus)" size="large">
            {{ getAuditStatusText(currentAgreement.auditStatus) }}
          </el-tag>
        </div>
        
        <el-tabs v-model="activeTab">
          <el-tab-pane label="基本信息" name="basic">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="协议编号">{{ currentAgreement.agreementNo }}</el-descriptions-item>
              <el-descriptions-item label="协议类型">{{ getAgreementTypeText(currentAgreement.agreementType) }}</el-descriptions-item>
              <el-descriptions-item label="学生姓名">{{ currentAgreement.studentName }}</el-descriptions-item>
              <el-descriptions-item label="学号">{{ currentAgreement.studentNo }}</el-descriptions-item>
              <el-descriptions-item label="专业">{{ currentAgreement.major }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ currentAgreement.studentPhone }}</el-descriptions-item>
              <el-descriptions-item label="企业名称">{{ currentAgreement.companyName }}</el-descriptions-item>
              <el-descriptions-item label="岗位名称">{{ currentAgreement.positionName }}</el-descriptions-item>
              <el-descriptions-item label="工作地点">{{ currentAgreement.workLocation }}</el-descriptions-item>
              <el-descriptions-item label="薪资待遇">{{ currentAgreement.salary }}K/月</el-descriptions-item>
              <el-descriptions-item label="入职时间">{{ currentAgreement.startDate }}</el-descriptions-item>
              <el-descriptions-item label="合同期限">{{ currentAgreement.endDate || '无固定期限' }}</el-descriptions-item>
              <el-descriptions-item label="提交时间" :span="2">{{ currentAgreement.createdTime }}</el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>
          
          <el-tab-pane label="协议内容" name="content">
            <div class="agreement-content">
              <div class="content-section">
                <h4>协议条款</h4>
                <div class="content-text">{{ currentAgreement.agreementContent || '暂无协议内容' }}</div>
              </div>
              
              <div class="content-section" v-if="currentAgreement.attachmentUrl">
                <h4>协议附件</h4>
                <div class="attachment-list">
                  <div class="attachment-item">
                    <el-icon><Document /></el-icon>
                    <span>就业协议书.pdf</span>
                    <el-button size="small" @click="previewAttachment(currentAgreement.attachmentUrl)">预览</el-button>
                    <el-button size="small" @click="downloadAttachment(currentAgreement.attachmentUrl)">下载</el-button>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="签署状态" name="signature">
            <div class="signature-status">
              <div class="signature-item">
                <div class="signature-party">
                  <el-icon><User /></el-icon>
                  <span>学生签署</span>
                </div>
                <div class="signature-info">
                  <el-tag :type="currentAgreement.studentSignature ? 'success' : 'warning'">
                    {{ currentAgreement.studentSignature ? '已签署' : '未签署' }}
                  </el-tag>
                  <span v-if="currentAgreement.studentSignTime" class="sign-time">
                    {{ currentAgreement.studentSignTime }}
                  </span>
                </div>
              </div>
              
              <div class="signature-item">
                <div class="signature-party">
                  <el-icon><OfficeBuilding /></el-icon>
                  <span>企业签署</span>
                </div>
                <div class="signature-info">
                  <el-tag :type="currentAgreement.companySignature ? 'success' : 'warning'">
                    {{ currentAgreement.companySignature ? '已签署' : '未签署' }}
                  </el-tag>
                  <span v-if="currentAgreement.companySignTime" class="sign-time">
                    {{ currentAgreement.companySignTime }}
                  </span>
                </div>
              </div>
              
              <div class="signature-item">
                <div class="signature-party">
                  <el-icon><School /></el-icon>
                  <span>学校审核</span>
                </div>
                <div class="signature-info">
                  <el-tag :type="getAuditStatusType(currentAgreement.auditStatus)">
                    {{ getAuditStatusText(currentAgreement.auditStatus) }}
                  </el-tag>
                  <span v-if="currentAgreement.auditTime" class="sign-time">
                    {{ currentAgreement.auditTime }}
                  </span>
                </div>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="审核记录" name="history">
            <div class="audit-history">
              <div v-for="record in auditHistory" :key="record.id" class="history-item">
                <div class="history-time">{{ record.time }}</div>
                <div class="history-content">
                  <div class="history-action">{{ record.action }}</div>
                  <div class="history-operator">操作人：{{ record.operator }}</div>
                  <div class="history-remark" v-if="record.remark">{{ record.remark }}</div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
        
        <div class="audit-section" v-if="currentAgreement.auditRemark">
          <h4>审核意见</h4>
          <div class="audit-remark">{{ currentAgreement.auditRemark }}</div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button 
          v-if="currentAgreement && currentAgreement.auditStatus === 0" 
          type="success" 
          @click="approveAgreement(currentAgreement)"
        >
          审核通过
        </el-button>
        <el-button 
          v-if="currentAgreement && currentAgreement.auditStatus === 0" 
          type="danger" 
          @click="rejectAgreement(currentAgreement)"
        >
          审核拒绝
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 审核对话框 -->
    <el-dialog v-model="showAuditDialog" :title="auditType === 'approve' ? '审核通过' : '审核拒绝'" width="500px">
      <div class="audit-content">
        <p v-if="auditType === 'approve'">
          确定要通过协议"{{ currentAgreement?.agreementNo }}"的审核吗？
        </p>
        <div v-else>
          <p>请选择拒绝原因或填写自定义原因：</p>
          <el-radio-group v-model="rejectReason" direction="vertical">
            <el-radio label="协议信息不完整">协议信息不完整</el-radio>
            <el-radio label="薪资待遇不合理">薪资待遇不合理</el-radio>
            <el-radio label="工作内容与专业不符">工作内容与专业不符</el-radio>
            <el-radio label="企业资质存疑">企业资质存疑</el-radio>
            <el-radio label="违反相关规定">违反相关规定</el-radio>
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
    
    <!-- 文件预览对话框 -->
    <el-dialog v-model="showPreviewDialog" title="协议预览" width="80%">
      <div class="file-preview">
        <iframe :src="previewUrl" class="preview-iframe"></iframe>
      </div>
      
      <template #footer>
        <el-button @click="showPreviewDialog = false">关闭</el-button>
        <el-button type="primary" @click="downloadAttachment(previewUrl)">下载</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Download, 
  Search, 
  Refresh, 
  Clock, 
  Check, 
  Close, 
  Document,
  ArrowDown,
  User,
  OfficeBuilding,
  School
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as schoolApi from '@/api/school'
import type { EmploymentAgreement } from '@/types'

const userStore = useUserStore()

// 筛选表单
const filterForm = reactive({
  studentName: '',
  studentNo: '',
  companyName: '',
  auditStatus: undefined as number | undefined,
  agreementType: undefined as number | undefined,
  dateRange: [] as string[]
})

// 协议列表
const agreementList = ref<EmploymentAgreement[]>([])
const selectedAgreements = ref<EmploymentAgreement[]>([])
const loading = ref(false)

// 分页
const pagination = reactive({
  current: 1,
  size: 20,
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
const showPreviewDialog = ref(false)

// 审核相关
const auditType = ref<'approve' | 'reject'>('approve')
const rejectReason = ref('')
const customReason = ref('')
const auditing = ref(false)

// 当前操作的协议
const currentAgreement = ref<EmploymentAgreement | null>(null)

// 详情页面标签页
const activeTab = ref('basic')

// 文件预览
const previewUrl = ref('')

// 审核历史
const auditHistory = ref([
  {
    id: 1,
    time: '2024-01-15 10:30:00',
    action: '提交协议',
    operator: '张三',
    remark: '学生提交就业协议'
  },
  {
    id: 2,
    time: '2024-01-15 14:20:00',
    action: '企业签署',
    operator: '腾讯HR',
    remark: '企业确认签署协议'
  }
])

// 获取协议类型文本
const getAgreementTypeText = (type: number) => {
  const map: Record<number, string> = {
    1: '就业协议',
    2: '实习协议',
    3: '劳动合同'
  }
  return map[type] || '未知'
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
  loadAgreementList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    studentName: '',
    studentNo: '',
    companyName: '',
    auditStatus: undefined,
    agreementType: undefined,
    dateRange: []
  })
  handleSearch()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadAgreementList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadAgreementList()
}

// 选择变化处理
const handleSelectionChange = (selection: EmploymentAgreement[]) => {
  selectedAgreements.value = selection
}

// 查看协议详情
const viewAgreement = (agreement: EmploymentAgreement) => {
  currentAgreement.value = agreement
  activeTab.value = 'basic'
  showDetailDialog.value = true
}

// 审核通过
const approveAgreement = (agreement: EmploymentAgreement) => {
  currentAgreement.value = agreement
  auditType.value = 'approve'
  showAuditDialog.value = true
}

// 审核拒绝
const rejectAgreement = (agreement: EmploymentAgreement) => {
  currentAgreement.value = agreement
  auditType.value = 'reject'
  rejectReason.value = ''
  customReason.value = ''
  showAuditDialog.value = true
}

// 处理审核
const handleAudit = async () => {
  if (!currentAgreement.value) return
  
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
    
    await schoolApi.auditAgreement(currentAgreement.value.id!, {
      status,
      remark
    })
    
    // 更新本地数据
    currentAgreement.value.schoolAudit = status
    currentAgreement.value.auditRemark = remark
    currentAgreement.value.auditTime = new Date().toLocaleString()
    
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
    loadAgreementList()
  } catch (error) {
    console.error('审核失败:', error)
  } finally {
    auditing.value = false
  }
}

// 批量通过
const batchApprove = async () => {
  try {
    await ElMessageBox.confirm(`确定要批量通过选中的 ${selectedAgreements.value.length} 份协议吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const ids = selectedAgreements.value.map(agreement => agreement.id!).filter(Boolean)
    await schoolApi.batchAuditAgreements(ids, { status: 1, remark: '批量审核通过' })
    
    ElMessage.success('批量审核通过成功')
    loadAgreementList()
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
    
    const ids = selectedAgreements.value.map(agreement => agreement.id!).filter(Boolean)
    await schoolApi.batchAuditAgreements(ids, { status: 2, remark: reason })
    
    ElMessage.success('批量审核拒绝成功')
    loadAgreementList()
    loadAuditStats()
  } catch (error) {
    console.error('批量审核失败:', error)
  }
}

// 处理协议操作
const handleAgreementAction = (command: string, agreement: EmploymentAgreement) => {
  switch (command) {
    case 'download':
      downloadAttachment(agreement.attachmentUrl!)
      break
    case 'contact-student':
      ElMessage.info(`联系学生：${agreement.studentInfo?.phone}`)
      break
    case 'contact-company':
      ElMessage.info(`联系企业：${agreement.companyInfo?.contactPhone}`)
      break
    case 'history':
      ElMessage.info('审核记录功能开发中')
      break
  }
}

// 预览附件
const previewAttachment = (url: string) => {
  previewUrl.value = url
  showPreviewDialog.value = true
}

// 下载附件
const downloadAttachment = (url: string) => {
  const link = document.createElement('a')
  link.href = url
  link.download = url.split('/').pop() || 'agreement.pdf'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

// 导出协议数据
const exportAgreements = () => {
  ElMessage.info('导出功能开发中')
}

// 加载协议列表
const loadAgreementList = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...filterForm
    }
    
    const response = await schoolApi.getAgreementList(params)
    agreementList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载协议列表失败:', error)
    ElMessage.error('加载协议列表失败')
  } finally {
    loading.value = false
  }
}

// 加载审核统计
const loadAuditStats = async () => {
  try {
    const stats = await schoolApi.getAgreementAuditStats()
    Object.assign(auditStats, stats)
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadAgreementList()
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

.agreements-card {
  .agreements-header {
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
}

.agreement-detail {
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    h3 {
      margin: 0;
      color: #333;
      font-size: 18px;
    }
  }
  
  .agreement-content {
    .content-section {
      margin-bottom: 24px;
      
      h4 {
        margin: 0 0 12px 0;
        color: #333;
        font-size: 16px;
      }
      
      .content-text {
        line-height: 1.6;
        color: #666;
        white-space: pre-wrap;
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
  
  .signature-status {
    .signature-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px 0;
      border-bottom: 1px solid #ebeef5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .signature-party {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .el-icon {
          color: #409eff;
        }
        
        span {
          font-weight: 500;
          color: #333;
        }
      }
      
      .signature-info {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .sign-time {
          font-size: 14px;
          color: #666;
        }
      }
    }
  }
  
  .audit-history {
    .history-item {
      display: flex;
      gap: 16px;
      padding: 16px 0;
      border-bottom: 1px solid #ebeef5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .history-time {
        width: 150px;
        font-size: 14px;
        color: #666;
        white-space: nowrap;
      }
      
      .history-content {
        flex: 1;
        
        .history-action {
          font-weight: 500;
          color: #333;
          margin-bottom: 4px;
        }
        
        .history-operator {
          font-size: 14px;
          color: #666;
          margin-bottom: 4px;
        }
        
        .history-remark {
          font-size: 14px;
          color: #999;
        }
      }
    }
  }
  
  .audit-section {
    margin-top: 24px;
    padding-top: 16px;
    border-top: 1px solid #ebeef5;
    
    h4 {
      margin: 0 0 12px 0;
      color: #333;
      font-size: 16px;
    }
    
    .audit-remark {
      padding: 12px;
      background-color: #fff2f0;
      border-left: 4px solid #ff4d4f;
      border-radius: 4px;
      color: #666;
      line-height: 1.5;
    }
  }
}

.file-preview {
  .preview-iframe {
    width: 100%;
    height: 500px;
    border: none;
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
  
  .agreements-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .signature-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .history-item {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
