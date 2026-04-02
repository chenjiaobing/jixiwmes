<template>
  <view class="comprehensive-analysis-container">
    <view class="header">
      <text class="title">仓储综合分析</text>
      <view class="header-actions">
        <button class="refresh-btn" @click="refreshData">刷新</button>
      </view>
    </view>

    <!-- 报表类型选择 -->
    <view class="report-selector">
      <picker mode="selector" :range="reportTypes" :range-key="'label'" v-model="selectedReportIndex" @change="handleReportTypeChange">
        <view class="picker-show">
          {{ selectedReportType.label || '请选择报表类型' }}
        </view>
      </picker>
    </view>

    <!-- 筛选条件 -->
    <view class="filter-section">
      <view class="filter-item">
        <text class="filter-label">物料编码</text>
        <input class="filter-input" v-model="filterParams.materialCode" placeholder="请输入物料编码" />
      </view>
      <view class="filter-item">
        <text class="filter-label">物料名称</text>
        <input class="filter-input" v-model="filterParams.materialName" placeholder="请输入物料名称" />
      </view>
      <view class="filter-item">
        <text class="filter-label">供应商</text>
        <input class="filter-input" v-model="filterParams.supplier" placeholder="请输入供应商" />
      </view>
      <view class="filter-item">
        <text class="filter-label">时间范围</text>
        <view class="date-range">
          <picker mode="date" :value="startDate" @change="handleStartDateChange">
            <view class="date-picker">{{ startDate || '开始日期' }}</view>
          </picker>
          <text class="date-separator">至</text>
          <picker mode="date" :value="endDate" @change="handleEndDateChange">
            <view class="date-picker">{{ endDate || '结束日期' }}</view>
          </picker>
        </view>
      </view>
      <view class="filter-buttons">
        <button class="query-btn" @click="applyFilter">查询</button>
        <button class="reset-btn" @click="resetFilter">重置</button>
      </view>
    </view>

    <!-- 数据加载状态 -->
    <view v-if="loading" class="loading-container">
      <view class="loading-spinner"></view>
      <text class="loading-text">数据加载中...</text>
    </view>

    <!-- 数据概览卡片 -->
    <view v-else-if="statisticsData.length > 0" class="statistics-section">
      <view v-for="(stat, index) in statisticsData" :key="index" class="stat-card">
        <view class="stat-value">{{ stat.value }}</view>
        <view class="stat-label">{{ stat.label }}</view>
      </view>
    </view>

    <!-- 数据可视化区域 -->
    <view v-if="!loading && chartData.length > 0" class="visualization-section">
      <view class="chart-header">
        <text class="chart-title">{{ selectedReportType.label }}</text>
        <picker mode="selector" :range="chartTypes" v-model="selectedChartTypeIndex" @change="handleChartTypeChange">
          <view class="chart-type-picker">
            {{ chartTypes[selectedChartTypeIndex] }}
          </view>
        </picker>
      </view>

      <!-- 表格视图 -->
      <view v-if="chartTypes[selectedChartTypeIndex] === '表格'" class="table-container">
        <scroll-view scroll-x="true" scroll-y="true" class="table-scroll">
          <table>
            <thead>
              <tr>
                <th v-for="column in tableColumns" :key="column.prop">{{ column.label }}</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(row, index) in chartData" :key="index">
                <td v-for="column in tableColumns" :key="column.prop">
                  {{ row[column.prop] }}
                </td>
              </tr>
            </tbody>
          </table>
        </scroll-view>
      </view>

      <!-- 图表视图 -->
      <view v-else class="chart-container">
        <view v-if="chartData.length === 0" class="empty-data">
          <text>暂无数据</text>
        </view>
        <view v-else class="chart-placeholder">
          <text>{{ chartTypes[selectedChartTypeIndex] }}图表 - 开发中</text>
        </view>
      </view>
    </view>

    <!-- 空数据状态 -->
    <view v-else-if="!loading" class="empty-container">
      <text class="empty-text">请选择报表类型并查询</text>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 报表类型数据
      reportTypes: [
        { label: '库存状态实时监控报表', value: 'inventoryStatus' },
        { label: '库存历史趋势分析报表', value: 'inventoryHistoryTrend' },
        { label: '库存周转率分析报表', value: 'inventoryTurnover' },
        { label: '入库时效分析报表', value: 'inboundEfficiency' },
        { label: '供应商交货准时率分析报表', value: 'supplierDeliveryPunctuality' },
        { label: '库存分布分析报表', value: 'inventoryDistribution' },
        { label: '物料分类库存分析报表', value: 'materialCategoryInventory' },
        { label: '库存预警报表', value: 'inventoryWarning' },
        { label: '仓储作业效率综合分析报表', value: 'warehouseOperationEfficiency' },
        { label: '实时库存监控看板', value: 'realTimeInventoryMonitor' }
      ],
      selectedReportIndex: 0,
      selectedReportType: {},
      
      // 图表类型
      chartTypes: ['表格', '柱状图', '折线图', '饼图'],
      selectedChartTypeIndex: 0,
      
      // 筛选参数
      filterParams: {
        materialCode: '',
        materialName: '',
        supplier: '',
        warehouse: ''
      },
      startDate: '',
      endDate: '',
      
      // 数据
      chartData: [],
      statisticsData: [],
      loading: false,
      
      // 表格列配置
      tableColumns: []
    };
  },
  
  onLoad() {
    // 初始化选择的报表类型
    this.selectedReportType = this.reportTypes[0];
    // 设置默认表格列
    this.setTableColumns();
  },
  
  methods: {
    // 设置表格列
    setTableColumns() {
      const reportValue = this.selectedReportType.value;
      // 根据报表类型设置不同的表格列
      switch (reportValue) {
        case 'inventoryStatus':
          this.tableColumns = [
            { prop: '物料编码', label: '物料编码' },
            { prop: '物料名称', label: '物料名称' },
            { prop: '库位编码', label: '库位编码' },
            { prop: '库存数量', label: '库存数量' },
            { prop: '可用数量', label: '可用数量' },
            { prop: '冻结数量', label: '冻结数量' },
            { prop: '仓库类型', label: '仓库类型' }
          ];
          break;
        case 'inventoryHistoryTrend':
          this.tableColumns = [
            { prop: '物料编码', label: '物料编码' },
            { prop: '物料名称', label: '物料名称' },
            { prop: '统计日期', label: '统计日期' },
            { prop: '当日库存数量', label: '当日库存' },
            { prop: '当日可用数量', label: '当日可用' }
          ];
          break;
        case 'realTimeInventoryMonitor':
          this.tableColumns = [
            { prop: '指标名称', label: '指标名称' },
            { prop: '指标值', label: '指标值' }
          ];
          break;
        default:
          this.tableColumns = [
            { prop: '物料编码', label: '物料编码' },
            { prop: '物料名称', label: '物料名称' },
            { prop: '库存数量', label: '库存数量' },
            { prop: '供应商名称', label: '供应商' },
            { prop: '仓库类型', label: '仓库类型' }
          ];
      }
    },
    
    // 报表类型变化处理
    handleReportTypeChange(e) {
      this.selectedReportIndex = e.detail.value;
      this.selectedReportType = this.reportTypes[this.selectedReportIndex];
      this.setTableColumns();
      this.applyFilter();
    },
    
    // 图表类型变化处理
    handleChartTypeChange(e) {
      this.selectedChartTypeIndex = e.detail.value;
    },
    
    // 开始日期变化
    handleStartDateChange(e) {
      this.startDate = e.detail.value;
    },
    
    // 结束日期变化
    handleEndDateChange(e) {
      this.endDate = e.detail.value;
    },
    
    // 应用筛选
    applyFilter() {
      this.loading = true;
      
      // 构建请求参数
      const params = {
        ...this.filterParams,
        startTime: this.startDate,
        endTime: this.endDate
      };
      
      // 模拟API请求
      setTimeout(() => {
        // 模拟数据
        const mockData = this.generateMockData();
        this.chartData = mockData;
        this.generateStatisticsData(mockData);
        this.loading = false;
      }, 1000);
    },
    
    // 生成模拟数据
    generateMockData() {
      const reportValue = this.selectedReportType.value;
      
      if (reportValue === 'realTimeInventoryMonitor') {
        // 实时监控看板数据
        return [
          { '指标名称': '总库存数量', '指标值': '12580' },
          { '指标名称': '总可用库存', '指标值': '10250' },
          { '指标名称': '总冻结库存', '指标值': '2330' },
          { '指标名称': '物料种类', '指标值': '256' },
          { '指标名称': '高库存物料', '指标值': '12' },
          { '指标名称': '低库存物料', '指标值': '8' }
        ];
      } else if (reportValue === 'inventoryStatus') {
        // 库存状态数据
        return [
          {
            '物料编码': 'MAT001',
            '物料名称': '物料A',
            '库位编码': 'A01-01-01',
            '库存数量': 1500,
            '可用数量': 1200,
            '冻结数量': 300,
            '仓库类型': '原材料库'
          },
          {
            '物料编码': 'MAT002',
            '物料名称': '物料B',
            '库位编码': 'A01-02-01',
            '库存数量': 2000,
            '可用数量': 1800,
            '冻结数量': 200,
            '仓库类型': '原材料库'
          },
          {
            '物料编码': 'MAT003',
            '物料名称': '物料C',
            '库位编码': 'B01-01-01',
            '库存数量': 1800,
            '可用数量': 1800,
            '冻结数量': 0,
            '仓库类型': '成品库'
          }
        ];
      } else {
        // 通用模拟数据
        return [
          {
            '物料编码': 'MAT001',
            '物料名称': '物料A',
            '供应商名称': '供应商1',
            '库存数量': 1500,
            '仓库类型': '原材料库'
          },
          {
            '物料编码': 'MAT002',
            '物料名称': '物料B',
            '供应商名称': '供应商2',
            '库存数量': 2000,
            '仓库类型': '原材料库'
          },
          {
            '物料编码': 'MAT003',
            '物料名称': '物料C',
            '供应商名称': '供应商3',
            '库存数量': 1800,
            '仓库类型': '成品库'
          }
        ];
      }
    },
    
    // 生成统计数据
    generateStatisticsData(data) {
      if (!data || data.length === 0) {
        this.statisticsData = [];
        return;
      }
      
      const reportValue = this.selectedReportType.value;
      
      if (reportValue === 'realTimeInventoryMonitor') {
        // 直接使用返回的指标数据
        this.statisticsData = data;
      } else {
        // 计算统计数据
        const totalStock = data.reduce((sum, item) => sum + (item['库存数量'] || 0), 0);
        const supplierCount = new Set(data.map(item => item['供应商名称'])).size;
        const materialCount = data.length;
        
        this.statisticsData = [
          { label: '总库存数量', value: totalStock.toLocaleString() },
          { label: '物料种类', value: materialCount },
          { label: '供应商数量', value: supplierCount }
        ];
      }
    },
    
    // 重置筛选
    resetFilter() {
      this.filterParams = {
        materialCode: '',
        materialName: '',
        supplier: '',
        warehouse: ''
      };
      this.startDate = '';
      this.endDate = '';
    },
    
    // 刷新数据
    refreshData() {
      this.applyFilter();
    }
  }
};
</script>

<style scoped>
.comprehensive-analysis-container {
  padding: 16rpx;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
  padding: 16rpx 0;
  border-bottom: 2rpx solid #e8e8e8;
}

.title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 10rpx;
}

.refresh-btn {
  padding: 10rpx 20rpx;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 8rpx;
  font-size: 28rpx;
}

.report-selector {
  margin-bottom: 20rpx;
  background-color: white;
  border-radius: 8rpx;
  padding: 0 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.picker-show {
  height: 80rpx;
  line-height: 80rpx;
  font-size: 32rpx;
  color: #333;
}

.filter-section {
  background-color: white;
  border-radius: 8rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.filter-item {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
}

.filter-label {
  width: 150rpx;
  font-size: 28rpx;
  color: #666;
}

.filter-input {
  flex: 1;
  height: 60rpx;
  border: 2rpx solid #e8e8e8;
  border-radius: 8rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
}

.date-range {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.date-picker {
  flex: 1;
  height: 60rpx;
  border: 2rpx solid #e8e8e8;
  border-radius: 8rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  line-height: 60rpx;
  text-align: center;
  background-color: white;
}

.date-separator {
  font-size: 28rpx;
  color: #999;
}

.filter-buttons {
  display: flex;
  gap: 20rpx;
  justify-content: flex-end;
  margin-top: 20rpx;
}

.query-btn {
  padding: 12rpx 30rpx;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 8rpx;
  font-size: 28rpx;
}

.reset-btn {
  padding: 12rpx 30rpx;
  background-color: #f5f7fa;
  color: #606266;
  border: 2rpx solid #dcdfe6;
  border-radius: 8rpx;
  font-size: 28rpx;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300rpx;
}

.loading-spinner {
  width: 60rpx;
  height: 60rpx;
  border: 6rpx solid #e8e8e8;
  border-top-color: #409eff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  margin-top: 20rpx;
  font-size: 28rpx;
  color: #666;
}

.statistics-section {
  display: flex;
  gap: 20rpx;
  margin-bottom: 20rpx;
  flex-wrap: wrap;
}

.stat-card {
  flex: 1;
  min-width: 200rpx;
  background-color: white;
  border-radius: 8rpx;
  padding: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
  text-align: center;
}

.stat-value {
  font-size: 36rpx;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 10rpx;
}

.stat-label {
  font-size: 24rpx;
  color: #666;
}

.visualization-section {
  background-color: white;
  border-radius: 8rpx;
  padding: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #e8e8e8;
}

.chart-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.chart-type-picker {
  height: 50rpx;
  padding: 0 20rpx;
  border: 2rpx solid #e8e8e8;
  border-radius: 8rpx;
  font-size: 28rpx;
  line-height: 50rpx;
  background-color: white;
}

.table-container {
  margin-bottom: 20rpx;
}

.table-scroll {
  width: 100%;
  height: 500rpx;
  border: 2rpx solid #e8e8e8;
  border-radius: 8rpx;
}

table {
  width: 100%;
  border-collapse: collapse;
  background-color: white;
}

th, td {
  padding: 15rpx;
  border: 2rpx solid #e8e8e8;
  text-align: center;
  font-size: 28rpx;
}

th {
  background-color: #f5f7fa;
  font-weight: bold;
  color: #333;
}

td {
  color: #666;
}

.chart-container {
  height: 400rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fafafa;
  border-radius: 8rpx;
}

.chart-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #999;
  font-size: 28rpx;
}

.empty-data {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #999;
  font-size: 28rpx;
}

.empty-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 300rpx;
  background-color: white;
  border-radius: 8rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.empty-text {
  font-size: 32rpx;
  color: #999;
}
</style>