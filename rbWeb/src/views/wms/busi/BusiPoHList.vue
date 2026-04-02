<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('采购单号')">
              <a-input v-model="queryParam.poNo" :placeholder="$t('请输入采购单号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <!-- <j-popup
                :placeholder="$t('请选择供应商代码')"
                v-model="queryParam.supplyNo"
                code="base_supply_pop"
                org-fields="supply_no,supplier_name,contacts1,phone_num1,addr"
                dest-fields="supply_no,supplier_name,contacts,phone_num,addr"
                :field="getPopupField('supply_no,supplier_name,contacts,phone_num,addr')"
                :multi="true"
              /> -->
              <a-input v-model="queryParam.supplyNo" :placeholder="$t('请输入供应商代码')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
              <a-input v-model="queryParam.supplierName" :placeholder="$t('请输入供应商名称')" />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="12" :lg="10" :md="12" :sm="24">
              <a-form-item :label="$t('计划到货时间')">
                <j-date
                  class="query-group-cust"
                  v-model="queryParam.planTime_begin"
                  :placeholder="$t('请选择开始日期')"
                />
                <span class="query-group-split-cust"></span>
                <j-date
                  class="query-group-cust"
                  v-model="queryParam.planTime_end"
                  :placeholder="$t('请选择结束日期')"
                />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{ $t('查询') }}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" icon="plus" @click="handleAdd" v-has="'admin:caigouAdd'">{{ $t('新增') }}</a-button>
      <a-button
        type="primary"
        v-has="'admin:caigouExpMain'"
        icon="download"
        @click="handleExportXls1('完整信息模板')"
        >{{ $t('完整信息模板') }}</a-button
      >
      <a-button type="primary" v-has="'admin:caigouExpMain'" icon="download" @click="handleExportXls1('采购订单主')">{{
        $t('导出主表')
      }}</a-button>
      <a-button
        type="primary"
        v-has="'admin:caigouExpSche'"
        icon="download"
        @click="handleExportXls1('采购订单明细')"
        >{{ $t('导出附表') }}</a-button
      >
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import" v-has="'admin:caigouImpcg'">{{ $t('导入采购') }}</a-button>
      </a-upload>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl1"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import" v-has="'admin:caigouImpmx'">{{ $t('导入采购明细') }}</a-button>
      </a-upload>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl2"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import" v-has="'admin:caigouImpcom'">{{ $t('导入完整信息') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />
            <span>{{$t('删除')}}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>批量操作</span>
          <a-icon type="down" />
        </a-button>
      </a-dropdown> -->
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px">
        <template slot="message">
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600; padding: 0 4px">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:caigouClear'">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <a-tabs @change="tabChange" defaultActiveKey="未完成">
        <a-tab-pane :tab="$t('未完成') + '(' + statusTotal1.wwc + ')'" key="未完成">
          <e-table headingCode="BusiPoHList"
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
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange"
          >
            <!-- 内嵌table区域 begin -->
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top" class="infoTabsTable">
                <a-tab-pane :tab="$t('采购订单详情')" key="busiPoI" forceRender>
                  <busi-po-i-sub-table :record="record" />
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
                <img v-else :src="getImgView(text)" alt="" style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button
                v-else
                ghost
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:caigouDwLoad'"
              >
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <a @click="handleEdit(record)" v-has="'admin:caigouEdit'">{{ $t('编辑') }}</a>
              <a-divider type="vertical" v-has="'admin:caigouEdit'" />
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <a-divider type="vertical" v-has="'admin:caigouCo'" />
              <a-popconfirm title="确定取消订单吗?" @confirm="handleDelete(record.id)">
                <a v-has="'admin:caigouCo'">{{ $t('取消订单') }}</a>
              </a-popconfirm>
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已完成') + '(' + statusTotal1.ywc + ')'" key="已完成">
          <e-table headingCode="BusiPoHList"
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
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange"
          >
            <!-- 内嵌table区域 begin -->
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top">
                <a-tab-pane :tab="$t('采购订单详情')" key="busiPoI" forceRender>
                  <busi-po-i-sub-table :record="record" />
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
              <a-button
                v-else
                ghost
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:caigouDwLoad'"
              >
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->
              <!-- <a-divider type="vertical"/> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" />
                <a-popconfirm title="确定取消订单吗?" @confirm="handleDelete(record.id)">
                  <a>{{$t('取消订单')}}</a>
                </a-popconfirm>  -->
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已取消') + '(' + statusTotal1.yqx + ')'" key="已取消">
          <e-table headingCode="BusiPoHList"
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
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange"
          >
            <!-- 内嵌table区域 begin -->
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top">
                <a-tab-pane :tab="$t('采购订单详情')" key="busiPoI" forceRender>
                  <busi-po-i-sub-table :record="record" />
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
                <img v-else :src="getImgView(text)" alt="" style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button
                v-else
                ghost
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:caigouDwLoad'"
              >
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->
              <!-- <a-divider type="vertical"/> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" />
                <a-popconfirm title="确定取消订单吗?" @confirm="handleDelete(record.id)">
                  <a>{{$t('取消订单')}}</a>
                </a-popconfirm> -->
            </template>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <busi-po-h-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiPoHModal from './modules/BusiPoHModal'
import BusiPoISubTable from './subTables/BusiPoISubTable'
import JDate from '@/components/jeecg/JDate.vue'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'BusiPoHList',
  mixins: [JeecgListMixin],
  components: {
    BusiPoHModal,
    BusiPoISubTable,
    JDate,
    OperateGuidance,
  },
  data() {
    return {
      description: '采购订单列表管理页面',
      total2: '0',
      total3: '0',
      total4: '0',
      imgUrl: '',
      imStatus: '未完成',
      disableMixinCreated: true,
      // 展开的行test
      expandedRowKeys: [],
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
          title: this.$t('采购单号'),
          align: 'center',
          dataIndex: 'poNo',
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplyNo',
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplierName',
        },
        {
          title: this.$t('联系人'),
          align: 'center',
          dataIndex: 'contacts',
        },
        {
          title: this.$t('手机'),
          align: 'center',
          dataIndex: 'phoneNum',
        },
        {
          title: this.$t('地址'),
          align: 'center',
          dataIndex: 'addr',
        },
        {
          title: this.$t('计划到货时间'),
          align: 'center',
          dataIndex: 'planTime',
        },
        // {
        //   title: '采购组织',
        //   align: 'center',
        //   dataIndex: 'poOrg_dictText'
        // },
        // {
        //   title: '采购组',
        //   align: 'center',
        //   dataIndex: 'poGroup_dictText'
        // },
        {
          title: this.$t('采购员'),
          align: 'center',
          dataIndex: 'poCgy',
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status',
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          dataIndex: 'createBy_dictText',
        },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime',
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
        },
        {
          title: this.$t('附件'),
          align: 'center',
          dataIndex: 'poFileId',
          scopedSlots: { customRender: 'fileSlot' },
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed:"right",
          scopedSlots: { customRender: 'action' },
        },
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/busi/busiPoH/list',
        delete: '/busi/busiPoH/delete',
        getStatusTotal: '/busi/busiPoH/getStatusTotal',
        deleteBatch: '/busi/busiPoH/deleteBatch',
        exportXlsUrl: '/busi/busiPoH/exportXls',
        importExcelUrl: '/busi/busiPoH/importExcel',
        importExcelUrl1: '/busi/busiPoH/importExcel1',
        importExcelUrl2: '/busi/busiPoH/importExcel2',
      },
      superFieldList: [],
      statusTotal1: {},
    }
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiPoHList').then((res) => {
      // console.log(res,'aoaoaoaoao')
      this.imgUrl = res
    })

    this.loadData()
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl
    },
    importExcelUrl1() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl1
    },
    importExcelUrl2() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl2
    },
  },
  methods: {
    statusTotal() {
      getAction(this.url.getStatusTotal).then((res) => {
        if (res.success) {
          this.statusTotal1 = res.result
        }
      })
    },
    handleExportXls1(type) {
      if (type == '采购订单主') {
        this.url.exportXlsUrl = '/busi/busiPoH/exportXls'
        this.handleExportXls(type)
      } else if (type == '采购订单明细') {
        this.url.exportXlsUrl = '/busi/busiPoH/exportXls1'
        this.handleExportXls(type)
      } else if (type == '完整信息模板') {
        this.url.exportXlsUrl = '/busi/busiPoH/exportXls2'
        this.handleExportXls(type)
      }
    },
    initDictConfig() {},
    tabChange(active) {
      this.imStatus = active
      this.loadData()
    },
    loadData(arg) {
      this.statusTotal()
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      params.status = this.imStatus
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (this.imStatus == '未完成') {
            this.total2 = res.result.total
          } else if (this.imStatus == '已完成') {
            this.total3 = res.result.total
          } else if (this.imStatus == '已取消') {
            this.total4 = res.result.total
          }
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'poNo', text: '采购单号', dictCode: '' })
      fieldList.push({
        type: 'popup',
        value: 'supplyNo',
        text: '供应商代码',
        popup: { code: 'base_supply_pop', field: 'supply_no', orgFields: 'supply_no', destFields: 'supply_no' },
      })
      fieldList.push({ type: 'string', value: 'supplierName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'contacts', text: '联系人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'phoneNum', text: '手机', dictCode: '' })
      fieldList.push({ type: 'string', value: 'addr', text: '地址', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      fieldList.push({ type: 'date', value: 'planTime', text: '计划到货时间' })
      fieldList.push({ type: 'string', value: 'poFileId', text: '附件', dictCode: '' })
      fieldList.push({ type: 'string', value: 'poOrg', text: '采购组织', dictCode: 'po_org' })
      fieldList.push({ type: 'string', value: 'poGroup', text: '采购组', dictCode: 'po_group' })
      fieldList.push({ type: 'string', value: 'poCgy', text: '采购员', dictCode: 'PO_cgy' })
      fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: 'po_status' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style lang="less" scoped>
@import '~@assets/less/common.less';
</style>