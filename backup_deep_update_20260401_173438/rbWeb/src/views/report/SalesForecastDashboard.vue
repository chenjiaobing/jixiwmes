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
              <a-input v-model="searchForm.customerCode" placeholder="请输入客户编码" allowClear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="物料编码">
              <a-input v-model="searchForm.materialCode" placeholder="请输入物料编码" allowClear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="预测类型">
              <a-select v-model="searchForm.forecastType" placeholder="请选择预测类型">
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
              <icon type="ai" /> AI 预测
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
            valueStyle="color: #3f8600"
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
            valueStyle="color: #1890ff"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="预测客户数"
            :value="statistics.totalCustomers"
            :precision="0"
            valueStyle="color: #722ed1"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="预测物料数"
            :value="statistics.totalMaterials"
            :precision="0"
            valueStyle="color: #faad14"
          />
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <!-- 预测趋势图 -->
      <a-col :span="16">
        <a-card title="销售预测趋势" :bordered="false">
          <div ref="trendChart" class="chart-container"></div>
        </a-card>
      </a-col>
      <!-- 算法权重分布 -->
      <a-col :span="8">
        <a-card title="算法权重配置" :bordered="false">
          <div ref="algorithmChart" class="chart-container-small"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 数据表格 -->
    <a-card title="预测明细" :bordered="false" class="data-table-card">
      <a-table
        :columns="columns"
        :dataSource="tableData"
        :pagination="pagination"
        :loading="tableLoading"
        @change="handleTableChange"
        rowKey="id"
      >
        <!-- 准确率列自定义渲染 -->
        <span slot="accuracySlot" slot-scope="text">
          <a-tag :color="getAccuracyColor(text)">
            {{ text }}%
          </a-tag>
        </span>
        
        <!-- 置信度列自定义渲染 -->
        <span slot="confidenceSlot" slot-scope="text">
          <a-tag :color="getConfidenceColor(text)">
            {{ text }}%
          </a-tag>
        </span>
      </a-table>
    </a-card>

    <!-- AI 预测结果弹窗 -->
    <a-modal
      v-model="forecastResultVisible"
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
      
      <!-- 预测数据预览 -->
      <a-divider orientation="left">预测数据预览</a-divider>
      <a-table
        :columns="previewColumns"
        :dataSource="forecastResult.forecastData"
        :pagination="false"
        size="small"
        rowKey="date"
      />
    </a-modal>
  </div>
</template>

<script>
import { 
  querySalesForecastList, 
  statisticsSalesForecast,
  generateSalesForecast,
  analyzeSalesForecastTrend,
  queryAlgorithmConfig
} from '@/api/report'
import * as echarts from 'echarts'

export default {
  name: 'SalesForecastDashboard',
  data() {
    return {
      // 搜索表单
      searchForm: {
        customerCode: '',
        materialCode: '',
        forecastType: 'DAILY'
      },
      
      // 统计数据
      statistics: {
        totalForecastQty: 0,
        avgAccuracy: 0,
        totalCustomers: 0,
        totalMaterials: 0
      },
      
      // 表格列定义
      columns: [
        {
          title: '预测单号',
          dataIndex: 'forecastNo',
          key: 'forecastNo',
          width: 150
        },
        {
          title: '客户编码',
          dataIndex: 'customerCode',
          key: 'customerCode',
          width: 100
        },
        {
          title: '客户名称',
          dataIndex: 'customerName',
          key: 'customerName',
          width: 150
        },
        {
          title: '物料编码',
          dataIndex: 'materialCode',
          key: 'materialCode',
          width: 100
        },
        {
          title: '物料名称',
          dataIndex: 'materialName',
          key: 'materialName',
          width: 150
        },
        {
          title: '预测日期',
          dataIndex: 'forecastDate',
          key: 'forecastDate',
          width: 100
        },
        {
          title: '预测数量',
          dataIndex: 'forecastQty',
          key: 'forecastQty',
          width: 90,
          align: 'right'
        },
        {
          title: '实际数量',
          dataIndex: 'actualQty',
          key: 'actualQty',
          width: 90,
          align: 'right'
        },
        {
          title: '预测准确率',
          dataIndex: 'forecastAccuracy',
          key: 'forecastAccuracy',
          width: 100,
          align: 'right',
          scopedSlots: { customRender: 'accuracySlot' }
        },
        {
          title: '算法类型',
          dataIndex: 'algorithmType',
          key: 'algorithmType',
          width: 100
        },
        {
          title: '置信度',
          dataIndex: 'confidenceLevel',
          key: 'confidenceLevel',
          width: 90,
          align: 'right',
          scopedSlots: { customRender: 'confidenceSlot' }
        }
      ],
      tableData: [],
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
      
      // AI 预测相关
      generating: false,
      forecastResultVisible: false,
      forecastResult: {
        success: false,
        message: '',
        forecastNo: '',
        algorithmType: '',
        accuracyRate: 0,
        forecastData: []
      },
      
      // 预览表格列
      previewColumns: [
        { title: '日期', dataIndex: 'date', key: 'date', width: 120 },
        { title: '预测数量', dataIndex: 'forecastQty', key: 'forecastQty', width: 100, align: 'right' },
        { title: '置信度', dataIndex: 'confidence', key: 'confidence', width: 90, align: 'right' }
      ],
      
      // 图表实例
      trendChartInstance: null,
      algorithmChartInstance: null
    }
  },
  
  mounted() {
    this.loadData()
    this.loadStatistics()
    this.loadTrendChart()
    this.loadAlgorithmChart()
    
    window.addEventListener('resize', this.handleResize)
  },
  
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.trendChartInstance) {
      this.trendChartInstance.dispose()
    }
    if (this.algorithmChartInstance) {
      this.algorithmChartInstance.dispose()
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
        const response = await querySalesForecastList(params)
        if (response.success) {
          this.tableData = response.data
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
      try {
        const params = { ...this.searchForm }
        const response = await statisticsSalesForecast(params)
        if (response.success) {
          this.statistics = {
            totalForecastQty: response.totalForecastQty || 0,
            avgAccuracy: response.avgAccuracy || 0,
            totalCustomers: response.totalCustomers || 0,
            totalMaterials: response.totalMaterials || 0
          }
        }
      } catch (error) {
        console.error('加载统计数据失败', error)
      }
    },
    
    // 加载趋势图
    async loadTrendChart() {
      try {
        const endDate = new Date().toISOString().split('T')[0]
        const startDate = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
        const response = await analyzeSalesForecastTrend(startDate, endDate)
        
        if (response && response.length > 0) {
          this.renderTrendChart(response)
        }
      } catch (error) {
        console.error('加载趋势图失败', error)
      }
    },
    
    // 加载算法权重图
    async loadAlgorithmChart() {
      try {
        const response = await queryAlgorithmConfig()
        if (response.success && response.data) {
          this.renderAlgorithmChart(response.data)
        }
      } catch (error) {
        console.error('加载算法配置失败', error)
      }
    },
    
    // 渲染趋势图
    renderTrendChart(data) {
      const chartDom = this.$refs.trendChart
      if (!chartDom) return
      
      if (this.trendChartInstance) {
        this.trendChartInstance.dispose()
      }
      
      this.trendChartInstance = echarts.init(chartDom)
      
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
      
      this.trendChartInstance.setOption(option)
    },
    
    // 渲染算法权重图
    renderAlgorithmChart(algorithms) {
      const chartDom = this.$refs.algorithmChart
      if (!chartDom) return
      
      if (this.algorithmChartInstance) {
        this.algorithmChartInstance.dispose()
      }
      
      this.algorithmChartInstance = echarts.init(chartDom)
      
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
      
      this.algorithmChartInstance.setOption(option)
    },
    
    // 搜索
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
      this.loadStatistics()
      this.loadTrendChart()
    },
    
    // 重置
    handleReset() {
      this.searchForm = {
        customerCode: '',
        materialCode: '',
        forecastType: 'DAILY'
      }
      this.handleSearch()
    },
    
    // 表格分页变化
    handleTableChange(pagination) {
      this.pagination = { ...this.pagination, ...pagination }
      this.loadData()
    },
    
    // 生成 AI 预测
    async handleGenerateForecast() {
      if (!this.searchForm.customerCode || !this.searchForm.materialCode) {
        this.$message.warning('请选择客户编码和物料编码')
        return
      }
      
      this.generating = true
      try {
        const params = {
          customerCode: this.searchForm.customerCode,
          materialCode: this.searchForm.materialCode,
          forecastType: this.searchForm.forecastType,
          horizon: 7
        }
        
        const result = await generateSalesForecast(params)
        
        this.forecastResult = {
          success: result.success,
          message: result.message,
          forecastNo: result.forecastNo,
          algorithmType: result.algorithmType,
          accuracyRate: result.accuracyRate,
          forecastData: result.forecastData || []
        }
        
        this.forecastResultVisible = true
        
        if (result.success) {
          this.$message.success(`预测生成成功！准确率：${result.accuracyRate}%`)
          // 重新加载数据
          this.loadData()
          this.loadStatistics()
        } else {
          this.$message.error('预测生成失败：' + result.message)
        }
      } catch (error) {
        this.$message.error('预测生成异常：' + error.message)
      } finally {
        this.generating = false
      }
    },
    
    // 应用预测结果
    applyForecastResult() {
      this.forecastResultVisible = false
      this.$message.success('预测结果已应用')
      this.loadData()
      this.loadStatistics()
    },
    
    // 获取准确率颜色
    getAccuracyColor(accuracy) {
      if (accuracy >= 90) return 'green'
      if (accuracy >= 80) return 'blue'
      if (accuracy >= 70) return 'orange'
      return 'red'
    },
    
    // 获取置信度颜色
    getConfidenceColor(confidence) {
      if (confidence >= 90) return 'green'
      if (confidence >= 80) return 'blue'
      if (confidence >= 70) return 'orange'
      return 'red'
    },
    
    // 窗口大小变化处理
    handleResize() {
      if (this.trendChartInstance) {
        this.trendChartInstance.resize()
      }
      if (this.algorithmChartInstance) {
        this.algorithmChartInstance.resize()
      }
    }
  }
}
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
