import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, postAction, getOperateList } from '@/api/manage'
import BusiTaskJipeiModal from './modules/BusiTaskJipeiModal'
import BusiPickUserModal from './modules/BusiPickUserModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BusiTaskJipeiList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiTaskJipeiModal,
    BusiPickUserModal,
    OperateGuidance,
  },
  data() {
    return {
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      imgUrl: '',
      description: '任务 - 集配管理页面',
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
          fixed: 'left',
          scopedSlots: { customRender: 'action' },
        },
        {
          title: this.$t('关联单号'),
          align: 'center',
          dataIndex: 'linkNo',
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'suplyCode',
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'suplyName',
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'goodsNo',
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName',
        },
        {
          title: this.$t('操作人'),
          align: 'center',
          dataIndex: 'operUser_dictText',
        },
        {
          title: this.$t('上线时间'),
          align: 'center',
          dataIndex: 'approTime',
        },
        {
          title: this.$t('任务优先级'),
          align: 'center',
          dataIndex: 'priority_dictText',
        },
        {
          title: this.$t('出库类型'),
          align: 'center',
          dataIndex: 'approUser',
        },
        {
          title: this.$t('当前仓位'),
          align: 'center',
          dataIndex: 'sourceStorage',
        },
        {
          title: this.$t('任务数量'),
          align: 'center',
          dataIndex: 'taskNum',
        },
        {
          title: this.$t('领料已完成未交付数量'),
          align: 'center',
          dataIndex: 'completeNum',
        },
        {
          title: this.$t('班次'),
          align: 'center',
          dataIndex: 'workClass_dictText',
        },
        {
          title: this.$t('载具码'),
          align: 'center',
          dataIndex: 'stackNo',
        },
        {
          title: this.$t('源载具码'),
          align: 'center',
          dataIndex: 'sourceStackNo',
        },
        {
          title: this.$t('源类型'),
          align: 'center',
          dataIndex: 'sourceType_dictText',
        },
        {
          title: this.$t('目标类型'),
          align: 'center',
          dataIndex: 'tarType_dictText',
        },
        {
          title: this.$t('目标仓位'),
          align: 'center',
          dataIndex: 'tarStorage',
        },
        // {
        //   title: this.$t('任务单位'),
        //   align:"center",
        //   dataIndex: 'taskUnit'
        // },
        {
          title: this.$t('请求人'),
          align: 'center',
          dataIndex: 'reqUser_dictText',
        },
        {
          title: this.$t('请求时间'),
          align: 'center',
          dataIndex: 'reqTime',
          // customRender:function (text) {
          //   return !text?"":(text.length>10?text.substr(0,10):text)
          // }
        },
        {
          title: this.$t('最后操作时间'),
          align: 'center',
          dataIndex: 'operTime',
          // customRender:function (text) {
          //   return !text?"":(text.length>10?text.substr(0,10):text)
          // }
        },
        {
          title: this.$t('任务单号'),
          align: 'center',
          dataIndex: 'taskNo',
        },
        {
          title: this.$t('生产批次'),
          align: 'center',
          dataIndex: 'produceBatchNo',
        },
        {
          title: this.$t('生产日期'),
          align: 'center',
          dataIndex: 'imBatchNo',
        },
        {
          title: this.$t('任务状态'),
          align: 'center',
          dataIndex: 'taskStatus_dictText',
        },
        {
          title: this.$t('任务类型'),
          align: 'center',
          dataIndex: 'taskType_dictText',
        },
        // {
        //   title: this.$t('关联单号名称'),
        //   align:"center",
        //   dataIndex: 'linkName'
        // },
        // {
        //   title: this.$t('单位是否转换'),
        //   align:"center",
        //   dataIndex: 'isChange_dictText'
        // },
        // {
        //   title: this.$t('班次时间'),
        //   align:"center",
        //   dataIndex: 'workClassDate',
        //   // customRender:function (text) {
        //   //   return !text?"":(text.length>10?text.substr(0,10):text)
        //   // }
        // },
        // {
        //   title: this.$t('标准工时(分)'),
        //   align:"center",
        //   dataIndex: 'standardHour'
        // },
        // {
        //   title: this.$t('处理时限（分）'),
        //   align:"center",
        //   dataIndex: 'limitHour'
        // },
        // {
        //   title: this.$t('最后审核时间'),
        //   align: 'center',
        //   dataIndex: 'approTime',
        //   // customRender:function (text) {
        //   //   return !text?"":(text.length>10?text.substr(0,10):text)
        //   // }
        // },
        {
          title: this.$t('处理状态'),
          align: 'center',
          dataIndex: 'dealStatus_dictText',
        },
        {
          title: this.$t('是否异常单'),
          align: 'center',
          dataIndex: 'isUnnormal_dictText',
        },
        // {
        //   title: this.$t('附件ID'),
        //   align:"center",
        //   dataIndex: 'fileId'
        // },
        // {
        //   title: this.$t('关联类型'),
        //   align:"center",
        //   dataIndex: 'linkType_dictText'
        // },
        // {
        //   title: this.$t('关联行项目号'),
        //   align:"center",
        //   dataIndex: 'linkLineItemNo'
        // },
        // {
        //   title: this.$t('创建人'),
        //   align:"center",
        //   dataIndex: 'createBy'
        // },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
        },
      ],
      url: {
        // list: "/busi/busiTaskJipei/list",
        list: '/busi/busiTaskIm/list',
        delete: '/busi/busiTaskJipei/delete',
        deleteBatch: '/busi/busiTaskJipei/deleteBatch',
        // exportXlsUrl: "/busi/busiTaskJipei/exportXls",
        exportXlsUrl: '/busi/busiTaskIm/exportXls',
        importExcelUrl: 'busi/busiTaskIm/importExcel',
        pickTaskUrl: '/busi/busiTaskIm/pickTask',
      },
      dictOptions: {},
      superFieldList: [],
      taskIds: '',
      taskType: 'jipei',
      loading:false
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('WMS_TASK_JIPEI')
    
    // 保留原有的图片加载逻辑
    getOperateList('wms/busi/BusiTaskJipeiList').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
    this.loadData()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  methods: {
    // ADD wujunyang 2024-06-19 批量完成集配任务
    async pick() {
      if (this.selectionRows.length < 1) {
        return this.$message.error('请至少选择一条任务！')
      }
      this.loading = true
      for (const item of this.selectionRows) {
        try {
          await postAction('base/pdaPapi/postdata', {
            listType: `${item.taskType}_one`,
            query01: item.linkNo,
            query02: item.stackNo,
          })

          await getAction('base/pdaGapi/getTaskImByStackNo', {
            stackNo: item.stackNo,
            linkNo: item.linkNo,
            taskType: item.taskType,
          })

          await getAction('base/pdaGapi/checkByTarbinNo', {
            binNo: item.tarStorage,
            taskNo: item.taskNo,
          })

          await postAction('base/pdaPapi/postdata', {
            listType: 'jipei_fulfil',
            query02: item.linkNo,
            query03: item.tarStorage,
            query04: 0,
            query05: '0',
            query06: item.stackNo,
            query07: item.taskNo,
          })
        } catch (error) {
          console.error('Error processing item:', error)
        }
      }

      this.searchQuery()
      this.loading = false
    },
    initDictConfig() {},
    pickTask() {
      this.$refs.modalForm1.list()
      this.$refs.modalForm1.title = '人员列表'
      this.$refs.modalForm1.disableSubmit = false
      this.loadData()
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      if (this.queryParam.binGroup) {
        this.queryParam.binGroup = this.queryParam.binGroup + '_nlike'
      }
      this.queryParam.taskType = this.taskType + '_nlike'
      this.queryParam.taskStatus = 'dcl,wwc_nlike'
      var params = this.getQueryParams() //查询条件
      params.taskType = this.taskType
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          this.dataSource = res.result.records || res.result
          this.dataSource = this.dataSource.filter((item) => item.taskNum !== 0)
        // add wujunyang 2024-6-20
          for (const item of this.dataSource) {
            if(item.completeNum>0){
              item.taskStatus_dictText = "进行中"
            }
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
    popupCallback(value, row) {
      this.queryParam = Object.assign(this.queryParam, row)
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
      this.taskIds = selectedRowKeys.join(',')
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'taskNo', text: '任务单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stackNo', text: '载具码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'suplyCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'taskType', text: '任务类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkName', text: '关联单号名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'sourceType', text: '源类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'sourceStorage', text: '当前仓位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'tarType', text: '目标类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'tarStorage', text: '目标仓位', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'taskNum', text: '任务数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'taskUnit', text: '任务单位', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'completeNum', text: '已完成数量', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isChange', text: '单位是否转换', dictCode: 'is_select' })
      fieldList.push({ type: 'string', value: 'workClass', text: '班次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'reqUser', text: '请求人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'reqTime', text: '请求时间' })
      fieldList.push({ type: 'string', value: 'operUser', text: '操作人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'operTime', text: '最后操作时间' })
      fieldList.push({ type: 'BigDecimal', value: 'standardHour', text: '标准工时(分)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'limitHour', text: '处理时限（分）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'priority', text: '任务优先级', dictCode: '' })
      fieldList.push({ type: 'string', value: 'approUser', text: '出库类型', dictCode: '' })
      fieldList.push({ type: 'date', value: 'approTime', text: '最后审核时间' })
      fieldList.push({ type: 'string', value: 'dealStatus', text: '处理状态', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isUnnormal', text: '是否异常单', dictCode: '' })
      fieldList.push({ type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'imBatchNo', text: '生产日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'fileId', text: '附件ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'taskStatus', text: '任务状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkLineItemNo', text: '关联行项目号', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('WMS_TASK_JIPEI')
    
    // 保留原有的图片加载逻辑
    getOperateList('wms/busi/BusiTaskJipeiList').then((res) => {
      this.imgUrl = res
    })
  },
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
.ant-table-row-cell-break-word {
  text-align: center;
}
</style>