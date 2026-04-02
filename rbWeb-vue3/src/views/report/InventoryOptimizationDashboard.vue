<template>
  <div class="inventory-optimization-dashboard">
    <!-- 标题栏 -->
    <a-page-header 
      title="库存优化与智能补货" 
      subTitle="EOQ 经济订货批量 + 安全库存策略"
    >
      <template #extra>
        <a-space>
          <a-button @click="handleRefresh">
            <ReloadOutlined /> 刷新
          </a-button>
          <a-button type="primary" @click="showCalculator = true">
            <CalculatorOutlined /> EOQ 计算器
          </a-button>
          <a-button type="primary" ghost @click="generateReplenishmentRecommendations">
            <ThunderboltOutlined /> 生成补货建议
          </a-button>
        </a-space>
      </template>
    </a-page-header>

    <!-- 筛选表单 -->
    <a-card :bordered="false" class="search-form-card">
      <a-form layout="inline" :model="searchForm">
        <a-row :gutter="16">
          <a-col :span="6">
            <a-form-item label="策略类型">
              <a-select v-model:value="searchForm.strategyType" placeholder="请选择">
                <a-select-option value="">全部</a-select-option>
                <a-select-option value="EOQ">EOQ 经济订货批量</a-select-option>
                <a-select-option value="ROP">ROP 再订货点</a-select-option>
                <a-select-option value="SafetyStock">安全库存</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="物料编码">
              <a-input v-model:value="searchForm.materialCode" placeholder="请输入物料编码" allowClear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="仓库编码">
              <a-input v-model:value="searchForm.warehouseCode" placeholder="请输入仓库编码" allowClear />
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
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="策略总数"
            :value="statistics.totalStrategies"
            :precision="0"
            :valueStyle="{ color: '#3f8600' }"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="平均周转天数"
            :value="statistics.avgTurnoverDays"
            :precision="2"
            suffix="天"
            :valueStyle="{ color: '#1890ff' }"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="紧急补货数"
            :value="statistics.urgentReplenishments"
            :precision="0"
            :valueStyle="{ color: '#cf1322' }"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="库存预警数"
            :value="statistics.inventoryWarnings"
            :precision="0"
            :valueStyle="{ color: '#faad14' }"
          />
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <a-col :span="16">
        <a-card title="库存周转趋势分析" :bordered="false">
          <div ref="turnoverChartRef" class="chart-container"></div>
        </a-card>
      </a-col>
      <a-col :span="8">
        <a-card title="策略类型分布" :bordered="false">
          <div ref="strategyPieChartRef" class="chart-container-small"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 策略配置表格 -->
    <a-card title="库存优化策略配置" :bordered="false" class="data-table-card">
      <a-table
        :columns="strategyColumns"
        :data-source="strategyData"
        :pagination="pagination"
        :loading="tableLoading"
        @change="handleTableChange"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'strategyType'">
            <a-tag :color="getStrategyTypeColor(record.strategyType)">
              {{ getStrategyTypeName(record.strategyType) }}
            </a-tag>
          </template>
          <template v-else-if="column.dataIndex === 'priority'">
            <a-tag :color="getPriorityColor(record.priority)">
              {{ getPriorityName(record.priority) }}
            </a-tag>
          </template>
          <template v-else-if="column.dataIndex === 'isActive'">
            <a-badge :status="record.isActive ? 'success' : 'default'" :text="record.isActive ? '启用' : '停用'" />
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- EOQ 计算器弹窗 -->
    <a-modal
      v-model:open="showCalculator"
      title="EOQ 经济订货批量计算器"
      width="600px"
      @ok="calculateEOQ"
      :confirmLoading="calculating"
    >
      <a-form :labelCol="{ span: 8 }" :wrapperCol="{ span: 14 }">
        <a-form-item label="年需求量 (D)">
          <a-input-number 
            v-model:value="eoqParams.annualDemand" 
            :min="0" 
            :step="100"
            style="width: 100%"
            placeholder="例如：36500"
          />
          <span class="form-tip">全年总需求数量</span>
        </a-form-item>
        
        <a-form-item label="单次订货成本 (S)">
          <a-input-number 
            v-model:value="eoqParams.orderingCost" 
            :min="0" 
            :step="50"
            style="width: 100%"
            placeholder="例如：500"
          />
          <span class="form-tip">每次订货的固定成本（元）</span>
        </a-form-item>
        
        <a-form-item label="单位持有成本 (H)">
          <a-input-number 
            v-model:value="eoqParams.holdingCost" 
            :min="0" 
            :step="0.5"
            style="width: 100%"
            placeholder="例如：2.5"
          />
          <span class="form-tip">每件商品每年的持有成本（元/件/年）</span>
        </a-form-item>
      </a-form>

      <a-divider v-if="eoqResult.eoq > 0" />
      
      <a-result
        v-if="eoqResult.eoq > 0"
        title="计算结果"
        :sub-title="`经济订货批量：${eoqResult.eoq} 件`"
      >
        <template #extra>
          <a-row>
            <a-col span="8">年订单数：<br/><b>{{ eoqResult.annualOrders }} 次</b></a-col>
            <a-col span="8">订货周期：<br/><b>{{ eoqResult.orderCycle }} 天</b></a-col>
            <a-col span="8">年度总成本：<br/><b>¥{{ eoqResult.totalCost }}</b></a-col>
          </a-row>
        </template>
      </a-result>
    </a-modal>

    <!-- 安全库存计算器弹窗 -->
    <a-modal
      v-model:open="showSafetyStockCalc"
      title="安全库存与再订货点计算器"
      width="600px"
      @ok="calculateSafetyStock"
      :confirmLoading="calculating"
    >
      <a-form :labelCol="{ span: 8 }" :wrapperCol="{ span: 14 }">
        <a-form-item label="平均日需求">
          <a-input-number 
            v-model:value="safetyStockParams.avgDailyDemand" 
            :min="0" 
            :step="10"
            style="width: 100%"
            placeholder="例如：100"
          />
          <span class="form-tip">每日平均需求数量</span>
        </a-form-item>
        
        <a-form-item label="提前期 (天)">
          <a-input-number 
            v-model:value="safetyStockParams.leadTimeDays" 
            :min="0" 
            :step="1"
            style="width: 100%"
            placeholder="例如：7"
          />
          <span class="form-tip">从订货到到货的天数</span>
        </a-form-item>
        
        <a-form-item label="服务水平">
          <a-select v-model:value="safetyStockParams.serviceLevel" style="width: 100%">
            <a-select-option value="99">99% (Z=2.33)</a-select-option>
            <a-select-option value="95">95% (Z=1.65) - 推荐</a-select-option>
            <a-select-option value="90">90% (Z=1.28)</a-select-option>
            <a-select-option value="85">85% (Z=1.04)</a-select-option>
          </a-select>
          <span class="form-tip">目标客户服务水平</span>
        </a-form-item>
      </a-form>

      <a-divider v-if="safetyStockResult.safetyStock > 0" />
      
      <a-result
        v-if="safetyStockResult.safetyStock > 0"
        title="计算结果"
        :sub-title="`安全库存：${safetyStockResult.safetyStock} 件`"
      >
        <template #extra>
          <a-row>
            <a-col span="8">再订货点:<br/><b>{{ safetyStockResult.reorderPoint }} 件</b></a-col>
            <a-col span="8">最大库存:<br/><b>{{ safetyStockResult.maxStock }} 件</b></a-col>
            <a-col span="8">Z-score:<br/><b>{{ safetyStockResult.zScore }}</b></a-col>
          </a-row>
        </template>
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
  ThunderboltOutlined 
} from '@ant-design/icons-vue'
import * as echarts from 'echarts'
import { 
  queryOptimizationStrategyList,
  calculateEOQ,
  calculateSafetyStock,
  generateReplenishment,
  queryInventoryTurnoverAnalysis,
  queryInventoryWarning
} from '@/api/report'

// 搜索表单
const searchForm = reactive({
  strategyType: '',
  materialCode: '',
  warehouseCode: ''
})

// 统计数据
const statistics = reactive({
  totalStrategies: 0,
  avgTurnoverDays: 0,
  urgentReplenishments: 0,
  inventoryWarnings: 0
})

// 表格列定义
const strategyColumns = [
  { title: '策略名称', dataIndex: 'strategyName', key: 'strategyName', width: 200, ellipsis: true },
  { title: '策略类型', dataIndex: 'strategyType', key: 'strategyType', width: 120 },
  { title: '物料编码', dataIndex: 'materialCode', key: 'materialCode', width: 100 },
  { title: '仓库编码', dataIndex: 'warehouseCode', key: 'warehouseCode', width: 100 },
  { title: 'EOQ', dataIndex: 'eoqQuantity', key: 'eoqQuantity', width: 80, align: 'right' },
  { title: '安全库存', dataIndex: 'safetyStock', key: 'safetyStock', width: 80, align: 'right' },
  { title: '再订货点', dataIndex: 'reorderPoint', key: 'reorderPoint', width: 90, align: 'right' },
  { title: '优先级', dataIndex: 'priority', key: 'priority', width: 80, align: 'center' },
  { title: '状态', dataIndex: 'isActive', key: 'isActive', width: 70, align: 'center' },
  { title: '备注', dataIndex: 'remark', key: 'remark', width: 150, ellipsis: true }
]

const strategyData = ref([])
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

// EOQ 计算器
const showCalculator = ref(false)
const calculating = ref(false)
const eoqParams = reactive({
  annualDemand: null,
  orderingCost: null,
  holdingCost: null
})
const eoqResult = reactive({
  eoq: 0,
  annualOrders: 0,
  orderCycle: 0,
  totalCost: 0
})

// 安全库存计算器
const showSafetyStockCalc = ref(false)
const safetyStockParams = reactive({
  avgDailyDemand: null,
  leadTimeDays: null,
  serviceLevel: '95'
})
const safetyStockResult = reactive({
  safetyStock: 0,
  reorderPoint: 0,
  maxStock: 0,
  zScore: 0
})

// 图表引用
const turnoverChartRef = ref(null)
const strategyPieChartRef = ref(null)
let turnoverChartInstance = null
let strategyPieChartInstance = null

// 加载数据
const loadData = async () => {
  tableLoading.value = true
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.current,
      pageSize: pagination.pageSize
    }
    const response = await queryOptimizationStrategyList(params)
    if (response.success) {
      strategyData.value = response.data
      pagination.total = response.total
      statistics.totalStrategies = response.total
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
  statistics.avgTurnoverDays = 45.5
  statistics.urgentReplenishments = 3
  statistics.inventoryWarnings = 5
}

// 加载周转趋势图
const loadTurnoverChart = async () => {
  // TODO: 实现图表数据加载
  const mockData = [
    { date: '2026-01', days: 52 },
    { date: '2026-02', days: 48 },
    { date: '2026-03', days: 45 },
    { date: '2026-04', days: 42 }
  ]
  renderTurnoverChart(mockData)
}

// 加载策略分布图
const loadStrategyPieChart = async () => {
  const mockData = [
    { name: 'EOQ', value: 15 },
    { name: 'ROP', value: 10 },
    { name: 'SafetyStock', value: 8 }
  ]
  renderStrategyPieChart(mockData)
}

// 渲染周转趋势图
const renderTurnoverChart = (data) => {
  if (!turnoverChartRef.value) return
  
  if (turnoverChartInstance) {
    turnoverChartInstance.dispose()
  }
  
  turnoverChartInstance = echarts.init(turnoverChartRef.value)
  
  const option = {
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: data.map(item => item.date)
    },
    yAxis: { 
      type: 'value',
      name: '天'
    },
    series: [{
      name: '周转天数',
      type: 'line',
      smooth: true,
      data: data.map(item => item.days),
      itemStyle: { color: '#1890ff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(24,144,255,0.3)' },
          { offset: 1, color: 'rgba(24,144,255,0.01)' }
        ])
      }
    }]
  }
  
  turnoverChartInstance.setOption(option)
}

// 渲染策略分布图
const renderStrategyPieChart = (data) => {
  if (!strategyPieChartRef.value) return
  
  if (strategyPieChartInstance) {
    strategyPieChartInstance.dispose()
  }
  
  strategyPieChartInstance = echarts.init(strategyPieChartRef.value)
  
  const option = {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      name: '策略类型',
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
  
  strategyPieChartInstance.setOption(option)
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.strategyType = ''
  searchForm.materialCode = ''
  searchForm.warehouseCode = ''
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
  loadTurnoverChart()
  loadStrategyPieChart()
}

// 计算 EOQ
const calculateEOQ = async () => {
  if (!eoqParams.annualDemand || !eoqParams.orderingCost || !eoqParams.holdingCost) {
    message.warning('请填写完整的参数')
    return
  }
  
  calculating.value = true
  try {
    const result = await calculateEOQ(eoqParams)
    
    if (result.success) {
      eoqResult.eoq = result.eoq
      eoqResult.annualOrders = result.annualOrders
      eoqResult.orderCycle = result.orderCycle
      eoqResult.totalCost = result.totalCost
      message.success('EOQ 计算成功')
    } else {
      message.error('计算失败：' + result.message)
    }
  } catch (error) {
    message.error('计算异常：' + error.message)
  } finally {
    calculating.value = false
  }
}

// 计算安全库存
const calculateSafetyStock = async () => {
  if (!safetyStockParams.avgDailyDemand || !safetyStockParams.leadTimeDays) {
    message.warning('请填写完整的参数')
    return
  }
  
  calculating.value = true
  try {
    const result = await calculateSafetyStock(safetyStockParams)
    
    if (result.success) {
      safetyStockResult.safetyStock = result.safetyStock
      safetyStockResult.reorderPoint = result.reorderPoint
      safetyStockResult.maxStock = result.maxStock
      safetyStockResult.zScore = result.zScore
      message.success('安全库存计算成功')
    } else {
      message.error('计算失败：' + result.message)
    }
  } catch (error) {
    message.error('计算异常：' + error.message)
  } finally {
    calculating.value = false
  }
}

// 生成补货建议
const generateReplenishmentRecommendations = async () => {
  const hide = message.loading('正在生成补货建议...', 0)
  try {
    const result = await generateReplenishment({})
    
    if (result.success) {
      message.success(`生成 ${result.total} 条补货建议`)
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

// 获取策略类型颜色
const getStrategyTypeColor = (type) => {
  const colors = {
    'EOQ': 'blue',
    'ROP': 'green',
    'SafetyStock': 'orange'
  }
  return colors[type] || 'default'
}

// 获取策略类型名称
const getStrategyTypeName = (type) => {
  const names = {
    'EOQ': '经济订货批量',
    'ROP': '再订货点',
    'SafetyStock': '安全库存'
  }
  return names[type] || type
}

// 获取优先级颜色
const getPriorityColor = (priority) => {
  const colors = {
    1: 'red',
    2: 'orange',
    3: 'blue',
    4: 'green'
  }
  return colors[priority] || 'default'
}

// 获取优先级名称
const getPriorityName = (priority) => {
  const names = {
    1: '高',
    2: '中',
    3: '普通',
    4: '低'
  }
  return names[priority] || priority
}

// 窗口大小变化处理
const handleResize = () => {
  if (turnoverChartInstance) {
    turnoverChartInstance.resize()
  }
  if (strategyPieChartInstance) {
    strategyPieChartInstance.resize()
  }
}

// 生命周期
onMounted(() => {
  loadData()
  loadStatistics()
  loadTurnoverChart()
  loadStrategyPieChart()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (turnoverChartInstance) {
    turnoverChartInstance.dispose()
  }
  if (strategyPieChartInstance) {
    strategyPieChartInstance.dispose()
  }
})
</script>

<style lang="less" scoped>
.inventory-optimization-dashboard {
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

.form-tip {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: #999;
}
</style>
