<template>
  <div ref="containerRef" class="lazy-component">
    <component
      v-if="isLoaded"
      :is="component"
      v-bind="$attrs"
      v-on="$listeners"
    ></component>
    <div v-else class="lazy-component-placeholder">
      <a-skeleton :active="true" :loading="true">
        <div :style="placeholderStyle"></div>
      </a-skeleton>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'

// 属性定义
const props = defineProps({
  component: {
    type: [Object, String],
    required: true
  },
  placeholder: {
    type: Object,
    default: () => ({})
  },
  threshold: {
    type: Number,
    default: 0.1
  },
  delay: {
    type: Number,
    default: 0
  }
})

// 响应式数据
const isLoaded = ref(false)
const containerRef = ref(null)
const observer = ref(null)
let delayTimer = null

// 计算属性
const placeholderStyle = computed(() => {
  return {
    width: '100%',
    height: '200px',
    background: '#f0f0f0',
    ...props.placeholder
  }
})

// 方法
const loadComponent = () => {
  if (isLoaded.value) return

  if (props.delay > 0) {
    delayTimer = setTimeout(() => {
      isLoaded.value = true
    }, props.delay)
  } else {
    isLoaded.value = true
  }
}

const handleIntersect = (entries) => {
  const entry = entries[0]
  if (entry.isIntersecting) {
    loadComponent()
    if (observer.value) {
      observer.value.unobserve(entry.target)
    }
  }
}

// 生命周期
onMounted(() => {
  // 检查IntersectionObserver支持
  if ('IntersectionObserver' in window) {
    observer.value = new IntersectionObserver(handleIntersect, {
      threshold: props.threshold
    })
    if (containerRef.value) {
      observer.value.observe(containerRef.value)
    }
  } else {
    // 不支持IntersectionObserver时直接加载
    loadComponent()
  }
})

onBeforeUnmount(() => {
  // 清理定时器
  if (delayTimer) {
    clearTimeout(delayTimer)
  }
  // 清理观察器
  if (observer.value && containerRef.value) {
    observer.value.unobserve(containerRef.value)
  }
})

// 监听组件变化
watch(() => props.component, () => {
  isLoaded.value = false
  // 重新观察
  if ('IntersectionObserver' in window && observer.value && containerRef.value) {
    observer.value.observe(containerRef.value)
  } else {
    loadComponent()
  }
})
</script>

<style scoped>
.lazy-component {
  position: relative;
}

.lazy-component-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
  background-color: #f0f0f0;
  border-radius: 4px;
}
</style>

