<template>
  <div :class="[prefixCls]">
    <ul>
      <slot></slot>
      <template v-if="maxLength > 0 && slotsLength > maxLength">
        <avatar-item :size="size">
          <avatar :size="size" :style="excessItemsStyle">{{ `+${maxLength}` }}</avatar>
        </avatar-item>
      </template>
    </ul>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import Avatar from 'ant-design-vue/es/avatar'
import AvatarItem from './Item.vue'
import { filterEmpty } from '@/components/_util/util'

// 定义属性
const props = defineProps({
  prefixCls: {
    type: String,
    default: 'ant-pro-avatar-list'
  },
  size: {
    type: [String, Number],
    default: 'default'
  },
  maxLength: {
    type: Number,
    default: 0
  },
  excessItemsStyle: {
    type: Object,
    default: () => {
      return {
        color: '#f56a00',
        backgroundColor: '#fde3cf'
      }
    }
  }
})

// 定义slots
const slots = defineSlots()

// 计算实际渲染的插槽数量
const slotsLength = computed(() => {
  return filterEmpty(slots.default || []).length
})
</script>
