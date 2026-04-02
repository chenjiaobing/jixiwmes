import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiDayPlanModal from './modules/BusiDayPlanModal'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BusiDayPlanList',
  mixins: [JeecgListMixin],
  components: {
    BusiDayPlanModal,
    OperateGuidance,
  },
  data() {
    return {
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      description: '日计划管理页面',
      imgUrl: '',
      visible1: false,
      visibleGenerate: false,
      total1: '0',
      total2: '0',
      total3: '0',
      total4: '0',
      total5: '0',
      loading1:false,
      disableMixinCreated: true,
      imStatus: '未生成',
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
        // {
        //   title: this.$t('ID'),
        //   align: 'center',
        //   dataIndex: 'otherId'
        // },
        // {
        //   title: this.$t('是否审核'),
        //   align: 'center',
        //   dataIndex: 'isShenhe_dictText'
        // },
        // {
        //   title: this.$t('生产日期'),
        //   align: 'center',
        //   dataIndex: 'proDate',
        //   customRender: function(text) {
        //     return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
        //   }
        // },
        // {
        //   title: this.$t('是否打印'),
        //   align: 'center',
        //   dataIndex: 'isPrint_dictText'
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          scopedSlots: { customRender: 'action' }
        },
        // {
        //   title: this.$t('仓库代码'),
        //   align: 'center',
        //   dataIndex: 'whCusCode'
        // },
        // {
        //   title: this.$t('工厂'),
        //   align: 'center',
        //   dataIndex: 'facName_dictText'
        // },
        {
          title: this.$t('采购计划单号'),
          align: 'center',
          dataIndex: 'planId'
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supCusCode'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supCusName'
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'partCode'
        },
        // {
        //   title: this.$t('自编号'),
        //   align: 'center',
        //   dataIndex: 'xkGoodsNo'
        // },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'partName'
        },
        {
          title: this.$t('计划数量'),
          align: 'center',
          dataIndex: 'num'
        },
        {
          title: this.$t('取消数量'),
          align: 'center',
          dataIndex: 'clearNum'
        },
        // {
        //   title: this.$t('需求日期'),
        //   align: 'center',
        //   dataIndex: 'needTime',
        //   customRender: function(text) {
        //     return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
        //   }
        // },
        // {
        //   title: this.$t('货运代理'),
        //   align: 'center',
        //   dataIndex: 'hyProxy'
        // },
        // {
        //   title: this.$t('货运代理名称'),
        //   align: 'center',
        //   dataIndex: 'hyProxyName'
        // },
        // {
        //   title: this.$t('交货日期'),
        //   align: 'center',
        //   dataIndex: 'arriTime'
        // },
         {
          title: this.$t('计划员'),
          align: 'center',
          dataIndex: 'planMen'
        },
        {
          title: this.$t('上线时间'),
          align: 'center',
          dataIndex: 'dhTime'
        },
        // {
        //   title: this.$t('到货地点'),
        //   align: 'center',
        //   dataIndex: 'facAddr'
        // },
         {
          title: this.$t('上线日期'),
           align: 'center',
          dataIndex: 'arriDate'
        },
        // {
        //   title: this.$t('发料时间'),
        //   align: 'center',
        //   dataIndex: 'faliaoDate'
        // },
        // {
        //   title: this.$t('提前准备时间(时)'),
        //   align: 'center',
        //   dataIndex: 'tqzbDate'
        // },
        {
          title: this.$t('创建日期'),
          align: 'center',
          // dataIndex: 'datee',
          dataIndex: 'createTime',
          // customRender: function(text) {
          //   return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          // }
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          // dataIndex: 'planMen',
          dataIndex: 'createBy'
        },
        {
          title: this.$t('是否删除'),
          align: 'center',
          dataIndex: 'vimPostt'
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        },

        {
          title: this.$t('新车件'),
          align: 'center',
          dataIndex: 'otherId'
        },
        // {
        //   title: this.$t('是否已生成任务'),
        //   align: 'center',
        //   dataIndex: 'isGenerate'
        // },
        // {
        //   title: this.$t('序号'),
        //   align: 'center',
        //   dataIndex: 'xuHao'
        // },
        // {
        //   title: this.$t('VMI岗位'),
        //   align: 'center',
        //   dataIndex: 'vimPostt'
        // },
        // {
        //   title: this.$t('条形码编码'),
        //   align: 'center',
        //   dataIndex: 'barCode'
        // },
        // {
        //   title: this.$t('计量单位'),
        //   align: 'center',
        //   dataIndex: 'meaUnit'
        // },
         {
           title: this.$t('工位代码'),
           align: 'center',
           dataIndex: 'staCode'
         },

        // {
        //   title: this.$t('取消数量'),
        //   align: 'center',
        //   dataIndex: 'clearNum'
        // },
        // {
        //   title: this.$t('包装标准量'),
        //   align: 'center',
        //   dataIndex: 'pallStadNum'
        // },
        // {
        //   title: this.$t('箱数'),
        //   align: 'center',
        //   dataIndex: 'boxs'
        // },
        // {
        //   title: this.$t('起始箱数'),
        //   align: 'center',
        //   dataIndex: 'startBoxs'
        // },
        // {
        //   title: this.$t('结束箱数'),
        //   align: 'center',
        //   dataIndex: 'endBoxs'
        // },
        // {
        //   title: this.$t('拆包数量'),
        //   align: 'center',
        //   dataIndex: 'unpackNum'
        // },
        // {
        //   title: this.$t('配送线路及物料类别'),
        //   align: 'center',
        //   dataIndex: 'deliLine'
        // },
        // {
        //   title: this.$t('包装型号'),
        //   align: 'center',
        //   dataIndex: 'pallModel'
        // },
        // {
        //   title: this.$t('计划序号'),
        //   align: 'center',
        //   dataIndex: 'planXu'
        // },
        // {
        //   title: this.$t('分线工位代码'),
        //   align: 'center',
        //   dataIndex: 'branLocaCode'
        // },
        // {
        //   title: this.$t('说明'),
        //   align: 'center',
        //   dataIndex: 'explainDes'
        // },
        // {
        //   title: this.$t('备注'),
        //   align: 'center',
        //   dataIndex: 'remark'
        // },
        // {
        //   title: this.$t('是否终止计划'),
        //   align: 'center',
        //   dataIndex: 'isEndPlan_dictText'
        // },
        // {
        //   title: this.$t('是否无效'),
        //   align: 'center',
        //   dataIndex: 'isInvalid_dictText'
        // },
        // {
        //   title: this.$t('拒绝原因'),
        //   align: 'center',
        //   dataIndex: 'refuReas'
        // },
        // {
        //   title: this.$t('打印时间'),
        //   align: 'center',
        //   dataIndex: 'printTime'
        // },
        // {
        //   title: this.$t('收货地址'),
        //   align: 'center',
        //   dataIndex: 'imAddr'
        // },
        // {
        //   title: this.$t('RDC岗位'),
        //   align: 'center',
        //   dataIndex: 'rdcPostt'
        // },
        // {
        //   title: this.$t('生产线工段'),
        //   align: 'center',
        //   dataIndex: 'proLineSect'
        // },
        // {
        //   title: this.$t('异常数量'),
        //   align: 'center',
        //   dataIndex: 'abnorNum'
        // }
      ],
      url: {
        list: '/busi/busiDayPlan/list',
        delete: '/busi/busiDayPlan/delete',
        getStatusTotal: '/busi/busiDayPlan/getStatusTotal',
        deleteBatch: '/busi/busiDayPlan/deleteBatch',
        exportXlsUrl: '/busi/busiDayPlan/exportXls',
        importExcelUrl: 'busi/busiDayPlan/importExcel',
        cancelPlan: '/busi/busiDayPlan/cancelPlan'
      },
      expandedRowKeys: [],
      dictOptions: {},
      superFieldList: [],
      cancelNum: 0,
      planNum:0,
      confirmLoading: false,
      statusTotal1:{}
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('WMS_DAY_PLAN')
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiDayPlanList').then(res => {
      console.log(res, 'aoaoaoaoao')
      this.imgUrl = res
    })
    this.loadData()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    searchQuery() {
      let superQueryModalREF = this.$refs.superQueryModal
      let params = superQueryModalREF.removeEmptyObject(superQueryModalREF.queryParamsModel)
      console.log(params)
      let params2 = []
      params.map((item,index)=>{
        if(item.field && item.val){
          params2.push(item)
        }
      })
      let matchType = superQueryModalREF.matchType
      if(params2.length == 0){
        this.superQueryParams=''
        this.superQueryFlag = false
      }else{
        this.superQueryFlag = true
        this.superQueryParams=JSON.stringify(params2)
        this.superQueryMatchType = matchType
      }
      this.loadData(1)
    },
    statusTotal(){
      getAction(this.url.getStatusTotal).then(res => {
        if (res.success) {
          this.statusTotal1 = res.result
          }
      })
    },
    getFlInfo(record) {
      this.$refs.modalForm1.planId = record.id
      this.$refs.modalForm1.suplyCode = record.supCusCode
      this.$refs.modalForm1.goodsNo = record.partCode
      this.$refs.modalForm1.list()
      this.$refs.modalForm1.title = '库存信息'
      this.$refs.modalForm1.disableSubmit = false
    },
    tabChange(active) {
      this.imStatus = active
      this.loadData()
    },
    loadData(arg) {
      this.statusTotal()
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      this.queryParam.status = this.imStatus
      params.status = this.imStatus
      this.loading = true
      getAction(this.url.list, params).then(res => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (this.imStatus == '未生成') {
            this.total1 = res.result.total
          }else if (this.imStatus == '未完成') {
            this.total2 = res.result.total
          } else if (this.imStatus == '已完成') {
            this.total3 = res.result.total
          } else if (this.imStatus == '部分取消') {
            this.total4 = res.result.total
          } else if (this.imStatus == '已取消') {
            this.total5 = res.result.total
          }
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
    generateTask(item) {
      getAction('/busi/busiDayPlan/generateTask', {
        id: item.id
      }).then(res => {
        if (res.success) {
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
      })
    },
    handelModal() {
      this.confirmLoading = true
      if (this.cancelNum > 0) {
        this.cancelNum = -this.cancelNum
      }
      getAction(this.url.cancelPlan, {
        id: this.planId,
        cancelNum: this.cancelNum
      }).then(res => {
        if (res.success) {
          this.cancelModal()
          this.loadData()
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
          this.confirmLoading = false
      })
    },
    cancelModal() {
      this.visible1 = false
      this.cancelNum = ''
      this.planId = ''
    },
    cancelPlan(rowItem) {
      this.visible1 = true
      this.planId = rowItem.id
      this.planNum = rowItem.num
    },
    cancelPlans() {
      postAction('/busi/busiDayPlan/cancelPlans', {
          id: this.selectedRowKeys.join(',')
      }).then(res => {
        if (res.success) {
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    generateOm2(){
      this.visibleGenerate = true
    },
    handelGenerate(){
      if(!this.queryParam.bcid) return this.$message.error("请选择波次")
      let that = this
      that.loading1 = true
      let arr = []
      this.selectionRows.map((item,index)=>{
        arr.push(item.omsOrderid)
      })
      if(arr.length > 0){
        this.queryParam['selections'] = arr.join(',')
      }
      getAction('/busi/busiDayPlan/generateOm2',this.queryParam ).then(res => {
            if (res.success) {
              that.loadData()
              that.cancelGenerate()
              that.loading1 = false
              that.$message.success(res.message)
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
    },
    cancelGenerate(){
      this.visibleGenerate = false
      this.queryParam.bcid = ''
    },
    generateOm() {
      let that = this
      this.$confirm({
        title: this.$t('提示'),
        content: this.$t('确认生成 ?'),
        onOk() {
          that.loading1 = true
          postAction('/busi/busiDayPlan/generateOm1', {
            id: that.selectedRowKeys.join(',')
          }).then(res => {
            if (res.success) {
              that.loadData()
              that.loading1 = false
              that.$message.success(res.message)
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        },
        onCancel() {}
      })
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      // fieldList.push({ type: 'string', value: 'otherId', text: 'ID', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'isShenhe', text: '是否审核', dictCode: 'is_select' })
      fieldList.push({ type: 'string', value: 'planId', text: '计划编号', dictCode: '' })
      fieldList.push({ type: 'date', value: 'proDate', text: '生产日期' })
      // fieldList.push({ type: 'string', value: 'isPrint', text: '是否打印', dictCode: 'is_select' })
      // fieldList.push({ type: 'string', value: 'isRefuse', text: '是否拒绝', dictCode: 'is_select' })
      fieldList.push({ type: 'date', value: 'needTime', text: '需求日期' })
      // fieldList.push({ type: 'date', value: 'datee', text: '日期' })
      // fieldList.push({ type: 'string', value: 'noo', text: '编号', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'xuHao', text: '序号', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'facName', text: '工厂名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'partCode', text: '部品代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'partName', text: '部品名称', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'vimPostt', text: 'VMI岗位', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'barCode', text: '条形码编码', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'meaUnit', text: '计量单位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'staCode', text: '工位地址', dictCode: '' })
      // fieldList.push({ type: 'date', value: 'arriDate', text: '到货日期' })
      fieldList.push({ type: 'string', value: 'arriTime', text: '到货时间', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'num', text: '数量', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'pallStadNum', text: '包装标准量', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'boxs', text: '箱数', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'startBoxs', text: '起始箱数', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'endBoxs', text: '结束箱数', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'unpackNum', text: '拆包数量', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'deliLine', text: '配送线路及物料类别', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'pallModel', text: '包装型号', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'whCusCode', text: '仓储客户代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supCusCode', text: '供货客户代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supCusName', text: '供货供应商名称', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'planXu', text: '计划序号', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'branLocaCode', text: '分线工位代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'planMen', text: '计划员', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'explainDes', text: '说明', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'isEndPlan', text: '是否终止计划', dictCode: 'is_select' })
      // fieldList.push({ type: 'string', value: 'isInvalid', text: '是否无效', dictCode: 'is_select' })
      // fieldList.push({ type: 'string', value: 'refuReas', text: '拒绝原因', dictCode: '' })
      // fieldList.push({ type: 'datetime', value: 'printTime', text: '打印时间' })
      // fieldList.push({ type: 'string', value: 'imAddr', text: '收货地址', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'rdcPostt', text: 'RDC 岗位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'proLineSect', text: '生产线工段', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'abnorNum', text: '异常数量', dictCode: '' })
      this.superFieldList = fieldList
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('WMS_DAY_PLAN')
  }
}
</script>