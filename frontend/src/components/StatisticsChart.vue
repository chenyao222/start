<template>
  <div class="statistics-chart">
    <div v-if="title" class="chart-header">
      <h3 class="chart-title">{{ title }}</h3>
      <div v-if="showControls" class="chart-controls">
        <slot name="controls">
          <el-radio-group v-if="timeRangeOptions" v-model="selectedTimeRange" @change="handleTimeRangeChange">
            <el-radio-button 
              v-for="option in timeRangeOptions" 
              :key="option.value" 
              :label="option.value"
            >
              {{ option.label }}
            </el-radio-button>
          </el-radio-group>
          
          <el-button v-if="showRefresh" size="small" @click="handleRefresh">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
          
          <el-button v-if="showExport" size="small" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </slot>
      </div>
    </div>
    
    <div 
      ref="chartRef" 
      :class="['chart-container', { 'loading': loading }]"
      :style="{ height: height }"
    >
      <div v-if="loading" class="chart-loading">
        <el-icon class="loading-icon"><Loading /></el-icon>
        <span>加载中...</span>
      </div>
      
      <div v-else-if="error" class="chart-error">
        <el-icon class="error-icon"><Warning /></el-icon>
        <span>{{ error }}</span>
        <el-button size="small" @click="handleRetry">重试</el-button>
      </div>
      
      <div v-else-if="!hasData" class="chart-empty">
        <el-icon class="empty-icon"><DocumentDelete /></el-icon>
        <span>暂无数据</span>
      </div>
    </div>
    
    <div v-if="showLegend && legendData.length > 0" class="chart-legend">
      <div 
        v-for="item in legendData" 
        :key="item.name" 
        class="legend-item"
        @click="handleLegendClick(item)"
      >
        <div 
          class="legend-color" 
          :style="{ backgroundColor: item.color }"
        ></div>
        <span class="legend-name">{{ item.name }}</span>
        <span class="legend-value">{{ item.value }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Download, Loading, Warning, DocumentDelete } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// Props定义
interface Props {
  // 基础配置
  title?: string
  height?: string
  chartType?: 'line' | 'bar' | 'pie' | 'scatter' | 'radar' | 'gauge' | 'funnel'
  
  // 数据配置
  data?: any[]
  xAxisData?: string[]
  seriesData?: any[]
  
  // 样式配置
  colors?: string[]
  theme?: 'light' | 'dark'
  
  // 功能配置
  showControls?: boolean
  showRefresh?: boolean
  showExport?: boolean
  showLegend?: boolean
  timeRangeOptions?: Array<{ label: string; value: string }>
  
  // 图表配置
  options?: any
  
  // 状态配置
  loading?: boolean
  error?: string
}

const props = withDefaults(defineProps<Props>(), {
  height: '300px',
  chartType: 'line',
  colors: () => ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399'],
  theme: 'light',
  showControls: true,
  showRefresh: true,
  showExport: false,
  showLegend: false,
  loading: false
})

// Emits定义
const emit = defineEmits<{
  'time-range-change': [value: string]
  'refresh': []
  'export': []
  'legend-click': [item: any]
}>()

// 响应式数据
const chartRef = ref<HTMLElement>()
const selectedTimeRange = ref('')
let chartInstance: echarts.ECharts | null = null

// 计算属性
const hasData = computed(() => {
  return props.data && props.data.length > 0
})

const legendData = computed(() => {
  if (!props.showLegend || !chartInstance) return []
  
  const option = chartInstance.getOption()
  const series = option.series?.[0]
  
  if (series && series.data) {
    return series.data.map((item: any, index: number) => ({
      name: item.name || `系列${index + 1}`,
      value: typeof item === 'object' ? item.value : item,
      color: props.colors[index % props.colors.length]
    }))
  }
  
  return []
})

// 初始化图表
const initChart = () => {
  if (!chartRef.value) return
  
  // 销毁已存在的图表实例
  if (chartInstance) {
    chartInstance.dispose()
  }
  
  // 创建新的图表实例
  chartInstance = echarts.init(chartRef.value, props.theme)
  
  // 设置图表配置
  updateChart()
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
}

// 更新图表
const updateChart = () => {
  if (!chartInstance) return
  
  let option: any = {}
  
  if (props.options) {
    // 使用自定义配置
    option = props.options
  } else {
    // 根据图表类型生成默认配置
    option = generateDefaultOption()
  }
  
  // 设置颜色
  if (props.colors && props.colors.length > 0) {
    option.color = props.colors
  }
  
  chartInstance.setOption(option, true)
}

// 生成默认配置
const generateDefaultOption = () => {
  const baseOption = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    }
  }
  
  switch (props.chartType) {
    case 'line':
      return {
        ...baseOption,
        xAxis: {
          type: 'category',
          data: props.xAxisData || [],
          boundaryGap: false
        },
        yAxis: {
          type: 'value'
        },
        series: props.seriesData || [{
          type: 'line',
          data: props.data || [],
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: {
            width: 2
          },
          areaStyle: {
            opacity: 0.3
          }
        }]
      }
      
    case 'bar':
      return {
        ...baseOption,
        xAxis: {
          type: 'category',
          data: props.xAxisData || []
        },
        yAxis: {
          type: 'value'
        },
        series: props.seriesData || [{
          type: 'bar',
          data: props.data || [],
          barWidth: '60%',
          itemStyle: {
            borderRadius: [4, 4, 0, 0]
          }
        }]
      }
      
    case 'pie':
      return {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [{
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
          data: props.data || []
        }]
      }
      
    case 'gauge':
      return {
        series: [{
          type: 'gauge',
          radius: '80%',
          data: props.data || [{ value: 0, name: '指标' }],
          detail: {
            fontSize: 20
          }
        }]
      }
      
    default:
      return baseOption
  }
}

// 处理窗口大小变化
const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

// 处理时间范围变化
const handleTimeRangeChange = (value: string) => {
  emit('time-range-change', value)
}

// 处理刷新
const handleRefresh = () => {
  emit('refresh')
}

// 处理导出
const handleExport = () => {
  if (chartInstance) {
    const base64 = chartInstance.getDataURL({
      type: 'png',
      pixelRatio: 2,
      backgroundColor: '#fff'
    })
    
    // 下载图片
    const link = document.createElement('a')
    link.href = base64
    link.download = `${props.title || 'chart'}.png`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('图表导出成功')
  }
  
  emit('export')
}

// 处理重试
const handleRetry = () => {
  emit('refresh')
}

// 处理图例点击
const handleLegendClick = (item: any) => {
  emit('legend-click', item)
}

// 监听数据变化
watch(() => [props.data, props.xAxisData, props.seriesData, props.options], () => {
  if (chartInstance) {
    updateChart()
  }
}, { deep: true })

// 监听主题变化
watch(() => props.theme, () => {
  nextTick(() => {
    initChart()
  })
})

// 组件挂载
onMounted(() => {
  nextTick(() => {
    initChart()
  })
})

// 组件卸载
onUnmounted(() => {
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
  window.removeEventListener('resize', handleResize)
})

// 暴露方法
defineExpose({
  getChartInstance: () => chartInstance,
  updateChart,
  resize: handleResize
})
</script>

<style lang="scss" scoped>
.statistics-chart {
  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    .chart-title {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }
    
    .chart-controls {
      display: flex;
      align-items: center;
      gap: 12px;
    }
  }
  
  .chart-container {
    position: relative;
    width: 100%;
    transition: opacity 0.3s;
    
    &.loading {
      opacity: 0.6;
    }
    
    .chart-loading,
    .chart-error,
    .chart-empty {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 12px;
      color: #909399;
      font-size: 14px;
      
      .loading-icon,
      .error-icon,
      .empty-icon {
        font-size: 32px;
      }
      
      .loading-icon {
        animation: rotate 1s linear infinite;
      }
    }
    
    .chart-error {
      color: #f56c6c;
    }
  }
  
  .chart-legend {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #ebeef5;
    
    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      transition: opacity 0.3s;
      
      &:hover {
        opacity: 0.8;
      }
      
      .legend-color {
        width: 12px;
        height: 12px;
        border-radius: 2px;
      }
      
      .legend-name {
        font-size: 14px;
        color: #606266;
      }
      
      .legend-value {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
      }
    }
  }
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 768px) {
  .statistics-chart {
    .chart-header {
      flex-direction: column;
      align-items: flex-start;
      gap: 12px;
    }
    
    .chart-legend {
      .legend-item {
        font-size: 12px;
        
        .legend-color {
          width: 10px;
          height: 10px;
        }
      }
    }
  }
}
</style>

