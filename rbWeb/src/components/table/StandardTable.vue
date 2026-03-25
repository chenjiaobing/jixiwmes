<template>
  <div class="standard-table">
    <div class="alert">
      <a-alert type="info" :show-icon="true">
        <template #message>
          已选择&nbsp;<a style="font-weight: 600">{{ selectedRows.length }}</a>&nbsp;&nbsp;
          <template v-for="(item, index) in needTotalList" v-if="item.needTotal">
            {{ item.title }} 总计&nbsp;
            <a :key="index" style="font-weight: 600">
              {{ item.customRender ? item.customRender(item.total) : item.total }}
            </a>&nbsp;&nbsp;
          </template>
          <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
        </template>
      </a-alert>
    </div>
    <a-table
      :size="size"
      :bordered="bordered"
      :loading="loading"
      :columns="columns"
      :data-source="current"
      :row-key="rowKey"
      :pagination="pagination"
      :row-selection="{ selectedRowKeys: selectedRowKeys, onChange: updateSelect }"
    >
    </a-table>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'

// 定义组件属性
const props = defineProps({
  /**
   * 数据加载函数，返回值必须是 Promise
   * 默认情况下必须传递 data 参数；
   *    如果使用本地数据渲染表格，业务代码中将获取本地数据包装为 Promise 即可。
   */
  data: {
    type: Function,
    required: true
  },
  dataSource: {
    type: Array,
    default: () => []
  },
  columns: {
    type: Array,
    required: true
  },
  pageSize: {
    type: Number,
    default: 10
  },
  pageNum: {
    type: Number,
    default: 1
  },
  pageSizeOptions: {
    type: Array,
    default: () => ['10', '20', '30', '40', '50']
  },
  responseParamsName: {
    type: Object,
    default: () => {}
  },
  bordered: {
    type: Boolean,
    default: false
  },
  /**
   * 表格大小风格，default, middle, small
   */
  size: {
    type: String,
    default: 'default'
  },
  rowKey: {
    type: String,
    default: ''
  },
  selectedRows: {
    type: Array,
    default: null
  }
})

// 定义事件
const emit = defineEmits(['change', 'update:currentData', 'dataloaded'])

// 响应式数据
const needTotalList = ref([])
const selectedRowKeys = ref([])
const loading = ref(true)
const total = ref(0)
const pageNumber = ref(props.pageNum)
const currentPageSize = ref(props.pageSize)
const defaultCurrent = ref(1)
const sortParams = ref({})
const current = ref([])
const paramsName = reactive({
  pageNumber: 'pageNo',
  pageSize: 'pageSize',
  total: 'totalCount',
  results: 'data',
  sortColumns: 'sortColumns'
})

// 合并响应参数配置
Object.assign(paramsName, props.responseParamsName)

// 计算属性
const pagination = computed(() => {
  return {
    total: total.value,
    showTotal: total => `共有 ${total} 条`,
    showSizeChanger: true,
    pageSizeOptions: props.pageSizeOptions,
    pageSize: props.pageSize,
    defaultCurrent: defaultCurrent.value,
    onChange: onPagerChange,
    onShowSizeChange: onPagerSizeChange
  }
})

// 生命周期钩子
onMounted(() => {
  needTotalList.value = initTotalList(props.columns)
  // 加载数据
  loadData({ pageNum: pageNumber.value })
})

// 监听selectedRows变化
watch(() => props.selectedRows, (selectedRows) => {
  if (selectedRows) {
    needTotalList.value = needTotalList.value.map(item => {
      return {
        ...item,
        total: selectedRows.reduce((sum, val) => {
          return sum + val[item.dataIndex]
        }, 0)
      }
    })
  }
})

// 初始化总计列表
const initTotalList = (columns) => {
  const totalList = []
  columns.forEach(column => {
    if (column.needTotal) {
      totalList.push({ ...column, total: 0 })
    }
  })
  return totalList
}

// 更新选择
const updateSelect = (selectedRowKeys, selectedRows) => {
  selectedRowKeys.value = selectedRowKeys
  needTotalList.value = needTotalList.value.map(item => {
    return {
      ...item,
      total: selectedRows.reduce((sum, val) => {
        return sum + val[item.dataIndex]
      }, 0)
    }
  })
  emit('change', selectedRowKeys, selectedRows)
}

// 加载数据
const loadData = (params) => {
  loading.value = true
  params = Object.assign({}, params)
  const remoteParams = Object.assign({}, sortParams.value)
  remoteParams[paramsName.pageNumber] = params.pageNum || pageNumber.value
  remoteParams[paramsName.pageSize] = params.pageSize || currentPageSize.value

  if (params.pageNum) {
    pageNumber.value = params.pageNum
  }
  if (params.pageSize) {
    currentPageSize.value = params.pageSize
  }

  const dataPromise = props.data(remoteParams)

  dataPromise.then(response => {
    if (!response) {
      loading.value = false
      return
    }
    const results = response[paramsName.results]
    current.value = (results instanceof Array && results) || []

    emit('update:currentData', [...current.value])
    emit('dataloaded', [...current.value])

    total.value = response[paramsName.total] * 1
    loading.value = false
  }, () => {
    // error callback
    loading.value = false
  })
}

// 分页变化
const onPagerChange = (page, pageSize) => {
  pageNumber.value = page
  loadData({ pageNum: page })
}

// 页大小变化
const onPagerSizeChange = (current, size) => {
  currentPageSize.value = size
}

// 清空选择
const onClearSelected = () => {
  selectedRowKeys.value = []
  updateSelect([], [])
}
</script>

<style scoped>
.alert {
  margin-bottom: 16px;
}
</style>
