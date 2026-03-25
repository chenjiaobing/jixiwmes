<template>
  <view class="wms-analysis-index">
    <view class="header">
      <text class="title">WMS高级分析</text>
    </view>

    <!-- 分析功能卡片 -->
    <view class="analysis-cards">
      <view class="card" @click="navigateToPage('comprehensiveAnalysis')">
        <view class="card-icon">📊</view>
        <view class="card-content">
          <text class="card-title">仓储综合分析</text>
          <text class="card-desc">多维度仓库数据分析与可视化</text>
        </view>
        <view class="card-arrow">→</view>
      </view>

      <view class="card" @click="showComingSoon">
        <view class="card-icon">📈</view>
        <view class="card-content">
          <text class="card-title">需求预测分析</text>
          <text class="card-desc">基于历史数据的智能需求预测</text>
        </view>
        <view class="card-arrow">→</view>
      </view>

      <view class="card" @click="showComingSoon">
        <view class="card-icon">💡</view>
        <view class="card-content">
          <text class="card-title">库存健康度评分</text>
          <text class="card-desc">评估库存健康状态，提供优化建议</text>
        </view>
        <view class="card-arrow">→</view>
      </view>

      <view class="card" @click="showComingSoon">
        <view class="card-icon">⚡</view>
        <view class="card-content">
          <text class="card-title">订单履行效率</text>
          <text class="card-desc">分析订单处理流程，提升履行效率</text>
        </view>
        <view class="card-arrow">→</view>
      </view>

      <view class="card" @click="showComingSoon">
        <view class="card-icon">🏆</view>
        <view class="card-content">
          <text class="card-title">供应商绩效</text>
          <text class="card-desc">评估供应商表现，优化供应链管理</text>
        </view>
        <view class="card-arrow">→</view>
      </view>

      <view class="card" @click="showComingSoon">
        <view class="card-icon">🔄</view>
        <view class="card-content">
          <text class="card-title">库存周转率</text>
          <text class="card-desc">分析库存周转情况，提高资金利用率</text>
        </view>
        <view class="card-arrow">→</view>
      </view>
    </view>

    <!-- 快捷入口 -->
    <view class="quick-entries">
      <view class="section-title">快捷入口</view>
      <view class="entry-grid">
        <view class="entry-item" @click="navigateToPage('comprehensiveAnalysis')">
          <view class="entry-icon">📊</view>
          <text class="entry-text">实时库存监控</text>
        </view>
        <view class="entry-item" @click="navigateToPage('comprehensiveAnalysis')">
          <view class="entry-icon">📉</view>
          <text class="entry-text">库存趋势分析</text>
        </view>
        <view class="entry-item" @click="navigateToPage('comprehensiveAnalysis')">
          <view class="entry-icon">⚠️</view>
          <text class="entry-text">库存预警</text>
        </view>
        <view class="entry-item" @click="navigateToPage('comprehensiveAnalysis')">
          <view class="entry-icon">📦</view>
          <text class="entry-text">仓储资源利用</text>
        </view>
      </view>
    </view>

    <!-- 系统公告 -->
    <view class="announcement">
      <view class="section-title">系统公告</view>
      <view class="announcement-content">
        <text class="announcement-text">🎉 WMS高级分析功能已上线，包含63种仓库分析报表，支持多维度数据可视化。</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 页面数据
    };
  },
  methods: {
    // 导航到指定页面
    navigateToPage(pageName) {
      uni.navigateTo({
        url: `./${pageName}`
      });
    },
    
    // 显示即将上线提示
    showComingSoon() {
      uni.showToast({
        title: '功能即将上线',
        icon: 'none',
        duration: 2000
      });
    }
  }
};
</script>

<style scoped>
.wms-analysis-index {
  padding: 16rpx;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.header {
  padding: 20rpx 0;
  margin-bottom: 20rpx;
  border-bottom: 2rpx solid #e8e8e8;
}

.title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

/* 分析功能卡片 */
.analysis-cards {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  margin-bottom: 30rpx;
}

.card {
  display: flex;
  align-items: center;
  background-color: white;
  border-radius: 12rpx;
  padding: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
  transition: transform 0.2s ease;
}

.card:active {
  transform: scale(0.98);
}

.card-icon {
  font-size: 60rpx;
  margin-right: 20rpx;
}

.card-content {
  flex: 1;
}

.card-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 8rpx;
  display: block;
}

.card-desc {
  font-size: 24rpx;
  color: #666;
  display: block;
  line-height: 32rpx;
}

.card-arrow {
  font-size: 32rpx;
  color: #999;
}

/* 快捷入口 */
.quick-entries {
  margin-bottom: 30rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 16rpx;
  padding: 0 8rpx;
}

.entry-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx;
}

.entry-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  background-color: white;
  border-radius: 12rpx;
  padding: 24rpx 16rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
  transition: transform 0.2s ease;
}

.entry-item:active {
  transform: scale(0.95);
}

.entry-icon {
  font-size: 48rpx;
  margin-bottom: 12rpx;
}

.entry-text {
  font-size: 24rpx;
  color: #666;
  text-align: center;
  line-height: 32rpx;
}

/* 系统公告 */
.announcement {
  background-color: white;
  border-radius: 12rpx;
  padding: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.announcement-content {
  background-color: #f0f9ff;
  border-left: 6rpx solid #409eff;
  padding: 16rpx;
  border-radius: 8rpx;
}

.announcement-text {
  font-size: 24rpx;
  color: #666;
  line-height: 36rpx;
}
</style>