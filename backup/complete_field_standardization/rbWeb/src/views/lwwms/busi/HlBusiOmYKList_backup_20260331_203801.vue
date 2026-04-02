<template>
  <a-card class='j-inner-table-wrapper' :bordered='false'>
    <OperateGuidance :wfUrl='imgUrl'></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline'>
        <a-row :gutter='24'>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('出库单号')">
              <a-input v-model='queryParam.omNo' :placeholder="$t('请输入出库单号')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('计划编号')">
              <a-input v-model='queryParam.planNo' :placeholder="$t('请输入计划编号')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('是否已生成发料')">
              <j-dict-select-tag :placeholder="$t('请选择')" v-model='queryParam.isGenerate' dictCode='is_select' />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('状态')">
              <a-select v-model='queryParam.status' :placeholder="$t('请选择')">
                <a-select-option value='已完成'>已完成</a-select-option>
                <a-select-option value='未完成'>未完成</a-select-option>
                <a-select-option value='已取消'>已取消</a-select-option>
                <a-select-option value='已关闭'>已关闭</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('订单类型')">
              <j-search-select-tag
                type='list'
                v-model='queryParam.omType'
                dict='order_types'
                :placeholder="$t('请输入订单类型')"
              />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('出库类型')">
              <j-search-select-tag
                type='list'
                v-model='queryParam.outmType'
                dict='order_type_fxck'
                :placeholder="$t('请输入出库类型')"
              />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('仓库')">
              <a-input v-model='queryParam.whNo' :placeholder="$t('请输入仓库')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('备注')">
              <a-input v-model='queryParam.remark' :placeholder="$t('请输入备注')" />
            </a-form-item>
          </a-col>
          <a-col :xl='9' :lg='14' :md='12' :sm='24'>
            <a-form-item :label="$t('创建时间')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class='query-group-cust'
                dateFormat='YYYY-MM-DD HH:mm:ss'
                v-model='queryParam.createTime_begin'
              ></j-date>
              <span class='query-group-split-cust'></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class='query-group-cust'
                dateFormat='YYYY-MM-DD HH:mm:ss'
                v-model='queryParam.createTime_end'
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl='3' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('创建人')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.createBy'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <span class='table-page-search-submitButtons table-operator'>
              <a-button type='primary' icon='search' @click='searchQuery'>{{ $t('查询') }}</a-button>
              <a-button type='primary' icon='reload' @click='searchReset'>{{ $t('重置') }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin   v-has="'admin:ckExp'"  v-has="'admin:ckImp'" -->
    <div class='table-operator'>
      <a-button type='primary' v-has="'admin:ckAdd'" icon='plus' @click='handleAdd'>{{ $t('新增') }}</a-button>
      <a-button type='primary' icon='download' @click="handleExportXls('出库主表')">{{ $t('导出') }}</a-button>
      <a-upload
        name='file'
        :showUploadList='false'
        :multiple='false'
        :headers='tokenHeader'
        :action='importExcelUrl'
        @change='handleImportExcel'
      >
        <a-button type='primary' icon='import'>{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- <a-button type='primary' icon @click='getFlInfo' v-has="'admin:ckHqJgFl'">{{ $t('获取加工发料') }}</a-button> -->
      <a-button type='primary' icon @click='generateFlTask' :loading='loading1' v-has="'admin:ckGeFl'"
      >{{ $t('生成发料任务') }}
      </a-button>
      <a-button type='primary' icon @click='generateXiajiaTask' :loading='loading1' v-has="'admin:ckGeXIAJIA'"
      >{{ $t('批量下架') }}
      </a-button>
      <a-button type='primary' icon @click='generateJipeiTask' :loading='loading1' v-has="'admin:ckGeJIPEI'"
      >{{ $t('批量归位') }}
      </a-button>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList='superFieldList'
        ref='superQueryModal'
        @handleSuperQuery='handleSuperQuery'
      ></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete"/>
            <span>{{$t('删除')}}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>批量操作</span>
          <a-icon type="down"/>
        </a-button>
      </a-dropdown>-->
<!--      <a-button v-has="'admin:hl'" type='primary' @click='showModalHCFJCKD' icon>{{ $t('合成分拣出库单') }}</a-button>-->
    </div>
    <!-- 操作按钮区域 end -->

    <!-- 分拣出库信息 -->
    <div class='hqts'>
      <a-modal
        id='htqsmodal'
        :form='formHCFJCKD'
        :visible='visibleHCFJCKD'
        @ok='handleOkHCFJCKD'
        @cancel='handleCancelHCFJCKD'
        :confirm-loading='loadingHl'
      >
        <p>分拣出库信息</p>
        <a-form :form='formHCFJCKD' :label-col='labelCol' :wrapper-col='wrapperCol'>
          <a-form-item label='时间'>
            <a-date-picker v-model='formHCFJCKD.pickdate' id='pickdate' />
          </a-form-item>
          <a-form-item label='类型'>
             
            <j-dict-select-tag type='list' v-model='formHCFJCKD.manualautosupply' dictCode='omBinType'
                               :placeholder="$t('请选择')" />
          </a-form-item>
          <a-form-item label='批次' class='language-box2'>
            <j-search-select-tag v-model='formHCFJCKD.batchno' :dictOptions='persons' :placeholder="$t('请选择')" />
          </a-form-item>
        </a-form>
      </a-modal>
    </div>


    <!-- table区域 begin -->
    <div>
      <a-alert type='info' showIcon style='margin-bottom: 16px'>
        <template slot='message'>
          <span>{{ $t('已选择') }}</span>
          <a style='font-weight: 600; padding: 0 4px'>{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style='margin-left: 24px' @click='onClearSelected' v-has="'admin:ckClear'">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <e-table
        headingCode='HlBusiOmYKList'
        ref='table'
        size='middle'
        bordered
        rowKey='id'
        class='j-table-force-nowrap'
        :loading='loading'
        :columns='columns'
        :dataSource='dataSource'
        :pagination='ipagination'
        :expandedRowKeys='expandedRowKeys'
        :rowSelection='{ selectedRowKeys, onChange: onSelectChange }'
        @expand='handleExpand'
        @change='handleTableChange'
      >
        <!-- 内嵌table区域 begin -->
        <template slot='expandedRowRender' slot-scope='record'>
          <a-tabs tabPosition='top' class='infoTabsTable'>
            <a-tab-pane :tab="$t('出库明细表')" key='busiOmInfo' forceRender>
              <busi-om-info-sub-table :record='record' />
            </a-tab-pane>
          </a-tabs>
        </template>
        <!-- 内嵌table区域 end -->

        <template slot='htmlSlot' slot-scope='text'>
          <div v-html='text'></div>
        </template>

<!--        <template slot='imgSlot' slot-scope='text'>-->
<!--          <span v-if='!text' style='font-size: 12px; font-style: italic'>无图片</span>-->
<!--          <img-->
<!--            v-else-->
<!--            :src='getImgView(text)'-->
<!--            height='25px'-->
<!--            alt=''-->
<!--            style='max-width: 80px; font-size: 12px; font-style: italic'-->
<!--          />-->
<!--        </template>-->

<!--        <template slot='fileSlot' slot-scope='text'>-->
<!--          <span v-if='!text' style='font-size: 12px; font-style: italic'>无文件</span>-->
<!--          <a-button v-else :ghost='true' type='primary' icon='download' size='small' @click='downloadFile(text)'>-->
<!--            下载-->
<!--          </a-button>-->
<!--        </template>-->

        <template slot='action' slot-scope='text, record'>
          <a-dropdown v-has="'admin:ckPrCko'">
            <a class='ant-dropdown-link'>
              打印
              <a-icon type='down' />
            </a>
            <a-menu slot='overlay'>
<!--              <a-menu-item v-has="'admin:ckPrCko'">-->
<!--                <a @click="printOm3(record, 'xsckd')">{{ $t('销售出库单') }}</a>-->
<!--              </a-menu-item>-->
<!--              <a-menu-item v-has="'admin:ckPrCko'">-->
<!--                <a @click="printOm3(record, 'dbd')">{{ $t('调拨单') }}</a>-->
<!--              </a-menu-item>-->
<!--              <a-menu-item v-has="'admin:ckPrCko'">-->
<!--                <a @click="printOm3(record, 'tld')">{{ $t('退料单') }}</a>-->
<!--              </a-menu-item>-->
              <a-menu-item v-has="'admin:ckPrCko'">
                <a @click="printOm3(record, 'jhd')">{{ $t('拣货单') }}</a>
              </a-menu-item>
<!--              <a-menu-item v-has="'admin:ckPrCko'">-->
<!--                <a @click="printOm3(record, 'lld')">{{ $t('领料单') }}</a>-->
<!--              </a-menu-item>-->
            </a-menu>
          </a-dropdown>
<!--          <a-divider type='vertical' v-has="'admin:ckPrCko1'" />-->
<!--          <a @click='printOm1(record)' v-has="'admin:ckPrCko1'">{{ $t('自定义拣货单') }}</a>-->
<!--          <a-divider type='vertical' v-has="'admin:SortOutPrint'" />-->
<!--          <a @click='printExpress(record)' v-has="'admin:SortOutPrint'">{{ $t('打印面单') }}</a>-->
<!--          <a-divider type='vertical' v-has="'admin:SortOutPrint'" />-->
<!--          <a @click='printSortOut(record)' v-has="'admin:SortOutPrint'">{{ $t('打印批次单') }}</a>-->
<!--          &lt;!&ndash; v-has="'admin:PrePackageTag'" &ndash;&gt;-->
<!--          <a-divider type='vertical' v-if="record.omType == 'ybjh'" />-->
<!--          <a @click='printOm2(record)' v-if="record.omType == 'ybjh'">{{ $t('打印预包标签') }}</a>-->
          <a-divider type='vertical' />
          <a-popconfirm :title="$t('确定编辑?')" @confirm='() => handleEdit(record)'>
            <a v-has="'admin:ckEdit'">{{ $t('编辑') }}</a>
          </a-popconfirm>
          <a-divider type='vertical' />
          <a @click='handleDetail(record)'>{{ $t('详情') }}</a>
          <a-divider type='vertical' v-has="'admin:ckCck'" />
          <a-popconfirm :title="$t('确定取消吗?')" @confirm='() => handleDelete(record.id)'>
            <a v-has="'admin:ckCck'">{{ $t('取消') }}</a>
          </a-popconfirm>
          <a-divider type='vertical' v-has="'admin:ckCck'" />
          <a-popconfirm :title="$t('确定关闭吗?')" @confirm='() => handleClose(record)'>
            <a v-has="'admin:ckCck'">{{ $t('关闭') }}</a>
          </a-popconfirm>
        </template>
      </e-table>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <printXSCKD ref='printxsckd' />
    <printTLD ref='printtld' />
    <printJHD2 ref='printJHD2' />
    <printJHD3 ref='printJHD3' />
    <printJHD ref='printjhd' />
    <printDBD ref='printdbd' />
    <printLLD ref='printlld' />
    <printHQZY ref='printhqzy' />
    <print ref='print' />
    <SortOutPrint ref='SortOutPrint' />
    <printExpressOrd ref='printExpressOrd' />
    <PrePackageTag ref='PrePackageTag' />
    <busi-om-modal ref='modalForm' @ok='modalFormOk' />
    <busi-om-ck-modal ref='modalForm1' @close='refresh' @ok='modalFormOk' />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiOmModal from './modules/HlBusiOmModal'
import BusiOmCkModal from './modules/BusiOmCkModal'
import BusiOmInfoSubTable from './subTables/BusiOmInfoSubTable'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import print from '@/components/print/print'
import SortOutPrint from '@/components/print/SortOutPrint'
import printExpressOrd from '@/components/print/printExpressOrd'
import printXSCKD from './modules/printXSCKD'
import printDBD from './modules/printDBD'
import printTLD from './modules/printtld'
import printJHD from './modules/printJHD'
import printLLD from './modules/printLLD'
import printJHD2 from './modules/printJHD2'
import printJHD3 from './modules/printJHD3'
import printHQZY from './modules/printHQZY'
import PrePackageTag from '@/components/print/PrePackageTag'
import { dat } from '../../wms/modeling/js/dat.gui.min'

export default {
  name: 'HlBusiOmList',
  mixins: [JeecgListMixin],
  components: {
    BusiOmModal,
    BusiOmInfoSubTable,
    printExpressOrd,
    BusiOm
      OperateGuidance,
    OperateGuidance,
    print,
    PrePackageTag,
    SortOutPrint,
    printXSCKD,
    printDBD,
    printTLD,
    printJHD,
    printJHD2,
    printJHD3,
    printLLD,
    printHQZY
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      loadingHl: false,
      selectedPerson: '',
      isLoading: false,
      persons: [],
      linkNo: '',
      linkType: 'HT',
      formData: {
        userId: ''
      },
      formCJHT: {
        baseSupplyOne: {
          attr2: '',
          attr3: '',
          supplyZhName: ''
        },
        baseSupplyTwo: {
          attr2: '',
          attr3: '',
          supplyZhName: ''
        }
      },
      formHCFJCKD: {},
      labelCol: {
        xs: { span: 28 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 28 },
        sm: { span: 12 }
      },
      visibleCJHT: false,
      visibleHCFJCKD: false,
      visibleSCHTQS: false,
      description: '出库主表列表管理页面',
      imgUrl: '',
      total: '0',
      disableMixinCreated: true,
      loading1: false,
      // 表头
      columns: [
        // {
        //   title: '#',
        //   key: 'rowIndex',
        //   width: 60,
        //   align: 'center',
        //   customRender: (t, r, index) => parseInt(index) + 1
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          // width: 174,
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime'
        },
        {
          title: this.$t('仓库'),
          align: 'center',
          dataIndex: 'whNo'
        },
        {
          title: this.$t('出库单号'),
          align: 'center',
          dataIndex: 'omNo'
        },
        {
          title: this.$t('是否已生成发料'),
          align: 'center',
          dataIndex: 'isGenerate_dictText'
        },
        {
          title: this.$t('订单类型'),
          align: 'center',
          dataIndex: 'omType_dictText'
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status'
        },
        {
          title: this.$t('出库类型'),
          align: 'center',
          dataIndex: 'outmType'
        },
        {
          title: this.$t('优先级'),
          align: 'center',
          dataIndex: 'priority_dictText'
        },
        {
          title: this.$t('车牌号'),
          align: 'center',
          dataIndex: 'carNumber'
        },
        {
          title: this.$t('总计划数'),
          align: 'center',
          dataIndex: 'sumPlanNum'
        },
        {
          title: this.$t('未完成数'),
          align: 'center',
          dataIndex: 'sumWwcPlanNum'
        },
        {
          title: this.$t('已完成数'),
          align: 'center',
          dataIndex: 'sumYwcPlanNum'
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          dataIndex: 'createBy_dictText'
        }
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/busi/busiOm/list3',
        delete: '/busi/busiOm/delete',
        getStatusTotal: '/busi/busiOm/getStatusTotal',
        deleteBatch: '/busi/busiOm/deleteBatch',
        exportXlsUrl: '/busi/busiOm/exportXls',
        importExcelUrl: '/busi/busiOm/importExcel',
        list1: '/busi/busiOm/queryBusiOmInfoByMainId',
        getBusiOmPrintInfoUrl: '/busi/busiOm/getBusiOmPrintInfo',
        cfca3201: 'busi/busiOm/cfca3201',
        cfca3203: 'busi/busiOm/cfca3203',
        queryBusiOmAndSupply: 'busi/busiOm/queryBusiOmAndSupply',
        updateByIdBusiOm: 'busi/busiOm/updateByIdBusiOm'
      },
      superFieldList: [],
      Ids: [],
      // statusTotal1: {}
      busiOm: {}
    }
  }, watch: {
    'formHCFJCKD.manualautosupply'(){
      console.log('manualautosupply:',this.formHCFJCKD);
      this.persons = [];
      this.changePickdate();
    },
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_HLBUSIOMYKLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\HlBusiOmYKList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiOmList').then((res) => {
      // console.log(res,'aoaoaoaoao')
      this.imgUrl = res
    })
    this.loadData()
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl
    }
  },
  methods: {
    changePickdate() {
      let that = this
      postAction('/Hl/supplyPlan/queryBatchNo', that.formHCFJCKD).then((res) => {
        if (res.code == 200) {
          this.$message.success(res.message)
          this.fetchPersons(res.result)
        } else {
          this.$message.error(res.message)
        }
        console.log(res)
      })
    },
    fetchPersons(data) {
      this.isLoading = true
      // 发起异步请求获取人员数据
      // 这里使用setTimeout模拟异步请求的延迟
      setTimeout(() => {
        console.log('23423423', data)
        let arr = []
        data.map((item, index) => {
          arr.push({
            value: item.batchno,
            text: item.batchno
          })
        })
        this.persons = arr
        this.isLoading = false
      }, 1000)
    },
    handleDropdownVisibleChange(visible) {
      if (visible && this.persons.length === 0) {
        this.fetchPersons()
      }
    },
    showModalHCFJCKD() {
      this.visibleHCFJCKD = true
    },
    handleOkHCFJCKD() {
      this.loadingHl = true
      // 处理确定按钮点击事件
      var that = this
      postAction('/Hl/supplyPlan/transitionOm', that.formHCFJCKD).then((res) => {
        if (res.code == 200) {
          that.loadingHl = false
          this.$message.success(res.message)
          that.visibleHCFJCKD = false
          that.loadData()
        } else {
          that.loadingHl = false
          this.$message.error(res.message)
        }
        console.log(res)
      })
    },
    handleCancelHCFJCKD() {
      // 处理取消按钮点击事件
      this.visibleHCFJCKD = false
    },
    statusTotal() {
      getAction(this.url.getStatusTotal, {}).then((res) => {
        if (res.success) {
          this.statusTotal1 = res.result
        }
      })
    },
    printOm3(record, type) {
      var params = this.getQueryParams() //查询条件
      // console.log(params,'779999')
      params.omNo = record.omNo
      params.type = type
      getAction(this.url.getBusiOmPrintInfoUrl, params).then((res) => {
        if (res.success) {
          if (type == 'xsckd') {
            this.$refs.printxsckd.show(res.result)
          } else if (type == 'dbd') {
            this.$refs.printdbd.show(res.result)
          } else if (type == 'tld') {
            this.$refs.printtld.show(res.result)
          } else if (type == 'jhd') {
            this.$refs.printjhd.show(res.result)
          } else if (type == 'lld') {
            this.$refs.printlld.show(res.result)
          } else if (type == 'htmb') {
            this.$refs.printlld.show(res.result)
          } else if (type == 'hqzy') {
            console.log('货权转移--', res.result)
            this.$refs.printhqzy.show(res.result)
          }
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
      })
    },
    printOm(record) {
      this.$refs.print.show('om', record.omNo)
    },
    printOm1(record) {
      let url =
        window._CONFIG['domianURL'] +
        '/jmreport/view/818714644574883840?dataId=' +
        record.omNo +
        '&token=' +
        this.tokenHeader['X-Access-Token']
      window.open(url)
    },
    printSortOut(record) {
      this.$refs.SortOutPrint.show('ecfj', record.omNo)
    },
    printExpress(record) {
      this.$refs.printExpressOrd.show('ecfj', record.omNo)
    },
    deWeight(arr) {
      for (var i = 0; i < arr.length - 1; i++) {
        for (var j = i + 1; j < arr.length; j++) {
          if (arr[i].expressNo == arr[j].expressNo) {
            arr.splice(j, 1)
            j--
          }
        }
      }
      return arr
    },
    async printOm2(record) {
      let arrIt = []
      await getAction('/busi/busiTaskIm/list2', {
        taskType: 'fanbao',
        linkNo: record.omNo,
        pageNo: 1,
        pageSize: 10000
      }).then((res) => {
        let arr = this.deWeight(JSON.parse(JSON.stringify(res.result.records)))
        arr.map((item, index) => {
          let obj = {
            expressNo: item.stackNo,
            omNo: record.omNo,
            list: []
          }
          res.result.records.map((v, i) => {
            if (obj.expressNo == v.stackNo) {
              obj.list.push({
                materialName: '11508-02A',
                materialCode: '11508-02A',
                num: v.taskNum
              })
            }
          })
          arrIt.push(obj)
        })
      })
      this.$refs.PrePackageTag.show(arrIt)
    },
    initDictConfig() {
    },
    // tabChange(active) {
    //   this.imStatus = active
    //   this.loadData()
    // },
    refresh() {
      console.log('aaaaaaaaaaa')
      this.loadData()
    },
    loadData(arg) {
      this.statusTotal()
      if (!this.url.list) {
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件

      // params.status = null
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          // if (this.imStatus == '未完成') {
          //   this.total1 = res.result.total
          // } else if (this.imStatus == '已完成') {
          //   this.total2 = res.result.total
          // } else if (this.imStatus == '已取消') {
          //   this.total3 = res.result.total
          // } else if (this.imStatus == '已关闭') {
          //   this.total4 = res.result.total
          // }
          // if (this.imStatus == '全部信息') {
          //   this.total = res.result.total
          // }
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    handleDetail: function(record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t('详情')
      this.$refs.modalForm.disableSubmit = true
      this.$refs.modalForm.flag = 1
    },
    handleEdit: function(record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t('编辑')
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.flag = 1
    },
    handleAdd: function() {
      this.$refs.modalForm.add()
      this.$refs.modalForm.title = this.$t('新增')
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.flag = 1
    },
    handleClose: function(record) {
      var that = this
      getAction('/busi/busiOm/close', { id: record.id }).then((res) => {
        if (res.success) {
          that.$message.success(res.message)
          that.loadData()
        } else {
          that.$message.warning(res.message)
        }
      })
    },
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'omNo', text: '出库单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'planNo', text: '计划编号', dictCode: '' })
      fieldList.push({ type: 'date', value: 'endTime', text: '要求交货时间' })
      fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: 'zhuangtai' })
      fieldList.push({ type: 'string', value: 'omType', text: '出库类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'priority', text: '优先级', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    },
    getFlInfo() {
      this.$refs.modalForm1.list()
      this.$refs.modalForm1.title = this.$t('出库表')
      this.$refs.modalForm1.disableSubmit = false
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.busiOm = selectionRows[0]
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
      console.log(this.selectionRows, '我是选中页面的数据')
    },
    generateFlTask() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      } else {
        this.Ids = []
        this.selectionRows.forEach((item) => {
          let choseId = {
            id: item.omNo
          }
          this.Ids.push(choseId)
        })
        console.log(this.Ids, '我是id和数量')
      }
      for (let i = 0; i < this.selectionRows.length; i++) {
        const element = this.selectionRows[i]
        if (element.omType == 'HQZY') {
          if (element.status != '已签署') {
            this.$message.warn(this.$t('合同未签署，暂无法生成'))
            return
          }
        }
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否生成发料任务?'),
        onOk: function() {
          that.loading1 = true
          postAction(`/base/webPapi/postdata`, {
            list01: that.Ids,
            sourceType: 'faliao'
          }).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
              that.onClearSelected()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    },
    generateXiajiaTask() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      } else {
        this.Ids = []
        this.selectionRows.forEach((item) => {
          let choseId = {
            id: item.id
          }
          this.Ids.push(choseId)
        })
        console.log(this.Ids, '我是id和数量')
      }
      for (let i = 0; i < this.selectionRows.length; i++) {
        const element = this.selectionRows[i]
        if (element.omType == 'HQZY') {
          if (element.status != '已签署') {
            this.$message.warn(this.$t('合同未签署，暂无法下架'))
            return
          }
          if (element.isGenerate == 0) {
            this.$message.warn(this.$t('请先生成发料'))
            return
          }
        }
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否批量下架?'),
        onOk: function() {
          that.loading1 = true
          postAction(`/base/webPapi/postdata`, {
            list01: that.Ids,
            sourceType: 'xiajia'
          }).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
              that.onClearSelected()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    },
    generateJipeiTask() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      } else {
        this.Ids = []
        this.selectionRows.forEach((item) => {
          let choseId = {
            id: item.id
          }
          this.Ids.push(choseId)
        })
        console.log(this.Ids, '我是id和数量')
      }
      for (let i = 0; i < this.selectionRows.length; i++) {
        const element = this.selectionRows[i]
        if (element.omType == 'HQZY') {
          if (element.status != '已完成') {
            this.$message.warn(this.$t('请检查单据状态，是否已完成，暂无法归位'))
            return
          }
        }
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否批量归位?'),
        onOk: function() {
          that.loading1 = true
          postAction(`/base/webPapi/postdata`, {
            list01: that.Ids,
            sourceType: 'jipei'
          }).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    }
  }
}
</script>
<style lang='less' scoped>
@import '~@assets/less/common.less';

.language-box2 {
  ::v-deep .ant-select-dropdown {
    min-width: 15% !important;
  }
}
</style>