<template>
  <a-card :bordered="false">
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="载具类型">
              <a-input v-model="queryParam.containerType" placeholder="请输入载具类型"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="载具编码">
              <a-input placeholder="请输入载具编码" v-model="queryParam.containerNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="单号">
              <a-input placeholder="请输入单号" v-model="queryParam.orderid"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="所有者名称">
                <a-input placeholder="请输入所有者名称" v-model="queryParam.ownerName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="存放区域">
                <a-input placeholder="请输入存放区域" v-model="queryParam.storageArea"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="loadData(1)" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置 </a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary"
v-has="'admin:rukuExp'"
icon="download"
@click="handleExportXls()"
        >{{ $t('导出模板') }}
      </a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('仓位定义')">导出</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeaders"
        :action="importExcelUrl"
        @change="handleImportExcels"
      >
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template v-slot:overlay>
<a-menu >
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />
            删除
          </a-menu-item>
        </a-menu>
</template>
        <a-button style="margin-left: 8px">
          批量操作
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px">
        <template v-slot:message>
          <span>已选择</span>
          <a style="font-weight: 600; padding: 0 4px">{{ selectedRowKeys.length }}</a>
          <span>项</span>
          <a style="margin-left: 24px" @click="onClearSelected">清空</a>
        </template>
      </a-alert>
      <e-table
        headingCode="BaseVehicleList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :loading="loading"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
        @change="handleTableChange"
      >
        <template v-slot:action="text, record">
<span  >
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
          <a-divider type="vertical" />
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDeletes(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </span>
</template>
      </e-table>
    </div>

    <templates-form ref="modalForm" @ok="modalFormOk"></templates-form>
  </a-card>
</template>
<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getActions, downloadFiles, deleteActions, importExcel } from '@/api/addManage'
import templatesForm from './modules/templates.vue'
import { mixinDevice } from '@/utils/mixin'

const columns = [
  {
    title: '单号',
    dataIndex: 'orderId',
    align: 'center',
  },
  {
    title: '类型',
    dataIndex: 'type',
    align: 'center',
  },
  {
    title: '客户类型',
    dataIndex: 'custType',
    align: 'center',
  },
  {
    title: '客户编码',
    dataIndex: 'custNo',
    align: 'center',
  },
  {
    title: '制单人',
    dataIndex: 'creator',
    align: 'center',
  },
  {
    title: '审核人',
    dataIndex: 'auditor',
    align: 'center',
  },
  {
    title: '审核时间',
    dataIndex: 'audiTime',
    align: 'center',
  },
  {
    title: '盛具类型',
    dataIndex: 'containerType',
    align: 'center',
  },
  {
    title: '盛具编码',
    dataIndex: 'containerNo',
    align: 'center',
  },
  {
    title: '数量',
    align: 'center',
    dataIndex: 'num',
  },
  {
    title: '盛具状态',
    align: 'center',
    dataIndex: 'containerStatus',
  },
  {
    title: '使用状态',
    align: 'center',
    dataIndex: 'status',
  },
  {
    title: '操作',
    dataIndex: 'action',
    align: 'center',
    fixed: 'right',
    scopedSlots: { customRender: 'action' },
  },
]
export default {
  name: '',
  mixins: [JeecgListMixin, mixinDevice],
  components: { templatesForm },
  data() {
    return {
      dataSource: [],
      columns,
      selectedRowKeys: [],
      url: {
        list: '/components/base-container-record/page',
        delete: '/components/base-container-record/deleteById',
        exportXlsUrl: '/components/base-container-record/downloadTemplate',
        exportUrl: '/components/base-container-record/export',
        importExcelUrl: '/components/base-container-record/import',
      },
      superFieldList: [],
    }
  },
  // 计算属性
  computed: {
    importExcelUrl() {
      return import.meta.env.VITE_APP_API_BASE_URLS + this.url.importExcelUrl
    }
  },
  watch: {},
  mounted() {
    this.loadData()
  },
  methods: {
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.queryParam //查询条件
      //   this.loading = true
      getActions(this.url.list, params).then((res) => {
        if (res.code === 200) {
          //update-begin---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
          this.dataSource = res.data.records || res.data
          if (res.data.total) {
            this.ipagination.total = res.data.total
          }
          //update-end---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    handleDeletes(id) {
      if (!this.url.delete) {
        this.$message.error(this.$t('请设置url.delete属性!'))
        return
      }
      var that = this
      deleteActions(that.url.delete, id).then((res) => {
        if (res.code === 200) {
          that.$message.success(res.message)
          that.loadData()
        } else {
          that.$message.warning(res.message)
        }
      })
    },
    // 导出 | 下载模板
    handleExportXls(type = undefined) {
      if (!type) {
        downloadFiles(this.url.exportXlsUrl, '盛具管理模板', this.queryParam)
      } else {
        downloadFiles(this.url.exportUrl, type, this.queryParam)
      }
    },

    onSelectChange(selectedRowKeys) {
      console.log('selectedRowKeys changed: ', selectedRowKeys)
      this.selectedRowKeys = selectedRowKeys
    },
  },
}
</script>
<style lang="scss" scoped></style>

