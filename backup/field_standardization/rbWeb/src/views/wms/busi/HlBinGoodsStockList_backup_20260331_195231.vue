<template>
  <a-card :bordered='false'>
    <OperateGuidance :wfUrl='imgUrl'></OperateGuidance>
    <!-- 查询区域 -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline' @keyup.enter.native='searchQuery'>
        <a-row :gutter='24'>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('卷烟编码')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.goodsNo'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('卷烟名称')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.goodsName'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('库位编码')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.binNo'></a-input>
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
            <a-form-item :label="$t('禁用储位')">
              <j-multi-select-tag
                v-model='queryParam.stopUsing'
                dictCode='is_select'
                :placeholder="$t('请选择')"
              >
              </j-multi-select-tag>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('空储位')">
              <j-multi-select-tag
                v-model='queryParam.isNullBin'
                dictCode='is_select'
                :placeholder="$t('请选择')"
              >
              </j-multi-select-tag>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('空托盘')">
              <j-multi-select-tag
                v-model='queryParam.isNotKtp'
                dictCode='is_select'
                :placeholder="$t('请选择')"
              >
              </j-multi-select-tag>
            </a-form-item>
          </a-col>
          <template v-if='toggleSearchStatus'>
<!--            <a-col :xl='6' :lg='7' :md='8' :sm='24'>-->
<!--              <a-form-item :label="$t('是否显示空储位')">-->
<!--                <a-checkbox @change='onChange1'></a-checkbox>-->
<!--              </a-form-item>-->
<!--            </a-col>-->
<!--            <a-col :xl='6' :lg='7' :md='8' :sm='24'>-->
<!--              <a-form-item :label="$t('是否显示空托盘')">-->
<!--                <a-checkbox @change='onChange2'></a-checkbox>-->
<!--              </a-form-item>-->
<!--            </a-col>-->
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
      <!--      <a-button v-has="'admin:hl'" @click='printBusiStock()'>{{ $t('打印清单') }}</a-button>-->
      <a-button type='primary' icon='download' @click="handleExportXls('卷烟汇总表')">{{ $t('导出') }}</a-button>
    </div>

    <!-- 库内转移信息 -->
    <div class='yikuDiv'>
      <a-modal
        id='yikuModal'
        :form='formYiKu'
        :visible='visibleYiKu'
        @ok='handleOkYiKu'
        @cancel='handleCancelYiKu'
        :confirm-loading='loadingHl'
      >
        <p>库内移库信息</p>
        <a-form :form='formYiKu' :label-col='labelCol' :wrapper-col='wrapperCol'>
          <a-form-item label='移出储位'>
            <a-input v-model='formYiKu.sourceStorage' id='sourceStorage' :placeholder="$t('请输入')" />
          </a-form-item>
          <a-form-item label='移入储位'>
              <a-input v-model='formYiKu.tarStorage' id='tarStorage' :placeholder="$t('请输入')" />
          </a-form-item>
        </a-form>
      </a-modal>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class='ant-alert ant-alert-info' style='margin-bottom: 16px'>
        <i class='anticon anticon-info-circle ant-alert-icon'></i> {{ $t('已选择') }}
        <a style='font-weight: 600'>{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style='margin-left: 24px' @click='onClearSelected'>{{ $t('清空') }}</a>
        <a style='margin-left: 24px' @click='onLoadSum'>{{ $t('刷新统计') }}</a>
        <span style='margin-left: 30px'>{{ $t('储位总数：' + countBinNo) }}</span>
        <span style='margin-left: 30px'>{{ $t('可用储位数：' + countBinNoStop) }}</span>
        <span style='margin-left: 30px'>{{ $t('禁用储位数：' + countNotBinNoStop) }}</span>
        <span style='margin-left: 30px'>{{ $t('总条数：' + reduceT) }}</span>
        <span style='margin-left: 30px'>{{ $t('总件数：' + reduceJ) }}</span>
        <span style='margin-left: 30px'>{{ $t('总万支数：' + reduceW) }}</span>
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
<!--          <a-divider type='vertical' />-->
<!--          <a @click='onYiKuClick(record)'>{{ $t('库内移库') }}</a>-->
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
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import ShippingMark from '@/views/lwwms/box/modules/ShippingMark'
import PrintHlBusiStockGoodsGroupList from '@views/wms/busi/modules/PrintHlBusiStockGoodsGroupList.vue'

export default {
  name: 'HlBusiStockGoodsGroupList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    PrintHlBusiStockGoodsGroupList,
    ShippingMark,
    BusiSto
      OperateGuidance,
    OperateGuidance
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      disableMixinCreated: true,
      description: '实时库存-立库汇总',
      isAddPoint: true,
      imgUrl: '',
      /* 排序参数 */
      isorter: {
        column: 'axisX,axisZ,axisY,axisZ0',
        order: 'asc'
      },
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100', '500', '1000', '2500'],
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
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'binNo'
        },
        {
          title: this.$t('卷烟编码'),
          align: 'center',
          dataIndex: 'goodsNo'
        },
        {
          title: this.$t('卷烟名称'),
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
        list: '/Hl/vBusiStock/getBinGoodsListPage',
        exportXlsUrl: '/Hl/vBusiStock/exportXls4',
        sumBinStockNum: '/Hl/vBusiStock/sumBinStockNum'
      },
      dictOptions: {},
      superFieldList: [],
      countBinNo: 0,
      countBinNoStop: 0,
      countNotBinNoStop: 0,
      reduceT: 0,
      reduceJ: 0,
      reduceW: 0,
      visibleYiKu: false,
      loadingHl: false,
      formYiKu: {},
      labelCol: {
        xs: { span: 28 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 28 },
        sm: { span: 12 }
      },
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_HLBINGOODSSTOCKLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\HlBinGoodsStockList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.onLoadSum()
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
    'queryParam'(newVal, oldVal) {
      this.onLoadSum()
    }
  },
  methods: {
    onYiKuClick(e) {
      if (e.goodsNo == null || e.goodsNo == '') {
        this.$message.warning(this.$t('该库位暂无物料库存，不可移库！'))
        return
      }
      this.formYiKu.sourceStorage = e.binNo
      //查询同巷道可用储位

      this.visibleYiKu = true
    },
    handleOkYiKu() {
      if (this.formYiKu.sourceStorage == null || this.formYiKu.sourceStorage == '') {
        this.$message.warning(this.$t('移出储位不能为空，不可移库！'))
        return
      }
      // if (this.formYiKu.tarStorage == null || this.formYiKu.tarStorage == '') {
      //   this.$message.warning(this.$t('移入储位不能为空，不可移库！'))
      //   return
      // }
      this.loadingHl = true
      // 处理确定按钮点击事件
      // postAction('/Hl/supplyPlan/transitionOm', that.formYiKu).then((res) => {
      //   if (res.code == 200) {
      //     that.loadingHl = false
      //     this.$message.success(res.message)
      //     that.visibleYiKu = false
      //     that.loadData()
      //   } else {
      //     that.loadingHl = false
      //     this.$message.error(res.message)
      //   }
      //   console.log(res)
      // })
    },
    handleCancelYiKu() {
      // 处理取消按钮点击事件
      this.visibleYiKu = false
    },
    onLoadSum() {
      let that = this
      getAction(this.url.sumBinStockNum).then(res => {
        if (res.success) {
          console.log('sumStock-立库库位库存统计：' + JSON.stringify(res))
          that.countBinNo = res.result.countBinNo
          that.countBinNoStop = res.result.countBinNoStop
          that.countNotBinNoStop = res.result.countNotBinNoStop
          that.reduceT = res.result.reduceT
          that.reduceJ = res.result.reduceJ
          that.reduceW = res.result.reduceW
        }
      })
    },
    onChange1(e) {
      this.queryParam.isNullBin = e.target.checked ? '1' : '0'
    },
    onChange2(e) {
      this.queryParam.isNotKtp = e.target.checked ? '1' : '0'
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
      fieldList.push({ type: 'string', value: 'binNo', text: '库位编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsNo', text: '卷烟编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsName', text: '卷烟名称', dictCode: '' })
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