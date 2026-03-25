<template>
  <span>
    {{ formattedTime }}
  </span>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'

// 工具函数：补零
function fixedZero(val) {
  return val * 1 < 10 ? `0${val}` : val
}

// 定义属性
const props = defineProps({
  format: {
    type: Function,
    default: undefined
  },
  target: {
    type: [Date, Number],
    required: true
  },
  onEnd: {
    type: Function,
    default: () => {}
  }
})

// 响应式数据
const originTargetTime = ref(0)
const lastTime = ref(0)
const timer = ref(0)
const interval = ref(1000)

// 格式化时间
const formattedTime = computed(() => {
  // 使用自定义format函数或默认格式
  if (props.format) {
    return props.format(lastTime.value)
  }
  
  // 默认格式化：HH:MM:SS
  const hours = 60 * 60 * 1000
  const minutes = 60 * 1000

  const h = Math.floor(lastTime.value / hours)
  const m = Math.floor((lastTime.value - h * hours) / minutes)
  const s = Math.floor((lastTime.value - h * hours - m * minutes) / 1000)
  return `${fixedZero(h)}:${fixedZero(m)}:${fixedZero(s)}`
})

// 初始化时间
const initTime = () => {
  let targetTime = 0
  originTargetTime.value = props.target
  try {
    if (props.target instanceof Date) {
      targetTime = props.target
    } else {
      targetTime = new Date(props.target).getTime()
    }
  } catch (e) {
    throw new Error('invalid target prop')
  }

  const calculatedLastTime = targetTime - new Date().getTime()
  lastTime.value = calculatedLastTime < 0 ? 0 : calculatedLastTime
}

// 倒计时逻辑
const tick = () => {
  timer.value = setTimeout(() => {
    if (lastTime.value < interval.value) {
      clearTimeout(timer.value)
      lastTime.value = 0
      if (typeof props.onEnd === 'function') {
        props.onEnd()
      }
    } else {
      lastTime.value -= interval.value
      tick()
    }
  }, interval.value)
}

// 监听target变化
watch(
  () => props.target,
  (newTarget) => {
    if (originTargetTime.value !== newTarget) {
      initTime()
    }
  }
)

// 生命周期钩子
onMounted(() => {
  initTime()
  tick()
})

onUnmounted(() => {
  clearTimeout(timer.value)
})
</script>

<style scoped>

</style>
