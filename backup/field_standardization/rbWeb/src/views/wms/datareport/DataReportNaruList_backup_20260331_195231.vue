<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
            <a-col :xl="12" :lg="10" :md="12" :sm="24">
            <a-form-item :label="$t('时间')">
              <j-date
                :placeholder="$t('请选择开始时间')"
                class="query-group-cust"
                :showTime="false"
                dateFormat="YYYY-MM-DD"
                v-model="queryParam.startTime"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                :placeholder="$t('请选择结束时间')"
                class="query-group-cust"
                :showTime="false"
                dateFormat="YYYY-MM-DD"
                v-model="queryParam.endTime"
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
            <a-input v-model="queryParam.suply" :placeholder="$t('请输入供应商代码')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
            <a-input v-model="queryParam.goods" :placeholder="$t('请输入物料件号')"/>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
            <a-input v-model="queryParam.supplyName" :placeholder="$t('请输入供应商名称')"/>
            </a-form-item>
          </a-col> -->
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
            <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入物料名称')"/>
            </a-form-item>
          </a-col> -->
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button type="primary" v-has="'admin:sjbbnaru'" icon="download" @click="handleExportXls3('数据报表收货')">{{$t('导出')}}</a-button>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:rkTkClear'">{{$t('清空')}}</a>
      </div>

      <a-table headingCode="DataReportNaruList"
        ref="table"
        size="middle"
        bordered
        rowKey="index"
        :columns="columns"
        show-summary="true"
        :scroll="{x:1910}"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >

        <span slot="query11" slot-scope="text, record">
          <a @click="getBuyOrder(record)">{{record.query11}}</a>
        </span>
      <template slot="footer">
      <a-table
        size="middle"
        bordered
        rowKey="index"
        :scroll="{x:1910}"
        :rowClassName="tableRowClass"
        :dataSource="tj"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="footerTable"
        :columns="columns"
        :showHeader="false"
        :pagination="false"
      >
      </a-table>
    </template>
  </a-table>
    </div>
    <DataReportNaruModal ref="modalForm2" @close="close()" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import DataReportNaruModal from './modules/DataReportNaruModal'
import {  getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import JDate from '../../../components/jeecg/JDate.vue'

  export default {
    name: 'DataReportNaruList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
        JDate,
        DataReportNa
      OperateGuidance,
    },
    data () {
      return {
        description: '任务-收货数据报表管理页面',
        isAddPoint:false,
        dataSource:[],
        // 表头
        columns: [
          {
            title: this.$t('供应商代码'),
            align:"center",
            width:120,
            dataIndex: 'query01',
            ellipsis: true,
          },
          {
            title: this.$t('供应商名称'),
            align:"center",
            width:120,
            dataIndex: 'query02',
            ellipsis: true
          },
          {
            title: this.$t('物料件号'),
            align:"center",
            width:120,
            dataIndex: 'query03',
            ellipsis: true
          },
          {
            title: this.$t('物料名称'),
            align:"center",
            width:120,
            dataIndex: 'query04',
            ellipsis: true
          },
          // {
          //   title: this.$t('供应商物料件号'),
          //   align:"center",
          //   width:120,
          //   dataIndex: 'query05',
          //   ellipsis: true
          // },
          {
            title: this.$t('检验类型'),
            align:"center",
            width:120,
            dataIndex: 'query06'
          },
          // {
          //   title: this.$t('状态'),
          //   align:"center",
          //   width:120,
          //   dataIndex: 'query07'
          // },
          {
            title: this.$t('历史最大库存'),
            align:"center",
            width:160,
            dataIndex: 'query08',
          },
          {
            title: this.$t('历史最小库存'),
            align:"center",
            width:160,
            dataIndex: 'query09',
          },
          {
            title: this.$t('期初总数'),
            align:"center",
            width:120,
            dataIndex: 'query10',
          },
          {
            title: this.$t('良品入库'),
            align:"center",
            width:120,
            dataIndex: 'query11',
            scopedSlots: { customRender: 'query11' }
          },
          {
            title: this.$t('不良品入库'),
            align:"center",
            width:120,
            dataIndex: 'query12',
          },
          {
            title: this.$t('返修良品入库'),
            align:"center",
            width:120,
            dataIndex: 'query13',
          },
          {
            title: this.$t('返修不良品入库'),
            align:"center",
            width:120,
            dataIndex: 'query14',
          },
          {
            title: this.$t('送检出库'),
            align:"center",
            width:120,
            dataIndex: 'query15',
          },
          {
            title: this.$t('送检退库'),
            align:"center",
            dataIndex: 'query16',
            width:120,
          },
          {
            title: this.$t('期末良品入库'),
            align:"center",
            width:120,
            dataIndex: 'query17',
          },
          {
            title: this.$t('期末不良品入库'),
            align:"center",
            width:120,
            dataIndex: 'query18',
          },
          {
            title: this.$t('期末不良率'),
            align:"center",
            width:120,
            dataIndex: 'query19',
          },
          {
            title: this.$t('历史平均收货'),
            align:"center",
            width:120,
            dataIndex: 'query20',
          },
          {
            title: this.$t('历史平均需求'),
            align:"center",
            width:120,
            dataIndex: 'query21',
          },
          {
            title: this.$t('入库异常数'),
            align:"center",
            width:120,
            dataIndex: 'query22',
          },
          {
            title: this.$t('在途'),
            align:"center",
            width:120,
            dataIndex: 'query23',
          },
          ],
        url: {
          list: "/base/reportapi/shujulist",
          exportXlsUrl: '/base/reportapi/shujuExport'
        },
      dictOptions: {},
      superFieldList: [],
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_DATAREPORT_DATAREPORTNARULIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\datareport\DataReportNaruList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
      this.queryParam.type = 'naru'
      this.loadData()
  },
  computed: {
    tj() {
      let sum8 = 0
      let sum9 = 0
      let sum10 = 0
      let sum11 = 0
      let sum12 = 0
      let sum13 = 0
      let sum14 = 0
      let sum15 = 0
      let sum16 = 0
      let sum17 = 0
      let sum18 = 0
      let sum19 = 0
      let sum20 = 0
      let sum21 = 0
      let sum22 = 0
      let sum23 = 0
      this.dataSource.forEach(item => {
        sum8 = sum8 + (item.query08) * 1
        sum9 = sum9 + (item.query09) * 1
        sum10 = sum10 + (item.query10) * 1
        sum11 = sum11 + (item.query11) * 1
        sum12 = sum12 + (item.query12) * 1
        sum13 = sum13 + (item.query13) * 1
        sum14 = sum14 + (item.query14) * 1
        sum15 = sum15 + (item.query15) * 1
        sum16 = sum16 + (item.query16) * 1
        sum17 = sum17 + (item.query17) * 1
        sum18 = sum18 + (item.query18) * 1
        sum19 = sum19 + (item.query19) * 1
        sum20 = sum20 + (item.query20) * 1
        sum21 = sum21 + (item.query21) * 1
        sum22 = sum22 + (item.query22) * 1
        sum23 = sum23 + (item.query23) * 1
      });
      return [{ query01: this.$t('合计'), query02: '/' ,query03:'/',query04:'/',
      query06:'/',query07:'/',query08:sum8.toFixed(2),query09:sum9.toFixed(2),query10:sum10.toFixed(2),
      query11:sum11.toFixed(2),query12:sum12.toFixed(2),query13:sum13.toFixed(2),query14:sum14.toFixed(2),query15:sum15.toFixed(2),
      query16:sum16.toFixed(2), query17:sum17.toFixed(2),query18:sum18.toFixed(2),query19:sum19.toFixed(6),query20:sum20.toFixed(6),
      query21:sum21.toFixed(6),query22:sum22.toFixed(2),query23:sum23.toFixed(2)}];
    },
  },
  mounted () {
    const dom = this.$refs.table.$el.querySelectorAll('.ant-table-body')[0]
      dom.addEventListener(
        'scroll',
        () => {
          this.$refs.table.$el.querySelectorAll(
            '.ant-table-body'
          )[1].scrollLeft = dom.scrollLeft
        },
        true
      )
},
  methods: {
    init(){
    },
    close(){

    },
    getBuyOrder(record) {

      this.$refs.modalForm2.startTime = this.queryParam.startTime
      this.$refs.modalForm2.endTime = this.queryParam.endTime
      this.$refs.modalForm2.list(record)
      this.$refs.modalForm2.title = this.$t('纳入详情')
      this.$refs.modalForm2.disableSubmit = false

    },
    tableRowClass(){
        return "rowClass";
     },
    initDictConfig() {},
    // getNaruList(){
    //   let type = 'shouhuo'
    //   getAction(this.url.list,{
    //     type:type
    //     }).then(res=>{
    //     if(res.success){
    //       console.log(res.result.records,'我是收到的数据')
    //       this.dataSource = res.result.records;
    //       if(res.result.total)
    //       {
    //         this.ipagination.total = res.result.total ||res.result;
    //       }
    //     }else{
    //       console.log('我连接失败了')
    //     }
    //   })
    // },
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
.ant-table-row-cell-break-word {
  text-align: center;
}
 .j-table-force-nowrap >>> .ant-table-footer {
  padding: 0;

}

::v-deep .ant-table-footer .ant-table-body{
  overflow-x: hidden !important;
}
::v-deep.rowClass{
      color : rgb(61,168,255);
      font-weight: 600;

    }
</style>
