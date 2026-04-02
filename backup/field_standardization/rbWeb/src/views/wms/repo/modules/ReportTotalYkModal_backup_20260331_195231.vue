<template>
  <j-modal
    :title="title"
    :width="1080"
    :visible="visible"
    :maskClosable="false"
    :disabled="true"
    :switchFullscreen="true"
    :footer="null"
    @ok="handleOk"
    @cancel="handleCancel">
    <a-table
        ref="table"
        size="middle"
        bordered
        class="j-table-force-nowrap"
        :columns="columns"
        rowKey="index"
        :data-source="dataSource"
        :pagination="ipagination"
        :expandedRowKeys="expandedRowKeys"
        @expand="handleExpand"
        :loading="loading"
        :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
        @change="handleTableChange">
    </a-table>
  </j-modal>
</template>

<script>


import { validateDuplicateValue } from '@/utils/util'
import JDate from '@/components/jeecg/JDate'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import debounce from 'lodash/debounce';
import { getAction,postAction} from "@/api/manage"

export default {
  name: "ReconciledRecordModal",
  components: {
    JDate
  },
  mixins: [JeecgListMixin],
  props:{
    mainId:{
      required:false,
      default:''
    }
  },
  data () {
    return {
      form: this.$form.createForm(this),
      title:"纳入详细",
      width:1080,
      visible: false,
      model: {
      },
      batchNoInput:'',
      isAddPoint:false,
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      loading1:false,
      confirmLoading: false,
       columns: [
        {
            title: this.$t('入库单号'),
            align:"center",
            dataIndex: 'taskNo'
          },
          {
            title: this.$t('物料件号'),
            align:"center",
            dataIndex: 'goodsNo'
          },
          {
            title: this.$t('物料名称'),
            align:"center",
            dataIndex: 'goodsName'
          },
          {
            title: this.$t('载具码'),
            align:"center",
            dataIndex: 'stackNo'
          },
          {
            title: this.$t('供应商代码'),
            align:"center",
            dataIndex: 'suplyCode'
          },
          {
            title: this.$t('供应商名称'),
            align:"center",
            dataIndex: 'suplyName'
          },
          {
            title: this.$t('任务类型'),
            align:"center",
            dataIndex: 'taskType_dictText'
          },
          // {
          //   title: this.$t('关联单号名称'),
          //   align:"center",
          //   dataIndex: 'linkName'
          // },
          {
            title: this.$t('源类型'),
            align:"center",
            dataIndex: 'sourceType_dictText'
          },
          {
            title: this.$t('源仓位'),
            align:"center",
            dataIndex: 'sourceStorage'
          },
          {
            title: this.$t('目标类型'),
            align:"center",
            dataIndex: 'tarType_dictText'
          },
          {
            title: this.$t('目标仓位'),
            align:"center",
            dataIndex: 'tarStorage'
          },
          {
            title: this.$t('任务数量'),
            align:"center",
            dataIndex: 'taskNum'
          },
          {
            title: this.$t('任务单位'),
            align:"center",
            dataIndex: 'taskUnit'
          },
          {
            title: this.$t('已完成数量'),
            align:"center",
            dataIndex: 'completeNum'
          },
          {
            title: this.$t('单位是否转换'),
            align:"center",
            dataIndex: 'isChange_dictText'
          },
          {
            title: this.$t('班次'),
            align:"center",
            dataIndex: 'workClass_dictText'
          },
          {
            title: this.$t('请求人'),
            align:"center",
            dataIndex: 'reqUser'
          },
          {
            title: this.$t('请求时间'),
            align:"center",
            dataIndex: 'reqTime',
            // customRender:function (text) {
            //   return !text?"":(text.length>10?text.substr(0,10):text)
            // }
          },
          {
            title: this.$t('操作人'),
            align:"center",
            dataIndex: 'operUser'
          },
          {
            title: this.$t('最后操作时间'),
            align:"center",
            dataIndex: 'operTime',
            // customRender:function (text) {
            //   return !text?"":(text.length>10?text.substr(0,10):text)
            // }
          },
          {
            title: this.$t('标准工时(分)'),
            align:"center",
            dataIndex: 'standardHour'
          },
          {
            title: this.$t('处理时限（分）'),
            align:"center",
            dataIndex: 'limitHour'
          },
          {
            title: this.$t('任务优先级'),
            align:"center",
            dataIndex: 'priority_dictText'
          },
          {
            title: this.$t('审核人'),
            align:"center",
            dataIndex: 'approUser'
          },
          {
            title: this.$t('最后审核时间'),
            align:"center",
            dataIndex: 'approTime',
            // customRender:function (text) {
            //   return !text?"":(text.length>10?text.substr(0,10):text)
            // }
          },
          {
            title: this.$t('处理状态'),
            align:"center",
            dataIndex: 'dealStatus_dictText'
          },
          {
            title: this.$t('是否异常单'),
            align:"center",
            dataIndex: 'isUnnormal_dictText'
          },
          {
            title: this.$t('生产批次'),
            align:"center",
            dataIndex: 'produceBatchNo'
          },
          {
            title: this.$t('生产日期'),
            align:"center",
            dataIndex: 'imBatchNo'
          },
          {
            title: this.$t('附件ID'),
            align:"center",
            dataIndex: 'fileId'
          },
          {
            title: this.$t('任务状态'),
            align:"center",
            dataIndex: 'taskStatus_dictText'
          },
          {
            title: this.$t('预约单号'),
            align:"center",
            dataIndex: 'linkNo'
          },
          // {
          //   title: this.$t('关联类型'),
          //   align:"center",
          //   dataIndex: 'linkType_dictText'
          // },
          {
            title: this.$t('关联行项目号'),
            align:"center",
            dataIndex: 'linkLineItemNo'
          },
          {
            title: this.$t('创建人'),
            align:"center",
            dataIndex: 'createBy_dictText'
          },
          {
            title: this.$t('创建日期'),
            align:"center",
            dataIndex: 'createTime'
          },
          {
            title: this.$t('备注'),
            align:"center",
            dataIndex: 'remark'
          },
      ],
      expandedRowKeys: [],
      addOrderList:[
      ],
      isorter:{
        column: 'createTime,id',
        order: 'desc,desc',
      },
      url: {
        list: '/busi/busiTaskYikuHis/list'
      },
      goodsNo:'',
      suplyCode:'',
      startTime:'',
      endTime:'',
      taskType:''
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_REPO_MODULES_REPORTTOTALYKMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\repo\modules\ReportTotalYkModal.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },
  methods: {
    handleExpand(expanded, record) {
        this.expandedRowKeys = []
        if (expanded === true) {
          this.expandedRowKeys.push(record.id)
        }
      },
    list(record){
      this.goodsNo = record.query03
      this.suplyCode = record.query01
      this.visible = true;
      this.loadData()
    },

    loadData(arg) {
      if(!this.url.list){
        this.$message.error("请设置url.list属性!")
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1;
      }
      var params = this.getQueryParams();//查询条件
      params.goodsNo = this.goodsNo
      params.suplyCode = this.suplyCode
      params.operTime_begin = this.startTime
      params.operTime_end = this.endTime
      if(this.taskType == 'xbtjp'){
        params.sourceType = '1000'
        params.tarType = '700'
      }else if(this.taskType == 'xbtlp'){
        params.sourceType = '1000'
        params.tarType = '500,510,520'
      }else if(this.taskType == 'fztjp'){
        params.sourceType = '900'
        params.tarType = '700'
      }else if(this.taskType == 'fztlp'){
        params.sourceType = '900'
        params.tarType = '500,510,520'
      }else if(this.taskType == 'jptlp'){
        params.sourceType = '700'
        params.tarType = '500,510,520'
      }else if(this.taskType == 'cbtlp'){
        params.sourceType = '600'
        params.tarType = '500,510,520'
      }
      this.loading = true;
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records||res.result;
          this.dataSource.forEach(item => {
              item.cwqNum = item.wqNum
            //  item.imGoodsType = 'lcj'
        });
          if(res.result.total)
          {
            this.ipagination.total = res.result.total;
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource.forEach(item => {
                 item.cwqNum = item.wqNum
            });
        }
        if(res.code===510){
          this.$message.warning(res.message)
        }
        this.loading = false;
      })
    },
        onSelectChange(selectedRowKeys, selectionRows) {
        this.selectedRowKeys = selectedRowKeys;
        this.selectionRows = selectionRows;
        // console.log(this.selectionRows,'我是采购单选择的数据')
        },
        // generateRkOrder:debounce(function(){
        //   if(!this.selectionRows || this.selectionRows.length == 0){
        //     this.$message.warn('请至少选择一条数据')
        //     return
        //   }

        //   let flag = false
        //   this.addOrderList = []
        //   this.selectionRows.forEach(item => {
        //         if(!item.batchNoInput){
        //       this.$message.warn('请输入生产批次')
        //       flag = true
        //       }
        //       if(!item.imGoodsType){
        //       this.$message.warn('请选择来料类型')
        //       flag = true
        //       }
        //       let addList = {
        //           id:item.id,
        //           query01:item.cwqNum,
        //           query02:item.batchNoInput,
        //           query03:item.imGoodsType
        //       }
        //     this.addOrderList.push(addList)
        //   });
        //   if(flag){
        //     return
        //   }
        //   var that = this;
        //   that.$confirm({
        //   title:"确认操作",
        //   content:"是否生成?",
        //   onOk: function(){
        //     that.loading1 = true
        //      postAction(`/base/webPapi/postdata`,{
        //     list01:that.addOrderList,
        //     sourceType:'caigou'
        //     }).then(res =>{
        //     if(res.success){

        //       that.loading1 = false
        //       that.selectedRowKeys = []
        //       that.visible = false
        //       that.close()
        //       that.$message.success(res.message)
        //     }else{
        //       that.loading1 = false
        //       that.$message.error(res.message);
        //     }
        //   })
        //   }
        // });
        // },1000),
      handleTableChange(pagination, filters, sorter) {
      //分页、排序、筛选变化时触发
      //TODO 筛选
      if (Object.keys(sorter).length > 0) {
        this.isorter.column = sorter.field;
        this.isorter.order = "ascend" == sorter.order ? "asc" : "desc"
      }
      this.ipagination = pagination;
      this.loadData();
      this.selectedRowKeys = []
      this.selectionRows = [];
    },
    close () {
      this.$emit('close');
      this.visible = false;
      this.selectedRowKeys = []
      this.selectionRows = [];
    },
    handleCancel () {
      this.close()
    },
    handleOk () {
      this.close()
    },
  }
}
</script>
<style  lang="less" scoped>
.print-button{
  margin-left: 1090px;
  margin-bottom: 20px;
  color: #fff;
}
.ant-card1{
  padding: 0;
}
.ant-alert1{
  color: rgba(0, 0, 0, 0.65);
  border-radius: 4px;
  width:1150px;
  padding: 4px 15px 4px 37px;
}
.ant-alert-info1 {
  border: 1px solid #5da7ff;
  background-color: #e6f7ff;
}
::v-deep {
  .ant-card-body {
  //  background-color: red;
   padding: 20px 0;
  }
}
.print-ul {
        display: none;
	    width: 100%;
	    list-style: none;
	    border: 1px solid #e8e8e8;
    }
</style>
