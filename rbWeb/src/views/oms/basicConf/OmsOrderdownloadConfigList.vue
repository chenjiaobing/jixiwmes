<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('平台账号')">
              <a-input :placeholder="$t('请输入平台账号')" v-model="queryParam.omsOrderplatformCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('平台类型')">
              <a-input :placeholder="$t('请输入平台类型')" v-model="queryParam.omsOrderplatformType"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('转换方法')">
              <a-input :placeholder="$t('请输入转换方法')" v-model="queryParam.omsConvertWay"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('订单主键字段')">
              <a-input :placeholder="$t('请输入订单主键字段')" v-model="queryParam.omsOrderId"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('主键重复是否覆盖')">
              <a-input :placeholder="$t('请输入主键重复是否覆盖')" v-model="queryParam.omsKeyOverwrites"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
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
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button
        type="primary"
        icon="download"
        @click="handleExportXls('oms_orderdownload_config')"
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

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :scroll="{x:true}"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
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
              {{ $t('更多') }}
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

    <oms-orderdownload-config-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OmsOrderdownloadConfigModal from './modules/OmsOrderdownloadConfigModal'
import '@/assets/less/TableExpand.less'

export default {
  name: 'OmsOrderdownloadConfigList',
  mixins: [JeecgListMixin],
  components: {
    OmsOrderdownloadConfigModal
  },
  data() {
    return {
      description: 'oms_orderdownload_config管理页面',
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
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'left',
          width: 147,
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('平台账号'),
          align: 'center',
          dataIndex: 'omsOrderplatformCode'
        },
        {
          title: this.$t('平台类型'),
          align: 'center',
          dataIndex: 'omsOrderplatformType'
        },
        {
          title: this.$t('主表名'),
          align: 'center',
          dataIndex: 'primarySurface'
        },
        {
          title: this.$t('子表名'),
          align: 'center',
          dataIndex: 'sonSurface'
        },
        {
          title: this.$t('转换方法'),
          align: 'center',
          dataIndex: 'omsConvertWay'
        },
        {
          title: this.$t('订单主键字段'),
          align: 'center',
          dataIndex: 'omsOrderId'
        },
        {
          title: this.$t('主键重复是否覆盖'),
          align: 'center',
          dataIndex: 'omsKeyOverwrites'
        }
      ],
      url: {
        list: '/base/omsOrderdownloadConfig/list',
        delete: '/base/omsOrderdownloadConfig/delete',
        deleteBatch: '/base/omsOrderdownloadConfig/deleteBatch',
        exportXlsUrl: '/base/omsOrderdownloadConfig/exportXls',
        importExcelUrl: 'base/omsOrderdownloadConfig/importExcel'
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
      fieldList.push({ type: 'string', value: 'omsOrderplatformCode', text: '平台账号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsOrderplatformType', text: '平台类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsConvertWay', text: '转换方法', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsOrderId', text: '订单主键字段', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsKeyOverwrites', text: '主键重复是否覆盖', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
