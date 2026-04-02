<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入物料名称')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input v-model="queryParam.goodsNo" :placeholder="$t('请输入物料件号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料分类编码')">
              <a-input v-model="queryParam.goodsType" :placeholder="$t('请输入物料分类编码')" />
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料属性')">
              <j-search-select-tag v-model="queryParam.goodsProperty" dict="goods_property" :placeholder="$t('请选择物料属性')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号外部')">
              <a-input v-model="queryParam.goodsNoOut" :placeholder="$t('请输入物料件号外部')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('件条形码')">
              <a-input v-model="queryParam.jBar" :placeholder="$t('请输入件条形码')" />
            </a-form-item>
          </a-col>
          <!-- <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('规格')">
                <a-input v-model="queryParam.groes" :placeholder="$t('请输入规格')" />
              </a-form-item>
            </a-col>
          </template> -->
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
          <a-menu-item key="2" @click="batchEdit" v-has="'LwBaseGoodsList:SXEditRemark'">
            <span >{{ $t('批量修改字段') }}</span>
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

    <div class="hqhz">
      <a-modal :visible="visibleRemark" @ok="handleOkRemark" @cancel="handleCancelhqhz" :confirm-loading='loadingRemark'>
        <p>A5标签</p>
        <a-form  :label-col="labelCol" :wrapper-col="wrapperCol">
          <a-form-item label="A5标签">
            <a-input v-model="formRemark.remark" placeholder="请输入A5标签" />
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
        headingCode="LwBaseGoodsList"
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
import BaseGoodsModal from './modules/BaseGoodsModal'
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
  name: 'LwBaseGoodsList',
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
      formRemark:{},
      visiblehqhz: false,
      visibleRemark: false,
      loadingHl: false,
      loadingRemark: false,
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
          width: 147,
          fixed: "left",
          scopedSlots: { customRender: 'action' },
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName',
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'goodsNo',
        },
        {
          title: this.$t('物料条码'),
          align: 'center',
          dataIndex: 'barCode',
        },
        {
          title: this.$t('物料件号外部'),
          align: 'center',
          dataIndex: 'goodsNoOut',
        },
        {
          title: this.$t('物料层次'),
          align: 'center',
          dataIndex: 'goodsFold',
        },
        {
          title: this.$t('基本单位'),
          align: 'center',
          dataIndex: 'basicUnit',
        },
        {
          title: this.$t('有效期（天）'),
          align: 'center',
          dataIndex: 'actDay',
        },
        {
          title: this.$t('物料分类'),
          align: 'center',
          dataIndex: 'goodsType',
        },
        {
          title: this.$t('物料用途'),
          align: 'center',
          dataIndex: 'goodsGroup_dictText',
        },
        {
          title: this.$t('规格'),
          align: 'center',
          dataIndex: 'groes'
        },
        // {
        //   title: this.$t('是否启用效期管理'),
        //   align: 'center',
        //   dataIndex: 'isActDay_dictText'
        // },
        // {
        //   title: this.$t('是否需要复核数量'),
        //   align: 'center',
        //   dataIndex: 'isConfirm_dictText'
        // },
        // {
        //   title: this.$t('是否需要稽核'),
        //   align: 'center',
        //   dataIndex: 'isRecheck_dictText'
        // },
        // {
        //   title: this.$t('是否启用批次'),
        //   align: 'center',
        //   dataIndex: 'isBatch_dictText'
        // },
        // {
        //   title: this.$t('是否启用原厂批次'),
        //   align: 'center',
        //   dataIndex: 'isSourceBatch_dictText'
        // },
        {
          title: this.$t('适用车型'),
          align: 'center',
          // dataIndex: 'goodsGroupOut_dictText'
          dataIndex: 'goodsGroupOut',
        },
        {
          title: this.$t('库存上限'),
          align: 'center',
          dataIndex: 'maxStock',
        },
        {
          title: this.$t('库存下限'),
          align: 'center',
          dataIndex: 'minStock',
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BASE_LWBASEGOODSLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\base\LwBaseGoodsList.vue').then((res) => {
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
    batchEdit(){
      if (this.selectedRowKeys.length <= 0) {
        this.$message.warning(this.$t('请选择一条记录！'));
        return;
      }
      this.visibleRemark = true
    },
    showModalHqhz() {
      this.visiblehqhz = true
    },
    handleOkhqhz() {
      that.loadingHl = true
      // 处理确定按钮点击事件
      var that = this
      let params = this.formhqhz
      postAction(`/cqwz/receive/pushStoreIn`, params).then((res) => {
        if (res.success) {
          that.loadingHl = false
          that.$message.success(res.message)
          that.visiblehqhz = false
        } else {
          that.loadingHl = false
          that.$message.error(res.message)
        }
      })
    },
    handleOkRemark(){
      // 处理确定按钮点击事件
      var that = this
      that.loadingRemark = true
      let params = this.formRemark
      params.id = this.selectedRowKeys.join()
      postAction(`/pda/pdaPost/batchEditRemark`, params).then((res) => {
        if (res.success) {
          that.loadingRemark = false
          that.$message.success(res.message)
          that.loadData(1)
          that.visibleRemark = false
        } else {
          that.loadingRemark = false
          that.$message.error(res.message)
        }
      })
    },
    handleCancelhqhz() {
      // 处理取消按钮点击事件
      this.visiblehqhz = false
      this.visibleRemark = false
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
      fieldList.push({ type: 'string', value: 'attr3', text: '备用3', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsNoOut', text: '物料件号外部', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsFold', text: '物料层次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'basicUnit', text: '基本单位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'actDay', text: '有效期（天）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsType', text: '物料分类', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsGroup', text: '物料用途', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isActDay', text: '是否启用效期管理', dictCode: 'is_select' })
      fieldList.push({ type: 'int', value: 'isBatch', text: '是否启用批次', dictCode: 'is_select' })
      fieldList.push({ type: 'int', value: 'isSourceBatch', text: '是否启用原厂批次', dictCode: 'is_select' })
      fieldList.push({ type: 'string', value: 'goodsGroupOut', text: '适用车型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'maxStock', text: '库存上限', dictCode: '' })
      fieldList.push({ type: 'string', value: 'minStock', text: '库存下限', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style lang="less" scoped>
@import '~@assets/less/common.less';
</style>