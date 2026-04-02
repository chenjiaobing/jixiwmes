<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('卷烟名称')">
              <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入卷烟名称')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('卷烟编码')">
              <a-input v-model="queryParam.goodsNo" :placeholder="$t('请输入卷烟编码')" />
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('件条形码')">
              <a-input v-model="queryParam.jBar" :placeholder="$t('请输入件条形码')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{ $t('查询') }}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{ $t('重置') }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" icon="plus" @click="handleAdd">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls1('物料资料(主)')">{{
        $t('导出物料(主)')
      }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls1('物料运输数据')">{{
        $t('导出物料仓储运输信息')
      }}</a-button>
<a-button type="primary" icon="download" @click="handleExportXls1('供应商物料信息')">{{
  $t('导出供应商物料信息')
}}</a-button>
      <!-- <a-button type="primary" icon="download" @click="handleExportXls1('全部数据')">{{$t('全部数据')}}</a-button> -->
      <!-- <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{$t('导入物料全部信息')}}</a-button>
      </a-upload> -->
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelMainUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入物料主信息') }}</a-button>
      </a-upload>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelSupUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入供应商物料信息') }}</a-button>
      </a-upload>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelTransUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入物料仓储运输信息') }}</a-button>
      </a-upload>
      <a-button @click="showModalHqhz" type="primary" v-has="'admin:hl'" icon="branches">{{ $t('获取物料信息') }}</a-button>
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

    <!-- 物料信息 -->
    <div class="hqhz">
      <a-modal :form="formhqhz" :visible="visiblehqhz" @ok="handleOkhqhz" @cancel="handleCancelhqhz" :confirm-loading='loadingHl'>
        <p>物料信息</p>
        <a-form :form="formhqhz" :label-col="labelCol" :wrapper-col="wrapperCol">
          <a-form-item label="仓库代码">
            <a-input v-model="formhqhz.WHSE_ID" id="WHSE_ID" placeholder="请输入仓库代码" />
          </a-form-item>
          <a-form-item label="卷烟编码">
            <a-input v-model="formhqhz.ITEM_ID" id="ITEM_ID" placeholder="请输入卷烟编码" />
          </a-form-item>
        </a-form>
      </a-modal>
    </div>

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px">
        <template slot="message">
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600; padding: 0 4px">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <e-table
        headingCode="HlBaseGoodsList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :scroll="{ x: true }"
        :loading="loading"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :expandedRowKeys="expandedRowKeys"
        :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
        @expand="handleExpand"
        @change="handleTableChange"
      >
        <!-- 内嵌table区域 begin -->
        <template slot="expandedRowRender" slot-scope="record">
          <a-tabs tabPosition="top" class="infoTabsTable">
            <!-- <a-tab-pane :tab="$t('物料仓储数据(子)')" key="baseGoodsStor" forceRender>
              <base-goods-stor-sub-table :record="record"/>
            </a-tab-pane>-->
            <a-tab-pane :tab="$t('供应商物料信息(子)')" key="baseGoodsSupply" forceRender>
              <base-goods-supply-sub-table :record="record" />
            </a-tab-pane>
            <!-- <a-tab-pane :tab="$t('物料转换单位(子)')" key="baseGoodsChangeUnit" forceRender>
              <base-goods-change-unit-sub-table :record="record"/>
            </a-tab-pane>-->
            <a-tab-pane :tab="$t('物料运输仓位信息(子)')" key="baseGoodsTransportStor" forceRender>
              <base-goods-transport-stor-sub-table :record="record" />
            </a-tab-pane>
          </a-tabs>
        </template>
        <!-- 内嵌table区域 end -->

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>

        <template slot="imgSlot" slot-scope="text">
          <div style="font-size: 12px; font-style: italic">
            <span v-if="!text">{{ $t('无图片') }}</span>
            <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
          </div>
        </template>

        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button v-else ghost type="primary" icon="download" size="small" @click="downloadFile(text)">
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
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </template>
      </e-table>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <base-goods-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseGoodsModal from './modules/HlBaseGoodsModal'
import BaseGoodsStorSubTable from './subTables/BaseGoodsStorSubTable'
import BaseGoodsSupplySubTable from './subTables/BaseGoodsSupplySubTable'
import BaseGoodsChangeUnitSubTable from './subTables/BaseGoodsChangeUnitSubTable'
import BaseGoodsTransportStorSubTable from './subTables/BaseGoodsTransportStorSubTable'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'HlBaseGoodsList',
  mixins: [JeecgListMixin],
  components: {
    BaseGoo
      OperateGuidance,
    BaseGoodsStorSubTable,
    BaseGoodsSupplySubTable,
    BaseGoodsChangeUnitSubTable,
    BaseGoodsTransportStorSubTable,
    OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '物料资料(主)列表管理页面',
      formhqhz: {},
      visiblehqhz: false,
      loadingHl: false,
      labelCol: {
        xs: { span: 28 },
        sm: { span: 5 },
      },
      wrapperCol: {
        xs: { span: 28 },
        sm: { span: 12 },
      },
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
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          width: 147,
          scopedSlots: { customRender: 'action' },
        },
        {
          title: this.$t('卷烟名称'),
          align: 'center',
          dataIndex: 'goodsName',
        },
        {
          title: this.$t('卷烟编码'),
          align: 'center',
          dataIndex: 'goodsNo',
        },
        {
          title: this.$t('件条形码'),
          align: 'center',
          dataIndex: 'jbar',
        },
        {
          title: this.$t('件长'),
          align: 'center',
          dataIndex: 'khlongs',
        },
        {
          title: this.$t('件宽'),
          align: 'center',
          dataIndex: 'khwidths',
        },
        {
          title: this.$t('件高'),
          align: 'center',
          dataIndex: 'khheighs',
        },
        {
          title: this.$t('件重'),
          align: 'center',
          dataIndex: 'gw',
        },
        {
          title: this.$t('剁型数量'),
          align: 'center',
          dataIndex: 'trayProp',
        },
        {
          title: this.$t('剁型代码'),
          align: 'center',
          dataIndex: 'attr1'
        },
        {
          title: this.$t('自然件条数'),
          align: 'center',
          dataIndex: 'mtrrateqty',
        },
        {
          title: this.$t('条支比率'),
          align: 'center',
          dataIndex: 'tsize',
        },
        {
          title: this.$t('件支比率'),
          align: 'center',
          dataIndex: 'jsize',
        },
        {
          title: this.$t('万支支比率'),
          align: 'center',
          dataIndex: 'wsize',
        },
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/base/baseGoods/list',
        delete: '/base/baseGoods/delete',
        deleteBatch: '/base/baseGoods/deleteBatch',
        exportXlsUrl: '/base/baseGoods/exportXls',
        importExcelUrl: '/base/baseGoods/importExcel',
        importExcelMain: '/base/baseGoods/importExcelMain',
        importExcelSup: '/base/baseGoods/importExcelSup',
        importExcelTrans: '/base/baseGoods/importExcelTrans',
      },
      superFieldList: [],
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BASE_HLBASEGOODSLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\base\HlBaseGoodsList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/base/BaseGoodsList').then((res) => {
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl
    },
    importExcelMainUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelMain
    },
    importExcelSupUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelSup
    },
    importExcelTransUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelTrans
    },
  },
  methods: {
    showModalHqhz() {
      this.visiblehqhz = true
    },
    handleOkhqhz() {
      alert()
      // 处理确定按钮点击事件
      var that = this
      let params = this.formhqhz
      postAction(`/cqwz/receive/pushStoreIn`, params).then((res) => {
        if (res.success) {
          that.$message.success(res.message)
          that.visiblehqhz = false
        } else {
          that.$message.error(res.message)
        }
      })
    },
    handleCancelhqhz() {
      // 处理取消按钮点击事件
      this.visiblehqhz = false
    },
    handleExportXls1(type) {
      if (type == '物料资料(主)') {
        this.url.exportXlsUrl = '/base/baseGoods/exportXls'
        this.handleExportXls(type)
      } else if (type == '物料运输数据') {
        this.url.exportXlsUrl = '/base/baseGoods/exportXls1'
        this.handleExportXls(type)
      } else if (type == '全部数据') {
        this.url.exportXlsUrl = '/base/baseGoods/exportXls2'
        this.handleExportXls(type)
      } else if(type == '供应商物料信息'){
        this.url.exportXlsUrl = '/base/baseGoods/exportXlssup'
        this.handleExportXls(type)
      } },



    initDictConfig() {},

    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'gw', text: '物料件号外部', dictCode: '' })
      fieldList.push({ type: 'string', value: 'jbar', text: '物料层次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'jsize', text: '件支比率', dictCode: '' })
      fieldList.push({ type: 'string', value: 'tsize', text: '条支比率', dictCode: '' })
      fieldList.push({ type: 'string', value: 'wsize', text: '万支支比率', dictCode: '' })
      fieldList.push({ type: 'string', value: 'khheighs', text: '件高', dictCode: '' })
      fieldList.push({ type: 'int', value: 'khlongs', text: '件长', dictCode: '' })
      fieldList.push({ type: 'int', value: 'khwidths', text: '件宽', dictCode: '' })
      fieldList.push({ type: 'int', value: 'mtrrateqty', text: '自然件条数', dictCode: '' })
      fieldList.push({ type: 'int', value: 'trayProp', text: '垛型数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'attr1', text: '剁型代码', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style lang="less" scoped>
@import '~@assets/less/common.less';
</style>