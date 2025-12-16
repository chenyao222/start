<template>
  <div class="page-container">
    <el-row :gutter="20">
      <!-- 左侧：企业基本信息 -->
      <el-col :span="16">
        <el-card class="profile-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">企业信息</span>
              <div class="header-actions">
                <el-tag v-if="companyInfo.auditStatus === 1" type="warning">待审核</el-tag>
                <el-tag v-else-if="companyInfo.auditStatus === 2" type="success">已认证</el-tag>
                <el-tag v-else-if="companyInfo.auditStatus === 3" type="danger">审核未通过</el-tag>
                <el-button type="primary" @click="editMode = !editMode" style="margin-left: 12px;">
                  {{ editMode ? '取消编辑' : '编辑信息' }}
                </el-button>
              </div>
            </div>
          </template>
          
          <el-form
            ref="profileFormRef"
            :model="companyInfo"
            :rules="profileRules"
            label-width="120px"
            :disabled="!editMode"
          >
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="企业名称" prop="companyName">
                  <el-input v-model="companyInfo.companyName" placeholder="请输入企业名称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="统一社会信用代码" prop="creditCode">
                  <el-input v-model="companyInfo.creditCode" placeholder="请输入统一社会信用代码" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="企业类型" prop="companyType">
                  <el-select v-model="companyInfo.companyType" placeholder="请选择企业类型" style="width: 100%">
                    <el-option label="有限责任公司" value="有限责任公司" />
                    <el-option label="股份有限公司" value="股份有限公司" />
                    <el-option label="个人独资企业" value="个人独资企业" />
                    <el-option label="合伙企业" value="合伙企业" />
                    <el-option label="外商投资企业" value="外商投资企业" />
                    <el-option label="其他" value="其他" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="企业规模" prop="companySize">
                  <el-select v-model="companyInfo.companySize" placeholder="请选择企业规模" style="width: 100%">
                    <el-option label="50人以下" :value="1" />
                    <el-option label="50-200人" :value="2" />
                    <el-option label="200-1000人" :value="3" />
                    <el-option label="1000人以上" :value="4" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="所属行业" prop="industry">
                  <el-select v-model="companyInfo.industry" placeholder="请选择所属行业" style="width: 100%">
                    <el-option label="互联网/电子商务" value="互联网/电子商务" />
                    <el-option label="计算机软件" value="计算机软件" />
                    <el-option label="金融业" value="金融业" />
                    <el-option label="房地产" value="房地产" />
                    <el-option label="教育培训" value="教育培训" />
                    <el-option label="制造业" value="制造业" />
                    <el-option label="医疗健康" value="医疗健康" />
                    <el-option label="其他" value="其他" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="成立时间" prop="establishDate">
                  <el-date-picker
                    v-model="companyInfo.establishDate"
                    type="date"
                    placeholder="请选择成立时间"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="注册资本" prop="registeredCapital">
                  <el-input v-model="companyInfo.registeredCapital" placeholder="请输入注册资本">
                    <template #append>万元</template>
                  </el-input>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="法定代表人" prop="legalRepresentative">
                  <el-input v-model="companyInfo.legalRepresentative" placeholder="请输入法定代表人" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item label="企业地址" prop="address">
              <el-input v-model="companyInfo.address" placeholder="请输入企业地址" />
            </el-form-item>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="联系电话" prop="phone">
                  <el-input v-model="companyInfo.phone" placeholder="请输入联系电话" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="企业邮箱" prop="email">
                  <el-input v-model="companyInfo.email" placeholder="请输入企业邮箱" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="企业网站" prop="website">
                  <el-input v-model="companyInfo.website" placeholder="请输入企业网站" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系人" prop="contactPerson">
                  <el-input v-model="companyInfo.contactPerson" placeholder="请输入联系人" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item label="企业简介" prop="description">
              <el-input 
                v-model="companyInfo.description" 
                type="textarea" 
                :rows="4" 
                placeholder="请输入企业简介"
              />
            </el-form-item>
            
            <el-form-item v-if="editMode">
              <el-button type="primary" :loading="saving" @click="handleSave">
                保存
              </el-button>
              <el-button @click="handleCancel">
                取消
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      
      <!-- 右侧：资质文件和审核状态 -->
      <el-col :span="8">
        <!-- 企业LOGO -->
        <el-card class="logo-card">
          <template #header>
            <span>企业LOGO</span>
          </template>
          
          <div class="logo-container">
            <el-upload
              class="logo-uploader"
              action="/api/company/upload/logo"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleLogoSuccess"
              :before-upload="beforeLogoUpload"
            >
              <img v-if="logoUrl" :src="logoUrl" class="logo" />
              <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <div class="logo-tips">
              <p>支持 JPG、PNG 格式</p>
              <p>建议尺寸：200x200px</p>
              <p>文件大小不超过 2MB</p>
            </div>
          </div>
        </el-card>
        
        <!-- 资质文件 -->
        <el-card class="qualification-card">
          <template #header>
            <span>资质文件</span>
          </template>
          
          <div class="qualification-list">
            <div class="qualification-item">
              <div class="qualification-label">
                <el-icon><Document /></el-icon>
                <span>营业执照</span>
              </div>
              <div class="qualification-actions">
                <el-button v-if="!companyInfo.businessLicense" size="small" type="primary" @click="uploadBusinessLicense">
                  上传
                </el-button>
                <div v-else class="file-info">
                  <el-button size="small" @click="previewFile(companyInfo.businessLicense)">预览</el-button>
                  <el-button size="small" type="danger" @click="removeFile('businessLicense')">删除</el-button>
                </div>
              </div>
            </div>
            
            <div class="qualification-item">
              <div class="qualification-label">
                <el-icon><Document /></el-icon>
                <span>组织机构代码证</span>
              </div>
              <div class="qualification-actions">
                <el-button v-if="!companyInfo.organizationCode" size="small" type="primary" @click="uploadOrganizationCode">
                  上传
                </el-button>
                <div v-else class="file-info">
                  <el-button size="small" @click="previewFile(companyInfo.organizationCode)">预览</el-button>
                  <el-button size="small" type="danger" @click="removeFile('organizationCode')">删除</el-button>
                </div>
              </div>
            </div>
            
            <div class="qualification-item">
              <div class="qualification-label">
                <el-icon><Document /></el-icon>
                <span>税务登记证</span>
              </div>
              <div class="qualification-actions">
                <el-button v-if="!companyInfo.taxRegistration" size="small" type="primary" @click="uploadTaxRegistration">
                  上传
                </el-button>
                <div v-else class="file-info">
                  <el-button size="small" @click="previewFile(companyInfo.taxRegistration)">预览</el-button>
                  <el-button size="small" type="danger" @click="removeFile('taxRegistration')">删除</el-button>
                </div>
              </div>
            </div>
          </div>
          
          <el-button 
            v-if="companyInfo.auditStatus !== 2" 
            type="primary" 
            class="submit-audit-btn" 
            @click="submitAudit"
            :disabled="!canSubmitAudit"
          >
            提交审核
          </el-button>
        </el-card>
        
        <!-- 审核状态 -->
        <el-card class="audit-card">
          <template #header>
            <span>审核状态</span>
          </template>
          
          <div class="audit-status">
            <div class="status-item">
              <div class="status-icon">
                <el-icon>
                  <Check v-if="companyInfo.auditStatus === 2" />
                  <Clock v-else-if="companyInfo.auditStatus === 1" />
                  <Close v-else />
                </el-icon>
              </div>
              <div class="status-content">
                <h4>{{ getAuditStatusText(companyInfo.auditStatus) }}</h4>
                <p v-if="companyInfo.auditTime">审核时间：{{ companyInfo.auditTime }}</p>
                <p v-if="companyInfo.auditRemark">审核意见：{{ companyInfo.auditRemark }}</p>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 文件上传对话框 -->
    <el-dialog v-model="showUploadDialog" :title="uploadTitle" width="500px">
      <el-upload
        ref="uploadRef"
        class="upload-demo"
        drag
        :action="uploadAction"
        :headers="uploadHeaders"
        :on-success="handleFileSuccess"
        :on-error="handleFileError"
        :before-upload="beforeFileUpload"
        :limit="1"
        accept=".jpg,.jpeg,.png,.pdf"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持 jpg/png/pdf 文件，且不超过 10MB
          </div>
        </template>
      </el-upload>
      
      <template #footer>
        <el-button @click="showUploadDialog = false">取消</el-button>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadProps } from 'element-plus'
import { Plus, Document, Check, Clock, Close, UploadFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as companyApi from '@/api/company'
import type { CompanyInfo } from '@/types'

const userStore = useUserStore()

// 表单引用
const profileFormRef = ref<FormInstance>()
const uploadRef = ref()

// 编辑模式
const editMode = ref(false)
const saving = ref(false)

// 对话框状态
const showUploadDialog = ref(false)
const showPreviewDialog = ref(false)
const uploadTitle = ref('')
const uploadAction = ref('')
const uploadFileType = ref('')

// 文件预览
const previewFileUrl = ref('')
const previewFileType = ref('')

// 企业信息
const companyInfo = reactive<CompanyInfo>({
  userId: 0,
  companyName: '',
  creditCode: '',
  companyType: '',
  companySize: undefined,
  industry: '',
  establishDate: '',
  registeredCapital: '',
  legalRepresentative: '',
  address: '',
  phone: '',
  email: '',
  website: '',
  contactPerson: '',
  description: '',
  businessLicense: '',
  organizationCode: '',
  taxRegistration: '',
  auditStatus: 0,
  auditTime: '',
  auditRemark: ''
})

// LOGO URL
const logoUrl = ref('')

// 原始数据备份
let originalData: CompanyInfo = {}

// 表单验证规则
const profileRules: FormRules = {
  companyName: [
    { required: true, message: '请输入企业名称', trigger: 'blur' }
  ],
  creditCode: [
    { required: true, message: '请输入统一社会信用代码', trigger: 'blur' },
    { pattern: /^[0-9A-HJ-NPQRTUWXY]{2}\d{6}[0-9A-HJ-NPQRTUWXY]{10}$/, message: '请输入正确的统一社会信用代码', trigger: 'blur' }
  ],
  companyType: [
    { required: true, message: '请选择企业类型', trigger: 'change' }
  ],
  industry: [
    { required: true, message: '请选择所属行业', trigger: 'change' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入企业邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// 上传头部
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

// 是否可以提交审核
const canSubmitAudit = computed(() => {
  return companyInfo.businessLicense && 
         companyInfo.organizationCode && 
         companyInfo.taxRegistration &&
         companyInfo.companyName &&
         companyInfo.creditCode
})

// 获取审核状态文本
const getAuditStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '未提交',
    1: '审核中',
    2: '审核通过',
    3: '审核未通过'
  }
  return map[status] || '未知'
}

// 保存企业信息
const handleSave = async () => {
  if (!profileFormRef.value) return
  
  try {
    await profileFormRef.value.validate()
    saving.value = true
    
    await companyApi.updateCompanyInfo(companyInfo)
    
    ElMessage.success('保存成功')
    editMode.value = false
    
    // 更新备份数据
    originalData = { ...companyInfo }
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 取消编辑
const handleCancel = () => {
  // 恢复原始数据
  Object.assign(companyInfo, originalData)
  editMode.value = false
}

// LOGO上传成功
const handleLogoSuccess: UploadProps['onSuccess'] = (response) => {
  logoUrl.value = response.url
  ElMessage.success('LOGO上传成功')
}

// LOGO上传前验证
const beforeLogoUpload: UploadProps['beforeUpload'] = (file) => {
  const isJPGOrPNG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPGOrPNG) {
    ElMessage.error('LOGO只能是 JPG 或 PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('LOGO大小不能超过 2MB!')
  }
  return isJPGOrPNG && isLt2M
}

// 上传营业执照
const uploadBusinessLicense = () => {
  uploadTitle.value = '上传营业执照'
  uploadAction.value = '/api/company/upload/business-license'
  uploadFileType.value = 'businessLicense'
  showUploadDialog.value = true
}

// 上传组织机构代码证
const uploadOrganizationCode = () => {
  uploadTitle.value = '上传组织机构代码证'
  uploadAction.value = '/api/company/upload/organization-code'
  uploadFileType.value = 'organizationCode'
  showUploadDialog.value = true
}

// 上传税务登记证
const uploadTaxRegistration = () => {
  uploadTitle.value = '上传税务登记证'
  uploadAction.value = '/api/company/upload/tax-registration'
  uploadFileType.value = 'taxRegistration'
  showUploadDialog.value = true
}

// 文件上传成功
const handleFileSuccess = (response: any) => {
  if (uploadFileType.value === 'businessLicense') {
    companyInfo.businessLicense = response.url
  } else if (uploadFileType.value === 'organizationCode') {
    companyInfo.organizationCode = response.url
  } else if (uploadFileType.value === 'taxRegistration') {
    companyInfo.taxRegistration = response.url
  }
  
  ElMessage.success('文件上传成功')
  showUploadDialog.value = false
}

// 文件上传失败
const handleFileError = () => {
  ElMessage.error('文件上传失败')
}

// 文件上传前验证
const beforeFileUpload = (file: File) => {
  const isValidType = file.type === 'image/jpeg' || 
                     file.type === 'image/png' || 
                     file.type === 'application/pdf'
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isValidType) {
    ElMessage.error('文件只能是 JPG、PNG 或 PDF 格式!')
  }
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB!')
  }
  return isValidType && isLt10M
}

// 预览文件
const previewFile = (fileUrl: string) => {
  previewFileUrl.value = fileUrl
  previewFileType.value = fileUrl.toLowerCase().endsWith('.pdf') ? 'pdf' : 'image'
  showPreviewDialog.value = true
}

// 删除文件
const removeFile = async (fileType: string) => {
  try {
    await ElMessageBox.confirm('确定要删除这个文件吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    if (fileType === 'businessLicense') {
      companyInfo.businessLicense = ''
    } else if (fileType === 'organizationCode') {
      companyInfo.organizationCode = ''
    } else if (fileType === 'taxRegistration') {
      companyInfo.taxRegistration = ''
    }
    
    ElMessage.success('文件删除成功')
  } catch (error) {
    // 用户取消删除
  }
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

// 提交审核
const submitAudit = async () => {
  try {
    await ElMessageBox.confirm('确定要提交审核吗？提交后将无法修改企业信息。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await companyApi.submitAudit()
    
    companyInfo.auditStatus = 1
    ElMessage.success('审核申请已提交')
  } catch (error) {
    console.error('提交审核失败:', error)
  }
}

// 加载数据
const loadData = async () => {
  try {
    const data = await companyApi.getCompanyInfo()
    Object.assign(companyInfo, data)
    originalData = { ...data }
    
    // 设置LOGO
    logoUrl.value = data.logo || ''
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.profile-card {
  margin-bottom: 20px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .card-title {
      font-size: 16px;
      font-weight: 600;
    }
    
    .header-actions {
      display: flex;
      align-items: center;
    }
  }
}

.logo-card {
  margin-bottom: 20px;
  
  .logo-container {
    text-align: center;
    
    .logo-uploader {
      .logo {
        width: 120px;
        height: 120px;
        object-fit: cover;
        border-radius: 8px;
      }
      
      :deep(.el-upload) {
        border: 1px dashed #d9d9d9;
        border-radius: 8px;
        cursor: pointer;
        position: relative;
        overflow: hidden;
        transition: 0.2s;
        width: 120px;
        height: 120px;
        
        &:hover {
          border-color: #409eff;
        }
      }
      
      .logo-uploader-icon {
        font-size: 28px;
        color: #8c939d;
        width: 120px;
        height: 120px;
        text-align: center;
        line-height: 120px;
      }
    }
    
    .logo-tips {
      margin-top: 10px;
      
      p {
        margin: 4px 0;
        font-size: 12px;
        color: #999;
      }
    }
  }
}

.qualification-card {
  margin-bottom: 20px;
  
  .qualification-list {
    .qualification-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid #ebeef5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .qualification-label {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .el-icon {
          color: #409eff;
        }
      }
      
      .qualification-actions {
        .file-info {
          display: flex;
          gap: 8px;
        }
      }
    }
  }
  
  .submit-audit-btn {
    width: 100%;
    margin-top: 16px;
  }
}

.audit-card {
  .audit-status {
    .status-item {
      display: flex;
      align-items: flex-start;
      gap: 12px;
      
      .status-icon {
        margin-top: 4px;
        
        .el-icon {
          font-size: 20px;
          
          &.check {
            color: #67c23a;
          }
          
          &.clock {
            color: #e6a23c;
          }
          
          &.close {
            color: #f56c6c;
          }
        }
      }
      
      .status-content {
        flex: 1;
        
        h4 {
          margin: 0 0 8px 0;
          color: #333;
        }
        
        p {
          margin: 4px 0;
          font-size: 14px;
          color: #666;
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

@media (max-width: 768px) {
  .el-col {
    margin-bottom: 20px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .qualification-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
