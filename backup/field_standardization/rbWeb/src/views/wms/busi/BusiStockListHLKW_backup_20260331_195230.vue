<template>
  <a-card :bordered='false'>
    <OperateGuidance :wfUrl='imgUrl'></OperateGuidance>
    <!-- 查询区域 -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline' @keyup.enter.native='searchQuery'>
        <a-row :gutter='24'>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('物料编码')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.goodsNo'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.goodsName'></a-input>
            </a-form-item>
          </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('存储区名称')">
                <j-multi-select-tag
                  v-model='queryParam.storTypeNo'
                  dictCode='storTypeName'
                  :placeholder="$t('请选择')"
                >
                </j-multi-select-tag>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('库存类型')">
                <j-multi-select-tag v-model='queryParam.storageType' dictCode='stack_type' :placeholder="$t('请选择')">
                </j-multi-select-tag>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('库位编码')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.storageCode'></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('库位排')">
                <j-multi-select-tag
                  v-model='queryParam.axisX'
                  dictCode='axisXDict'
                  :placeholder="$t('请选择')"
                >
                </j-multi-select-tag>
              </a-form-item>
            </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <span style='float: left; overflow: hidden' class='table-page-search-submitButtons'>
              <a-button type='primary' @click='searchQuery' icon='search'>{{ $t('查询') }}</a-button>
              <a-button type='primary' @click='searchReset' icon='reload' style='margin-left: 8px'>{{
                  $t('重置')
                }}</a-button>
              <a @click='handleToggleSearch' style='margin-left: 8px'>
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
    <div class='table-operator'>
      <a-button v-has="'admin:hl'" @click='printBusiStock()'>{{ $t('打印盘点清单') }}</a-button>
      <a-button type='primary' icon='download' @click="handleExportXls('库位库存表')">{{ $t('导出') }}</a-button>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class='ant-alert ant-alert-info' style='margin-bottom: 16px'>
        <i class='anticon anticon-info-circle ant-alert-icon'></i> {{ $t('已选择') }}
        <a style='font-weight: 600'>{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style='margin-left: 24px' @click='onClearSelected'>{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode='BusiStockListHLKW'
        ref='table'
        size='middle'
        bordered
        rowKey='index'
        :columns='columns'
        :dataSource='dataSource'
        :pagination='ipagination'
        :loading='loading'
        class='j-table-force-nowrap'
        @change='handleTableChange'
        :rowSelection='{ fixed: true, selectedRowKeys, onChange: onSelectChange }'
        @setChange='handleSetChange'
      >
        <template slot='htmlSlot' slot-scope='text'>
          <div v-html='text'></div>
        </template>
        <template slot='imgSlot' slot-scope='text'>
          <span v-if='!text' style='font-size: 12px; font-style: italic'>{{ $t('无图片') }}</span>
          <img
            v-else
            :src='getImgView(text)'
            height='25px'
            alt=''
            style='max-width: 80px; font-size: 12px; font-style: italic'
          />
        </template>
        <template slot='fileSlot' slot-scope='text'>
          <span v-if='!text' style='font-size: 12px; font-style: italic'>{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost='true'
            type='primary'
            icon='download'
            size='small'
            @click='downloadFile(text)'
            v-has="'admin:sskcDwLoad'"
          >
            {{ $t('下载') }}
          </a-button>
        </template>

        <span slot='action' slot-scope='text, record'>
          <a @click='handleDetail(record)'>{{ $t('详情') }}</a>
        </span>
      </e-table>
    </div>
    <ShippingMark ref='ShippingMark' />
    <busi-stock-modal ref='modalForm' @ok='modalFormOk'></busi-stock-modal>
    <print-busi-stock-h-l-k-w-list ref='printModalHLKW' />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiStockModal from './modules/BusiStockModal'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import ShippingMark from '@/views/lwwms/box/modules/ShippingMark'
import PrintBusiStockHLKWList from '@views/wms/busi/modules/PrintBusiStockHLKWList.vue'

export default {
  name: 'BusiStockList1',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ShippingMark,
    
      OperateGuidance,
    OperateGuidance,
    PrintBusiStockHLKWList
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      disableMixinCreated: true,
      description: '实时库存-库位库存',
      isAddPoint: true,
      imgUrl: '',
      /* 排序参数 */
      isorter: {
        column: 'storTypeNo',
        order: 'asc'
      },
      /* 分页参数 */
      ipagination:{
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100','500','1000'],
        showTotal: (total, range) => {
          return range[0] + "-" + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0
      },
      // 表头
      columns: [
        // {
        //   title: '#',
        //   dataIndex: '',
        //   key:'rowIndex',
        //   width:60,
        //   align:"center",
        //   customRender:function (t,r,index) {
        //     return parseInt(index)+1;
        //   }
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('库存类型'),
          align: 'center',
          dataIndex: 'storageType'
        },
        {
          title: this.$t('物料编码'),
          align: 'center',
          dataIndex: 'goodsNo'
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName'
        },
        {
          title: this.$t('库存数量(条)'),
          align: 'center',
          dataIndex: 'stockNum'
        },
        {
          title: this.$t('库存数量(件)'),
          align: 'center',
          dataIndex: 'jstocknum'
        },
        {
          title: this.$t('库存数量(万支)'),
          align: 'center',
          dataIndex: 'wstocknum'
        },
        {
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'storageCode'
        },
        {
          title: this.$t('库区'),
          align: 'center',
          dataIndex: 'storTypeName'
        },
        {
          title: this.$t('库位排'),
          align: 'center',
          dataIndex: 'axisX'
        },
        {
          title: this.$t('库位列'),
          align: 'center',
          dataIndex: 'axisY'
        },
        {
          title: this.$t('库位层'),
          align: 'center',
          dataIndex: 'axisZ'
        },
        {
          title: this.$t('库位深度'),
          align: 'center',
          dataIndex: 'axisZ0'
        }
      ],
      url: {
        list: '/Hl/vBusiStock/getVKWKCStockWvListPage',
        exportXlsUrl: '/Hl/vBusiStock/exportXls1'
      },
      dictOptions: {},
      superFieldList: []
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_STOCK_HLKW')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiStockListHLKW.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiStockList').then((res) => {
      console.log(res, 'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    onChange(e) {
      this.queryParam.isNotGoodsKtp = e.target.checked ? '1' : '0'
    },
    printBusiStock() {
      var params = this.getQueryParams()//查询条件
      getAction(this.url.list, params).then(res => {
        if (res.success) {
          let datas = res.result.records || res.result
          console.log('盘点库存清单：' + JSON.stringify(datas))
          this.$refs.printModalHLKW.show(datas)
        }
      })
    },
    initDictConfig() {
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'goodsNo', text: '物料编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageType', text: '库存类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageCode', text: '库位编码', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'stockNum', text: '库存数量(条)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'jstocknum', text: '库存数量(件)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'wstocknum', text: '库存数量(万支)', dictCode: '' })
      fieldList.push({ type: 'string', value: 'axisX', text: '库位排', dictCode: '' })
      fieldList.push({ type: 'string', value: 'axisY', text: '库位列', dictCode: '' })
      fieldList.push({ type: 'string', value: 'axisZ', text: '库位层', dictCode: '' })
      fieldList.push({ type: 'string', value: 'axisZ0', text: '库位深', dictCode: '' })
      this.superFieldList = fieldList
    },
    handleDetail: function(record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t('详情')
      this.$refs.modalForm.disableSubmit = true
      this.$refs.modalForm.disableSubmit1 = true
      this.$refs.modalForm.status = 2
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>