<template>
  <a-modal :maskClosable="false" :title="$t('序列号')" :width="1200" :visible="visible" switchFullscreen 
    :okButtonProps="{ class: { 'jee-hidden': disableSubmit } }" 
    @cancel="close">
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料编码')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.query01"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{$t('重置')}}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>

    <a-table
        headingCode="BusiStockList1"
        ref="table"
        size="middle"
        bordered
        rowKey="index"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >

    </a-table>



    <template slot="footer">
      <a-button @click="close">{{ $t('关闭') }}</a-button>
    </template>
  </a-modal>
</template>

<script>
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
export default {
  name: 'PrintBusiStockList',
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      title: '',
      visible: false,
      disableSubmit: false,
      loading:false,
      dataObj: {},
      dataSource:[],
      columns:[
        {
          title: this.$t('物料'),
          align: 'center',
          dataIndex: 'query01',
        },
        {
          title: this.$t('序列号'),
          align: 'center',
          dataIndex: 'query02',
        },
        {
          title: this.$t('数量'),
          align: 'center',
          dataIndex: 'query04',
        },
      ],
      queryParam:{},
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
    handleTableChange(pagination, filters, sorter) {
      //分页、排序、筛选变化时触发
      //TODO 筛选
      if (Object.keys(sorter).length > 0) {
        this.isorter.column = sorter.field;
        this.isorter.order = "ascend" == sorter.order ? "asc" : "desc"
      }
      this.ipagination = pagination;
    },
    searchQuery(){
      this.loadData(1)
    },
    searchReset(){
      this.queryParam = {}
      this.loadData(1)
    },
    show(e) {
      this.visible = true
      this.dataObj = e
      this.loadData(1)
    },
    close() {
      this.visible = false
      this.dataObj = {}
    },
    loadData(arg){
      if (arg === 1) {
        this.ipagination.current = 1;
      }
      this.loading = true;
      this.queryParam = {
        ...this.queryParam,
        query02:this.dataObj.whNo,
        query04:this.dataObj.stackNo,
        listType:"sxxlhkucun"
      }
      getAction("/base/lwpdaGapi/getList", this.queryParam).then((res) => {
        if(res.success){
          this.dataSource = res.result.records
        }else{
          this.dataSource = []
        }
        this.loading = false;
      })
    },
  }
}
</script>
<style lang="less" scoped>
.headerContent {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.table {
  width: 100%;
  border-collapse: collapse;

  td {
    border: 1px solid #000;
    text-align: center;
    font-size: 14px;
    font-weight: 400;
    height: 40px;
  }
}

.print {
  h2 {
    text-align: center;
  }
}

.paperBottom {
  display: flex;
  justify-content: space-between;
  width: 67%;
}

.width70 {
  width: 63%;
  margin-left: 74px;
}
</style>