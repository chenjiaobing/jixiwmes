<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('订单编号')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsOrderCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('电商平台')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsCommercePlatform"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('三方订单号')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsThirdpartyorderCode"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('订单类型')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsOrderType"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('下单时间')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsOrderTime"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('下载时间')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsDownloadTime"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('处理人账号')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsHandlerAccount"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('处理人')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsHandlerName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('分派人账号')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsTaskAccount"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('分派人')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsTaskName"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('客户编码')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsCustomerCode"></a-input>
              </a-form-item>
            </a-col> -->
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsCustomerName"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('客户账号')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsCustomerAccount"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收件人')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsReceiverName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收件人电话')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsReceiverPhone"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收件人详细地址')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsReceiverAddr"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收货人国家')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsReceiverCountry"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收货人省份')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsReceiverProvince"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收货人城市')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsReceiverCity"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收货人地区')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsReceiverArea"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('原订单号')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsOriginalorderNumber"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('订单总数')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsOrderTotal"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('订单总额')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsOrderAmount"></a-input>
              </a-form-item>
            </a-col> -->
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('订单状态')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsOrderStatus"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('付款状态')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsPaymentStatus"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('付款金额')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsPaymentAmount"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('退款状态')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsRefundStatus"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('退款金额')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsRefundAmount"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('退货状态')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsSalereturnStatus"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('退货快递单号')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsSalereturnTrackingNumber"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('退货快递商')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsSalereturnTrackingName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('结算币种')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsSettlementCurrency"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('发货状态')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsShipmentsStatus"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('发货时间')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsShipmentsTime"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('发货人')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsShipmentsPerson"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('发货快递单号')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsShipmentsTrackingNumber"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('发货快递商')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsShipmentsTrackingName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('合单标志')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsMergeorderMark"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('拆单标志')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsApartorderMark"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('快递备注')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsExpressRemark"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('单据备注')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsOrderRemark"></a-input>
              </a-form-item>
            </a-col> -->
          </template>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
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
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('oms_sale_orders')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-button type="primary" icon="download" @click="downloadExcel('订单信息模板')">{{ $t('Excel模板下载') }}</a-button>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />{{ $t('删除') }}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px">{{ $t('批量操作') }}  <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i>{{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :scroll="{ x: true }"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        @change="handleTableChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt=""
            style="max-width: 80px; font-size: 12px; font-style: italic"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <template #action="{ record }">
          <span v-if="record.omsRightStatus == 'E'">
            <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
            <a-divider type="vertical" />

            <a-popconfirm :title="$t('确定无误吗?')" @confirm="() => handleCancel(record.id,'Y')">
              <a>{{ $t('确认无误') }}</a>
            </a-popconfirm>
            <a-divider type="vertical" />
          </span>

          <!--  && record.omsJudSept != '0'  -->
          <span v-if="record.omsRightStatus == 'Y'">
            <a @click="separateBill(record)">{{ $t('拆单') }}</a>
            <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定生成出库单吗?')" @confirm="() => handleCancel(record.id,'I')">
              <a>{{ $t('生成出库单') }}</a>
            </a-popconfirm>
            <a-divider type="vertical" />
          </span>

          <a-dropdown>
            <a class="ant-dropdown-link">{{ $t('更多') }} <a-icon type="down" /></a>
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

    <oms-sale-orders-modal ref="modalForm" @ok="modalFormOk" />
    <OmsOrderSeperModel ref="modalForm2" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { getAction, postAction, downFile } from '@/api/manage'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OmsSaleOrdersModal from './modules/OmsSaleOrdersModal'
import OmsOrderSeperModel from './modules/OmsOrderSeperModel'
import '@/assets/less/TableExpand.less'

export default {
  name: 'OmsSaleOrdersList',
  mixins: [JeecgListMixin],
  components: {
    OmsSaleOrdersModal,
    OmsOrderSeperModel
  },
  data() {
    return {
      flag: 1,
      description: 'oms_sale_orders管理页面',
      queryParam: { omsOrderType: '01' },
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
          fixed: 'left',
          width: 147,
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
          title: this.$t('下单时间'),
          align: 'center',
          dataIndex: 'omsOrderTime'
        },
        {
          title: this.$t('客户编码'),
          align: 'center',
          dataIndex: 'omsCustomerCode'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'omsCustomerName'
        },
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
        {
          title: this.$t('订单总额'),
          align: 'center',
          dataIndex: 'omsOrderAmount'
        },
        {
          title: this.$t('订单状态'),
          align: 'center',
          dataIndex: 'omsOrderStatus'
        },
        {
          title: this.$t('付款状态'),
          align: 'center',
          dataIndex: 'omsPaymentStatus'
        },
        {
          title: this.$t('付款金额'),
          align: 'center',
          dataIndex: 'omsPaymentAmount'
        },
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
        list: '/jeeoms/omsSaleOrders/list',
        delete: '/jeeoms/omsSaleOrders/delete',
        deleteBatch: '/jeeoms/omsSaleOrders/deleteBatch',
        exportXlsUrl: '/jeeoms/omsSaleOrders/exportXls',
        importExcelUrl: 'jeeoms/omsSaleOrders/importExcel',
        OupOrder: '/jeeoms/omsSaleOrders/generateOutbound',
        Cancel: '/jeeoms/omsSaleOrders/updaterightstatus'
      },
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    downloadExcel(fileName) {
      let str = this.$router.history.current.fullPath
        const strArr = str.split('/')
        str = strArr[strArr.length - 1]
        getAction('/jeeoms/omsTemplate/list', { omsPath: str }).then(res => {
          if (res.result.records.length != 0) {
            this.downloadFile(res.result.records[0].omsUrl)
          } else {
              if (!fileName || typeof fileName !== 'string') {
                fileName = '导出文件'
              }
              downFile('/jeeoms/omsSaleOrders/downloadExcel').then((data) => {
                if (!data) {
                  this.$message.warning('文件下载失败')
                  return
                }
                if (typeof window.navigator.msSaveBlob !== 'undefined') {
                  window.navigator.msSaveBlob(new Blob([data], { type: 'application/vnd.ms-excel' }), fileName + '.xls')
                } else {
                  const url = window.URL.createObjectURL(new Blob([data], { type: 'application/vnd.ms-excel' }))
                  const link = document.createElement('a')
                  link.style.display = 'none'
                  link.href = url
                  link.setAttribute('download', fileName + '.xls')
                  document.body.appendChild(link)
                  link.click()
                  document.body.removeChild(link) // 下载完成移除元素
                  window.URL.revokeObjectURL(url) // 释放掉blob对象
                }
              })
          }
        })
    },
    handleOupOrder(e, record) {
        // record.omsJudSept = '0'
        const obj = {
          id: record.id
        }
        getAction('/jeeoms/omsSaleOrders/generateOutbound', obj).then((res) => {
          console.log(res)
          // if(res.success){
          //   this.$message.success(res.message)
          //   record.omsRightStatus = res.result
          // }else{
          //   this.$message.warning(res.message)
          // }
        })
    },
    handleCancel(id, type) {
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
          this.$message.success(res.message)
          this.loadData()
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    separateBill(record) {
      this.$refs.modalForm2.show(record)
      this.$refs.modalForm2.edit(record)
      this.$refs.modalForm2.title = '拆单'
      this.$refs.modalForm2.disableSubmit = false
      console.log('拆单')
    },
    initDictConfig() {},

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
      fieldList.push({ type: 'string', value: 'omsReceiverAddrt', text: '收件人详细地址2', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsReceiverAddrs', text: '收件人详细地址3', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsShipToZipCode', text: '邮政编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsRansPort', text: '运输状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsMailbox', text: '邮箱', dictCode: '' })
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
