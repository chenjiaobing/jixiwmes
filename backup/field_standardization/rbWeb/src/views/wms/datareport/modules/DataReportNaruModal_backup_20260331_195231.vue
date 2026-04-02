<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="1080"
    :visible="visible"
    :disabled="true"
    :switchFullscreen="true"
    :footer="null"
    @ok="handleOk"
    @cancel="handleCancel">
    <!-- <div class="table-page-search-wrapper" >
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input placeholder="请输入物料件号" v-model="queryParam.goods"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input placeholder="请输入供应商代码" v-model="queryParam.suply"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" icon="search" @click="searchQuery">{{$t('查询')}}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset" style="margin-left: 8px">{{$t('重置')}}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div> -->
    <!-- <a-button type="primary"  icon="download" @click="handleExportXls1('未清采购订单')">{{$t('导出未清')}}</a-button> -->
    <!-- <a-button type="primary" class="print-button" @click="generateRkOrder" :loading="loading1" >生成</a-button> -->
    <!-- <print-multi-modal ref="printForm" @ok="modalFormOk" /> -->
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

        <span slot="query01" slot-scope="text, record">
          <a @click="getBuyOrder(record)">{{record.query01}}</a>
        </span>
    </a-table>
    <DataReportNaruModal1 ref="modalForm2" @ok="modalFormOk" />
  </j-modal>
</template>

<script>


import { validateDuplicateValue } from '@/utils/util'
import JDate from '@/components/jeecg/JDate'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import DataReportNaruModal1 from './DataReportNaruModal1'
import debounce from 'lodash/debounce';
import { getAction,postAction} from "@/api/manage"

export default {
  name: "ReconciledRecordModal",
  components: {
    JDate,
    DataReportNa
      OperateGuidance,1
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
          title: '收货单号',
          align: 'center',
          dataIndex: 'query01',
          scopedSlots: { customRender: 'query01' }
        },
        {
          title: '供应商代码',
          align: 'center',
          dataIndex: 'query02'
        },
        {
          title: '供应商名称',
          align: 'center',
          dataIndex: 'query03',
        },
        {
          title: '物料件号',
          align: 'center',
          dataIndex: 'query04'
        },
        {
          title: '物料名称',
          align: 'center',
          dataIndex: 'query05'
        },
        {
          title: '是否免检',
          align: 'center',
          dataIndex: 'query06'
        },
        //  {
        //   title: '加急状态',
        //   align: 'center',
        //   dataIndex: 'query07'
        // },
        // {
        //   title: '是否越库',
        //   align: 'center',
        //   dataIndex: 'query08'
        // },
        {
          title: '收货数量',
          align: 'center',
          dataIndex: 'query09'
        },
        {
          title: '不良品数量',
          align: 'center',
          dataIndex: 'query10'
        },
       {
          title: '入库类型',
          align: 'center',
          dataIndex: 'query11'
        },
        {
          title: '送检数量',
          align: 'center',
          dataIndex: 'query12'
        },
        {
          title: '送检返库数量',
          align: 'center',
          dataIndex: 'query13'
        },
        {
          title: '良品入库数量',
          align: 'center',
          dataIndex: 'query14'
        },
         {
          title: '不良率',
          align: 'center',
          dataIndex: 'query15'
        },
        {
          title: '异常数',
          align: 'center',
          dataIndex: 'query16'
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
        list: '/base/reportapi/shujuzongbiaolistDesc',
        imlist: '/busi/busiIm/list',
        exportXlsUrl:'/busi/busiIm/exportXls2'
      },
      goodsNo:'',
      supplyNo:'',
      startTime:'',
      endTime:'',
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_DATAREPORT_MODULES_DATAREPORTNARUMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\datareport\modules\DataReportNaruModal.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },
  methods: {
    handleExportXls1(type){
      if(type == '未清采购订单'){
        this.url.exportXlsUrl = '/busi/busiIm/exportXls2'
        this.handleExportXls(type)
      }
    },
    getBuyOrder(record) {

      this.$refs.modalForm2.startTime = this.startTime
      this.$refs.modalForm2.endTime = this.endTime
      this.$refs.modalForm2.list(record)
      this.$refs.modalForm2.title = '纳入详情'
      this.$refs.modalForm2.disableSubmit = false

    },
    handleExpand(expanded, record) {
        this.expandedRowKeys = []
        if (expanded === true) {
          this.expandedRowKeys.push(record.id)
        }
      },
    list(record){
      this.goodsNo = record.query03
      this.supplyNo = record.query01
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
      params.type = 'naruLpDesc'
      params.goods = this.goodsNo
      params.suply = this.supplyNo
      params.startTime = this.startTime
      params.endTime = this.endTime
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
  border: 1px solid color(~`colorPalette("@{primary-color}", 3)`);
  background-color: color(~`colorPalette("@{primary-color}", 1)`);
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
