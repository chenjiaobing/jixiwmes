<template>
  <div class="comprehensive-analysis-container">
    <div class="analysis-header">
      <h2>仓储综合分析报表</h2>
      <div class="header-actions">
        <el-button type="primary" @click="refreshData">刷新数据</el-button>
        <el-button @click="exportData">导出报表</el-button>
      </div>
    </div>

    <!-- 报表类型选择 -->
    <div class="report-selector">
      <el-select v-model="selectedReportType" placeholder="请选择报表类型" size="large" @change="handleReportTypeChange">
        <el-option-group label="库存分析">
          <el-option label="库存状态实时监控报表" value="inventoryStatus"></el-option>
          <el-option label="库存历史趋势分析报表" value="inventoryHistoryTrend"></el-option>
          <el-option label="库存周转率分析报表" value="inventoryTurnover"></el-option>
          <el-option label="库存分布分析报表" value="inventoryDistribution"></el-option>
          <el-option label="物料分类库存分析报表" value="materialCategoryInventory"></el-option>
          <el-option label="库存预警报表" value="inventoryWarning"></el-option>
          <el-option label="库存准确性分析报表" value="inventoryAccuracy"></el-option>
          <el-option label="多维度交叉分析报表" value="multiDimensionCrossAnalysis"></el-option>
          <el-option label="库存ABC分类分析报表" value="inventoryAbcClassification"></el-option>
          <el-option label="库存周转率ABC分析报表" value="inventoryTurnoverAbc"></el-option>
          <el-option label="仓库安全库存分析报表" value="warehouseSafetyStock"></el-option>
          <el-option label="库存盘点差异分析报表" value="inventoryCheckDifference"></el-option>
        </el-option-group>
        <el-option-group label="入库分析">
          <el-option label="入库时效分析报表" value="inboundEfficiency"></el-option>
          <el-option label="入库环节工作效率分析报表" value="inboundWorkflowEfficiency"></el-option>
          <el-option label="入库验收效率分析报表" value="inboundInspectionEfficiency"></el-option>
        </el-option-group>
        <el-option-group label="供应商分析">
          <el-option label="供应商交货准时率分析报表" value="supplierDeliveryPunctuality"></el-option>
          <el-option label="供应商供货稳定性分析报表" value="supplierSupplyStability"></el-option>
        </el-option-group>
        <el-option-group label="仓储作业效率">
          <el-option label="仓储作业效率综合分析报表" value="warehouseOperationEfficiency"></el-option>
          <el-option label="库位利用率分析报表" value="locationUtilization"></el-option>
          <el-option label="物料生命周期分析报表" value="materialLifecycle"></el-option>
          <el-option label="仓储资源利用率分析报表" value="warehouseResourceUtilization"></el-option>
          <el-option label="仓库作业时间维度分析报表" value="warehouseOperationTimeDimension"></el-option>
        </el-option-group>
        <el-option-group label="异常与监控">
          <el-option label="异常库存分析报表" value="abnormalInventory"></el-option>
          <el-option label="实时库存监控看板" value="realTimeInventoryMonitor"></el-option>
        </el-option-group>
        <el-option-group label="器具分析">
          <el-option label="器具利用率分析报表" value="containerUtilization"></el-option>
        </el-option-group>
        <el-option-group label="关联分析">
          <el-option label="库存与订单关联分析报表" value="inventoryOrder关联分析"></el-option>
        </el-option-group>
      </el-select>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-section">
      <el-form :inline="true" :model="filterParams" class="filter-form">
        <el-form-item label="物料编码">
          <el-input v-model="filterParams.materialCode" placeholder="请输入物料编码" clearable></el-input>
        </el-form-item>
        <el-form-item label="物料名称">
          <el-input v-model="filterParams.materialName" placeholder="请输入物料名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="filterParams.supplier" placeholder="请输入供应商" clearable></el-input>
        </el-form-item>
        <el-form-item label="仓库">
          <el-input v-model="filterParams.warehouse" placeholder="请输入仓库" clearable></el-input>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd"
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="applyFilter">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
      <!-- 扩展筛选区域 -->
      <slot name="filter-extend"></slot>
    </div>

    <!-- 数据可视化区域 -->
    <div class="visualization-section">
      <div v-if="loading" class="loading-container">
        <el-loading-spinner></el-loading-spinner>
        <span>数据加载中...</span>
      </div>
      <div v-else-if="chartData.length > 0" class="chart-container">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>{{ reportTitle }}</span>
              <el-select v-model="chartType" placeholder="图表类型" size="small">
                <el-option label="柱状图" value="bar"></el-option>
                <el-option label="折线图" value="line"></el-option>
                <el-option label="饼图" value="pie"></el-option>
                <el-option label="表格" value="table"></el-option>
              </el-select>
            </div>
          </template>
          <!-- 图表组件 -->
          <div v-if="chartType === 'table'" class="table-container">
            <el-table :data="chartData" style="width: 100%" stripe border>
              <el-table-column
                v-for="column in tableColumns"
                :key="column.prop"
                :prop="column.prop"
                :label="column.label"
                :width="column.width"
                :sortable="column.sortable"
              ></el-table-column>
            </el-table>
          </div>
          <div v-else class="chart-wrapper">
            <el-empty v-if="chartData.length === 0" description="暂无数据"></el-empty>
            <bar-chart v-else-if="chartType === 'bar'" :data="chartData" :x-axis-key="xAxisKey" :y-axis-key="yAxisKey" :group-key="groupKey"></bar-chart>
            <line-chart v-else-if="chartType === 'line'" :data="chartData" :x-axis-key="xAxisKey" :y-axis-key="yAxisKey" :group-key="groupKey"></line-chart>
            <pie-chart v-else-if="chartType === 'pie'" :data="chartData" :name-key="xAxisKey" :value-key="yAxisKey"></pie-chart>
          </div>
        </el-card>
      </div>
      <div v-else class="empty-container">
        <el-empty description="暂无数据，请选择报表类型并查询"></el-empty>
      </div>
    </div>

    <!-- 数据概览卡片 -->
    <div v-if="statisticsData.length > 0" class="statistics-section">
      <el-row :gutter="20">
        <el-col :xs="24"
:sm="12"
:md="8"
:lg="6"
v-for="(stat, index) in statisticsData"
:key="index">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue';
import { message } from 'ant-design-vue';
import request from '@/utils/request';
import wmsAnalysisApi from '@/api/wmsAnalysis';
import BarChart from '@/components/chart/Bar.vue';
import LineChart from '@/components/chart/LineChartMultid.vue';
import PieChart from '@/components/chart/Pie.vue';

// 使用ant-design-vue的message替代element-plus的ElMessage
const ElMessage = message;

// 响应式数据
const selectedReportType = ref('');
const filterParams = ref({
  materialCode: '',
  materialName: '',
  supplier: '',
  warehouse: ''
});
const dateRange = ref([]);
const chartData = ref([]);
const loading = ref(false);
const chartType = ref('bar');
const statisticsData = ref([]);

// 计算属性
const reportTitle = computed(() => {
  const reportMap = {
    inventoryStatus: '库存状态实时监控报表',
    inventoryHistoryTrend: '库存历史趋势分析报表',
    inventoryTurnover: '库存周转率分析报表',
    inboundEfficiency: '入库时效分析报表',
    inboundWorkflowEfficiency: '入库环节工作效率分析报表',
    supplierDeliveryPunctuality: '供应商交货准时率分析报表',
    inventoryDistribution: '库存分布分析报表',
    materialCategoryInventory: '物料分类库存分析报表',
    inventoryWarning: '库存预警报表',
    warehouseOperationEfficiency: '仓储作业效率综合分析报表',
    inventoryAccuracy: '库存准确性分析报表',
    multiDimensionCrossAnalysis: '多维度交叉分析报表',
    locationUtilization: '库位利用率分析报表',
    materialLifecycle: '物料生命周期分析报表',
    supplierSupplyStability: '供应商供货稳定性分析报表',
    warehouseResourceUtilization: '仓储资源利用率分析报表',
    abnormalInventory: '异常库存分析报表',
    realTimeInventoryMonitor: '实时库存监控看板',
    inboundInspectionEfficiency: '入库验收效率分析报表',
    inventoryAbcClassification: '库存ABC分类分析报表',
    inventoryTurnoverAbc: '库存周转率ABC分析报表',
    warehouseSafetyStock: '仓库安全库存分析报表',
    inventoryCheckDifference: '库存盘点差异分析报表',
    containerUtilization: '器具利用率分析报表',
    warehouseOperationTimeDimension: '仓库作业时间维度分析报表',
    'inventoryOrder关联分析': '库存与订单关联分析报表'
  };
  return reportMap[selectedReportType.value] || '仓储综合分析报表';
});

// 表格列配置
const tableColumns = computed(() => {
  // 根据报表类型动态生成表格列
  if (!selectedReportType.value) return [];
  
  // 默认列配置
  const defaultColumns = [
    { prop: '物料编码', label: '物料编码', width: 150, sortable: true },
    { prop: '物料名称', label: '物料名称', width: 200, sortable: true },
    { prop: '库存数量', label: '库存数量', width: 120, sortable: true },
    { prop: '可用数量', label: '可用数量', width: 120, sortable: true },
    { prop: '仓库类型', label: '仓库类型', width: 120, sortable: true },
    { prop: '供应商名称', label: '供应商名称', width: 180, sortable: true }
  ];
  
  // 根据不同报表类型调整列配置
  switch (selectedReportType.value) {
    case 'inventoryStatus':
      return defaultColumns.concat([
        { prop: '库位编码', label: '库位编码', width: 120 },
        { prop: '冻结数量', label: '冻结数量', width: 120 },
        { prop: '存储类型', label: '存储类型', width: 120 },
        { prop: '生产批次', label: '生产批次', width: 150 }
      ]);
    case 'inventoryHistoryTrend':
      return [
        { prop: '物料编码', label: '物料编码', width: 150 },
        { prop: '物料名称', label: '物料名称', width: 200 },
        { prop: '统计日期', label: '统计日期', width: 150 },
        { prop: '当日库存数量', label: '当日库存数量', width: 150 },
        { prop: '当日可用数量', label: '当日可用数量', width: 150 }
      ];
    case 'realTimeInventoryMonitor':
      return [
        { prop: '指标名称', label: '指标名称', width: 200 },
        { prop: '指标值', label: '指标值', width: 150 }
      ];
    default:
      return defaultColumns;
  }
});

// 图表配置
const xAxisKey = ref('物料编码');
const yAxisKey = ref('库存数量');
const groupKey = ref('仓库类型');

// 监听报表类型变化，更新图表配置
watch(selectedReportType, (newType) => {
  // 根据报表类型更新图表配置
  switch (newType) {
    case 'inventoryStatus':
      xAxisKey.value = '物料编码';
      yAxisKey.value = '库存数量';
      groupKey.value = '仓库类型';
      break;
    case 'inventoryHistoryTrend':
      xAxisKey.value = '统计日期';
      yAxisKey.value = '当日库存数量';
      groupKey.value = '物料名称';
      break;
    case 'supplierDeliveryPunctuality':
      xAxisKey.value = '供应商名称';
      yAxisKey.value = '准时率';
      groupKey.value = '';
      break;
    case 'warehouseOperationEfficiency':
      xAxisKey.value = '作业类型';
      yAxisKey.value = '总作业次数';
      groupKey.value = '';
      break;
    case 'realTimeInventoryMonitor':
      xAxisKey.value = '指标名称';
      yAxisKey.value = '指标值';
      groupKey.value = '';
      break;
    default:
      xAxisKey.value = '物料编码';
      yAxisKey.value = '库存数量';
      groupKey.value = '仓库类型';
  }
});

// 方法
const handleReportTypeChange = () => {
  // 报表类型变化时，重新查询数据
  applyFilter();
};

const applyFilter = async () => {
  if (!selectedReportType.value) {
    ElMessage.warning('请先选择报表类型');
    return;
  }

  loading.value = true;
  try {
    // 构建请求参数
    const params = {
      ...filterParams.value,
      startTime: dateRange.value[0] || '',
      endTime: dateRange.value[1] || ''
    };

    // 根据报表类型调用对应的API
    const apiUrl = wmsAnalysisApi.comprehensiveReport[selectedReportType.value];
    const response = await request({ url: apiUrl, method: 'get', params });
    
    if (response.success) {
      chartData.value = response.result;
      // 生成统计数据
      generateStatisticsData(response.result);
    } else {
      ElMessage.error(response.message || '获取数据失败');
      chartData.value = [];
      statisticsData.value = [];
    }
  } catch (error) {
    ElMessage.error('获取数据失败: ' + error.message);
    chartData.value = [];
    statisticsData.value = [];
  } finally {
    loading.value = false;
  }
};

const generateStatisticsData = (data) => {
  if (!data || data.length === 0) {
    statisticsData.value = [];
    return;
  }

  // 根据报表类型生成统计数据
  switch (selectedReportType.value) {
    case 'inventoryStatus':
      // 计算总库存数量、可用库存、冻结库存等
      const totalStock = data.reduce((sum, item) => sum + (item['库存数量'] || 0), 0);
      const totalUsable = data.reduce((sum, item) => sum + (item['可用数量'] || 0), 0);
      const totalFrozen = totalStock - totalUsable;
      const materialCount = new Set(data.map(item => item['物料编码'])).size;
      
      statisticsData.value = [
        { label: '总库存数量', value: totalStock.toLocaleString() },
        { label: '总可用库存', value: totalUsable.toLocaleString() },
        { label: '总冻结库存', value: totalFrozen.toLocaleString() },
        { label: '物料种类', value: materialCount }
      ];
      break;
    case 'realTimeInventoryMonitor':
      // 直接使用返回的指标数据
      statisticsData.value = data.map(item => ({
        label: item['指标名称'],
        value: item['指标值']
      }));
      break;
    case 'warehouseOperationEfficiency':
      // 计算作业总量、平均时长等
      const totalOperations = data.reduce((sum, item) => sum + (item['总作业次数'] || 0), 0);
      const totalQuantity = data.reduce((sum, item) => sum + (item['总作业数量'] || 0), 0);
      const avgDuration = data.reduce((sum, item) => sum + (item['平均作业时长分钟'] || 0), 0) / data.length;
      
      statisticsData.value = [
        { label: '总作业次数', value: totalOperations.toLocaleString() },
        { label: '总作业数量', value: totalQuantity.toLocaleString() },
        { label: '平均作业时长', value: avgDuration.toFixed(2) + ' 分钟' }
      ];
      break;
    default:
      // 默认统计数据
      statisticsData.value = [
        { label: '数据条数', value: data.length.toLocaleString() },
        { label: '物料种类', value: new Set(data.map(item => item['物料编码'])).size },
        { label: '供应商数量', value: new Set(data.map(item => item['供应商名称'])).size }
      ];
  }
};

const resetFilter = () => {
  filterParams.value = {
    materialCode: '',
    materialName: '',
    supplier: '',
    warehouse: ''
  };
  dateRange.value = [];
};

const refreshData = () => {
  applyFilter();
};

const exportData = () => {
  if (!selectedReportType.value || chartData.value.length === 0) {
    ElMessage.warning('暂无数据可导出');
    return;
  }
  // 这里可以实现数据导出功能
  ElMessage.info('导出功能开发中');
};
</script>

<style scoped>
.comprehensive-analysis-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.analysis-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.analysis-header h2 {
  margin: 0;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.report-selector {
  margin-bottom: 20px;
}

.report-selector .el-select {
  width: 100%;
}

.filter-section {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  align-items: center;
}

.visualization-section {
  margin-bottom: 20px;
}

.chart-container {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.chart-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  font-weight: bold;
  font-size: 16px;
}

.chart-wrapper {
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.table-container {
  max-height: 500px;
  overflow: auto;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.loading-container span {
  margin-top: 10px;
  color: #666;
}

.empty-container {
  background-color: #fff;
  border-radius: 8px;
  padding: 60px 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.statistics-section {
  margin-top: 20px;
}

.stat-card {
  height: 120px;
}

.stat-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}
</style>
