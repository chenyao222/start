<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>模拟面试练习</h2>
        <p>提升面试技能，增强求职竞争力</p>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="startRandomPractice">
          <el-icon><VideoPlay /></el-icon>
          随机练习
        </el-button>
      </div>
    </div>
    
    <!-- 练习统计 -->
    <div class="practice-stats">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.totalPractices }}</div>
              <div class="stat-label">总练习次数</div>
            </div>
            <el-icon class="stat-icon"><TrendCharts /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.totalQuestions }}</div>
              <div class="stat-label">练习题目数</div>
            </div>
            <el-icon class="stat-icon"><Document /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.averageScore }}%</div>
              <div class="stat-label">平均得分</div>
            </div>
            <el-icon class="stat-icon"><Trophy /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.practiceHours }}h</div>
              <div class="stat-label">练习时长</div>
            </div>
            <el-icon class="stat-icon"><Timer /></el-icon>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 题库分类 -->
    <el-card class="categories-card">
      <template #header>
        <span>题库分类</span>
      </template>
      
      <div class="categories-grid">
        <div 
          v-for="category in questionCategories" 
          :key="category.id" 
          class="category-item"
          @click="selectCategory(category)"
        >
          <div class="category-icon">
            <el-icon>
              <User v-if="category.icon === 'User'" />
              <Monitor v-else-if="category.icon === 'Monitor'" />
              <ChatDotRound v-else-if="category.icon === 'ChatDotRound'" />
              <Setting v-else-if="category.icon === 'Setting'" />
              <Suitcase v-else />
            </el-icon>
          </div>
          <div class="category-info">
            <h4>{{ category.name }}</h4>
            <p>{{ category.description }}</p>
            <div class="category-stats">
              <span>{{ category.questionCount }} 道题目</span>
              <span>{{ category.practiceCount }} 次练习</span>
            </div>
          </div>
          <div class="category-action">
            <el-button size="small" type="primary">开始练习</el-button>
          </div>
        </div>
      </div>
    </el-card>
    
    <!-- 练习记录 -->
    <el-card class="records-card">
      <template #header>
        <div class="card-header">
          <span>练习记录</span>
          <el-button type="text" @click="showAllRecords = !showAllRecords">
            {{ showAllRecords ? '收起' : '查看全部' }}
          </el-button>
        </div>
      </template>
      
      <div class="records-list">
        <div 
          v-for="record in displayRecords" 
          :key="record.id" 
          class="record-item"
          @click="viewRecordDetail(record)"
        >
          <div class="record-info">
            <div class="record-title">
              <h4>{{ record.categoryName }}</h4>
              <el-tag :type="getScoreType(record.score)" size="small">
                {{ record.score }}分
              </el-tag>
            </div>
            <div class="record-meta">
              <span>{{ record.questionCount }} 道题目</span>
              <span>用时 {{ record.duration }} 分钟</span>
              <span>{{ record.createdTime }}</span>
            </div>
          </div>
          <div class="record-progress">
            <el-progress 
              :percentage="record.score" 
              :color="getScoreColor(record.score)"
              :show-text="false"
              :stroke-width="6"
            />
          </div>
        </div>
        
        <el-empty v-if="practiceRecords.length === 0" description="暂无练习记录" />
      </div>
    </el-card>
    
    <!-- 练习对话框 -->
    <el-dialog 
      v-model="showPracticeDialog" 
      :title="(currentCategory && currentCategory.name ? currentCategory.name : '未知分类') + ' - 模拟面试'"
      width="80%" 
      top="5vh"
      :close-on-click-modal="false"
    >
      <div class="practice-container" v-if="currentPractice">
        <!-- 练习头部 -->
        <div class="practice-header">
          <div class="practice-info">
            <span>第 {{ currentQuestionIndex + 1 }} / {{ currentPractice.questions.length }} 题</span>
            <span class="separator">|</span>
            <span>{{ currentCategory && currentCategory.name }}</span>
          </div>
          <div class="practice-timer">
            <el-icon><Timer /></el-icon>
            <span>{{ formatTime(practiceTimer) }}</span>
          </div>
        </div>
        
        <!-- 进度条 -->
        <el-progress 
          :percentage="practiceProgress" 
          :show-text="false"
          :stroke-width="8"
          class="practice-progress"
        />
        
        <!-- 题目内容 -->
        <div class="question-content">
          <div class="question-title">
            <h3>{{ currentQuestion && currentQuestion.title }}</h3>
            <el-tag v-if="currentQuestion && currentQuestion.difficulty" :type="getDifficultyType(currentQuestion.difficulty)">
              {{ getDifficultyText(currentQuestion.difficulty) }}
            </el-tag>
          </div>
          
          <div class="question-description">
            {{ currentQuestion && currentQuestion.description }}
          </div>
          
          <div class="question-tips" v-if="currentQuestion && currentQuestion.tips">
            <div class="tips-title">
              <el-icon><InfoFilled /></el-icon>
              <span>答题提示</span>
            </div>
            <div class="tips-content">{{ currentQuestion && currentQuestion.tips }}</div>
          </div>
        </div>
        
        <!-- 答题区域 -->
        <div class="answer-section">
          <div class="answer-title">
            <span>您的回答：</span>
            <span class="word-count">{{ currentAnswer.length }}/1000</span>
          </div>
          <el-input
            v-model="currentAnswer"
            type="textarea"
            :rows="8"
            placeholder="请输入您的回答..."
            maxlength="1000"
            show-word-limit
            class="answer-input"
          />
        </div>
        
        <!-- 操作按钮 -->
        <div class="practice-actions">
          <div class="action-left">
            <el-button @click="showHint" v-if="currentQuestion && currentQuestion.hint">
              <el-icon><QuestionFilled /></el-icon>
              查看提示
            </el-button>
          </div>
          <div class="action-right">
            <el-button @click="skipQuestion" v-if="currentQuestionIndex < currentPractice.questions.length - 1">
              跳过
            </el-button>
            <el-button 
              type="primary" 
              @click="nextQuestion"
              :disabled="!currentAnswer.trim()"
            >
              {{ currentPractice && currentQuestionIndex < currentPractice.questions.length - 1 ? '下一题' : '完成练习' }}
            </el-button>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="exitPractice">退出练习</el-button>
      </template>
    </el-dialog>
    
    <!-- 练习结果对话框 -->
    <el-dialog v-model="showResultDialog" title="练习结果" width="600px" :close-on-click-modal="false">
      <div class="result-container" v-if="practiceResult">
        <div class="result-header">
          <div class="result-score">
            <div class="score-circle">
              <el-progress 
                type="circle" 
                :percentage="practiceResult.totalScore" 
                :color="getScoreColor(practiceResult.totalScore)"
                :width="120"
              >
                <template #default="{ percentage }">
                  <span class="score-text">{{ percentage }}分</span>
                </template>
              </el-progress>
            </div>
            <div class="score-info">
              <h3>练习完成！</h3>
              <p>{{ getScoreComment(practiceResult.totalScore) }}</p>
            </div>
          </div>
        </div>
        
        <div class="result-stats">
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-value">{{ practiceResult.totalQuestions }}</div>
                <div class="stat-label">总题数</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-value">{{ practiceResult.answeredQuestions }}</div>
                <div class="stat-label">已答题数</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-value">{{ Math.floor(practiceResult.duration / 60) }}分钟</div>
                <div class="stat-label">用时</div>
              </div>
            </el-col>
          </el-row>
        </div>
        
        <div class="result-suggestions" v-if="practiceResult.suggestions && practiceResult.suggestions.length">
          <h4>改进建议</h4>
          <ul>
            <li v-for="suggestion in practiceResult.suggestions" :key="suggestion">
              {{ suggestion }}
            </li>
          </ul>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showResultDialog = false">关闭</el-button>
        <el-button type="primary" @click="startNewPractice">再次练习</el-button>
      </template>
    </el-dialog>
    
    <!-- 练习记录详情对话框 -->
    <el-dialog v-model="showRecordDetailDialog" title="练习详情" width="70%">
      <div class="record-detail" v-if="currentRecord">
        <div class="detail-header">
          <h3>{{ currentRecord.categoryName }}</h3>
          <div class="detail-meta">
            <el-tag :type="getScoreType(currentRecord.score)">{{ currentRecord.score }}分</el-tag>
            <span>{{ currentRecord.createdTime }}</span>
          </div>
        </div>
        
        <div class="detail-questions">
          <div v-for="(question, index) in currentRecord.questions" :key="index" class="question-detail">
            <div class="question-header">
              <span class="question-number">第{{ index + 1 }}题</span>
              <span class="question-score">{{ question.score }}分</span>
            </div>
            <div class="question-title">{{ question.title }}</div>
            <div class="question-answer">
              <div class="answer-label">您的回答：</div>
              <div class="answer-content">{{ question.answer || '未回答' }}</div>
            </div>
            <div class="question-feedback" v-if="question.feedback">
              <div class="feedback-label">评价反馈：</div>
              <div class="feedback-content">{{ question.feedback }}</div>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showRecordDetailDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  VideoPlay, 
  TrendCharts, 
  Document, 
  Trophy, 
  Timer,
  InfoFilled,
  QuestionFilled,
  User,
  Suitcase,
  Monitor,
  ChatDotRound,
  Setting
} from '@element-plus/icons-vue'
import * as studentApi from '@/api/student'
import type { QuestionCategory, PracticeSession, PracticeRecord, Question, PracticeResult } from '@/types'

// 练习统计
const stats = reactive({
  totalPractices: 0,
  totalQuestions: 0,
  averageScore: 0,
  practiceHours: 0
})

// 题库分类
const questionCategories = ref<QuestionCategory[]>([
  {
    id: 1,
    name: '通用面试题',
    description: '适用于各类岗位的基础面试问题',
    icon: 'User',
    questionCount: 50,
    practiceCount: 120
  },
  {
    id: 2,
    name: '技术面试题',
    description: '针对技术岗位的专业面试问题',
    icon: 'Monitor',
    questionCount: 80,
    practiceCount: 95
  },
  {
    id: 3,
    name: '行为面试题',
    description: '考察个人品格和工作态度的问题',
    icon: 'ChatDotRound',
    questionCount: 40,
    practiceCount: 75
  },
  {
    id: 4,
    name: '管理面试题',
    description: '适用于管理岗位的领导力面试问题',
    icon: 'Setting',
    questionCount: 30,
    practiceCount: 45
  },
  {
    id: 5,
    name: '销售面试题',
    description: '针对销售岗位的专业面试问题',
    icon: 'Suitcase',
    questionCount: 35,
    practiceCount: 60
  }
])

// 练习记录
const practiceRecords = ref<PracticeRecord[]>([])
const showAllRecords = ref(false)

// 显示的记录（前5条或全部）
const displayRecords = computed(() => {
  return showAllRecords.value ? practiceRecords.value : practiceRecords.value.slice(0, 5)
})

// 对话框状态
const showPracticeDialog = ref(false)
const showResultDialog = ref(false)
const showRecordDetailDialog = ref(false)

// 当前练习相关
const currentCategory = ref<QuestionCategory | null>(null)
const currentPractice = ref<PracticeSession | null>(null)
const currentQuestionIndex = ref(0)
const currentAnswer = ref('')
const practiceTimer = ref(0)
const practiceResult = ref<PracticeResult | null>(null)
const currentRecord = ref<PracticeRecord | null>(null)

// 计时器
let timerInterval: number | null = null

// 当前题目
const currentQuestion = computed(() => {
  if (!currentPractice.value || currentQuestionIndex.value >= currentPractice.value.questions.length) {
    return null
  }
  return currentPractice.value.questions[currentQuestionIndex.value]
})

// 练习进度
const practiceProgress = computed(() => {
  if (!currentPractice.value) return 0
  return Math.round((currentQuestionIndex.value / currentPractice.value.questions.length) * 100)
})

// 格式化时间
const formatTime = (seconds: number) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

// 获取难度类型
const getDifficultyType = (difficulty: number) => {
  const map: Record<number, string> = {
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return map[difficulty] || 'info'
}

// 获取难度文本
const getDifficultyText = (difficulty: number) => {
  const map: Record<number, string> = {
    1: '简单',
    2: '中等',
    3: '困难'
  }
  return map[difficulty] || '未知'
}

// 获取分数类型
const getScoreType = (score: number) => {
  if (score >= 90) return 'success'
  if (score >= 70) return 'warning'
  return 'danger'
}

// 获取分数颜色
const getScoreColor = (score: number) => {
  if (score >= 90) return '#67c23a'
  if (score >= 70) return '#e6a23c'
  return '#f56c6c'
}

// 获取分数评价
const getScoreComment = (score: number) => {
  if (score >= 90) return '表现优秀！继续保持！'
  if (score >= 80) return '表现良好，还有提升空间'
  if (score >= 70) return '表现一般，需要加强练习'
  return '需要更多练习来提升面试技能'
}

// 开始随机练习
const startRandomPractice = () => {
  const randomCategory = questionCategories.value[Math.floor(Math.random() * questionCategories.value.length)]
  selectCategory(randomCategory)
}

// 选择分类开始练习
const selectCategory = async (category: QuestionCategory) => {
  try {
    currentCategory.value = category
    
    // 获取该分类的题目
    const questions = await studentApi.getQuestionsByCategory(category.id)
    
    currentPractice.value = {
      id: Date.now(),
      categoryId: category.id,
      categoryName: category.name,
      questions: questions.slice(0, 10), // 限制10道题
      startTime: new Date().toISOString(),
      answers: []
    }
    
    currentQuestionIndex.value = 0
    currentAnswer.value = ''
    practiceTimer.value = 0
    
    showPracticeDialog.value = true
    startTimer()
  } catch (error) {
    console.error('获取题目失败:', error)
    ElMessage.error('获取题目失败')
  }
}

// 开始计时
const startTimer = () => {
  timerInterval = window.setInterval(() => {
    practiceTimer.value++
  }, 1000)
}

// 停止计时
const stopTimer = () => {
  if (timerInterval) {
    window.clearInterval(timerInterval)
    timerInterval = null
  }
}

// 显示提示
const showHint = () => {
  if (currentQuestion.value && currentQuestion.value.hint) {
    ElMessage.info(currentQuestion.value.hint)
  }
}

// 跳过题目
const skipQuestion = () => {
  nextQuestion()
}

// 下一题
const nextQuestion = () => {
  if (!currentPractice.value) return
  
  // 保存当前答案
  currentPractice.value.answers.push({
    questionId: currentQuestion.value!.id,
    answer: currentAnswer.value.trim(),
    timeSpent: 60 // 假设每题60秒
  })
  
  if (currentQuestionIndex.value < currentPractice.value.questions.length - 1) {
    // 下一题
    currentQuestionIndex.value++
    currentAnswer.value = ''
  } else {
    // 完成练习
    finishPractice()
  }
}

// 完成练习
const finishPractice = async () => {
  if (!currentPractice.value) return
  
  stopTimer()
  
  try {
    // 提交练习结果
    const result = await studentApi.submitPracticeSession({
      ...currentPractice.value,
      endTime: new Date().toISOString(),
      duration: practiceTimer.value
    })
    
    practiceResult.value = result
    showPracticeDialog.value = false
    showResultDialog.value = true
    
    // 刷新统计和记录
    loadStats()
    loadPracticeRecords()
  } catch (error) {
    console.error('提交练习失败:', error)
    ElMessage.error('提交练习失败')
  }
}

// 退出练习
const exitPractice = async () => {
  try {
    await ElMessageBox.confirm('确定要退出当前练习吗？进度将不会保存。', '确认退出', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    stopTimer()
    showPracticeDialog.value = false
    currentPractice.value = null
  } catch (error) {
    // 用户取消
  }
}

// 开始新练习
const startNewPractice = () => {
  showResultDialog.value = false
  if (currentCategory.value) {
    selectCategory(currentCategory.value)
  }
}

// 查看记录详情
const viewRecordDetail = async (record: PracticeRecord) => {
  try {
    const detail = await studentApi.getPracticeRecordDetail(record.id!)
    currentRecord.value = detail
    showRecordDetailDialog.value = true
  } catch (error) {
    console.error('获取练习详情失败:', error)
    ElMessage.error('获取练习详情失败')
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const data = await studentApi.getPracticeStats()
    Object.assign(stats, data)
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载练习记录
const loadPracticeRecords = async () => {
  try {
    const records = await studentApi.getPracticeRecords({ current: 1, size: 20 })
    practiceRecords.value = records.records
  } catch (error) {
    console.error('加载练习记录失败:', error)
  }
}

onMounted(() => {
  loadStats()
  loadPracticeRecords()
})

onUnmounted(() => {
  stopTimer()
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

.practice-stats {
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

.categories-card {
  margin-bottom: 24px;
  
  .categories-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
    gap: 16px;
    
    .category-item {
      display: flex;
      align-items: center;
      padding: 20px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        border-color: #409eff;
        box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
      }
      
      .category-icon {
        margin-right: 16px;
        
        .el-icon {
          font-size: 32px;
          color: #409eff;
        }
      }
      
      .category-info {
        flex: 1;
        
        h4 {
          margin: 0 0 8px 0;
          color: #333;
        }
        
        p {
          margin: 0 0 8px 0;
          color: #666;
          font-size: 14px;
        }
        
        .category-stats {
          display: flex;
          gap: 16px;
          font-size: 12px;
          color: #999;
        }
      }
      
      .category-action {
        margin-left: 16px;
      }
    }
  }
}

.records-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .records-list {
    .record-item {
      display: flex;
      align-items: center;
      padding: 16px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      margin-bottom: 12px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        border-color: #409eff;
        box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
      }
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .record-info {
        flex: 1;
        
        .record-title {
          display: flex;
          align-items: center;
          gap: 12px;
          margin-bottom: 8px;
          
          h4 {
            margin: 0;
            color: #333;
          }
        }
        
        .record-meta {
          display: flex;
          gap: 16px;
          font-size: 14px;
          color: #666;
        }
      }
      
      .record-progress {
        width: 120px;
        margin-left: 16px;
      }
    }
  }
}

.practice-container {
  .practice-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    .practice-info {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      color: #666;
      
      .separator {
        color: #ddd;
      }
    }
    
    .practice-timer {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 16px;
      font-weight: 600;
      color: #409eff;
    }
  }
  
  .practice-progress {
    margin-bottom: 24px;
  }
  
  .question-content {
    margin-bottom: 24px;
    
    .question-title {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 16px;
      
      h3 {
        margin: 0;
        color: #333;
        flex: 1;
      }
    }
    
    .question-description {
      font-size: 16px;
      line-height: 1.6;
      color: #666;
      margin-bottom: 16px;
    }
    
    .question-tips {
      background: #f0f9ff;
      border: 1px solid #b3d8ff;
      border-radius: 4px;
      padding: 12px;
      
      .tips-title {
        display: flex;
        align-items: center;
        gap: 6px;
        font-weight: 500;
        color: #409eff;
        margin-bottom: 8px;
      }
      
      .tips-content {
        color: #666;
        line-height: 1.5;
      }
    }
  }
  
  .answer-section {
    margin-bottom: 24px;
    
    .answer-title {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      
      .word-count {
        font-size: 12px;
        color: #999;
      }
    }
    
    .answer-input {
      :deep(.el-textarea__inner) {
        font-size: 14px;
        line-height: 1.6;
      }
    }
  }
  
  .practice-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .action-right {
      display: flex;
      gap: 12px;
    }
  }
}

.result-container {
  .result-header {
    text-align: center;
    margin-bottom: 32px;
    
    .result-score {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 24px;
      
      .score-circle {
        .score-text {
          font-size: 18px;
          font-weight: 600;
        }
      }
      
      .score-info {
        text-align: left;
        
        h3 {
          margin: 0 0 8px 0;
          color: #333;
        }
        
        p {
          margin: 0;
          color: #666;
        }
      }
    }
  }
  
  .result-stats {
    margin-bottom: 24px;
    
    .stat-item {
      text-align: center;
      
      .stat-value {
        font-size: 24px;
        font-weight: 600;
        color: #409eff;
        margin-bottom: 4px;
      }
      
      .stat-label {
        font-size: 14px;
        color: #666;
      }
    }
  }
  
  .result-suggestions {
    h4 {
      margin: 0 0 12px 0;
      color: #333;
    }
    
    ul {
      margin: 0;
      padding-left: 20px;
      
      li {
        margin-bottom: 8px;
        color: #666;
        line-height: 1.5;
      }
    }
  }
}

.record-detail {
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
    
    h3 {
      margin: 0;
      color: #333;
    }
    
    .detail-meta {
      display: flex;
      align-items: center;
      gap: 12px;
    }
  }
  
  .detail-questions {
    .question-detail {
      margin-bottom: 24px;
      padding: 16px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .question-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;
        
        .question-number {
          font-weight: 500;
          color: #409eff;
        }
        
        .question-score {
          font-weight: 600;
          color: #67c23a;
        }
      }
      
      .question-title {
        font-weight: 500;
        color: #333;
        margin-bottom: 12px;
      }
      
      .question-answer,
      .question-feedback {
        margin-bottom: 12px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .answer-label,
        .feedback-label {
          font-size: 14px;
          color: #666;
          margin-bottom: 6px;
        }
        
        .answer-content,
        .feedback-content {
          padding: 8px 12px;
          background: #f5f7fa;
          border-radius: 4px;
          line-height: 1.5;
          color: #333;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .practice-stats {
    .el-col {
      margin-bottom: 16px;
    }
  }
  
  .categories-grid {
    grid-template-columns: 1fr;
  }
  
  .category-item {
    flex-direction: column;
    text-align: center;
    
    .category-icon {
      margin-right: 0;
      margin-bottom: 16px;
    }
    
    .category-action {
      margin-left: 0;
      margin-top: 16px;
    }
  }
  
  .result-score {
    flex-direction: column;
    gap: 16px;
    
    .score-info {
      text-align: center !important;
    }
  }
}
</style>