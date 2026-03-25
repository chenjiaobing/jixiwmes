<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('日期')">
              <j-date dateFormat="YYYY-MM-DD" :placeholder="$t('请选择日期')" v-model="queryParam.time" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('产品链路')">
              <a-input :placeholder="$t('请输入产品链路单号')" v-model="queryParam.productLink"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('袋号')">
              <a-input :placeholder="$t('请输入袋号')" v-model="queryParam.stackNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('交易单号')">
              <a-input :placeholder="$t('请输入交易单号')" v-model="queryParam.omsOrderid"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('配送单号')">
              <a-input :placeholder="$t('请输入配送单号')" v-model="queryParam.expressNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓储单号')">
              <a-input :placeholder="$t('请输入仓储单号')" v-model="queryParam.warehouseCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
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
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button type="primary" icon="download" @click="exportExcel('出库交接单')">{{ $t('导出') }}</a-button>
      <a-button type="primary" @click="ReceiptPrint()">{{ $t('打印') }}</a-button>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
    </div>

    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:kcxxClear'">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BusiDeliveryReceipt"
        ref="table"
        size="middle"

        bordered
        rowKey="stackNo"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
        <span slot="action" slot-scope="text, record">
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
        </span>
      </e-table>
    </div>
    <DeliveryReceiptPrint ref="DeliveryReceiptPrint"></DeliveryReceiptPrint>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import EXCEL from '@/utils/excel'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction } from '@/api/manage'
import DeliveryReceiptPrint from './modules/DeliveryReceiptPrint'
import LAY_EXCEL from 'lay-excel'

export default {
  name: 'BusiDeliveryReceipt',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    DeliveryReceiptPrint
  },
  data() {
    return {
      dataSource: [],
      description: this.$t('库存表管理页面'),
      // 表头
      columns: [
        {
          title: this.$t('序号'),
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          }
        },
        // {
        //   title: this.$t('操作'),
        //   dataIndex: 'action',
        //   align: 'center',
        //
        //
        //   scopedSlots: { customRender: 'action' }
        // },
        {
          title: this.$t('日期'),
          align: 'center',
          dataIndex: 'updateTime'
        },
        {
          title: this.$t('产品链路'),
          align: 'center',
          dataIndex: 'productLink'
        },
        {
          title: this.$t('袋号'),
          align: 'center',
          dataIndex: 'stackNo'
        },
        {
          title: this.$t('仓储单号'),
          align: 'center',
          dataIndex: 'warehouseCode'
        },
        {
          title: this.$t('交易单号'),
          align: 'center',
          dataIndex: 'omsOrderid'
        },
        {
          title: this.$t('配送单号'),
          align: 'center',
          dataIndex: 'expressNo'
        }
      ],
      url: {
        list: '/busi/busiOm/getchukuywc',
        delete: '/busi/busiStock/delete',
        deleteBatch: '/busi/busiStock/deleteBatch',
        exportXlsUrl: '/busi/busiStock/exportXls',
        importExcelUrl: 'busi/busiStock/importExcel'
      },
      superFieldList: [],
      isAddPoint: false
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    exportExcel(title) {
      if (this.selectionRows.length === 0) return this.$message.error('无数据可导出')
      const data = JSON.parse(JSON.stringify(this.selectionRows))
      data.map((item, index) => {
        item.index = index + 1
      })
      data.unshift({
        index: '序号',
        updateTime: '日期',
        productLink: '产品链路',
        stackNo: '袋号',
        warehouseCode: '仓储单号',
        omsOrderid: '交易单号',
        expressNo: '配送单号'
      })
      console.log('data***' + data)
      EXCEL.exportArrayToExcel(data)
    },
    ReceiptPrint() {
      if (this.selectionRows.length == 0) return this.$message.error(this.$t('请选择数据'))
      this.$refs.DeliveryReceiptPrint.open(this.selectionRows)
    },
    initDictConfig() {},
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'updateTime', text: '日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'productLink', text: '产品链路', dictCode: '' })
      fieldList.push({ type: 'int', value: 'stackNo', text: '袋号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'warehouseCode', text: '仓储单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsOrderid', text: '交易单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'expressNo', text: '配送单号', dictCode: '' })
      this.superFieldList = fieldList
    },
    handleDetail: function(record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t('详情')
      this.$refs.modalForm.disableSubmit = true
      this.$refs.modalForm.status = 2
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
