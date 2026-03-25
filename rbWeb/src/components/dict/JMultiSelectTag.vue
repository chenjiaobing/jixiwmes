<template>
  <a-checkbox-group v-if="tagType === 'checkbox'" @change="onChange" :value="arrayValue" :disabled="disabled">
    <a-checkbox v-for="(item, key) in dictOptions" :key="key" :value="item.value">{{ item.text || item.label }}</a-checkbox>
  </a-checkbox-group>

  <a-select
    v-else-if="tagType === 'select'"
    :value="arrayValue"
    @change="onChange"
    :disabled="disabled"
    mode="multiple"
    :placeholder="placeholder"
    :getPopupContainer="(node) => node.parentNode"
    optionFilterProp="children"
    :filterOption="filterOption"
    allowClear>
    <a-select-option
      v-for="(item, index) in dictOptions"
      :key="index"
      :value="item.value">
      <span style="display: inline-block;width: 100%" :title="item.text || item.label">
        {{ item.text || item.label }}
      </span>
    </a-select-option>
  </a-select>
</template>

<script setup>
import { ref, watch, onMounted, defineExpose } from 'vue'
import { ajaxGetDictItems, getDictItemsFromCache } from '@/api/api'

// 定义属性
const props = defineProps({
  dictCode: String,
  placeholder: String,
  disabled: Boolean,
  modelValue: String,
  type: String,
  options: Array
})

// 定义事件
const emit = defineEmits(['update:modelValue', 'change'])

// 响应式数据
const dictOptions = ref([])
const tagType = ref('')
const arrayValue = ref([])

// 初始化字典数据
const initDictData = () => {
  if (props.options && props.options.length > 0) {
    dictOptions.value = [...props.options]
  } else {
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
}

// 处理选择变化
const onChange = (selectedValue) => {
  const joinedValue = selectedValue.join(',')
  emit('change', joinedValue)
  emit('update:modelValue', joinedValue)
}

// 设置当前字典选项
const setCurrentDictOptions = (newDictOptions) => {
  dictOptions.value = newDictOptions
}

// 获取当前字典选项
const getCurrentDictOptions = () => {
  return dictOptions.value
}

// 过滤选项
const filterOption = (input, option) => {
  // Vue 3 中 option 结构不同，直接从 text 内容判断
  const optionText = option.text.trim().toLowerCase()
  return optionText.indexOf(input.toLowerCase()) >= 0
}

// 更新数组值
const updateArrayValue = (value) => {
  arrayValue.value = !value ? [] : value.split(',')
}

// 监听props变化
watch(
  () => props.options,
  (newOptions) => {
    if (newOptions && newOptions.length > 0) {
      setCurrentDictOptions(newOptions)
    }
  },
  { immediate: true }
)

watch(
  () => props.dictCode,
  (newDictCode) => {
    initDictData()
  },
  { immediate: true }
)

watch(
  () => props.modelValue,
  (newValue) => {
    updateArrayValue(newValue)
  },
  { immediate: true }
)

// 生命周期钩子
onMounted(() => {
  // 设置tagType
  if (!props.type || props.type === 'list_multi') {
    tagType.value = 'select'
  } else {
    tagType.value = props.type
  }
  
  // 初始化数组值
  updateArrayValue(props.modelValue)
})

// 暴露方法给父组件
defineExpose({
  setCurrentDictOptions,
  getCurrentDictOptions
})
</script>
