<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('订单编号')">
              <a-input :placeholder="$t('请输入订单编号')" v-model="queryParam.omsOrderCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('电商平台')">
              <a-input :placeholder="$t('请输入电商平台')" v-model="queryParam.omsCommercePlatform"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('三方订单号')">
                <a-input :placeholder="$t('请输入三方订单号')" v-model="queryParam.omsThirdpartyorderCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('订单类型')">
                <a-input :placeholder="$t('请输入订单类型')" v-model="queryParam.omsOrderType"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' ) }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button> -->
      <!-- <a-button type="primary" icon="download" @click="handleExportXls('拆单合单')">{{$t('导出')}}</a-button> -->
      <!-- <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload> -->
      <!-- 高级查询区域 -->
      <!-- <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query> -->
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{ $t('删除') }}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> {{ $t('批量操作') }} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="OmsOrderDealList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"

        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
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

        <span slot="action" slot-scope="text, record">
          <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a>

          <a-divider type="vertical" /> -->
          <!-- v-show="hasCreated" -->
          <!-- <a @click="createOpOrder(record)" v-show="record.omsShipmentsStatus == '待发货'">生成出库单</a>
          <a-divider type="vertical" v-show="record.omsShipmentsStatus == '待发货'"/> -->

          <!-- changeExpress(record) -->
          <a @click="changeExpress(record)" v-show="record.omsShipmentsStatus == '发货中'">{{ $t('更换快递') }}</a>
          <a-divider type="vertical" v-show="record.omsShipmentsStatus == '发货中'"/>
          <a-dropdown>
            <a class="ant-dropdown-link">{{ $t('更多') }} <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              </a-menu-item>
              <!-- <a-menu-item>
                <a @click="createOpOrder(record)">生成出库单</a>
              </a-menu-item> -->
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{ $t('删除') }}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </e-table>
    </div>

    <oms-order-deal-modal ref="modalForm" @ok="modalFormOk1"/>
    <oms-output-order-modal ref="modalForm2" @ok="modalFormOk2"/>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OmsOrderDealModal from './modules/OmsOrderDealModal'
  import OmsOutputOrderModal from './modules/OmsOutputOrderModal'
  import '@/assets/less/TableExpand.less'

  export default {
    name: 'BusiChangeExpress',
    mixins: [JeecgListMixin],
    components: {
      OmsOrderDealModal,
      OmsOutputOrderModal
    },
    data () {
      return {
        description: '拆单合单管理页面',
        hasCreated: true,
        // 表头
        columns: [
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
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',

          scopedSlots: { customRender: 'action' }
        },
          {
            title: this.$t('订单编号'),
            align: 'center',
            dataIndex: 'omsOrderCode'
          },
          {
            title: this.$t('电商平台'),
            align: 'center',
            dataIndex: 'omsCommercePlatform'
          },
          {
            title: this.$t('三方订单号'),
            align: 'center',
            dataIndex: 'omsThirdpartyorderCode'
          },
          {
            title: this.$t('订单类型'),
            align: 'center',
            dataIndex: 'omsOrderType'
          },
          {
            title: this.$t('下单时间'),
            align: 'center',
            dataIndex: 'omsOrderTime'
          },
          // {
          //   title:this.$t('下载时间'),
          //   align:"center",
          //   dataIndex: 'omsDownloadTime'
          // },
          // {
          //   title:this.$t('处理人账号'),
          //   align:"center",
          //   dataIndex: 'omsHandlerAccount'
          // },
          // {
          //   title:this.$t('处理人'),
          //   align:"center",
          //   dataIndex: 'omsHandlerName'
          // },
          // {
          //   title:this.$t('分派人账号'),
          //   align:"center",
          //   dataIndex: 'omsTaskAccount'
          // },
          // {
          //   title:this.$t('分派人'),
          //   align:"center",
          //   dataIndex: 'omsTaskName'
          // },
          // {
          //   title:this.$t('客户编码'),
          //   align:"center",
          //   dataIndex: 'omsCustomerCode'
          // },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'omsCustomerName'
          },
          // {
          //   title:this.$t('客户账号'),
          //   align:"center",
          //   dataIndex: 'omsCustomerAccount'
          // },
          {
            title: this.$t('收件人'),
            align: 'center',
            dataIndex: 'omsReceiverName'
          },
          {
            title: this.$t('收件人电话'),
            align: 'center',
            dataIndex: 'omsReceiverPhone'
          },
          // {
          //   title:this.$t('收件人详细地址'),
          //   align:"center",
          //   dataIndex: 'omsReceiverAddr'
          // },
          // {
          //   title:this.$t('收货人国家'),
          //   align:"center",
          //   dataIndex: 'omsReceiverCountry'
          // },
          // {
          //   title:this.$t('收货人省份'),
          //   align:"center",
          //   dataIndex: 'omsReceiverProvince'
          // },
          // {
          //   title:this.$t('收货人城市'),
          //   align:"center",
          //   dataIndex: 'omsReceiverCity'
          // },
          // {
          //   title:this.$t('收货人地区'),
          //   align:"center",
          //   dataIndex: 'omsReceiverArea'
          // },
          {
            title: this.$t('原订单号'),
            align: 'center',
            dataIndex: 'omsOriginalorderNumber'
          },
          // {
          //   title:this.$t('订单总数'),
          //   align:"center",
          //   dataIndex: 'omsOrderTotal'
          // },
          // {
          //   title:this.$t('订单总额'),
          //   align:"center",
          //   dataIndex: 'omsOrderAmount'
          // },
          {
            title: this.$t('订单状态'),
            align: 'center',
            dataIndex: 'omsOrderStatus'
          },
          // {
          //   title:this.$t('付款状态'),
          //   align:"center",
          //   dataIndex: 'omsPaymentStatus'
          // },
          // {
          //   title:this.$t('付款金额'),
          //   align:"center",
          //   dataIndex: 'omsPaymentAmount'
          // },
          // {
          //   title:this.$t('退款状态'),
          //   align:"center",
          //   dataIndex: 'omsRefundStatus'
          // },
          // {
          //   title:this.$t('退款金额'),
          //   align:"center",
          //   dataIndex: 'omsRefundAmount'
          // },
          // {
          //   title:this.$t('退货状态'),
          //   align:"center",
          //   dataIndex: 'omsSalereturnStatus'
          // },
          // {
          //   title:this.$t('退货快递单号'),
          //   align:"center",
          //   dataIndex: 'omsSalereturnTrackingNumber'
          // },
          // {
          //   title:this.$t('退货快递商'),
          //   align:"center",
          //   dataIndex: 'omsSalereturnTrackingName'
          // },
          {
            title: this.$t('结算币种'),
            align: 'center',
            dataIndex: 'omsSettlementCurrency'
          },
          {
            title: this.$t('发货状态'),
            align: 'center',
            dataIndex: 'omsShipmentsStatus'
          },
          {
            title: this.$t('发货时间'),
            align: 'center',
            dataIndex: 'omsShipmentsTime'
          },
          {
            title: this.$t('发货人'),
            align: 'center',
            dataIndex: 'omsShipmentsPerson'
          },
          {
            title: this.$t('发货快递单号'),
            align: 'center',
            dataIndex: 'omsShipmentsTrackingNumber'
          },
          {
            title: this.$t('发货快递商'),
            align: 'center',
            dataIndex: 'omsShipmentsTrackingName'
          },
          // {
          //   title:this.$t('合单标志'),
          //   align:"center",
          //   dataIndex: 'omsMergeorderMark'
          // },
          // {
          //   title:this.$t('拆单标志'),
          //   align:"center",
          //   dataIndex: 'omsApartorderMark'
          // },
          {
            title: this.$t('快递备注'),
            align: 'center',
            dataIndex: 'omsExpressRemark'
          },
          {
            title: this.$t('单据备注'),
            align: 'center',
            dataIndex: 'omsOrderRemark'
          }
        ],
        url: {
          list: '/jeeoms/omsOrderDeal/list',
          delete: '/jeeoms/omsOrderDeal/delete',
          deleteBatch: '/jeeoms/omsOrderDeal/deleteBatch',
          exportXlsUrl: '/jeeoms/omsOrderDeal/exportXls',
          importExcelUrl: 'jeeoms/omsOrderDeal/importExcel'

        },
        dictOptions: {},
        superFieldList: []
      }
    },
    created() {
      this.getSuperFieldList()
      // console.log('数据拿不到？',this.dataSource)
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
      }
    },
    methods: {
      changeExpress(e) {
        this.$refs.modalForm2.show(e)
        // console.log('更换快递')
      },
      modalFormOk1() {

      },
      modalFormOk2() {
        this.loadData()
          // this.hasCreated = false
      },
      createOpOrder(e) {
        this.$refs.modalForm2.show(e)
        console.log('生成发货单')
      },
      initDictConfig() {
      },
      getSuperFieldList() {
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
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
