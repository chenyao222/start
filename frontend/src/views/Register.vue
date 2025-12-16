<template>
  <div class="register-container">
    <div class="register-box">
      <div class="register-header">
        <h2>用户注册</h2>
        <p>请选择您的用户类型并填写相关信息</p>
      </div>
      
      <!-- 用户类型选择 -->
      <div class="user-type-selector">
        <div
          v-for="type in userTypes"
          :key="type.value"
          class="type-option"
          :class="{ active: registerForm.userType === type.value }"
          @click="registerForm.userType = type.value"
        >
          <el-icon>
            <component :is="type.icon" />
          </el-icon>
          <span>{{ type.label }}</span>
        </div>
      </div>
      
      <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" class="register-form">
        <el-form-item prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入用户名" size="large" prefix-icon="User" />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请确认密码"
            size="large"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item prop="phone">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号" size="large" prefix-icon="Phone">
            <template #append>
              <el-button 
                :disabled="smsCountdown > 0" 
                @click="sendSmsCode"
                :loading="sendingSms"
              >
                {{ smsCountdown > 0 ? `${smsCountdown}s` : '发送验证码' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item prop="smsCode">
          <el-input v-model="registerForm.smsCode" placeholder="请输入短信验证码" size="large" prefix-icon="Message" />
        </el-form-item>
        
        <el-form-item prop="email">
          <el-input v-model="registerForm.email" placeholder="请输入邮箱" size="large" prefix-icon="Message" />
        </el-form-item>
        
        <!-- 学生特有字段 -->
        <template v-if="registerForm.userType === 1">
          <el-form-item prop="studentNo">
            <el-input v-model="registerForm.studentNo" placeholder="请输入学号" size="large" prefix-icon="Postcard" />
          </el-form-item>
          <el-form-item prop="realName">
            <el-input v-model="registerForm.realName" placeholder="请输入真实姓名" size="large" prefix-icon="User" />
          </el-form-item>
        </template>
        
        <!-- 企业特有字段 -->
        <template v-if="registerForm.userType === 2">
          <el-form-item prop="companyName">
            <el-input
              v-model="registerForm.companyName"
              placeholder="请输入企业名称"
              size="large"
              prefix-icon="OfficeBuilding"
            />
          </el-form-item>
        </template>
        
        <el-form-item>
          <div class="agreement">
            <el-checkbox v-model="registerForm.agreement"> 我已阅读并同意 </el-checkbox>
            <el-link type="primary" :underline="false"> 《用户协议》 </el-link>
            和
            <el-link type="primary" :underline="false"> 《隐私政策》 </el-link>
          </div>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" class="register-btn" @click="handleRegister">
            注册
          </el-button>
        </el-form-item>
        
        <el-form-item>
          <div class="login-link">
            已有账号？
            <el-link type="primary" :underline="false" @click="$router.push('/login')"> 立即登录 </el-link>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, OfficeBuilding, School, Setting } from '@element-plus/icons-vue'
import * as authApi from '@/api/auth'
import type { RegisterRequest } from '@/types'

const router = useRouter()

const registerFormRef = ref<FormInstance>()
const loading = ref(false)
const sendingSms = ref(false)
const smsCountdown = ref(0)

// 用户类型选项
const userTypes = [
  { value: 1, label: '学生', icon: User },
  { value: 2, label: '企业', icon: OfficeBuilding },
  { value: 3, label: '学校管理员', icon: School },
  { value: 4, label: '系统管理员', icon: Setting }
]

// 注册表单
const registerForm = reactive<RegisterRequest>({
  userType: 1,
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  smsCode: '',
  email: '',
  studentNo: '',
  realName: '',
  companyName: '',
  agreement: false
})

// 表单验证规则
const registerRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  smsCode: [
    { required: true, message: '请输入短信验证码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }]
}

// 发送短信验证码
const sendSmsCode = async () => {
  if (!registerForm.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }
  
  if (!/^1[3-9]\d{9}$/.test(registerForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  
  try {
    sendingSms.value = true
    await authApi.sendSmsCode({
      phone: registerForm.phone,
      type: 1 // 注册验证码
    })
    
    ElMessage.success('验证码发送成功')
    
    // 开始倒计时
    smsCountdown.value = 60
    const timer = setInterval(() => {
      smsCountdown.value--
      if (smsCountdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    console.error('发送验证码失败:', error)
  } finally {
    sendingSms.value = false
  }
}

// 处理注册
const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  if (!registerForm.agreement) {
    ElMessage.warning('请先同意用户协议和隐私政策')
    return
  }
  
  try {
    await registerFormRef.value.validate()
    loading.value = true
    
    // 先验证短信验证码
    await authApi.verifySmsCode({
      phone: registerForm.phone,
      code: registerForm.smsCode,
      type: 1
    })
    
    // 执行注册
    await authApi.register(registerForm)
    
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.register-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.register-box {
  width: 100%;
  max-width: 450px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
  
  h2 {
    color: #333;
    font-size: 28px;
    font-weight: 600;
    margin-bottom: 8px;
  }
  
  p {
    color: #666;
    font-size: 14px;
  }
}

.user-type-selector {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 30px;
  
  .type-option {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16px 12px;
    border: 2px solid #e4e7ed;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      border-color: #409eff;
    }
    
    &.active {
      border-color: #409eff;
      background-color: #f0f9ff;
      color: #409eff;
    }
    
    .el-icon {
      font-size: 24px;
      margin-bottom: 8px;
    }
    
    span {
      font-size: 14px;
      font-weight: 500;
    }
  }
}

.register-form {
  .agreement {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 14px;
    color: #666;
  }
  
  .register-btn {
    width: 100%;
    height: 48px;
    font-size: 16px;
    font-weight: 600;
  }
  
  .login-link {
    text-align: center;
    color: #666;
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .register-box {
    padding: 30px 20px;
  }
  
  .register-header h2 {
    font-size: 24px;
  }
  
  .user-type-selector {
    grid-template-columns: 1fr;
  }
}
</style>