<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('MES计划编号')">
              <a-input :placeholder="$t('请输入MES计划编号')" v-model="queryParam.mesNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('VSN编码')">
              <a-input :placeholder="$t('请输入VSN编码')" v-model="queryParam.vsn"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('需求时间')">
              <a-input :placeholder="$t('请输入VSN编码')" v-model="queryParam.xqsj"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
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

      <!-- <a-button type="primary"
      v-has="'admin:jhglExp'"
      icon="download" @click="handleExportXls('计划管理')">{{$t('导出')}}</a-button> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:jhglClear'">{{$t('清空')}}</a>
      </div>
      <e-table headingCode="BusiPlanList"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
            @change="handleTableChange"
          >
            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>
            <template slot="imgSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无图片')}}</span>
              <img
                v-else
                :src="getImgView(text)"
                height="25px"
                alt
                style="max-width:80px;font-size: 12px;font-style: italic;"
              />
            </template>
            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:jhglDwLoad'"
              >{{$t('下载')}}</a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit1(record,'qrsx')" v-has="'admin:jhglEdit'">{{$t('确认上线')}}</a> -->
            </span>
          </e-table>
    </div>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiPlanModal from './modules/BusiPlanModal'
import BusiMesJoinEpcModalList from './modules/BusiMesJoinEpcModalList'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'BusiPlanList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiPlanModal,
    OperateGuidance,
    
      OperateGuidance,List
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      labelCol: {
        xs: { span: 24 },
        sm: { span: 7 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      /* 排序参数 */
      isorter:{
        column: 'mesNo',
        order: 'asc',
      },
      description: '计划管理管理页面',
      visible1: false,
      cancelNum: 0,
      imgUrl: '',
      total1: '0',
      total2: '0',
      total3: '0',
      total4: '0',
      imStatus: '未上线',
      disableMixinCreated: true,
      // 表头
      columns: [
        {
          title: this.$t('VSN编码'),
          align: 'center',
          dataIndex: 'vsn'
        },
        {
          title: this.$t('描述'),
          align: 'center',
          dataIndex: 'name'
        },
        {
          title: this.$t('需求时间'),
          align: 'center',
          dataIndex: 'sxsj'
        },
        {
          title: this.$t('排序'),
          align: 'center',
          dataIndex: 'seq'
        },
        {
          title: this.$t('开始时间'),
          align: 'center',
          dataIndex: 'inTime'
        },
        {
          title: this.$t('结束时间'),
          align: 'center',
          dataIndex: 'outTime'
        },
        {
          title: this.$t('MES计划号'),
          align: 'center',
          dataIndex: 'mesNo'
        },
        {
          title: this.$t('主计划数量'),
          align: 'center',
          dataIndex: 'num'
        },
        {
          title: this.$t('内饰一已分拣数量'),
          align: 'center',
          dataIndex: 'nsyywc'
        },
        {
          title: this.$t('内饰一剩余分拣数量'),
          align: 'center',
          dataIndex: 'nsywwc'
        },
        {
          title:this.$t('内饰二已分拣数量'),
          align:"center",
          dataIndex: 'nseywc'
        },
        {
          title: this.$t('内饰二剩余分拣数量'),
          align: 'center',
          dataIndex: 'neewwc'
        },
        {
          title: this.$t('总装上线数'),
          align: 'center',
          dataIndex: 'zzsxs'
        },
        {
            title:this.$t('总装未上线数'),
            align:"center",
            dataIndex: 'zzwsxs'
          },
        {
            title:this.$t('内饰一分拣中'),
            align:"center",
            dataIndex: 'nsyfjz'
          },
        {
            title:this.$t('内饰二分拣中'),
            align:"center",
            dataIndex: 'nsefjz'
          },
      ],
      url: {
        list: '/busi/busiPlan/listspsPlan',
        delete: '/busi/busiPlan/delete',
        deleteBatch: '/busi/busiPlan/deleteBatch',
        exportXlsUrl: '/busi/busiPlan/exportXls',
        importExcelUrl: 'busi/busiPlan/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
      planId: '',
      isAddPoint:false
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_PLAN_LIST_1')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiPlanList1.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.loadData()
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiPlanList').then(res => {
      // console.log(res,'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      params.status = this.imStatus
      this.loading = true
      getAction(this.url.list, params).then(res => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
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
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'mesNo', text: 'MES计划编号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplierCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplierName', text: '供应商名称', dictCode: '' })
      // fieldList.push({type:'string',value:'planNo',text:'计划编号',dictCode:''})
      // fieldList.push({type:'string',value:'planId',text:'计划ID',dictCode:''})
      fieldList.push({ type: 'string', value: 'seq', text: '排班顺序', dictCode: '' })
      // fieldList.push({type:'string',value:'planType',text:'计划类型',dictCode:''})
      // fieldList.push({type:'string',value:'planDire',text:'单据方向',dictCode:''})
      fieldList.push({ type: 'string', value: 'vsnCode', text: '成品编码', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'planNum', text: '计划数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'unit', text: '单位', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'planTime', text: '计划生产时间' })
      fieldList.push({ type: 'string', value: 'workLine', text: '生产线', dictCode: '' })
      fieldList.push({ type: 'string', value: 'workClass', text: '班次', dictCode: 'bc' })
      // fieldList.push({type:'string',value:'planUser',text:'计划人',dictCode:''})
      // fieldList.push({type:'datetime',value:'arriveTime',text:'计划下达时间'})
      // fieldList.push({type:'string',value:'status',text:'状态',dictCode:''})
      // fieldList.push({type:'string',value:'linkPlanNo',text:'关联计划编号',dictCode:''})
      // fieldList.push({type:'string',value:'priority',text:'优先级',dictCode:''})
      // fieldList.push({type:'popup',value:'whNo',text:'仓库代码', popup:{code:'conf_wh',field:'warehouseCode',orgFields:'warehouseCode',destFields:'whNo'}})
      fieldList.push({ type: 'string', value: 'fulfilProd', text: '成品名称', dictCode: '' })
      // fieldList.push({type:'BigDecimal',value:'actualNum',text:'实际数量',dictCode:''})
      // fieldList.push({type:'int',value:'isXuni',text:'是否虚拟件',dictCode:'is_select'})
      // fieldList.push({type:'string',value:'workSeat',text:'工位',dictCode:''})
      // fieldList.push({type:'string',value:'beforePlanDate',text:'提前准备时间(小时)',dictCode:''})
      // fieldList.push({type:'int',value:'isReverse',text:'是否逆向',dictCode:'is_select'})
      // fieldList.push({type:'BigDecimal',value:'cxxhNum',text:'产线消耗数量',dictCode:''})
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>