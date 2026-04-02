<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    :confirmLoading="confirmLoading"
    switchFullscreen
    :footer="null"
    @ok="handleOk"
    :okText="$t('冻结')"
    @cancel="handleCancel"
    :cancelText="$t('取消')">

    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input :placeholder="$t('请输入物料件号')" v-model="table1.queryParam.goodsNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入物料名称')" v-model="table1.queryParam.goodsName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入供应商代码')" v-model="table1.queryParam.supplyNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
              <a-input :placeholder="$t('请输入供应商名称')" v-model="table1.queryParam.supplyName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{$t('重置')}}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
      <div class="ant-alert1 ant-alert-info1">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}} <a style="font-weight: 600">{{ table1.selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>
    <a-card :bordered="false" class="ant-card1">
      <a-row :gutter="24">
        <!-- 这里是左侧节点 -->
        <a-col :span="12">
          <a-table
            ref="table"
            size="middle"
            bordered
            rowKey="index"
            class="j-table-force-nowrap"
            :scroll="{x:'100%'}"
            :columns="table1.columns"
            :dataSource="table1.dataSource"
            :pagination="table1.pagination"
            :loading="table1.loading"
            :rowSelection="{selectedRowKeys: table1.selectedRowKeys, onChange: onSelectChange, type:'radio'}"
            :customRow="clickThenSelect"
            @change="handleChangeTable1">
          </a-table>
        </a-col>
        <!-- 这里是右侧节点 -->
        <a-col :span="12">
          <a-table
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :scroll="{x:true}"
            :labelCol="labelCol"
            :wrapperCol="wrapperCol"
            :columns="table2.columns"
            :dataSource="table2.dataSource"
            :pagination="table2.pagination"
            :loading="table2.loading"
            :rowSelection="{selectedRowKeys: table2.selectedRowKeys, onChange: onSelectChange2, type:'checkbox'}"
            :customRow="clickThenSelect2"
            @change="handleChangeTable2">
          </a-table>
        </a-col>
      </a-row>
    </a-card>
    <a-row class="btns">
      <a-button type="primary" @click="handleOk(1,'品质原因')"  :class="status == 1 ? 'orange' : 'blue'">{{$t('品质原因')}}</a-button>
      <a-button type="primary" @click="handleOk(2,'供应商原因')" :class="status == 2 ? 'orange' : 'blue'">{{$t('供应商原因')}}</a-button>
      <a-button type="primary" @click="handleOk(3,'设变原因')" :class="status == 3 ? 'orange' : 'blue'">{{$t('设变原因')}}</a-button>
      <a-button type="primary" @click="handleOk(4,'其他原因')" :class="status == 4 ? 'orange' : 'blue'">{{$t('其他原因')}}</a-button>
      <a-button type="primary" @click="handleOk(5,'质押冻结')" :class="status == 5 ? 'orange' : 'blue'">{{$t('质押冻结')}}</a-button>
    </a-row>
  </j-modal>
</template>

<script>

import pick from 'lodash.pick'
import JDate from '@/components/jeecg/JDate'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction,postAction } from "@/api/manage"

export default {
  name: "ReconciledRecordModallwpda",
  components: {
    JDate,
    JeecgListMixin
  },
  props:{
    mainId:{
      required:false,
      default:''
    }
  },
  data () {
    return {
      form: this.$form.createForm(this),
      title:"操作",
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
      validatorRules: {},
      // 左侧表的配置信息
      table1: {
        queryParam:{},
        loading: false,
        pagination: {current: 1,
          pageSize: 10,
          pageSizeOptions: ['10', '50', '100'],
          showTotal: (total, range) => {
            return range[0] + "-" + range[1] + " 共" + total + "条"
          },
          showQuickJumper: true,
          showSizeChanger: true,
          total: 0},
        // 最后选中的行
        lastRow: null,
        selectedRows: [],
        dataSource: [],
        selectedRowKeys: [],
        columns: [
          {
            title:this.$t('供应商代码'),
            align:"center",
            // dataIndex: 'supplyNo',
            dataIndex: 'suplyCode',
            width:100
          },
          {
            title:this.$t('供应商名称'),
            align:"center",
            dataIndex: 'suplyName',
            width:100,
            ellipsis: true,
          },
          {
            title:this.$t('物料件号'),
            align:"center",
            dataIndex: 'goodsNo',
            width:100,
            ellipsis: true,
          },
          {
            title:this.$t('物料名称'),
            align:"center",
            dataIndex: 'goodsName',
            width:100,
            ellipsis: true,
          },
          {
            title:this.$t('单位'),
            align:"center",
            dataIndex: 'unit',
            ellipsis: true,
            width:100
          },
        ],
      },
      // 右侧表的配置信息
      table2: {
        loading: false,
        pagination: {current: 1,
          pageSize: 10,
          pageSizeOptions: ['10', '50', '100'],
          showTotal: (total, range) => {
            return range[0] + "-" + range[1] + " 共" + total + "条"
          },
          showQuickJumper: true,
          showSizeChanger: true,
          total: 0},
        selectedRows: [],
        dataSource: [],
        selectedRowKeys: [],
        columns: [
           {
            title:this.$t('库位编码'),
            align:"center",
            dataIndex: 'storageCode'
          },
          {
            title:this.$t('载具码'),
            align:"center",
            dataIndex: 'stackNo',
          },
          {
            title:this.$t('库存数量'),
            align:"center",
            dataIndex: 'stockNum'
          },
          {
            title:this.$t('生产日期'),
            align:"center",
            dataIndex: 'imBatchNo'
          },
        ],
      },
      url: {
        // getBaseGoodsSupplyList: "/base/baseGoods/baseGoodsSupplyList",
        getBaseGoodsSupplyList: "/busi/busiStock/getgoodsBystock",
        getStockListPage: "/busi/busiStock/getStockListPage"
      },
      isPenalty:"否",
      useList: [],
      useInfo: {},
      customerId: '',
      useNo: '',
      selectedMainId:'',
      paramRepayDate:'',
      status:0
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKFREEZEMODALLWPDA')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiStockFreezeModallwpda.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },
  methods: {
    add () {
      this.edit({});
    },
    edit () {
      this.visible = true;
      this.getBaseGoodsSupplyList();
    },
    searchReset(){
      Object.keys(this.table1.queryParam).forEach(key=>{
        this.table1.queryParam[key]=""
      })
      this.getBaseGoodsSupplyList();
    },
    searchQuery(){
      this.getBaseGoodsSupplyList();
    },
    close () {
      this.table1.queryParam = {}
      this.paramRepayDate = ''
      this.$emit('close');
      this.visible = false;
      this.clearList()
    },
    handleOk (tag,type) {
      let that = this
      if(!that.table1.selectionRows || that.table1.selectionRows.length == 0){
        that.$message.error("请选中一条物料")
        return
      }

      let confirmTitle = ''
      let goodsSupply = that.table1.selectionRows[0]
      let param = {
        goodsNo: goodsSupply.goodsNo,
        suplyCode: goodsSupply.supplyGoodsNo,
        freezeType: type
      }
      if(!that.table2.selectionRows || that.table2.selectionRows.length == 0){
        confirmTitle = '确认冻结全部库存？'
      }else{
        confirmTitle = '确认冻结选中库存？'
        param.stocks = that.table2.selectionRows
      }
      this.status = tag

      this.$confirm({
        title: '提示',
        content: confirmTitle,
        onOk() {
            postAction('/busi/busiStockFreeze/addStockFreezelw',param).then(res => {
              if(res.success){
                that.status = 0
                that.$message.success(res.message)
                that.close()
              }else{
                that.$message.error(res.message);
              }
            })
        },
        onCancel() {
        },
      });
    },
    handleCancel () {
      this.close()
    },
    popupCallback(row){
      this.form.setFieldsValue(pick(row,'createBy','createTime','updateBy','updateTime','recordId','registerId','lendId','periodNum','repayDate','repayCapitalMoney','repayInterestMoney','overdueInterestMoney'))
    },
    clearList(){
      this.table1.dataSource=[];
      this.table1.selectedRowKeys=[];
      this.table1.pagination.current = 1;
      this.table2.dataSource=[];
      this.table2.selectedRowKeys=[];
      this.table2.pagination.current = 1;
    },
    handleChangeTable1(event) {
      // 重新赋值
      this.table1.pagination.current = event.current
      this.table1.pagination.pageSize = event.pageSize
      // 查询数据
      this.getBaseGoodsSupplyList();
    },
    handleChangeTable2(event) {
      // 重新赋值
      this.table2.pagination.current = event.current
      this.table2.pagination.pageSize = event.pageSize
      // 查询数据
      this.getBaseGoodsStockList();
    },
    clickThenSelect(record,index) {
      return {
        on: {
          click: () => {
            let data = [];
            data.push(index)
            this.onSelectChange(data, [record])
          }
        }
      }
    },
    clickThenSelect2(record) {
      return {
        on: {
          click: () => {
            // let data = [];
            // data.push(record.id)
            if(this.table2.selectedRowKeys.indexOf(record.id) == -1){
              this.table2.selectedRowKeys.push(record.id)
              this.table2.selectionRows.push(record)
            }else{
               this.table2.selectedRowKeys = this.table2.selectedRowKeys.filter(item => {
                 return item != record.id
               })
               this.table2.selectionRows = this.table2.selectionRows.filter(item => {
                 return item.id != record.id
               })
            }
            this.onSelectChange2(this.table2.selectedRowKeys, this.table2.selectionRows)
          }
        }
      }
    },
    onClearSelected() {
      this.table1.selectedRowKeys = [];
      this.table1.selectionRows = [];
      this.selectedMainId='';
    },
    onClearSelected2() {
      this.table2.selectedRowKeys = [];
      this.table2.selectionRows = [];
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedMainId=selectedRowKeys[0];
      this.table1.selectedRowKeys = selectedRowKeys;
      this.table1.selectionRows = selectionRows;
      // console.log(this.table1.selectionRows,this.table1.selectedRowKeys,'我是选中得数据')
      this.getBaseGoodsStockList()
    },
    onSelectChange2(selectedRowKeys, selectionRows) {
      this.table2.selectedRowKeys = selectedRowKeys;
      this.table2.selectionRows = selectionRows;
    },
    getQueryParams() {
      let param = Object.assign({}, this.table1.queryParam, this.isorter);
      param.pageNo = this.table1.pagination.current;
      param.pageSize = this.table1.pagination.pageSize;
      return param;
    },
    getQueryParams2() {
      let param = Object.assign({}, this.table2.queryParam, this.isorter);
      param.pageNo = this.table2.pagination.current;
      param.pageSize = this.table2.pagination.pageSize;
      return param;
    },
    getBaseGoodsSupplyList(arg) {
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.table1.pagination.current = 1;
      }
      this.onClearSelected()
      let params = this.getQueryParams();//查询条件

      this.table1.loading = true;
      getAction(this.url.getBaseGoodsSupplyList, params).then((res) => {
        if (res.success) {
          this.table1.dataSource = res.result.records;
          this.table1.pagination.total = res.result.total;
        }
        if(res.code===510){
          this.$message.warning(res.message)
        }
        this.table1.loading = false;
      })
    },
    getBaseGoodsStockList(arg) {
      let param = this.table1.selectionRows[0]
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.table2.pagination.current = 1;
      }
      this.onClearSelected2()
      let params = this.getQueryParams2();//查询条件
      params.goodsNo = param.goodsNo
      params.suplyCode = param.supplyNo
      this.table2.loading = true;
      getAction(this.url.getStockListPage, params).then((res) => {
        if (res.success) {
          this.table2.dataSource = res.result.records;
          let i = 0;
          this.table2.dataSource.forEach(item => {
            item.id = i++
          })
          this.table2.pagination.total = res.result.total;
        }
        if(res.code===510){
          this.$message.warning(res.message)
        }
        this.table2.loading = false;
      })
    }
  }
}
</script>
<style  lang="less" scoped>
.ant-card1{
  padding: 0;
}
.ant-alert1{
  color: rgba(0, 0, 0, 0.65);
  border-radius: 4px;
  width:100%;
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
.btns{
  margin-left: 350px;
  button{
    margin-left: 10px;
  }
}
.orange{
  background-color:orange;
}
.blue{
  background-color: rgb(24, 144, 255);
}
</style>
