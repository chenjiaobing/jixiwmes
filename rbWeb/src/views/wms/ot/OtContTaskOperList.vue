<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="处理单号">
              <a-input placeholder="请输入处理单号" v-model="queryParam.operTaskNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="处理子单号">
              <a-input placeholder="请输入处理子单号" v-model="queryParam.operITaskNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="盛具ID">
              <a-input placeholder="请输入盛具ID" v-model="queryParam.containerId"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="盛具编码">
                <a-input placeholder="请输入盛具编码" v-model="queryParam.containerCode"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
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
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('盛具任务-任务处理表')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{ $t('删除') }}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> {{ $t('批量操作') }} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="OtContTaskOperList"
        ref="table"
        size="middle"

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
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            {{ $t('下载') }}
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

          <a-divider type="vertical" />
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">{{$t('详情')}}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown> -->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </span>

      </e-table>
    </div>

    <ot-cont-task-oper-modal ref="modalForm" @ok="modalFormOk"></ot-cont-task-oper-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OtContTaskOperModal from './modules/OtContTaskOperModal'

  export default {
    name: 'OtContTaskOperList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      OtContTaskOperModal
    },
    data () {
      return {
        description: '盛具任务-任务处理表管理页面',
        // 表头
        columns: [
          // {
          //   title: '#',
          //   dataIndex: '',
          //   key:'rowIndex',
          //   width:60,
          //   align:"center",
          //   customRender:function (t,r,index) {
          //     return parseInt(index)+1;
          //   }
          // },
          {
            title: '操作',
            dataIndex: 'action',
            align: 'center',

            scopedSlots: { customRender: 'action' }
          },
          {
            title: '处理单号',
            align: 'center',
            dataIndex: 'operTaskNo'
          },
          {
            title: '处理子单号',
            align: 'center',
            dataIndex: 'operITaskNo'
          },
          {
            title: '盛具ID',
            align: 'center',
            dataIndex: 'containerId'
          },
          {
            title: '盛具编码',
            align: 'center',
            dataIndex: 'containerCode'
          },
          {
            title: '任务数量',
            align: 'center',
            dataIndex: 'taskNum'
          },
          {
            title: '任务单号',
            align: 'center',
            dataIndex: 'taskNo'
          },
          {
            title: '任务类型',
            align: 'center',
            dataIndex: 'taskType'
          },
          {
            title: '子任务单号',
            align: 'center',
            dataIndex: 'itemTaskNo'
          },
          {
            title: '子任务类型',
            align: 'center',
            dataIndex: 'itemTaskType'
          },
          {
            title: '源类型',
            align: 'center',
            dataIndex: 'sourceType'
          },
          {
            title: '源仓位',
            align: 'center',
            dataIndex: 'sourceStorage'
          },
          {
            title: '目标类型',
            align: 'center',
            dataIndex: 'tarType'
          },
          {
            title: '目标仓位',
            align: 'center',
            dataIndex: 'bakTime'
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
            title: '备注',
            align: 'center',
            dataIndex: 'remark'
          }
        ],
        url: {
          list: '/ot/otContTaskOper/list',
          delete: '/ot/otContTaskOper/delete',
          deleteBatch: '/ot/otContTaskOper/deleteBatch',
          exportXlsUrl: '/ot/otContTaskOper/exportXls',
          importExcelUrl: 'ot/otContTaskOper/importExcel'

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
        fieldList.push({ type: 'string', value: 'operTaskNo', text: '处理单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'operITaskNo', text: '处理子单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'containerId', text: '盛具ID', dictCode: '' })
        fieldList.push({ type: 'string', value: 'containerCode', text: '盛具编码', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'taskNum', text: '任务数量', dictCode: '' })
        fieldList.push({ type: 'popup', value: 'taskNo', text: '任务单号', popup: { code: 'ot_cont_task', field: 'task_no', orgFields: 'task_no', destFields: 'taskNo' } })
        fieldList.push({ type: 'string', value: 'taskType', text: '任务类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'itemTaskNo', text: '子任务单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'itemTaskType', text: '子任务类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'sourceType', text: '源类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'sourceStorage', text: '源仓位', dictCode: '' })
        fieldList.push({ type: 'string', value: 'tarType', text: '目标类型', dictCode: '' })
        fieldList.push({ type: 'datetime', value: 'bakTime', text: '目标仓位' })
        fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
