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
            <a-form-item :label="$t('操作人')">
              <a-input v-model="queryParam.userName" :placeholder="$t('请输入操作人')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{ $t('重置') }}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button type="primary" v-has="'admin:zygcfbExp'" icon="download" @click="handleExportXls3('作业过程翻包')">{{ $t('导出') }}</a-button>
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
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:rkTkClear'">{{ $t('清空') }}</a>
      </div>

      <a-table
        headingCode=""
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
        <template slot="footer">
          <a-table
            headingCode=""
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
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction } from '@/api/manage'
import JDate from '../../../components/jeecg/JDate.vue'

  export default {
    name: 'ReportFanbaoList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
        JDate
    },
    data () {
      return {
        description: '任务-翻包作业过程管理页面',
        isAddPoint: false,
        dataSource: [],
        // 表头
        columns: [
          {
            title: this.$t('操作人'),
            align: 'center',
            width: 120,
            dataIndex: 'query01'
          },
          {
            title: this.$t('仓库'),
            align: 'center',
            width: 120,
            dataIndex: 'query02'
          },
          {
            title: this.$t('总任务条数'),
            align: 'center',
            width: 120,
            dataIndex: 'query13'
          },
          {
            title: this.$t('总条数'),
            align: 'center',
            width: 120,
            dataIndex: 'query06'
          },
          {
            title: this.$t('未完成数量'),
            align: 'center',
            width: 120,
            dataIndex: 'query12'
          },
          {
            title: this.$t('完成率'),
            align: 'center',
            width: 120,
            dataIndex: 'query14'
          },
          {
            title: this.$t('总任务单数'),
            align: 'center',
            width: 120,
            dataIndex: 'query03'
          },
          {
            title: this.$t('料架完成单数'),
            align: 'center',
            width: 120,
            dataIndex: 'query04'
          },
          {
            title: this.$t('料箱完成单数'),
            align: 'center',
            width: 120,
            dataIndex: 'query05'
          },
          {
            title: this.$t('拆包已完成箱数'),
            align: 'center',
            width: 120,
            dataIndex: 'query07'
          },
          {
            title: this.$t('拆包已完成架数'),
            align: 'center',
            width: 120,
            dataIndex: 'query08'
          },
          {
            title: this.$t('整箱任务条数'),
            align: 'center',
            dataIndex: 'query09',
            width: 120
          },
          {
            title: this.$t('物料种类'),
            align: 'center',
            width: 120,
            dataIndex: 'query10'
          },
          {
            title: this.$t('每单速率'),
            align: 'center',
            width: 120,
            dataIndex: 'query11'
          },
          {
            title: this.$t('耗时'),
            align: 'center',
            width: 120,
            dataIndex: 'query15'
          },
          {
            title: this.$t('每条任务平均耗时'),
            align: 'center',
            dataIndex: 'query16',
            width: 160
          },
          {
            title: this.$t('日平均工作条数'),
            align: 'center',
            dataIndex: 'query17',
            width: 160
          }
          //  {
          //   title: '班次',
          //   align:"center",
          //   width:120,
          //   dataIndex: 'query18',
          // },
          ],
        url: {
          list: '/base/reportapi/zuoyeguochenglist',
          exportXlsUrl: '/base/reportapi/zuoyeguochengExport'
        },
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
      this.queryParam.type = 'fanbao'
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
      let sum16 = 0
      let sum17 = 0
      this.dataSource.forEach(item => {
        sum3 = sum3 + (item.query03) * 1
        sum4 = sum4 + (item.query04) * 1
        sum5 = sum5 + (item.query05) * 1
        sum6 = sum6 + (item.query06) * 1
        sum7 = sum7 + (item.query07) * 1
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
      })
      return [{
 query01: this.$t('合计'),
query02: '/',
query03: sum3,
query04: sum4,
      query05: sum5,
query06: sum6,
query07: sum7.toFixed(2),
query08: sum8.toFixed(2),
query09: sum9,
query10: sum10,
      query11: sum11,
query12: sum12,
query13: sum13,
query14: sum14,
query15: sum15,
query16: sum16.toFixed(2),
      query17: sum17.toFixed(2),
query18: '/'
}]
    }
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
    init() {
    },
    tableRowClass() {
        return 'rowClass'
     },
    initDictConfig() {}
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
