<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <!-- <j-popup
                :placeholder="$t('请选择供应商代码')"
                v-model="queryParam.supplyNo"
                code="base_supply"
                org-fields="supply_no,supply_zh_name"
                dest-fields="supply_no,supply_zh_name"
                :field="getPopupField('supply_no,supply_zh_name')"
                :multi="true"
              /> -->
              <a-input v-model="queryParam.supplyNo" :placeholder="$t('请输入供应商代码')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('中文名称')">
              <a-input v-model="queryParam.supplyZhName" :placeholder="$t('请输入中文名称')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{ $t('查询') }}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{ $t('重置') }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" icon="plus" @click="handleAdd">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls1('供应商签约仓位表')">{{ $t('导出主表') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls1('供应商签约仓位详细表')">{{ $t('导出附表') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入主表') }}</a-button>
      </a-upload>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl1"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入附表') }}</a-button>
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
            <a-icon type="delete" />
            <span>{{ $t('删除') }}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>{{ $t('批量操作') }}</span>
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px;">
        <template slot="message">
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600;padding: 0 4px;">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <e-table
        headingCode="BaseSupBinList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"

        :loading="loading"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :expandedRowKeys="expandedRowKeys"
        :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
        @expand="handleExpand"
        @change="handleTableChange"
      >
        <!-- 内嵌table区域 begin -->
        <template slot="expandedRowRender" slot-scope="record">
          <a-tabs tabPosition="top">
            <a-tab-pane :tab="$t('供应商固定仓位')" key="baseSupBinItem" forceRender>
              <base-sup-bin-item-sub-table :record="record" />
            </a-tab-pane>
          </a-tabs>
        </template>
        <!-- 内嵌table区域 end -->

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>

        <template slot="imgSlot" slot-scope="text">
          <div style="font-size: 12px;font-style: italic;">
            <span v-if="!text">{{ $t('无图片') }}</span>
            <img v-else :src="getImgView(text)" alt style="max-width:80px;height:25px;" />
          </div>
        </template>

        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button
            v-else
            ghost
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
          >
            <span>{{ $t('下载') }}</span>
          </a-button>
        </template>

        <template slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
          <a-divider type="vertical" />
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">
              <span>更多 <a-icon type="down"/></span>
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>-->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </template>
      </e-table>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <base-sup-bin-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseSupBinModal from './modules/BaseSupBinModal'
import BaseSupBinItemSubTable from './subTables/BaseSupBinItemSubTable'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'BaseSupBinList',
  mixins: [JeecgListMixin],
  components: {
    BaseSupBinModal,
    BaseSupBinItemSubTable,
    OperateGuidance
  },
  data() {
    return {
      description: '供应商签约仓位表列表管理页面',
      imgUrl: '',
      // 表头
      columns: [
        // {
        //   title: '#',
        //   key: 'rowIndex',
        //   width: 60,
        //   align: 'center',
        //   customRender: (t, r, index) => parseInt(index) + 1
        // },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplyNo'
        },
        {
          title: this.$t('中文名称'),
          align: 'center',
          dataIndex: 'supplyZhName'
        },
        {
          title: this.$t('签约仓位数量'),
          align: 'center',
          dataIndex: 'binSum'
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        }
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/base/baseSupBin/list',
        delete: '/base/baseSupBin/delete',
        deleteBatch: '/base/baseSupBin/deleteBatch',
        exportXlsUrl: '/base/baseSupBin/exportXls',
        importExcelUrl: '/base/baseSupBin/importExcel',
        importExcelUrl1: '/base/baseSupBin/importExcel1'
      },
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/base/BaseSupBinList').then(res => {
      console.log(res, 'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl1() {
      return window._CONFIG.domianURL + this.url.importExcelUrl1
    },
    importExcelUrl() {
      return window._CONFIG.domianURL + this.url.importExcelUrl
    }
  },
  methods: {
    handleExportXls1(type) {
      if (type == '供应商签约仓位表') {
        this.url.exportXlsUrl = '/base/baseSupBin/exportXls'
        this.handleExportXls(type)
      } else if (type == '供应商签约仓位详细表') {
        this.url.exportXlsUrl = '/base/baseSupBin/exportXls1'
        this.handleExportXls(type)
      }
    },
    initDictConfig() {},

    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({
        type: 'popup',
        value: 'supplyNo',
        text: '供应商代码',
        popup: { code: 'base_supply', field: 'supply_no', orgFields: 'supply_no', destFields: 'supply_no' }
      })
      fieldList.push({ type: 'string', value: 'supplyZhName', text: '中文名称', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'binSum', text: '签约仓位数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style lang="less">
@import '~@assets/less/common.less';
</style>
