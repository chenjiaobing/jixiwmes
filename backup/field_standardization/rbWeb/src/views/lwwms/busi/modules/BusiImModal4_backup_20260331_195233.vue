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
    <div class="table-operator" >
      <a-button type="primary" @click="handlePrint1">{{$t('全部打印')}}</a-button>
      <a-button type="primary" @click="handlePrint">{{$t('打印')}}</a-button>
    </div>
    <print-multi-modal ref="printForm" @ok="modalFormOk" />
    <a-table
        ref="table"
        size="middle"
        bordered
        class="j-table-force-nowrap"
        :columns="columns"
        :rowKey="rowKey"
        :dataSource="dataSource"
        :pagination="ipagination"
        @change="handleTableChange"
        :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
        >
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
import { getAction} from "@/api/manage"
import printMultiModal from './printMultiModal1'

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
      form: this.$form.createForm(this),
      title:this.$t('打印'),
      width:1080,
      visible: false,
      model: {},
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
          dataIndex: 'suplyCode'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'suplyName'
        },
        {
          title: this.$t('产品名称'),
          align: 'center',
          dataIndex: 'goodsName'
        },
       {
          title: this.$t('产品件号'),
          align: 'center',
          dataIndex: 'goodsNo'
        },
        {
          title: this.$t('箱号'),
          align: 'center',
          dataIndex: 'boxNo'
        },
        {
          title: this.$t('箱数量'),
          align: 'center',
          dataIndex: 'boxNum'
        },
        {
          title: this.$t('载具码'),
          align: 'center',
          dataIndex: 'stackNo'
        },
        {
          title: this.$t('数量'),
          align: 'center',
          dataIndex: 'stackNum'
        },
        {
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit'
        },
      ],
      // data: [
      //   {
      //     query01: '待检区',
      //     query02: 'T02',
      //     query03: '20',
      //     query04: '100',
      //     query05: '1',
      //     query06: '备注',
      //     code: '123'
      //   },
      // ],
      listData: [
        {
          goodsNo: '',
          goodsName: '',
          suplyCode: '',
          suplyName: '',
          produceBatchNo:'',
          stackNo: '',
          sourceStorage: '',
          completeNum:'',
        }
      ],
      url: {
        list: '',
      },
      disableMixinCreated: true,
      isAddPoint:false,
      type:'',
      rowKey:''
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMMODAL4')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\modules\BusiImModal4.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },
  methods: {
    list(record,type){
          this.visible = true;
          this.queryParam.id = record.id
          this.type = type
          if(type == 'xh'){
            this.rowKey = 'boxNo'
            this.url.list = '/busi/busiIm/queryBusiImBoxByMainId'
          }else{
            this.rowKey = 'stackNo'
            this.url.list = '/busi/busiIm/queryBusiImBoxByMainId1'
          }

          this.loadData()
          // console.log(record,'我是record')
          // getAction(`/base/webGapi/listtp`,{
          //   linkNo:record.imNo
          // }).then(res =>{
          //   if(res.success){
          //     this.visible = true;
          //     // console.log(res,'我是获取到的数据')
          //     this.listData = res.result.records
          //   }
          // })
        },
        onSelectChange(selectedRowKeys, selectionRows) {
        this.selectedRowKeys = selectedRowKeys;
        this.selectionRows = selectionRows;
        // console.log(this.selectedRowKeys,this.selectionRows,'我是选中的数据1222')
        },
        handlePrint(){
          if(!this.selectionRows || this.selectionRows.length == 0){
            this.$message.warn(this.$t('请至少选择一条数据打印'))
            return
          }
          this.$refs.printForm.show(this.selectionRows,this.type)
        },
        handlePrint1(){
          this.$refs.printForm.show(this.dataSource,this.type)
        },
    close () {
      this.$emit('close');
      this.visible = false;
      this.dataSource = []
      this.onClearSelected()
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
.table-operator{
  padding-left: 900px;
  // margin-left: 1090px;
  // margin-bottom: 20px;
  // color: #fff;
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
