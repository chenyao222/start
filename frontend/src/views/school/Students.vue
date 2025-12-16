<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>学生信息管理</h2>
        <p>管理学生基本信息和学籍状态</p>
      </div>
      <div class="header-right">
        <el-button @click="importStudents">
          <el-icon><Upload /></el-icon>
          批量导入
        </el-button>
        <el-button type="primary" @click="addStudent">
          <el-icon><Plus /></el-icon>
          添加学生
        </el-button>
      </div>
    </div>
    
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
        <el-form-item label="学号/姓名">
          <el-input
            v-model="filterForm.keyword"
            placeholder="请输入学号或姓名"
            style="width: 200px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="学院">
          <el-select v-model="filterForm.college" placeholder="请选择学院" style="width: 150px" clearable>
            <el-option 
              v-for="college in collegeOptions" 
              :key="college.value" 
              :label="college.label" 
              :value="college.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="专业">
          <el-select v-model="filterForm.major" placeholder="请选择专业" style="width: 150px" clearable>
            <el-option 
              v-for="major in majorOptions" 
              :key="major.value" 
              :label="major.label" 
              :value="major.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="年级">
          <el-select v-model="filterForm.grade" placeholder="请选择年级" style="width: 120px" clearable>
            <el-option label="2021级" value="2021" />
            <el-option label="2022级" value="2022" />
            <el-option label="2023级" value="2023" />
            <el-option label="2024级" value="2024" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="学历层次">
          <el-select v-model="filterForm.educationLevel" placeholder="请选择学历" style="width: 120px" clearable>
            <el-option label="专科" :value="1" />
            <el-option label="本科" :value="2" />
            <el-option label="硕士" :value="3" />
            <el-option label="博士" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="认证状态">
          <el-select v-model="filterForm.verified" placeholder="请选择状态" style="width: 120px" clearable>
            <el-option label="未认证" :value="0" />
            <el-option label="已认证" :value="1" />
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
    </el-card>
    
    <!-- 学生列表 -->
    <el-card class="students-card">
      <div class="students-header">
        <div class="header-left">
          <span class="result-count">共 {{ pagination.total }} 名学生</span>
        </div>
        <div class="header-right">
          <el-button @click="exportStudents">
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
        </div>
      </div>
      
      <el-table :data="studentList" style="width: 100%" v-loading="loading">
        <el-table-column type="selection" width="55" />
        
        <el-table-column prop="studentNo" label="学号" width="120" fixed="left">
          <template #default="{ row }">
            <el-link type="primary" @click="viewStudent(row)">{{ row.studentNo }}</el-link>
          </template>
        </el-table-column>
        
        <el-table-column prop="realName" label="姓名" width="100" />
        
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ getGenderText(row.gender) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="college" label="学院" width="150" />
        
        <el-table-column prop="major" label="专业" width="150" />
        
        <el-table-column prop="className" label="班级" width="120" />
        
        <el-table-column prop="grade" label="年级" width="80" />
        
        <el-table-column prop="educationLevel" label="学历层次" width="100">
          <template #default="{ row }">
            {{ getEducationText(row.educationLevel) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="phone" label="联系电话" width="130" />
        
        <el-table-column prop="email" label="邮箱" width="180" />
        
        <el-table-column prop="graduationDate" label="毕业时间" width="120" />
        
        <el-table-column prop="verified" label="认证状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.verified ? 'success' : 'warning'">
              {{ row.verified ? '已认证' : '未认证' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="createdTime" label="注册时间" width="150" />
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewStudent(row)">查看</el-button>
            <el-button size="small" @click="editStudent(row)">编辑</el-button>
            <el-dropdown @command="(command) => handleStudentAction(command, row)">
              <el-button size="small">
                更多
                <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="verify" v-if="!row.verified">认证学籍</el-dropdown-item>
                  <el-dropdown-item command="unverify" v-if="row.verified">取消认证</el-dropdown-item>
                  <el-dropdown-item command="reset-password">重置密码</el-dropdown-item>
                  <el-dropdown-item command="view-resume">查看简历</el-dropdown-item>
                  <el-dropdown-item command="view-applications">申请记录</el-dropdown-item>
                  <el-dropdown-item command="disable" divided>禁用账户</el-dropdown-item>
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
    
    <!-- 学生详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="学生详情" width="80%" top="5vh">
      <div class="student-detail" v-if="currentStudent">
        <div class="detail-header">
          <div class="student-basic">
            <el-avatar :src="currentStudent.avatar" size="large">
              {{ currentStudent.realName && currentStudent.realName.charAt(0) }}
            </el-avatar>
            <div class="basic-info">
              <h2>{{ currentStudent.realName }}</h2>
              <div class="basic-meta">
                <span>学号：{{ currentStudent.studentNo }}</span>
                <span>性别：{{ getGenderText(currentStudent.gender) }}</span>
                <span>年龄：{{ calculateAge(currentStudent.birthDate) }}岁</span>
              </div>
            </div>
          </div>
          <div class="student-status">
            <el-tag :type="currentStudent.verified ? 'success' : 'warning'" size="large">
              {{ currentStudent.verified ? '已认证' : '未认证' }}
            </el-tag>
          </div>
        </div>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="身份证号">{{ currentStudent.idCard || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="出生日期">{{ currentStudent.birthDate || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="政治面貌">{{ currentStudent.politicalStatus || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="籍贯">{{ currentStudent.nativePlace || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="学院">{{ currentStudent.college }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ currentStudent.major }}</el-descriptions-item>
          <el-descriptions-item label="班级">{{ currentStudent.className }}</el-descriptions-item>
          <el-descriptions-item label="年级">{{ currentStudent.grade }}</el-descriptions-item>
          <el-descriptions-item label="学历层次">{{ getEducationText(currentStudent.educationLevel) }}</el-descriptions-item>
          <el-descriptions-item label="毕业时间">{{ currentStudent.graduationDate }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentStudent.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ currentStudent.email }}</el-descriptions-item>
          <el-descriptions-item label="家庭住址" :span="2">{{ currentStudent.address || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="紧急联系人">{{ currentStudent.emergencyContact || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="紧急联系电话">{{ currentStudent.emergencyPhone || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间" :span="2">{{ currentStudent.createdTime }}</el-descriptions-item>
        </el-descriptions>
      </div>
      
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="editStudent(currentStudent)">编辑信息</el-button>
      </template>
    </el-dialog>
    
    <!-- 学生编辑对话框 -->
    <el-dialog 
      v-model="showEditDialog" 
      :title="editMode === 'create' ? '添加学生' : '编辑学生信息'" 
      width="70%"
    >
      <el-form ref="studentFormRef" :model="studentForm" :rules="studentRules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学号" prop="studentNo" required>
              <el-input v-model="studentForm.studentNo" placeholder="请输入学号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="realName" required>
              <el-input v-model="studentForm.realName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender" required>
              <el-select v-model="studentForm.gender" placeholder="请选择性别" style="width: 100%">
                <el-option label="男" :value="1" />
                <el-option label="女" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker
                v-model="studentForm.birthDate"
                type="date"
                placeholder="请选择出生日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="studentForm.idCard" placeholder="请输入身份证号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="政治面貌" prop="politicalStatus">
              <el-select v-model="studentForm.politicalStatus" placeholder="请选择政治面貌" style="width: 100%">
                <el-option label="群众" value="群众" />
                <el-option label="团员" value="团员" />
                <el-option label="党员" value="党员" />
                <el-option label="民主党派" value="民主党派" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学院" prop="college" required>
              <el-select v-model="studentForm.college" placeholder="请选择学院" style="width: 100%">
                <el-option 
                  v-for="college in collegeOptions" 
                  :key="college.value" 
                  :label="college.label" 
                  :value="college.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业" prop="major" required>
              <el-select v-model="studentForm.major" placeholder="请选择专业" style="width: 100%">
                <el-option 
                  v-for="major in majorOptions" 
                  :key="major.value" 
                  :label="major.label" 
                  :value="major.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="班级" prop="className" required>
              <el-input v-model="studentForm.className" placeholder="请输入班级" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年级" prop="grade" required>
              <el-select v-model="studentForm.grade" placeholder="请选择年级" style="width: 100%">
                <el-option label="2021级" value="2021" />
                <el-option label="2022级" value="2022" />
                <el-option label="2023级" value="2023" />
                <el-option label="2024级" value="2024" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学历层次" prop="educationLevel" required>
              <el-select v-model="studentForm.educationLevel" placeholder="请选择学历层次" style="width: 100%">
                <el-option label="专科" :value="1" />
                <el-option label="本科" :value="2" />
                <el-option label="硕士" :value="3" />
                <el-option label="博士" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毕业时间" prop="graduationDate" required>
              <el-date-picker
                v-model="studentForm.graduationDate"
                type="date"
                placeholder="请选择毕业时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone" required>
              <el-input v-model="studentForm.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email" required>
              <el-input v-model="studentForm.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="籍贯" prop="nativePlace">
              <el-input v-model="studentForm.nativePlace" placeholder="请输入籍贯" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="紧急联系人" prop="emergencyContact">
              <el-input v-model="studentForm.emergencyContact" placeholder="请输入紧急联系人" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="紧急联系电话" prop="emergencyPhone">
              <el-input v-model="studentForm.emergencyPhone" placeholder="请输入紧急联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="家庭住址" prop="address">
          <el-input v-model="studentForm.address" placeholder="请输入家庭住址" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSaveStudent">
          {{ editMode === 'create' ? '添加学生' : '保存修改' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 批量导入对话框 -->
    <el-dialog v-model="showImportDialog" title="批量导入学生" width="600px">
      <div class="import-content">
        <el-alert
          title="导入说明"
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <p>1. 请下载模板文件，按照模板格式填写学生信息</p>
          <p>2. 支持 Excel (.xlsx) 格式文件</p>
          <p>3. 单次最多导入 1000 条记录</p>
        </el-alert>
        
        <div class="import-actions">
          <el-button @click="downloadTemplate">
            <el-icon><Download /></el-icon>
            下载模板
          </el-button>
        </div>
        
        <el-upload
          ref="uploadRef"
          class="upload-demo"
          drag
          :action="uploadAction"
          :headers="uploadHeaders"
          :on-success="handleImportSuccess"
          :on-error="handleImportError"
          :before-upload="beforeImportUpload"
          :limit="1"
          accept=".xlsx,.xls"
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">
            将文件拖到此处，或<em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              只能上传 Excel 文件，且不超过 10MB
            </div>
          </template>
        </el-upload>
      </div>
      
      <template #footer>
        <el-button @click="showImportDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { 
  Upload, 
  Plus, 
  Search, 
  Refresh, 
  Download, 
  ArrowDown,
  UploadFilled
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as schoolApi from '@/api/school'
import type { StudentInfo } from '@/types'

const userStore = useUserStore()

// 筛选表单
const filterForm = reactive({
  keyword: '',
  college: '',
  major: '',
  grade: '',
  educationLevel: undefined as number | undefined,
  verified: undefined as number | undefined
})

// 学生列表
const studentList = ref<StudentInfo[]>([])
const loading = ref(false)

// 分页
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 对话框状态
const showDetailDialog = ref(false)
const showEditDialog = ref(false)
const showImportDialog = ref(false)

// 编辑模式
const editMode = ref<'create' | 'edit'>('create')
const saving = ref(false)

// 表单引用
const studentFormRef = ref<FormInstance>()
const uploadRef = ref()

// 当前操作的学生
const currentStudent = ref<StudentInfo | null>(null)

// 学生表单
const studentForm = reactive<StudentInfo>({
  userId: 0,
  studentNo: '',
  realName: '',
  gender: undefined,
  birthDate: '',
  idCard: '',
  politicalStatus: '',
  college: '',
  major: '',
  className: '',
  grade: '',
  educationLevel: undefined,
  graduationDate: '',
  phone: '',
  email: '',
  nativePlace: '',
  address: '',
  emergencyContact: '',
  emergencyPhone: '',
  verified: 0
})

// 表单验证规则
const studentRules: FormRules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  college: [
    { required: true, message: '请选择学院', trigger: 'change' }
  ],
  major: [
    { required: true, message: '请选择专业', trigger: 'change' }
  ],
  className: [
    { required: true, message: '请输入班级', trigger: 'blur' }
  ],
  grade: [
    { required: true, message: '请选择年级', trigger: 'change' }
  ],
  educationLevel: [
    { required: true, message: '请选择学历层次', trigger: 'change' }
  ],
  graduationDate: [
    { required: true, message: '请选择毕业时间', trigger: 'change' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// 学院选项
const collegeOptions = ref([
  { label: '计算机学院', value: '计算机学院' },
  { label: '软件学院', value: '软件学院' },
  { label: '信息学院', value: '信息学院' },
  { label: '经济管理学院', value: '经济管理学院' },
  { label: '外国语学院', value: '外国语学院' }
])

// 专业选项
const majorOptions = computed(() => {
  const majorMap: Record<string, string[]> = {
    '计算机学院': ['计算机科学与技术', '软件工程', '网络工程', '信息安全'],
    '软件学院': ['软件工程', '数字媒体技术', '物联网工程'],
    '信息学院': ['电子信息工程', '通信工程', '自动化'],
    '经济管理学院': ['工商管理', '市场营销', '会计学', '金融学'],
    '外国语学院': ['英语', '日语', '德语']
  }
  
  const majors = majorMap[studentForm.college] || []
  return majors.map(major => ({ label: major, value: major }))
})

// 上传配置
const uploadAction = '/api/school/students/import'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

// 获取性别文本
const getGenderText = (gender: number) => {
  const map: Record<number, string> = {
    1: '男',
    2: '女'
  }
  return map[gender] || '未知'
}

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

// 计算年龄
const calculateAge = (birthDate: string) => {
  if (!birthDate) return '未知'
  const birth = new Date(birthDate)
  const now = new Date()
  const age = now.getFullYear() - birth.getFullYear()
  return age
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  loadStudentList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    keyword: '',
    college: '',
    major: '',
    grade: '',
    educationLevel: undefined,
    verified: undefined
  })
  handleSearch()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadStudentList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadStudentList()
}

// 查看学生详情
const viewStudent = (student: StudentInfo) => {
  currentStudent.value = student
  showDetailDialog.value = true
}

// 添加学生
const addStudent = () => {
  editMode.value = 'create'
  Object.assign(studentForm, {
    userId: 0,
    studentNo: '',
    realName: '',
    gender: undefined,
    birthDate: '',
    idCard: '',
    politicalStatus: '',
    college: '',
    major: '',
    className: '',
    grade: '',
    educationLevel: undefined,
    graduationDate: '',
    phone: '',
    email: '',
    nativePlace: '',
    address: '',
    emergencyContact: '',
    emergencyPhone: '',
    verified: 0
  })
  showEditDialog.value = true
}

// 编辑学生
const editStudent = (student: StudentInfo) => {
  editMode.value = 'edit'
  Object.assign(studentForm, student)
  showEditDialog.value = true
}

// 保存学生
const handleSaveStudent = async () => {
  if (!studentFormRef.value) return
  
  try {
    await studentFormRef.value.validate()
    saving.value = true
    
    if (editMode.value === 'create') {
      await schoolApi.createStudent(studentForm)
      ElMessage.success('学生添加成功')
    } else {
      await schoolApi.updateStudent(studentForm.id!, studentForm)
      ElMessage.success('学生信息修改成功')
    }
    
    showEditDialog.value = false
    loadStudentList()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 处理学生操作
const handleStudentAction = async (command: string, student: StudentInfo) => {
  switch (command) {
    case 'verify':
      await verifyStudent(student)
      break
    case 'unverify':
      await unverifyStudent(student)
      break
    case 'reset-password':
      await resetPassword(student)
      break
    case 'view-resume':
      ElMessage.info('查看简历功能开发中')
      break
    case 'view-applications':
      ElMessage.info('申请记录功能开发中')
      break
    case 'disable':
      await disableStudent(student)
      break
  }
}

// 认证学籍
const verifyStudent = async (student: StudentInfo) => {
  try {
    await ElMessageBox.confirm(`确定要认证学生"${student.realName}"的学籍吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await schoolApi.verifyStudent(student.id!)
    student.verified = 1
    ElMessage.success('学籍认证成功')
  } catch (error) {
    console.error('认证失败:', error)
  }
}

// 取消认证
const unverifyStudent = async (student: StudentInfo) => {
  try {
    await ElMessageBox.confirm(`确定要取消学生"${student.realName}"的学籍认证吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await schoolApi.unverifyStudent(student.id!)
    student.verified = 0
    ElMessage.success('已取消学籍认证')
  } catch (error) {
    console.error('操作失败:', error)
  }
}

// 重置密码
const resetPassword = async (student: StudentInfo) => {
  try {
    await ElMessageBox.confirm(`确定要重置学生"${student.realName}"的密码吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const newPassword = await schoolApi.resetStudentPassword(student.id!)
    
    await ElMessageBox.alert(`新密码：${newPassword}`, '密码重置成功', {
      confirmButtonText: '确定',
      type: 'success'
    })
  } catch (error) {
    console.error('重置密码失败:', error)
  }
}

// 禁用学生
const disableStudent = async (student: StudentInfo) => {
  try {
    await ElMessageBox.confirm(`确定要禁用学生"${student.realName}"的账户吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await schoolApi.disableStudent(student.id!)
    ElMessage.success('账户已禁用')
    loadStudentList()
  } catch (error) {
    console.error('禁用失败:', error)
  }
}

// 批量导入
const importStudents = () => {
  showImportDialog.value = true
}

// 导出学生数据
const exportStudents = () => {
  ElMessage.info('导出功能开发中')
}

// 下载模板
const downloadTemplate = () => {
  const link = document.createElement('a')
  link.href = '/templates/student_import_template.xlsx'
  link.download = '学生信息导入模板.xlsx'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

// 文件上传前验证
const beforeImportUpload = (file: File) => {
  const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' ||
                  file.type === 'application/vnd.ms-excel'
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isExcel) {
    ElMessage.error('只能上传 Excel 文件!')
  }
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB!')
  }
  return isExcel && isLt10M
}

// 导入成功
const handleImportSuccess = (response: any) => {
  ElMessage.success(`导入成功，共导入 ${response.successCount} 条记录`)
  showImportDialog.value = false
  loadStudentList()
}

// 导入失败
const handleImportError = () => {
  ElMessage.error('导入失败')
}

// 加载学生列表
const loadStudentList = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...filterForm
    }
    
    const response = await schoolApi.getStudentList(params)
    studentList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载学生列表失败:', error)
    ElMessage.error('加载学生列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStudentList()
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
  
  .header-right {
    display: flex;
    gap: 12px;
  }
}

.filter-card {
  margin-bottom: 20px;
  
  .filter-form {
    margin-bottom: 0;
  }
}

.students-card {
  .students-header {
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
  }
}

.student-detail {
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
    
    .student-basic {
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
}

.import-content {
  .import-actions {
    margin: 20px 0;
    text-align: center;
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
  
  .students-header {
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
