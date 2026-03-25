<template>
  <a-select
    v-if="async"
    showSearch
    labelInValue
    :disabled="disabled"
    :getPopupContainer="getParentContainer"
    @search="loadData"
    :placeholder="placeholder"
    v-model:value="selectedAsyncValue"
    style="width: 100%"
    :filterOption="false"
    @change="handleAsyncChange"
    @popupScroll="handlePopupScroll"
    @blur="handleOnBlur"
    allowClear
    :notFoundContent="loading ? undefined : null"
  >
    <template #notFoundContent>
      <a-spin v-if="loading" size="small" />
    </template>
    <a-select-option v-for="d in frontDataZ" :key="d.value" :value="d.value">{{ d.text }}</a-select-option>
  </a-select>

  <a-select
    v-else
    :getPopupContainer="getParentContainer"
    showSearch
    :disabled="disabled"
    :placeholder="placeholder"
    optionFilterProp="children"
    style="width: 100%"
    @change="handleChange"
    :filterOption="filterOption"
    @popupScroll="handlePopupScroll"
    v-model:value="selectedValue"
    @blur="handleOnBlur"
    allowClear
    @search="handleSearch"
    :notFoundContent="loading ? undefined : null"
  >
    <template #notFoundContent>
      <a-spin v-if="loading" size="small" />
    </template>
    <a-select-option v-for="(d, index) in frontDataZ" :key="index + d.value" :value="d.value">{{ d.text }}</a-select-option>
  </a-select>
</template>

<script setup>
import { ref, watch, onMounted, defineExpose, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ajaxGetDictItems, getDictItemsFromCache } from '@/api/api'
import debounce from 'lodash/debounce'
import { getAction } from '@/api/manage'
import { message } from 'ant-design-vue'

// 定义属性
const props = defineProps({
  disabled: Boolean,
  modelValue: [String, Number],
  dict: String,
  dictOptions: Array,
  async: Boolean,
  placeholder: String,
  popContainer: {
    type: String,
    default: '',
    required: false
  },
  pageSize: {
    type: Number,
    default: 10,
    required: false
  }
})

// 定义事件
const emit = defineEmits(['update:modelValue', 'change'])

// i18n
const { t } = useI18n()

// 响应式数据
const loading = ref(false)
const selectedValue = ref('')
const selectedAsyncValue = ref(null)
const options = ref([])
const frontDataZ = ref([])
const valueData = ref('')
const treePageSize = ref(200)
const scrollPage = ref(1)
const allDataZ = ref([])
let lastLoad = 0

// 防抖函数
const debouncedLoadData = debounce((value) => {
  loadData(value)
}, 800)

// 处理失焦事件
const handleOnBlur = () => {
  frontDataZ.value = options.value.slice(0, treePageSize.value)
}

// 处理下拉框滚动事件
const handlePopupScroll = (e) => {
  const { target } = e
  const scrollHeight = target.scrollHeight - target.scrollTop
  const clientHeight = target.clientHeight
  
  // 下拉框不下拉的时候
  if (scrollHeight === 0 && clientHeight === 0) {
    scrollPage.value = 1
  } else {
    // 当下拉框滚动条到达底部的时候
    if (scrollHeight < clientHeight + 5) {
      scrollPage.value = scrollPage.value + 1
      const currentScrollPage = scrollPage.value // 获取当前页
      const currentTreePageSize = treePageSize.value * (currentScrollPage || 1) // 新增数据量
      const newData = [] // 存储新增数据
      let max = '' // max 为能展示的数据的最大条数
      
      if (options.value.length > currentTreePageSize) {
        // 如果总数据的条数大于需要展示的数据
        max = currentTreePageSize
      } else {
        // 否则
        max = options.value.length
      }
      
      // 判断是否有搜索
      if (valueData.value) {
        allDataZ.value.forEach((item, index) => {
          if (index < max) {
            // 当data数组的下标小于max时
            newData.push(item)
          }
        })
      } else {
        options.value.forEach((item, index) => {
          if (index < max) {
            // 当data数组的下标小于max时
            newData.push(item)
          }
        })
      }

      frontDataZ.value = newData // 将新增的数据赋值到要显示的数组中
    }
  }
}

// 处理搜索事件
const handleSearch = (val) => {
  valueData.value = val
  if (!val) {
    // 无搜索条件，显示原始数据
    frontDataZ.value = options.value.slice(0, treePageSize.value)
  } else {
    frontDataZ.value = []
    scrollPage.value = 1
    
    // 过滤数据
    const filteredData = options.value.filter(item => {
      return item.text.indexOf(val) >= 0
    })
    
    allDataZ.value = filteredData
    frontDataZ.value = filteredData.slice(0, treePageSize.value)
  }
}

// 初始化选择值
const initSelectValue = () => {
  if (props.async) {
    // 异步模式
    if (!selectedAsyncValue.value || !selectedAsyncValue.value.key || selectedAsyncValue.value.key != props.modelValue) {
      getAction(`/sys/dict/loadDictItem/${props.dict}`, { key: props.modelValue }).then(res => {
        if (res.success) {
          const obj = {
            key: props.modelValue,
            label: res.result
          }
          selectedAsyncValue.value = { ...obj }
        }
      })
    }
  } else {
    // 同步模式
    selectedValue.value = props.modelValue?.toString() || ''
  }
}

// 加载数据
const loadData = (value) => {
  lastLoad += 1
  const currentLoad = lastLoad
  options.value = []
  loading.value = true
  
  // 字典code格式：table,text,code
  getAction(`/sys/dict/loadDict/${props.dict}`, { keyword: value, pageSize: props.pageSize }).then(res => {
    loading.value = false
    if (res.success) {
      if (currentLoad != lastLoad) {
        return
      }
      options.value = res.result
      frontDataZ.value = options.value.slice(0, treePageSize.value)
    } else {
      message.warning(t('操作失败'))
    }
  })
}

// 初始化字典数据
const initDictData = () => {
  if (!props.async) {
    // 同步模式
    // 如果字典项集合有数据
    if (props.dictOptions && props.dictOptions.length > 0) {
      options.value = [...props.dictOptions]
      frontDataZ.value = options.value.slice(0, treePageSize.value)
    } else {
      // 根据字典Code, 初始化字典数组
      if (!props.dict) return
      
      let dictStr = ''
      const arr = props.dict.split(',')
      
      if (arr[0].indexOf('where') > 0) {
        const tbInfo = arr[0].split('where')
        dictStr = tbInfo[0].trim() + ',' + arr[1] + ',' + arr[2] + ',' + encodeURIComponent(tbInfo[1])
      } else {
        dictStr = props.dict
      }
      
      if (props.dict.indexOf(',') === -1) {
        // 优先从缓存中读取字典配置
        if (getDictItemsFromCache(props.dict)) {
          options.value = getDictItemsFromCache(props.dict)
          frontDataZ.value = options.value.slice(0, treePageSize.value)
          return
        }
      }
      
      ajaxGetDictItems(dictStr, null).then(res => {
        if (res.success) {
          const arr3 = res.result.filter(item => item)
          options.value = deWeight(arr3)
          frontDataZ.value = options.value.slice(0, treePageSize.value)
        }
      })
    }
  } else {
    // 异步模式，一开始也加载一点数据
    loading.value = true
    getAction(`/sys/dict/loadDict/${props.dict}`, { pageSize: props.pageSize, keyword: '' }).then(res => {
      loading.value = false
      if (res.success) {
        options.value = res.result
        frontDataZ.value = options.value.slice(0, treePageSize.value)
      } else {
        message.warning(t('操作失败'))
      }
    })
  }
}

// 去重函数
const deWeight = (arr) => {
  const newsArr = []
  for (let i = 0; i < arr.length; i++) {
    if (newsArr.indexOf(arr[i]) === -1) {
      newsArr.push(arr[i])
    }
  }
  return newsArr
}

// 过滤选项
const filterOption = (input, option) => {
  // Vue 3 中 option 结构不同，直接从 text 内容判断
  const optionText = option.text.trim().toLowerCase()
  return optionText.indexOf(input.toLowerCase()) >= 0
}

// 处理选择变化（同步模式）
const handleChange = (newValue) => {
  selectedValue.value = newValue
  callback()
}

// 处理选择变化（异步模式）
const handleAsyncChange = (selectedObj) => {
  // update-begin-author:scott date:20201222 for:【搜索】搜索查询组件，删除条件，默认下拉还是上次的缓存数据，不好 JT-191
  if (selectedObj) {
    selectedAsyncValue.value = selectedObj
    selectedValue.value = selectedObj.key
  } else {
    selectedAsyncValue.value = null
    selectedValue.value = null
    options.value = []
    loadData('')
  }
  callback()
  // update-end-author:scott date:20201222 for:【搜索】搜索查询组件，删除条件，默认下拉还是上次的缓存数据，不好 JT-191
}

// 回调函数
const callback = () => {
  let text = ''
  options.value.forEach(item => {
    if (item.value == selectedValue.value) {
      text = item.text
    }
  })
  emit('change', selectedValue.value, text)
  emit('update:modelValue', selectedValue.value)
}

// 设置当前字典选项
const setCurrentDictOptions = (dictOptions) => {
  options.value = dictOptions
}

// 获取当前字典选项
const getCurrentDictOptions = () => {
  return options.value
}

// 获取父容器
const getParentContainer = (node) => {
  if (!props.popContainer) {
    return node.parentNode
  } else {
    return document.querySelector(props.popContainer)
  }
}

// 监听modelValue变化
watch(
  () => props.modelValue,
  (newVal) => {
    if (!newVal && newVal !== 0) {
      selectedValue.value = ''
      selectedAsyncValue.value = null
    } else {
      initSelectValue()
    }
  },
  { immediate: true }
)

// 监听dict变化
watch(
  () => props.dict,
  () => {
    initDictData()
  }
)

// 监听dictOptions变化
watch(
  () => props.dictOptions,
  (newOptions) => {
    if (newOptions && newOptions.length > 0) {
      options.value = [...newOptions]
      frontDataZ.value = options.value.slice(0, treePageSize.value)
    }
  },
  { deep: true }
)

// 生命周期钩子
onMounted(() => {
  initDictData()
})

// 暴露方法给父组件
defineExpose({
  setCurrentDictOptions,
  getCurrentDictOptions
})
</script>

<style scoped>
</style>
