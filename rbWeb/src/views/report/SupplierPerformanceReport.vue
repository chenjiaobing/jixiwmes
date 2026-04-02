<template>
  <div class="supplier-performance-report-container">
    <!-- 筛选表单 -->
    <a-card :bordered="false" class="search-form-card">
      <a-form layout="inline" :model="searchForm">
        <a-row :gutter="16">
          <a-col :span="6">
            <a-form-item label="供应商编码">
              <a-input v-model="searchForm.supplierCode" placeholder="请输入供应商编码" allowClear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="绩效等级">
              <a-select v-model="searchForm.performanceLevel" placeholder="请选择绩效等级" allowClear>
                <a-select-option value="A">A 级</a-select-option>
                <a-select-option value="B">B 级</a-select-option>
                <a-select-option value="C">C 级</a-select-option>
                <a-select-option value="D">D 级</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="统计月份">
              <a-month-picker v-model="searchForm.statsMonth" format="YYYY-MM" placeholder="选择统计月份" />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-button type="primary" @click="handleSearch">查询</a-button>
            <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
            <a-button type="primary" style="margin-left: 8px" @click="handleExport" :loading="exportLoading">导出 Excel</a-button>
          </a-col>
        </a-row>
      </a-form>
    </a-card>

    <!-- 统计卡片 -->
    <a-row :gutter="16" class="stats-cards">
      <a-col :span="6"><a-card :bordered="false" class="stat-card"><a-statistic title="总供应商数" :value="statistics.totalSuppliers" :precision="0" valueStyle="color: #3f8600" /></a-card></a-col>
      <a-col :span="6"><a-card :bordered="false" class="stat-card"><a-statistic title="A 级供应商数" :value="statistics.gradeACount" :precision="0" valueStyle="color: #52c41a" /></a-card></a-col>
      <a-col :span="6"><a-card :bordered="false" class="stat-card"><a-statistic title="B 级供应商数" :value="statistics.gradeBCount" :precision="0" valueStyle="color: #1890ff" /></a-card></a-col>
      <a-col :span="6"><a-card :bordered="false" class="stat-card"><a-statistic title="平均综合评分" :value="statistics.avgTotalScore" :precision="2" valueStyle="color: #722ed1" /></a-card></a-col>
    </a-row>

    <!-- TOP10 排名 -->
    <a-row :gutter="16" class="top10-row">
      <a-col :span="24">
        <a-card title="供应商绩效排名 TOP10" :bordered="false">
          <a-table :columns="top10Columns" :dataSource="top10Data" :pagination="false" rowKey="supplierCode" size="small" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <a-col :span="12">
        <a-card title="绩效等级分布" :bordered="false">
          <div ref="levelChart" class="chart-container"></div>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="综合评分对比" :bordered="false">
          <div ref="scoreChart" class="chart-container"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 数据表格 -->
    <a-card title="供应商绩效明细" :bordered="false" class="data-table-card">
      <a-table :columns="columns" :dataSource="tableData" :pagination="pagination" :loading="tableLoading" @change="handleTableChange" rowKey="id">
        <span slot="performanceLevelSlot" slot-scope="text"><a-tag :color="getLevelColor(text)">{{ text }}级</a-tag></span>
      </a-table>
    </a-card>
  </div>
</template>

<script>
import { querySupplierPerformanceList, statisticsSupplierPerformance, queryTop10Suppliers, analyzePerformanceLevelDistribution, exportSupplierPerformanceToExcel } from '@/api/report'
import * as echarts from 'echarts'

export default {
  name: 'SupplierPerformanceReport',
  data() {
    return {
      searchForm: { supplierCode: '', performanceLevel: '', statsMonth: '' },
      statistics: { totalSuppliers: 0, gradeACount: 0, gradeBCount: 0, avgTotalScore: 0 },
      top10Columns: [
        { title: '排名', dataIndex: 'ranking', key: 'ranking', width: 80, align: 'center' },
        { title: '供应商编码', dataIndex: 'supplierCode', key: 'supplierCode', width: 120 },
        { title: '供应商名称', dataIndex: 'supplierName', key: 'supplierName', width: 180 },
        { title: '综合评分', dataIndex: 'totalScore', key: 'totalScore', width: 100, align: 'right' },
        { title: '交货评分', dataIndex: 'deliveryScore', key: 'deliveryScore', width: 100, align: 'right' },
        { title: '质量评分', dataIndex: 'qualityScore', key: 'qualityScore', width: 100, align: 'right' },
        { title: '服务评分', dataIndex: 'serviceScore', key: 'serviceScore', width: 100, align: 'right' }
      ],
      top10Data: [],
      columns: [
        { title: '供应商编码', dataIndex: 'supplierCode', key: 'supplierCode', width: 120 },
        { title: '供应商名称', dataIndex: 'supplierName', key: 'supplierName', width: 180 },
        { title: '交货评分', dataIndex: 'deliveryScore', key: 'deliveryScore', width: 90, align: 'right' },
        { title: '质量评分', dataIndex: 'qualityScore', key: 'qualityScore', width: 90, align: 'right' },
        { title: '服务评分', dataIndex: 'serviceScore', key: 'serviceScore', width: 90, align: 'right' },
        { title: '综合评分', dataIndex: 'totalScore', key: 'totalScore', width: 90, align: 'right' },
        { title: '绩效等级', dataIndex: 'performanceLevel', key: 'performanceLevel', width: 90, scopedSlots: { customRender: 'performanceLevelSlot' } },
        { title: '总订单数', dataIndex: 'totalOrders', key: 'totalOrders', width: 90, align: 'right' },
        { title: '准时交货数', dataIndex: 'onTimeOrders', key: 'onTimeOrders', width: 90, align: 'right' },
        { title: '投诉次数', dataIndex: 'complaintCount', key: 'complaintCount', width: 90, align: 'right' }
      ],
      tableData: [], tableLoading: false,
      pagination: { current: 1, pageSize: 20, total: 0, showSizeChanger: true, showQuickJumper: true, showTotal: (total) => `共 ${total} 条` },
      levelChartInstance: null, scoreChartInstance: null, exportLoading: false
    }
  },
  mounted() { this.loadData(); this.loadStatistics(); this.loadTop10(); this.loadLevelChart(); this.loadScoreChart(); window.addEventListener('resize', this.handleResize) },
  beforeDestroy() { window.removeEventListener('resize', this.handleResize); if (this.levelChartInstance) { this.levelChartInstance.dispose() } if (this.scoreChartInstance) { this.scoreChartInstance.dispose() } },
  methods: {
    async loadData() { this.tableLoading = true; try { const params = { ...this.searchForm, pageNum: this.pagination.current, pageSize: this.pagination.pageSize }; const response = await querySupplierPerformanceList(params); if (response.success) { this.tableData = response.data; this.pagination.total = response.total } } catch (error) { this.$message.error('加载数据失败') } finally { this.tableLoading = false } },
    async loadStatistics() { try { const params = { statsMonth: this.searchForm.statsMonth }; const response = await statisticsSupplierPerformance(params); if (response.success) { this.statistics = response } } catch (error) { console.error('加载统计数据失败', error) } },
    async loadTop10() { try { const response = await queryTop10Suppliers(this.searchForm.statsMonth); if (response.success) { this.top10Data = response.data } } catch (error) { console.error('加载 TOP10 失败', error) } },
    async loadLevelChart() { try { const response = await analyzePerformanceLevelDistribution(this.searchForm.statsMonth); if (response.success) { this.renderLevelChart(response.data) } } catch (error) { console.error('加载等级分布图失败', error) } },
    async loadScoreChart() { try { const response = await querySupplierPerformanceList({ statsMonth: this.searchForm.statsMonth, pageNum: 1, pageSize: 10 }); if (response.success && response.data) { this.renderScoreChart(response.data) } } catch (error) { console.error('加载评分对比图失败', error) } },
    renderLevelChart(data) { const chartDom = this.$refs.levelChart; if (!chartDom) return; if (this.levelChartInstance) { this.levelChartInstance.dispose() } this.levelChartInstance = echarts.init(chartDom); const option = { tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' }, legend: { orient: 'vertical', left: 'left', data: ['A 级', 'B 级', 'C 级', 'D 级'] }, series: [{ name: '绩效等级', type: 'pie', radius: '60%', data: data.map(item => ({ value: item.count, name: item.level + '级' })) }] }; this.levelChartInstance.setOption(option) },
    renderScoreChart(data) { const chartDom = this.$refs.scoreChart; if (!chartDom) return; if (this.scoreChartInstance) { this.scoreChartInstance.dispose() } this.scoreChartInstance = echarts.init(chartDom); const option = { tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } }, legend: { data: ['交货评分', '质量评分', '服务评分'] }, xAxis: { type: 'category', data: data.map(item => item.supplierName) }, yAxis: { type: 'value', max: 100 }, series: [{ name: '交货评分', type: 'bar', data: data.map(item => item.deliveryScore), itemStyle: { color: '#1890ff' } }, { name: '质量评分', type: 'bar', data: data.map(item => item.qualityScore), itemStyle: { color: '#52c41a' } }, { name: '服务评分', type: 'bar', data: data.map(item => item.serviceScore), itemStyle: { color: '#faad14' } }] }; this.scoreChartInstance.setOption(option) },
    handleSearch() { this.pagination.current = 1; this.loadData(); this.loadStatistics(); this.loadTop10(); this.loadLevelChart(); this.loadScoreChart() },
    handleReset() { this.searchForm = { supplierCode: '', performanceLevel: '', statsMonth: '' }; this.handleSearch() },
    handleTableChange(pagination) { this.pagination = { ...this.pagination, ...pagination }; this.loadData() },
    async handleExport() { this.exportLoading = true; try { const params = { ...this.searchForm, pageNum: 1, pageSize: 10000 }; const blob = await exportSupplierPerformanceToExcel(params); const url = window.URL.createObjectURL(blob); const link = document.createElement('a'); link.href = url; link.download = `供应商绩效报表_${new Date().getTime()}.xlsx`; link.click(); window.URL.revokeObjectURL(url); this.$message.success('导出成功') } catch (error) { this.$message.error('导出失败') } finally { this.exportLoading = false } },
    getLevelColor(level) { const colorMap = { 'A': 'green', 'B': 'blue', 'C': 'orange', 'D': 'red' }; return colorMap[level] || 'default' },
    handleResize() { if (this.levelChartInstance) { this.levelChartInstance.resize() } if (this.scoreChartInstance) { this.scoreChartInstance.resize() } }
  }
}
</script>

<style lang="less" scoped>
.supplier-performance-report-container { padding: 24px; background-color: #f0f2f5; min-height: 100%; }
.search-form-card { margin-bottom: 16px; }
.stats-cards { margin-bottom: 16px; .stat-card { text-align: center; } }
.top10-row { margin-bottom: 16px; }
.charts-row { margin-bottom: 16px; .chart-container { height: 300px; width: 100%; } }
.data-table-card { margin-top: 16px; }
</style>
