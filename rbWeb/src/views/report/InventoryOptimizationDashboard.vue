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
            <a-icon type="reload" /> 刷新
          </a-button>
          <a-button type="primary" @click="showCalculator = true">
            <a-icon type="calculator" /> EOQ 计算器
          </a-button>
          <a-button type="primary" ghost @click="generateReplenishmentRecommendations">
            <a-icon type="thunderbolt" /> 生成补货建议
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
              <a-select v-model="searchForm.strategyType" placeholder="请选择">
                <a-select-option value="">全部</a-select-option>
                <a-select-option value="EOQ">EOQ 经济订货批量</a-select-option>
                <a-select-option value="ROP">ROP 再订货点</a-select-option>
                <a-select-option value="SafetyStock">安全库存</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="物料编码">
              <a-input v-model="searchForm.materialCode" placeholder="请输入物料编码" allowClear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="仓库编码">
              <a-input v-model="searchForm.warehouseCode" placeholder="请输入仓库编码" allowClear />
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
            valueStyle="color: #3f8600"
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
            valueStyle="color: #1890ff"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="紧急补货数"
            :value="statistics.urgentReplenishments"
            :precision="0"
            valueStyle="color: #cf1322"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="库存预警数"
            :value="statistics.inventoryWarnings"
            :precision="0"
            valueStyle="color: #faad14"
          />
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <!-- 库存周转趋势图 -->
      <a-col :span="16">
        <a-card title="库存周转趋势分析" :bordered="false">
          <div ref="turnoverChart" class="chart-container"></div>
        </a-card>
      </a-col>
      <!-- 策略类型分布 -->
      <a-col :span="8">
        <a-card title="策略类型分布" :bordered="false">
          <div ref="strategyPieChart" class="chart-container-small"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 策略配置表格 -->
    <a-card title="库存优化策略配置" :bordered="false" class="data-table-card">
      <a-table
        :columns="strategyColumns"
        :dataSource="strategyData"
        :pagination="pagination"
        :loading="tableLoading"
        @change="handleTableChange"
        rowKey="id"
      >
        <!-- 策略类型自定义渲染 -->
        <span slot="strategyTypeSlot" slot-scope="text">
          <a-tag :color="getStrategyTypeColor(text)">
            {{ getStrategyTypeName(text) }}
          </a-tag>
        </span>
        
        <!-- 优先级自定义渲染 -->
        <span slot="prioritySlot" slot-scope="text">
          <a-tag :color="getPriorityColor(text)">
            {{ getPriorityName(text) }}
          </a-tag>
        </span>
        
        <!-- 状态自定义渲染 -->
        <span slot="statusSlot" slot-scope="text">
          <a-badge :status="text ? 'success' : 'default'" :text="text ? '启用' : '停用'" />
        </span>
      </a-table>
    </a-card>

    <!-- EOQ 计算器弹窗 -->
    <a-modal
      v-model="showCalculator"
      title="EOQ 经济订货批量计算器"
      width="600px"
      @ok="calculateEOQ"
      :confirmLoading="calculating"
    >
      <a-form :labelCol="{ span: 8 }" :wrapperCol="{ span: 14 }">
        <a-form-item label="年需求量 (D)">
          <a-input-number 
            v-model="eoqParams.annualDemand" 
            :min="0" 
            :step="100"
            style="width: 100%"
            placeholder="例如：36500"
          />
          <span class="form-tip">全年总需求数量</span>
        </a-form-item>
        
        <a-form-item label="单次订货成本 (S)">
          <a-input-number 
            v-model="eoqParams.orderingCost" 
            :min="0" 
            :step="50"
            style="width: 100%"
            placeholder="例如：500"
          />
          <span class="form-tip">每次订货的固定成本（元）</span>
        </a-form-item>
        
        <a-form-item label="单位持有成本 (H)">
          <a-input-number 
            v-model="eoqParams.holdingCost" 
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
      v-model="showSafetyStockCalc"
      title="安全库存与再订货点计算器"
      width="600px"
      @ok="calculateSafetyStock"
      :confirmLoading="calculating"
    >
      <a-form :labelCol="{ span: 8 }" :wrapperCol="{ span: 14 }">
        <a-form-item label="平均日需求">
          <a-input-number 
            v-model="safetyStockParams.avgDailyDemand" 
            :min="0" 
            :step="10"
            style="width: 100%"
            placeholder="例如：100"
          />
          <span class="form-tip">每日平均需求数量</span>
        </a-form-item>
        
        <a-form-item label="提前期 (天)">
          <a-input-number 
            v-model="safetyStockParams.leadTimeDays" 
            :min="0" 
            :step="1"
            style="width: 100%"
            placeholder="例如：7"
          />
          <span class="form-tip">从订货到到货的天数</span>
        </a-form-item>
        
        <a-form-item label="服务水平">
          <a-select v-model="safetyStockParams.serviceLevel" style="width: 100%">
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

<script>
import { 
  queryOptimizationStrategyList,
  calculateEOQ,
  calculateSafetyStock,
  generateReplenishment,
  queryInventoryTurnoverAnalysis,
  queryInventoryWarning
} from '@/api/report'
import * as echarts from 'echarts'

export default {
  name: 'InventoryOptimizationDashboard',
  data() {
    return {
      // 搜索表单
      searchForm: {
        strategyType: '',
        materialCode: '',
        warehouseCode: ''
      },
      
      // 统计数据
      statistics: {
        totalStrategies: 0,
        avgTurnoverDays: 0,
        urgentReplenishments: 0,
        inventoryWarnings: 0
      },
      
      // 策略配置表格列定义
      strategyColumns: [
        {
          title: '策略名称',
          dataIndex: 'strategyName',
          key: 'strategyName',
          width: 200,
          ellipsis: true
        },
        {
          title: '策略类型',
          dataIndex: 'strategyType',
          key: 'strategyType',
          width: 120,
          scopedSlots: { customRender: 'strategyTypeSlot' }
        },
        {
          title: '物料编码',
          dataIndex: 'materialCode',
          key: 'materialCode',
          width: 100
        },
        {
          title: '仓库编码',
          dataIndex: 'warehouseCode',
          key: 'warehouseCode',
          width: 100
        },
        {
          title: 'EOQ',
          dataIndex: 'eoqQuantity',
          key: 'eoqQuantity',
          width: 80,
          align: 'right'
        },
        {
          title: '安全库存',
          dataIndex: 'safetyStock',
          key: 'safetyStock',
          width: 80,
          align: 'right'
        },
        {
          title: '再订货点',
          dataIndex: 'reorderPoint',
          key: 'reorderPoint',
          width: 90,
          align: 'right'
        },
        {
          title: '优先级',
          dataIndex: 'priority',
          key: 'priority',
          width: 80,
          align: 'center',
          scopedSlots: { customRender: 'prioritySlot' }
        },
        {
          title: '状态',
          dataIndex: 'isActive',
          key: 'isActive',
          width: 70,
          align: 'center',
          scopedSlots: { customRender: 'statusSlot' }
        },
        {
          title: '备注',
          dataIndex: 'remark',
          key: 'remark',
          width: 150,
          ellipsis: true
        }
      ],
      strategyData: [],
      tableLoading: false,
      
      // 分页
      pagination: {
        current: 1,
        pageSize: 20,
        total: 0,
        showSizeChanger: true,
        showQuickJumper: true,
        showTotal: (total) => `共 ${total} 条`
      },
      
      // EOQ 计算器
      showCalculator: false,
      calculating: false,
      eoqParams: {
        annualDemand: null,
        orderingCost: null,
        holdingCost: null
      },
      eoqResult: {
        eoq: 0,
        annualOrders: 0,
        orderCycle: 0,
        totalCost: 0
      },
      
      // 安全库存计算器
      showSafetyStockCalc: false,
      safetyStockParams: {
        avgDailyDemand: null,
        leadTimeDays: null,
        serviceLevel: '95'
      },
      safetyStockResult: {
        safetyStock: 0,
        reorderPoint: 0,
        maxStock: 0,
        zScore: 0
      },
      
      // 图表实例
      turnoverChartInstance: null,
      strategyPieChartInstance: null
    }
  },
  
  mounted() {
    this.loadData()
    this.loadStatistics()
    this.loadTurnoverChart()
    this.loadStrategyPieChart()
    
    window.addEventListener('resize', this.handleResize)
  },
  
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.turnoverChartInstance) {
      this.turnoverChartInstance.dispose()
    }
    if (this.strategyPieChartInstance) {
      this.strategyPieChartInstance.dispose()
    }
  },
  
  methods: {
    // 加载数据
    async loadData() {
      this.tableLoading = true
      try {
        const params = {
          ...this.searchForm,
          pageNum: this.pagination.current,
          pageSize: this.pagination.pageSize
        }
        const response = await queryOptimizationStrategyList(params)
        if (response.success) {
          this.strategyData = response.data
          this.pagination.total = response.total
          this.statistics.totalStrategies = response.total
        }
      } catch (error) {
        this.$message.error('加载数据失败')
      } finally {
        this.tableLoading = false
      }
    },
    
    // 加载统计数据
    async loadStatistics() {
      // TODO: 实现统计数据 API
      this.statistics.avgTurnoverDays = 45.5
      this.statistics.urgentReplenishments = 3
      this.statistics.inventoryWarnings = 5
    },
    
    // 加载周转趋势图
    async loadTurnoverChart() {
      // TODO: 实现图表数据加载
      const mockData = [
        { date: '2026-01', days: 52 },
        { date: '2026-02', days: 48 },
        { date: '2026-03', days: 45 },
        { date: '2026-04', days: 42 }
      ]
      this.renderTurnoverChart(mockData)
    },
    
    // 加载策略分布图
    async loadStrategyPieChart() {
      const mockData = [
        { name: 'EOQ', value: 15 },
        { name: 'ROP', value: 10 },
        { name: 'SafetyStock', value: 8 }
      ]
      this.renderStrategyPieChart(mockData)
    },
    
    // 渲染周转趋势图
    renderTurnoverChart(data) {
      const chartDom = this.$refs.turnoverChart
      if (!chartDom) return
      
      if (this.turnoverChartInstance) {
        this.turnoverChartInstance.dispose()
      }
      
      this.turnoverChartInstance = echarts.init(chartDom)
      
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
      
      this.turnoverChartInstance.setOption(option)
    },
    
    // 渲染策略分布图
    renderStrategyPieChart(data) {
      const chartDom = this.$refs.strategyPieChart
      if (!chartDom) return
      
      if (this.strategyPieChartInstance) {
        this.strategyPieChartInstance.dispose()
      }
      
      this.strategyPieChartInstance = echarts.init(chartDom)
      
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
      
      this.strategyPieChartInstance.setOption(option)
    },
    
    // 搜索
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
    },
    
    // 重置
    handleReset() {
      this.searchForm = {
        strategyType: '',
        materialCode: '',
        warehouseCode: ''
      }
      this.handleSearch()
    },
    
    // 表格分页变化
    handleTableChange(pagination) {
      this.pagination = { ...this.pagination, ...pagination }
      this.loadData()
    },
    
    // 刷新
    handleRefresh() {
      this.loadData()
      this.loadStatistics()
      this.loadTurnoverChart()
      this.loadStrategyPieChart()
    },
    
    // 计算 EOQ
    async calculateEOQ() {
      if (!this.eoqParams.annualDemand || !this.eoqParams.orderingCost || !this.eoqParams.holdingCost) {
        this.$message.warning('请填写完整的参数')
        return
      }
      
      this.calculating = true
      try {
        const result = await calculateEOQ(this.eoqParams)
        
        if (result.success) {
          this.eoqResult = {
            eoq: result.eoq,
            annualOrders: result.annualOrders,
            orderCycle: result.orderCycle,
            totalCost: result.totalCost
          }
          this.$message.success('EOQ 计算成功')
        } else {
          this.$message.error('计算失败：' + result.message)
        }
      } catch (error) {
        this.$message.error('计算异常：' + error.message)
      } finally {
        this.calculating = false
      }
    },
    
    // 计算安全库存
    async calculateSafetyStock() {
      if (!this.safetyStockParams.avgDailyDemand || !this.safetyStockParams.leadTimeDays) {
        this.$message.warning('请填写完整的参数')
        return
      }
      
      this.calculating = true
      try {
        const result = await calculateSafetyStock(this.safetyStockParams)
        
        if (result.success) {
          this.safetyStockResult = {
            safetyStock: result.safetyStock,
            reorderPoint: result.reorderPoint,
            maxStock: result.maxStock,
            zScore: result.zScore
          }
          this.$message.success('安全库存计算成功')
        } else {
          this.$message.error('计算失败：' + result.message)
        }
      } catch (error) {
        this.$message.error('计算异常：' + error.message)
      } finally {
        this.calculating = false
      }
    },
    
    // 生成补货建议
    async generateReplenishmentRecommendations() {
      const hide = this.$message.loading('正在生成补货建议...', 0)
      try {
        const result = await generateReplenishment({})
        
        if (result.success) {
          this.$message.success(`生成 ${result.total} 条补货建议`)
          this.loadData()
        } else {
          this.$message.error('生成失败：' + result.message)
        }
      } catch (error) {
        this.$message.error('生成异常：' + error.message)
      } finally {
        hide()
      }
    },
    
    // 获取策略类型颜色
    getStrategyTypeColor(type) {
      const colors = {
        'EOQ': 'blue',
        'ROP': 'green',
        'SafetyStock': 'orange'
      }
      return colors[type] || 'default'
    },
    
    // 获取策略类型名称
    getStrategyTypeName(type) {
      const names = {
        'EOQ': '经济订货批量',
        'ROP': '再订货点',
        'SafetyStock': '安全库存'
      }
      return names[type] || type
    },
    
    // 获取优先级颜色
    getPriorityColor(priority) {
      const colors = {
        1: 'red',
        2: 'orange',
        3: 'blue',
        4: 'green'
      }
      return colors[priority] || 'default'
    },
    
    // 获取优先级名称
    getPriorityName(priority) {
      const names = {
        1: '高',
        2: '中',
        3: '普通',
        4: '低'
      }
      return names[priority] || priority
    },
    
    // 窗口大小变化处理
    handleResize() {
      if (this.turnoverChartInstance) {
        this.turnoverChartInstance.resize()
      }
      if (this.strategyPieChartInstance) {
        this.strategyPieChartInstance.resize()
      }
    }
  }
}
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
