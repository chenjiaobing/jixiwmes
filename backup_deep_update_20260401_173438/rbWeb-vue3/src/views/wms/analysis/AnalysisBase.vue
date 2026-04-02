<template>
  <div class="analysis-base">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>{{ pageTitle }}</h2>
      <div class="header-actions">
        <a-button type="primary" @click="handleExecute" v-if="showExecuteBtn">
          <template #icon><DownloadOutlined /></template>
          执行分析
        </a-button>
        <a-button @click="handleExport" v-if="showExportBtn">
          <template #icon><ExportOutlined /></template>
          导出数据
        </a-button>
      </div>
    </div>

    <!-- 筛选条件 -->
    <a-card class="filter-card" v-if="showFilter">
      <a-form layout="inline" :model="filterForm" @submit.prevent="handleSearch">
        <a-form-item label="物料编码">
          <a-input v-model:value="filterForm.materialCode" placeholder="请输入物料编码" />
        </a-form-item>
        <a-form-item label="物料名称">
          <a-input v-model:value="filterForm.materialName" placeholder="请输入物料名称" />
        </a-form-item>
        <a-form-item label="仓库编码">
          <a-input v-model:value="filterForm.warehouseCode" placeholder="请输入仓库编码" />
        </a-form-item>
        <a-form-item label="分析日期">
          <a-range-picker
            v-model:value="filterForm.analysisDateRange"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </a-form-item>
        <!-- 扩展筛选条件插槽 -->
        <slot name="filter-extend"></slot>
        <a-form-item>
          <a-button type="primary" html-type="submit">
            <template #icon><SearchOutlined /></template>
            查询
          </a-button>
          <a-button style="margin-left: 8px" @click="handleReset">
            重置
          </a-button>
        </a-form-item>
      </a-form>
    </a-card>

    <!-- 统计信息卡片 -->
    <div class="statistics-cards" v-if="statisticsData && Object.keys(statisticsData).length > 0">
      <a-card v-for="(value, key) in statisticsData" :key="key" class="stat-card">
        <div class="stat-item">
          <div class="stat-label">{{ getStatLabel(key) }}</div>
          <div class="stat-value">{{ value }}</div>
        </div>
      </a-card>
    </div>

    <!-- 图表区域 -->
    <a-card class="chart-card" v-if="showChart">
      <template #title>
        <div class="chart-title">{{ chartTitle }}</div>
      </template>
      <div ref="chartRef" class="chart-container"></div>
    </a-card>

    <!-- 数据表格 -->
    <a-card class="table-card">
      <a-table
        :columns="columns"
        :data-source="dataList"
        :pagination="pagination"
        :loading="loading"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button size="small" type="primary" @click="handleView(record)">
                查看
              </a-button>
              <slot name="action" :record="record"></slot>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 执行分析对话框 -->
    <a-modal
      v-model:open="executeModalVisible"
      title="执行分析"
      ok-text="执行"
      cancel-text="取消"
      @ok="handleExecuteConfirm"
    >
      <a-form :model="executeForm" layout="vertical">
        <a-form-item label="仓库编码" v-if="showWarehouseCode">
          <a-input v-model:value="executeForm.warehouseCode" placeholder="请输入仓库编码（可选）" />
        </a-form-item>
        <a-form-item label="分析周期（天）" v-if="showPeriodDays">
          <a-input-number
            v-model:value="executeForm.periodDays"
            :min="7"
            :max="365"
            :step="1"
            placeholder="请输入分析周期"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch, nextTick } from 'vue';
import { message } from 'ant-design-vue';
import {
  SearchOutlined,
  DownloadOutlined,
  ExportOutlined,
} from '@ant-design/icons-vue';

export default {
  name: 'AnalysisBase',
  props: {
    pageTitle: {
      type: String,
      default: '数据分析',
    },
    chartTitle: {
      type: String,
      default: '数据趋势图',
    },
    showExecuteBtn: {
      type: Boolean,
      default: true,
    },
    showExportBtn: {
      type: Boolean,
      default: true,
    },
    showFilter: {
      type: Boolean,
      default: true,
    },
    showChart: {
      type: Boolean,
      default: true,
    },
    showWarehouseCode: {
      type: Boolean,
      default: true,
    },
    showPeriodDays: {
      type: Boolean,
      default: true,
    },
    columns: {
      type: Array,
      default: () => [],
    },
  },
  emits: ['search', 'execute', 'export', 'view'],
  setup(props, { emit }) {
    // 响应式数据
    const filterForm = reactive({
      materialCode: '',
      materialName: '',
      warehouseCode: '',
      analysisDateRange: [],
    });

    const executeForm = reactive({
      warehouseCode: '',
      periodDays: 30,
    });

    const dataList = ref([]);
    const loading = ref(false);
    const executeModalVisible = ref(false);
    const chartRef = ref(null);
    const statisticsData = ref({});

    // 分页配置
    const pagination = reactive({
      current: 1,
      pageSize: 10,
      total: 0,
      showSizeChanger: true,
      pageSizeOptions: ['10', '20', '50', '100'],
      showTotal: (total) => `共 ${total} 条记录`,
    });

    // 方法
    const handleSearch = () => {
      pagination.current = 1;
      emit('search', {
        ...filterForm,
        page: pagination.current,
        limit: pagination.pageSize,
      });
    };

    const handleReset = () => {
      Object.assign(filterForm, {
        materialCode: '',
        materialName: '',
        warehouseCode: '',
        analysisDateRange: [],
      });
      handleSearch();
    };

    const handleTableChange = (paginationInfo) => {
      Object.assign(pagination, paginationInfo);
      handleSearch();
    };

    const handleExecute = () => {
      executeModalVisible.value = true;
    };

    const handleExecuteConfirm = () => {
      executeModalVisible.value = false;
      emit('execute', executeForm);
    };

    const handleExport = () => {
      emit('export', filterForm);
    };

    const handleView = (record) => {
      emit('view', record);
    };

    const getStatLabel = (key) => {
      const labelMap = {
        totalCount: '总记录数',
        avgValue: '平均值',
        maxValue: '最大值',
        minValue: '最小值',
        totalAmount: '总金额',
        typeCount: '类型统计',
        statusCount: '状态统计',
      };
      return labelMap[key] || key;
    };

    return {
      filterForm,
      executeForm,
      dataList,
      loading,
      executeModalVisible,
      chartRef,
      statisticsData,
      pagination,
      handleSearch,
      handleReset,
      handleTableChange,
      handleExecute,
      handleExecuteConfirm,
      handleExport,
      handleView,
      getStatLabel,
    };
  },
};
</script>

<style scoped>
.analysis-base {
  padding: 16px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.page-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.filter-card {
  margin-bottom: 16px;
}

.statistics-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.stat-card {
  text-align: center;
}

.stat-item {
  padding: 16px;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #1890ff;
}

.chart-card {
  margin-bottom: 16px;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
}

.chart-container {
  height: 400px;
  width: 100%;
}

.table-card {
  margin-bottom: 16px;
}
</style>

