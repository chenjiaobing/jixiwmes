<template>
  <div class="supplier-risk-dashboard">
    <!-- 标题栏 -->
    <a-page-header 
      title="供应商风险评估与预警" 
      subTitle="多维度风险评估 + 智能预警管理"
    >
      <template #extra>
        <a-space>
          <a-button @click="handleRefresh">
            <ReloadOutlined /> 刷新
          </a-button>
          <a-button type="primary" danger @click="showRiskCalculator = true">
            <CalculatorOutlined /> 风险计算器
          </a-button>
          <a-button type="primary" ghost @click="generateAllWarnings">
            <WarningOutlined /> 生成全部预警
          </a-button>
        </a-space>
      </template>
    </a-page-header>

    <!-- 筛选表单 -->
    <a-card :bordered="false" class="search-form-card">
      <a-form layout="inline" :model="searchForm">
        <a-row :gutter="16">
          <a-col :span="6">
            <a-form-item label="风险等级">
              <a-select v-model:value="searchForm.riskLevel" placeholder="请选择">
                <a-select-option value="">全部</a-select-option>
                <a-select-option value="LOW">🟢 低风险</a-select-option>
                <a-select-option value="MEDIUM">🟡 中风险</a-select-option>
                <a-select-option value="HIGH">🟠 高风险</a-select-option>
                <a-select-option value="CRITICAL">🔴 严重风险</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="供应商编码">
              <a-input v-model:value="searchForm.supplierCode" placeholder="请输入供应商编码" allowClear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="供应商名称">
              <a-input v-model:value="searchForm.supplierName" placeholder="请输入供应商名称" allowClear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-button type="primary" @click="handleSearch">查询</a-button>
            <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
          </a-col>
        </a-row>
      </a-form>
    </a-card>

    <!-- 统计卡片 -->
    <a-row :gutter="16" class="stats-cards">
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card risk-low">
          <a-statistic
            title="低风险供应商"
            :value="statistics.lowRiskCount"
            :precision="0"
            :valueStyle="{ color: '#3f8600' }"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card risk-medium">
          <a-statistic
            title="中风险供应商"
            :value="statistics.mediumRiskCount"
            :precision="0"
            :valueStyle="{ color: '#faad14' }"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card risk-high">
          <a-statistic
            title="高风险供应商"
            :value="statistics.highRiskCount"
            :precision="0"
            :valueStyle="{ color: '#ff7a45' }"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card risk-critical">
          <a-statistic
            title="严重风险供应商"
            :value="statistics.criticalRiskCount"
            :precision="0"
            :valueStyle="{ color: '#cf1322' }"
          />
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <a-col :span="12">
        <a-card title="供应商风险等级分布" :bordered="false">
          <div ref="riskDistributionChartRef" class="chart-container"></div>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="近 6 个月风险趋势" :bordered="false">
          <div ref="riskTrendChartRef" class="chart-container"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 供应商风险概览表格 -->
    <a-card title="供应商风险概览" :bordered="false" class="data-table-card">
      <a-table
        :columns="overviewColumns"
        :data-source="overviewData"
        :pagination="pagination"
        :loading="tableLoading"
        @change="handleTableChange"
        row-key="supplierCode"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'currentRiskLevel'">
            <a-tag :color="getRiskLevelColor(record.currentRiskLevel)">
              {{ getRiskLevelName(record.currentRiskLevel) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'warnings'">
            <a-badge 
              v-if="record.unhandledWarnings > 0"
              :count="record.unhandledWarnings" 
              :number-style="{ backgroundColor: '#ff4d4f' }"
            >
              <span>{{ record.criticalWarnings > 0 ? '有严重预警' : '有待处理预警' }}</span>
            </a-badge>
            <span v-else>无预警</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="calculateRisk(record.supplierCode)">
                评估
              </a-button>
              <a-button type="link" size="small" @click="generateWarning(record.supplierCode)">
                预警
              </a-button>
              <a-button type="link" size="small" @click="viewDetail(record.supplierCode)">
                详情
              </a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 风险计算器弹窗 -->
    <a-modal
      v-model:open="showRiskCalculator"
      title="供应商风险评分计算器"
      width="700px"
      @ok="calculateRiskFromForm"
      :confirmLoading="calculating"
    >
      <a-form :labelCol="{ span: 8 }" :wrapperCol="{ span: 14 }">
        <a-form-item label="供应商编码">
          <a-input 
            v-model:value="riskCalcParams.supplierCode" 
            placeholder="请输入供应商编码"
            allowClear
          />
        </a-form-item>
        
        <a-form-item label="评估开始日期">
          <a-date-picker 
            v-model:value="riskCalcParams.startDate" 
            format="YYYY-MM-DD"
            style="width: 100%"
          />
        </a-form-item>
        
        <a-form-item label="评估结束日期">
          <a-date-picker 
            v-model:value="riskCalcParams.endDate" 
            format="YYYY-MM-DD"
            style="width: 100%"
          />
        </a-form-item>
      </a-form>

      <a-divider v-if="riskCalcResult.totalScore > 0" />
      
      <a-result
        v-if="riskCalcResult.totalScore > 0"
        :title="`综合得分：${riskCalcResult.totalScore} 分`"
        :sub-title="`风险等级：${riskCalcResult.riskLevel}`"
      >
        <template #extra>
          <a-row :gutter="16">
            <a-col span="6">
              <a-statistic title="质量得分" :value="riskCalcResult.qualityScore" :precision="2" suffix="分" />
            </a-col>
            <a-col span="6">
              <a-statistic title="交付得分" :value="riskCalcResult.deliveryScore" :precision="2" suffix="分" />
            </a-col>
            <a-col span="6">
              <a-statistic title="成本得分" :value="riskCalcResult.costScore" :precision="2" suffix="分" />
            </a-col>
            <a-col span="6">
              <a-statistic title="服务得分" :value="riskCalcResult.serviceScore" :precision="2" suffix="分" />
            </a-col>
          </a-row>
        </template>
        
        <div class="result-detail">
          <h4>改进建议:</h4>
          <p>{{ riskCalcResult.suggestion }}</p>
        </div>
      </a-result>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { message } from 'ant-design-vue'
import { 
  ReloadOutlined, 
  CalculatorOutlined, 
  WarningOutlined 
} from '@ant-design/icons-vue'
import * as echarts from 'echarts'
import { 
  queryRiskIndicatorList,
  calculateSupplierRiskScore,
  generateRiskWarning,
  querySupplierRiskOverview,
  handleRiskWarning
} from '@/api/report'

// 搜索表单
const searchForm = reactive({
  riskLevel: '',
  supplierCode: '',
  supplierName: ''
})

// 统计数据
const statistics = reactive({
  lowRiskCount: 0,
  mediumRiskCount: 0,
  highRiskCount: 0,
  criticalRiskCount: 0
})

// 表格列定义
const overviewColumns = [
  { title: '供应商编码', dataIndex: 'supplierCode', key: 'supplierCode', width: 120, fixed: 'left' },
  { title: '供应商名称', dataIndex: 'supplierName', key: 'supplierName', width: 200, ellipsis: true },
  { title: '供应商类别', dataIndex: 'supplierCategory', key: 'supplierCategory', width: 100 },
  { title: '评估次数', dataIndex: 'assessmentCount', key: 'assessmentCount', width: 80, align: 'center' },
  { 
    title: '最新得分', 
    dataIndex: 'latestScore', 
    key: 'latestScore', 
    width: 90, 
    align: 'right',
    customRender: ({ text }) => text ? `${text.toFixed(2)}分` : '-'
  },
  { title: '风险等级', dataIndex: 'currentRiskLevel', key: 'currentRiskLevel', width: 100, align: 'center' },
  { title: '未处理预警', key: 'warnings', width: 150, align: 'center' },
  { title: '操作', key: 'action', width: 200, fixed: 'right' }
]

const overviewData = ref([])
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

// 风险计算器
const showRiskCalculator = ref(false)
const calculating = ref(false)
const riskCalcParams = reactive({
  supplierCode: '',
  startDate: null,
  endDate: null
})
const riskCalcResult = reactive({
  totalScore: 0,
  riskLevel: '',
  riskScore: 0,
  qualityScore: 0,
  deliveryScore: 0,
  costScore: 0,
  serviceScore: 0,
  suggestion: ''
})

// 图表引用
const riskDistributionChartRef = ref(null)
const riskTrendChartRef = ref(null)
let riskDistributionChartInstance = null
let riskTrendChartInstance = null

// 加载数据
const loadData = async () => {
  tableLoading.value = true
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.current,
      pageSize: pagination.pageSize
    }
    const response = await querySupplierRiskOverview(params)
    if (response.success) {
      overviewData.value = response.data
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
  // TODO: 实现统计数据 API
  statistics.lowRiskCount = 15
  statistics.mediumRiskCount = 8
  statistics.highRiskCount = 3
  statistics.criticalRiskCount = 1
}

// 加载风险分布图
const loadRiskDistributionChart = async () => {
  const mockData = [
    { name: '低风险', value: 15 },
    { name: '中风险', value: 8 },
    { name: '高风险', value: 3 },
    { name: '严重风险', value: 1 }
  ]
  renderRiskDistributionChart(mockData)
}

// 加载风险趋势图
const loadRiskTrendChart = async () => {
  const mockData = [
    { month: '2025-11', avgScore: 82 },
    { month: '2025-12', avgScore: 84 },
    { month: '2026-01', avgScore: 85 },
    { month: '2026-02', avgScore: 83 },
    { month: '2026-03', avgScore: 86 },
    { month: '2026-04', avgScore: 87 }
  ]
  renderRiskTrendChart(mockData)
}

// 渲染风险分布图
const renderRiskDistributionChart = (data) => {
  if (!riskDistributionChartRef.value) return
  
  if (riskDistributionChartInstance) {
    riskDistributionChartInstance.dispose()
  }
  
  riskDistributionChartInstance = echarts.init(riskDistributionChartRef.value)
  
  const option = {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left' },
    color: ['#3f8600', '#faad14', '#ff7a45', '#cf1322'],
    series: [{
      name: '风险等级',
      type: 'pie',
      radius: '60%',
      data: data,
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }]
  }
  
  riskDistributionChartInstance.setOption(option)
}

// 渲染风险趋势图
const renderRiskTrendChart = (data) => {
  if (!riskTrendChartRef.value) return
  
  if (riskTrendChartInstance) {
    riskTrendChartInstance.dispose()
  }
  
  riskTrendChartInstance = echarts.init(riskTrendChartRef.value)
  
  const option = {
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: data.map(item => item.month)
    },
    yAxis: { 
      type: 'value',
      name: '平均分',
      min: 70,
      max: 100
    },
    series: [{
      name: '平均风险得分',
      type: 'line',
      smooth: true,
      data: data.map(item => item.avgScore),
      itemStyle: { color: '#1890ff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(24,144,255,0.3)' },
          { offset: 1, color: 'rgba(24,144,255,0.01)' }
        ])
      }
    }]
  }
  
  riskTrendChartInstance.setOption(option)
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.riskLevel = ''
  searchForm.supplierCode = ''
  searchForm.supplierName = ''
  handleSearch()
}

// 表格分页变化
const handleTableChange = (newPagination) => {
  Object.assign(pagination, newPagination)
  loadData()
}

// 刷新
const handleRefresh = () => {
  loadData()
  loadStatistics()
  loadRiskDistributionChart()
  loadRiskTrendChart()
}

// 计算风险评分
const calculateRisk = (supplierCode) => {
  riskCalcParams.supplierCode = supplierCode
  showRiskCalculator.value = true
}

// 从表单计算风险
const calculateRiskFromForm = async () => {
  if (!riskCalcParams.supplierCode) {
    message.warning('请输入供应商编码')
    return
  }
  
  calculating.value = true
  try {
    const params = {
      startDate: riskCalcParams.startDate ? riskCalcParams.startDate.format('YYYY-MM-DD') : undefined,
      endDate: riskCalcParams.endDate ? riskCalcParams.endDate.format('YYYY-MM-DD') : undefined
    }
    
    const result = await calculateSupplierRiskScore(riskCalcParams.supplierCode, params)
    
    if (result.success) {
      riskCalcResult.totalScore = result.totalScore
      riskCalcResult.riskLevel = result.riskLevel
      riskCalcResult.riskScore = result.riskScore
      riskCalcResult.qualityScore = result.qualityScore
      riskCalcResult.deliveryScore = result.deliveryScore
      riskCalcResult.costScore = result.costScore
      riskCalcResult.serviceScore = result.serviceScore
      riskCalcResult.suggestion = result.suggestion
      message.success('风险评估完成')
    } else {
      message.error('评估失败：' + result.message)
    }
  } catch (error) {
    message.error('评估异常：' + error.message)
  } finally {
    calculating.value = false
  }
}

// 生成预警
const generateWarning = async (supplierCode) => {
  const hide = message.loading('正在生成预警...', 0)
  try {
    const result = await generateRiskWarning(supplierCode)
    
    if (result.success) {
      message.success(`生成 ${result.total} 条预警`)
      loadData()
    } else {
      message.error('生成失败：' + result.message)
    }
  } catch (error) {
    message.error('生成异常：' + error.message)
  } finally {
    hide()
  }
}

// 生成全部预警
const generateAllWarnings = async () => {
  const hide = message.loading('正在批量生成预警...', 0)
  try {
    let totalCount = 0
    
    for (const item of overviewData.value) {
      const result = await generateRiskWarning(item.supplierCode)
      if (result.success) {
        totalCount += result.total
      }
    }
    
    message.success(`共生成 ${totalCount} 条预警`)
    loadData()
  } catch (error) {
    message.error('生成异常：' + error.message)
  } finally {
    hide()
  }
}

// 查看详情
const viewDetail = (supplierCode) => {
  message.info(`查看供应商 ${supplierCode} 的详细信息`)
  // TODO: 跳转到详情页
}

// 获取风险等级颜色
const getRiskLevelColor = (level) => {
  const colors = {
    'LOW': 'green',
    'MEDIUM': 'gold',
    'HIGH': 'orange',
    'CRITICAL': 'red'
  }
  return colors[level] || 'default'
}

// 获取风险等级名称
const getRiskLevelName = (level) => {
  const names = {
    'LOW': '低风险',
    'MEDIUM': '中风险',
    'HIGH': '高风险',
    'CRITICAL': '严重风险'
  }
  return names[level] || level
}

// 窗口大小变化处理
const handleResize = () => {
  if (riskDistributionChartInstance) {
    riskDistributionChartInstance.resize()
  }
  if (riskTrendChartInstance) {
    riskTrendChartInstance.resize()
  }
}

// 生命周期
onMounted(() => {
  loadData()
  loadStatistics()
  loadRiskDistributionChart()
  loadRiskTrendChart()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (riskDistributionChartInstance) {
    riskDistributionChartInstance.dispose()
  }
  if (riskTrendChartInstance) {
    riskTrendChartInstance.dispose()
  }
})
</script>

<style lang="less" scoped>
.supplier-risk-dashboard {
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
    
    &.risk-low {
      border-left: 4px solid #3f8600;
    }
    
    &.risk-medium {
      border-left: 4px solid #faad14;
    }
    
    &.risk-high {
      border-left: 4px solid #ff7a45;
    }
    
    &.risk-critical {
      border-left: 4px solid #cf1322;
    }
  }
}

.charts-row {
  margin-bottom: 16px;
  
  .chart-container {
    height: 350px;
    width: 100%;
  }
}

.data-table-card {
  margin-top: 16px;
}

.result-detail {
  margin-top: 24px;
  padding: 16px;
  background-color: #f5f5f5;
  border-radius: 4px;
  
  h4 {
    margin: 0 0 12px 0;
    color: #1890ff;
  }
  
  p {
    margin: 0;
    line-height: 1.8;
    color: #333;
  }
}
</style>
