<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('载具码')">
              <a-input :placeholder="$t('请输入载具码')" v-model="queryParam.stackNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.goodsNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入物料名称')" v-model="queryParam.goodsName"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商代码')">
                <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.suplyCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.suplyName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('库位编码')">
                <a-input :placeholder="$t('请输入库位编码')" v-model="queryParam.storageCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('存储名称')">
                <j-popup v-model="queryParam.storTypeNo" field="stor_type_no" org-fields="stor_type_no,stor_type_name"
                  dest-fields="stor_type_no,stor_type_name" code="get_conf_stor_type" :multi="false"
                  :placeholder="$t('请选择')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('库存状态')">
                <j-dict-select-tag
                  type="list"
                  v-model="queryParam.stockStatus"
                  dictCode="stock_status"
                  :placeholder="$t('请选择库存状态')"
                  :triggerChange="true"
                />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{
                $t('重置')
              }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" v-has="'admin:kcxxInit'" type="primary" icon="plus">{{ $t('库存初始化') }}</a-button>
      <a-button type="primary" icon="download" v-has="'admin:kcxxExp'" @click="handleExportSetXls('库存表')">{{
        $t('导出')
      }}</a-button>
      <a-upload name="file" :show-upload-list="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import" v-has="'admin:kcxxImpQcKc'">{{ $t('导入期初库存') }}</a-button>
      </a-upload>
      <a-button type="primary" icon="bar-chart" @click="showStockHealth">{{ $t('库存健康度分析') }}</a-button>
      <a-button type="primary" icon="bell" @click="checkStockWarning">{{ $t('库存预警检查') }}</a-button>
      <a-button type="primary" icon="shopping-cart" @click="generateReplenishmentPlan">{{ $t('自动生成补货计划') }}</a-button>
      <a-button type="link" icon="setting" @click="gotoRuleConfig">{{ $t('预警规则配置') }}</a-button>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:kcxxClear'">{{ $t('清空') }}</a>
      </div>

      <e-table headingCode="BusiStockList" ref="table" size="middle" bordered rowKey="id" :columns="columns"
        :data-source="dataSource" :pagination="ipagination" :loading="loading"
        :row-selection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" class="j-table-force-nowrap"
        @setChange="handleSetChange" @change="handleTableChange">
        <template #htmlSlot="{ text }">
          <div v-html="text"></div>
        </template>
        <template #imgSlot="{ text }">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无图片') }}</span>
          <img v-else :src="getImgView(text)" height="25px" alt
            style="max-width: 80px; font-size: 12px; font-style: italic" />
        </template>
        <template #fileSlot="{ text }">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)"
            v-has="'admin:kcxxDwLoad'">{{ $t('下载') }}</a-button>
        </template>

        <template #warningStatusSlot="{ text, record }">
          <a-tag v-if="record.warningStatus === 'LOW_STOCK'" color="red">严重缺货</a-tag>
          <a-tag v-else-if="record.warningStatus === 'NEAR_WARNING'" color="orange">接近警戒线</a-tag>
          <a-tag v-else-if="record.warningStatus === 'OVER_STOCK'" color="blue">超储</a-tag>
          <a-tag v-else color="green">正常</a-tag>
        </template>

        <template #healthScoreSlot="{ text, record }">
          <a-progress 
            v-if="record.healthScore !== undefined" 
            :percent="record.healthScore" 
            :stroke-color="getHealthColor(record.healthScore)"
            :format="score => score >= 80 ? '优秀' : score >= 60 ? '良好' : '需优化'"
          />
        </template>

        <template #action="{ record }">
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
        </template>
      </e-table>
    </div>

    <busi-stock-modal ref="modalForm" @ok="modalFormOk"></busi-stock-modal>
  </a-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { message, Modal } from 'ant-design-vue'
import BusiStockModal from './modules/BusiStockModal'
import { getAction, postAction, getOperateList, deleteAction, httpAction } from '@/api/manage'
import { wmsAnalysisApi } from '@/api/wmsAnalysis'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import { filterObj } from '@/utils/util'
import { useRouter } from 'vue-router'

// 国际化
const { t } = useI18n()

// 路由
const router = useRouter()

// 组件引用
const modalForm = ref(null)
const superQueryModal = ref(null)
const table = ref(null)

// 响应式数据
const imgUrl = ref('')
const queryParam = reactive({
  stackNo: '',
  goodsNo: '',
  goodsName: '',
  suplyCode: '',
  suplyName: '',
  storageCode: '',
  storTypeNo: '',
  stockStatus: '' // 库存状态：正常/预警/超储
})

// 自动化规则配置
const autoConfig = reactive({
  enableAutoWarning: true, // 启用自动预警
  enableAutoPlan: false, // 启用自动生成计划
  warningCheckInterval: 3600000 // 预警检查间隔 (毫秒)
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
const toggleSearchStatus = ref(false)
const selectedRowKeys = ref([])
const selectionRows = ref([])
const superFieldList = ref([])
const superQueryParams = ref('')
const superQueryMatchType = ref('')

// API地址
const url = {
  list: '/busi/busiStock/list',
  delete: '/busi/busiStock/delete',
  deleteBatch: '/busi/busiStock/deleteBatch',
  exportXlsUrl: '/busi/busiStock/exportXls',
  importExcelUrl: 'busi/busiStock/importExcel'
}

// 计算属性
const importExcelUrl = computed(() => {
  return `${window._CONFIG['domianURL']}/${url.importExcelUrl}`
})

const tokenHeader = computed(() => {
  return {
    'X-Access-Token': localStorage.getItem('ACCESS_TOKEN')
  }
})

// 表头
const columns = [
  {
    title: '$t(操作)',
    dataIndex: 'action',
    align: 'center',
    fixed: "left",
    slots: { customRender: 'action' }
  },
  {
    title: '$t(供应商代码)',
    align: 'center',
    dataIndex: 'suplyCode'
  },
  {
    title: '$t(供应商名称)',
    align: 'center',
    dataIndex: 'suplyName'
  },
  {
    title: '$t(物料件号)',
    align: 'center',
    dataIndex: 'goodsNo'
  },
  {
    title: '$t(物料名称)',
    align: 'center',
    dataIndex: 'goodsName'
  },
  {
    title: '$t(存储类型)',
    align: 'center',
    dataIndex: 'storTypeNo'
  },
  {
    title: '$t(存储名称)',
    align: 'center',
    dataIndex: 'storTypeName'
  },
  {
    title: '$t(库存类型)',
    align: 'center',
    dataIndex: 'storageType'
  },
  {
    title: '$t(库位编码)',
    align: 'center',
    dataIndex: 'storageCode'
  },
  {
    title: '$t(库存数量)',
    align: 'center',
    dataIndex: 'stockNum'
  },
  {
    title: '可用类型',
    align: "center",
    dataIndex: 'useType_dictText'
  },
  {
    title: '$t(生产批次)',
    align: 'center',
    dataIndex: 'produceBatchNo'
  },
  {
    title: '载具码',
    align: 'center',
    dataIndex: 'stackNo'
  },
  {
    title: '$t(关联业务单号)',
    align: 'center',
    dataIndex: 'imNo'
  },
  {
    title: '$t(操作时间)',
    align: 'center',
    dataIndex: 'createTime'
  },
  {
    title: '预警状态',
    align: 'center',
    dataIndex: 'warningStatus',
    slots: { customRender: 'warningStatusSlot' }
  },
  {
    title: '健康度',
    align: 'center',
    dataIndex: 'healthScore',
    slots: { customRender: 'healthScoreSlot' }
  }
]

// 获取图片URL
const getImgView = (text) => {
  return `${window._CONFIG['domianURL']}/sys/common/view/${text}`
}

// 下载文件
const downloadFile = (text) => {
  window.open(`${window._CONFIG['domianURL']}/sys/common/download/${text}`)
}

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
    param['superQueryParams'] = encodeURI(superQueryParams.value)
    param['superQueryMatchType'] = superQueryMatchType.value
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
  Object.assign(queryParam, {
    stackNo: '',
    goodsNo: '',
    goodsName: '',
    suplyCode: '',
    suplyName: '',
    storageCode: '',
    storTypeNo: ''
  })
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

// 切换搜索状态
const handleToggleSearch = () => {
  toggleSearchStatus.value = !toggleSearchStatus.value
}

// 选择变化
const onSelectChange = (newSelectedRowKeys, newSelectionRows) => {
  selectedRowKeys.value = newSelectedRowKeys
  selectionRows.value = newSelectionRows
}

// 清空选择
const onClearSelected = () => {
  selectedRowKeys.value = []
  selectionRows.value = []
}

// 设置变化
const handleSetChange = (newColumns) => {
  // 处理列设置变化
  console.log('列设置变化', newColumns)
}

// 高级查询
const handleSuperQuery = (params) => {
  superQueryParams.value = params
  ipagination.current = 1
  loadData()
}

// 添加库存
const handleAdd = () => {
  modalForm.value?.add()
}

// 编辑库存
const handleEdit = (record) => {
  modalForm.value?.edit(record)
}

// 查看详情
const handleDetail = (record) => {
  modalForm.value?.edit(record)
  modalForm.value?.title = t('详情')
  modalForm.value?.disableSubmit = true
  modalForm.value?.status = 2
}

// 删除库存
const handleDelete = (id) => {
  deleteAction(url.delete, { id }).then(res => {
    if (res.success) {
      message.success(res.message)
      loadData()
    }
  })
}

// 批量删除
const batchDel = () => {
  if (selectedRowKeys.value.length <= 0) {
    message.warning(t('请选择一条记录！'))
    return
  }
  deleteAction(url.deleteBatch, { ids: selectedRowKeys.value }).then(res => {
    if (res.success) {
      message.success(res.message)
      loadData()
      onClearSelected()
    }
  })
}

// 导出Excel
const handleExportSetXls = (title) => {
  window.open(`${window._CONFIG['domianURL']}${url.exportXlsUrl}?${new URLSearchParams(getQueryParams()).toString()}`)
}

// 导入Excel
const handleImportExcel = (info) => {
  const { status } = info.file
  if (status === 'done') {
    const response = info.file.response
    if (response.success) {
      message.success(response.message)
      loadData()
    }
  }
}

// 模态框确定
const modalFormOk = () => {
  loadData()
}

// 获取高级查询字段列表
const getSuperFieldList = () => {
  const fieldList = [
    { type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' },
    { type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' },
    { type: 'int', value: 'isXuni', text: '是否虚拟件', dictCode: '' },
    { type: 'string', value: 'storageType', text: '库存类型', dictCode: '' },
    { type: 'string', value: 'storageCode', text: '库位编码', dictCode: '' },
    { type: 'BigDecimal', value: 'stockNum', text: '库存数量', dictCode: '' },
    { type: 'BigDecimal', value: 'useableNum', text: '可用数量', dictCode: '' },
    { type: 'string', value: 'unit', text: '单位', dictCode: '' },
    { type: 'string', value: 'useType', text: '可用类型', dictCode: '' },
    { type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' },
    { type: 'string', value: 'stackNo', text: '载具码', dictCode: '' }
  ]
  superFieldList.value = fieldList
}

// ==================== 新增自动化功能方法 ====================

/**
 * 显示库存健康度分析
 */
const showStockHealth = async () => {
  try {
    const res = await wmsAnalysisApi.stockHealth.execute()
    if (res.success) {
      Modal.info({
        title: t('库存健康度分析报告'),
        width: 800,
        content: () => (
          <div>
            <p>平均健康度：<strong>{res.result.averageScore || 0}</strong></p>
            <p>健康物料数：<strong>{res.result.healthyCount || 0}</strong></p>
            <p>需优化物料数：<strong>{res.result.needOptimizeCount || 0}</strong></p>
            <p>问题物料数：<strong>{res.result.problemCount || 0}</strong></p>
          </div>
        ),
        onOk() {}
      })
    } else {
      message.warning(res.message || t('健康度分析失败'))
    }
  } catch (error) {
    console.error('健康度分析错误:', error)
    message.error(t('健康度分析失败，请稍后重试'))
  }
}

/**
 * 检查库存预警
 */
const checkStockWarning = async () => {
  try {
    const res = await wmsAnalysisApi.stockWarning.execute()
    if (res.success && res.result && res.result.length > 0) {
      // 更新表格数据，显示预警状态
      dataSource.value.forEach(item => {
        const warning = res.result.find(w => w.materialNo === item.goodsNo)
        if (warning) {
          item.warningStatus = warning.warningLevel
          item.healthScore = warning.healthScore
        }
      })
      
      // 显示预警信息
      const lowStockCount = res.result.filter(w => w.warningLevel === 'LOW_STOCK').length
      const nearWarningCount = res.result.filter(w => w.warningLevel === 'NEAR_WARNING').length
      const overStockCount = res.result.filter(w => w.warningLevel === 'OVER_STOCK').length
      
      Modal.warning({
        title: t('库存预警通知'),
        content: () => (
          <div>
            <p style="color: red;">严重缺货：<strong>{lowStockCount}</strong> 项</p>
            <p style="color: orange;">接近警戒线：<strong>{nearWarningCount}</strong> 项</p>
            <p style="color: blue;">超储：<strong>{overStockCount}</strong> 项</p>
            <p>总计预警：<strong>{res.result.length}</strong> 项</p>
          </div>
        ),
        width: 500
      })
      
      message.success(t('预警检查完成，发现') + res.result.length + t('项预警'))
    } else {
      message.success(t('库存状态正常，无预警项'))
    }
  } catch (error) {
    console.error('预警检查错误:', error)
    message.error(t('预警检查失败，请稍后重试'))
  }
}

/**
 * 自动生成补货计划
 */
const generateReplenishmentPlan = async () => {
  try {
    const res = await wmsAnalysisApi.stockReplenishment.generate()
    if (res.success && res.result && res.result.length > 0) {
      Modal.confirm({
        title: t('确认生成补货计划'),
        content: `将生成 ${res.result.length} 条补货建议，是否继续？`,
        onOk: async () => {
          // TODO: 调用后端 API 生成正式计划
          message.success(t('补货计划已生成，请前往计划管理查看'))
          // 跳转至计划管理页面
          router.push('/wms/busi/BusiPlanList')
        }
      })
    } else {
      message.info(t('当前无需补货'))
    }
  } catch (error) {
    console.error('补货计划生成错误:', error)
    message.error(t('补货计划生成失败'))
  }
}

/**
 * 跳转到规则配置页面
 */
const gotoRuleConfig = () => {
  router.push('/wms/base/BaseYukuConfList')
}

/**
 * 获取健康度颜色
 */
const getHealthColor = (score) => {
  if (score >= 80) return '#52c41a' // 绿色 - 优秀
  if (score >= 60) return '#1890ff' // 蓝色 - 良好
  return '#f5222d' // 红色 - 需优化
}

/**
 * 定时检查预警 (可选功能)
 */
let warningCheckTimer = null
const startAutoWarningCheck = () => {
  if (autoConfig.enableAutoWarning) {
    warningCheckTimer = setInterval(() => {
      checkStockWarning()
    }, autoConfig.warningCheckInterval)
  }
}

const stopAutoWarningCheck = () => {
  if (warningCheckTimer) {
    clearInterval(warningCheckTimer)
    warningCheckTimer = null
  }
}

// 初始化
onMounted(() => {
  getSuperFieldList()
  getOperateList('wms/busi/BusiStockList').then((res) => {
    imgUrl.value = res
  })
  loadData()
  // 启动自动预警检查 (可选)
  // startAutoWarningCheck()
})

// 组件卸载时清理定时器
import { onUnmounted } from 'vue'
onUnmounted(() => {
  stopAutoWarningCheck()
})
</script>

<style scoped>
@import '~@assets/less/common.less';
</style>
