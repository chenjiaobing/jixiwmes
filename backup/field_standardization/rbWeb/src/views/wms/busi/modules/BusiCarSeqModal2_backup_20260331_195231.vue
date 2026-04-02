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
    <div class="table-page-search-wrapper" >
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input placeholder="请输入物料件号" v-model="queryParam.goodsNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" icon="search" @click="searchQuery">{{$t('查询')}}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset" style="margin-left: 8px">{{$t('重置')}}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
      <a-table
        ref="table"
        size="middle"
        :scroll="{x:true}"
        bordered
        rowKey="index"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :expandedRowKeys="expandedRowKeys"
        @expand="handleExpand"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange">
      <template slot="editSlot" slot-scope="text, record">
            <div style="font-size: 12px;font-style: italic;">
              <input v-model="record.cwqplanNum"
              alt="" style="max-width:80px;height:25px;" />
            </div>
      </template>
    </a-table>
  </j-modal>
</template>

<script>

import { validateDuplicateValue } from '@/utils/util'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction,postAction} from "@/api/manage"

export default {
  name: "BusiCarSeqModal2",
  // components: {
  //   JDate,
  // },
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
      title:"月台详情",
      width:800,
      visible: false,
      model: {},
      isAddPoint:false,
      pdTypee:'',
      status:0,
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      confirmLoading: false,
       columns: [
         {
          title: '物料件号',
          align: 'center',
          dataIndex: 'goodsNo'
        },
        {
          title: '物料名称',
          align: 'center',
          dataIndex: 'goodsName'
        },
        {
          title: '供应商代码',
          align: 'center',
          dataIndex: 'suplyCode'
        },
        {
          title: '供应商名称',
          align: 'center',
          dataIndex: 'suplyName'
        },
         {
          title: '创建人',
          align: 'center',
          dataIndex: 'createBy_dictText'
        },
        {
          title: '创建日期',
          align: 'center',
          dataIndex: 'createTime'
        },
        {
          title: '入库单号',
          align: 'center',
          dataIndex: 'imNo'
        },
        {
          title: '生产日期',
          align: 'center',
          dataIndex: 'imBatchNo'
        },
         {
          title: '生产批次',
          align: 'center',
          dataIndex: 'produceBatchNo'
        },
        {
          title: '库位编码',
          align: 'center',
          dataIndex: 'storageCode'
        },
        {
          title: '库位编码',
          align: 'center',
          dataIndex: 'storageType'
        },
         {
          title: '载具码',
          align: 'center',
          dataIndex: 'stackNo'
        },
        {
          title: '存储类型名称',
          align: 'center',
          dataIndex: 'storTypeName'
        },
         {
          title: '存储类型代码',
          align: 'center',
          dataIndex: 'storTypeNo'
        },
         {
          title: '库存数量',
          align: 'center',
          dataIndex: 'stockNum'
        },
        {
          title: '可用类型',
          align: 'center',
          dataIndex: 'useType'
        },
        {
          title: '可用数量',
          align: 'center',
          dataIndex: 'useableNum'
        },
        {
          title: '单位',
          align: 'center',
          dataIndex: 'unit'
        },
        {
          title: '是否虚拟件',
          align: 'center',
          dataIndex: 'isXuni'
        },
        {
          title: '冻结状态',
          align: 'center',
          dataIndex: 'freezeStatus'
        },
      ],
      expandedRowKeys: [],
      dictOptions:{},
      url: {
        list: '/base/webGapi/listkc',
      },
      /* 排序参数 */
      isorter:{
        column: 'createTime,id',
        order: 'desc,desc',
      },
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSICARSEQMODAL2')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiCarSeqModal2.vue').then((res) => {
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
    list(){
      this.loadData();
      this.visible = true;
        },
        onSelectChange(selectedRowKeys, selectionRows) {
        this.selectedRowKeys = selectedRowKeys;
        this.selectionRows = selectionRows;
        // console.log(this.selectedRowKeys,this.selectionRows,'我是数据')
        },
        chooseMingPan(id,type){
          this.status = id
          this.generateJgInfo(type)
        },
        chooseAnPan(id,type){
          this.status = id
          this.generateJgInfo(type)
        },
        generateJgInfo(type){
          console.log(type,'777888')
            if(!this.selectionRows || this.selectionRows.length == 0){
            this.$message.warn('请至少选择一条数据')
            return
          }
          var that = this;
          that.$confirm({
          title:"确认操作",
          content:"是否生成?",
          onOk: function(){
            postAction(`/base/webPapi/postpddata`,{
            list01:that.selectionRows,
            pdType:type
          }).then(res =>{
            if(res.success){
              that.selectedRowKeys = []
              that.selectionRows = [];
              that.status = 0
              that.visible = false
              return that.$message.success('生成成功了')
            }else{
              that.$message.error(res.message)
            }
          })
          }
        });

        },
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
      this.selectedRowKeys = []
      this.loadData(1)
      this.visible = false;
      this.queryParam = {}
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
.pandian-btn{
  margin-left: 300px;
  button{
    margin-left: 100px;
  }
}
.orange{
  background-color:orange;
}
.blue{
  background-color: rgb(24, 144, 255);
}
</style>
