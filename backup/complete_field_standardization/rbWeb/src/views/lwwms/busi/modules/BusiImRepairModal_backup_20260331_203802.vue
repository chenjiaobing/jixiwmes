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
            <a-form-item :label="$t('出库单号')">
              <a-input :placeholder="$t('请输入出库单号')" v-model="queryParam.poNo"></a-input>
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
    <a-button type="primary" class="print-button" @click="generateRkOrder" >{{$t('生成')}}</a-button>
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


import JDate from '@/components/jeecg/JDate'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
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
      title:"返修出库",
      width:1080,
      visible: false,
      model: {},
      isAddPoint:false,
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
          title: this.$t('未清数量'),
          align: 'center',
          dataIndex: 'wqNum',
        },
        {
          title: this.$t('确认返回数量'),
          align: 'center',
          dataIndex: 'cwqNum',
          scopedSlots: {customRender: 'editSlot'},
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplierCode'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplierName'
        },
        {
          title: this.$t('出库单号'),
          align: 'center',
          dataIndex: 'omNo'
        },
        {
          title: this.$t('波次编号'),
          align: 'center',
          dataIndex: 'bcNo'
        },
        //  {
        //   title: this.$t('箱号'),
        //   align: 'center',
        //   dataIndex: 'boxNo'
        // },
        // {
        //   title: this.$t('箱数'),
        //   align: 'center',
        //   dataIndex: 'boxNum'
        // },
        // {
        //   title: this.$t('取消数量'),
        //   align: 'center',
        //   dataIndex: 'clearNum'
        // },
        // {
        //   title: this.$t('完成数量'),
        //   align: 'center',
        //   dataIndex: 'completeNum'
        // },
        {
          title: this.$t('仓库代码'),
          align: 'center',
          dataIndex: 'whNo',
        },
      //  {
      //     title: this.$t('创建人'),
      //     align: 'center',
      //     dataIndex: 'createBy'
      //   },
      //   {
      //     title: this.$t('创建日期'),
      //     align: 'center',
      //     dataIndex: 'createTime'
      //   },
        // {
        //   title: this.$t('是否逆向'),
        //   align: 'center',
        //   dataIndex: 'isReverse'
        // },
        {
          title: this.$t('行项目号'),
          align: 'center',
          dataIndex: 'lineItemNo'
        },
        {
          title: this.$t('计划行项目'),
          align: 'center',
          dataIndex: 'planId'
        },
        {
          title: this.$t('计划编号'),
          align: 'center',
          dataIndex: 'planNo'
        },
        {
          title: this.$t('计划数量'),
          align: 'center',
          dataIndex: 'planNum'
        },
        // {
        //   title: this.$t('规格'),
        //   align: 'center',
        //   dataIndex: 'specs'
        // },
        // {
        //   title: this.$t('状态'),
        //   align: 'center',
        //   dataIndex: 'status'
        // },
        {
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit'
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        },
      ],
      expandedRowKeys: [],
      addOrderList:[],
      isorter:{
        column: 'createTime,id',
        order: 'desc,desc',
      },
      url: {
        list: '/base/webGapi/listfxwq',
      },
      type:''
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMREPAIRMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\modules\BusiImRepairModal.vue').then((res) => {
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
    list(query){
      this.queryParam.omType = query
          getAction(`/base/webGapi/listfxwq`,this.queryParam).then(res =>{
            if(res.success){
              this.visible = true;
              this.dataSource = res.result.records
              this.dataSource.forEach(item => {
                 item.cwqNum = item.wqNum
            });

            }
          })
        },
        onSelectChange(selectedRowKeys, selectionRows) {
        this.selectedRowKeys = selectedRowKeys;
        this.selectionRows = selectionRows;
        },
        generateRkOrder(){
            if(!this.selectionRows || this.selectionRows.length == 0){
            this.$message.warn(this.$t('请至少选择一条数据'))
            return
          }else{
            this.addOrderList = []
              this.selectionRows.forEach(item => {
                 let addList = {
                     id:item.id,
                     query01:item.cwqNum
                 }
                 this.addOrderList.push(addList)
            });
            // console.log(this.addOrderList,'我是id和数量')
          }
          var that = this;
          that.$confirm({
          title:"确认操作",
          content:"是否生成?",
          onOk: function(){
             postAction(`/base/webPapi/postdata`,{
            list01:that.addOrderList,
            sourceType:that.type
            }).then(res =>{
            if(res.success){
              that.selectedRowKeys = []
              that.visible = false
              that.close()
              that.$message.success(res.message)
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
      this.visible = false;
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
  top: 90px;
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
