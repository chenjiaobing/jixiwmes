<template>
  <a-card :bordered="false" class="card-area">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <!-- 搜索区域 -->
      <a-form layout="inline" @keyup.enter="searchQuery">
        <a-row :gutter="24">
          <a-col :md="6" :sm="8">
            <a-form-item label="名称" :label-col="{span: 5}" :wrapper-col="{span: 18, offset: 1}">
              <a-input placeholder="请输入名称查询" v-model:value="queryParam.roleName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :md="10" :sm="12">
            <a-form-item label="创建时间" :label-col="{span: 5}" :wrapper-col="{span: 18, offset: 1}">
              <j-date
                v-model:value="queryParam.createTime_begin"
                :show-time="true"
                date-format="YYYY-MM-DD HH:mm:ss"
                style="width:45%"
                placeholder="请选择开始时间"
              ></j-date>
              <span style="width: 10px;">~</span>
              <j-date
                v-model:value="queryParam.createTime_end"
                :show-time="true"
                date-format="YYYY-MM-DD HH:mm:ss"
                style="width:45%"
                placeholder="请选择结束时间"
              ></j-date>
            </a-form-item>
          </a-col>
          <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
            <a-col :md="6" :sm="24">
              <a-button type="primary" @click="searchQuery">{{ t('查询') }}</a-button>
              <a-button style="margin-left: 8px" @click="searchReset">{{ t('重置') }}</a-button>
            </a-col>
          </span>
        </a-row>
      </a-form>
    </div>

    <!-- 操作按钮区域 -->
    <div class="table-operator" style="margin-top: 5px">
      <a-button @click="handleAdd" type="primary" :icon="PlusOutlined">{{ t('新增') }}</a-button>
      <a-button type="primary" :icon="DownloadOutlined" @click="handleExportXls('角色信息')">{{ t('导出') }}</a-button>
      <a-upload
        name="file"
        :show-upload-list="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" :icon="ImportOutlined">{{ t('导入') }}</a-button>
      </a-upload>

      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template #overlay>
          <a-menu>
            <a-menu-item key="1" @click="batchDel">
              <DeleteOutlined />{{ t('删除') }}
            </a-menu-item>
          </a-menu>
        </template>
        <a-button style="margin-left: 8px">
          批量操作
          <DownOutlined />
        </a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <InfoCircleOutlined class="ant-alert-icon" />
        {{ t('已选择') }}&nbsp;
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ t('项') }}&nbsp;&nbsp;
        <a style="margin-left: 24px" @click="onClearSelected">{{ t('清空') }}</a>
      </div>

      <a-table
        ref="tableRef"
        size="middle"
        bordered
        row-key="id"
        :columns="columns"
        :data-source="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :row-selection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        @change="handleTableChange"
      >
        <template #action="{ record }">
          <a @click="handleEdit(record)">{{ t('编辑') }}</a>
          <a-divider type="vertical" />

          <a-dropdown>
            <a class="ant-dropdown-link">
              更多
              <DownOutlined />
            </a>
            <template #overlay>
              <a-menu>
                <a-menu-item>
                  <a @click="handlePerssion(record.id)">授权</a>
                </a-menu-item>
                <a-menu-item>
                  <a-popconfirm :title="t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                    <a>{{ t('删除') }}</a>
                  </a-popconfirm>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </template>
      </a-table>
    </div>
    <!-- table区域-end -->

    <!-- 表单区域 -->
    <role-modal ref="modalFormRef" @ok="modalFormOk"></role-modal>
    <user-role-modal ref="modalUserRoleRef"></user-role-modal>
  </a-card>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import RoleModal from './modules/RoleModal'
import UserRoleModal from './modules/UserRoleModal'
import JDate from '@/components/jeecg/JDate'
import {
  PlusOutlined,
  DownloadOutlined,
  ImportOutlined,
  DeleteOutlined,
  DownOutlined,
  InfoCircleOutlined
} from '@ant-design/icons-vue'
import { getToken } from '@/utils/auth'
import { list as getList, deleteById, deleteBatch, exportXls, importExcel } from '@/api/manage'

// 国际化
const { t } = useI18n()

// 组件引用
const modalFormRef = ref()
const modalUserRoleRef = ref()
const tableRef = ref()

// 数据定义
const description = '角色管理页面'
const queryParam = ref({ roleName: '' })
const loading = ref(false)
const dataSource = ref([])
const selectedRowKeys = ref([])
const ipagination = ref({
  current: 1,
  pageSize: 10,
  pageSizeOptions: ['10', '20', '30', '40'],
  showTotal: (total, range) => `${range[0]}-${range[1]} 共 ${total} 条`,
  showQuickJumper: true,
  showSizeChanger: true
})

// API地址
const url = {
  list: '/sys/role/list',
  delete: '/sys/role/delete',
  deleteBatch: '/sys/role/deleteBatch',
  exportXlsUrl: '/sys/role/exportXls',
  importExcelUrl: 'sys/role/importExcel'
}

// 计算属性
const importExcelUrl = computed(() => {
  return `${window._CONFIG.domianURL}/${url.importExcelUrl}`
})

const tokenHeader = computed(() => {
  return {
    'X-Access-Token': getToken()
  }
})

// 表格列定义
const columns = [
  {
    title: '#',
    dataIndex: '',
    key: 'rowIndex',
    width: 60,
    align: 'center',
    customRender: (_, __, index) => {
      return parseInt(index) + 1
    }
  },
  {
    title: '角色名称',
    align: 'center',
    dataIndex: 'roleName'
  },
  {
    title: '角色编码',
    align: 'center',
    dataIndex: 'roleCode'
  },
  {
    title: '备注',
    align: 'center',
    dataIndex: 'description'
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    align: 'center',
    sorter: true
  },
  {
    title: '更新时间',
    dataIndex: 'updateTime',
    align: 'center',
    sorter: true
  },
  {
    title: '操作',
    dataIndex: 'action',
    align: 'center',
    slots: { customRender: 'action' }
  }
]

// 列表查询
const searchQuery = async () => {
  loading.value = true
  try {
    const result = await getList(url.list, {
      ...queryParam.value,
      pageNo: ipagination.value.current,
      pageSize: ipagination.value.pageSize
    })
    if (result.success) {
      dataSource.value = result.result.records || []
      ipagination.value.total = result.result.total
    }
  } finally {
    loading.value = false
  }
}

// 重置查询
const searchReset = () => {
  queryParam.value = { roleName: '' }
  ipagination.value.current = 1
  searchQuery()
}

// 处理表格变化
const handleTableChange = (pagination, filters, sorter) => {
  ipagination.value = pagination
  searchQuery()
}

// 选择变化
const onSelectChange = (newSelectedRowKeys) => {
  selectedRowKeys.value = newSelectedRowKeys
}

// 清空选择
const onClearSelected = () => {
  selectedRowKeys.value = []
}

// 新增
const handleAdd = () => {
  modalFormRef.value.show()
}

// 编辑
const handleEdit = (record) => {
  modalFormRef.value.show(record)
}

// 删除
const handleDelete = async (id) => {
  try {
    const result = await deleteById(url.delete, id)
    if (result.success) {
      searchQuery()
    }
  } catch (error) {
    console.error('删除失败:', error)
  }
}

// 批量删除
const batchDel = async () => {
  if (selectedRowKeys.value.length === 0) {
    return
  }
  try {
    const result = await deleteBatch(url.deleteBatch, selectedRowKeys.value)
    if (result.success) {
      searchQuery()
      selectedRowKeys.value = []
    }
  } catch (error) {
    console.error('批量删除失败:', error)
  }
}

// 导出
const handleExportXls = (title) => {
  window.open(`${window._CONFIG.domianURL}${url.exportXlsUrl}?${new URLSearchParams(queryParam.value).toString()}`)
}

// 导入
const handleImportExcel = (info) => {
  const { status } = info.file
  if (status === 'done') {
    const response = info.file.response
    if (response.success) {
      searchQuery()
    }
  }
}

// 表单确定
const modalFormOk = () => {
  searchQuery()
}

// 权限授权
const handlePerssion = (roleId) => {
  modalUserRoleRef.value.show(roleId)
}

// 初始化加载数据
searchQuery()
</script>
<style scoped>
@import '@assets/less/common.less';
</style>
