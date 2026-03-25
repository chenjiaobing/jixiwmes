<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('客户编码')">
              <a-input :placeholder="$t('请输入客户编码')" v-model="queryParam.customerCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('派送单号')">
              <a-input :placeholder="$t('请输入派送单号')" v-model="queryParam.dispatchCode"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('派送类型')">
                <a-input :placeholder="$t('请输入派送类型')" v-model="queryParam.dispatchType"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收件人')">
                <a-input :placeholder="$t('请输入收件人')" v-model="queryParam.acceptMan"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收件人省份')">
                <a-input :placeholder="$t('请输入收件人省份')" v-model="queryParam.acceptManProvince"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收件人详细地址')">
                <a-input :placeholder="$t('请输入收件人详细地址')" v-model="queryParam.acceptManAddress"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收件人城市')">
                <a-input :placeholder="$t('请输入收件人城市')" v-model="queryParam.acceptManCity"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收件人区县')">
                <a-input :placeholder="$t('请输入收件人区县')" v-model="queryParam.acceptManCounty"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收件人电话')">
                <a-input :placeholder="$t('请输入收件人电话')" v-model="queryParam.acceptManPhone"></a-input>
              </a-form-item>
            </a-col> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.customerName"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('提派时间')">
                <a-input :placeholder="$t('请输入提派时间')" v-model="queryParam.dispatchDate"></a-input>
              </a-form-item>
            </a-col> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('派送司机名称')">
                <a-input :placeholder="$t('请输入派送司机名称')" v-model="queryParam.driverName"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('派送司机电话')">
                <a-input :placeholder="$t('请输入派送司机电话')" v-model="queryParam.driverPhone"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('自提时间')">
                <a-input :placeholder="$t('请输入自提时间')" v-model="queryParam.ladingDate"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('自提证件号')">
                <a-input :placeholder="$t('请输入自提证件号')" v-model="queryParam.ladingIdcard"></a-input>
              </a-form-item>
            </a-col> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('自提人姓名')">
                <a-input :placeholder="$t('请输入自提人姓名')" v-model="queryParam.ladingMan"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('自提人电话')">
                <a-input :placeholder="$t('请输入自提人电话')" v-model="queryParam.ladingManPhone"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('车牌号')">
                <a-input :placeholder="$t('请输入车牌号')" v-model="queryParam.truckCode"></a-input>
              </a-form-item>
            </a-col> -->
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
      <a-button type="primary" icon="download" @click="handleExportXls('busi_lading_order')">{{ $t('导出') }}</a-button>
      <!-- <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload> -->
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
           <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BusiLadingOrderList"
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
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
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

      </e-table>
    </div>

    <busi-lading-order-modal ref="modalForm" @ok="modalFormOk"></busi-lading-order-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BusiLadingOrderModal from './modules/BusiLadingOrderModal'

  export default {
    name: 'BusiLadingOrderList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      BusiLadingOrderModal
    },
    data () {
      return {
        description: 'busi_lading_order管理页面',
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

            scopedSlots: { customRender: 'action' }
          },
          {
            title: this.$t('客户编码'),
            align: 'center',
            dataIndex: 'customerCode'
          },
          {
            title: this.$t('派送单号'),
            align: 'center',
            dataIndex: 'dispatchCode'
          },
          // (1本土派送，2本土自提)
          {
            title: this.$t('类型'),
            align: 'center',
            dataIndex: 'dispatchType'
          },
          {
            title: this.$t('收件人'),
            align: 'center',
            dataIndex: 'acceptMan'
          },
          // {
          //   title:this.$t('收件人详细地址'),
          //   align:"center",
          //   dataIndex: 'acceptManAddress'
          // },
          // {
          //   title:this.$t('收件人城市'),
          //   align:"center",
          //   dataIndex: 'acceptManCity'
          // },
          // {
          //   title:this.$t('收件人区县'),
          //   align:"center",
          //   dataIndex: 'acceptManCounty'
          // },
          // {
          //   title:this.$t('收件人省份'),
          //   align:"center",
          //   dataIndex: 'acceptManProvince'
          // },
          {
            title: this.$t('收件人电话'),
            align: 'center',
            dataIndex: 'acceptManPhone'
          },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'customerName'
          },
          {
            title: this.$t('提派时间'),
            align: 'center',
            dataIndex: 'dispatchDate'
          },
          {
            title: this.$t('派送司机名称'),
            align: 'center',
            dataIndex: 'driverName'
          },
          {
            title: this.$t('派送司机电话'),
            align: 'center',
            dataIndex: 'driverPhone'
          },
          {
            title: this.$t('自提时间'),
            align: 'center',
            dataIndex: 'ladingDate'
          },
          {
            title: this.$t('自提证件号'),
            align: 'center',
            dataIndex: 'ladingIdcard'
          },
          {
            title: this.$t('自提人姓名'),
            align: 'center',
            dataIndex: 'ladingMan'
          },
          {
            title: this.$t('自提人电话'),
            align: 'center',
            dataIndex: 'ladingManPhone'
          },
          {
            title: this.$t('车牌号'),
            align: 'center',
            dataIndex: 'truckCode'
          }
        ],
        url: {
          list: '/busi/busiLadingOrder/list',
          delete: '/busi/busiLadingOrder/delete',
          deleteBatch: '/busi/busiLadingOrder/deleteBatch',
          exportXlsUrl: '/busi/busiLadingOrder/exportXls',
          importExcelUrl: 'busi/busiLadingOrder/importExcel'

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
        fieldList.push({ type: 'string', value: 'customerCode', text: '客户编码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'dispatchCode', text: '派送单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'dispatchType', text: '末端派送类型(1本土派送，2本土自提)', dictCode: '' })
        fieldList.push({ type: 'string', value: 'acceptMan', text: '收件人', dictCode: '' })
        fieldList.push({ type: 'string', value: 'acceptManAddress', text: '收件人详细地址', dictCode: '' })
        fieldList.push({ type: 'string', value: 'acceptManCity', text: '收件人城市', dictCode: '' })
        fieldList.push({ type: 'string', value: 'acceptManCounty', text: '收件人区县', dictCode: '' })
        fieldList.push({ type: 'string', value: 'acceptManPhone', text: '收件人电话', dictCode: '' })
        fieldList.push({ type: 'string', value: 'acceptManProvince', text: '收件人省份', dictCode: '' })
        fieldList.push({ type: 'string', value: 'customerName', text: '供应商名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'dispatchDate', text: '提派时间', dictCode: '' })
        fieldList.push({ type: 'string', value: 'driverName', text: '派送司机名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'driverPhone', text: '派送司机电话', dictCode: '' })
        fieldList.push({ type: 'string', value: 'ladingDate', text: '自提时间', dictCode: '' })
        fieldList.push({ type: 'string', value: 'ladingIdcard', text: '自提证件号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'ladingMan', text: '自提人姓名', dictCode: '' })
        fieldList.push({ type: 'string', value: 'ladingManPhone', text: '自提人电话', dictCode: '' })
        fieldList.push({ type: 'string', value: 'truckCode', text: '车牌号', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
