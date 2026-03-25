<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="AGV小车号">
              <a-input placeholder="请输入AGV小车号" v-model="queryParam.agvCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="MES计划号">
              <a-input placeholder="请输入MES计划号" v-model="queryParam.mesNo"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="料车号">
                <a-input placeholder="请输入料车号" v-model="queryParam.lcNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="料车名称">
                <a-input placeholder="请输入料车名称" v-model="queryParam.lcName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="出库单号">
                <a-input placeholder="请输入出库单号" v-model="queryParam.omNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="VIN号">
                <a-input placeholder="请输入VIN号" v-model="queryParam.vin"></a-input>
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
      <a-button type="primary" icon="download" @click="handleExportXls('AGV小车绑定表')">导出</a-button>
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
        headingCode="SpsBindingAgvList"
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
          <a-popconfirm title="确定完成任务吗?" @confirm="() => handelStop(record.id)" v-if="record.status != 'ywc'">
            <a>完成任务</a>
          </a-popconfirm>
          <!-- <a-divider type="vertical" />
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
          </a-dropdown> -->
        </span>

      </e-table>
    </div>

    <sps-binding-agv-modal ref="modalForm" @ok="modalFormOk"></sps-binding-agv-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import SpsBindingAgvModal from './modules/SpsBindingAgvModal'
  import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
  import { getAction } from '@/api/manage'

  export default {
    name: 'SpsBindingAgvList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      SpsBindingAgvModal
    },
    data () {
      return {
        description: 'AGV小车绑定表管理页面',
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
            title: '线路',
            align: 'center',
            dataIndex: 'belongLine'
          },
          {
            title: 'AGV小车号',
            align: 'center',
            dataIndex: 'agvCode'
          },
          {
            title: 'MES计划号',
            align: 'center',
            dataIndex: 'mesNo'
          },
          {
            title: '料车号',
            align: 'center',
            dataIndex: 'lcNo'
          },
          {
            title: '料车名称',
            align: 'center',
            dataIndex: 'lcName'
          },
          {
            title: '出库单号',
            align: 'center',
            dataIndex: 'omNo'
          },
          {
            title: 'VIN号',
            align: 'center',
            dataIndex: 'vin'
          },
          {
            title: '当前站点',
            align: 'center',
            dataIndex: 'attr1'
          },
          {
            title: '状态',
            align: 'center',
            dataIndex: 'status_dictText'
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
          list: '/sps/spsBindingAgv/list',
          delete: '/sps/spsBindingAgv/delete',
          deleteBatch: '/sps/spsBindingAgv/deleteBatch',
          exportXlsUrl: '/sps/spsBindingAgv/exportXls',
          importExcelUrl: 'sps/spsBindingAgv/importExcel'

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
      handelStop(id) {
        getAction('/sps/spsBindingAgv/handelStop', {
          id
        }).then(res => {
          if (res.success) {
            this.loadData()
            this.$message.success(res.message)
          } else {
            this.$message.warning(res.message)
          }
        })
      },
      getSuperFieldList() {
        const fieldList = []
        fieldList.push({ type: 'string', value: 'agvCode', text: 'AGV小车号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'mesNo', text: 'MES计划号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'lcNo', text: '料车号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'lcName', text: '料车名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'omNo', text: '出库单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'vin', text: 'VIN号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'stationName', text: '站点编号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: 'binding_agv_status' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
