<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="9" :lg="14" :md="12" :sm="24">
            <a-form-item :label="$t('创建时间')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class="query-group-cust"
                dateFormat="YYYY-MM-DD"
                v-model="queryParam.create_time_begin"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class="query-group-cust"
                dateFormat="YYYY-MM-DD"
                v-model="queryParam.create_time_end"
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('任务类型')">
              <j-dict-select-tag v-model="queryParam.task_type" dictCode="oper_type" :placeholder="$t('请选择')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓库')">
              <a-input :placeholder="$t('请输入仓库')" v-model="queryParam.wh_no"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('生产单号')">
              <a-input :placeholder="$t('请输入关联单号')" v-model="queryParam.link_no"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.goods_no"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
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
      <a-button
        type="primary"
        icon="download"
        v-has="'admin:allTkExp'"
        @click="handleExportXls('历史任务-全部记录')">{{ $t('导出') }}</a-button>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" >{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="ReportTaskHisList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="false"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
            v-has="'admin:allTkDwLoad'"
          >{{ $t('下载') }}</a-button>
        </template>

        <span slot="action" slot-scope="text, record" v-show="record.id != '合计'">
        </span>
      </e-table>
      <Pagination
        v-model="ipagination.current"
        :total="ipagination.total"
        show-size-changer
        :page-size="ipagination.pageSize"
        @onShowSizeChange="onShowSizeChange"
        :pageSizeOptions="ipagination.pageSizeOptions"
      ></Pagination>
    </div>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, postAction, getOperateList } from '@/api/manage'
import Pagination from '@/components/page/Pagination.vue'

  export default {
    name: 'BusiAllTaskImHisList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      Pagination
    },
    data () {
      return {
        /* 分页参数 */
        ipagination: {
          current: 1,
          pageSize: 10,
          pageSizeOptions: ['10', '30', '50', '100'],
          showTotal: (total, range) => {
            return range[0] + '-' + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
          },
          showQuickJumper: true,
          showSizeChanger: true,
          total: 0
        },
        initPageSize: 10,
        disableMixinCreated: true,
        isAddPoint: false,
        description: '历史任务-管理页面',
        // 表头
        columns: [
          {
            title: this.$t('仓库'),
            align: 'center',
            dataIndex: 'wh_no'
          },
          {
            title: this.$t('完成时间'),
            align: 'center',
            dataIndex: 'create_time'
          },
          {
            title: this.$t('关联单号'),
            align: 'center',
            dataIndex: 'link_no'
          },
          {
            title: this.$t('关联类型'),
            align: 'center',
            dataIndex: 'link_type'
          },
          {
            title: this.$t('物料件号'),
            align: 'center',
            dataIndex: 'goods_no'
          },
          {
            title: this.$t('物料名称'),
            align: 'center',
            dataIndex: 'goods_name'
          },
          {
            title: this.$t('完成数量'),
            align: 'center',
            dataIndex: 'complete_num'
          },
          {
            title: this.$t('供应商'),
            align: 'center',
            dataIndex: 'suply_cod'
          },
          {
            title: this.$t('任务类型'),
            align: 'center',
            dataIndex: 'task_type'
          },
          {
            title: this.$t('单位'),
            align: 'center',
            dataIndex: 'task_unit'
          }
        ],
        url: {
          list: '/online/cgreport/api/getColumnsAndData/1752597963182899201',
          exportXlsUrl: '/online/cgreport/api/exportXls/1752597963182899201'
        },
      dictOptions: {},
      superFieldList: [],
      isorter: {
        column: '',
        order: ''
      }
      // taskType:'naru'
    }
  },
  created() {
    // 初始化每页条数
    this.initPageSize = this.ipagination.pageSize
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    // 分页改变时调用组件里的方法
    onShowSizeChange(current, pageSize) {
      this.ipagination.current = current
      this.ipagination.pageSize = pageSize
      // 调整每页请求数值
      this.initPageSize = this.ipagination.pageSize
      this.loadData()
    },
    dataHandling() {
      // 动态新增每页条数
      this.ipagination.pageSize = this.initPageSize + 1
      let completeNum = 0
      let taskNum = 0
      this.dataSource.map((item, index) => {
        completeNum = Number(completeNum) + Number(item.completeNum)
        taskNum = Number(taskNum) + Number(item.taskNum)
      })
      const obj = { completeNum, taskNum, id: '合计' }
      this.dataSource.push(obj)
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      // 设置请求的条数为初始值
      this.ipagination.pageSize = this.initPageSize
      // 加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      const params = this.getQueryParams()// 查询条件
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          // update-begin---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
          this.dataSource = res.result.data.records
          this.dataHandling()
          if (res.result.data.total) {
            this.ipagination.total = res.result.data.total
          }
          // update-end---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
      initDictConfig() {
      }
    }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
.ant-table-row-cell-break-word {
  text-align: center;
}
</style>
