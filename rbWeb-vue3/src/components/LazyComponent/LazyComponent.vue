<template>
  <div class="lazy-component" ref="componentRef">
    <!-- 加载占位符 -->
    <div v-if="!isLoaded" class="lazy-component-placeholder">
      <slot name="placeholder">
        <div class="lazy-component-skeleton">
          <a-skeleton :active="true" :paragraph="{ rows: 3 }" :title="true" />
        </div>
      </slot>
    </div>

    <!-- 组件内容 -->
    <div v-else-if="isLoaded && Component" class="lazy-component-content">
      <component :is="Component" v-bind="componentProps" v-on="componentEvents" />
    </div>

    <!-- 错误提示 -->
    <div v-else-if="isError" class="lazy-component-error">
      <slot name="error">
        <div class="lazy-component-error-content">
          <a-icon type="close-circle" style="font-size: 48px; color: #f5222d" />
          <h3>组件加载失败</h3>
          <p>{{ errorMessage }}</p>
          <a-button type="primary" @click="retry">重试</a-button>
        </div>
      </slot>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  // 组件加载函数，返回Promise
  loader: {
    type: Function,
    required: true
  },
  // 组件Props
  props: {
    type: Object,
    default: () => ({})
  },
  // 预加载阈值（像素）
  preloadThreshold: {
    type: Number,
    default: 200
  },
  // 重试次数
  maxRetryCount: {
    type: Number,
    default: 3
  }
})

const emit = defineEmits(['load', 'error', 'retry'])

// 响应式数据
const componentRef = ref(null)
const isLoaded = ref(false)
const isError = ref(false)
const errorMessage = ref('')
const observer = ref(null)
const retryCount = ref(0)
const Component = ref(null)

// 计算组件Props
const componentProps = computed(() => props.props)

// 计算组件事件
const componentEvents = computed(() => {
  const events = {}
  // 将所有emit事件传递给子组件
  for (const key in emit) {
    if (typeof emit[key] === 'function') {
      events[key] = (...args) => emit(key, ...args)
    }
  }
  return events
})

// 加载组件
const loadComponent = async () => {
  if (isLoaded.value || isError.value) return

  try {
    isError.value = false
    const componentModule = await props.loader()
    Component.value = componentModule.default || componentModule
    isLoaded.value = true
    emit('load')
    cleanupObserver()
  } catch (error) {
    console.error('LazyComponent load error:', error)
    isError.value = true
    errorMessage.value = error.message || '未知错误'
    emit('error', error)
  }
}

// 重试加载
const retry = () => {
  if (retryCount.value >= props.maxRetryCount) return

  retryCount.value++
  isError.value = false
  isLoaded.value = false
  Component.value = null
  loadComponent()
  emit('retry', retryCount.value)
}

// 清理观察器
const cleanupObserver = () => {
  if (observer.value && componentRef.value) {
    observer.value.unobserve(componentRef.value)
    observer.value.disconnect()
    observer.value = null
  }
}

// 初始化观察器
const initObserver = () => {
  if (!componentRef.value) return

  // 检查浏览器是否支持IntersectionObserver
  if ('IntersectionObserver' in window) {
    observer.value = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            loadComponent()
          }
        })
      },
      {
        rootMargin: `${props.preloadThreshold}px`,
        threshold: 0.1
      }
    )

    observer.value.observe(componentRef.value)
  } else {
    // 不支持IntersectionObserver时，直接加载组件
    loadComponent()
  }
}

// 监听loader变化
watch(
  () => props.loader,
  () => {
    isLoaded.value = false
    isError.value = false
    Component.value = null
    retryCount.value = 0
    initObserver()
  }
)

// 生命周期钩子
onMounted(() => {
  initObserver()
})

onUnmounted(() => {
  cleanupObserver()
})
</script>

<style scoped>
.lazy-component {
  width: 100%;
  min-height: 200px;
  position: relative;
}

.lazy-component-placeholder,
.lazy-component-error {
  width: 100%;
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background-color: #fafafa;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.lazy-component-skeleton {
  width: 100%;
  max-width: 600px;
}

.lazy-component-content {
  width: 100%;
  animation: fadeIn 0.3s ease-in-out;
}

.lazy-component-error-content {
  text-align: center;
  color: #595959;
}

.lazy-component-error-content h3 {
  margin: 16px 0 8px;
  font-size: 18px;
  color: #262626;
}

.lazy-component-error-content p {
  margin: 0 0 24px;
  color: #8c8c8c;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>

