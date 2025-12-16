<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>就业数据统计</h2>
        <p>查看和分析学生就业情况统计数据</p>
      </div>
      <div class="header-right">
        <el-button @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
        <el-button type="primary" @click="refreshData">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>
    </div>
    
    <!-- 时间筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
        <el-form-item label="统计时间">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
            @change="handleDateChange"
          />
        </el-form-item>
        
        <el-form-item label="学院">
          <el-select v-model="filterForm.college" placeholder="请选择学院" style="width: 150px" clearable @change="handleCollegeChange">
            <el-option label="全部" value="" />
            <el-option 
              v-for="college in collegeOptions" 
              :key="college.value" 
              :label="college.label" 
              :value="college.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="专业">
          <el-select v-model="filterForm.major" placeholder="请选择专业" style="width: 150px" clearable @change="handleMajorChange">
            <el-option label="全部" value="" />
            <el-option 
              v-for="major in majorOptions" 
              :key="major.value" 
              :label="major.label" 
              :value="major.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="年级">
          <el-select v-model="filterForm.grade" placeholder="请选择年级" style="width: 120px" clearable @change="handleGradeChange">
            <el-option label="全部" value="" />
            <el-option label="2021级" value="2021" />
            <el-option label="2022级" value="2022" />
            <el-option label="2023级" value="2023" />
            <el-option label="2024级" value="2024" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 核心指标 -->
    <div class="overview-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="overview-card employment-rate">
            <div class="card-icon">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="card-content">
              <div class="card-number">{{ overviewData.employmentRate }}%</div>
              <div class="card-label">就业率</div>
              <div class="card-trend" :class="overviewData.employmentTrend > 0 ? 'up' : 'down'">
                <el-icon><ArrowUp v-if="overviewData.employmentTrend > 0" /><ArrowDown v-else /></el-icon>
                {{ Math.abs(overviewData.employmentTrend) }}%
              </div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="overview-card total-graduates">
            <div class="card-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="card-content">
              <div class="card-number">{{ overviewData.totalGraduates }}</div>
              <div class="card-label">毕业生总数</div>
              <div class="card-trend" :class="overviewData.graduatesTrend > 0 ? 'up' : 'down'">
                <el-icon><ArrowUp v-if="overviewData.graduatesTrend > 0" /><ArrowDown v-else /></el-icon>
                {{ Math.abs(overviewData.graduatesTrend) }}%
              </div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="overview-card employed-count">
            <div class="card-icon">
              <el-icon><Checked /></el-icon>
            </div>
            <div class="card-content">
              <div class="card-number">{{ overviewData.employedCount }}</div>
              <div class="card-label">已就业人数</div>
              <div class="card-trend" :class="overviewData.employedTrend > 0 ? 'up' : 'down'">
                <el-icon><ArrowUp v-if="overviewData.employedTrend > 0" /><ArrowDown v-else /></el-icon>
                {{ Math.abs(overviewData.employedTrend) }}%
              </div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="overview-card avg-salary">
            <div class="card-icon">
              <el-icon><Money /></el-icon>
            </div>
            <div class="card-content">
              <div class="card-number">{{ overviewData.avgSalary }}K</div>
              <div class="card-label">平均薪资</div>
              <div class="card-trend" :class="overviewData.salaryTrend > 0 ? 'up' : 'down'">
                <el-icon><ArrowUp v-if="overviewData.salaryTrend > 0" /><ArrowDown v-else /></el-icon>
                {{ Math.abs(overviewData.salaryTrend) }}%
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-section">
      <!-- 就业趋势图 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>就业趋势分析</span>
              <el-select v-model="trendPeriod" size="small" style="width: 100px">
                <el-option label="近6月" value="6m" />
                <el-option label="近1年" value="1y" />
                <el-option label="近2年" value="2y" />
              </el-select>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <!-- 就业去向分布 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>就业去向分布</span>
          </template>
          <div ref="distributionChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="charts-section">
      <!-- 薪资分布 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>薪资分布统计</span>
          </template>
          <div ref="salaryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <!-- 行业分布 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>就业行业分布</span>
          </template>
          <div ref="industryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 详细数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>分专业就业统计</span>
          <el-button @click="exportTableData">导出表格</el-button>
        </div>
      </template>
      
      <el-table :data="tableData" style="width: 100%" v-loading="tableLoading">
        <el-table-column prop="major" label="专业" width="200" />
        <el-table-column prop="totalGraduates" label="毕业生总数" width="120" align="center" />
        <el-table-column prop="employedCount" label="已就业人数" width="120" align="center" />
        <el-table-column prop="employmentRate" label="就业率" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getEmploymentRateType(row.employmentRate)">
              {{ row.employmentRate }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="avgSalary" label="平均薪资(K)" width="120" align="center" />
        <el-table-column prop="topCompanies" label="主要就业企业" min-width="300">
          <template #default="{ row }">
            <div class="company-tags">
              <el-tag 
                v-for="company in row.topCompanies" 
                :key="company" 
                size="small"
                style="margin-right: 8px; margin-bottom: 4px;"
              >
                {{ company }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewMajorDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 专业详情对话框 -->
    <el-dialog v-model="showMajorDetail" title="专业就业详情" width="80%">
      <div class="major-detail" v-if="currentMajor">
        <div class="detail-header">
          <h3>{{ currentMajor.major }}</h3>
          <div class="detail-stats">
            <div class="stat-item">
              <span class="label">毕业生总数：</span>
              <span class="value">{{ currentMajor.totalGraduates }}人</span>
            </div>
            <div class="stat-item">
              <span class="label">已就业人数：</span>
              <span class="value">{{ currentMajor.employedCount }}人</span>
            </div>
            <div class="stat-item">
              <span class="label">就业率：</span>
              <span class="value">{{ currentMajor.employmentRate }}%</span>
            </div>
            <div class="stat-item">
              <span class="label">平均薪资：</span>
              <span class="value">{{ currentMajor.avgSalary }}K</span>
            </div>
          </div>
        </div>
        
        <el-tabs v-model="activeTab">
          <el-tab-pane label="就业企业" name="companies">
            <div class="companies-list">
              <div v-for="company in currentMajor.employmentCompanies" :key="company.name" class="company-item">
                <div class="company-name">{{ company.name }}</div>
                <div class="company-count">{{ company.count }}人</div>
                <div class="company-rate">{{ ((company.count / currentMajor.employedCount) * 100).toFixed(1) }}%</div>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="薪资分布" name="salary">
            <div ref="majorSalaryChartRef" class="chart-container" style="height: 300px;"></div>
          </el-tab-pane>
          
          <el-tab-pane label="就业地区" name="location">
            <div class="locations-list">
              <div v-for="location in currentMajor.employmentLocations" :key="location.name" class="location-item">
                <div class="location-name">{{ location.name }}</div>
                <div class="location-count">{{ location.count }}人</div>
                <div class="location-rate">{{ ((location.count / currentMajor.employedCount) * 100).toFixed(1) }}%</div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      
      <template #footer>
        <el-button @click="showMajorDetail = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Download, 
  Refresh, 
  TrendCharts, 
  User, 
  Checked, 
  Money,
  ArrowUp,
  ArrowDown
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { useUserStore } from '@/stores/user'
import * as schoolApi from '@/api/school'

const userStore = useUserStore()

// 筛选表单
const filterForm = reactive({
  dateRange: [] as string[],
  college: '',
  major: '',
  grade: ''
})

// 概览数据
const overviewData = reactive({
  employmentRate: 85.6,
  employmentTrend: 2.3,
  totalGraduates: 1250,
  graduatesTrend: 5.2,
  employedCount: 1070,
  employedTrend: 3.8,
  avgSalary: 8.5,
  salaryTrend: 12.5
})

// 图表相关
const trendChartRef = ref()
const distributionChartRef = ref()
const salaryChartRef = ref()
const industryChartRef = ref()
const majorSalaryChartRef = ref()

let trendChart: echarts.ECharts | null = null
let distributionChart: echarts.ECharts | null = null
let salaryChart: echarts.ECharts | null = null
let industryChart: echarts.ECharts | null = null
let majorSalaryChart: echarts.ECharts | null = null

// 表格数据
const tableData = ref([])
const tableLoading = ref(false)

// 选项数据
const collegeOptions = ref([
  { label: '计算机学院', value: '计算机学院' },
  { label: '软件学院', value: '软件学院' },
  { label: '信息学院', value: '信息学院' },
  { label: '经济管理学院', value: '经济管理学院' },
  { label: '外国语学院', value: '外国语学院' }
])

const majorOptions = ref([])

// 趋势周期
const trendPeriod = ref('1y')

// 专业详情
const showMajorDetail = ref(false)
const currentMajor = ref(null)
const activeTab = ref('companies')

// 获取就业率类型
const getEmploymentRateType = (rate: number) => {
  if (rate >= 90) return 'success'
  if (rate >= 80) return 'warning'
  return 'danger'
}

// 处理日期变化
const handleDateChange = () => {
  loadStatisticsData()
}

// 处理学院变化
const handleCollegeChange = () => {
  loadMajorOptions()
  loadStatisticsData()
}

// 处理专业变化
const handleMajorChange = () => {
  loadStatisticsData()
}

// 处理年级变化
const handleGradeChange = () => {
  loadStatisticsData()
}

// 刷新数据
const refreshData = () => {
  loadStatisticsData()
  ElMessage.success('数据已刷新')
}

// 导出报告
const exportReport = () => {
  ElMessage.info('导出报告功能开发中')
}

// 导出表格数据
const exportTableData = () => {
  ElMessage.info('导出表格功能开发中')
}

// 查看专业详情
const viewMajorDetail = (major: any) => {
  currentMajor.value = major
  showMajorDetail.value = true
  
  nextTick(() => {
    initMajorSalaryChart()
  })
}

// 加载专业选项
const loadMajorOptions = () => {
  const majorMap: Record<string, string[]> = {
    '计算机学院': ['计算机科学与技术', '软件工程', '网络工程', '信息安全'],
    '软件学院': ['软件工程', '数字媒体技术', '物联网工程'],
    '信息学院': ['电子信息工程', '通信工程', '自动化'],
    '经济管理学院': ['工商管理', '市场营销', '会计学', '金融学'],
    '外国语学院': ['英语', '日语', '德语']
  }
  
  const majors = majorMap[filterForm.college] || []
  majorOptions.value = majors.map(major => ({ label: major, value: major }))
  
  if (!majors.includes(filterForm.major)) {
    filterForm.major = ''
  }
}

// 初始化就业趋势图
const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['就业率', '毕业生人数']
    },
    xAxis: {
      type: 'category',
      data: ['2024-01', '2024-02', '2024-03', '2024-04', '2024-05', '2024-06']
    },
    yAxis: [
      {
        type: 'value',
        name: '就业率(%)',
        position: 'left'
      },
      {
        type: 'value',
        name: '毕业生人数',
        position: 'right'
      }
    ],
    series: [
      {
        name: '就业率',
        type: 'line',
        data: [78.5, 80.2, 82.1, 83.8, 85.2, 85.6],
        itemStyle: { color: '#409eff' }
      },
      {
        name: '毕业生人数',
        type: 'bar',
        yAxisIndex: 1,
        data: [180, 220, 195, 240, 210, 205],
        itemStyle: { color: '#67c23a' }
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 初始化就业去向分布图
const initDistributionChart = () => {
  if (!distributionChartRef.value) return
  
  distributionChart = echarts.init(distributionChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '就业去向',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '18',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: 650, name: '企业就业' },
          { value: 180, name: '继续深造' },
          { value: 120, name: '自主创业' },
          { value: 80, name: '灵活就业' },
          { value: 40, name: '其他' }
        ]
      }
    ]
  }
  
  distributionChart.setOption(option)
}

// 初始化薪资分布图
const initSalaryChart = () => {
  if (!salaryChartRef.value) return
  
  salaryChart = echarts.init(salaryChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: ['3-5K', '5-8K', '8-12K', '12-15K', '15-20K', '20K+']
    },
    yAxis: {
      type: 'value',
      name: '人数'
    },
    series: [
      {
        name: '薪资分布',
        type: 'bar',
        data: [45, 180, 320, 280, 150, 95],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      }
    ]
  }
  
  salaryChart.setOption(option)
}

// 初始化行业分布图
const initIndustryChart = () => {
  if (!industryChartRef.value) return
  
  industryChart = echarts.init(industryChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    series: [
      {
        name: '就业行业',
        type: 'pie',
        radius: '70%',
        data: [
          { value: 320, name: '互联网/软件' },
          { value: 180, name: '金融业' },
          { value: 150, name: '制造业' },
          { value: 120, name: '教育培训' },
          { value: 100, name: '政府机关' },
          { value: 200, name: '其他' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  
  industryChart.setOption(option)
}

// 初始化专业薪资分布图
const initMajorSalaryChart = () => {
  if (!majorSalaryChartRef.value) return
  
  majorSalaryChart = echarts.init(majorSalaryChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: ['3-5K', '5-8K', '8-12K', '12-15K', '15-20K', '20K+']
    },
    yAxis: {
      type: 'value',
      name: '人数'
    },
    series: [
      {
        name: '薪资分布',
        type: 'bar',
        data: [8, 25, 45, 38, 20, 12],
        itemStyle: { color: '#67c23a' }
      }
    ]
  }
  
  majorSalaryChart.setOption(option)
}

// 加载统计数据
const loadStatisticsData = async () => {
  try {
    // 这里调用API获取统计数据
    // const data = await schoolApi.getEmploymentStatistics(filterForm)
    
    // 模拟数据
    tableData.value = [
      {
        major: '计算机科学与技术',
        totalGraduates: 180,
        employedCount: 165,
        employmentRate: 91.7,
        avgSalary: 12.5,
        topCompanies: ['腾讯', '阿里巴巴', '字节跳动', '华为'],
        employmentCompanies: [
          { name: '腾讯', count: 25 },
          { name: '阿里巴巴', count: 20 },
          { name: '字节跳动', count: 18 },
          { name: '华为', count: 15 }
        ],
        employmentLocations: [
          { name: '深圳', count: 45 },
          { name: '北京', count: 38 },
          { name: '杭州', count: 32 },
          { name: '广州', count: 25 }
        ]
      },
      {
        major: '软件工程',
        totalGraduates: 220,
        employedCount: 195,
        employmentRate: 88.6,
        avgSalary: 11.8,
        topCompanies: ['百度', '美团', '滴滴', '京东'],
        employmentCompanies: [
          { name: '百度', count: 30 },
          { name: '美团', count: 25 },
          { name: '滴滴', count: 22 },
          { name: '京东', count: 20 }
        ],
        employmentLocations: [
          { name: '北京', count: 55 },
          { name: '上海', count: 42 },
          { name: '深圳', count: 38 },
          { name: '成都', count: 28 }
        ]
      }
    ] as any
    
    // 初始化图表
    nextTick(() => {
      initTrendChart()
      initDistributionChart()
      initSalaryChart()
      initIndustryChart()
    })
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败')
  }
}

// 监听趋势周期变化
watch(trendPeriod, () => {
  // 重新加载趋势图数据
  if (trendChart) {
    // 更新图表数据
  }
})

// 窗口大小变化时重新调整图表
const handleResize = () => {
  trendChart?.resize()
  distributionChart?.resize()
  salaryChart?.resize()
  industryChart?.resize()
  majorSalaryChart?.resize()
}

onMounted(() => {
  loadStatisticsData()
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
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

.overview-section {
  margin-bottom: 20px;
  
  .overview-card {
    background: white;
    border-radius: 12px;
    padding: 24px;
    display: flex;
    align-items: center;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    transition: transform 0.3s;
    
    &:hover {
      transform: translateY(-2px);
    }
    
    .card-icon {
      width: 60px;
      height: 60px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 20px;
      
      .el-icon {
        font-size: 24px;
        color: white;
      }
    }
    
    .card-content {
      flex: 1;
      
      .card-number {
        font-size: 32px;
        font-weight: 600;
        color: #333;
        line-height: 1;
        margin-bottom: 8px;
      }
      
      .card-label {
        font-size: 14px;
        color: #666;
        margin-bottom: 8px;
      }
      
      .card-trend {
        display: flex;
        align-items: center;
        font-size: 12px;
        
        .el-icon {
          margin-right: 4px;
        }
        
        &.up {
          color: #67c23a;
        }
        
        &.down {
          color: #f56c6c;
        }
      }
    }
    
    &.employment-rate .card-icon {
      background: linear-gradient(135deg, #667eea, #764ba2);
    }
    
    &.total-graduates .card-icon {
      background: linear-gradient(135deg, #f093fb, #f5576c);
    }
    
    &.employed-count .card-icon {
      background: linear-gradient(135deg, #4facfe, #00f2fe);
    }
    
    &.avg-salary .card-icon {
      background: linear-gradient(135deg, #43e97b, #38f9d7);
    }
  }
}

.charts-section {
  margin-bottom: 20px;
  
  .chart-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .chart-container {
      height: 350px;
      width: 100%;
    }
  }
}

.table-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .company-tags {
    display: flex;
    flex-wrap: wrap;
  }
}

.major-detail {
  .detail-header {
    margin-bottom: 24px;
    
    h3 {
      margin: 0 0 16px 0;
      color: #333;
      font-size: 20px;
    }
    
    .detail-stats {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 20px;
      
      .stat-item {
        .label {
          font-size: 14px;
          color: #666;
        }
        
        .value {
          font-size: 16px;
          font-weight: 600;
          color: #333;
        }
      }
    }
  }
  
  .companies-list,
  .locations-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 16px;
    
    .company-item,
    .location-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 16px;
      border: 1px solid #ebeef5;
      border-radius: 6px;
      
      .company-name,
      .location-name {
        font-weight: 500;
        color: #333;
      }
      
      .company-count,
      .location-count {
        color: #409eff;
        font-weight: 600;
      }
      
      .company-rate,
      .location-rate {
        color: #666;
        font-size: 14px;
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
  
  .filter-form {
    .el-form-item {
      margin-bottom: 16px;
    }
  }
  
  .overview-section {
    .el-col {
      margin-bottom: 16px;
    }
  }
  
  .charts-section {
    .el-col {
      margin-bottom: 20px;
    }
  }
  
  .detail-stats {
    grid-template-columns: repeat(2, 1fr) !important;
  }
  
  .companies-list,
  .locations-list {
    grid-template-columns: 1fr !important;
  }
}
</style>
