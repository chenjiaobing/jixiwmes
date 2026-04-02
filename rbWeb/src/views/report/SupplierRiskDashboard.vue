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
            <a-icon type="reload" /> 刷新
          </a-button>
          <a-button type="primary" danger @click="showRiskCalculator = true">
            <a-icon type="calculator" /> 风险计算器
          </a-button>
          <a-button type="primary" ghost @click="generateAllWarnings">
            <a-icon type="warning" /> 生成全部预警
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
              <a-select v-model="searchForm.riskLevel" placeholder="请选择">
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
              <a-input v-model="searchForm.supplierCode" placeholder="请输入供应商编码" allowClear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="供应商名称">
              <a-input v-model="searchForm.supplierName" placeholder="请输入供应商名称" allowClear />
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
            valueStyle="color: #3f8600"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card risk-medium">
          <a-statistic
            title="中风险供应商"
            :value="statistics.mediumRiskCount"
            :precision="0"
            valueStyle="color: #faad14"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card risk-high">
          <a-statistic
            title="高风险供应商"
            :value="statistics.highRiskCount"
            :precision="0"
            valueStyle="color: #ff7a45"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card risk-critical">
          <a-statistic
            title="严重风险供应商"
            :value="statistics.criticalRiskCount"
            :precision="0"
            valueStyle="color: #cf1322"
          />
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <!-- 风险分布图 -->
      <a-col :span="12">
        <a-card title="供应商风险等级分布" :bordered="false">
          <div ref="riskDistributionChart" class="chart-container"></div>
        </a-card>
      </a-col>
      <!-- 趋势图 -->
      <a-col :span="12">
        <a-card title="近 6 个月风险趋势" :bordered="false">
          <div ref="riskTrendChart" class="chart-container"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 供应商风险概览表格 -->
    <a-card title="供应商风险概览" :bordered="false" class="data-table-card">
      <a-table
        :columns="overviewColumns"
        :dataSource="overviewData"
        :pagination="pagination"
        :loading="tableLoading"
        @change="handleTableChange"
        rowKey="supplierCode"
      >
        <!-- 风险等级自定义渲染 -->
        <span slot="riskLevelSlot" slot-scope="text">
          <a-tag :color="getRiskLevelColor(text)">
            {{ getRiskLevelName(text) }}
          </a-tag>
        </span>
        
        <!-- 未处理预警数自定义渲染 -->
        <span slot="warningsSlot" slot-scope="text, record">
          <a-badge 
            v-if="record.unhandledWarnings > 0"
            :count="record.unhandledWarnings" 
            :numberStyle="{ backgroundColor: '#ff4d4f' }"
          >
            <span>{{ record.criticalWarnings > 0 ? '有严重预警' : '有待处理预警' }}</span>
          </a-badge>
          <span v-else>无预警</span>
        </span>
        
        <!-- 操作列 -->
        <span slot="actionSlot" slot-scope="text, record">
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
        </span>
      </a-table>
    </a-card>

    <!-- 风险计算器弹窗 -->
    <a-modal
      v-model="showRiskCalculator"
      title="供应商风险评分计算器"
      width="700px"
      @ok="calculateRiskFromForm"
      :confirmLoading="calculating"
    >
      <a-form :labelCol="{ span: 8 }" :wrapperCol="{ span: 14 }">
        <a-form-item label="供应商编码">
          <a-input 
            v-model="riskCalcParams.supplierCode" 
            placeholder="请输入供应商编码"
            allowClear
          />
        </a-form-item>
        
        <a-form-item label="评估开始日期">
          <a-date-picker 
            v-model="riskCalcParams.startDate" 
            format="YYYY-MM-DD"
            style="width: 100%"
          />
        </a-form-item>
        
        <a-form-item label="评估结束日期">
          <a-date-picker 
            v-model="riskCalcParams.endDate" 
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

<script>
import { 
  queryRiskIndicatorList,
  calculateSupplierRiskScore,
  generateRiskWarning,
  querySupplierRiskOverview,
  handleRiskWarning
} from '@/api/report'
import * as echarts from 'echarts'

export default {
  name: 'SupplierRiskDashboard',
  data() {
    return {
      // 搜索表单
      searchForm: {
        riskLevel: '',
        supplierCode: '',
        supplierName: ''
      },
      
      // 统计数据
      statistics: {
        lowRiskCount: 0,
        mediumRiskCount: 0,
        highRiskCount: 0,
        criticalRiskCount: 0
      },
      
      // 风险概览表格列定义
      overviewColumns: [
        {
          title: '供应商编码',
          dataIndex: 'supplierCode',
          key: 'supplierCode',
          width: 120,
          fixed: 'left'
        },
        {
          title: '供应商名称',
          dataIndex: 'supplierName',
          key: 'supplierName',
          width: 200,
          ellipsis: true
        },
        {
          title: '供应商类别',
          dataIndex: 'supplierCategory',
          key: 'supplierCategory',
          width: 100
        },
        {
          title: '评估次数',
          dataIndex: 'assessmentCount',
          key: 'assessmentCount',
          width: 80,
          align: 'center'
        },
        {
          title: '最新得分',
          dataIndex: 'latestScore',
          key: 'latestScore',
          width: 90,
          align: 'right',
          customRender: (text) => text ? `${text.toFixed(2)}分` : '-'
        },
        {
          title: '风险等级',
          dataIndex: 'currentRiskLevel',
          key: 'currentRiskLevel',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'riskLevelSlot' }
        },
        {
          title: '未处理预警',
          key: 'warnings',
          width: 150,
          align: 'center',
          scopedSlots: { customRender: 'warningsSlot' }
        },
        {
          title: '操作',
          key: 'action',
          width: 200,
          fixed: 'right',
          scopedSlots: { customRender: 'actionSlot' }
        }
      ],
      overviewData: [],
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
      
      // 风险计算器
      showRiskCalculator: false,
      calculating: false,
      riskCalcParams: {
        supplierCode: '',
        startDate: null,
        endDate: null
      },
      riskCalcResult: {
        totalScore: 0,
        riskLevel: '',
        riskScore: 0,
        qualityScore: 0,
        deliveryScore: 0,
        costScore: 0,
        serviceScore: 0,
        suggestion: ''
      },
      
      // 图表实例
      riskDistributionChartInstance: null,
      riskTrendChartInstance: null
    }
  },
  
  mounted() {
    this.loadData()
    this.loadStatistics()
    this.loadRiskDistributionChart()
    this.loadRiskTrendChart()
    
    window.addEventListener('resize', this.handleResize)
  },
  
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.riskDistributionChartInstance) {
      this.riskDistributionChartInstance.dispose()
    }
    if (this.riskTrendChartInstance) {
      this.riskTrendChartInstance.dispose()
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
        const response = await querySupplierRiskOverview(params)
        if (response.success) {
          this.overviewData = response.data
          this.pagination.total = response.total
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
      this.statistics.lowRiskCount = 15
      this.statistics.mediumRiskCount = 8
      this.statistics.highRiskCount = 3
      this.statistics.criticalRiskCount = 1
    },
    
    // 加载风险分布图
    async loadRiskDistributionChart() {
      const mockData = [
        { name: '低风险', value: 15 },
        { name: '中风险', value: 8 },
        { name: '高风险', value: 3 },
        { name: '严重风险', value: 1 }
      ]
      this.renderRiskDistributionChart(mockData)
    },
    
    // 加载风险趋势图
    async loadRiskTrendChart() {
      const mockData = [
        { month: '2025-11', avgScore: 82 },
        { month: '2025-12', avgScore: 84 },
        { month: '2026-01', avgScore: 85 },
        { month: '2026-02', avgScore: 83 },
        { month: '2026-03', avgScore: 86 },
        { month: '2026-04', avgScore: 87 }
      ]
      this.renderRiskTrendChart(mockData)
    },
    
    // 渲染风险分布图
    renderRiskDistributionChart(data) {
      const chartDom = this.$refs.riskDistributionChart
      if (!chartDom) return
      
      if (this.riskDistributionChartInstance) {
        this.riskDistributionChartInstance.dispose()
      }
      
      this.riskDistributionChartInstance = echarts.init(chartDom)
      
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
      
      this.riskDistributionChartInstance.setOption(option)
    },
    
    // 渲染风险趋势图
    renderRiskTrendChart(data) {
      const chartDom = this.$refs.riskTrendChart
      if (!chartDom) return
      
      if (this.riskTrendChartInstance) {
        this.riskTrendChartInstance.dispose()
      }
      
      this.riskTrendChartInstance = echarts.init(chartDom)
      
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
      
      this.riskTrendChartInstance.setOption(option)
    },
    
    // 搜索
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
    },
    
    // 重置
    handleReset() {
      this.searchForm = {
        riskLevel: '',
        supplierCode: '',
        supplierName: ''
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
      this.loadRiskDistributionChart()
      this.loadRiskTrendChart()
    },
    
    // 计算风险评分
    async calculateRisk(supplierCode) {
      this.riskCalcParams.supplierCode = supplierCode
      this.showRiskCalculator = true
    },
    
    // 从表单计算风险
    async calculateRiskFromForm() {
      if (!this.riskCalcParams.supplierCode) {
        this.$message.warning('请输入供应商编码')
        return
      }
      
      this.calculating = true
      try {
        const params = {
          startDate: this.riskCalcParams.startDate ? this.riskCalcParams.startDate.format('YYYY-MM-DD') : undefined,
          endDate: this.riskCalcParams.endDate ? this.riskCalcParams.endDate.format('YYYY-MM-DD') : undefined
        }
        
        const result = await calculateSupplierRiskScore(this.riskCalcParams.supplierCode, params)
        
        if (result.success) {
          this.riskCalcResult = {
            totalScore: result.totalScore,
            riskLevel: result.riskLevel,
            riskScore: result.riskScore,
            qualityScore: result.qualityScore,
            deliveryScore: result.deliveryScore,
            costScore: result.costScore,
            serviceScore: result.serviceScore,
            suggestion: result.suggestion
          }
          this.$message.success('风险评估完成')
        } else {
          this.$message.error('评估失败：' + result.message)
        }
      } catch (error) {
        this.$message.error('评估异常：' + error.message)
      } finally {
        this.calculating = false
      }
    },
    
    // 生成预警
    async generateWarning(supplierCode) {
      const hide = this.$message.loading('正在生成预警...', 0)
      try {
        const result = await generateRiskWarning(supplierCode)
        
        if (result.success) {
          this.$message.success(`生成 ${result.total} 条预警`)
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
    
    // 生成全部预警
    async generateAllWarnings() {
      const hide = this.$message.loading('正在批量生成预警...', 0)
      try {
        let totalCount = 0
        
        for (const item of this.overviewData) {
          const result = await generateRiskWarning(item.supplierCode)
          if (result.success) {
            totalCount += result.total
          }
        }
        
        this.$message.success(`共生成 ${totalCount} 条预警`)
        this.loadData()
      } catch (error) {
        this.$message.error('生成异常：' + error.message)
      } finally {
        hide()
      }
    },
    
    // 查看详情
    viewDetail(supplierCode) {
      this.$message.info(`查看供应商 ${supplierCode} 的详细信息`)
      // TODO: 跳转到详情页
    },
    
    // 获取风险等级颜色
    getRiskLevelColor(level) {
      const colors = {
        'LOW': 'green',
        'MEDIUM': 'gold',
        'HIGH': 'orange',
        'CRITICAL': 'red'
      }
      return colors[level] || 'default'
    },
    
    // 获取风险等级名称
    getRiskLevelName(level) {
      const names = {
        'LOW': '低风险',
        'MEDIUM': '中风险',
        'HIGH': '高风险',
        'CRITICAL': '严重风险'
      }
      return names[level] || level
    },
    
    // 窗口大小变化处理
    handleResize() {
      if (this.riskDistributionChartInstance) {
        this.riskDistributionChartInstance.resize()
      }
      if (this.riskTrendChartInstance) {
        this.riskTrendChartInstance.resize()
      }
    }
  }
}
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
