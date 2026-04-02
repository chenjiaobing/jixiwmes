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
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.materialCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('入库单号')">
              <a-input :placeholder="$t('请输入入库单号')" v-model="queryParam.imNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supplierCode"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓库代码')">
              <a-input :placeholder="$t('请输入仓库代码')" v-model="queryParam.whNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('库位编码')">
              <a-input :placeholder="$t('请输入库位编码')" v-model="queryParam.storageCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('存储类型编码')">
              <a-input :placeholder="$t('请输入存储类型编码')" v-model="queryParam.storTypeNo"></a-input>
            </a-form-item>
          </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" icon="search" @click="searchQuery">{{$t('查询')}}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset" style="margin-left: 8px">{{$t('重置')}}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- <a-button type="primary" class="print-button" @click="generateJgInfo">生成</a-button> -->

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
              <input v-model="record.remark"
              alt="" style="max-width:80px;height:25px;" />
            </div>
      </template>
    </a-table>
    <a-row class="pandian-btn">
      <!-- <a-button type="primary" @click="chooseMingPan(1,'mingpan')"  :class="status == 1 ? 'orange' : 'blue'">{{$t('明盘任务')}}</a-button> -->
      <!-- <a-button type="primary" @click="chooseAnPan(2,'anpan')" :class="status == 2 ? 'orange' : 'blue'">{{$t('暗盘任务')}}</a-button> -->
      <a-button type="primary" @click="createTask">{{$t('生成移库任务')}}</a-button>
    </a-row>
  </j-modal>
</template>

<script>

import pick from 'lodash.pick'
import { validateDuplicateValue } from '@/utils/util'
import JDate from '@/components/jeecg/JDate'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction,postAction} from "@/api/manage"

export default {
  name: "ReconciledRecordModal",
  components: {
    JDate,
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
      title:this.$t('库存表'),
      width:1080,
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
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'materialCode'
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'materialName'
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplierCode'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplierName',
        },
         {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
          scopedSlots: {customRender: 'editSlot'},

        },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime'
        },
        {
          title: this.$t('入库单号'),
          align: 'center',
          dataIndex: 'imNo'
        },
        {
          title: this.$t('生产日期'),
          align: 'center',
          dataIndex: 'imBatchNo'
        },
         {
          title: this.$t('生产批次'),
          align: 'center',
          dataIndex: 'produceBatchNo'
        },
        {
          title: this.$t('仓库代码'),
          align: 'center',
          dataIndex: 'whNo'
        },
        {
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'storageCode'
        },
        {
          title: this.$t('库存类型'),
          align: 'center',
          dataIndex: 'storageType'
        },
         {
          title: this.$t('载具码'),
          align: 'center',
          dataIndex: 'stackNo'
        },
        {
          title: this.$t('存储类型编码'),
          align: 'center',
          dataIndex: 'storTypeNo'
        },
        {
          title: this.$t('存储类型名称'),
          align: 'center',
          dataIndex: 'storTypeName'
        },
         {
          title: this.$t('库存数量'),
          align: 'center',
          dataIndex: 'stockNum'
        },
        {
          title: this.$t('可用类型'),
          align: 'center',
          dataIndex: 'useType'
        },
        {
          title: this.$t('可用数量'),
          align: 'center',
          dataIndex: 'useableNum'
        },
        {
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit'
        },
        {
          title: this.$t('是否虚拟件'),
          align: 'center',
          dataIndex: 'isXuni'
        },
        {
          title: this.$t('每个任务库存的唯一编号'),
          align: 'center',
          dataIndex: 'uniqueNo'
        },
        {
          title: this.$t('冻结状态'),
          align: 'center',
          dataIndex: 'freezeStatus'
        },
      ],
      expandedRowKeys: [],
      dictOptions:{},
      url: {
        list: '/busi/busiStock/getViewPage',
        createOption: '/busi/busiTaskYiku/addYikuTask'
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIYIKUMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiYikuModal.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },

  methods: {
    createTask(){
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn('请至少选择一条数据')
        return
      }
      var that = this;
      that.$confirm({
        title:"确认操作",
        content:"是否生成移库任务？",
        onOk:function(){
          for (let i = 0; i < that.selectionRows.length; i++) {
            postAction(that.url.createOption,that.selectionRows[i]).then((res)=>{
              // that.$message.info(res.message)
              if (i == that.selectionRows.length-1) {
                that.$message.info(res.message)
                that.visible = false
                that.close()
              }
            })

          }
        }
      })
    },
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
              that.close()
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
  display: flex;
  justify-content: center;
  // align-items: center;
  // margin-left: 300px;
  button{
    // margin-left: 100px;
  }
}
.orange{
  background-color:orange;
}
.blue{
  background-color: rgb(24, 144, 255);
}
</style>
