<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>企业资质审核</h2>
        <p>审核企业注册申请和资质材料</p>
      </div>
      <div class="header-right">
        <el-button @click="exportCompanies">
          <el-icon><Download /></el-icon>
          导出数据
        </el-button>
      </div>
    </div>
    
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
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
        
        <el-form-item label="企业类型">
          <el-select v-model="filterForm.companyType" placeholder="请选择类型" style="width: 150px" clearable>
            <el-option label="有限责任公司" :value="1" />
            <el-option label="股份有限公司" :value="2" />
            <el-option label="个人独资企业" :value="3" />
            <el-option label="合伙企业" :value="4" />
            <el-option label="外商投资企业" :value="5" />
            <el-option label="其他" :value="6" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="所属行业">
          <el-select v-model="filterForm.industry" placeholder="请选择行业" style="width: 150px" clearable>
            <el-option label="互联网/电子商务" value="互联网/电子商务" />
            <el-option label="计算机软件" value="计算机软件" />
            <el-option label="金融业" value="金融业" />
            <el-option label="制造业" value="制造业" />
            <el-option label="教育培训" value="教育培训" />
            <el-option label="其他" value="其他" />
          </el-select>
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
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ auditStats.total }}</div>
              <div class="stat-label">总计</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 企业列表 -->
    <el-card class="companies-card">
      <div class="companies-header">
        <div class="header-left">
          <span class="result-count">共 {{ pagination.total }} 家企业</span>
        </div>
        <div class="header-right">
          <el-button @click="batchApprove" :disabled="selectedCompanies.length === 0">
            批量通过
          </el-button>
          <el-button @click="batchReject" :disabled="selectedCompanies.length === 0">
            批量拒绝
          </el-button>
        </div>
      </div>
      
      <el-table 
        :data="companyList" 
        style="width: 100%" 
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        
        <el-table-column prop="companyName" label="企业名称" width="200" fixed="left">
          <template #default="{ row }">
            <div class="company-name">
              <el-avatar :src="row.logo" size="small" shape="square">
                {{ row.companyName.charAt(0) }}
              </el-avatar>
              <el-link type="primary" @click="viewCompany(row)">{{ row.companyName }}</el-link>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="creditCode" label="统一社会信用代码" width="180" />
        
        <el-table-column prop="companyType" label="企业类型" width="120">
          <template #default="{ row }">
            {{ getCompanyTypeText(row.companyType) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="industry" label="所属行业" width="150" />
        
        <el-table-column prop="companySize" label="企业规模" width="120">
          <template #default="{ row }">
            {{ getCompanySizeText(row.companySize) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="legalRepresentative" label="法定代表人" width="120" />
        
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        
        <el-table-column prop="auditStatus" label="审核状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getAuditStatusType(row.auditStatus)">
              {{ getAuditStatusText(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="createdTime" label="申请时间" width="150" />
        
        <el-table-column prop="auditTime" label="审核时间" width="150" />
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewCompany(row)">查看</el-button>
            <el-button 
              v-if="row.auditStatus === 0" 
              size="small" 
              type="success" 
              @click="approveCompany(row)"
            >
              通过
            </el-button>
            <el-button 
              v-if="row.auditStatus === 0" 
              size="small" 
              type="danger" 
              @click="rejectCompany(row)"
            >
              拒绝
            </el-button>
            <el-dropdown @command="(command) => handleCompanyAction(command, row)">
              <el-button size="small">
                更多
                <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="view-positions">查看岗位</el-dropdown-item>
                  <el-dropdown-item command="contact">联系企业</el-dropdown-item>
                  <el-dropdown-item command="history">审核记录</el-dropdown-item>
                  <el-dropdown-item command="disable" divided>禁用企业</el-dropdown-item>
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
    
    <!-- 企业详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="企业详情" width="80%" top="5vh">
      <div class="company-detail" v-if="currentCompany">
        <div class="detail-header">
          <div class="company-basic">
            <el-avatar :src="currentCompany.logo" size="large" shape="square">
              {{ currentCompany.companyName.charAt(0) }}
            </el-avatar>
            <div class="basic-info">
              <h2>{{ currentCompany.companyName }}</h2>
              <div class="basic-meta">
                <span>{{ getCompanyTypeText(currentCompany.companyType) }}</span>
                <span>{{ currentCompany.industry }}</span>
                <span>{{ getCompanySizeText(currentCompany.companySize) }}</span>
              </div>
            </div>
          </div>
          <div class="company-status">
            <el-tag :type="getAuditStatusType(currentCompany.auditStatus)" size="large">
              {{ getAuditStatusText(currentCompany.auditStatus) }}
            </el-tag>
          </div>
        </div>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="统一社会信用代码">{{ currentCompany.creditCode }}</el-descriptions-item>
          <el-descriptions-item label="法定代表人">{{ currentCompany.legalRepresentative }}</el-descriptions-item>
          <el-descriptions-item label="注册资本">{{ currentCompany.registeredCapital }}万元</el-descriptions-item>
          <el-descriptions-item label="成立时间">{{ currentCompany.establishDate }}</el-descriptions-item>
          <el-descriptions-item label="企业地址" :span="2">{{ currentCompany.address }}</el-descriptions-item>
          <el-descriptions-item label="企业网站">{{ currentCompany.website || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="联系人">{{ currentCompany.contactPerson }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentCompany.contactPhone }}</el-descriptions-item>
          <el-descriptions-item label="联系邮箱">{{ currentCompany.contactEmail }}</el-descriptions-item>
          <el-descriptions-item label="申请时间" :span="2">{{ currentCompany.createdTime }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="detail-section">
          <h3>企业简介</h3>
          <p>{{ currentCompany.description || '暂无企业简介' }}</p>
        </div>
        
        <div class="detail-section">
          <h3>资质文件</h3>
          <div class="qualification-files">
            <div class="file-item" v-if="currentCompany.businessLicense">
              <el-icon><Document /></el-icon>
              <span>营业执照</span>
              <el-button size="small" @click="previewFile(currentCompany.businessLicense)">预览</el-button>
            </div>
            <div class="file-item" v-if="currentCompany.organizationCode">
              <el-icon><Document /></el-icon>
              <span>组织机构代码证</span>
              <el-button size="small" @click="previewFile(currentCompany.organizationCode)">预览</el-button>
            </div>
            <div class="file-item" v-if="currentCompany.taxRegistration">
              <el-icon><Document /></el-icon>
              <span>税务登记证</span>
              <el-button size="small" @click="previewFile(currentCompany.taxRegistration)">预览</el-button>
            </div>
          </div>
        </div>
        
        <div class="detail-section" v-if="currentCompany.auditRemark">
          <h3>审核意见</h3>
          <p>{{ currentCompany.auditRemark }}</p>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button 
          v-if="currentCompany && currentCompany.auditStatus === 0" 
          type="success" 
          @click="approveCompany(currentCompany)"
        >
          审核通过
        </el-button>
        <el-button 
          v-if="currentCompany && currentCompany.auditStatus === 0" 
          type="danger" 
          @click="rejectCompany(currentCompany)"
        >
          审核拒绝
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 审核对话框 -->
    <el-dialog v-model="showAuditDialog" :title="auditType === 'approve' ? '审核通过' : '审核拒绝'" width="500px">
      <div class="audit-content">
        <p v-if="auditType === 'approve'">
          确定要通过企业"{{ currentCompany?.companyName }}"的资质审核吗？
        </p>
        <p v-else>
          请填写拒绝原因：
        </p>
        
        <el-input 
          v-if="auditType === 'reject'"
          v-model="auditRemark" 
          type="textarea" 
          :rows="4" 
          placeholder="请输入拒绝原因"
        />
      </div>
      
      <template #footer>
        <el-button @click="showAuditDialog = false">取消</el-button>
        <el-button type="primary" :loading="auditing" @click="handleAudit">
          确定
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 文件预览对话框 -->
    <el-dialog v-model="showPreviewDialog" title="文件预览" width="80%">
      <div class="file-preview">
        <img v-if="previewFileType === 'image'" :src="previewFileUrl" class="preview-image" />
        <iframe v-else-if="previewFileType === 'pdf'" :src="previewFileUrl" class="preview-pdf"></iframe>
      </div>
      
      <template #footer>
        <el-button @click="showPreviewDialog = false">关闭</el-button>
        <el-button type="primary" @click="downloadFile(previewFileUrl)">下载</el-button>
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
  OfficeBuilding,
  ArrowDown,
  Document
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as schoolApi from '@/api/school'
import type { CompanyInfo } from '@/types'

const userStore = useUserStore()

// 筛选表单
const filterForm = reactive({
  companyName: '',
  auditStatus: undefined as number | undefined,
  companyType: undefined as number | undefined,
  industry: '',
  dateRange: [] as string[]
})

// 企业列表
const companyList = ref<CompanyInfo[]>([])
const selectedCompanies = ref<CompanyInfo[]>([])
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
const auditRemark = ref('')
const auditing = ref(false)

// 当前操作的企业
const currentCompany = ref<CompanyInfo | null>(null)

// 文件预览
const previewFileUrl = ref('')
const previewFileType = ref('')

// 获取企业类型文本
const getCompanyTypeText = (type: number) => {
  const map: Record<number, string> = {
    1: '有限责任公司',
    2: '股份有限公司',
    3: '个人独资企业',
    4: '合伙企业',
    5: '外商投资企业',
    6: '其他'
  }
  return map[type] || '未知'
}

// 获取企业规模文本
const getCompanySizeText = (size: number) => {
  const map: Record<number, string> = {
    1: '50人以下',
    2: '50-200人',
    3: '200-1000人',
    4: '1000人以上'
  }
  return map[size] || '未知'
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
  loadCompanyList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    companyName: '',
    auditStatus: undefined,
    companyType: undefined,
    industry: '',
    dateRange: []
  })
  handleSearch()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadCompanyList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadCompanyList()
}

// 选择变化处理
const handleSelectionChange = (selection: CompanyInfo[]) => {
  selectedCompanies.value = selection
}

// 查看企业详情
const viewCompany = (company: CompanyInfo) => {
  currentCompany.value = company
  showDetailDialog.value = true
}

// 审核通过
const approveCompany = (company: CompanyInfo) => {
  currentCompany.value = company
  auditType.value = 'approve'
  auditRemark.value = ''
  showAuditDialog.value = true
}

// 审核拒绝
const rejectCompany = (company: CompanyInfo) => {
  currentCompany.value = company
  auditType.value = 'reject'
  auditRemark.value = ''
  showAuditDialog.value = true
}

// 处理审核
const handleAudit = async () => {
  if (!currentCompany.value) return
  
  if (auditType.value === 'reject' && !auditRemark.value.trim()) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  
  try {
    auditing.value = true
    
    const status = auditType.value === 'approve' ? 1 : 2
    await schoolApi.auditCompany(currentCompany.value.id!, {
      status,
      remark: auditRemark.value
    })
    
    // 更新本地数据
    currentCompany.value.auditStatus = status
    currentCompany.value.auditRemark = auditRemark.value
    currentCompany.value.auditTime = new Date().toLocaleString()
    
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
    loadCompanyList()
  } catch (error) {
    console.error('审核失败:', error)
  } finally {
    auditing.value = false
  }
}

// 批量通过
const batchApprove = async () => {
  try {
    await ElMessageBox.confirm(`确定要批量通过选中的 ${selectedCompanies.value.length} 家企业吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const ids = selectedCompanies.value.map(company => company.id!).filter(Boolean)
    await schoolApi.batchAuditCompanies(ids, { status: 1, remark: '批量审核通过' })
    
    ElMessage.success('批量审核通过成功')
    loadCompanyList()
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
    
    const ids = selectedCompanies.value.map(company => company.id!).filter(Boolean)
    await schoolApi.batchAuditCompanies(ids, { status: 2, remark: reason })
    
    ElMessage.success('批量审核拒绝成功')
    loadCompanyList()
    loadAuditStats()
  } catch (error) {
    console.error('批量审核失败:', error)
  }
}

// 处理企业操作
const handleCompanyAction = (command: string, company: CompanyInfo) => {
  switch (command) {
    case 'view-positions':
      ElMessage.info('查看岗位功能开发中')
      break
    case 'contact':
      ElMessage.info(`联系企业：${company.contactPhone}`)
      break
    case 'history':
      ElMessage.info('审核记录功能开发中')
      break
    case 'disable':
      disableCompany(company)
      break
  }
}

// 禁用企业
const disableCompany = async (company: CompanyInfo) => {
  try {
    await ElMessageBox.confirm(`确定要禁用企业"${company.companyName}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await schoolApi.disableCompany(company.id!)
    ElMessage.success('企业已禁用')
    loadCompanyList()
  } catch (error) {
    console.error('禁用失败:', error)
  }
}

// 导出企业数据
const exportCompanies = () => {
  ElMessage.info('导出功能开发中')
}

// 预览文件
const previewFile = (fileUrl: string) => {
  previewFileUrl.value = fileUrl
  previewFileType.value = fileUrl.toLowerCase().endsWith('.pdf') ? 'pdf' : 'image'
  showPreviewDialog.value = true
}

// 下载文件
const downloadFile = (fileUrl: string) => {
  const link = document.createElement('a')
  link.href = fileUrl
  link.download = fileUrl.split('/').pop() || 'file'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

// 加载企业列表
const loadCompanyList = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...filterForm
    }
    
    const response = await schoolApi.getCompanyList(params)
    companyList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载企业列表失败:', error)
    ElMessage.error('加载企业列表失败')
  } finally {
    loading.value = false
  }
}

// 加载审核统计
const loadAuditStats = async () => {
  try {
    const stats = await schoolApi.getCompanyAuditStats()
    Object.assign(auditStats, stats)
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadCompanyList()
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

.companies-card {
  .companies-header {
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
  
  .company-name {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

.company-detail {
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
    
    .company-basic {
      display: flex;
      align-items: center;
      
      .basic-info {
        margin-left: 16px;
        
        h2 {
          margin: 0 0 8px 0;
          color: #333;
        }
        
        .basic-meta {
          display: flex;
          gap: 16px;
          font-size: 14px;
          color: #666;
        }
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
    
    p {
      line-height: 1.6;
      color: #666;
    }
    
    .qualification-files {
      display: flex;
      flex-direction: column;
      gap: 12px;
      
      .file-item {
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

.file-preview {
  text-align: center;
  
  .preview-image {
    max-width: 100%;
    max-height: 500px;
    object-fit: contain;
  }
  
  .preview-pdf {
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
  
  .companies-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .detail-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .basic-meta {
    flex-wrap: wrap;
    gap: 8px !important;
  }
}
</style>
