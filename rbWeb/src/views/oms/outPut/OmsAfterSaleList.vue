<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('订单编号')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsOrderCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('电商平台')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsCommercePlatform"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('三方订单号')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsThirdpartyorderCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('单据类型')">
                <j-dict-select-tag :disabled="isEdit" v-model="queryParam.omsDocumentType" :placeholder="$t('请选择')" dict-code="after_type" />
              </a-form-item>
            </a-col>

            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsCustomerName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('订单状态')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsOrderStatus"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开' ) }}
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
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('oms_sale_orders')">{{ $t('导出') }}</a-button>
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
      <!-- 高级查询区域 -->
      <j-super-query
        :field-list="superFieldList"
        ref="superQueryModalRef"
        @handle-super-query="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template #overlay>
          <a-menu>
            <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />{{ $t('删除') }}</a-menu-item>
          </a-menu>
        </template>
        <a-button style="margin-left: 8px"> {{ $t('批量操作') }} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <a-table
        ref="tableRef"
        size="middle"
        bordered
        row-key="id"
        class="j-table-force-nowrap"
        :scroll="{ x: true }"
        :columns="columns"
        :data-source="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :row-selection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        @change="handleTableChange"
      >
        <template #html-slot="{ text }">
          <div v-html="text"></div>
        </template>
        <template #img-slot="{ text }">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt=""
            style="max-width: 80px; font-size: 12px; font-style: italic"
          />
        </template>
        <template #file-slot="{ text }">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            {{ $t('下载') }}
          </a-button>
        </template>

        <template #action="{ text, record }">
          <span v-if="record.omsRightStatus == 'E'">
            <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
            <a-divider type="vertical" />

            <a-popconfirm :title="$t('确定无误吗?')" @confirm="() => handleCancel(record.id,'Y')">
              <a>{{ $t('确认无误') }}</a>
            </a-popconfirm>
            <a-divider type="vertical" />
          </span>

          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <template #overlay>
              <a-menu>
                <a-menu-item>
                  <a @click="handleDetail(record)">{{ $t('详情') }}</a>
                </a-menu-item>
                <a-menu-item>
                  <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                    <a>{{ $t('删除') }}</a>
                  </a-popconfirm>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </template>
      </a-table>
    </div>

    <OmsAfterSaleModal ref="modalFormRef" @ok="modalFormOk" />
  </a-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OmsAfterSaleModal from './modules/OmsAfterSaleModal'
import { getAction, postAction } from '@/api/manage'
import '@/assets/less/TableExpand.less'

// 使用mixin
const {
  dataSource, ipagination, loading, selectedRowKeys, queryParam, toggleSearchStatus,
  tokenHeader, tableRef, modalFormRef, superQueryModalRef,
  searchQuery, searchReset, handleToggleSearch, handleAdd, handleEdit,
  handleDelete, handleDetail, handleExportXls, handleImportExcel,
  modalFormOk, handleSuperQuery, batchDel, onClearSelected,
  onSelectChange, handleTableChange, getImgView, downloadFile
} = JeecgListMixin()

// 组件引用
const modalForm = modalFormRef
const table = tableRef
const superQueryModal = superQueryModalRef

// 响应式数据
const superFieldList = ref([])
const flag = ref(1)
const isEdit = ref(false)

// 初始化queryParam
queryParam.value = {
  omsOrderType: '05'
}

// 表头配置
const columns = ref([
  {
    title: '#',
    dataIndex: '',
    key: 'rowIndex',
    width: 60,
    align: 'center',
    customRender: function (t, r, index) {
      return parseInt(index) + 1
    }
  },
  {
    title: $t('操作'),
    dataIndex: 'action',
    align: 'center',
    fixed: 'left',
    width: 147,
    slots: { customRender: 'action' }
  },
  {
    title: $t('订单编号'),
    align: 'center',
    dataIndex: 'omsOrderCode'
  },
  {
    title: $t('电商平台'),
    align: 'center',
    dataIndex: 'omsCommercePlatform'
  },
  {
    title: $t('三方订单号'),
    align: 'center',
    dataIndex: 'omsThirdpartyorderCode'
  },
  {
    title: $t('单据类型'),
    align: 'center',
    dataIndex: 'omsDocumentType'
  },
  {
    title: $t('下单时间'),
    align: 'center',
    dataIndex: 'omsOrderTime'
  },
  {
    title: $t('客户编码'),
    align: 'center',
    dataIndex: 'omsCustomerCode'
  },
  {
    title: $t('供应商名称'),
    align: 'center',
    dataIndex: 'omsCustomerName'
  },
  {
    title: $t('收件人'),
    align: 'center',
    dataIndex: 'omsReceiverName'
  },
  {
    title: $t('收件人电话'),
    align: 'center',
    dataIndex: 'omsReceiverPhone'
  },
  {
    title: $t('快递备注'),
    align: 'center',
    dataIndex: 'omsExpressRemark'
  },
  {
    title: $t('单据备注'),
    align: 'center',
    dataIndex: 'omsOrderRemark'
  }
])

// URL配置
const url = {
  list: '/jeeoms/omsSaleOrders/list',
  delete: '/jeeoms/omsSaleOrders/delete',
  deleteBatch: '/jeeoms/omsSaleOrders/deleteBatch',
  exportXlsUrl: '/jeeoms/omsSaleOrders/exportXls',
  importExcelUrl: 'jeeoms/omsSaleOrders/importExcel',
  OupOrder: '/jeeoms/omsSaleOrders/generateOutbound',
  Cancel: '/jeeoms/omsSaleOrders/updaterightstatus'
}

// 导入Excel URL
const importExcelUrl = computed(() => {
  return `${window._CONFIG.domianURL}/${url.importExcelUrl}`
})

// 处理出库订单
const handleOupOrder = (e, record) => {
  const obj = {
    id: record.id
  }
  getAction('/jeeoms/omsSaleOrders/generateOutbound', obj).then((res) => {
    console.log(res)
  })
}

// 处理状态变更
const handleCancel = (id, type) => {
  let url = ''
  let Action = null
  if (type == 'Y') {
    url = '/jeeoms/omsSaleOrders/updaterightstatus'
    Action = postAction
  } else if (type == 'I') {
    url = '/jeeoms/omsSaleOrders/generateOutbound'
    Action = getAction
  }
  Action(url, { id, omsRightStatus: type }).then((res) => {
    if (res.success) {
      ElMessage.success(res.message)
      loadData()
    } else {
      ElMessage.warning(res.message)
    }
  })
}

// 拆单功能
const separateBill = (record) => {
  // record.omsJudSept = '0'
  console.log('拆单')
}

// 初始化字典配置
const initDictConfig = () => {
}

// 获取高级查询字段
const getSuperFieldList = () => {
  const fieldList = []
  fieldList.push({ type: 'string', value: 'omsOrderCode', text: '订单编号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsCommercePlatform', text: '电商平台', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsThirdpartyorderCode', text: '三方订单号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsOrderType', text: '订单类型', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsOrderTime', text: '下单时间', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsDownloadTime', text: '下载时间', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsHandlerAccount', text: '处理人账号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsHandlerName', text: '处理人', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsTaskAccount', text: '分派人账号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsTaskName', text: '分派人', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsCustomerCode', text: '客户编码', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsCustomerName', text: '供应商名称', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsCustomerAccount', text: '客户账号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsReceiverName', text: '收件人', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsReceiverPhone', text: '收件人电话', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsReceiverAddr', text: '收件人详细地址', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsReceiverCountry', text: '收货人国家', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsReceiverProvince', text: '收货人省份', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsReceiverCity', text: '收货人城市', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsReceiverArea', text: '收货人地区', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsOriginalorderNumber', text: '原订单号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsOrderTotal', text: '订单总数', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsOrderAmount', text: '订单总额', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsOrderStatus', text: '订单状态', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsPaymentStatus', text: '付款状态', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsPaymentAmount', text: '付款金额', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsRefundStatus', text: '退款状态', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsRefundAmount', text: '退款金额', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsSalereturnStatus', text: '退货状态', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsSalereturnTrackingNumber', text: '退货快递单号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsSalereturnTrackingName', text: '退货快递商', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsSettlementCurrency', text: '结算币种', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsShipmentsStatus', text: '发货状态', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsShipmentsTime', text: '发货时间', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsShipmentsPerson', text: '发货人', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsShipmentsTrackingNumber', text: '发货快递单号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsShipmentsTrackingName', text: '发货快递商', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsMergeorderMark', text: '合单标志', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsApartorderMark', text: '拆单标志', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsExpressRemark', text: '快递备注', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsOrderRemark', text: '单据备注', dictCode: '' })
  superFieldList.value = fieldList
}

// 生命周期
onMounted(() => {
  getSuperFieldList()
})
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
