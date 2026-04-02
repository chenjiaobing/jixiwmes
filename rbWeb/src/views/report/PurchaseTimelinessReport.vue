<template>
  <div class="purchase-timeliness-report-container">
    <!-- 筛选表单 -->
    <a-card :bordered="false" class="search-form-card">
      <a-form layout="inline" :model="searchForm">
        <a-row :gutter="16">
          <a-col :span="6">
            <a-form-item label="供应商编码">
              <a-input
                v-model="searchForm.supplierCode"
                placeholder="请输入供应商编码"
                allowClear
              />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="开始日期">
              <a-date-picker
                v-model="searchForm.startDate"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                placeholder="选择开始日期"
              />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="结束日期">
              <a-date-picker
                v-model="searchForm.endDate"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                placeholder="选择结束日期"
              />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-button type="primary" @click="handleSearch">查询</a-button>
            <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
            <a-button 
              type="primary" 
              style="margin-left: 8px"
              @click="handleExport"
              :loading="exportLoading"
            >
              导出 Excel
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
            title="总订单数"
            :value="statistics.totalOrders"
            :precision="0"
            valueStyle="color: #3f8600"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="已收货订单数"
            :value="statistics.receivedOrders"
            :precision="0"
            valueStyle="color: #1890ff"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="准时交货数"
            :value="statistics.onTimeOrders"
            :precision="0"
            valueStyle="color: #722ed1"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="平均满足率"
            :value="statistics.avgFulfillmentRate"
            :precision="2"
            suffix="%"
            valueStyle="color: #cf1322"
          />
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <!-- 交货及时率趋势图 -->
      <a-col :span="12">
        <a-card title="供应商交货及时率趋势" :bordered="false">
          <div ref="trendChart" class="chart-container"></div>
        </a-card>
      </a-col>
      <!-- 延迟原因分布图 -->
      <a-col :span="12">
        <a-card title="延迟原因分布" :bordered="false">
          <div ref="reasonChart" class="chart-container"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 数据表格 -->
    <a-card title="采购订单执行明细" :bordered="false" class="data-table-card">
      <a-table
        :columns="columns"
        :dataSource="tableData"
        :pagination="pagination"
        :loading="tableLoading"
        @change="handleTableChange"
        rowKey="id"
      >
        <!-- 订单满足率列自定义渲染 -->
        <span slot="fulfillmentRateSlot" slot-scope="text">
          <a-tag :color="getRateColor(text)">
            {{ text }}%
          </a-tag>
        </span>
        
        <!-- 交付状态列自定义渲染 -->
        <span slot="deliveryStatusSlot" slot-scope="text">
          <a-tag :color="getStatusColor(text)">
            {{ getStatusText(text) }}
          </a-tag>
        </span>
      </a-table>
    </a-card>
  </div>
</template>

<script>
import { 
  queryPurchaseOrderList, 
  statisticsPurchaseOrder, 
  analyzeSupplierDeliveryTrend, 
  analyzeDelayReasonsForPurchase,
  exportPurchaseToExcel 
} from '@/api/report'
import * as echarts from 'echarts'

export default {
  name: 'PurchaseTimelinessReport',
  data() {
    return {
      // 搜索表单
      searchForm: {
        supplierCode: '',
        startDate: '',
        endDate: ''
      },
      
      // 统计数据
      statistics: {
        totalOrders: 0,
        receivedOrders: 0,
        onTimeOrders: 0,
        avgFulfillmentRate: 0
      },
      
      // 表格相关
      columns: [
        {
          title: '订单号',
          dataIndex: 'orderNo',
          key: 'orderNo',
          width: 150
        },
        {
          title: '供应商编码',
          dataIndex: 'supplierCode',
          key: 'supplierCode',
          width: 100
        },
        {
          title: '供应商名称',
          dataIndex: 'supplierName',
          key: 'supplierName',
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
          title: '订单数量',
          dataIndex: 'orderQty',
          key: 'orderQty',
          width: 100,
          align: 'right'
        },
        {
          title: '已收货数量',
          dataIndex: 'receivedQty',
          key: 'receivedQty',
          width: 100,
          align: 'right'
        },
        {
          title: '订单满足率',
          dataIndex: 'fulfillmentRate',
          key: 'fulfillmentRate',
          width: 100,
          align: 'right',
          scopedSlots: { customRender: 'fulfillmentRateSlot' }
        },
        {
          title: '交货状态',
          dataIndex: 'deliveryStatus',
          key: 'deliveryStatus',
          width: 100,
          scopedSlots: { customRender: 'deliveryStatusSlot' }
        },
        {
          title: '期望交货日期',
          dataIndex: 'expectedDeliveryDate',
          key: 'expectedDeliveryDate',
          width: 100
        },
        {
          title: '实际交货日期',
          dataIndex: 'actualDeliveryDate',
          key: 'actualDeliveryDate',
          width: 100
        },
        {
          title: '延迟天数',
          dataIndex: 'delayDays',
          key: 'delayDays',
          width: 80,
          align: 'right'
        },
        {
          title: '延迟原因',
          dataIndex: 'delayReason',
          key: 'delayReason',
          width: 200,
          ellipsis: true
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
      
      // 图表实例
      trendChartInstance: null,
      reasonChartInstance: null,
      
      // 导出加载状态
      exportLoading: false
    }
  },
  
  mounted() {
    this.loadData()
    this.loadStatistics()
    this.loadTrendChart()
    this.loadReasonChart()
    
    // 窗口大小变化时重新渲染图表
    window.addEventListener('resize', this.handleResize)
  },
  
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.trendChartInstance) {
      this.trendChartInstance.dispose()
    }
    if (this.reasonChartInstance) {
      this.reasonChartInstance.dispose()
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
        const response = await queryPurchaseOrderList(params)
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
        const params = {
          statsMonth: this.searchForm.startDate?.substring(0, 7),
          supplierCode: this.searchForm.supplierCode
        }
        const response = await statisticsPurchaseOrder(params)
        if (response.success) {
          this.statistics = response
        }
      } catch (error) {
        console.error('加载统计数据失败', error)
      }
    },
    
    // 加载趋势图
    async loadTrendChart() {
      try {
        const startDate = this.searchForm.startDate || new Date().getFullYear() + '-01-01'
        const endDate = this.searchForm.endDate || new Date().toLocaleDateString()
        const response = await analyzeSupplierDeliveryTrend(startDate, endDate)
        
        if (response.success) {
          this.renderTrendChart(response.data)
        }
      } catch (error) {
        console.error('加载趋势图失败', error)
      }
    },
    
    // 加载延迟原因图
    async loadReasonChart() {
      try {
        const statsMonth = this.searchForm.startDate?.substring(0, 7)
        const response = await analyzeDelayReasonsForPurchase(statsMonth)
        
        if (response.success) {
          this.renderReasonChart(response.data)
        }
      } catch (error) {
        console.error('加载延迟原因图失败', error)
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
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['满足率', '准时交货率']
        },
        xAxis: {
          type: 'category',
          data: data.map(item => item.date)
        },
        yAxis: {
          type: 'value',
          max: 100,
          axisLabel: {
            formatter: '{value}%'
          }
        },
        series: [
          {
            name: '满足率',
            type: 'line',
            smooth: true,
            data: data.map(item => item.fulfillmentRate),
            itemStyle: { color: '#1890ff' }
          },
          {
            name: '准时交货率',
            type: 'line',
            smooth: true,
            data: data.map(item => item.onTimeRate),
            itemStyle: { color: '#722ed1' }
          }
        ]
      }
      
      this.trendChartInstance.setOption(option)
    },
    
    // 渲染延迟原因图
    renderReasonChart(data) {
      const chartDom = this.$refs.reasonChart
      if (!chartDom) return
      
      if (this.reasonChartInstance) {
        this.reasonChartInstance.dispose()
      }
      
      this.reasonChartInstance = echarts.init(chartDom)
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          data: data.map(item => item.reason)
        },
        series: [
          {
            name: '延迟原因',
            type: 'pie',
            radius: '60%',
            data: data.map(item => ({
              value: item.count,
              name: item.reason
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
      
      this.reasonChartInstance.setOption(option)
    },
    
    // 搜索
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
      this.loadStatistics()
      this.loadTrendChart()
      this.loadReasonChart()
    },
    
    // 重置
    handleReset() {
      this.searchForm = {
        supplierCode: '',
        startDate: '',
        endDate: ''
      }
      this.handleSearch()
    },
    
    // 表格分页变化
    handleTableChange(pagination) {
      this.pagination = { ...this.pagination, ...pagination }
      this.loadData()
    },
    
    // 导出 Excel
    async handleExport() {
      this.exportLoading = true
      try {
        const params = {
          ...this.searchForm,
          pageNum: 1,
          pageSize: 10000 // 导出全部数据
        }
        const blob = await exportPurchaseToExcel(params)
        
        // 下载文件
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `采购订单执行报表_${new Date().getTime()}.xlsx`
        link.click()
        window.URL.revokeObjectURL(url)
        
        this.$message.success('导出成功')
      } catch (error) {
        this.$message.error('导出失败')
      } finally {
        this.exportLoading = false
      }
    },
    
    // 获取订单满足率颜色
    getRateColor(rate) {
      if (rate >= 95) return 'green'
      if (rate >= 85) return 'blue'
      if (rate >= 70) return 'orange'
      return 'red'
    },
    
    // 获取交货状态颜色
    getStatusColor(status) {
      if (status === 'ON_TIME') return 'green'
      if (status === 'DELAY') return 'red'
      return 'default'
    },
    
    // 获取交货状态文本
    getStatusText(status) {
      const statusMap = {
        'ON_TIME': '准时',
        'DELAY': '延迟'
      }
      return statusMap[status] || status
    },
    
    // 窗口大小变化处理
    handleResize() {
      if (this.trendChartInstance) {
        this.trendChartInstance.resize()
      }
      if (this.reasonChartInstance) {
        this.reasonChartInstance.resize()
      }
    }
  }
}
</script>

<style lang="less" scoped>
.purchase-timeliness-report-container {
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
    height: 300px;
    width: 100%;
  }
}

.data-table-card {
  margin-top: 16px;
}
</style>
