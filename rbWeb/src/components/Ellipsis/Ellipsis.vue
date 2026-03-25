<template>
  <a-tooltip v-if="showTooltip" :title="text">
    <span>{{ truncatedText }}</span>
  </a-tooltip>
  <span v-else>{{ text }}</span>
</template>

<script setup>
import { computed } from 'vue'
import { cutStrByFullLength, getStrFullLength } from '@/components/_util/StringUtil'

// 定义属性
const props = defineProps({
  prefixCls: {
    type: String,
    default: 'ant-pro-ellipsis'
  },
  tooltip: {
    type: Boolean,
    default: true
  },
  length: {
    type: Number,
    default: 25
  },
  lines: {
    type: Number,
    default: 1
  },
  fullWidthRecognition: {
    type: Boolean,
    default: false
  }
})

// 定义slots
const slots = defineSlots()

// 计算文本内容
const text = computed(() => {
  if (slots.default) {
    return slots.default.map(vNode => vNode.text || '').join('')
  }
  return ''
})

// 计算是否需要显示tooltip
const showTooltip = computed(() => {
  return props.tooltip && getStrFullLength(text.value) > props.length
})

// 计算截断后的文本
const truncatedText = computed(() => {
  return cutStrByFullLength(text.value, props.length) + '…'
})
</script>
