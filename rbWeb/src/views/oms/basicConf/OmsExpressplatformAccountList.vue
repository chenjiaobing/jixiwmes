<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item label="快递平台">
              <j-dict-select-tag v-model="queryParam.omsExpressCode" placeholder="请选择快递平台" dictCode="delivery_platform"/>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item label="账号">
              <a-input placeholder="请输入账号" v-model="queryParam.omsExpressAccount"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item label="账号类型">
              <a-input placeholder="请输入账号类型" v-model="queryParam.omsAccountType"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="appkey">
                <a-input placeholder="请输入appkey" v-model="queryParam.omsAppkey"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="appsecret">
                <a-input placeholder="请输入appsecret" v-model="queryParam.omsAppsecret"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="到期日">
                <j-date v-model="queryParam.omsDueDate" :placeholder="$t('请选择到期日')" />
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="责任人">
                <a-input placeholder="请输入责任人" v-model="queryParam.omsDutyOfficer"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="联系方式">
                <a-input placeholder="请输入联系方式" v-model="queryParam.omsExpressTel"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="所属客户编码">
                <a-input placeholder="请输入所属客户编码" v-model="queryParam.omsCustomerCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="所属客户">
                <a-input placeholder="请输入所属客户" v-model="queryParam.omsCustomerName"></a-input>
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
      <a-button
        type="primary"
        icon="download"
        @click="handleExportXls('oms_expressplatform_account')"
      >{{ $t('导出') }}</a-button>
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

    <oms-expressplatform-account-modal ref="modalForm" @ok="modalFormOk"></oms-expressplatform-account-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OmsExpressplatformAccountModal from './modules/OmsExpressplatformAccountModal'

export default {
  name: 'OmsExpressplatformAccountList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    OmsExpressplatformAccountModal
  },
  data() {
    return {
      description: 'oms_expressplatform_account管理页面',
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
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          width: 147,
          scopedSlots: { customRender: 'action' }
        },
        {
          title: '快递平台',
          align: 'center',
          dataIndex: 'omsExpressCode'
        },
        {
          title: '账号',
          align: 'center',
          dataIndex: 'omsExpressAccount'
        },
        {
          title: '账号类型',
          align: 'center',
          dataIndex: 'omsAccountType'
        },
        // {
        //   title: 'appkey',
        //   align: 'center',
        //   dataIndex: 'omsAppkey'
        // },
        // {
        //   title: 'appsecret',
        //   align: 'center',
        //   dataIndex: 'omsAppsecret'
        // },
        {
          title: '到期日',
          align: 'center',
          dataIndex: 'omsDueDate'
        },
        {
          title: '责任人',
          align: 'center',
          dataIndex: 'omsDutyOfficer'
        },
        {
          title: '联系方式',
          align: 'center',
          dataIndex: 'omsExpressTel'
        },
        // {
        //   title: '所属客户编码',
        //   align: 'center',
        //   dataIndex: 'omsCustomerCode'
        // },
        // {
        //   title: '所属客户',
        //   align: 'center',
        //   dataIndex: 'omsCustomerName'
        // },
        {
          title: '折扣率%',
          align: 'center',
          dataIndex: 'omsDiscountRate'
        },
        {
          title: '取整规则',
          align: 'center',
          dataIndex: 'omsRoundingRule'
        }
        // {
        //   title: '身份认证IP',
        //   align: 'center',
        //   dataIndex: 'omsTokenUrl'
        // },
        // {
        //   title: '地址验证IP',
        //   align: 'center',
        //   dataIndex: 'omsAddrUrl'
        // },
        // {
        //   title: '请求头认证参数',
        //   align: 'center',
        //   dataIndex: 'omsGrantType'
        // },
        // {
        //   title: '下单地址IP',
        //   align: 'center',
        //   dataIndex: 'omsPickupUrl'
        // },
      ],
      url: {
        list: '/jeeoms/omsExpressplatformAccount/list',
        delete: '/jeeoms/omsExpressplatformAccount/delete',
        deleteBatch: '/jeeoms/omsExpressplatformAccount/deleteBatch',
        exportXlsUrl: '/jeeoms/omsExpressplatformAccount/exportXls',
        importExcelUrl: 'jeeoms/omsExpressplatformAccount/importExcel'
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
      fieldList.push({ type: 'string', value: 'omsExpressCode', text: '快递平台', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsExpressAccount', text: '账号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsAccountType', text: '账号类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsAppkey', text: 'appkey', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsAppsecret', text: 'appsecret', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsDueDate', text: '到期日', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsDutyOfficer', text: '责任人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsExpressTel', text: '联系方式', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsCustomerCode', text: '所属客户编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsCustomerName', text: '所属客户', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
