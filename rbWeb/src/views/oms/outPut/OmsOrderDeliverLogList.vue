<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('订单编号')">
              <a-input placeholder="请输入订单编号" v-model="queryParam.omsOrderCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('发货类型')">
              <a-input placeholder="请输入发货类型" v-model="queryParam.omsDeliverType"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('发货时间')">
                <a-input placeholder="请输入发货时间" v-model="queryParam.omsDeliverTime"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('发货人')">
                <a-input placeholder="请输入发货人" v-model="queryParam.omsDeliverBy"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('发货快递单号')">
                <a-input placeholder="请输入发货快递单号" v-model="queryParam.omsShipmentsTrackingNumber"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('发货快递商')">
                <a-input placeholder="请输入发货快递商" v-model="queryParam.omsShipmentsTrackingName"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' ) }}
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
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button> -->
      <a-button type="primary" icon="download" @click="handleExportXls('oms_order_deliver_log')">{{ $t('导出') }}</a-button>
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
          <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a>

          <a-divider type="vertical" /> -->
          <a-dropdown>
            <a class="ant-dropdown-link">{{ $t('更多') }} <a-icon type="down" /></a>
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

    <oms-order-deliver-log-modal ref="modalForm" @ok="modalFormOk"></oms-order-deliver-log-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OmsOrderDeliverLogModal from './modules/OmsOrderDeliverLogModal'

  export default {
    name: 'OmsOrderDeliverLogList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      OmsOrderDeliverLogModal
    },
    data () {
      return {
        description: 'oms_order_deliver_log管理页面',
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
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'left',
          width: 147,
          scopedSlots: { customRender: 'action' }
        },
          {
            title: this.$t('订单编号'),
            align: 'center',
            dataIndex: 'omsOrderCode'
          },
          {
            title: this.$t('发货类型'),
            align: 'center',
            dataIndex: 'omsDeliverType'
          },
          {
            title: this.$t('下单时间'),
            align: 'center',
            dataIndex: 'omsDeliverTime'
          },
          {
            title: this.$t('发货人'),
            align: 'center',
            dataIndex: 'omsDeliverBy'
          },
          {
            title: this.$t('发货快递单号'),
            align: 'center',
            dataIndex: 'omsShipmentsTrackingNumber'
          },
          {
            title: this.$t('发货快递商'),
            align: 'center',
            dataIndex: 'omsShipmentsTrackingName'
          },
          {
            title: this.$t('附件'),
            align: 'center',
            dataIndex: 'omsAttr1',
            scopedSlots: { customRender: 'fileSlot' }
          }
        ],
        url: {
          list: '/jeeoms/omsOrderDeliverLog/list',
          delete: '/jeeoms/omsOrderDeliverLog/delete',
          deleteBatch: '/jeeoms/omsOrderDeliverLog/deleteBatch',
          exportXlsUrl: '/jeeoms/omsOrderDeliverLog/exportXls',
          importExcelUrl: 'jeeoms/omsOrderDeliverLog/importExcel'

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
        fieldList.push({ type: 'string', value: 'omsOrderCode', text: '订单编号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'omsDeliverType', text: '发货类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'omsDeliverTime', text: '发货时间', dictCode: '' })
        fieldList.push({ type: 'string', value: 'omsDeliverBy', text: '发货人', dictCode: '' })
        fieldList.push({ type: 'string', value: 'omsShipmentsTrackingNumber', text: '发货快递单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'omsShipmentsTrackingName', text: '发货快递商', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
