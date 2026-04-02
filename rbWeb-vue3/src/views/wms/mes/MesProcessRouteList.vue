<template>
  <div class="process-route-container">
    <a-card :bordered="false" class="route-card">
      <!-- 查询区域 -->
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">
            <a-col :md="8" :sm="24">
              <a-form-item label="工艺路线编码">
                <a-input v-model="queryParam.routeCode" placeholder="请输入工艺路线编码"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="工艺路线名称">
                <a-input v-model="queryParam.routeName" placeholder="请输入工艺路线名称"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="状态">
                <a-select v-model="queryParam.status" placeholder="请选择状态" allow-clear>
                  <a-select-option value="0">草稿</a-select-option>
                  <a-select-option value="1">生效</a-select-option>
                  <a-select-option value="2">停用</a-select-option>
                </a-select>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <span class="table-page-search-submitButtons">
                <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
                <a-button style="margin-left: 8px" @click="resetQuery" icon="reload">重置</a-button>
              </span>
            </a-col>
          </a-row>
        </a-form>
      </div>

      <!-- 操作按钮 -->
      <div class="table-operator">
        <a-button type="primary" icon="plus" @click="handleAdd">新建工艺路线</a-button>
        <a-button @click="handleCopy" icon="copy">复制工艺路线</a-button>
      </div>

      <!-- 表格 -->
      <div ref="table" class="table-class">
        <a-table
          :columns="columns"
          :dataSource="dataSource"
          :rowKey="'id'"
          :pagination="ipagination"
          :loading="loading"
          @change="handleTableChange"
        >
          <template #status="{ text }">
            <a-badge :status="getStatusBadge(text)" :text="getStatusText(text)"/>
          </template>
          <template #action="{ record }">
            <a-space size="small">
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical"/>
              <a @click="handlePublish(record)" v-if="record.status === '0'">发布</a>
              <a @click="handleDisable(record)" v-if="record.status === '1'">停用</a>
              <a-divider type="vertical"/>
              <a @click="handleCopyRoute(record)">复制</a>
              <a-divider type="vertical"/>
              <a @click="handleViewOperations(record)">工序明细</a>
            </a-space>
          </template>
        </a-table>
      </div>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      :title="title"
      :width="900"
      v-model:visible="visible"
      @ok="handleSubmit"
      @cancel="handleCancel"
      cancelText="取消"
      okText="确定"
    >
      <a-form :model="formData" layout="vertical">
        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="工艺路线编码" required>
              <a-input
                v-model:value="formData.routeCode"
                placeholder="请输入工艺路线编码"
                :disabled="!!formData.id"
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="工艺路线名称" required>
              <a-input v-model:value="formData.routeName" placeholder="请输入工艺路线名称"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="产品编码" required>
              <a-input v-model:value="formData.productCode" placeholder="请输入产品编码"/>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="产品名称">
              <a-input v-model:value="formData.productName" placeholder="请输入产品名称"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="8">
            <a-form-item label="版本" required>
              <a-input v-model:value="formData.version" placeholder="如：V1.0"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="总工序数">
              <a-input-number v-model:value="formData.totalOperationQty" :min="0" style="width: 100%"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="总标准工时 (分钟)">
              <a-input-number v-model:value="formData.totalStandardTime" :min="0" :precision="2" style="width: 100%"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="24">
            <a-form-item label="备注">
              <a-textarea v-model:value="formData.remark" :rows="3" placeholder="请输入备注"/>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>

    <!-- 复制工艺路线弹窗 -->
    <a-modal
      title="复制工艺路线"
      :width="500"
      v-model:visible="copyVisible"
      @ok="handleCopySubmit"
      @cancel="copyVisible = false"
      cancelText="取消"
      okText="确定"
    >
      <a-form :model="copyFormData" layout="vertical">
        <a-form-item label="源工艺路线编码">
          <a-input v-model:value="copyFormData.sourceRouteCode" disabled/>
        </a-form-item>
        <a-form-item label="新工艺路线编码" required>
          <a-input v-model:value="copyFormData.newRouteCode" placeholder="请输入新的工艺路线编码"/>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { getAction, postAction } from '@/api/manage'

// 定义列
const columns = [
  {
    title: '序号',
    dataIndex: '',
    key: 'rowIndex',
    width: 60,
    align: 'center',
    customRender: ({ index }) => parseInt(index) + 1
  },
  {
    title: '工艺路线编码',
    dataIndex: 'routeCode',
    align: 'center',
    width: 150
  },
  {
    title: '工艺路线名称',
    dataIndex: 'routeName',
    align: 'center',
    width: 150
  },
  {
    title: '产品编码',
    dataIndex: 'productCode',
    align: 'center',
    width: 120
  },
  {
    title: '产品名称',
    dataIndex: 'productName',
    align: 'center',
    width: 150
  },
  {
    title: '版本',
    dataIndex: 'version',
    align: 'center',
    width: 80
  },
  {
    title: '总工序数',
    dataIndex: 'totalOperationQty',
    align: 'center',
    width: 100
  },
  {
    title: '总标准工时',
    dataIndex: 'totalStandardTime',
    align: 'center',
    width: 100
  },
  {
    title: '状态',
    dataIndex: 'status',
    align: 'center',
    width: 80,
    slots: { customRender: 'status' }
  },
  {
    title: '操作',
    dataIndex: 'action',
    align: 'center',
    width: 250,
    fixed: 'right',
    slots: { customRender: 'action' }
  }
]

// 查询参数
const queryParam = reactive({
  routeCode: '',
  routeName: '',
  status: ''
})

// 表单数据
const formData = reactive({
  id: '',
  routeCode: '',
  routeName: '',
  productCode: '',
  productName: '',
  version: 'V1.0',
  totalOperationQty: 0,
  totalStandardTime: 0,
  remark: ''
})

// 复制表单数据
const copyFormData = reactive({
  sourceRouteCode: '',
  newRouteCode: ''
})

// 状态管理
const visible = ref(false)
const copyVisible = ref(false)
const title = ref('')
const dataSource = ref([])
const loading = ref(false)
const ipagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

// 获取状态徽章
const getStatusBadge = (status: string) => {
  const badgeMap: Record<string, any> = {
    '0': 'default',
    '1': 'processing',
    '2': 'error'
  }
  return badgeMap[status] || 'default'
}

// 获取状态文本
const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    '0': '草稿',
    '1': '生效',
    '2': '停用'
  }
  return textMap[status] || status
}

// 加载数据
const loadData = () => {
  loading.value = true
  getAction('/wms/mes/processRoute/list', {
    ...queryParam,
    pageNo: ipagination.current,
    pageSize: ipagination.pageSize
  }).then((res: any) => {
    if (res.success) {
      dataSource.value = res.result?.records || []
      ipagination.total = res.result?.total || 0
    }
  }).catch((e: any) => {
    message.error('加载失败：' + e.message)
  }).finally(() => {
    loading.value = false
  })
}

// 搜索查询
const searchQuery = () => {
  ipagination.current = 1
  loadData()
}

// 重置查询
const resetQuery = () => {
  queryParam.routeCode = ''
  queryParam.routeName = ''
  queryParam.status = ''
  searchQuery()
}

// 处理添加
const handleAdd = () => {
  title.value = '新建工艺路线'
  Object.assign(formData, {
    id: '',
    routeCode: '',
    routeName: '',
    productCode: '',
    productName: '',
    version: 'V1.0',
    totalOperationQty: 0,
    totalStandardTime: 0,
    remark: ''
  })
  visible.value = true
}

// 处理编辑
const handleEdit = (record: any) => {
  title.value = '编辑工艺路线'
  Object.assign(formData, record)
  visible.value = true
}

// 提交表单
const handleSubmit = () => {
  if (!formData.routeCode || !formData.routeName || !formData.productCode) {
    message.error('请填写必填项')
    return
  }

  const url = formData.id ? '/wms/mes/processRoute/edit' : '/wms/mes/processRoute/add'
  postAction(url, formData).then((res: any) => {
    if (res.success) {
      message.success(formData.id ? '编辑成功' : '添加成功')
      visible.value = false
      loadData()
    } else {
      message.error(res.message || '操作失败')
    }
  }).catch((e: any) => {
    message.error('操作失败：' + e.message)
  })
}

// 取消操作
const handleCancel = () => {
  visible.value = false
}

// 发布工艺路线
const handlePublish = (record: any) => {
  Modal.confirm({
    title: '确认发布',
    content: `确定要发布工艺路线 ${record.routeName} 吗？`,
    onOk: () => {
      postAction('/wms/mes/processRoute/publish', { routeCode: record.routeCode }).then((res: any) => {
        if (res.success) {
          message.success('发布成功')
          loadData()
        } else {
          message.error(res.message || '发布失败')
        }
      }).catch((e: any) => {
        message.error('发布失败：' + e.message)
      })
    }
  })
}

// 停用工艺路线
const handleDisable = (record: any) => {
  Modal.confirm({
    title: '确认停用',
    content: `确定要停用工艺路线 ${record.routeName} 吗？`,
    onOk: () => {
      postAction('/wms/mes/processRoute/disable', { routeCode: record.routeCode }).then((res: any) => {
        if (res.success) {
          message.success('停用成功')
          loadData()
        } else {
          message.error(res.message || '停用失败')
        }
      }).catch((e: any) => {
        message.error('停用失败：' + e.message)
      })
    }
  })
}

// 复制工艺路线
const handleCopy = () => {
  message.info('请先选择要复制的工艺路线')
}

const handleCopyRoute = (record: any) => {
  Object.assign(copyFormData, {
    sourceRouteCode: record.routeCode,
    newRouteCode: ''
  })
  copyVisible.value = true
}

// 提交复制
const handleCopySubmit = () => {
  if (!copyFormData.newRouteCode) {
    message.error('请输入新工艺路线编码')
    return
  }

  postAction('/wms/mes/processRoute/copy', copyFormData).then((res: any) => {
    if (res.success) {
      message.success('复制成功')
      copyVisible.value = false
      loadData()
    } else {
      message.error(res.message || '复制失败')
    }
  }).catch((e: any) => {
    message.error('复制失败：' + e.message)
  })
}

// 查看工序明细
const handleViewOperations = (record: any) => {
  message.info('查看工序明细功能开发中...')
}

// 表格分页变化
const handleTableChange = (pagination: any) => {
  ipagination.current = pagination.current
  ipagination.pageSize = pagination.pageSize
  loadData()
}

// 组件挂载时加载数据
onMounted(() => {
  loadData()
})
</script>

<style scoped lang="less">
.process-route-container {
  padding: 24px;
}

.route-card {
  min-height: calc(100vh - 100px);
}
</style>
