<template>
  <div class="material-shortage-report-container">
    <!-- 筛选表单 -->
    <a-card :bordered="false" class="search-form-card">
      <a-form layout="inline" :model="searchForm">
        <a-row :gutter="16">
          <a-col :span="6">
            <a-form-item label="仓库编码">
              <a-input
                v-model="searchForm.warehouseCode"
                placeholder="请输入仓库编码"
                allowClear
              />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="缺料等级">
              <a-select
                v-model="searchForm.shortageLevel"
                placeholder="请选择缺料等级"
                allowClear
              >
                <a-select-option value="HIGH">高风险</a-select-option>
                <a-select-option value="MEDIUM">中等风险</a-select-option>
                <a-select-option value="LOW">低风险</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="统计日期">
              <a-date-picker
                v-model="searchForm.statsDate"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                placeholder="选择统计日期"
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
            title="总物料数"
            :value="statistics.totalMaterials"
            :precision="0"
            valueStyle="color: #3f8600"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="缺料物料数"
            :value="statistics.shortageMaterials"
            :precision="0"
            valueStyle="color: #cf1322"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="高风险缺料数"
            :value="statistics.highRiskCount"
            :precision="0"
            valueStyle="color: #d4380d"
          />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="平均缺料率"
            :value="statistics.avgShortageRate"
            :precision="2"
            suffix="%"
            valueStyle="color: #722ed1"
          />
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <!-- 缺料趋势图 -->
      <a-col :span="12">
        <a-card title="缺料趋势分析" :bordered="false">
          <div ref="trendChart" class="chart-container"></div>
        </a-card>
      </a-col>
      <!-- 缺料等级分布图 -->
      <a-col :span="12">
        <a-card title="缺料等级分布" :bordered="false">
          <div ref="levelChart" class="chart-container"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 数据表格 -->
    <a-card title="缺料统计明细" :bordered="false" class="data-table-card">
      <a-table
        :columns="columns"
        :dataSource="tableData"
        :pagination="pagination"
        :loading="tableLoading"
        @change="handleTableChange"
        rowKey="id"
      >
        <!-- 缺料率列自定义渲染 -->
        <span slot="shortageRateSlot" slot-scope="text">
          <a-tag :color="getRateColor(text)">
            {{ text }}%
          </a-tag>
        </span>
        
        <!-- 缺料等级列自定义渲染 -->
        <span slot="shortageLevelSlot" slot-scope="text">
          <a-tag :color="getLevelColor(text)">
            {{ getLevelText(text) }}
          </a-tag>
        </span>
      </a-table>
    </a-card>
  </div>
</template>

<script>
import { 
  queryMaterialShortageList, 
  statisticsMaterialShortage, 
  analyzeShortageTrend, 
  analyzeShortageLevelDistribution,
  exportMaterialShortageToExcel 
} from '@/api/report'
import * as echarts from 'echarts'

export default {
  name: 'MaterialShortageReport',
  data() {
    return {
      // 搜索表单
      searchForm: {
        warehouseCode: '',
        shortageLevel: '',
        statsDate: ''
      },
      
      // 统计数据
      statistics: {
        totalMaterials: 0,
        shortageMaterials: 0,
        highRiskCount: 0,
        avgShortageRate: 0
      },
      
      // 表格相关
      columns: [
        {
          title: '物料编码',
          dataIndex: 'materialCode',
          key: 'materialCode',
          width: 120
        },
        {
          title: '物料名称',
          dataIndex: 'materialName',
          key: 'materialName',
          width: 150
        },
        {
          title: '仓库编码',
          dataIndex: 'warehouseCode',
          key: 'warehouseCode',
          width: 100
        },
        {
          title: '仓库名称',
          dataIndex: 'whName',
          key: 'whName',
          width: 120
        },
        {
          title: '当前库存',
          dataIndex: 'currentStock',
          key: 'currentStock',
          width: 90,
          align: 'right'
        },
        {
          title: '安全库存',
          dataIndex: 'safetyStock',
          key: 'safetyStock',
          width: 90,
          align: 'right'
        },
        {
          title: '缺料数量',
          dataIndex: 'shortageQty',
          key: 'shortageQty',
          width: 90,
          align: 'right'
        },
        {
          title: '缺料率',
          dataIndex: 'shortageRate',
          key: 'shortageRate',
          width: 90,
          align: 'right',
          scopedSlots: { customRender: 'shortageRateSlot' }
        },
        {
          title: '缺料等级',
          dataIndex: 'shortageLevel',
          key: 'shortageLevel',
          width: 90,
          scopedSlots: { customRender: 'shortageLevelSlot' }
        },
        {
          title: '预计到货日期',
          dataIndex: 'expectedArrivalDate',
          key: 'expectedArrivalDate',
          width: 110
        },
        {
          title: '影响生产订单',
          dataIndex: 'impactProduction',
          key: 'impactProduction',
          width: 120,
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
      levelChartInstance: null,
      
      // 导出加载状态
      exportLoading: false
    }
  },
  
  mounted() {
    this.loadData()
    this.loadStatistics()
    this.loadTrendChart()
    this.loadLevelChart()
    
    window.addEventListener('resize', this.handleResize)
  },
  
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.trendChartInstance) {
      this.trendChartInstance.dispose()
    }
    if (this.levelChartInstance) {
      this.levelChartInstance.dispose()
    }
  },
  
  methods: {
    async loadData() {
      this.tableLoading = true
      try {
        const params = {
          ...this.searchForm,
          pageNum: this.pagination.current,
          pageSize: this.pagination.pageSize
        }
        const response = await queryMaterialShortageList(params)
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
    
    async loadStatistics() {
      try {
        const params = {
          statsDate: this.searchForm.statsDate,
          warehouseCode: this.searchForm.warehouseCode
        }
        const response = await statisticsMaterialShortage(params)
        if (response.success) {
          this.statistics = response
        }
      } catch (error) {
        console.error('加载统计数据失败', error)
      }
    },
    
    async loadTrendChart() {
      try {
        const startDate = this.searchForm.statsDate || new Date().getFullYear() + '-01-01'
        const endDate = this.searchForm.statsDate || new Date().toLocaleDateString()
        const response = await analyzeShortageTrend(startDate, endDate)
        
        if (response.success) {
          this.renderTrendChart(response.data)
        }
      } catch (error) {
        console.error('加载趋势图失败', error)
      }
    },
    
    async loadLevelChart() {
      try {
        const statsDate = this.searchForm.statsDate
        const response = await analyzeShortageLevelDistribution(statsDate)
        
        if (response.success) {
          this.renderLevelChart(response.data)
        }
      } catch (error) {
        console.error('加载等级分布图失败', error)
      }
    },
    
    renderTrendChart(data) {
      const chartDom = this.$refs.trendChart
      if (!chartDom) return
      
      if (this.trendChartInstance) {
        this.trendChartInstance.dispose()
      }
      
      this.trendChartInstance = echarts.init(chartDom)
      
      const option = {
        tooltip: { trigger: 'axis' },
        legend: { data: ['缺料率'] },
        xAxis: { type: 'category', data: data.map(item => item.date) },
        yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' } },
        series: [{
          name: '缺料率',
          type: 'line',
          smooth: true,
          data: data.map(item => item.shortageRate),
          itemStyle: { color: '#cf1322' }
        }]
      }
      
      this.trendChartInstance.setOption(option)
    },
    
    renderLevelChart(data) {
      const chartDom = this.$refs.levelChart
      if (!chartDom) return
      
      if (this.levelChartInstance) {
        this.levelChartInstance.dispose()
      }
      
      this.levelChartInstance = echarts.init(chartDom)
      
      const option = {
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { orient: 'vertical', left: 'left', data: ['高风险', '中等风险', '低风险'] },
        series: [{
          name: '缺料等级',
          type: 'pie',
          radius: '60%',
          data: [
            { value: data.find(i => i.level === 'HIGH')?.count || 0, name: '高风险' },
            { value: data.find(i => i.level === 'MEDIUM')?.count || 0, name: '中等风险' },
            { value: data.find(i => i.level === 'LOW')?.count || 0, name: '低风险' }
          ],
          emphasis: {
            itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' }
          }
        }]
      }
      
      this.levelChartInstance.setOption(option)
    },
    
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
      this.loadStatistics()
      this.loadTrendChart()
      this.loadLevelChart()
    },
    
    handleReset() {
      this.searchForm = { warehouseCode: '', shortageLevel: '', statsDate: '' }
      this.handleSearch()
    },
    
    handleTableChange(pagination) {
      this.pagination = { ...this.pagination, ...pagination }
      this.loadData()
    },
    
    async handleExport() {
      this.exportLoading = true
      try {
        const params = { ...this.searchForm, pageNum: 1, pageSize: 10000 }
        const blob = await exportMaterialShortageToExcel(params)
        
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `缺料统计报表_${new Date().getTime()}.xlsx`
        link.click()
        window.URL.revokeObjectURL(url)
        
        this.$message.success('导出成功')
      } catch (error) {
        this.$message.error('导出失败')
      } finally {
        this.exportLoading = false
      }
    },
    
    getRateColor(rate) {
      if (rate >= 70) return 'red'
      if (rate >= 30) return 'orange'
      return 'blue'
    },
    
    getLevelColor(level) {
      const colorMap = { 'HIGH': 'red', 'MEDIUM': 'orange', 'LOW': 'blue' }
      return colorMap[level] || 'default'
    },
    
    getLevelText(level) {
      const textMap = { 'HIGH': '高风险', 'MEDIUM': '中等风险', 'LOW': '低风险' }
      return textMap[level] || level
    },
    
    handleResize() {
      if (this.trendChartInstance) {
        this.trendChartInstance.resize()
      }
      if (this.levelChartInstance) {
        this.levelChartInstance.resize()
      }
    }
  }
}
</script>

<style lang="less" scoped>
.material-shortage-report-container {
  padding: 24px;
  background-color: #f0f2f5;
  min-height: 100%;
}

.search-form-card { margin-bottom: 16px; }
.stats-cards { margin-bottom: 16px; .stat-card { text-align: center; } }
.charts-row { margin-bottom: 16px; .chart-container { height: 300px; width: 100%; } }
.data-table-card { margin-top: 16px; }
</style>
