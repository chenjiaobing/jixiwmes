<template>
  <div class="progress-bar-container" :class="{ 'is-fixed': isFixed, 'is-visible': visible }">
    <div class="progress-bar-wrapper">
      <!-- 进度条头部 -->
      <div class="progress-bar-header" v-if="showHeader">
        <span class="progress-bar-title">{{ title }}</span>
        <a-button
          type="text"
          size="small"
          @click="handleCancel"
          v-if="showCancel"
          :disabled="!canCancel"
        >
          {{ cancelText }}
        </a-button>
      </div>

      <!-- 进度内容 -->
      <div class="progress-bar-content">
        <!-- 进度条 -->
        <div class="progress-bar-track">
          <div
            class="progress-bar-fill"
            :style="{
              width: `${progress}%`,
              backgroundColor: progressColor
            }"
          >
            <div
              class="progress-bar-text"
              :style="{
                color: textColor
              }"
            >
              {{ progressText }}
            </div>
          </div>
        </div>

        <!-- 状态信息 -->
        <div class="progress-bar-info" v-if="showInfo">
          <span class="progress-bar-message">{{ message }}</span>
          <span class="progress-bar-speed" v-if="speed">
            {{ speed }}/s
          </span>
        </div>

        <!-- 操作统计 -->
        <div class="progress-bar-stats" v-if="showStats && stats">
          <div class="stat-item">
            <span class="stat-label">成功：</span>
            <span class="stat-value stat-success">{{ stats.success }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">失败：</span>
            <span class="stat-value stat-error">{{ stats.failed }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">总数：</span>
            <span class="stat-value">{{ stats.total }}</span>
          </div>
        </div>

        <!-- 错误信息 -->
        <div class="progress-bar-errors" v-if="showErrors && errors && errors.length > 0">
          <a-collapse v-model:active-key="activeErrorKey" ghost>
            <a-collapse-panel header="错误详情" key="1">
              <div class="error-item" v-for="(error, index) in errors.slice(0, maxErrorCount)" :key="index">
                <a-icon type="close-circle" style="color: #f5222d; margin-right: 8px" />
                <span>{{ error }}</span>
              </div>
              <div v-if="errors.length > maxErrorCount" class="error-more">
                还有 {{ errors.length - maxErrorCount }} 条错误信息...
              </div>
            </a-collapse-panel>
          </a-collapse>
        </div>

        <!-- 完成操作按钮 -->
        <div class="progress-bar-actions" v-if="showActions && isCompleted">
          <a-button type="primary" size="small" @click="handleComplete">
            {{ completeText }}
          </a-button>
          <a-button
            size="small"
            @click="handleReset"
            v-if="showReset"
          >
            重置
          </a-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

const props = defineProps({
  // 可见性
  visible: {
    type: Boolean,
    default: false
  },
  // 标题
  title: {
    type: String,
    default: '批量操作'
  },
  // 进度值 (0-100)
  progress: {
    type: Number,
    default: 0
  },
  // 进度条颜色
  progressColor: {
    type: String,
    default: '#108ee9'
  },
  // 进度文本
  progressText: {
    type: String,
    default: ''
  },
  // 文本颜色
  textColor: {
    type: String,
    default: '#fff'
  },
  // 状态信息
  message: {
    type: String,
    default: ''
  },
  // 处理速度
  speed: {
    type: [Number, String],
    default: ''
  },
  // 操作统计
  stats: {
    type: Object,
    default: () => ({
      total: 0,
      success: 0,
      failed: 0
    })
  },
  // 错误信息
  errors: {
    type: Array,
    default: () => []
  },
  // 是否显示头部
  showHeader: {
    type: Boolean,
    default: true
  },
  // 是否显示信息
  showInfo: {
    type: Boolean,
    default: true
  },
  // 是否显示统计
  showStats: {
    type: Boolean,
    default: true
  },
  // 是否显示错误
  showErrors: {
    type: Boolean,
    default: true
  },
  // 是否显示操作按钮
  showActions: {
    type: Boolean,
    default: true
  },
  // 是否显示取消按钮
  showCancel: {
    type: Boolean,
    default: true
  },
  // 是否显示重置按钮
  showReset: {
    type: Boolean,
    default: false
  },
  // 是否固定定位
  isFixed: {
    type: Boolean,
    default: true
  },
  // 是否可取消
  canCancel: {
    type: Boolean,
    default: true
  },
  // 取消文本
  cancelText: {
    type: String,
    default: '取消'
  },
  // 完成文本
  completeText: {
    type: String,
    default: '确定'
  },
  // 最多显示的错误数
  maxErrorCount: {
    type: Number,
    default: 5
  }
})

const emit = defineEmits(['cancel', 'complete', 'reset'])

// 响应式数据
const activeErrorKey = ref([])

// 计算属性：是否完成
const isCompleted = computed(() => {
  return props.progress >= 100
})

// 监听进度变化，自动展开错误信息
watch(
  () => props.errors,
  (newErrors) => {
    if (newErrors && newErrors.length > 0) {
      activeErrorKey.value = ['1']
    }
  }
)

// 处理取消
const handleCancel = () => {
  emit('cancel')
}

// 处理完成
const handleComplete = () => {
  emit('complete')
}

// 处理重置
const handleReset = () => {
  emit('reset')
}
</script>

<style scoped>
.progress-bar-container {
  position: relative;
  z-index: 1000;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.progress-bar-container.is-fixed {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 10000;
}

.progress-bar-container.is-visible {
  opacity: 1;
}

.progress-bar-wrapper {
  background-color: #fff;
  border-bottom: 1px solid #e8e8e8;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  padding: 16px;
}

.progress-bar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.progress-bar-title {
  font-weight: 500;
  font-size: 16px;
  color: rgba(0, 0, 0, 0.85);
}

.progress-bar-content {
  width: 100%;
}

.progress-bar-track {
  width: 100%;
  height: 24px;
  background-color: #f5f5f5;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
  margin-bottom: 12px;
}

.progress-bar-fill {
  height: 100%;
  border-radius: 12px;
  transition: width 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.progress-bar-text {
  font-size: 12px;
  font-weight: 500;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  white-space: nowrap;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
}

.progress-bar-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
  color: rgba(0, 0, 0, 0.65);
}

.progress-bar-message {
  flex: 1;
}

.progress-bar-speed {
  font-weight: 500;
  color: #108ee9;
}

.progress-bar-stats {
  display: flex;
  gap: 24px;
  margin-bottom: 12px;
  font-size: 14px;
}

.stat-item {
  display: flex;
  align-items: center;
}

.stat-label {
  color: rgba(0, 0, 0, 0.65);
  margin-right: 4px;
}

.stat-value {
  font-weight: 500;
}

.stat-success {
  color: #52c41a;
}

.stat-error {
  color: #f5222d;
}

.progress-bar-errors {
  margin-bottom: 12px;
}

.error-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
  color: #f5222d;
}

.error-more {
  font-size: 14px;
  color: #8c8c8c;
  text-align: center;
  margin-top: 8px;
}

.progress-bar-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}
</style>

