<template>
  <div class="sales-forecast-dashboard">
    <!-- 标题栏 -->
    <a-page-header title="销售智能预测" subTitle="AI 驱动的精准销售预测系统" />

    <!-- 筛选表单 -->
    <a-card :bordered="false" class="search-form-card">
      <a-form layout="inline" :model="searchForm">
        <a-row :gutter="16">
          <a-col :span="6">
            <a-form-item label="客户编码">
              <a-input v-model:value="searchForm.customerCode" placeholder="请输入客户编码" allowClear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="物料编码">
              <a-input v-model:value="searchForm.materialCode" placeholder="请输入物料编码" allowClear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="预测类型">
              <a-select v-model:value="searchForm.forecastType" placeholder="请选择预测类型">
                <a-select-option value="DAILY">日预测</a-select-option>
                <a-select-option value="WEEKLY">周预测</a-select-option>
                <a-select-option value="MONTHLY">月预测</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-button type="primary" @click="handleSearch">查询</a-button>
            <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
            <a-button 
              type="primary" 
              style="margin-left: 8px"
              @click="handleGenerateForecast"
              :loading="generating"
            >
              <AiOutline /> AI 预测
            </a-button>
          </a-col>
        </a-row>
      </a-form>
    </a-card>

    <!-- 统计卡片 -->
    <a-row :gutter="16" class="stats-cards">
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="总预测量"
            :value="statistics.totalForecastQty"
            :precision="0"
            :valueStyle="{ color: '#3f8600' }"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="平均准确率"
            :value="statistics.avgAccuracy"
            :precision="2"
            suffix="%"
            :valueStyle="{ color: '#1890ff' }"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="预测客户数"
            :value="statistics.totalCustomers"
            :precision="0"
            :valueStyle="{ color: '#722ed1' }"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="预测物料数"
            :value="statistics.totalMaterials"
            :precision="0"
            :valueStyle="{ color: '#faad14' }"
          />
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <a-col :span="16">
        <a-card title="销售预测趋势" :bordered="false">
          <div ref="trendChartRef" class="chart-container"></div>
        </a-card>
      </a-col>
      <a-col :span="8">
        <a-card title="算法权重配置" :bordered="false">
          <div ref="algorithmChartRef" class="chart-container-small"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 数据表格 -->
    <a-card title="预测明细" :bordered="false" class="data-table-card">
      <a-table
        :columns="columns"
        :data-source="tableData"
        :pagination="pagination"
        :loading="tableLoading"
        @change="handleTableChange"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'forecastAccuracy'">
            <a-tag :color="getAccuracyColor(record.forecastAccuracy)">
              {{ record.forecastAccuracy }}%
            </a-tag>
          </template>
          <template v-else-if="column.dataIndex === 'confidenceLevel'">
            <a-tag :color="getConfidenceColor(record.confidenceLevel)">
              {{ record.confidenceLevel }}%
            </a-tag>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- AI 预测结果弹窗 -->
    <a-modal
      v-model:open="forecastResultVisible"
      title="AI 预测结果"
      width="800px"
      :footer="null"
    >
      <a-result
        v-if="forecastResult.success"
        status="success"
        title="预测生成成功"
        :sub-title="`预测单号：${forecastResult.forecastNo} | 算法：${forecastResult.algorithmType} | 准确率：${forecastResult.accuracyRate}%`"
      >
        <template #extra>
          <a-button type="primary" @click="applyForecastResult">应用预测结果</a-button>
          <a-button @click="forecastResultVisible = false">关闭</a-button>
        </template>
      </a-result>
      
      <a-result v-else status="error" title="预测生成失败" :sub-title="forecastResult.message" />
      
      <a-divider orientation="left">预测数据预览</a-divider>
      <a-table
        :columns="previewColumns"
        :data-source="forecastResult.forecastData"
        :pagination="false"
        size="small"
        row-key="date"
      />
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { message } from 'ant-design-vue'
import { AiOutline } from '@ant-design/icons-vue'
import * as echarts from 'echarts'
import { 
  querySalesForecastList, 
  statisticsSalesForecast,
  generateSalesForecast,
  analyzeSalesForecastTrend,
  queryAlgorithmConfig
} from '@/api/report'

// 搜索表单
const searchForm = reactive({
  customerCode: '',
  materialCode: '',
  forecastType: 'DAILY'
})

// 统计数据
const statistics = reactive({
  totalForecastQty: 0,
  avgAccuracy: 0,
  totalCustomers: 0,
  totalMaterials: 0
})

// 表格列定义
const columns = [
  { title: '预测单号', dataIndex: 'forecastNo', key: 'forecastNo', width: 150 },
  { title: '客户编码', dataIndex: 'customerCode', key: 'customerCode', width: 100 },
  { title: '客户名称', dataIndex: 'customerName', key: 'customerName', width: 150 },
  { title: '物料编码', dataIndex: 'materialCode', key: 'materialCode', width: 100 },
  { title: '物料名称', dataIndex: 'materialName', key: 'materialName', width: 150 },
  { title: '预测日期', dataIndex: 'forecastDate', key: 'forecastDate', width: 100 },
  { title: '预测数量', dataIndex: 'forecastQty', key: 'forecastQty', width: 90, align: 'right' },
  { title: '实际数量', dataIndex: 'actualQty', key: 'actualQty', width: 90, align: 'right' },
  { title: '预测准确率', dataIndex: 'forecastAccuracy', key: 'forecastAccuracy', width: 100, align: 'right' },
  { title: '算法类型', dataIndex: 'algorithmType', key: 'algorithmType', width: 100 },
  { title: '置信度', dataIndex: 'confidenceLevel', key: 'confidenceLevel', width: 90, align: 'right' }
]

const tableData = ref([])
const tableLoading = ref(false)

// 分页
const pagination = reactive({
  current: 1,
  pageSize: 20,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条`
})

// AI 预测相关
const generating = ref(false)
const forecastResultVisible = ref(false)
const forecastResult = reactive({
  success: false,
  message: '',
  forecastNo: '',
  algorithmType: '',
  accuracyRate: 0,
  forecastData: []
})

// 预览表格列
const previewColumns = [
  { title: '日期', dataIndex: 'date', key: 'date', width: 120 },
  { title: '预测数量', dataIndex: 'forecastQty', key: 'forecastQty', width: 100, align: 'right' },
  { title: '置信度', dataIndex: 'confidence', key: 'confidence', width: 90, align: 'right' }
]

// 图表引用
const trendChartRef = ref(null)
const algorithmChartRef = ref(null)
let trendChartInstance = null
let algorithmChartInstance = null

// 加载数据
const loadData = async () => {
  tableLoading.value = true
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.current,
      pageSize: pagination.pageSize
    }
    const response = await querySalesForecastList(params)
    if (response.success) {
      tableData.value = response.data
      pagination.total = response.total
    }
  } catch (error) {
    message.error('加载数据失败')
  } finally {
    tableLoading.value = false
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const params = { ...searchForm }
    const response = await statisticsSalesForecast(params)
    if (response.success) {
      statistics.totalForecastQty = response.totalForecastQty || 0
      statistics.avgAccuracy = response.avgAccuracy || 0
      statistics.totalCustomers = response.totalCustomers || 0
      statistics.totalMaterials = response.totalMaterials || 0
    }
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

// 加载趋势图
const loadTrendChart = async () => {
  try {
    const endDate = new Date().toISOString().split('T')[0]
    const startDate = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
    const response = await analyzeSalesForecastTrend(startDate, endDate)
    
    if (response && response.length > 0) {
      renderTrendChart(response)
    }
  } catch (error) {
    console.error('加载趋势图失败', error)
  }
}

// 加载算法权重图
const loadAlgorithmChart = async () => {
  try {
    const response = await queryAlgorithmConfig()
    if (response.success && response.data) {
      renderAlgorithmChart(response.data)
    }
  } catch (error) {
    console.error('加载算法配置失败', error)
  }
}

// 渲染趋势图
const renderTrendChart = (data) => {
  if (!trendChartRef.value) return
  
  if (trendChartInstance) {
    trendChartInstance.dispose()
  }
  
  trendChartInstance = echarts.init(trendChartRef.value)
  
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['预测值', '实际值'] },
    xAxis: {
      type: 'category',
      data: data.map(item => item.date || item.forecastDate)
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '预测值',
        type: 'line',
        smooth: true,
        data: data.map(item => item.forecastQty),
        itemStyle: { color: '#1890ff' }
      },
      {
        name: '实际值',
        type: 'line',
        smooth: true,
        data: data.map(item => item.actualQty || 0),
        itemStyle: { color: '#52c41a' }
      }
    ]
  }
  
  trendChartInstance.setOption(option)
}

// 渲染算法权重图
const renderAlgorithmChart = (algorithms) => {
  if (!algorithmChartRef.value) return
  
  if (algorithmChartInstance) {
    algorithmChartInstance.dispose()
  }
  
  algorithmChartInstance = echarts.init(algorithmChartRef.value)
  
  const activeAlgorithms = algorithms.filter(algo => algo.is_active === 1)
  
  const option = {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left', data: activeAlgorithms.map(a => a.algorithm_name) },
    series: [
      {
        name: '算法权重',
        type: 'pie',
        radius: '60%',
        data: activeAlgorithms.map(algo => ({
          value: algo.weight,
          name: algo.algorithm_name
        })),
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
  
  algorithmChartInstance.setOption(option)
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
  loadStatistics()
  loadTrendChart()
}

// 重置
const handleReset = () => {
  searchForm.customerCode = ''
  searchForm.materialCode = ''
  searchForm.forecastType = 'DAILY'
  handleSearch()
}

// 表格分页变化
const handleTableChange = (newPagination) => {
  Object.assign(pagination, newPagination)
  loadData()
}

// 生成 AI 预测
const handleGenerateForecast = async () => {
  if (!searchForm.customerCode || !searchForm.materialCode) {
    message.warning('请选择客户编码和物料编码')
    return
  }
  
  generating.value = true
  try {
    const params = {
      customerCode: searchForm.customerCode,
      materialCode: searchForm.materialCode,
      forecastType: searchForm.forecastType,
      horizon: 7
    }
    
    const result = await generateSalesForecast(params)
    
    forecastResult.success = result.success
    forecastResult.message = result.message
    forecastResult.forecastNo = result.forecastNo
    forecastResult.algorithmType = result.algorithmType
    forecastResult.accuracyRate = result.accuracyRate
    forecastResult.forecastData = result.forecastData || []
    
    forecastResultVisible.value = true
    
    if (result.success) {
      message.success(`预测生成成功！准确率：${result.accuracyRate}%`)
      loadData()
      loadStatistics()
    } else {
      message.error('预测生成失败：' + result.message)
    }
  } catch (error) {
    message.error('预测生成异常：' + error.message)
  } finally {
    generating.value = false
  }
}

// 应用预测结果
const applyForecastResult = () => {
  forecastResultVisible.value = false
  message.success('预测结果已应用')
  loadData()
  loadStatistics()
}

// 获取准确率颜色
const getAccuracyColor = (accuracy) => {
  if (accuracy >= 90) return 'green'
  if (accuracy >= 80) return 'blue'
  if (accuracy >= 70) return 'orange'
  return 'red'
}

// 获取置信度颜色
const getConfidenceColor = (confidence) => {
  if (confidence >= 90) return 'green'
  if (confidence >= 80) return 'blue'
  if (confidence >= 70) return 'orange'
  return 'red'
}

// 窗口大小变化处理
const handleResize = () => {
  if (trendChartInstance) {
    trendChartInstance.resize()
  }
  if (algorithmChartInstance) {
    algorithmChartInstance.resize()
  }
}

// 生命周期
onMounted(() => {
  loadData()
  loadStatistics()
  loadTrendChart()
  loadAlgorithmChart()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (trendChartInstance) {
    trendChartInstance.dispose()
  }
  if (algorithmChartInstance) {
    algorithmChartInstance.dispose()
  }
})
</script>

<style lang="less" scoped>
.sales-forecast-dashboard {
  padding: 24px;
  background-color: #f0f2f5;
  min-height: 100%;
}

.search-form-card {
  margin-bottom: 16px;
}

.stats-cards {
  margin-bottom: 16px;
  
  .stat-card {
    text-align: center;
  }
}

.charts-row {
  margin-bottom: 16px;
  
  .chart-container {
    height: 350px;
    width: 100%;
  }
  
  .chart-container-small {
    height: 250px;
    width: 100%;
  }
}

.data-table-card {
  margin-top: 16px;
}
</style>
