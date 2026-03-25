<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :md="6" :sm="10">
            <a-form-item :label="$t('任务类名')">
              <a-input :placeholder="$t('请输入任务类名')" v-model="queryParam.jobClassName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :md="6" :sm="10">
            <a-form-item :label="$t('任务状态')">
              <a-select style="width: 220px" v-model="queryParam.status" :placeholder="$t('请选择状态')" dropdownClassName="language-box2-langValue6">
                <a-select-option value>{{ $t('全部') }}</a-select-option>
                <a-select-option value="0">{{ $t('正常') }}</a-select-option>
                <a-select-option value="-1">{{ $t('停止') }}</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>

          <a-col :md="6" :sm="10">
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

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('定时任务信息')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <a-button type="primary" icon="clock-circle" @click="addAutoTaskTemplate">{{ $t('添加自动化任务模板') }}</a-button>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />{{ $t('删除') }}
          </a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px">
          {{ $t('批量操作') }}
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        @change="handleTableChange"
      >
        <!-- 字符串超长截取省略号显示-->
        <span slot="description" slot-scope="text">
          <j-ellipsis :value="text" :length="20" />
        </span>
        <span slot="parameterRender" slot-scope="text">
          <j-ellipsis :value="text" :length="20" />
        </span>

        <span slot="action" slot-scope="text, record">
          <a @click="resumeJob(record)" v-if="record.status==-1">{{ $t('启动') }}</a>
          <a @click="pauseJob(record)" v-if="record.status==0">{{ $t('停止') }}</a>

          <a-divider type="vertical" />
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">
              更多
              <a-icon type="down" />
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="executeImmediately(record)">立即执行</a>
              </a-menu-item>
              <a-menu-item>
                <a @click="handleEdit(record)">{{$t('编辑')}}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown> -->
          <a @click="executeImmediately(record)">{{ $t('立即执行') }}</a>
          <a-divider type="vertical" />
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </span>

        <!-- 状态渲染模板 -->
        <template slot="customRenderStatus" slot-scope="status">
          <a-tag v-if="status==0" color="green">{{ $t('已启动') }}</a-tag>
          <a-tag v-if="status==-1" color="orange">{{ $t('已暂停') }}</a-tag>
        </template>
      </e-table>
    </div>
    <!-- table区域-end -->

    <!-- 表单区域 -->
    <quartzJob-modal ref="modalForm" @ok="modalFormOk"></quartzJob-modal>
  </a-card>
</template>

<script>
import QuartzJobModal from './modules/QuartzJobModal'
import { getAction } from '@/api/manage'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import JEllipsis from '@/components/jeecg/JEllipsis'

export default {
  name: 'QuartzJobList',
  mixins: [JeecgListMixin],
  components: {
    QuartzJobModal,
    JEllipsis
  },
  data() {
    return {
      description: '定时任务在线管理',
      // 查询条件
      queryParam: {},
      // 表头
      columns: [
        // {
        //   title: '#',
        //   dataIndex: '',
        //   key: 'rowIndex',
        //   width: 60,
        //   align: 'center',
        //   customRender: function(t, r, index) {
        //     return parseInt(index) + 1
        //   }
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'left',
          // width: 180,
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('任务类名'),
          align: 'center',
          dataIndex: 'jobClassName',
          sorter: true
          /*            customRender:function (text) {
              return "*"+text.substring(9,text.length);
            } */
        },
        {
          title: this.$t('cron表达式'),
          align: 'center',
          // width: 150,
          dataIndex: 'cronExpression'
        },
        {
          title: this.$t('参数'),
          align: 'center',
          // width: 150,
          dataIndex: 'parameter',
          scopedSlots: { customRender: 'parameterRender' }
        },
        {
          title: this.$t('描述'),
          align: 'center',
          // width: 250,
          dataIndex: 'description',
          scopedSlots: { customRender: 'description' }
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status',
          scopedSlots: { customRender: 'customRenderStatus' },
          filterMultiple: false,
          filters: [
            { text: this.$t('已启动'), value: '0' },
            { text: this.$t('已暂停'), value: '-1' }
          ]
        },
        {
          title: '任务类型',
          align: 'center',
          dataIndex: 'taskType',
          customRender: (text) => {
            if (!text) return '普通任务'
            const typeMap = {
              'DEMAND_FORECAST': '需求预测',
              'STOCK_HEALTH': '库存健康度分析',
              'STOCK_WARNING': '库存预警检查',
              'AUTO_REPLENISH': '自动补货'
            }
            return typeMap[text] || text
          }
        }
      ],
      url: {
        list: '/sys/quartzJob/list',
        delete: '/sys/quartzJob/delete',
        deleteBatch: '/sys/quartzJob/deleteBatch',
        pause: '/sys/quartzJob/pause',
        resume: '/sys/quartzJob/resume',
        exportXlsUrl: 'sys/quartzJob/exportXls',
        importExcelUrl: 'sys/quartzJob/importExcel',
        execute: 'sys/quartzJob/execute'
      }
    }
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },

  methods: {
    // 筛选需要重写handleTableChange
    handleTableChange(pagination, filters, sorter) {
      // 分页、排序、筛选变化时触发
      // TODO 筛选
      if (Object.keys(sorter).length > 0) {
        this.isorter.column = sorter.field
        this.isorter.order = sorter.order == 'ascend' ? 'asc' : 'desc'
      }
      // 这种筛选方式只支持单选
      if (filters.status) {
        this.filters.status = filters.status[0]
      }
      this.ipagination = pagination
      this.loadData()
    },
    /**
     * 添加自动化任务模板
     */
    addAutoTaskTemplate() {
      const { Modal, message } = require('ant-design-vue')
      const self = this
      
      Modal.confirm({
        title: this.$t('选择自动化任务模板'),
        content: '请选择要添加的自动化任务类型',
        okText: '确认添加',
        cancelText: '取消',
        onOk: () => {
          // 打开新增页面，预填充模板数据
          self.handleAdd()
          message.success(this.$t('请在弹窗中配置任务参数'))
        }
      })
    },
    pauseJob: function(record) {
      const that = this
      // 暂停定时任务
      this.$confirm({
        title: this.$t('确认暂停'),
        content: this.$t('是否暂停选中任务?'),
        onOk: function() {
          getAction(that.url.pause, { id: record.id }).then(res => {
            if (res.success) {
              that.$message.success(res.message)
              that.loadData()
              that.onClearSelected()
            } else {
              that.$message.warning(res.message)
            }
          })
        }
      })
    },
    resumeJob: function(record) {
      const that = this
      // 恢复定时任务
      this.$confirm({
        title: this.$t('确认启动'),
        content: this.$t('是否启动选中任务?'),
        onOk: function() {
          getAction(that.url.resume, { id: record.id }).then(res => {
            if (res.success) {
              that.$message.success(res.message)
              that.loadData()
              that.onClearSelected()
            } else {
              that.$message.warning(res.message)
            }
          })
        }
      })
    },
    executeImmediately(record) {
      const that = this
      // 立即执行定时任务
      this.$confirm({
        title: this.$t('确认提示'),
        content: this.$t('是否立即执行任务?'),
        onOk: function() {
          getAction(that.url.execute, { id: record.id }).then(res => {
            if (res.success) {
              that.$message.success(res.message)
              that.loadData()
              that.onClearSelected()
            } else {
              that.$message.warning(res.message)
            }
          })
        }
      })
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
<style>
.language-box2-langValue6{
  min-width: auto;
  width: 220px !important;
}
</style>
