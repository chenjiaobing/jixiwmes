<template>
  <a-card :bordered='false'>
    <OperateGuidance :wfUrl='imgUrl'></OperateGuidance>
    <!-- 查询区域 -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline' @keyup.enter.native='searchQuery'>
        <a-row :gutter='24'>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('卷烟编码')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.productcode'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('卷烟名称')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.productname'></a-input>
            </a-form-item>
          </a-col>
          <template v-if='toggleSearchStatus'>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('库区名称')">
                <j-multi-select-tag
                  v-model='queryParam.kuqu'
                  dictCode='storTypeNames'
                  :placeholder="$t('请选择')"
                >
                </j-multi-select-tag>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('库位编码')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.storageCode'></a-input>
              </a-form-item>
            </a-col>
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
      <a-button @click='printBusiStock()'>{{ $t('打印清单') }}</a-button>
      <a-button type='primary' icon='download' @click="handleExportXls('卷烟汇总表')">{{ $t('导出') }}</a-button>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class='ant-alert ant-alert-info' style='margin-bottom: 16px'>
        <i class='anticon anticon-info-circle ant-alert-icon'></i> {{ $t('已选择') }}
        <a style='font-weight: 600'>{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style='margin-left: 24px' @click='onClearSelected'>{{ $t('清空') }}</a>
        <a style='margin-left: 24px' @click='onLoadSumGoodsStockNum'>{{ $t('刷新统计') }}</a>
        <span style='margin-left: 30px'>{{ $t('条数：'+ reduceT) }}</span>
        <span style='margin-left: 30px'>{{ $t('件数：'+ reduceJ) }}</span>
        <span style='margin-left: 30px'>{{ $t('万支数：'+ reduceW) }}</span>
      </div>

      <e-table
        headingCode='HlBusiStockGoodsGroupList'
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
    <print-hl-busi-stock-goods-group-list ref='printHlGoodsGroup' />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiStockModal from './modules/BusiStockModal'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import ShippingMark from '@/views/lwwms/box/modules/ShippingMark'
import PrintHlBusiStockGoodsGroupList from '@views/wms/busi/modules/PrintHlBusiStockGoodsGroupList.vue'

export default {
  name: 'HlBusiStockGoodsGroupList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    PrintHlBusiStockGoodsGroupList,
    ShippingMark,
    BusiStockModal,
    OperateGuidance
  },
  data() {
    return {
      disableMixinCreated: true,
      description: '实时库存-物料汇总',
      isAddPoint: true,
      imgUrl: '',
      /* 排序参数 */
      isorter: {
        column: 'productname',
        order: 'asc'
      },
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100', '500', '1000'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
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
          title: this.$t('卷烟编码'),
          align: 'center',
          dataIndex: 'productcode'
        },
        {
          title: this.$t('卷烟名称'),
          align: 'center',
          dataIndex: 'productname'
        },
        {
          title: this.$t('库存数量(条)'),
          align: 'center',
          dataIndex: 'qty'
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
          title: this.$t('库区'),
          align: 'center',
          dataIndex: 'kuqu'
        },
        {
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'storageCode'
        }
      ],
      url: {
        list: '/Hl/vBusiStock/getGoodsListPage',
        exportXlsUrl: '/Hl/vBusiStock/exportXls3',
        sumGoodsStockNum: '/Hl/vBusiStock/sumGoodsStockNum',
      },
      dictOptions: {},
      superFieldList: [],
      reduceT : 0,
      reduceJ : 0,
      reduceW : 0,
    }
  },
  created() {
    this.onLoadSumGoodsStockNum();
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
  watch: {
    "queryParam"(newVal,oldVal){
      this.onLoadSumGoodsStockNum();
    }
  },
  methods: {
    onLoadSumGoodsStockNum() {
      let that = this;
      getAction(this.url.sumGoodsStockNum,that.queryParam).then(res => {
        if (res.success) {
          console.log('onLoadSumGoodsStockNum-万州所有库区物料详细汇总统计：' + JSON.stringify(res))
          that.reduceT = res.result.reduceT;
          that.reduceJ = res.result.reduceJ;
          that.reduceW = res.result.reduceW;
        }
      })
    },
    onChange(e) {
      this.queryParam.isNotGoodsKtp = e.target.checked ? '1' : '0'
    },
    printBusiStock() {
      var params = this.getQueryParams()//查询条件
      getAction(this.url.list, params).then(res => {
        if (res.success) {
          let datas = res.result.records || res.result
          console.log('盘点库存清单：' + JSON.stringify(datas))
          this.$refs.printHlGoodsGroup.show(datas)
        }
      })
    },
    initDictConfig() {
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'productcode', text: '物料编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'productname', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageCode', text: '库位编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'kuqu', text: '库区', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'qty', text: '库存数量(条)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'jstocknum', text: '库存数量(件)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'wstocknum', text: '库存数量(万支)', dictCode: '' })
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