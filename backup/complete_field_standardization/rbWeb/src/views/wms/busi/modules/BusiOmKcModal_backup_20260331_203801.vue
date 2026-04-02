<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="1080"
    :visible="visible"
    :disabled="true"
    :switchFullscreen="true"
    :confirm-loading="confirmLoading"
    @ok="handleOk"
    @cancel="handleCancel">
    <div class="table-page-search-wrapper" >
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('生产批次')">
              <a-input :placeholder="$t('请输入生产批次')" v-model="queryParam.imBatchNo"></a-input>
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
    <!-- <a-button type="primary" class="print-button" @click="generateJgInfo">{{$t('生成')}}</a-button> -->
    <!-- <print-multi-modal ref="printForm" @ok="modalFormOk" /> -->
    <a-table
        ref="table"
        size="middle"
        bordered
        class="j-table-force-nowrap"
        :columns="columns"
        rowKey="imBatchNo"
        :data-source="dataSource"
        :pagination="ipagination"
        @change="handleTableChange"
        :rowSelection="{selectedRowKeys, onChange: onSelectChange}">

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

import { httpAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import pick from 'lodash.pick'
import { validateDuplicateValue } from '@/utils/util'
import JDate from '@/components/jeecg/JDate'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction,postAction} from "@/api/manage"
import printMultiModal from './printMultiModal'

export default {
  name: "ReconciledRecordModal",
  components: {
    JDate,
    printMul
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
      /* 分页参数 */
      ipagination:{
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + "-" + range[1] + this.$t(' 共') + total + this.$t('条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0
      },
      disableMixinCreated:true,
      supplierCode:'',
      materialCode:'',
      form: this.$form.createForm(this),
      title:"库存信息",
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
          title: this.$t('库存数量'),
          align: 'center',
          dataIndex: 'stockNum'
        },
         {
          title: this.$t('生产日期'),
          align: 'center',
          dataIndex: 'imBatchNo'
        },
        {
          title: this.$t('仓库代码'),
          align: 'center',
          dataIndex: 'whNo'
        },
      ],
      planId:'',
      url: {
        list: '/busi/busiStock/getStockTotal',
      },
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIOMKCMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiOmKcModal.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },
  methods: {
    list(){
      this.visible = true;
      this.queryParam.materialCode = this.materialCode
      this.queryParam.supplierCode = this.supplierCode
      this.loadData();
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys;
      this.selectionRows = selectionRows;
      console.log(this.selectionRows,'我是数据12444')
    },
    generateJgInfo(){
        if(!this.selectedRowKeys || this.selectedRowKeys.length == 0){
        this.$message.warn('请至少选择一条数据')
        return
        }

        this.confirmLoading = true
        let imBatchNo = this.selectedRowKeys.join(',')
        getAction(`/busi/busiDayPlan/generateOmByPc`,{
          id: this.planId,
          imBatchNo: imBatchNo
        }).then(res =>{
          if(res.success){
            this.$message.success(res.message)
            this.close()
            this.confirmLoading = false
          }else{
            this.$message.success(res.message)
            this.confirmLoading = false
          }
        })

    },
    close () {
      this.selectedRowKeys = [];
      this.selectionRows = [];
      this.$emit('close');
      this.visible = false;
    },
    handleCancel () {
      this.close()
    },
    handleOk () {
      this.generateJgInfo()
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
