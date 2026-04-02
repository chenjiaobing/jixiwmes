<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    @cancel="close"
    :cancelText="$t('关闭')"
  >
  <div class="table-page-search-wrapper">
    <a-form layout="inline" @keyup.enter.native="searchQuery">
          <a-row :gutter="24">
            <a-col :xl="10" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('单号')">
                <a-input :placeholder="$t('请输入单号')" v-model="queryParam.omsOrderid"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
                <a-button type="primary" @click="loadData" icon="search">{{ $t('查询') }}</a-button>
                <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              </span>
            </a-col>
          </a-row>
        </a-form>
    </div>

    <e-table ref="table" size="middle" :scroll="{ x: true }" bordered rowKey="id" :columns="columns"
        :dataSource="dataSource" :pagination="ipagination" :loading="loading" @change="handleTableChange">
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img v-else :src="getImgView(text)" height="25px" alt
            style="max-width:80px;font-size: 12px;font-style: italic;" />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)"
            v-has="'admin:kcxxDwLoad'">{{ $t('下载') }}</a-button>
        </template>
        <span  slot="OccupiedNum" slot-scope="text, record" >
          <a @click="handleDetail3(record)">{{text}}</a>
        </span>
        <span slot="action" slot-scope="text, record">
          <a @click="handleDetail2(record)">{{ $t('详情') }}</a>
        </span>
      </e-table>
  </j-modal>
</template>

<script>
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
export default {
  name: 'BusiStockModal',
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      title: '占用库存明细',
      width: 1000,
      visible: false,
      loading:false,
      columns:[
        {
          title: this.$t('单号'),
          align: 'center',
          dataIndex: 'omsOrderid'
        },
        {
          title: this.$t('SKU'),
          align: 'center',
          dataIndex: 'materialCode'
        },
        {
          title: this.$t('物料条码'),
          align: 'center',
          dataIndex: 'barCode'
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'materialName'
        },
        {
          title: this.$t('占用数量'),
          align: 'center',
          dataIndex: 'taskNum'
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

      ],
      dataSource:[],
      queryParam:{},
      url:{
        list:'/busi/busiTaskIm/getTaskOccupation'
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
    }
  },
  methods: {
    searchReset(){
      this.queryParam = {
        materialCode:this.queryParam.materialCode,
        supplierCode:this.queryParam.supplierCode,
        imBatchNo:this.queryParam.imBatchNo,
        produceBatchNo:this.queryParam.produceBatchNo,
        whNo:this.queryParam.whNo
      }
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
    },
    open(e) {
      this.title = '占用库存明细-' + e.barCode + '-' + e.supplierCode
      this.queryParam.materialCode = e.materialCode
      this.queryParam.supplierCode = e.supplierCode
      this.queryParam.imBatchNo = e.imBatchNo
      this.queryParam.produceBatchNo = e.produceBatchNo
      this.queryParam.whNo = e.whNo
      this.visible = true
      this.loadData();
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
    handleOk() {
      this.close()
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
      var params = this.queryParam;//查询条件
      params.pageSize = this.ipagination.pageSize
      params.pageNo = this.ipagination.current
      this.loading = true;
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          this.dataSource = res.result.records || res.result;
          if(res.result.total)
          {
            this.ipagination.total = res.result.total;
          }
        }
        if(res.code===510){
          this.$message.warning(res.message)
        }
        this.loading = false;
      })
    },
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>