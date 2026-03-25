<template>
  <a-radio-group v-if="tagType === 'radio'" @change="handleInput" :value="getValueSting" :disabled="disabled">
    <a-radio v-for="(item, key) in dictOptions" :key="key" :value="item.value">{{ $t(item.text) }}</a-radio>
  </a-radio-group>

  <a-radio-group v-else-if="tagType === 'radioButton'" buttonStyle="solid" @change="handleInput" :value="getValueSting" :disabled="disabled">
    <a-radio-button v-for="(item, key) in dictOptions" :key="key" :value="item.value">{{ item.text }}</a-radio-button>
  </a-radio-group>

  <a-select
    v-else-if="tagType === 'select'"
    :getPopupContainer="getPopupContainer"
    :placeholder="placeholder"
    :disabled="disabled"
    :value="getValueSting"
    @change="handleInput">
    <a-select-option :value="undefined">{{ $t('请选择') }}</a-select-option>
    <a-select-option v-for="(item, key) in dictOptions" :key="key" :value="item.value">
      <span style="display: inline-block;width: 100%" :title="item.text || item.label">
        {{ item.text || item.label }}
      </span>
    </a-select-option>
  </a-select>
</template>

<script setup>
import { ref, computed, watch, onMounted, defineExpose } from 'vue'
import { useI18n } from 'vue-i18n'
import { ajaxGetDictItems, getDictItemsFromCache } from '@/api/api'

// 定义属性
const props = defineProps({
  dictCode: String,
  placeholder: String,
  triggerChange: Boolean,
  disabled: Boolean,
  modelValue: [String, Number],
  type: String,
  getPopupContainer: {
    type: Function,
    default: (node) => node.parentNode
  }
})

// 定义事件
const emit = defineEmits(['update:modelValue', 'change'])

// i18n
const { t } = useI18n()

// 响应式数据
const dictOptions = ref([])
const tagType = ref('')

// 计算属性：获取值的字符串形式
const getValueSting = computed(() => {
  // 当有null或""时不显示placeholder
  return props.modelValue != null ? props.modelValue.toString() : undefined
})

// 初始化字典数据
const initDictData = () => {
  if (!props.dictCode) return
  
  // 优先从缓存中读取字典配置
  if (getDictItemsFromCache(props.dictCode)) {
    dictOptions.value = getDictItemsFromCache(props.dictCode)
    return
  }

  // 根据字典Code, 初始化字典数组
  ajaxGetDictItems(props.dictCode, null).then((res) => {
    if (res.success) {
      dictOptions.value = res.result
    }
  })
}

// 处理输入事件
const handleInput = (e) => {
  let val
  if (tagType.value === 'radio') {
    val = e.target.value
  } else {
    val = e
  }
  
  if (props.triggerChange) {
    emit('change', val)
    emit('update:modelValue', val)
  } else {
    emit('update:modelValue', val)
  }
}

// 设置当前字典选项
const setCurrentDictOptions = (newDictOptions) => {
  dictOptions.value = newDictOptions
}

// 获取当前字典选项
const getCurrentDictOptions = () => {
  return dictOptions.value
}

// 监听dictCode变化
watch(
  () => props.dictCode,
  (newDictCode) => {
    initDictData()
  },
  { immediate: true }
)

// 生命周期钩子
onMounted(() => {
  // 设置tagType
  if (!props.type || props.type === 'list') {
    tagType.value = 'select'
  } else {
    tagType.value = props.type
  }
})

// 暴露方法给父组件
defineExpose({
  setCurrentDictOptions,
  getCurrentDictOptions
})
</script>

<style>
.ant-select-dropdown {
  width: unset !important;
  min-width: 100%;
  color: rgba(0, 0, 0, 0.65);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  border-radius: 4px;
}

</style>
