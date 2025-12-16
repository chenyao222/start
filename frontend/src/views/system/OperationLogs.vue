<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>操作日志管理</h2>
        <p>系统操作记录与安全审计</p>
      </div>
      <div class="header-right">
        <el-button @click="exportLogs">
          <el-icon><Download /></el-icon>
          导出日志
        </el-button>
        <el-button type="danger" @click="clearLogs">
          <el-icon><Delete /></el-icon>
          清理日志
        </el-button>
      </div>
    </div>
    
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
        <el-form-item label="操作用户">
          <el-input
            v-model="filterForm.operatorName"
            placeholder="请输入用户名"
            style="width: 160px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="用户类型">
          <el-select v-model="filterForm.userType" placeholder="请选择类型" style="width: 120px" clearable>
            <el-option label="学生" :value="1" />
            <el-option label="企业" :value="2" />
            <el-option label="学校管理员" :value="3" />
            <el-option label="系统管理员" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="操作模块">
          <el-select v-model="filterForm.module" placeholder="请选择模块" style="width: 140px" clearable>
            <el-option label="用户管理" value="user" />
            <el-option label="简历管理" value="resume" />
            <el-option label="岗位管理" value="job" />
            <el-option label="申请管理" value="application" />
            <el-option label="面试管理" value="interview" />
            <el-option label="系统设置" value="system" />
            <el-option label="数据统计" value="statistics" />
            <el-option label="文件管理" value="file" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="操作类型">
          <el-select v-model="filterForm.operationType" placeholder="请选择类型" style="width: 120px" clearable>
            <el-option label="查看" value="VIEW" />
            <el-option label="新增" value="CREATE" />
            <el-option label="修改" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
            <el-option label="登录" value="LOGIN" />
            <el-option label="登出" value="LOGOUT" />
            <el-option label="导出" value="EXPORT" />
            <el-option label="导入" value="IMPORT" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="操作结果">
          <el-select v-model="filterForm.status" placeholder="请选择结果" style="width: 100px" clearable>
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="IP地址">
          <el-input
            v-model="filterForm.ipAddress"
            placeholder="请输入IP地址"
            style="width: 140px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 320px"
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
    
    <!-- 日志统计 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card today">
            <div class="stat-icon">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ logStats.today }}</div>
              <div class="stat-label">今日操作</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card success">
            <div class="stat-icon">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ logStats.success }}</div>
              <div class="stat-label">成功操作</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card failed">
            <div class="stat-icon">
              <el-icon><Close /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ logStats.failed }}</div>
              <div class="stat-label">失败操作</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ logStats.total }}</div>
              <div class="stat-label">总操作数</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 操作趋势图表 -->
    <el-card class="chart-card">
      <div class="chart-header">
        <h3>操作趋势分析</h3>
        <div class="chart-controls">
          <el-radio-group v-model="chartTimeRange" @change="loadChartData">
            <el-radio-button label="7">近7天</el-radio-button>
            <el-radio-button label="30">近30天</el-radio-button>
            <el-radio-button label="90">近90天</el-radio-button>
          </el-radio-group>
        </div>
      </div>
      <div ref="chartRef" class="chart-container"></div>
    </el-card>
    
    <!-- 日志列表 -->
    <el-card class="logs-card">
      <div class="logs-header">
        <div class="header-left">
          <span class="result-count">共 {{ pagination.total }} 条日志</span>
        </div>
        <div class="header-right">
          <el-button @click="refreshLogs">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </div>
      
      <el-table
        :data="logList"
        v-loading="loading"
        stripe
        style="width: 100%"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="id" label="ID" width="80" sortable="custom" />
        
        <el-table-column prop="operatorName" label="操作用户" width="120">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="24" :src="row.operatorAvatar">
                {{ row.operatorName && row.operatorName.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ row.operatorName }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="userType" label="用户类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getUserTypeColor(row.userType)" size="small">
              {{ getUserTypeText(row.userType) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="module" label="操作模块" width="100">
          <template #default="{ row }">
            <el-tag type="info" size="small">
              {{ getModuleText(row.module) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getOperationTypeColor(row.operationType)" size="small">
              {{ row.operationType }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="operationDescription" label="操作描述" min-width="200">
          <template #default="{ row }">
            <div class="operation-desc">
              <p>{{ row.operationDescription }}</p>
              <div class="operation-details" v-if="row.operationDetails">
                <el-button size="small" text @click="showOperationDetails(row)">
                  查看详情
                </el-button>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="操作结果" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="ipAddress" label="IP地址" width="140">
          <template #default="{ row }">
            <div class="ip-info">
              <span>{{ row.ipAddress }}</span>
              <div class="location" v-if="row.location">
                <el-text size="small" type="info">{{ row.location }}</el-text>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="userAgent" label="设备信息" width="150">
          <template #default="{ row }">
            <div class="device-info">
              <div class="browser">
                <el-icon><Monitor /></el-icon>
                <span>{{ getBrowserInfo(row.userAgent) }}</span>
              </div>
              <div class="os" v-if="getOSInfo(row.userAgent)">
                <el-text size="small" type="info">{{ getOSInfo(row.userAgent) }}</el-text>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="executionTime" label="执行时间" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="getExecutionTimeColor(row.executionTime)" 
              size="small"
            >
              {{ row.executionTime }}ms
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="operationTime" label="操作时间" width="160" sortable="custom">
          <template #default="{ row }">
            <div class="time-info">
              <div>{{ formatDateTime(row.operationTime) }}</div>
              <el-text size="small" type="info">{{ getTimeAgo(row.operationTime) }}</el-text>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewLogDetail(row)">详情</el-button>
            <el-dropdown @command="(command) => handleLogAction(command, row)">
              <el-button size="small">
                更多
                <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="trace">追踪链路</el-dropdown-item>
                  <el-dropdown-item command="related">相关日志</el-dropdown-item>
                  <el-dropdown-item command="export" divided>导出详情</el-dropdown-item>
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
          :page-sizes="[20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 日志详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="操作日志详情" width="70%">
      <div class="log-detail" v-if="currentLog">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="日志ID">{{ currentLog.id }}</el-descriptions-item>
          <el-descriptions-item label="操作用户">{{ currentLog.operatorName }}</el-descriptions-item>
          <el-descriptions-item label="用户类型">
            <el-tag :type="getUserTypeColor(currentLog.userType)" size="small">
              {{ getUserTypeText(currentLog.userType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作模块">
            <el-tag type="info" size="small">
              {{ getModuleText(currentLog.module) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作类型">
            <el-tag :type="getOperationTypeColor(currentLog.operationType)" size="small">
              {{ currentLog.operationType }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作结果">
            <el-tag :type="currentLog.status === 1 ? 'success' : 'danger'" size="small">
              {{ currentLog.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="IP地址">{{ currentLog.ipAddress }}</el-descriptions-item>
          <el-descriptions-item label="地理位置">{{ currentLog.location || '未知' }}</el-descriptions-item>
          <el-descriptions-item label="执行时间">{{ currentLog.executionTime }}ms</el-descriptions-item>
          <el-descriptions-item label="操作时间">{{ formatDateTime(currentLog.operationTime) }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="detail-section">
          <h3>操作描述</h3>
          <p>{{ currentLog.operationDescription }}</p>
        </div>
        
        <div class="detail-section" v-if="currentLog.operationDetails">
          <h3>操作详情</h3>
          <el-input
            v-model="currentLog.operationDetails"
            type="textarea"
            :rows="8"
            readonly
            class="details-textarea"
          />
        </div>
        
        <div class="detail-section" v-if="currentLog.errorMessage">
          <h3>错误信息</h3>
          <div class="error-message">
            <el-alert
              :title="currentLog.errorMessage"
              type="error"
              :closable="false"
              show-icon
            />
          </div>
        </div>
        
        <div class="detail-section">
          <h3>设备信息</h3>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="User Agent">{{ currentLog.userAgent }}</el-descriptions-item>
            <el-descriptions-item label="浏览器">{{ getBrowserInfo(currentLog.userAgent) }}</el-descriptions-item>
            <el-descriptions-item label="操作系统">{{ getOSInfo(currentLog.userAgent) }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="exportLogDetail(currentLog)">导出详情</el-button>
      </template>
    </el-dialog>
    
    <!-- 操作详情对话框 -->
    <el-dialog v-model="showOperationDialog" title="操作详情" width="60%">
      <div class="operation-detail" v-if="operationDetails">
        <el-input
          v-model="operationDetails"
          type="textarea"
          :rows="15"
          readonly
          class="details-textarea"
        />
      </div>
      
      <template #footer>
        <el-button @click="showOperationDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { 
  Download,
  Delete,
  Search, 
  Refresh, 
  Calendar,
  Check, 
  Close, 
  Document,
  Monitor,
  ArrowDown
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import * as systemApi from '@/api/system'
import type { OperationLog } from '@/types'
import * as echarts from 'echarts'

const userStore = useUserStore()

// 筛选表单
const filterForm = reactive({
  operatorName: '',
  userType: undefined as number | undefined,
  module: '',
  operationType: '',
  status: undefined as number | undefined,
  ipAddress: '',
  dateRange: [] as string[]
})

// 日志列表
const logList = ref<OperationLog[]>([])
const loading = ref(false)

// 分页
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 排序
const sortField = ref('')
const sortOrder = ref('')

// 日志统计
const logStats = reactive({
  today: 0,
  success: 0,
  failed: 0,
  total: 0
})

// 图表
const chartRef = ref()
const chartTimeRange = ref('7')
let chartInstance: echarts.ECharts | null = null

// 对话框状态
const showDetailDialog = ref(false)
const showOperationDialog = ref(false)

// 当前操作的日志
const currentLog = ref<OperationLog | null>(null)
const operationDetails = ref('')

// 获取用户类型文本
const getUserTypeText = (type: number) => {
  const map: Record<number, string> = {
    1: '学生',
    2: '企业',
    3: '学校管理员',
    4: '系统管理员'
  }
  return map[type] || '未知'
}

// 获取用户类型颜色
const getUserTypeColor = (type: number) => {
  const map: Record<number, string> = {
    1: 'success',
    2: 'warning',
    3: 'info',
    4: 'danger'
  }
  return map[type] || 'default'
}

// 获取模块文本
const getModuleText = (module: string) => {
  const map: Record<string, string> = {
    user: '用户管理',
    resume: '简历管理',
    job: '岗位管理',
    application: '申请管理',
    interview: '面试管理',
    system: '系统设置',
    statistics: '数据统计',
    file: '文件管理'
  }
  return map[module] || module
}

// 获取操作类型颜色
const getOperationTypeColor = (type: string) => {
  const map: Record<string, string> = {
    VIEW: 'info',
    CREATE: 'success',
    UPDATE: 'primary',
    DELETE: 'danger',
    LOGIN: 'success',
    LOGOUT: 'warning',
    EXPORT: 'info',
    IMPORT: 'primary'
  }
  return map[type] || 'default'
}

// 获取执行时间颜色
const getExecutionTimeColor = (time: number) => {
  if (time < 100) return 'success'
  if (time < 500) return 'warning'
  return 'danger'
}

// 获取浏览器信息
const getBrowserInfo = (userAgent: string) => {
  if (userAgent.includes('Chrome')) return 'Chrome'
  if (userAgent.includes('Firefox')) return 'Firefox'
  if (userAgent.includes('Safari')) return 'Safari'
  if (userAgent.includes('Edge')) return 'Edge'
  return '未知'
}

// 获取操作系统信息
const getOSInfo = (userAgent: string) => {
  if (userAgent.includes('Windows')) return 'Windows'
  if (userAgent.includes('Mac')) return 'macOS'
  if (userAgent.includes('Linux')) return 'Linux'
  if (userAgent.includes('Android')) return 'Android'
  if (userAgent.includes('iOS')) return 'iOS'
  return '未知'
}

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  return new Date(dateTime).toLocaleString()
}

// 获取相对时间
const getTimeAgo = (dateTime: string) => {
  const now = new Date().getTime()
  const time = new Date(dateTime).getTime()
  const diff = now - time
  
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  
  if (diff < minute) return '刚刚'
  if (diff < hour) return `${Math.floor(diff / minute)}分钟前`
  if (diff < day) return `${Math.floor(diff / hour)}小时前`
  return `${Math.floor(diff / day)}天前`
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  loadLogList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    operatorName: '',
    userType: undefined,
    module: '',
    operationType: '',
    status: undefined,
    ipAddress: '',
    dateRange: []
  })
  handleSearch()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadLogList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadLogList()
}

// 排序处理
const handleSortChange = ({ prop, order }: { prop: string; order: string }) => {
  sortField.value = prop
  sortOrder.value = order
  loadLogList()
}

// 刷新日志
const refreshLogs = () => {
  loadLogList()
  loadLogStats()
}

// 查看日志详情
const viewLogDetail = (log: OperationLog) => {
  currentLog.value = log
  showDetailDialog.value = true
}

// 显示操作详情
const showOperationDetails = (log: OperationLog) => {
  operationDetails.value = log.operationDetails || ''
  showOperationDialog.value = true
}

// 处理日志操作
const handleLogAction = async (command: string, log: OperationLog) => {
  switch (command) {
    case 'trace':
      ElMessage.info('追踪链路功能开发中')
      break
    case 'related':
      ElMessage.info('相关日志功能开发中')
      break
    case 'export':
      await exportLogDetail(log)
      break
  }
}

// 导出日志详情
const exportLogDetail = async (log: OperationLog) => {
  try {
    const response = await systemApi.exportLogDetail(log.id!)
    const blob = new Blob([response], { type: 'application/json' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `log_${log.id}_detail.json`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('日志详情导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 导出日志
const exportLogs = async () => {
  try {
    await ElMessageBox.confirm('确定要导出当前筛选条件下的所有日志吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const params = {
      ...filterForm,
      sortField: sortField.value,
      sortOrder: sortOrder.value
    }
    
    const response = await systemApi.exportLogs(params)
    const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `operation_logs_${new Date().toISOString().split('T')[0]}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('日志导出成功')
  } catch (error) {
    console.error('导出失败:', error)
  }
}

// 清理日志
const clearLogs = async () => {
  try {
    await ElMessageBox.confirm('确定要清理历史日志吗？此操作不可恢复。', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const { value: days } = await ElMessageBox.prompt('请输入要保留的天数（默认保留30天）', '清理日志', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputValue: '30',
      inputValidator: (value) => {
        const num = parseInt(value)
        if (isNaN(num) || num < 1) {
          return '请输入有效的天数'
        }
        return true
      }
    })
    
    await systemApi.clearLogs(parseInt(days))
    ElMessage.success('日志清理成功')
    
    // 刷新数据
    loadLogList()
    loadLogStats()
  } catch (error) {
    console.error('清理失败:', error)
  }
}

// 初始化图表
const initChart = () => {
  if (!chartRef.value) return
  
  chartInstance = echarts.init(chartRef.value)
  
  const option = {
    title: {
      text: '操作趋势',
      left: 'center',
      textStyle: {
        fontSize: 16,
        color: '#333'
      }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['总操作数', '成功操作', '失败操作'],
      bottom: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: []
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '总操作数',
        type: 'line',
        data: [],
        smooth: true,
        itemStyle: {
          color: '#409EFF'
        }
      },
      {
        name: '成功操作',
        type: 'line',
        data: [],
        smooth: true,
        itemStyle: {
          color: '#67C23A'
        }
      },
      {
        name: '失败操作',
        type: 'line',
        data: [],
        smooth: true,
        itemStyle: {
          color: '#F56C6C'
        }
      }
    ]
  }
  
  chartInstance.setOption(option)
}

// 加载图表数据
const loadChartData = async () => {
  try {
    const response = await systemApi.getLogTrend(parseInt(chartTimeRange.value))
    
    if (chartInstance) {
      chartInstance.setOption({
        xAxis: {
          data: response.dates
        },
        series: [
          {
            data: response.totalCounts
          },
          {
            data: response.successCounts
          },
          {
            data: response.failedCounts
          }
        ]
      })
    }
  } catch (error) {
    console.error('加载图表数据失败:', error)
  }
}

// 加载日志列表
const loadLogList = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.current,
      size: pagination.size,
      sortField: sortField.value,
      sortOrder: sortOrder.value,
      ...filterForm
    }
    
    const response = await systemApi.getLogList(params)
    logList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载日志列表失败:', error)
    ElMessage.error('加载日志列表失败')
  } finally {
    loading.value = false
  }
}

// 加载日志统计
const loadLogStats = async () => {
  try {
    const stats = await systemApi.getLogStats()
    Object.assign(logStats, stats)
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadLogList()
  loadLogStats()
  
  nextTick(() => {
    initChart()
    loadChartData()
  })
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
    
    &.today .stat-icon {
      background: #409eff;
    }
    
    &.success .stat-icon {
      background: #67c23a;
    }
    
    &.failed .stat-icon {
      background: #f56c6c;
    }
    
    &.total .stat-icon {
      background: #909399;
    }
  }
}

.chart-card {
  margin-bottom: 20px;
  
  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      margin: 0;
      color: #333;
    }
  }
  
  .chart-container {
    height: 300px;
  }
}

.logs-card {
  .logs-header {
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
  
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .user-name {
      font-size: 14px;
      color: #333;
    }
  }
  
  .operation-desc {
    p {
      margin: 0 0 8px 0;
      font-size: 14px;
      color: #333;
      line-height: 1.4;
    }
    
    .operation-details {
      margin-top: 4px;
    }
  }
  
  .ip-info {
    .location {
      margin-top: 4px;
    }
  }
  
  .device-info {
    .browser {
      display: flex;
      align-items: center;
      gap: 4px;
      margin-bottom: 4px;
      
      .el-icon {
        font-size: 14px;
        color: #666;
      }
      
      span {
        font-size: 14px;
        color: #333;
      }
    }
  }
  
  .time-info {
    div {
      margin-bottom: 4px;
    }
  }
}

.log-detail {
  .detail-section {
    margin: 24px 0;
    
    h3 {
      margin: 0 0 12px 0;
      color: #333;
      font-size: 16px;
    }
    
    p {
      margin: 0;
      line-height: 1.6;
      color: #666;
    }
    
    .details-textarea {
      font-family: 'Courier New', monospace;
      font-size: 12px;
    }
    
    .error-message {
      margin-top: 8px;
    }
  }
}

.operation-detail {
  .details-textarea {
    font-family: 'Courier New', monospace;
    font-size: 12px;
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
  
  .chart-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .logs-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .el-table {
    font-size: 12px;
  }
}
</style>
