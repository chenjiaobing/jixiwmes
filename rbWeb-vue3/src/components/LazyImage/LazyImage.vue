<template>
  <div class="lazy-image" :class="{ 'is-loaded': isLoaded, 'is-error': isError }">
    <!-- 占位符 -->
    <div v-if="!isLoaded && !isError" class="lazy-image-placeholder" :style="placeholderStyle">
      <slot name="placeholder">
        <a-skeleton :active="true" :paragraph="{ rows: 0 }" :title="false" />
      </slot>
    </div>

    <!-- 错误提示 -->
    <div v-else-if="isError" class="lazy-image-error" @click="retry">
      <slot name="error">
        <a-icon type="picture" style="font-size: 40px; color: #ccc" />
        <span>加载失败，点击重试</span>
      </slot>
    </div>

    <!-- 图片 -->
    <img
      ref="imageRef"
      :src="isLoaded ? src : ''"
      :alt="alt"
      :title="title"
      :style="imageStyle"
      class="lazy-image-img"
      @load="onLoad"
      @error="onError"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  // 图片源地址
  src: {
    type: String,
    required: true
  },
  // 图片描述
  alt: {
    type: String,
    default: ''
  },
  // 图片标题
  title: {
    type: String,
    default: ''
  },
  // 图片宽度
  width: {
    type: [String, Number],
    default: '100%'
  },
  // 图片高度
  height: {
    type: [String, Number],
    default: 'auto'
  },
  // 淡入动画时长（毫秒）
  fadeDuration: {
    type: Number,
    default: 300
  },
  // 占位符背景色
  placeholderColor: {
    type: String,
    default: '#f5f5f5'
  },
  // 预加载阈值（像素）
  preloadThreshold: {
    type: Number,
    default: 100
  }
})

const emit = defineEmits(['load', 'error', 'retry'])

// 响应式数据
const imageRef = ref(null)
const isLoaded = ref(false)
const isError = ref(false)
const observer = ref(null)
const retryCount = ref(0)
const maxRetryCount = 3

// 计算样式
const imageStyle = computed(() => ({
  width: props.width,
  height: props.height,
  opacity: isLoaded.value ? 1 : 0,
  transition: `opacity ${props.fadeDuration}ms ease-in-out`
}))

const placeholderStyle = computed(() => ({
  width: props.width,
  height: props.height,
  backgroundColor: props.placeholderColor
}))

// 加载图片
const loadImage = () => {
  if (isLoaded.value || isError.value) return

  const img = new Image()
  img.onload = () => {
    isLoaded.value = true
    isError.value = false
    emit('load')
    cleanupObserver()
  }
  img.onerror = () => {
    isError.value = true
    emit('error')
  }
  img.src = props.src
}

// 重试加载
const retry = () => {
  if (retryCount.value >= maxRetryCount) return

  retryCount.value++
  isError.value = false
  isLoaded.value = false
  loadImage()
  emit('retry', retryCount.value)
}

// 图片加载成功
const onLoad = () => {
  isLoaded.value = true
  isError.value = false
  emit('load')
  cleanupObserver()
}

// 图片加载失败
const onError = () => {
  isError.value = true
  emit('error')
}

// 清理观察器
const cleanupObserver = () => {
  if (observer.value && imageRef.value) {
    observer.value.unobserve(imageRef.value)
    observer.value.disconnect()
    observer.value = null
  }
}

// 初始化观察器
const initObserver = () => {
  if (!imageRef.value) return

  // 检查浏览器是否支持IntersectionObserver
  if ('IntersectionObserver' in window) {
    observer.value = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            loadImage()
          }
        })
      },
      {
        rootMargin: `${props.preloadThreshold}px`,
        threshold: 0.1
      }
    )

    observer.value.observe(imageRef.value)
  } else {
    // 不支持IntersectionObserver时，直接加载图片
    loadImage()
  }
}

// 监听src变化
watch(
  () => props.src,
  () => {
    isLoaded.value = false
    isError.value = false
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
.lazy-image {
  position: relative;
  display: inline-block;
  overflow: hidden;
  vertical-align: middle;
}

.lazy-image-placeholder,
.lazy-image-error {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
  transition: all 0.3s ease;
}

.lazy-image-error {
  flex-direction: column;
  gap: 8px;
  cursor: pointer;
  color: #8c8c8c;
  font-size: 14px;

  &:hover {
    background-color: #e8e8e8;
    color: #595959;
  }
}

.lazy-image-img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.3s ease-in-out;
}

.is-loaded .lazy-image-placeholder,
.is-error .lazy-image-placeholder {
  opacity: 0;
  pointer-events: none;
}
</style>

