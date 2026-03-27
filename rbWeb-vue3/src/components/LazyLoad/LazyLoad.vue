<template>
  <div ref="containerRef" class="lazy-load-container">
    <slot v-if="isVisible" name="default"></slot>
    <slot v-else name="placeholder">
      <div class="lazy-placeholder">
        <a-skeleton :active="true" :paragraph="{ rows: 3 }" />
      </div>
    </slot>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, defineProps, defineEmits } from 'vue'
import { Skeleton } from 'ant-design-vue'

const props = defineProps({
  threshold: {
    type: Number,
    default: 0.1
  },
  rootMargin: {
    type: String,
    default: '0px'
  }
})

const emit = defineEmits(['load'])

const containerRef = ref(null)
const isVisible = ref(false)
let observer = null

const handleIntersect = (entries) => {
  const entry = entries[0]
  if (entry.isIntersecting) {
    isVisible.value = true
    emit('load')
    if (observer) {
      observer.unobserve(entry.target)
      observer.disconnect()
      observer = null
    }
  }
}

onMounted(() => {
  if ('IntersectionObserver' in window) {
    observer = new IntersectionObserver(handleIntersect, {
      threshold: props.threshold,
      rootMargin: props.rootMargin
    })
    if (containerRef.value) {
      observer.observe(containerRef.value)
    }
  } else {
    // Fallback for browsers that don't support IntersectionObserver
    isVisible.value = true
    emit('load')
  }
})

onUnmounted(() => {
  if (observer) {
    observer.disconnect()
    observer = null
  }
})
</script>

<style scoped>
.lazy-load-container {
  position: relative;
  width: 100%;
}

.lazy-placeholder {
  width: 100%;
  padding: 20px;
  box-sizing: border-box;
}
</style>
