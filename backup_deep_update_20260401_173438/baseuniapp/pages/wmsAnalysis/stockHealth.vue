<template>
  <view class="stock-health-container">
    <!-- 顶部导航栏 -->
    <view class="header">
      <view class="header-left" @click="goBack">
        <image src="/static/back.png" class="back-icon"></image>
      </view>
      <view class="header-title">库存健康度评分</view>
      <view class="header-right" @click="showFilter = !showFilter">
        <image src="/static/filter.png" class="filter-icon"></image>
      </view>
    </view>

    <!-- 筛选条件 -->
    <view class="filter-panel" v-if="showFilter">
      <view class="filter-item">
        <view class="filter-label">物料编码</view>
        <input type="text" v-model="filterForm.materialCode" placeholder="请输入物料编码" class="filter-input" />
      </view>
      <view class="filter-item">
        <view class="filter-label">物料名称</view>
        <input type="text" v-model="filterForm.materialName" placeholder="请输入物料名称" class="filter-input" />
      </view>
      <view class="filter-item">
        <view class="filter-label">仓库编码</view>
        <input type="text" v-model="filterForm.warehouseCode" placeholder="请输入仓库编码" class="filter-input" />
      </view>
      <view class="filter-actions">
        <button class="btn-reset" @click="resetFilter">重置</button>
        <button class="btn-search" @click="handleSearch">查询</button>
      </view>
    </view>

    <!-- 健康度分布图表 -->
    <view class="chart-section">
      <view class="section-title">健康度分布</view>
      <view class="chart-container">
        <!-- 这里可以集成ECharts或其他图表库 -->
        <view class="mock-chart">
          <view class="chart-placeholder">健康度分布图表</view>
        </view>
      </view>
    </view>

    <!-- 健康度数据列表 -->
    <view class="data-section">
      <view class="section-title">健康度详情</view>
      <scroll-view scroll-y="true" class="data-list" :scroll-top="scrollTop">
        <view class="data-item" v-for="(item, index) in dataList" :key="index">
          <view class="item-header">
            <view class="item-title">{{ item.materialName }}</view>
            <view class="health-score" :class="getScoreClass(item.healthScore)">
              {{ item.healthScore }}
            </view>
          </view>
          <view class="item-info">
            <view class="info-row">
              <view class="info-label">物料编码:</view>
              <view class="info-value">{{ item.materialCode }}</view>
            </view>
            <view class="info-row">
              <view class="info-label">仓库编码:</view>
              <view class="info-value">{{ item.warehouseCode }}</view>
            </view>
            <view class="info-row">
              <view class="info-label">库存数量:</view>
              <view class="info-value">{{ item.stockQuantity }}</view>
            </view>
            <view class="info-row">
              <view class="info-label">周转率:</view>
              <view class="info-value">{{ item.turnoverRate }}</view>
            </view>
            <view class="info-row">
              <view class="info-label">缺货率:</view>
              <view class="info-value">{{ item.stockoutRate }}%</view>
            </view>
          </view>
        </view>
        <view class="no-data" v-if="dataList.length === 0">
          暂无数据
        </view>
      </scroll-view>
    </view>

    <!-- 分页 -->
    <view class="pagination" v-if="dataList.length > 0">
      <view class="page-info">
        共 {{ totalCount }} 条，第 {{ currentPage }}/{{ totalPages }} 页
      </view>
      <view class="page-controls">
        <button class="page-btn" @click="prevPage" :disabled="currentPage === 1">上一页</button>
        <button class="page-btn" @click="nextPage" :disabled="currentPage === totalPages">下一页</button>
      </view>
    </view>
  </view>
</template>

<script>
  import { ref, reactive, onMounted } from 'vue';
  import { useRouter } from 'vue-router';
  import wmsAnalysisApi from '@/api/wmsAnalysis';
  import { request } from '@/utils/utils';

  export default {
    name: 'StockHealthScore',
    setup() {
      const router = useRouter();
      
      // 响应式数据
      const showFilter = ref(false);
      const scrollTop = ref(0);
      const loading = ref(false);
      
      // 筛选表单
      const filterForm = reactive({
        materialCode: '',
        materialName: '',
        warehouseCode: ''
      });
      
      // 分页数据
      const currentPage = ref(1);
      const pageSize = ref(10);
      const totalCount = ref(0);
      const totalPages = ref(0);
      
      // 数据列表
      const dataList = ref([
        // 模拟数据
        {
          materialCode: 'MAT001',
          materialName: '测试物料1',
          warehouseCode: 'WH001',
          stockQuantity: 100,
          healthScore: 92,
          turnoverRate: 4.5,
          stockoutRate: 1.2
        },
        {
          materialCode: 'MAT002',
          materialName: '测试物料2',
          warehouseCode: 'WH001',
          stockQuantity: 200,
          healthScore: 78,
          turnoverRate: 3.2,
          stockoutRate: 3.5
        },
        {
          materialCode: 'MAT003',
          materialName: '测试物料3',
          warehouseCode: 'WH002',
          stockQuantity: 50,
          healthScore: 65,
          turnoverRate: 2.1,
          stockoutRate: 5.8
        }
      ]);

      // 返回上一页
      const goBack = () => {
        router.back();
      };

      // 获取评分对应的样式类
      const getScoreClass = (score) => {
        if (score >= 80) return 'score-excellent';
        if (score >= 60) return 'score-good';
        return 'score-poor';
      };

      // 重置筛选条件
      const resetFilter = () => {
        filterForm.materialCode = '';
        filterForm.materialName = '';
        filterForm.warehouseCode = '';
      };

      // 处理查询
      const handleSearch = async () => {
        try {
          loading.value = true;
          currentPage.value = 1;
          
          const params = {
            ...filterForm,
            page: currentPage.value,
            limit: pageSize.value
          };
          
          // 调用API获取数据
          const result = await request({
            url: wmsAnalysisApi.stockHealth.list,
            method: 'get',
            params
          });
          
          // 处理返回结果
          dataList.value = result.data.records || [];
          totalCount.value = result.data.total || 0;
          totalPages.value = Math.ceil(totalCount.value / pageSize.value);
          
          showFilter.value = false;
        } catch (error) {
          console.error('查询失败:', error);
          uni.showToast({
            title: '查询失败',
            icon: 'none'
          });
        } finally {
          loading.value = false;
        }
      };

      // 上一页
      const prevPage = () => {
        if (currentPage.value > 1) {
          currentPage.value--;
          handleSearch();
        }
      };

      // 下一页
      const nextPage = () => {
        if (currentPage.value < totalPages.value) {
          currentPage.value++;
          handleSearch();
        }
      };

      // 初始化数据
      const initData = () => {
        // 初始加载数据
        handleSearch();
      };

      onMounted(() => {
        initData();
      });

      return {
        showFilter,
        scrollTop,
        filterForm,
        dataList,
        currentPage,
        pageSize,
        totalCount,
        totalPages,
        goBack,
        getScoreClass,
        resetFilter,
        handleSearch,
        prevPage,
        nextPage
      };
    }
  };
</script>

<style scoped>
  .stock-health-container {
    min-height: 100vh;
    background-color: #f5f5f5;
  }

  /* 头部样式 */
  .header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 44px;
    background-color: #1890ff;
    color: #fff;
    padding: 0 16px;
  }

  .header-left, .header-right {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .back-icon, .filter-icon {
    width: 20px;
    height: 20px;
  }

  .header-title {
    font-size: 18px;
    font-weight: 600;
  }

  /* 筛选面板样式 */
  .filter-panel {
    background-color: #fff;
    padding: 16px;
    border-bottom: 1px solid #f0f0f0;
  }

  .filter-item {
    margin-bottom: 16px;
  }

  .filter-label {
    font-size: 14px;
    color: #333;
    margin-bottom: 8px;
  }

  .filter-input {
    width: 100%;
    height: 36px;
    border: 1px solid #d9d9d9;
    border-radius: 4px;
    padding: 0 12px;
    font-size: 14px;
    box-sizing: border-box;
  }

  .filter-actions {
    display: flex;
    gap: 12px;
    margin-top: 24px;
  }

  .btn-reset, .btn-search {
    flex: 1;
    height: 36px;
    border-radius: 4px;
    font-size: 14px;
    border: none;
  }

  .btn-reset {
    background-color: #f5f5f5;
    color: #333;
  }

  .btn-search {
    background-color: #1890ff;
    color: #fff;
  }

  /* 图表区域样式 */
  .chart-section {
    padding: 16px;
  }

  .section-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 12px;
    color: #333;
  }

  .chart-container {
    background-color: #fff;
    border-radius: 8px;
    padding: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    height: 200px;
  }

  .mock-chart {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #fafafa;
    border-radius: 4px;
  }

  .chart-placeholder {
    color: #999;
    font-size: 14px;
  }

  /* 数据列表样式 */
  .data-section {
    padding: 0 16px 16px;
  }

  .data-list {
    max-height: 400px;
    background-color: #fff;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }

  .data-item {
    padding: 16px;
    border-bottom: 1px solid #f0f0f0;
  }

  .data-item:last-child {
    border-bottom: none;
  }

  .item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
  }

  .item-title {
    font-size: 16px;
    font-weight: 500;
    color: #333;
  }

  .health-score {
    font-size: 18px;
    font-weight: 600;
    padding: 4px 12px;
    border-radius: 16px;
  }

  .score-excellent {
    color: #52c41a;
    background-color: #f6ffed;
  }

  .score-good {
    color: #faad14;
    background-color: #fffbe6;
  }

  .score-poor {
    color: #ff4d4f;
    background-color: #fff2f0;
  }

  .item-info {
    font-size: 14px;
  }

  .info-row {
    display: flex;
    margin-bottom: 8px;
  }

  .info-row:last-child {
    margin-bottom: 0;
  }

  .info-label {
    width: 80px;
    color: #666;
  }

  .info-value {
    color: #333;
    flex: 1;
  }

  .no-data {
    padding: 40px 0;
    text-align: center;
    color: #999;
  }

  /* 分页样式 */
  .pagination {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    background-color: #fff;
    border-top: 1px solid #f0f0f0;
  }

  .page-info {
    font-size: 14px;
    color: #666;
  }

  .page-controls {
    display: flex;
    gap: 8px;
  }

  .page-btn {
    padding: 6px 12px;
    border: 1px solid #d9d9d9;
    border-radius: 4px;
    background-color: #fff;
    font-size: 14px;
    color: #333;
  }

  .page-btn:disabled {
    color: #bfbfbf;
    background-color: #f5f5f5;
    border-color: #d9d9d9;
  }
</style>
