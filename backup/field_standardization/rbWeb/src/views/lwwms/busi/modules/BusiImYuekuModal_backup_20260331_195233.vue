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
            <a-form-item label="采购订单号">
              <a-input placeholder="请输入采购订单号" v-model="queryParam.poNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input placeholder="请输入供应商代码" v-model="queryParam.supplyNo"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
              <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.supplyName"></a-input>
            </a-form-item>
          </a-col>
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
    </div>
    <a-button type="primary"
      icon="download" @click="handleExportXls1('越库订单')">{{$t('导出越库')}}</a-button>
    <a-button type="primary" class="print-button" @click="generateRkOrder" :loading="loading1" >生成</a-button>
    <!-- <print-multi-modal ref="printForm" @ok="modalFormOk" /> -->
    <a-table
        ref="table"
        size="middle"
        bordered
        class="j-table-force-nowrap"
        :columns="columns"
        rowKey="id"
        :data-source="dataSource"
        :pagination="ipagination"
        :expandedRowKeys="expandedRowKeys"
        @expand="handleExpand"
        :loading="loading"
        :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
        @change="handleTableChange">

      <template slot="editSlot" slot-scope="text, record">
            <div style="font-size: 12px;font-style: italic;">
              <input v-model="record.cwqNum"
              alt="" style="max-width:80px;height:25px;" />
            </div>
      </template>
      <template slot="editSlot1" slot-scope="text, record">
            <div style="font-size: 12px;font-style: italic;">
              <input v-model="record.batchNoInput"
              alt="" style="max-width:80px;height:25px;" />
            </div>
      </template>
      <template slot="editSlot2" slot-scope="text, record">
            <div style="font-size: 12px;width:100px;font-style: italic;">
              <j-dict-select-tag type="list" v-model="record.imGoodsType"
               style="width:100px;height:30px;"
               dictCode="im_Goods_Type" placeholder="请选择采购员"/>
            </div>
      </template>
      <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
          <a-button
            v-else
            ghost
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
          >
            <span>{{$t('下载')}}</span>
          </a-button>
        </template>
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
  name: "BusiImYuekuModal",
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
      title:"越库订单",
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
          title: '未清数量',
          align: 'center',
          dataIndex: 'wqNum',
        },
        {
          // title: '确认未清数量',
          title: '本次预约数量',
          align: 'center',
          dataIndex: 'cwqNum',
          scopedSlots: {customRender: 'editSlot'},
        },
        {
          title: '供应商代码',
          align: 'center',
          dataIndex: 'supplyNo'
        },
        {
          title: '供应商名称',
          align: 'center',
          dataIndex: 'supplyName'
        },
        {
          title: '批次',
          align: 'center',
          dataIndex: 'batchNo'
        },
        {
          title: '输入生产批次',
          align: 'center',
          dataIndex: 'batchNoInput',
          scopedSlots: {customRender: 'editSlot1'},
        },
        {
          title: '选择来料类型',
          align: 'center',
          dataIndex: 'imGoodsType',
          scopedSlots: {customRender: 'editSlot2'},
        },
         {
          title: '项目号',
          align: 'center',
          dataIndex: 'poItem'
        },
        {
          title: '订单数量',
          align: 'center',
          dataIndex: 'poNum'
        },
        {
          title: '单位',
          align: 'center',
          dataIndex: 'unit'
        },
        {
          title: '采购员',
          align: 'center',
          dataIndex: 'poCgy'
        },
       {
          title: '采购订单号',
          align: 'center',
          dataIndex: 'poNo'
        },
        {
          title: '采购组',
          align: 'center',
          dataIndex: 'poGroup'
        },
        {
          title: '采购组织',
          align: 'center',
          dataIndex: 'poOrg'
        },
        {
          title: '计划到货时间',
          align: 'center',
          dataIndex: 'planTime'
        },
         {
          title: '状态',
          align: 'center',
          dataIndex: 'status'
        },
        {
          title: '联系人',
          align: 'center',
          dataIndex: 'contacts'
        },
        {
          title: '手机',
          align: 'center',
          dataIndex: 'phoneNum'
        },
        {
          title: '地址',
          align: 'center',
          dataIndex: 'addr'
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
          title: '是否退货',
          align: 'center',
          dataIndex: 'isReturn'
        },
        {
          title: '抬头备注',
          align: 'center',
          dataIndex: 'hremark'
        },
         {
          title: '附件',
          align: 'center',
          dataIndex: 'poFileId',
          scopedSlots: {customRender: 'fileSlot'},
        },
        {
          title: '备注',
          align: 'center',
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
        list: '/base/webGapi/listwq6',
        imlist: '/busi/busiIm/list6',
        exportXlsUrl:'/busi/busiIm/exportXls6'
      },
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMYUEKUMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\modules\BusiImYuekuModal.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },
  methods: {
    handleExportXls1(type){
      if(type == '越库订单'){
        this.url.exportXlsUrl = '/busi/busiIm/exportXls6'
        this.handleExportXls(type)
      }
    },
    handleExpand(expanded, record) {
        this.expandedRowKeys = []
        if (expanded === true) {
          this.expandedRowKeys.push(record.id)
        }
      },
    list(){
          let param = this.getQueryParams()
          getAction(`/base/webGapi/listwq6`,param).then(res =>{
            if(res.success){
              this.visible = true;
              console.log(res,'我是获取到的数据')
              this.dataSource = res.result.records
              this.dataSource.forEach(item => {
                 item.cwqNum = item.wqNum
                //  item.imGoodsType = 'lcj'
            });

            }
          })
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
      this.loading = true;
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records||res.result;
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
        generateRkOrder:debounce(function(){
          if(!this.selectionRows || this.selectionRows.length == 0){
            this.$message.warn('请至少选择一条数据')
            return
          }

          let flag = false
          this.addOrderList = []
          this.selectionRows.forEach(item => {
                if(!item.batchNoInput){
              this.$message.warn('请输入生产批次')
              flag = true
              }
              if(!item.imGoodsType){
              this.$message.warn('请选择来料类型')
              flag = true
              }
              let addList = {
                  id:item.id,
                  query01:item.cwqNum,
                  query02:item.batchNoInput,
                  query03:item.imGoodsType
              }
            this.addOrderList.push(addList)
          });
          if(flag){
            return
          }
          var that = this;
          that.$confirm({
          title:"确认操作",
          content:"是否生成?",
          onOk: function(){
            that.loading1 = true
             postAction(`/base/webPapi/postdata`,{
            list01:that.addOrderList,
            sourceType:'yueku'
            }).then(res =>{
            if(res.success){

              that.loading1 = false
              that.selectedRowKeys = []
              that.visible = false
              that.close()
              that.$message.success(res.message)
            }else{
              that.loading1 = false
              that.$message.error(res.message);
            }
          })
          }
        });
        },1000),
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
