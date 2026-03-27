<template>
  <div class="lazy-image" :style="{ width, height }">
    <img
      v-if="isLoaded"
      :src="src"
      :alt="alt"
      :class="{ 'fade-in': fadeIn }"
      @load="handleLoad"
      @error="handleError"
    />
    <div v-else class="lazy-image-placeholder" :style="placeholderStyle">
      <a-skeleton :active="true">
        <div :style="{ width, height, background: '#f0f0f0' }"></div>
      </a-skeleton>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'

// 属性定义
const props = defineProps({
  src: {
    type: String,
    required: true
  },
  alt: {
    type: String,
    default: ''
  },
  width: {
    type: String,
    default: '100%'
  },
  height: {
    type: String,
    default: 'auto'
  },
  placeholder: {
    type: String,
    default: ''
  },
  fadeIn: {
    type: Boolean,
    default: true
  },
  threshold: {
    type: Number,
    default: 0.1
  }
})

// 响应式数据
const isLoaded = ref(false)
const isError = ref(false)
const observer = ref(null)

// 计算属性
const placeholderStyle = computed(() => {
  return {
    width: props.width,
    height: props.height,
    background: props.placeholder ? `url(${props.placeholder}) no-repeat center / cover` : '#f0f0f0'
  }
})

// 方法
const handleLoad = () => {
  isLoaded.value = true
  isError.value = false
}

const handleError = () => {
  isLoaded.value = true
  isError.value = true
}

const loadImage = () => {
  if (isLoaded.value) return

  const img = new Image()
  img.onload = handleLoad
  img.onerror = handleError
  img.src = props.src
}

const handleIntersect = (entries) => {
  const entry = entries[0]
  if (entry.isIntersecting) {
    loadImage()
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
    observer.value.observe(document.querySelector('.lazy-image'))
  } else {
    // 不支持IntersectionObserver时直接加载
    loadImage()
  }
})

// 监听src变化
watch(() => props.src, () => {
  isLoaded.value = false
  isError.value = false
  if ('IntersectionObserver' in window && observer.value) {
    observer.value.observe(document.querySelector('.lazy-image'))
  } else {
    loadImage()
  }
})
</script>

<style scoped>
.lazy-image {
  position: relative;
  display: inline-block;
  overflow: hidden;
}

.lazy-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.3s ease;
}

.lazy-image .fade-in {
  animation: fadeIn 0.5s ease-in-out;
}

.lazy-image-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0f0f0;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}
</style>

