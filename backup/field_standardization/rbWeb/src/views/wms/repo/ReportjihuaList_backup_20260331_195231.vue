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
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('班次')">
               <j-dict-select-tag type="list" v-model="queryParam.workClass" dictCode="bc" :placeholder="$t('请选择')" />
              </a-form-item>
          </a-col> -->
          <template v-if="toggleSearchStatus">
           <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
            <a-input v-model="queryParam.supplyName" :placeholder="$t('请输入供应商名称')"/>
            </a-form-item>
          </a-col>
           <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
            <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入物料名称')"/>
            </a-form-item>
          </a-col>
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
      <a-button type="primary" v-has="'admin:jhzbExp'" icon="download" @click="handleExportXls3('计划总表')">{{$t('导出')}}</a-button>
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

      <a-table headingCode=""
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
        <span slot="zjhsl" slot-scope="text, record">
          <a @click="getBuyOrder(record,'zjhsl')">{{record.query06}}</a>
        </span>
        <span slot="qlsl" slot-scope="text, record">
          <a @click="getBuyOrder1(record,'yueku','wwc')">{{record.query16}}</a>
        </span>
        <span slot="yfl" slot-scope="text, record">
          <a @click="getBuyOrder1(record,'faliao','ywc')">{{record.query08}}</a>
        </span>
        <span slot="wfl" slot-scope="text, record">
          <a @click="getBuyOrder1(record,'faliao','wwc')">{{record.query09}}</a>
        </span>
        <span slot="kzxyfb" slot-scope="text, record">
          <a @click="getBuyOrder1(record,'fanbao','ywc')">{{record.query10}}</a>
        </span>
        <span slot="kzxwfb" slot-scope="text, record">
          <a @click="getBuyOrder1(record,'fanbao','wwc')">{{record.query11}}</a>
        </span>
        <span slot="kzxyjp" slot-scope="text, record">
          <a @click="getBuyOrder1(record,'jipei','ywc')">{{record.query12}}</a>
        </span>
        <span slot="kzxwjp" slot-scope="text, record">
          <a @click="getBuyOrder1(record,'jipei','wwc')">{{record.query13}}</a>
        </span>

      <template slot="footer">
      <a-table headingCode=""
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
    <ReportJihuaModal ref="modalForm2" @ok="modalFormOk" />
    <ReportJihuaModal1 ref="modalForm3" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ReportJihuaModal from './modules/ReportJihuaModal'
import ReportJihuaModal1 from './modules/ReportJihuaModal1'
import {  getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import JDate from '../../../components/jeecg/JDate.vue'

  export default {
    name: 'ReportJipeiList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
        JDate,
        ReportJihuaModal,
        ReportJih
      OperateGuidance,1
    },
    data () {
      return {
        description: '任务-计划总表管理页面',
        isAddPoint:false,
        dataSource:[],
        // 表头
        columns: [
          {
            title: this.$t('计划类型'),
            align:"center",
            width:120,
            dataIndex: 'query01',
          },
          {
            title: this.$t('供应商名称'),
            align:"center",
            width:120,
            dataIndex: 'query02',
            ellipsis:true
          },
          {
            title: this.$t('供应商代码'),
            align:"center",
            width:120,
            dataIndex: 'query03',
          },
          {
            title: this.$t('物料件号'),
            align:"center",
            width:120,
            dataIndex: 'query04',
          },
          {
            title: this.$t('物料名称'),
            align:"center",
            width:120,
            dataIndex: 'query05',
            ellipsis:true
          },
          {
            title: this.$t('计划需求时间'),
            align:"center",
            width:160,
            dataIndex: 'query22',
          },
          {
            title: this.$t('要求发料日期'),
            align:"center",
            width:120,
            dataIndex: 'query07',
          },
          {
            title: this.$t('总计划数量'),
            align:"center",
            dataIndex: 'query06',
            width:130,
            scopedSlots: { customRender: 'zjhsl' }
          },
          {
            title: this.$t('越库数量'),
            align:"center",
            width:120,
            dataIndex: 'query16',
            scopedSlots: { customRender: 'qlsl' }
          },
          {
            title: this.$t('已完成越库数量'),
            align:"center",
            width:120,
            dataIndex: 'query23'
          },
          {
            title: this.$t('班次'),
            align:"center",
            dataIndex: 'query14',
            width:160,
          },
          {
            title: this.$t('需求日期'),
            align:"center",
            width:120,
            dataIndex: 'query07',
          },
          {
            title: this.$t('发料可执行数'),
            align:"center",
            width:120,
            dataIndex: 'query24'
          },
          {
            title: this.$t('可执行已发料'),
            align:"center",
            width:120,
            dataIndex: 'query08',
            scopedSlots: { customRender: 'yfl' }
          },
          {
            title: this.$t('可执行未发料'),
            align:"center",
            width:120,
            dataIndex: 'query09',
            scopedSlots: { customRender: 'wfl' }
          },
          {
            title: this.$t('翻包应执行数量'),
            align:"center",
            width:120,
            dataIndex: 'query17',
          },
          {
            title: this.$t('翻包可执行数量'),
            align:"center",
            width:120,
            dataIndex: 'query18',
          },
          {
            title: this.$t('可执行已翻包'),
            align:"center",
            width:120,
            dataIndex: 'query10',
            scopedSlots: { customRender: 'kzxyfb' }
          },
          {
            title: this.$t('可执行未翻包'),
            align:"center",
            width:120,
            dataIndex: 'query11',
            scopedSlots: { customRender: 'kzxwfb' }
          },
          {
            title: this.$t('集配应执行数量'),
            align:"center",
            width:120,
            dataIndex: 'query19',
          },
          {
            title: this.$t('集配可执行数量'),
            align:"center",
            width:120,
            dataIndex: 'query20',
          },
          {
            title: this.$t('可执行已集配'),
            align:"center",
            width:120,
            dataIndex: 'query12',
            scopedSlots: { customRender: 'kzxyjp' }
          },
          {
            title: this.$t('可执行未集配'),
            align:"center",
            width:120,
            dataIndex: 'query13',
            scopedSlots: { customRender: 'kzxwjp' }
          },
          ],
        url: {
          list: "/base/reportapi/zuoyeguochenglist",
          exportXlsUrl: '/base/reportapi/zuoyeguochengExport'
        },
      dictOptions: {},
      superFieldList: [],
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_REPO_REPORTJIHUALIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\repo\ReportjihuaList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
      this.queryParam.type = 'jihua'
      this.loadData()
  },
  computed: {
    tj() {
      let sum3 = 0
      let sum4 = 0
      let sum5 = 0
      let sum6 = 0
      let sum7 = 0
      let sum8 = 0
      let sum9 = 0
      let sum10 = 0
      let sum11 = 0
      let sum12 = 0
      let sum13 = 0
      let sum14 = 0
      let sum15 = 0
      this.dataSource.forEach(item => {
        // sum3 = sum3 + (item.query03) * 1
        // sum4 = sum4 + (item.query04) * 1
        // sum5 = sum5 + (item.query05) * 1
        sum6 = sum6 + (item.query06) * 1
        // sum7 = sum7 + (item.query07) * 1
        sum8 = sum8 + (item.query08) * 1
        sum9 = sum9 + (item.query09) * 1
        sum10 = sum10 + (item.query10) * 1
        sum11 = sum11 + (item.query11) * 1
        sum12 = sum12 + (item.query12) * 1
        sum13 = sum13 + (item.query13) * 1
        // sum14 = sum14 + (item.query14) * 1
        // sum15 = sum15 + (item.query15) * 1
      });
      return [{ query01: this.$t('合计'), query02: '/' ,query03:'/',query04:'/',
      query05:'/',query06:sum6.toFixed(2),query07:'/',query08:sum8,query09:sum9.toFixed(2),query10:sum10,
      query11:sum11,query12:sum12,query13:sum13.toFixed(2),query14:'/'}];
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
    getBuyOrder(record,taskType) {

      this.$refs.modalForm2.startTime = this.queryParam.startTime
      this.$refs.modalForm2.endTime = this.queryParam.endTime
      this.$refs.modalForm2.taskType = taskType
      this.$refs.modalForm2.list(record)
      this.$refs.modalForm2.title = '出库信息'
      this.$refs.modalForm2.disableSubmit = false

    },
    getBuyOrder1(record,taskType,taskStatus) {

      this.$refs.modalForm3.startTime = record.query22
      this.$refs.modalForm3.endTime = record.query22
      this.$refs.modalForm3.taskType = taskType
      this.$refs.modalForm3.taskStatus = taskStatus
      this.$refs.modalForm3.list(record)
      this.$refs.modalForm3.title = '任务详情'
      this.$refs.modalForm3.disableSubmit = false

    },
    tableRowClass(){
        return "rowClass";
     },
    initDictConfig() {},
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
