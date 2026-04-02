<template>
  <a-card :bordered='false'>
    <OperateGuidance :wfUrl='imgUrl'></OperateGuidance>
    <!-- 查询区域 -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline' @keyup.enter.native='searchQuery'>
        <a-row :gutter='24'>
          <!-- <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('载具码')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.stackNo'></a-input>
            </a-form-item>
          </a-col> -->
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('物料编码')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.materialCode'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.materialName'></a-input>
            </a-form-item>
          </a-col>
          <template v-if='toggleSearchStatus'>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('供应商代码')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.supplierCode'></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.supplierName'></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('存储区名称')">
                <!-- <j-dict-select-tag
                  type='list'
                  v-model='queryParam.storageType'
                  dictCode='stack_type'
                  :placeholder="$t('请选择')"
                /> -->
                <j-multi-select-tag
                  v-model='queryParam.storTypeNo'
                  dictCode='storTypeName'
                  :placeholder="$t('请选择')">
                </j-multi-select-tag>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('库存类型')">
                <!-- <j-dict-select-tag
                  type='list'
                  v-model='queryParam.storageType'
                  dictCode='stack_type'
                  :placeholder="$t('请选择')"
                /> -->
                <j-multi-select-tag
                  v-model='queryParam.storageType'
                  dictCode='stack_type'
                  :placeholder="$t('请选择')">
                </j-multi-select-tag>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('冻结状态')">
                <j-dict-select-tag
                  type='list'
                  v-model='queryParam.freezeStatus'
                  dictCode='freeze_status'
                  :placeholder="$t('请选择')"
                />
              </a-form-item>


            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('库位编码')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.storageCode'></a-input>
              </a-form-item>
            </a-col> -->
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-model-item :label="$t('仓库代码')" :labelCol='labelCol' :wrapperCol='wrapperCol'>
                <j-search-select-tag v-model='queryParam.whNo' dict='conf_wh,wh_name,warehouseCode' />
              </a-form-model-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('是否展示空托盘库存')">
                <a-checkbox @change='onChange'></a-checkbox>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('批次')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.produceBatchNo'></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('是否展示在途库存')">
                <a-checkbox @change='onChange'></a-checkbox>
              </a-form-item>
            </a-col> -->
          </template>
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
      <a-button type='primary' icon='download' @click="handleExportXls('库区库存表')">{{ $t('导出') }}</a-button>
    </div>


    <!-- table区域-begin -->
    <div>
      <div class='ant-alert ant-alert-info' style='margin-bottom: 16px'>
        <i class='anticon anticon-info-circle ant-alert-icon'></i> {{ $t('已选择') }}
        <a style='font-weight: 600'>{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style='margin-left: 24px' @click='onClearSelected'>{{ $t('清空') }}</a>
        <span style='margin-left: 30px'>{{ $t('总条数：'+ sumTnum) }}</span>
      </div>


      <e-table headingCode='BusiStockListHLKQ'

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
               :rowSelection='{ fixed: true,selectedRowKeys, onChange: onSelectChange }'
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
    <print-busi-stock-h-l-k-q-list ref='printModalHLKQ' />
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
import PrintBusiStockHLKQList from '@views/wms/busi/modules/PrintBusiStockHLKQList.vue'

export default {
  name: 'BusiStockList1',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ShippingMark,
    
      OperateGuidance,
    OperateGuidance,
    PrintBusiStockHLKQList
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',

      disableMixinCreated: true,
      description: '实时库存-库区库存',
      isAddPoint: false,
      imgUrl: '',
      /* 排序参数 */
      isorter: {
        column: 'materialCode',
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
          dataIndex: 'materialCode'
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'materialName'
        },
        {
          title: this.$t('库存数量(条)'),
          align: 'center',
          dataIndex: 'stockNum'
        },
        {
          title: this.$t('库存数量(件)'),
          align: 'center',
          dataIndex: 'jstockNum'
        },
        {
          title: this.$t('库存数量(万支)'),
          align: 'center',
          dataIndex: 'wstockNum'
        },
        {
          title: this.$t('库区类型'),
          align: 'center',
          dataIndex: 'binType'
        },
        {
          title: this.$t('存储编码'),
          align: 'center',
          dataIndex: 'storTypeNo'
        },
        {
          title: this.$t('存储名称'),
          align: 'center',
          dataIndex: 'storTypeName'
        },
        {
          title: this.$t('仓库'),
          align: 'center',
          dataIndex: 'whNo'
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplierCode'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplierName'
        }

      ],
      url: {
        list: '/Hl/vBusiStock/getVQKKCStockWvListPage',
        sumStockNum: '/Hl/vBusiStock/sumStockNum',
        exportXlsUrl: '/Hl/vBusiStock/exportXls2'
      },
      dictOptions: {},
      superFieldList: [],
      sumTnum : 0,
      sumJnum : 0,
      sumWnum : 0,
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_STOCK_HLKQ')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiStockListHLKQ.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.sumStock();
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
    sumStock() {
      let that = this;
      var params = this.getQueryParams()//查询条件
      getAction(this.url.sumStockNum, params).then(res => {
        if (res.success) {
          console.log('sumStock-立库库位库存统计：' + JSON.stringify(res))
          that.sumTnum = res.result.sumTnum;
          that.sumJnum = res.result.sumJnum;
          that.sumWnum = res.result.sumWnum;
        }
      })
    },
    printBusiStock() {
      var params = this.getQueryParams()//查询条件
      getAction(this.url.list, params).then(res => {
        if (res.success) {
          let datas = res.result.records || res.result
          console.log('盘点库存清单：' + datas)
          this.$refs.printModalHLKQ.show(datas)
        }
      })
    },
    onChange(e) {
      this.queryParam.isNotGoodsKtp = e.target.checked ? '1' : '0'
    },
    initDictConfig() {
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'materialCode', text: '物料编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'materialName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageType', text: '库存类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageCode', text: '库位编码', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'stockNum', text: '库存数量(条)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'jstockNum', text: '库存数量(件)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'wstockNum', text: '库存数量(万支)', dictCode: '' })
      fieldList.push({ type: 'string', value: 'binType', text: '库区类型', dictCode: '' })
      this.superFieldList = fieldList
    },
    handlePrint(e) {
      if (this.selectedRowKeys.length < 1) {
        this.$message.warning(this.$t('请选择一条记录!'))
        return
      }
      let stackNolist = []
      this.selectionRows.forEach((item) => {
        stackNolist.push(item.stackNo)
      })
      let data = {
        list: this.selectionRows,
        param: {
          id: stackNolist.join(','),
          type: e,
          pageType: 'KCBQ'
        }
      }
      this.$refs.ShippingMark.onShow(data)
    },
    handleEdit: function(record, type) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t(type)
      this.$refs.modalForm.disableSubmit1 = false
      if (type == '调账') {
        this.$refs.modalForm.disableSubmit = true
        this.$refs.modalForm.status = 1
      } else {
        this.$refs.modalForm.disableSubmit = false
        this.$refs.modalForm.status = 3
      }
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