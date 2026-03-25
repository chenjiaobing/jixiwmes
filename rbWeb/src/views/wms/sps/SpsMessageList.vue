<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="接口路径">
              <a-input placeholder="请输入接口路径" v-model="queryParam.interfacePath"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="任务类型">
              <a-input placeholder="请输入任务类型" v-model="queryParam.mainTaskType"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="AGV小车号">
                <a-input placeholder="请输入AGV小车号" v-model="queryParam.agvCode"></a-input>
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
      <a-button type="primary" icon="download" @click="handleExportXls('sps通知表')">导出</a-button>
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

      <e-table
        headingCode="SpsMessageList"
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

      </e-table>
    </div>

    <sps-message-modal ref="modalForm" @ok="modalFormOk"></sps-message-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import SpsMessageModal from './modules/SpsMessageModal'

  export default {
    name: 'SpsMessageList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      SpsMessageModal
    },
    data () {
      return {
        description: 'sps通知表管理页面',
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
            title: '接口路径',
            align: 'center',
            dataIndex: 'interfacePath'
          },
          {
            title: '任务编码',
            align: 'center',
            dataIndex: 'taskCode'
          },
          {
            title: '任务类型',
            align: 'center',
            dataIndex: 'mainTaskType'
          },
          {
            title: 'AGV小车号',
            align: 'center',
            dataIndex: 'agvCode'
          },
          {
            title: 'AGV绑定的产品编号',
            align: 'center',
            dataIndex: 'productCode'
          },
          {
            title: '产品类型',
            align: 'center',
            dataIndex: 'productType'
          },
          {
            title: '绑定/解绑',
            align: 'center',
            dataIndex: 'bindingType'
          },
          {
            title: '放行类型',
            align: 'center',
            dataIndex: 'releaseType'
          },
          {
            title: '站点编号',
            align: 'center',
            dataIndex: 'stationName'
          },
          {
            title: '放行的目标站点',
            align: 'center',
            dataIndex: 'targetstation'
          },
          {
            title: '小车当前地标',
            align: 'center',
            dataIndex: 'currentNodeCode'
          },
          {
            title: '任务线路',
            align: 'center',
            dataIndex: 'taskLine'
          },
          {
            title: 'AGV到站时间',
            align: 'center',
            dataIndex: 'time'
          },
          {
            title: '请求内容',
            align: 'center',
            dataIndex: 'jsonContent'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align: 'center',
            fixed: 'right',

            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: '/sps/spsMessage/list',
          delete: '/sps/spsMessage/delete',
          deleteBatch: '/sps/spsMessage/deleteBatch',
          exportXlsUrl: '/sps/spsMessage/exportXls',
          importExcelUrl: 'sps/spsMessage/importExcel'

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
        fieldList.push({ type: 'string', value: 'interfacePath', text: '接口路径', dictCode: '' })
        fieldList.push({ type: 'string', value: 'taskCode', text: '任务编码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'mainTaskType', text: '任务类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'agvCode', text: 'AGV小车号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'productCode', text: 'AGV绑定的产品编号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'productType', text: '产品类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'bindingType', text: '绑定/解绑', dictCode: '' })
        fieldList.push({ type: 'string', value: 'releaseType', text: '放行类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'stationName', text: '站点编号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'targetstation', text: '放行的目标站点', dictCode: '' })
        fieldList.push({ type: 'string', value: 'currentNodeCode', text: '小车当前地标', dictCode: '' })
        fieldList.push({ type: 'string', value: 'taskLine', text: '任务线路', dictCode: '' })
        fieldList.push({ type: 'datetime', value: 'time', text: 'AGV到站时间' })
        fieldList.push({ type: 'Text', value: 'jsonContent', text: '请求内容', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
