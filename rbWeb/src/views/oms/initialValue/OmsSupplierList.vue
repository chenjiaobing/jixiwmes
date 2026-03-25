<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item label="供应商代码">
              <a-input placeholder="请输入供应商代码" v-model="queryParam.omsSupCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item label="供应商名称">
              <a-input placeholder="请输入供应商名称" v-model="queryParam.omsSupName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item label="企业代码">
              <a-input placeholder="请输入企业代码" v-model="queryParam.omsEnterpriseCode"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="企业名称">
                <a-input placeholder="请输入企业名称" v-model="queryParam.omsEnterpriseName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="所属行业">
                <a-input placeholder="请输入所属行业" v-model="queryParam.omsIndustryInvolved"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="首签日期">
                <a-input placeholder="请输入首签日期" v-model="queryParam.omsFirstSign"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="终止合作时间">
                <a-input placeholder="请输入终止合作时间" v-model="queryParam.omsTerminationTime"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="地址">
                <a-input placeholder="请输入地址" v-model="queryParam.omsAddress"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="电话">
                <a-input placeholder="请输入电话" v-model="queryParam.omsSupTel"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="Email地址">
                <a-input placeholder="请输入Email地址" v-model="queryParam.omsSupEmail"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' ) }}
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
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('oms_supplier')">{{ $t('导出') }}</a-button>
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
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />{{ $t('删除') }}
          </a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px">
          批量操作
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
          >{{ $t('下载') }}</a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">
              更多
              <a-icon type="down" />
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{ $t('删除') }}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>
      </a-table>
    </div>

    <oms-supplier-modal ref="modalForm" @ok="modalFormOk"></oms-supplier-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OmsSupplierModal from './modules/OmsSupplierModal'

export default {
  name: 'OmsSupplierList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    OmsSupplierModal
  },
  data() {
    return {
      description: 'oms_supplier管理页面',
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function(t, r, index) {
            return parseInt(index) + 1
          }
        },
        {
          title: '供应商代码',
          align: 'center',
          dataIndex: 'omsSupCode'
        },
        {
          title: '供应商名称',
          align: 'center',
          dataIndex: 'omsSupName'
        },
        {
          title: '企业代码',
          align: 'center',
          dataIndex: 'omsEnterpriseCode'
        },
        {
          title: '企业名称',
          align: 'center',
          dataIndex: 'omsEnterpriseName'
        },
        {
          title: '所属行业',
          align: 'center',
          dataIndex: 'omsIndustryInvolved'
        },
        {
          title: '首签日期',
          align: 'center',
          dataIndex: 'omsFirstSign'
        },
        {
          title: '终止合作时间',
          align: 'center',
          dataIndex: 'omsTerminationTime'
        },
        {
          title: '地址',
          align: 'center',
          dataIndex: 'omsAddress'
        },
        {
          title: '电话',
          align: 'center',
          dataIndex: 'omsSupTel'
        },
        {
          title: 'Email地址',
          align: 'center',
          dataIndex: 'omsSupEmail'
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
        list: '/jeeoms/omsSupplier/list',
        delete: '/jeeoms/omsSupplier/delete',
        deleteBatch: '/jeeoms/omsSupplier/deleteBatch',
        exportXlsUrl: '/jeeoms/omsSupplier/exportXls',
        importExcelUrl: 'jeeoms/omsSupplier/importExcel'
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
    initDictConfig() {},
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'omsSupCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsSupName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsEnterpriseCode', text: '企业代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsEnterpriseName', text: '企业名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsIndustryInvolved', text: '所属行业', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsFirstSign', text: '首签日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsTerminationTime', text: '终止合作时间', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsAddress', text: '地址', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsSupTel', text: '电话', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsSupEmail', text: 'Email地址', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
