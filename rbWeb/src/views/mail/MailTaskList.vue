<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="任务代码">
              <a-input placeholder="请输入任务代码" v-model="queryParam.teskCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="任务名称">
              <a-input placeholder="请输入任务名称" v-model="queryParam.taskName"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="接收邮箱">
                <a-input placeholder="请输入接收邮箱" v-model="queryParam.toMail"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="任务分组">
                <a-input placeholder="请输入任务分组" v-model="queryParam.taskGroup"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('邮箱任务表')">导出</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        :scroll="{x:true}"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">详情</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <mail-task-modal ref="modalForm" @ok="modalFormOk"></mail-task-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MailTaskModal from './modules/MailTaskModal'
  import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'

  export default {
    name: 'MailTaskList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      MailTaskModal
    },
    data () {
      return {
        description: '邮箱任务表管理页面',
        // 表头
        columns: [
          {
            title: '#',
            dataIndex: '',
            key: 'rowIndex',
            width: 60,
            align: 'center',
            customRender: function (t, r, index) {
              return parseInt(index) + 1
            }
          },
          {
            title: '任务代码',
            align: 'center',
            dataIndex: 'teskCode'
          },
          {
            title: '任务名称',
            align: 'center',
            dataIndex: 'taskName'
          },
          {
            title: '是否在线报表',
            align: 'center',
            dataIndex: 'isOnline_dictText'
          },
          {
            title: '报表id',
            align: 'center',
            dataIndex: 'reportId'
          },
          {
            title: '附件导出链接',
            align: 'center',
            dataIndex: 'linkUrl'
          },
          {
            title: '邮件标题',
            align: 'center',
            dataIndex: 'mailTitle'
          },
          {
            title: '邮件内容',
            align: 'center',
            dataIndex: 'mailContent'
          },
          {
            title: '参数',
            align: 'center',
            dataIndex: 'params'
          },
          {
            title: '附件名称',
            align: 'center',
            dataIndex: 'attachName'
          },
          {
            title: '接收邮箱',
            align: 'center',
            dataIndex: 'toMail'
          },
          {
            title: '抄送邮箱',
            align: 'center',
            dataIndex: 'ccMail'
          },
          {
            title: '是否启用',
            align: 'center',
            dataIndex: 'isAble_dictText'
          },
          {
            title: '任务分组',
            align: 'center',
            dataIndex: 'taskGroup'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align: 'center',
            fixed: 'right',
            width: 147,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: '/sys/mailTask/list',
          delete: '/sys/mailTask/delete',
          deleteBatch: '/sys/mailTask/deleteBatch',
          exportXlsUrl: '/sys/mailTask/exportXls',
          importExcelUrl: 'sys/mailTask/importExcel'

        },
        dictOptions: {},
        superFieldList: []
      }
    },
    created() {
    this.getSuperFieldList()
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
      }
    },
    methods: {
      initDictConfig() {
      },
      getSuperFieldList() {
        const fieldList = []
        fieldList.push({ type: 'string', value: 'teskCode', text: '任务代码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'taskName', text: '任务名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'isOnline', text: '是否在线报表', dictCode: 'yn' })
        fieldList.push({ type: 'string', value: 'reportId', text: '报表id', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkUrl', text: '附件导出链接', dictCode: '' })
        fieldList.push({ type: 'string', value: 'mailTitle', text: '邮件标题', dictCode: '' })
        fieldList.push({ type: 'string', value: 'mailContent', text: '邮件内容', dictCode: '' })
        fieldList.push({ type: 'string', value: 'params', text: '参数', dictCode: '' })
        fieldList.push({ type: 'string', value: 'attachName', text: '附件名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'toMail', text: '接收邮箱', dictCode: '' })
        fieldList.push({ type: 'string', value: 'ccMail', text: '抄送邮箱', dictCode: '' })
        fieldList.push({ type: 'string', value: 'isAble', text: '是否启用', dictCode: 'yn' })
        fieldList.push({ type: 'string', value: 'taskGroup', text: '任务分组', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
