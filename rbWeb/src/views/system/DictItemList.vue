<template>
  <a-card :bordered="false">
    <!-- 抽屉 -->
    <a-drawer :title="$t('字典列表')" :width="screenWidth" @close="onClose" :visible="visible">
      <!-- 抽屉内容的border -->
      <div
        :style="{
          padding: '10px',
          border: '1px solid #e9e9e9',
          background: '#fff',
        }"
      >
        <div class="table-page-search-wrapper">
          <a-form layout="inline" @keyup.enter.native="searchQuery">
            <a-row :gutter="10">
              <a-col :md="8" :sm="12">
                <a-form-item :label="$t('名称')">
                  <a-input style="width: 120px" :placeholder="$t('请输入名称')" v-model="queryParam.itemText"></a-input>
                </a-form-item>
              </a-col>
              <a-col :md="9" :sm="24">
                <a-form-item :label="$t('状态')" style="width: 170px" :label-col="labelCol" :wrapper-col="wrapperCol">
                  <a-select :placeholder="$t('请选择')" v-model="queryParam.status">
                    <a-select-option value="1">{{ $t('正常') }}</a-select-option>
                    <a-select-option value="0">{{ $t('禁用') }}</a-select-option>
                  </a-select>
                </a-form-item>
              </a-col>
              <a-col :md="7" :sm="24">
                <span style="float: left" class="table-page-search-submitButtons">
                  <a-button type="primary" @click="searchQuery">{{ $t('搜索') }}</a-button>
                  <a-button type="primary" @click="searchReset" style="margin-left: 8px">{{ $t('重置') }}</a-button>
                </span>
              </a-col>
            </a-row>
            <a-row>
              <a-col :md="2" :sm="24">
                <a-button style="margin-bottom: 10px" type="primary" @click="handleAdd">{{ $t('新增') }}</a-button>
              </a-col>
            </a-row>
          </a-form>
        </div>
        <div>
          <a-table
            ref="table"
            row-key="id"
            size="middle"
            :columns="columns"
            :data-source="dataSource"
            :pagination="ipagination"
            :loading="loading"
            @change="handleTableChange"
            :row-class-name="getRowClassname"
          >
            <template #action="{ record }">
              <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
              <a-divider type="vertical" />
              <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                <a>{{ $t('删除') }}</a>
              </a-popconfirm>
            </template>
          </a-table>
        </div>
      </div>
    </a-drawer>
    <dict-item-modal ref="modalForm" @ok="modalFormOk"></dict-item-modal>
    <!-- 字典数据 -->
  </a-card>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useI18n } from 'vue-i18n'
import { message } from 'ant-design-vue'
import DictItemModal from './modules/DictItemModal'
import { filterObj } from '@/utils/util'
import { deleteAction, httpAction } from '@/api/manage'

// 国际化
const { t } = useI18n()

// 组件引用
const modalForm = ref(null)
const table = ref(null)

// 响应式数据
const visible = ref(false)
const screenWidth = ref(800)
const dictId = ref('')
const status = ref(1)
const queryParam = reactive({
  dictId: '',
  dictName: '',
  itemText: '',
  delFlag: '1',
  status: []
})

const dataSource = ref([])
const loading = ref(false)
const ipagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showTotal: (total) => `共 ${total} 条记录`,
  showSizeChanger: true,
  pageSizeOptions: ['10', '20', '30', '40', '50']
})

const isorter = reactive({})
const superQueryParams = ref('')
const superQueryMatchType = ref('')

// 表单配置
const labelCol = {
  xs: { span: 5 },
  sm: { span: 5 }
}

const wrapperCol = {
  xs: { span: 12 },
  sm: { span: 12 }
}

// API地址
const url = {
  list: '/sys/dictItem/list',
  delete: '/sys/dictItem/delete',
  deleteBatch: '/sys/dictItem/deleteBatch'
}

// 表头
const columns = [
  {
    title: '$t(名称)',
    align: 'center',
    dataIndex: 'itemText',
    customCell: () => {
      return {
        style: {
          width: '100px',
          overflow: 'hidden',
          whiteSpace: 'nowrap',
          textOverflow: 'ellipsis',
          cursor: 'pointer'
        }
      }
    },
    customRender: (text) => {
      return {
        children: text
? (
          <a-tooltip placement="topLeft" title={text}>
            {text.length > 20 ? text.substring(0, 20) + '...' : text}
          </a-tooltip>
        )
: '',
        attrs: {
          style: {
            width: '100px',
            overflow: 'hidden',
            whiteSpace: 'nowrap',
            textOverflow: 'ellipsis',
            cursor: 'pointer'
          }
        }
      }
    }
  },
  {
    title: '$t(数据值)',
    align: 'center',
    dataIndex: 'itemValue'
  },
  {
    title: '$t(操作)',
    dataIndex: 'action',
    align: 'center',
    fixed: 'right',
    slots: { customRender: 'action' }
  }
]

// 获取查询字段
const getQueryField = () => {
  return ''
}

// 获取查询参数
const getQueryParams = () => {
  const param = Object.assign({}, queryParam, isorter)
  param.dictId = dictId.value
  param.field = getQueryField()
  param.pageNo = ipagination.current
  param.pageSize = ipagination.pageSize
  if (superQueryParams.value) {
    param.superQueryParams = encodeURI(superQueryParams.value)
    param.superQueryMatchType = superQueryMatchType.value
  }
  return filterObj(param)
}

// 加载数据
const loadData = () => {
  loading.value = true
  httpAction(url.list, getQueryParams(), 'get').then(res => {
    if (res.success) {
      dataSource.value = res.result.records || []
      ipagination.total = res.result.total || 0
    }
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

// 搜索查询
const searchQuery = () => {
  ipagination.current = 1
  loadData()
}

// 重置查询
const searchReset = () => {
  queryParam.itemText = ''
  queryParam.status = []
  ipagination.current = 1
  loadData()
}

// 处理表格变化
const handleTableChange = (pagination, filters, sorter) => {
  // 排序
  if (sorter.field) {
    isorter.field = sorter.field
    isorter.order = sorter.order
  } else {
    isorter.field = ''
    isorter.order = ''
  }
  ipagination.current = pagination.current
  ipagination.pageSize = pagination.pageSize
  loadData()
}

// 添加字典项
const handleAdd = () => {
  modalForm.value?.add(dictId.value)
}

// 编辑字典项
const handleEdit = (record) => {
  modalForm.value?.edit(record)
}

// 删除字典项
const handleDelete = (id) => {
  deleteAction(url.delete, { id }).then(res => {
    if (res.success) {
      message.success(res.message)
      loadData()
    }
  })
}

// 关闭抽屉
const onClose = () => {
  visible.value = false
  queryParam.itemText = ''
  queryParam.status = []
  dataSource.value = []
}

// 模态框确定
const modalFormOk = () => {
  loadData()
}

// 根据屏幕大小重置抽屉宽度
const resetScreenSize = () => {
  const screenWidthVal = document.body.clientWidth
  if (screenWidthVal < 600) {
    screenWidth.value = screenWidthVal
  } else {
    screenWidth.value = 600
  }
}

// 编辑字典
const edit = (record) => {
  if (record.id) {
    dictId.value = record.id
  }
  queryParam.dictId = dictId.value
  visible.value = true

  // 当其它模块调用该模块时,调用此方法加载字典数据
  nextTick(() => {
    loadData()
  })
}

// 添加字典
const add = (dictIdVal) => {
  dictId.value = dictIdVal
  edit({})
}

// 根据状态添加行样式
const getRowClassname = (record) => {
  if (record.status === 0) {
    return 'data-rule-invalid'
  }
  return ''
}

// 初始化
onMounted(() => {
  // 当页面初始化时,根据屏幕大小来给抽屉设置宽度
  resetScreenSize()

  // 监听窗口大小变化，动态调整抽屉宽度
  window.addEventListener('resize', resetScreenSize)
})

// 暴露方法给父组件
defineExpose({
  edit,
  add
})
</script>

<style lang="less">
// 对禁用状态的字典项添加特殊样式
:deep(.data-rule-invalid) {
  background: #f4f4f4;
  color: #bababa;
}
</style>
