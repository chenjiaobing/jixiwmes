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
    </div>
     <a-button type="primary"  icon="download" @click="handleExportXls1('未清采购订单')">{{$t('导出未清')}}</a-button>
     <a-button type="primary" class="print-button" @click="generateRkOrder" :loading="loading1" >生成</a-button>
     <print-multi-modal ref="printForm" @ok="modalFormOk" />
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
        :rowClassName="tableRowClass"
        @expand="handleExpand"
        :loading="loading"
        :customRow="clickThenSelect"
        :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
        @change="handleTableChange">
    </a-table>
    <busi-unnormal-modal ref="modalForm" @ok="modalFormOk"/>
  </j-modal>
</template>

<script>


import { validateDuplicateValue } from '@/utils/util'
import JDate from '@/components/jeecg/JDate'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BusiUnnormalModal from '../../busi/modules/BusiUnnormalModal'
import debounce from 'lodash/debounce';
import { getAction,postAction} from "@/api/manage"

export default {
  name: "ReconciledRecordModal",
  components: {
    JDate,
    BusiUnnorm
      OperateGuidance,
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
            title: this.$t('出库单号'),
            align:"center",
            dataIndex: 'omNo'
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
            title: this.$t('物料类型'),
            align:"center",
            dataIndex: 'imGoodsType_dictText'
          },
          {
            title: this.$t('出库数量'),
            align:"center",
            dataIndex: 'planNum'
          },
          {
            title: this.$t('linkNo'),
            align:"center",
            dataIndex: '入库单号'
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
        list: '/busi/busiOm/queryBusiOmInfo',
        getUnnormal: '/busi/busiUnnormal/queryByLinkNoLineItemNo',
        exportXlsUrl:'/busi/busiIm/exportXls2'
      },
      goodsNo:'',
      supplyNo:'',
      startTime:'',
      endTime:'',
      attr1:'',
      attr2:'',
      item:{}
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_REPO_MODULES_REPORTJIHUAMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\repo\modules\ReportJihuaModal.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },
  methods: {
      tableRowClass(record){
            if(record.isUnnormal === 1){
              return "rowClass1";
            }
       return ''
     },
      clickThenSelect(record) {
        return {
          on: {
            click: () => {
              this.onSelectChange(record.id.split(","), [record]);
              if(record.isUnnormal === 1){
                this.getUnnormal(record)
              }
            }
          }
        }
      },
    getUnnormal(record){
      getAction(this.url.getUnnormal, {
        linkNo:record.linkNo,
        lineItemNo:record.lineItemNo,
      }).then((res) => {
        if (res.success) {
          this.handleDetail(res.result)
        }else{
          this.$message.warning(res.message)
        }
      })
    },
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
    list(record){
      this.goodsNo = record.query04
      this.supplyNo = record.query03
      this.attr1 = record.query15
      this.attr2 = record.query22
      this.visible = true;
      this.item = record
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
      params.suplyCode = this.supplyNo
      params.attr1 = this.attr1
      params.attr2 = this.attr2
      params.attr3 = this.item.query21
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
    ::v-deep.rowClass1{
      color : red
    }
</style>
