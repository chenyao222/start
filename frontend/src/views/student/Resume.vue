<template>
  <div class="page-container">
    <div class="resume-header">
      <div class="header-left">
        <h2>简历管理</h2>
        <p>创建和管理您的个人简历</p>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="createResume">
          <el-icon><Plus /></el-icon>
          新建简历
        </el-button>
      </div>
    </div>
    
    <!-- 简历列表 -->
    <div class="resume-list">
      <el-row :gutter="20">
        <el-col v-for="resume in resumeList" :key="resume.id" :span="8">
          <el-card class="resume-card" :class="{ default: resume.isDefault }">
            <div class="resume-info">
              <div class="resume-title">
                <h3>{{ resume.resumeName }}</h3>
                <el-tag v-if="resume.isDefault" type="success" size="small"> 默认简历 </el-tag>
              </div>
              
              <div class="resume-meta">
                <p>更新时间：{{ resume.updatedTime }}</p>
                <p>浏览次数：{{ resume.viewCount }}</p>
                <p>下载次数：{{ resume.downloadCount }}</p>
              </div>
              
              <div class="resume-actions">
                <el-button size="small" @click="editResume(resume)"> 编辑 </el-button>
                <el-button size="small" @click="previewResumeAction(resume)"> 预览 </el-button>
                <el-button size="small" @click="downloadResume(resume)"> 下载PDF </el-button>
                <el-dropdown @command="(command) => handleResumeAction(command, resume)">
                  <el-button size="small">
                    更多
                    <el-icon><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item v-if="!resume.isDefault" command="setDefault"> 设为默认 </el-dropdown-item>
                      <el-dropdown-item command="copy"> 复制简历 </el-dropdown-item>
                      <el-dropdown-item command="delete" divided> 删除简历 </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 简历编辑对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑简历" width="80%" top="5vh">
      <div class="resume-editor">
        <el-form ref="resumeFormRef" :model="currentResume" label-width="120px">
          <el-form-item label="简历名称" required>
            <el-input v-model="currentResume.resumeName" placeholder="请输入简历名称" style="width: 300px" />
          </el-form-item>
          
          <el-form-item label="个人简介">
            <el-input 
              v-model="currentResume.personalSummary" 
              type="textarea" 
              :rows="3" 
              placeholder="请输入个人简介"
            />
          </el-form-item>
          
          <el-form-item label="求职意向">
            <el-input v-model="currentResume.jobIntention" placeholder="请输入求职意向" />
          </el-form-item>
          
          <el-form-item label="期望薪资">
            <el-input v-model="currentResume.expectedSalary" placeholder="如：8K-12K" />
          </el-form-item>
          
          <el-form-item label="期望城市">
            <el-input v-model="currentResume.expectedCity" placeholder="如：北京、上海" />
          </el-form-item>
          
          <el-form-item label="技能标签">
            <el-input v-model="currentResume.skillTags" placeholder="请输入技能标签，用逗号分隔" />
          </el-form-item>
          
          <!-- 工作经历 -->
          <el-form-item label="工作经历">
            <div class="experience-section">
              <div v-for="(exp, index) in workExperiences" :key="index" class="experience-item">
                <el-card>
                  <div class="experience-header">
                    <span>工作经历 {{ index + 1 }}</span>
                    <el-button size="small" type="danger" @click="removeWorkExperience(index)">删除</el-button>
                  </div>
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="公司名称">
                        <el-input v-model="exp.companyName" placeholder="请输入公司名称" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="职位">
                        <el-input v-model="exp.position" placeholder="请输入职位" />
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="开始时间">
                        <el-date-picker v-model="exp.startDate" type="month" placeholder="选择开始时间" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="结束时间">
                        <el-date-picker 
                          v-model="exp.endDate" 
                          type="month" 
                          placeholder="选择结束时间"
                          :disabled="exp.isCurrent"
                        />
                        <el-checkbox v-model="exp.isCurrent" style="margin-left: 10px">至今</el-checkbox>
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-form-item label="工作内容">
                    <el-input v-model="exp.workContent" type="textarea" :rows="3" placeholder="请描述工作内容" />
                  </el-form-item>
                </el-card>
              </div>
              <el-button @click="addWorkExperience" type="dashed" style="width: 100%">
                <el-icon><Plus /></el-icon>
                添加工作经历
              </el-button>
            </div>
          </el-form-item>
          
          <!-- 项目经历 -->
          <el-form-item label="项目经历">
            <div class="experience-section">
              <div v-for="(project, index) in projectExperiences" :key="index" class="experience-item">
                <el-card>
                  <div class="experience-header">
                    <span>项目经历 {{ index + 1 }}</span>
                    <el-button size="small" type="danger" @click="removeProjectExperience(index)">删除</el-button>
                  </div>
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="项目名称">
                        <el-input v-model="project.projectName" placeholder="请输入项目名称" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="担任角色">
                        <el-input v-model="project.role" placeholder="请输入担任角色" />
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="开始时间">
                        <el-date-picker v-model="project.startDate" type="month" placeholder="选择开始时间" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="结束时间">
                        <el-date-picker v-model="project.endDate" type="month" placeholder="选择结束时间" />
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-form-item label="项目描述">
                    <el-input v-model="project.projectDescription" type="textarea" :rows="2" placeholder="请描述项目" />
                  </el-form-item>
                  <el-form-item label="技术栈">
                    <el-input v-model="project.technologies" placeholder="如：Vue、React、Node.js" />
                  </el-form-item>
                </el-card>
              </div>
              <el-button @click="addProjectExperience" type="dashed" style="width: 100%">
                <el-icon><Plus /></el-icon>
                添加项目经历
              </el-button>
            </div>
          </el-form-item>
          
          <!-- 教育经历 -->
          <el-form-item label="教育经历">
            <div class="experience-section">
              <div v-for="(edu, index) in educationExperiences" :key="index" class="experience-item">
                <el-card>
                  <div class="experience-header">
                    <span>教育经历 {{ index + 1 }}</span>
                    <el-button size="small" type="danger" @click="removeEducationExperience(index)">删除</el-button>
                  </div>
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="学校名称">
                        <el-input v-model="edu.schoolName" placeholder="请输入学校名称" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="专业">
                        <el-input v-model="edu.major" placeholder="请输入专业" />
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-row :gutter="20">
                    <el-col :span="8">
                      <el-form-item label="学历">
                        <el-select v-model="edu.degree" placeholder="请选择学历">
                          <el-option label="专科" value="专科" />
                          <el-option label="本科" value="本科" />
                          <el-option label="硕士" value="硕士" />
                          <el-option label="博士" value="博士" />
                        </el-select>
                      </el-form-item>
                    </el-col>
                    <el-col :span="8">
                      <el-form-item label="开始时间">
                        <el-date-picker v-model="edu.startDate" type="month" placeholder="选择开始时间" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="8">
                      <el-form-item label="结束时间">
                        <el-date-picker v-model="edu.endDate" type="month" placeholder="选择结束时间" />
                      </el-form-item>
                    </el-col>
                  </el-row>
                </el-card>
              </div>
              <el-button @click="addEducationExperience" type="dashed" style="width: 100%">
                <el-icon><Plus /></el-icon>
                添加教育经历
              </el-button>
            </div>
          </el-form-item>
          
          <el-form-item label="自我评价">
            <el-input 
              v-model="currentResume.selfEvaluation" 
              type="textarea" 
              :rows="4" 
              placeholder="请输入自我评价"
            />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSaveResume">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 简历预览对话框 -->
    <el-dialog v-model="showPreviewDialog" title="简历预览" width="80%" top="5vh">
      <div class="resume-preview" id="resumePreview">
        <div class="preview-header">
          <h1>{{ previewResume.resumeName }}</h1>
          <div class="basic-info">
            <p><strong>求职意向：</strong>{{ previewResume.jobIntention }}</p>
            <p><strong>期望薪资：</strong>{{ previewResume.expectedSalary }}</p>
            <p><strong>期望城市：</strong>{{ previewResume.expectedCity }}</p>
          </div>
        </div>
        
        <div class="preview-section" v-if="previewResume.personalSummary">
          <h3>个人简介</h3>
          <p>{{ previewResume.personalSummary }}</p>
        </div>
        
        <div class="preview-section" v-if="previewResume.workExperience && previewResume.workExperience.length">
          <h3>工作经历</h3>
          <div v-for="exp in previewResume.workExperience" :key="exp.id" class="experience-item">
            <div class="exp-header">
              <strong>{{ exp.companyName }} - {{ exp.position }}</strong>
              <span class="exp-time">{{ exp.startDate }} 至 {{ exp.isCurrent ? '至今' : exp.endDate }}</span>
            </div>
            <p>{{ exp.workContent }}</p>
          </div>
        </div>
        
        <div class="preview-section" v-if="previewResume.projectExperience && previewResume.projectExperience.length">
          <h3>项目经历</h3>
          <div v-for="project in previewResume.projectExperience" :key="project.id" class="experience-item">
            <div class="exp-header">
              <strong>{{ project.projectName }} - {{ project.role }}</strong>
              <span class="exp-time">{{ project.startDate }} 至 {{ project.endDate }}</span>
            </div>
            <p>{{ project.projectDescription }}</p>
            <p><strong>技术栈：</strong>{{ project.technologies }}</p>
          </div>
        </div>
        
        <div class="preview-section" v-if="previewResume.educationExperience && previewResume.educationExperience.length">
          <h3>教育经历</h3>
          <div v-for="edu in previewResume.educationExperience" :key="edu.id" class="experience-item">
            <div class="exp-header">
              <strong>{{ edu.schoolName }} - {{ edu.major }}</strong>
              <span class="exp-time">{{ edu.startDate }} 至 {{ edu.endDate }}</span>
            </div>
            <p>{{ edu.degree }}</p>
          </div>
        </div>
        
        <div class="preview-section" v-if="previewResume.skillTags">
          <h3>技能标签</h3>
          <div class="skill-tags">
            <el-tag v-for="skill in previewResume.skillTags.split(',')" :key="skill" class="skill-tag">
              {{ skill.trim() }}
            </el-tag>
          </div>
        </div>
        
        <div class="preview-section" v-if="previewResume.selfEvaluation">
          <h3>自我评价</h3>
          <p>{{ previewResume.selfEvaluation }}</p>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showPreviewDialog = false">关闭</el-button>
        <el-button type="primary" @click="exportToPDF">导出PDF</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { Plus, ArrowDown } from '@element-plus/icons-vue'
import * as studentApi from '@/api/student'
import type { ResumeInfo, WorkExperience, ProjectExperience, EducationExperience } from '@/types'

// 对话框状态
const showEditDialog = ref(false)
const showPreviewDialog = ref(false)

// 表单引用
const resumeFormRef = ref<FormInstance>()

// 状态
const saving = ref(false)

// 当前操作的简历
const currentResume = ref<ResumeInfo>({
  studentId: 1,
  resumeName: '',
  personalSummary: '',
  jobIntention: '',
  expectedSalary: '',
  expectedCity: '',
  skillTags: '',
  selfEvaluation: ''
})

const previewResume = ref<ResumeInfo>({} as ResumeInfo)

// 简历列表
const resumeList = ref<ResumeInfo[]>([])

// 经历数据
const workExperiences = ref<WorkExperience[]>([])
const projectExperiences = ref<ProjectExperience[]>([])
const educationExperiences = ref<EducationExperience[]>([])

// 创建简历
const createResume = () => {
  currentResume.value = {
    studentId: 1,
    resumeName: '',
    personalSummary: '',
    jobIntention: '',
    expectedSalary: '',
    expectedCity: '',
    skillTags: '',
    selfEvaluation: ''
  }
  workExperiences.value = []
  projectExperiences.value = []
  educationExperiences.value = []
  showEditDialog.value = true
}

// 编辑简历
const editResume = async (resume: ResumeInfo) => {
  try {
    const data = await studentApi.getResumeDetail(resume.id!)
    currentResume.value = data
    workExperiences.value = data.workExperience || []
    projectExperiences.value = data.projectExperience || []
    educationExperiences.value = data.educationExperience || []
    showEditDialog.value = true
  } catch (error) {
    console.error('获取简历详情失败:', error)
  }
}

// 预览简历
const previewResumeAction = (resume: ResumeInfo) => {
  previewResume.value = resume
  showPreviewDialog.value = true
}

// 下载简历
const downloadResume = async (resume: ResumeInfo) => {
  try {
    await studentApi.downloadResume(resume.id!, 'pdf')
    ElMessage.success('简历下载成功')
  } catch (error) {
    console.error('简历下载失败:', error)
  }
}

// 处理简历操作
const handleResumeAction = async (command: string, resume: ResumeInfo) => {
  switch (command) {
    case 'setDefault':
      await setDefaultResume(resume)
      break
    case 'copy':
      await copyResume(resume)
      break
    case 'delete':
      await deleteResume(resume)
      break
  }
}

// 设为默认简历
const setDefaultResume = async (resume: ResumeInfo) => {
  try {
    await studentApi.setDefaultResume(resume.id!)
    
    // 更新本地数据
    resumeList.value.forEach((item) => {
      item.isDefault = item.id === resume.id ? 1 : 0
    })
    
    ElMessage.success('设置成功')
  } catch (error) {
    console.error('设置失败:', error)
  }
}

// 复制简历
const copyResume = async (resume: ResumeInfo) => {
  try {
    const newResume: ResumeInfo = {
      ...resume,
      resumeName: `${resume.resumeName} - 副本`,
      isDefault: 0
    }
    delete newResume.id
    
    const created = await studentApi.createResume(newResume)
    resumeList.value.unshift(created)
    ElMessage.success('复制成功')
  } catch (error) {
    console.error('复制失败:', error)
  }
}

// 删除简历
const deleteResume = async (resume: ResumeInfo) => {
  try {
    await ElMessageBox.confirm('确定要删除这份简历吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await studentApi.deleteResume(resume.id!)
    
    // 更新本地数据
    const index = resumeList.value.findIndex((item) => item.id === resume.id)
    if (index > -1) {
      resumeList.value.splice(index, 1)
    }
    
    ElMessage.success('删除成功')
  } catch (error) {
    console.error('删除失败:', error)
  }
}

// 添加工作经历
const addWorkExperience = () => {
  workExperiences.value.push({
    companyName: '',
    position: '',
    startDate: '',
    endDate: '',
    isCurrent: false,
    workContent: ''
  })
}

// 删除工作经历
const removeWorkExperience = (index: number) => {
  workExperiences.value.splice(index, 1)
}

// 添加项目经历
const addProjectExperience = () => {
  projectExperiences.value.push({
    projectName: '',
    role: '',
    startDate: '',
    endDate: '',
    projectDescription: '',
    technologies: ''
  })
}

// 删除项目经历
const removeProjectExperience = (index: number) => {
  projectExperiences.value.splice(index, 1)
}

// 添加教育经历
const addEducationExperience = () => {
  educationExperiences.value.push({
    schoolName: '',
    major: '',
    degree: '',
    startDate: '',
    endDate: ''
  })
}

// 删除教育经历
const removeEducationExperience = (index: number) => {
  educationExperiences.value.splice(index, 1)
}

// 保存简历
const handleSaveResume = async () => {
  try {
    saving.value = true
    
    const resumeData = {
      ...currentResume.value,
      workExperience: workExperiences.value,
      projectExperience: projectExperiences.value,
      educationExperience: educationExperiences.value
    }
    
    if (currentResume.value.id) {
      await studentApi.updateResume(currentResume.value.id, resumeData)
      ElMessage.success('保存成功')
    } else {
      const created = await studentApi.createResume(resumeData)
      resumeList.value.unshift(created)
      ElMessage.success('创建成功')
    }
    
    showEditDialog.value = false
    loadResumeList()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 导出PDF
const exportToPDF = async () => {
  try {
    // 使用html2canvas和jsPDF导出PDF
    const html2canvas = (await import('html2canvas')).default
    const jsPDF = (await import('jspdf')).default
    
    const element = document.getElementById('resumePreview')
    if (!element) return
    
    const canvas = await html2canvas(element)
    const imgData = canvas.toDataURL('image/png')
    
    const pdf = new jsPDF()
    const imgWidth = 210
    const pageHeight = 295
    const imgHeight = (canvas.height * imgWidth) / canvas.width
    let heightLeft = imgHeight
    
    let position = 0
    
    pdf.addImage(imgData, 'PNG', 0, position, imgWidth, imgHeight)
    heightLeft -= pageHeight
    
    while (heightLeft >= 0) {
      position = heightLeft - imgHeight
      pdf.addPage()
      pdf.addImage(imgData, 'PNG', 0, position, imgWidth, imgHeight)
      heightLeft -= pageHeight
    }
    
    pdf.save(`${previewResume.value.resumeName}.pdf`)
    ElMessage.success('PDF导出成功')
  } catch (error) {
    console.error('PDF导出失败:', error)
    ElMessage.error('PDF导出失败')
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
  loadResumeList()
})
</script>

<style lang="scss" scoped>
.resume-header {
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

.resume-list {
  .resume-card {
    margin-bottom: 20px;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }
    
    &.default {
      border: 2px solid #67c23a;
    }
    
    .resume-info {
      .resume-title {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
        
        h3 {
          margin: 0;
          font-size: 16px;
          color: #333;
        }
      }
      
      .resume-meta {
        margin-bottom: 16px;
        
        p {
          margin: 4px 0;
          font-size: 12px;
          color: #666;
        }
      }
      
      .resume-actions {
        display: flex;
        gap: 8px;
        flex-wrap: wrap;
      }
    }
  }
}

.resume-editor {
  max-height: 60vh;
  overflow-y: auto;
  
  .experience-section {
    .experience-item {
      margin-bottom: 16px;
      
      .experience-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
        font-weight: 600;
      }
    }
  }
}

.resume-preview {
  max-height: 60vh;
  overflow-y: auto;
  padding: 20px;
  background: #fff;
  
  .preview-header {
    text-align: center;
    margin-bottom: 30px;
    border-bottom: 2px solid #409eff;
    padding-bottom: 20px;
    
    h1 {
      margin: 0 0 16px 0;
      color: #333;
    }
    
    .basic-info {
      display: flex;
      justify-content: center;
      gap: 30px;
      
      p {
        margin: 0;
        color: #666;
      }
    }
  }
  
  .preview-section {
    margin-bottom: 24px;
    
    h3 {
      color: #409eff;
      border-bottom: 1px solid #e4e7ed;
      padding-bottom: 8px;
      margin-bottom: 16px;
    }
    
    .experience-item {
      margin-bottom: 16px;
      
      .exp-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;
        
        .exp-time {
          color: #999;
          font-size: 14px;
        }
      }
    }
    
    .skill-tags {
      .skill-tag {
        margin-right: 8px;
        margin-bottom: 8px;
      }
    }
  }
}

@media (max-width: 768px) {
  .resume-list {
    .el-col {
      span: 24;
    }
  }
  
  .preview-header .basic-info {
    flex-direction: column;
    gap: 10px;
  }
}
</style>