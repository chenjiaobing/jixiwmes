<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="任务单号">
              <a-input placeholder="请输入任务单号" v-model="queryParam.taskNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="任务类型">
              <a-input placeholder="请输入任务类型" v-model="queryParam.taskType"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('盛具任务')">{{ $t('导出') }}</a-button>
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
        headingCode="OtContTaskList"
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

    <ot-cont-task-modal ref="modalForm" @ok="modalFormOk"></ot-cont-task-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OtContTaskModal from './modules/OtContTaskModal'

  export default {
    name: 'OtContTaskList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      OtContTaskModal
    },
    data () {
      return {
        description: '盛具任务管理页面',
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
            title: '关联单号',
            align: 'center',
            dataIndex: 'linkNo'
          },
          {
            title: '关联类型',
            align: 'center',
            dataIndex: 'linkType'
          },
          {
            title: '关联行项目号',
            align: 'center',
            dataIndex: 'linkLineItemNo'
          },
          {
            title: '请求人',
            align: 'center',
            dataIndex: 'reqUser'
          },
          {
            title: '请求人名称',
            align: 'center',
            dataIndex: 'reqUserName'
          },
          {
            title: '操作人',
            align: 'center',
            dataIndex: 'operUser'
          },
          {
            title: '操作人名称',
            align: 'center',
            dataIndex: 'operUserName'
          },
          {
            title: '盛具类型',
            align: 'center',
            dataIndex: 'containerType'
          },
          {
            title: '任务数量',
            align: 'center',
            dataIndex: 'taskNum'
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
            dataIndex: 'tarStorage'
          },
          {
            title: '状态',
            align: 'center',
            dataIndex: 'status'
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
          }
        ],
        url: {
          list: '/ot/otContTask/list',
          delete: '/ot/otContTask/delete',
          deleteBatch: '/ot/otContTask/deleteBatch',
          exportXlsUrl: '/ot/otContTask/exportXls',
          importExcelUrl: 'ot/otContTask/importExcel'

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
        fieldList.push({ type: 'string', value: 'taskNo', text: '任务单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'taskType', text: '任务类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'itemTaskNo', text: '子任务单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'itemTaskType', text: '子任务类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkLineItemNo', text: '关联行项目号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'reqUser', text: '请求人', dictCode: '' })
        fieldList.push({ type: 'string', value: 'reqUserName', text: '请求人名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'operUser', text: '操作人', dictCode: '' })
        fieldList.push({ type: 'string', value: 'operUserName', text: '操作人名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'containerType', text: '盛具类型', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'taskNum', text: '任务数量', dictCode: '' })
        fieldList.push({ type: 'string', value: 'sourceType', text: '源类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'sourceStorage', text: '源仓位', dictCode: '' })
        fieldList.push({ type: 'string', value: 'tarType', text: '目标类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'tarStorage', text: '目标仓位', dictCode: '' })
        fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
