<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="1080"
    :visible="visible"
    :disabled="true"
    :switchFullscreen="true"
    @ok="handleOk"
    :footer="null"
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
            <a-form-item :label="$t('加工编号')">
              <a-input :placeholder="$t('请输入加工编号')" v-model="queryParam.workNo"></a-input>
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
    <a-button type="primary" class="print-button" @click="generateJgInfo">{{$t('生成')}}</a-button>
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
        @change="handleTableChange"
        :rowSelection="{selectedRowKeys, onChange: onSelectChange}">

      <template slot="editSlot" slot-scope="text, record">
            <div style="font-size: 12px;font-style: italic;">
              <input v-model="record.cwqplanNum"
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
      form: this.$form.createForm(this),
      title:"加工信息",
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
      /* 分页参数 */
      ipagination:{
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + "-" + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0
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
          title: this.$t('未清加工用料数量'),
          align: 'center',
          dataIndex: 'wqplanNum',
        },
        {
          title: this.$t('确认未清加工用料数量'),
          align: 'center',
          dataIndex: 'cwqplanNum',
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
          title: this.$t('加工编号'),
          align: 'center',
          dataIndex: 'workNo'
        },
        {
          title: this.$t('加工类型'),
          align: 'center',
          dataIndex: 'workType'
        },
         {
          title: this.$t('计划编号'),
          align: 'center',
          dataIndex: 'planNo'
        },
        {
          title: this.$t('计划生产时间'),
          align: 'center',
          dataIndex: 'planTime'
        },
        {
          title: this.$t('生产线'),
          align: 'center',
          dataIndex: 'workLine'
        },
         {
          title: this.$t('加工车间'),
          align: 'center',
          dataIndex: 'workFarm'
        },
        {
          title: this.$t('班次'),
          align: 'center',
          dataIndex: 'workClass'
        },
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
          title: this.$t('仓库代码'),
          align: 'center',
          dataIndex: 'whNo'
        },
        {
          title: this.$t('成品加工数量'),
          align: 'center',
          dataIndex: 'hplanNum'
        },
        {
          title: this.$t('成品单位'),
          align: 'center',
          dataIndex: 'hunit'
        },
       {
          title: this.$t('完成数量'),
          align: 'center',
          dataIndex: 'conpleteNum'
        },
        {
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit'
        },
        {
          title: this.$t('加工完成时间'),
          align: 'center',
          dataIndex: 'endTime'
        },
        {
          title: this.$t('关联单号'),
          align: 'center',
          dataIndex: 'linkNo'
        },
        {
          title: this.$t('关联类型'),
          align: 'center',
          dataIndex: 'linkType'
        },
         {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status'
        },
        {
          title: this.$t('优先级'),
          align: 'center',
          dataIndex: 'priority'
        },
        {
          title: this.$t('是否逆向'),
          align: 'center',
          dataIndex: 'isReverse'
        },
        {
          title: this.$t('是否副产品'),
          align: 'center',
          dataIndex: 'isFcp'
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        },
      ],
      JGWqList:[],
      url: {
        list: '/base/webGapi/listwqjgfl',
      },
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIOMCKMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\modules\BusiOmCkModal.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },
  methods: {
    list(){
         console.log('我在这里')
          this.visible = true;
          // getAction(`/base/webGapi/listwqjgfl`).then(res =>{
          //   if(res.success){
          //     console.log(res,'我是获取到的数据11111')
          //     this.dataSource = res.result.records
          //     this.dataSource.forEach(item => {
          //        item.cwqplanNum = item.wqplanNum
          //   });

          //   }
          // })
        },
        onSelectChange(selectedRowKeys, selectionRows) {
        this.selectedRowKeys = selectedRowKeys;
        this.selectionRows = selectionRows;
        console.log(this.selectionRows,'我是数据12444')
        },
        generateJgInfo(){
            if(!this.selectionRows || this.selectionRows.length == 0){
            this.$message.warn('请至少选择一条数据')
            return
          }else{
            this.JGWqList = []
              this.selectionRows.forEach(item => {
                 let JGList = {
                     id:item.id,
                     query01:item.cwqplanNum
                 }
                 this.JGWqList.push(JGList)
            });
            console.log(this.JGWqList,'我是id和数量')
          }
          var that = this;
          that.$confirm({
          title:"确认操作",
          content:"是否生成?",
          onOk: function(){
            postAction(`/base/webPapi/postdata`,{
            list01:that.JGWqList,
            sourceType:'chuku'
          }).then(res =>{
            if(res.success){
              that.close()
            return that.$message.success('生成成功了')
            }
          })
          }
        });

        },
    close () {
      this.selectedRowKeys = []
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
