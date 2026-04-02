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
    <div class="table-page-search-wrapper" >
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supplyNo"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.supplyName"></a-input>
              </a-form-item>
            </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.goodsNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="采购订单号">
              <a-input :placeholder="$t('请输入采购订单号')" v-model="queryParam.poNo"></a-input>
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
      icon="download" @click="handleExportXls1('未清采购订单')">{{$t('导出未清')}}</a-button>
    <a-button type="primary" class="print-button" @click="generateRkOrder" :loading="loading1" >{{$t('生成')}}</a-button>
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
      title:"采购订单",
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
          align: 'center',
          dataIndex: 'goodsNo'
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName'
        },
        {
          title: this.$t('未清数量'),
          align: 'center',
          dataIndex: 'wqNum',
        },
        {
          // title: this.$t('确认未清数量'),
          title: this.$t('本次预约数量'),
          align: 'center',
          dataIndex: 'cwqNum',
          scopedSlots: {customRender: 'editSlot'},
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplyNo'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplyName'
        },
        {
          title: this.$t('批次'),
          align: 'center',
          dataIndex: 'batchNo'
        },
        {
          title: this.$t('输入生产批次'),
          align: 'center',
          dataIndex: 'batchNoInput',
          scopedSlots: {customRender: 'editSlot1'},
        },
        {
          title: this.$t('选择来料类型'),
          align: 'center',
          dataIndex: 'imGoodsType',
          scopedSlots: {customRender: 'editSlot2'},
        },
         {
          title: this.$t('项目号'),
          align: 'center',
          dataIndex: 'poItem'
        },
        {
          title: this.$t('订单数量'),
          align: 'center',
          dataIndex: 'poNum'
        },
        {
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit'
        },
        {
          title: this.$t('采购员'),
          align: 'center',
          dataIndex: 'poCgy'
        },
       {
          title: this.$t('采购订单号'),
          align: 'center',
          dataIndex: 'poNo'
        },
        {
          title: this.$t('采购组'),
          align: 'center',
          dataIndex: 'poGroup'
        },
        {
          title: this.$t('采购组织'),
          align: 'center',
          dataIndex: 'poOrg'
        },
        {
          title: this.$t('计划到货时间'),
          align: 'center',
          dataIndex: 'planTime'
        },
         {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status'
        },
        {
          title: this.$t('联系人'),
          align: 'center',
          dataIndex: 'contacts'
        },
        {
          title: this.$t('手机'),
          align: 'center',
          dataIndex: 'phoneNum'
        },
        {
          title: this.$t('地址'),
          align: 'center',
          dataIndex: 'addr'
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          dataIndex: 'createBy_dictText'
        },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime'
        },
        {
          title: this.$t('是否退货'),
          align: 'center',
          dataIndex: 'isReturn'
        },
        {
          title: this.$t('抬头备注'),
          align: 'center',
          dataIndex: 'hremark'
        },
         {
          title: this.$t('附件'),
          align: 'center',
          dataIndex: 'poFileId',
          scopedSlots: {customRender: 'fileSlot'},
        },
        {
          title: this.$t('备注'),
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
        list: '/base/webGapi/listwq',
        imlist: '/busi/busiIm/list',
        exportXlsUrl:'/busi/busiIm/exportXls2'
      },
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMPOMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiImPoModal.vue').then((res) => {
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
    handleExpand(expanded, record) {
        this.expandedRowKeys = []
        if (expanded === true) {
          this.expandedRowKeys.push(record.id)
        }
      },
    list(){
          let param = this.getQueryParams()
          getAction(`/base/webGapi/listwq`,param).then(res =>{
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

          // 添加审批状态校验
          let unapprovedOrders = this.selectionRows.filter(item => {
            // 只有审批状态为'2'(已通过)的订单才允许导入
            return item.approval_status !== '2' && item.status !== '已完成'
          })
          
          if (unapprovedOrders.length > 0) {
            this.$message.warn('选择的订单中有 ' + unapprovedOrders.length + ' 条未通过审批，无法生成入库预约。请先完成审批流程！')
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
            sourceType:'caigou'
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
  position:absolute;
  right: 5%;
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
