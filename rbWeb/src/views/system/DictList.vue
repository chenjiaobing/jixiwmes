<template>
  <a-card :bordered="false">
    <!-- 左侧面板 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="12">
          <a-col :md="7" :sm="8">
            <a-form-item
              :label="$t('字典名称')"
              :label-col="{span: 6}"
              :wrapper-col="{span: 14, offset: 1}"
            >
              <a-input :placeholder="$t('请输入字典名称')" v-model="queryParam.dictName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :md="7" :sm="8">
            <a-form-item
              :label="$t('字典编号')"
              :label-col="{span: 6}"
              :wrapper-col="{span: 14, offset: 1}"
            >
              <a-input :placeholder="$t('请输入字典编号')" v-model="queryParam.dictCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :md="7" :sm="8">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{ $t('重置') }}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>

      <div class="table-operator" style="border-top: 5px">
        <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('添加') }}</a-button>
        <a-button type="primary" icon="download" @click="handleExportXls('字典信息')">{{ $t('导出') }}</a-button>
        <a-upload
          name="file"
          :show-upload-list="false"
          :multiple="false"
          :headers="tokenHeader"
          :action="importExcelUrl"
          @change="handleImportExcel"
        >
          <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
        </a-upload>
        <a-button type="primary" icon="sync" @click="refleshCache()">{{ $t('刷新缓存') }}</a-button>

        <a-button type="primary" icon="hdd" @click="openDeleteList">{{ $t('回收站') }}</a-button>
      </div>

      <a-table
        ref="table"
        row-key="id"
        bordered
        size="middle"
        :columns="columns"
        :data-source="dataSource"
        :pagination="ipagination"
        :loading="loading"
        @change="handleTableChange"
      >
        <template #action="{ record }">
          <a @click="handleEdit(record)">
            <a-icon type="edit" />
            {{ $t('编辑') }}
          </a>
          <a-divider type="vertical" />
          <a @click="editDictItem(record)">
            <a-icon type="setting" />
            {{ $t('字典配置') }}
          </a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() =>handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </template>
      </a-table>
    </div>
    <dict-modal ref="modalForm" @ok="modalFormOk"></dict-modal>
    <!-- 字典类型 -->
    <dict-item-list ref="dictItemList"></dict-item-list>
    <dict-delete-list ref="dictDeleteList" @refresh="() =>loadData()"></dict-delete-list>
  </a-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { message } from 'ant-design-vue'
import DictModal from './modules/DictModal'
import DictItemList from './DictItemList'
import DictDeleteList from './DictDeleteList'
import { getAction, deleteAction, httpAction } from '@/api/manage'
import { UI_CACHE_DB_DICT_DATA } from '@/store/mutation-types'
import { filterObj } from '@/utils/util'

// 国际化
const { t } = useI18n()

// 组件引用
const modalForm = ref(null)
const dictItemList = ref(null)
const dictDeleteList = ref(null)
const table = ref(null)

// 响应式数据
const queryParam = reactive({
  dictCode: '',
  dictName: ''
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

// API地址
const url = {
  list: '/sys/dict/list',
  delete: '/sys/dict/delete',
  exportXlsUrl: 'sys/dict/exportXls',
  importExcelUrl: 'sys/dict/importExcel',
  refleshCache: 'sys/dict/refleshCache',
  queryAllDictItems: 'sys/dict/queryAllDictItems'
}

// 计算属性
const importExcelUrl = computed(() => {
  return `${window._CONFIG.domianURL}/${url.importExcelUrl}`
})

const tokenHeader = computed(() => {
  return {
    'X-Access-Token': localStorage.getItem('ACCESS_TOKEN')
  }
})

// 表头
const columns = [
  {
    title: '#',
    dataIndex: '',
    key: 'rowIndex',
    width: 120,
    align: 'center',
    customRender: (_, __, index) => {
      return parseInt(index) + 1
    }
  },
  {
    title: '$t(操作)',
    dataIndex: 'action',
    fixed: 'left',
    align: 'center',
    slots: { customRender: 'action' }
  },
  {
    title: '$t(字典名称)',
    align: 'left',
    dataIndex: 'dictName'
  },
  {
    title: '$t(字典编号)',
    align: 'left',
    dataIndex: 'dictCode'
  },
  {
    title: '$t(描述)',
    align: 'left',
    dataIndex: 'description'
  }
]

// 获取查询字段
const getQueryField = () => {
  return ''
}

// 获取查询参数
const getQueryParams = () => {
  const param = Object.assign({}, queryParam, isorter)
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
const loadData = (page) => {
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
  queryParam.dictName = ''
  queryParam.dictCode = ''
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

// 添加字典
const handleAdd = () => {
  modalForm.value?.add()
}

// 编辑字典
const handleEdit = (record) => {
  modalForm.value?.edit(record)
}

// 删除字典
const handleDelete = (id) => {
  deleteAction(url.delete, { id }).then(res => {
    if (res.success) {
      message.success(res.message)
      loadData()
    }
  })
}

// 编辑字典数据
const editDictItem = (record) => {
  dictItemList.value?.edit(record)
}

// 打开回收站
const openDeleteList = () => {
  dictDeleteList.value?.show()
}

// 刷新缓存
const refleshCache = () => {
  getAction(url.refleshCache)
    .then(res => {
      if (res.success) {
        // 重新加载缓存
        getAction(url.queryAllDictItems).then(res => {
          if (res.success) {
            localStorage.removeItem(UI_CACHE_DB_DICT_DATA)
            localStorage.setItem(UI_CACHE_DB_DICT_DATA, JSON.stringify(res.result), 7 * 24 * 60 * 60 * 1000)
          }
        })
        message.success('刷新缓存完成！')
      }
    })
    .catch(e => {
      message.warn('刷新缓存失败！')
      console.log('刷新失败', e)
    })
}

// 导出Excel
const handleExportXls = (title) => {
  window.open(`${window._CONFIG.domianURL}${url.exportXlsUrl}?${new URLSearchParams(getQueryParams()).toString()}`)
}

// 导入Excel
const handleImportExcel = (info) => {
  const { status } = info.file
  if (status === 'done') {
    const response = info.file.response
    if (response.success) {
      message.success(response.message)
      loadData()
    } else {
      message.error(response.message)
    }
  }
}

// 模态框确定
const modalFormOk = () => {
  loadData()
}

// 初始化加载数据
onMounted(() => {
  loadData()
})
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
