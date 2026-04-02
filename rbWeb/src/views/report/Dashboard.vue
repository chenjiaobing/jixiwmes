<template>
  <div class="dashboard-container">
    <!-- 标题栏 -->
    <div class="dashboard-header">
      <h1 class="dashboard-title">供应链协同大数据屏</h1>
      <div class="dashboard-time">{{ currentTime }}</div>
    </div>

    <!-- 第一行：关键指标卡片 -->
    <a-row :gutter="16" class="metrics-row">
      <a-col :span="6">
        <a-card class="metric-card" :bordered="false">
          <a-statistic title="今日订单数" :value="metrics.orderTotal" :precision="0" valueStyle="color: #3f8600">
            <template #suffix><icon type="shopping-cart" /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card class="metric-card" :bordered="false">
          <a-statistic title="今日送货数" :value="metrics.deliveryTotal" :precision="0" valueStyle="color: #1890ff">
            <template #suffix><icon type="truck" /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card class="metric-card" :bordered="false">
          <a-statistic title="缺料预警数" :value="metrics.shortageWarning" :precision="0" valueStyle="color: #cf1322">
            <template #suffix><icon type="warning" /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card class="metric-card" :bordered="false">
          <a-statistic title="活跃供应商" :value="metrics.activeSuppliers" :precision="0" valueStyle="color: #722ed1">
            <template #suffix><icon type="team" /></template>
          </a-statistic>
        </a-card>
      </a-col>
    </a-row>

    <!-- 第二行：地图和动态 -->
    <a-row :gutter="16" class="content-row">
      <a-col :span="14">
        <a-card title="供应商地域分布" :bordered="false" class="map-card">
          <div ref="regionChart" class="chart-container"></div>
        </a-card>
      </a-col>
      <a-col :span="10">
        <a-card title="实时动态" :bordered="false" class="activity-card">
          <a-list :data-source="activities" class="activity-list" size="small">
            <a-list-item slot="renderItem" slot-scope="item">
              <a-list-item-meta>
                <span slot="title">{{ item.content }}</span>
                <span slot="description">{{ item.time }}</span>
              </a-list-item-meta>
            </a-list-item>
          </a-list>
        </a-card>
      </a-col>
    </a-row>

    <!-- 第三行：排名和趋势 -->
    <a-row :gutter="16" class="bottom-row">
      <a-col :span="12">
        <a-card title="供应商绩效排名 TOP10" :bordered="false">
          <a-table :columns="rankingColumns" :dataSource="rankingData" :pagination="false" rowKey="supplierCode" size="small" />
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="月度绩效趋势" :bordered="false">
          <div ref="trendChart" class="chart-container"></div>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script>
import { queryCoreMetrics, querySupplierRegion, queryPerformanceRanking, queryMonthlyTrend, queryRealTimeActivities } from '@/api/report'
import * as echarts from 'echarts'
import moment from 'moment'

export default {
  name: 'Dashboard',
  data() {
    return {
      currentTime: '',
      metrics: { orderTotal: 0, deliveryTotal: 0, shortageWarning: 0, activeSuppliers: 0 },
      activities: [],
      rankingColumns: [
        { title: '排名', dataIndex: 'ranking', key: 'ranking', width: 80, align: 'center' },
        { title: '供应商', dataIndex: 'supplierName', key: 'supplierName', width: 200 },
        { title: '综合评分', dataIndex: 'totalScore', key: 'totalScore', width: 100, align: 'right' },
        { title: '等级', dataIndex: 'performanceLevel', key: 'performanceLevel', width: 80, align: 'center' }
      ],
      rankingData: [],
      regionChartInstance: null,
      trendChartInstance: null,
      timer: null
    }
  },
  mounted() {
    this.updateTime()
    this.loadAllData()
    this.timer = setInterval(() => { this.updateTime(); this.loadAllData() }, 300000) // 5 分钟刷新
  },
  beforeDestroy() {
    if (this.timer) clearInterval(this.timer)
    if (this.regionChartInstance) this.regionChartInstance.dispose()
    if (this.trendChartInstance) this.trendChartInstance.dispose()
  },
  methods: {
    updateTime() { this.currentTime = moment().format('YYYY-MM-DD HH:mm:ss') },
    async loadAllData() {
      await Promise.all([
        this.loadMetrics(),
        this.loadRegionChart(),
        this.loadRanking(),
        this.loadTrendChart(),
        this.loadActivities()
      ])
    },
    async loadMetrics() {
      try {
        const response = await queryCoreMetrics()
        if (response.success && response.data) {
          const orderData = response.data.find(i => i.metric_type === '订单统计') || {}
          const deliveryData = response.data.find(i => i.metric_type === '送货统计') || {}
          const shortageData = response.data.find(i => i.metric_type === '缺料预警') || {}
          this.metrics.orderTotal = orderData.total_count || 0
          this.metrics.deliveryTotal = deliveryData.total_count || 0
          this.metrics.shortageWarning = shortageData.high_risk_count || 0
          this.metrics.activeSuppliers = 156 // 模拟数据
        }
      } catch (error) { console.error('加载指标失败', error) }
    },
    async loadRegionChart() {
      try {
        const response = await querySupplierRegion()
        if (response.success && response.data) {
          this.renderRegionChart(response.data)
        }
      } catch (error) { console.error('加载地域图失败', error) }
    },
    async loadRanking() {
      try {
        const response = await queryPerformanceRanking()
        if (response.success && response.data) {
          this.rankingData = response.data.slice(0, 10)
        }
      } catch (error) { console.error('加载排名失败', error) }
    },
    async loadTrendChart() {
      try {
        const response = await queryMonthlyTrend()
        if (response.success && response.data) {
          this.renderTrendChart(response.data)
        }
      } catch (error) { console.error('加载趋势图失败', error) }
    },
    async loadActivities() {
      try {
        const response = await queryRealTimeActivities(10)
        if (response.success && response.data) {
          this.activities = response.data.map(item => ({
            content: item.content,
            time: moment(item.create_time).format('HH:mm:ss')
          }))
        }
      } catch (error) { console.error('加载动态失败', error) }
    },
    renderRegionChart(data) {
      const chartDom = this.$refs.regionChart
      if (!chartDom) return
      if (this.regionChartInstance) this.regionChartInstance.dispose()
      this.regionChartInstance = echarts.init(chartDom)
      const option = {
        tooltip: { trigger: 'item', formatter: '{b}: {c}家' },
        visualMap: { min: 0, max: 100, left: 'left', top: 'bottom', text: ['高', '低'], calculable: true },
        series: [{
          name: '供应商数量',
          type: 'map',
          mapType: 'china',
          data: data.map(item => ({ name: item.region, value: item.supplier_count }))
        }]
      }
      this.regionChartInstance.setOption(option)
    },
    renderTrendChart(data) {
      const chartDom = this.$refs.trendChart
      if (!chartDom) return
      if (this.trendChartInstance) this.trendChartInstance.dispose()
      this.trendChartInstance = echarts.init(chartDom)
      const option = {
        tooltip: { trigger: 'axis' },
        legend: { data: ['绩效得分', '准时交货率'] },
        xAxis: { type: 'category', data: data.map(item => item.month) },
        yAxis: { type: 'value', max: 100 },
        series: [
          { name: '绩效得分', type: 'line', smooth: true, data: data.map(item => item.avg_performance_score) },
          { name: '准时交货率', type: 'line', smooth: true, data: data.map(item => item.on_time_rate) }
        ]
      }
      this.trendChartInstance.setOption(option)
    }
  }
}
</script>

<style lang="less" scoped>
.dashboard-container {
  padding: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
}

.dashboard-header {
  text-align: center;
  margin-bottom: 24px;
  .dashboard-title {
    color: white;
    font-size: 36px;
    font-weight: bold;
    margin: 0;
  }
  .dashboard-time {
    color: rgba(255, 255, 255, 0.9);
    font-size: 18px;
    margin-top: 8px;
  }
}

.metrics-row { margin-bottom: 16px; }
.content-row { margin-bottom: 16px; }
.bottom-row { }

.metric-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 8px;
  text-align: center;
}

.map-card, .activity-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 8px;
}

.chart-container { height: 350px; width: 100%; }
.activity-list { max-height: 350px; overflow-y: auto; }
</style>
