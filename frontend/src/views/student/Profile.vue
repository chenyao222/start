<template>
  <div class="page-container">
    <el-row :gutter="20">
      <!-- 左侧：基本信息 -->
      <el-col :span="16">
        <el-card class="profile-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">基本信息</span>
              <el-button type="primary" @click="editMode = !editMode">
                {{ editMode ? '取消编辑' : '编辑信息' }}
              </el-button>
            </div>
          </template>
          
          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="120px"
            :disabled="!editMode"
          >
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="学号" prop="studentNo">
                  <el-input v-model="profileForm.studentNo" placeholder="请输入学号" :disabled="profileForm.verified === 1" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="性别" prop="gender">
                  <el-select v-model="profileForm.gender" placeholder="请选择性别" style="width: 100%">
                    <el-option label="男" :value="1" />
                    <el-option label="女" :value="2" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="出生日期" prop="birthDate">
                  <el-date-picker
                    v-model="profileForm.birthDate"
                    type="date"
                    placeholder="请选择出生日期"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="学校名称" prop="schoolName">
                  <el-input v-model="profileForm.schoolName" placeholder="请输入学校名称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="学院" prop="college">
                  <el-input v-model="profileForm.college" placeholder="请输入学院" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="专业" prop="major">
                  <el-input v-model="profileForm.major" placeholder="请输入专业" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="班级" prop="className">
                  <el-input v-model="profileForm.className" placeholder="请输入班级" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="年级" prop="grade">
                  <el-input v-model="profileForm.grade" placeholder="请输入年级" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="学历层次" prop="educationLevel">
                  <el-select v-model="profileForm.educationLevel" placeholder="请选择学历层次" style="width: 100%">
                    <el-option label="专科" :value="1" />
                    <el-option label="本科" :value="2" />
                    <el-option label="硕士" :value="3" />
                    <el-option label="博士" :value="4" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="毕业时间" prop="graduationDate">
                  <el-date-picker
                    v-model="profileForm.graduationDate"
                    type="date"
                    placeholder="请选择毕业时间"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="政治面貌" prop="politicalStatus">
                  <el-select v-model="profileForm.politicalStatus" placeholder="请选择政治面貌" style="width: 100%">
                    <el-option label="群众" value="群众" />
                    <el-option label="团员" value="团员" />
                    <el-option label="党员" value="党员" />
                    <el-option label="预备党员" value="预备党员" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item label="籍贯" prop="nativePlace">
              <el-input v-model="profileForm.nativePlace" placeholder="请输入籍贯" />
            </el-form-item>
            
            <el-form-item label="家庭住址" prop="address">
              <el-input v-model="profileForm.address" type="textarea" :rows="2" placeholder="请输入家庭住址" />
            </el-form-item>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="紧急联系人" prop="emergencyContact">
                  <el-input v-model="profileForm.emergencyContact" placeholder="请输入紧急联系人" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系人电话" prop="emergencyPhone">
                  <el-input v-model="profileForm.emergencyPhone" placeholder="请输入联系人电话" />
                </el-form-item>
              </el-col>
            </el-row>
            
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
      
      <!-- 右侧：头像和验证状态 -->
      <el-col :span="8">
        <!-- 头像上传 -->
        <el-card class="avatar-card">
          <template #header>
            <span>头像设置</span>
          </template>
          
          <div class="avatar-container">
            <el-upload
              class="avatar-uploader"
              action="/api/student/upload/avatar"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
            >
              <img v-if="avatarUrl" :src="avatarUrl" class="avatar" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <div class="avatar-tips">
              <p>支持 JPG、PNG 格式</p>
              <p>文件大小不超过 2MB</p>
            </div>
          </div>
        </el-card>
        
        <!-- 验证状态 -->
        <el-card class="verification-card">
          <template #header>
            <span>验证状态</span>
          </template>
          
          <div class="verification-item">
            <div class="verification-label">
              <el-icon><User /></el-icon>
              <span>学籍验证</span>
            </div>
            <el-tag :type="verificationStatus.student ? 'success' : 'warning'">
              {{ verificationStatus.student ? '已验证' : '待验证' }}
            </el-tag>
          </div>
          
          <div class="verification-item">
            <div class="verification-label">
              <el-icon><Phone /></el-icon>
              <span>手机验证</span>
            </div>
            <el-tag :type="verificationStatus.phone ? 'success' : 'warning'">
              {{ verificationStatus.phone ? '已验证' : '待验证' }}
            </el-tag>
          </div>
          
          <div class="verification-item">
            <div class="verification-label">
              <el-icon><Message /></el-icon>
              <span>邮箱验证</span>
            </div>
            <el-tag :type="verificationStatus.email ? 'success' : 'warning'">
              {{ verificationStatus.email ? '已验证' : '待验证' }}
            </el-tag>
          </div>
          
          <el-button 
            type="primary" 
            size="small" 
            class="verify-btn" 
            @click="handleVerification"
            v-if="!verificationStatus.student"
          >
            学籍验证
          </el-button>
        </el-card>
        
        <!-- 账户安全 -->
        <el-card class="security-card">
          <template #header>
            <span>账户安全</span>
          </template>
          
          <div class="security-item">
            <div class="security-info">
              <h4>登录密码</h4>
              <p>定期更换密码可以提高账户安全性</p>
            </div>
            <el-button size="small" @click="showPasswordDialog = true">
              修改
            </el-button>
          </div>
          
          <div class="security-item">
            <div class="security-info">
              <h4>最后登录</h4>
              <p>{{ lastLoginInfo }}</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 学籍验证对话框 -->
    <el-dialog v-model="showVerifyDialog" title="学籍验证" width="500px">
      <el-form
        ref="verifyFormRef"
        :model="verifyForm"
        :rules="verifyRules"
        label-width="100px"
      >
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="verifyForm.studentNo" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="verifyForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="verifyForm.phone" placeholder="请输入手机号">
            <template #append>
              <el-button 
                :disabled="verifyCountdown > 0" 
                @click="sendVerifyCode"
                :loading="sendingVerifyCode"
              >
                {{ verifyCountdown > 0 ? `${verifyCountdown}s` : '发送验证码' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="验证码" prop="smsCode">
          <el-input v-model="verifyForm.smsCode" placeholder="请输入短信验证码" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showVerifyDialog = false">取消</el-button>
        <el-button type="primary" :loading="verifying" @click="handleStudentVerify">
          验证
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="400px">
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            placeholder="请输入原密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" :loading="changingPassword" @click="handleChangePassword">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { Plus, User, Phone, Message } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as studentApi from '@/api/student'
import * as authApi from '@/api/auth'
import type { StudentInfo } from '@/types'

const userStore = useUserStore()

// 表单引用
const profileFormRef = ref<FormInstance>()
const verifyFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()

// 编辑模式
const editMode = ref(false)
const saving = ref(false)

// 对话框状态
const showVerifyDialog = ref(false)
const showPasswordDialog = ref(false)
const verifying = ref(false)
const changingPassword = ref(false)
const sendingVerifyCode = ref(false)
const verifyCountdown = ref(0)

// 个人信息表单
const profileForm = reactive<StudentInfo>({
  userId: 0,
  studentNo: '',
  realName: '',
  phone: '',
  email: '',
  gender: undefined,
  birthDate: '',
  schoolName: '',
  college: '',
  major: '',
  className: '',
  grade: '',
  educationLevel: undefined,
  graduationDate: '',
  politicalStatus: '',
  nativePlace: '',
  address: '',
  emergencyContact: '',
  emergencyPhone: '',
  verified: 0
})

// 学籍验证表单
const verifyForm = reactive({
  studentNo: '',
  realName: '',
  phone: '',
  smsCode: ''
})

// 修改密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 原始数据备份
let originalData: StudentInfo = {}

// 表单验证规则
const profileRules: FormRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const verifyRules: FormRules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  smsCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ]
}

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 头像相关
const avatarUrl = ref('')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

// 验证状态
const verificationStatus = reactive({
  student: false,
  phone: false,
  email: false
})

// 最后登录信息
const lastLoginInfo = ref('2024-01-15 14:30:25 (192.168.1.100)')

// 保存个人信息
const handleSave = async () => {
  if (!profileFormRef.value) return
  
  try {
    await profileFormRef.value.validate()
    saving.value = true
    
    await studentApi.updateStudentInfo(profileForm)
    
    ElMessage.success('保存成功')
    editMode.value = false
    
    // 更新备份数据
    originalData = { ...profileForm }
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 取消编辑
const handleCancel = () => {
  // 恢复原始数据
  Object.assign(profileForm, originalData)
  editMode.value = false
}

// 头像上传成功
const handleAvatarSuccess: UploadProps['onSuccess'] = (response) => {
  avatarUrl.value = response.url
  userStore.updateUserInfo({ avatar: response.url })
  ElMessage.success('头像上传成功')
}

// 头像上传前验证
const beforeAvatarUpload: UploadProps['beforeUpload'] = (file) => {
  const isJPGOrPNG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPGOrPNG) {
    ElMessage.error('头像只能是 JPG 或 PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
  }
  return isJPGOrPNG && isLt2M
}

// 处理验证
const handleVerification = () => {
  verifyForm.studentNo = profileForm.studentNo
  verifyForm.realName = profileForm.realName
  verifyForm.phone = profileForm.phone
  showVerifyDialog.value = true
}

// 发送验证码
const sendVerifyCode = async () => {
  if (!verifyForm.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }
  
  try {
    sendingVerifyCode.value = true
    await authApi.sendSmsCode({
      phone: verifyForm.phone,
      type: 2 // 验证类型
    })
    
    ElMessage.success('验证码发送成功')
    
    // 开始倒计时
    verifyCountdown.value = 60
    const timer = setInterval(() => {
      verifyCountdown.value--
      if (verifyCountdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    console.error('发送验证码失败:', error)
  } finally {
    sendingVerifyCode.value = false
  }
}

// 学籍验证
const handleStudentVerify = async () => {
  if (!verifyFormRef.value) return
  
  try {
    await verifyFormRef.value.validate()
    verifying.value = true
    
    await studentApi.verifyStudentInfo(verifyForm)
    
    ElMessage.success('学籍验证成功')
    verificationStatus.student = true
    profileForm.verified = 1
    showVerifyDialog.value = false
  } catch (error) {
    console.error('学籍验证失败:', error)
  } finally {
    verifying.value = false
  }
}

// 修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    changingPassword.value = true
    
    await userStore.changePassword(passwordForm.oldPassword, passwordForm.newPassword)
    
    showPasswordDialog.value = false
    
    // 重置表单
    Object.assign(passwordForm, {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
  } catch (error) {
    console.error('密码修改失败:', error)
  } finally {
    changingPassword.value = false
  }
}

// 加载数据
const loadData = async () => {
  try {
    const data = await studentApi.getStudentInfo()
    Object.assign(profileForm, data)
    originalData = { ...data }
    
    // 设置头像
    avatarUrl.value = userStore.userAvatar
    
    // 设置验证状态
    verificationStatus.student = data.verified === 1
    verificationStatus.phone = !!data.phone
    verificationStatus.email = !!data.email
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
}

.avatar-card {
  margin-bottom: 20px;
  
  .avatar-container {
    text-align: center;
    
    .avatar-uploader {
      .avatar {
        width: 120px;
        height: 120px;
        border-radius: 50%;
        object-fit: cover;
      }
      
      :deep(.el-upload) {
        border: 1px dashed #d9d9d9;
        border-radius: 50%;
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
      
      .avatar-uploader-icon {
        font-size: 28px;
        color: #8c939d;
        width: 120px;
        height: 120px;
        text-align: center;
        line-height: 120px;
      }
    }
    
    .avatar-tips {
      margin-top: 10px;
      
      p {
        margin: 4px 0;
        font-size: 12px;
        color: #999;
      }
    }
  }
}

.verification-card {
  margin-bottom: 20px;
  
  .verification-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .verification-label {
      display: flex;
      align-items: center;
      gap: 8px;
      
      .el-icon {
        color: #409eff;
      }
    }
  }
  
  .verify-btn {
    width: 100%;
    margin-top: 16px;
  }
}

.security-card {
  .security-item {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 16px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .security-info {
      flex: 1;
      
      h4 {
        margin: 0 0 4px 0;
        font-size: 14px;
        color: #333;
      }
      
      p {
        margin: 0;
        font-size: 12px;
        color: #666;
      }
    }
  }
}
</style>