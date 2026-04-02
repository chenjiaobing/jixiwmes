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
            title: this.$t('计划数量'),
            align:"center",
            dataIndex: 'planNum'
          },
          {
            title: this.$t('取消数量'),
            align:"center",
            dataIndex: 'clearNum'
          },
          {
            title: this.$t('物料单位'),
            align:"center",
            dataIndex: 'unit'
          },
          {
            title: this.$t('备注'),
            align:"center",
            dataIndex: 'remark'
          },
          {
            title: this.$t('波次编号'),
            align:"center",
            dataIndex: 'bcNo'
          },
          {
            title: this.$t('来料类型'),
            align:"center",
            dataIndex: 'imGoodsType'
          },
          {
            title: this.$t('送检数量'),
            align:"center",
            dataIndex: 'songjianNum'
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
        list: '/busi/busiOm/getOmInfoJoinOmList'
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_REPO_MODULES_REPORTTOTALOMMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\repo\modules\ReportTotalOmModal.vue').then((res) => {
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
      params.attr4 = this.startTime
      params.attr5 = this.endTime
      if(this.taskType == 'xtdh'){
        params.attr1 = "'总装','焊装','涂装'"
        params.attr2 = "'5'"
      }else if(this.taskType == 'fzdh'){
        params.attr1 = "'分装'"
        params.attr2 = "'5'"
      }else if(this.taskType == 'jpdh'){
        params.attr1 = "'集配'"
        params.attr2 = "'5'"
      }else if(this.taskType == 'cbdh'){
        params.attr1 = "'拆包'"
        params.attr2 = "'5'"
      }else if(this.taskType == 'zzll'){
        params.attr1 = "'总装'"
        params.attr2 = "'5'"
      }else if(this.taskType == 'tzll'){
        params.attr1 = "'涂装'"
        params.attr2 = "'5'"
      }else if(this.taskType == 'hzll'){
        params.attr1 = "'焊装'"
        params.attr2 = "'5'"
      }else if(this.taskType == 'zcwlll'){
        params.attr1 = "'整车物流'"
        params.attr2 = "'5'"
      }else if(this.taskType == 'bjll'){
        params.attr1 = "'备件'"
        params.attr2 = "'5'"
      }else if(this.taskType == 'fxll'){
        params.attr1 = "'返修'"
        params.attr2 = "'5'"
      }else if(this.taskType == '3cll'){
        params.attr1 = "'3c'"
        params.attr2 = "'5'"
      }else if(this.taskType == 'gyslpth'){
        params.attr3 = "'供应商'"  // 物料来源
        params.attr2 = "'9'"
      }else if(this.taskType == 'lftsf'){
        params.attr3 = "'第三方'"  // 物料来源
        params.attr2 = "'blpthck'"
      }else if(this.taskType == 'lftgys'){
        params.attr3 = "'供应商'"  // 物料来源
        params.attr2 = "'blpthck'"
      }else if(this.taskType == 'lpfxgys'){
        params.attr3 = "'供应商'"  // 物料来源
        params.attr2 = "'2'"
      }else if(this.taskType == 'blpfxgys'){
        params.attr3 = "'供应商'"  // 物料来源
        params.attr2 = "'4'"
      }else if(this.taskType == 'lpfxzjc'){
        params.attr3 = "'主机厂'"  // 物料来源
        params.attr2 = "'2'"
      }else if(this.taskType == 'blpfxzjc'){
        params.attr3 = "'主机厂'"  // 物料来源
        params.attr2 = "'4'"
      }else if(this.taskType == 'wwfzck'){
        params.attr3 = "'主机厂'"  // 物料来源
        params.attr2 = "'wwfzck'"
      }else if(this.taskType == 'dzjth'){
        params.attr2 = "'dzjth'"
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
  border: 1px solid #1890ff;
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
