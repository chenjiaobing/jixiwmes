<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="单号">
              <a-input placeholder="请输入单号" v-model="queryParam.ordercode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="库存地点">
              <a-input placeholder="请输库存地点" v-model="queryParam.lgort"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="工厂">
                <a-input placeholder="请输入工厂" v-model="queryParam.werks"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="库存地点">
                <a-input placeholder="请输入库存地点" v-model="queryParam.lgort"></a-input>
              </a-form-item>
            </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- <a-button type="primary" @click="showModalDj" icon="puls">冻结单添加</a-button> -->
      <a-button type='primary' icon='plus' @click='handleAdd' style="margin-left: 8px">{{ $t('新增') }}</a-button>
      <!-- <a-button type="primary" @click="freezeBtn" icon="reload" style="margin-left: 8px">冻结</a-button>
      <a-button type="primary" @click="stockThaw" icon="reload" style="margin-left: 8px">解冻</a-button> -->
      <a-button type="primary" @click="printDh()" icon="printer" style="margin-left: 8px">打印单号</a-button>
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button> -->
      <a-button type="primary" icon="download" @click="handleExportXls('单据表')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <!-- <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :scroll="{ x: true }"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type: 'radio' }"
        :customRow="clickThenSelect"
        @change="handleTableChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">无图片</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt=""
            style="max-width: 80px; font-size: 12px; font-style: italic"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">无文件</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <!-- <a @click="handleDetail(record)">详情</a> -->
          <!-- <a-divider type="vertical" />
          <a @click="distribute(record)">下发</a>
          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown> -->
        </span>
        <span slot="action" slot-scope="text, record">
          <a @click="handleDetail(record)" v-has="'admin:busiEdit'">编辑</a>
          <a-divider type="vertical" />
          <!-- <a @click="handleDetail(record)">详情</a>
          <a-divider type="vertical" /> -->
          <a @click="distribute(record)" v-show="record.statusorder == '已获取'">下发</a>
        </span>
      </a-table>
    </div>

    <a-tabs defaultActiveKey="1">
      <a-tab-pane tab="单据明细" key="1">
        <JdDjdLwDocumentItemList :mainId="selectedMainId" />
      </a-tab-pane>
    </a-tabs>

    <lwDocument-modal ref="modalForm" @ok="modalFormOk"></lwDocument-modal>
    <printJDDJ ref="printJDDJ" />
    <!-- <busi-stock-freeze-modal2 ref="modalForm2" @ok="modalFormOk"></busi-stock-freeze-modal2> -->
    <busi-om-modal ref='modalForm1' @ok='modalFormOk' />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import LwDocumentModal from './modules/LwDocumentModal'
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import JdDjdLwDocumentItemList from './JdDjdLwDocumentItemList'
import '@/assets/less/TableExpand.less'
import { postAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import printJDDJ from './modules/printJDDJ'
import BusiOmModal from './modules/BusiOmModal'

export default {
  name: 'JdDjdLwDocumentList',
  mixins: [JeecgListMixin],
  components: {
    JdDjdLwDocumentItemList,
    LwDocumentModal,
    printJDDJ,
    Busi
      OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      queryParam: {
        type: 'JDD,DJD',
      },
      description: '单据表管理页面',
      // 表头
      columns: [
        {
          title: '单号',
          align: 'center',
          dataIndex: 'ordercode',
        },
        {
          title: '订单状态',
          align: 'center',
          dataIndex: 'statusorder',
        },
        {
          title: '类型',
          align: 'center',
          dataIndex: 'type',
        },
        {
          title: '原因',
          align: 'center',
          dataIndex: 'reason',
        },
        {
          title: '库存地点',
          align: 'center',
          dataIndex: 'lgort',
        },
        {
          title: '审批时间',
          align: 'center',
          dataIndex: 'bedat',
        },
        {
          title: '工厂',
          align: 'center',
          dataIndex: 'werks',
        },
        // {
        //   title:'实际发货日期',
        //   align:"center",
        //   dataIndex: 'reuhr'
        // },
        // {
        //   title:'送达方',
        //   align:"center",
        //   dataIndex: 'ship'
        // },
        // {
        //   title:'售达方',
        //   align:"center",
        //   dataIndex: 'slod'
        // },
        // {
        //   title:'交货状态',
        //   align:"center",
        //   dataIndex: 'cmgst'
        // },
        // {
        //   title:'总览状态',
        //   align:"center",
        //   dataIndex: 'lfstk'
        // },
        // {
        //   title:'交货类型',
        //   align:"center",
        //   dataIndex: 'lfart'
        // },
        // {
        //   title:'采购订单号',
        //   align:"center",
        //   dataIndex: 'ebeln'
        // },
        // {
        //   title:'采购订单行项目',
        //   align:"center",
        //   dataIndex: 'ebelp'
        // },
        // {
        //   title:'信用状态',
        //   align:"center",
        //   dataIndex: 'cmgst'
        // },
        // {
        //   title:'销售组织',
        //   align:"center",
        //   dataIndex: 'ekorg'
        // },
        // {
        //   title:'装运点',
        //   align:"center",
        //   dataIndex: 'vstel'
        // },
        // {
        //   title:'抬头删除标识',
        //   align:"center",
        //   dataIndex: 'loekz'
        // },
        // {
        //   title:'供应商代码',
        //   align:"center",
        //   dataIndex: 'lifnr'
        // },
        // {
        //   title:'供应商名称',
        //   align:"center",
        //   dataIndex: 'lifnrname'
        // },
        {
          title: '质权人或冻结人',
          align: 'center',
          dataIndex: 'aenam',
        },
        {
          title: '删除标识',
          align: 'center',
          dataIndex: 'loekz',
        },
        // {
        //   title:'生产订单号',
        //   align:"center",
        //   dataIndex: 'procode'
        // },
        // {
        //   title:'生产订单行项目',
        //   align:"center",
        //   dataIndex: 'proline'
        // },
        // {
        //   title:'原因信息',
        //   align:"center",
        //   dataIndex: 'reason'
        // },
       {
          title: this.$t('附件'),
          align: 'center',
          dataIndex: 'query09',
          scopedSlots: { customRender: 'fileSlot' }
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 147,
          scopedSlots: { customRender: 'action' },
        },
      ],
      url: {
        list: '/document/lwDocument/list',
        delete: '/document/lwDocument/delete',
        deleteBatch: '/document/lwDocument/deleteBatch',
        exportXlsUrl: '/document/lwDocument/exportXls',
        importExcelUrl: 'document/lwDocument/importExcel',
        jddLwDocumentItem:'/busi/busiStockFreeze/jddLwDocumentItem',
        doucumentApi: '/wms/api/doucumentApi',
      },
      dictOptions: {},
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 5,
        pageSizeOptions: ['5', '10', '50'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + ' 共' + total + '条'
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      },
      selectedMainId: '',
      superFieldList: [],
      visibleDj: false,
      confirmLoading: false,
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_DOCUMENT_JDDJDLWDOCUMENTLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\document\JdDjdLwDocumentList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  methods: {
    handleAdd: function() {
      this.$refs.modalForm1.add()
      this.$refs.modalForm1.title = this.$t('新增')
      this.$refs.modalForm1.disableSubmit = false
      this.$refs.modalForm1.flag = 1
    },
    stockThaw() {
      if (!this.selectedRowKeys || this.selectedRowKeys.length == 0) {
        this.$message.error(this.$t('请选中需要解冻的库存'))
        return
      }
      postAction('/busi/busiStockFreeze/jddLwDocumentItem', this.selectionRows[0]).then((res) => {
        if (res.code == 200) {
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
        console.log(res)
      })
    },
    freezeBtn() {
      this.$refs.modalForm2.add()
      this.$refs.modalForm2.title = this.$t('冻结')
      this.$refs.modalForm2.disableSubmit = false
    },
    printDh() {
      if (this.selectedRowKeys.length < 1) {
        this.$message.warning(this.$t('请选择记录!'))
        return
      }
      // var firstRow = this.selectionRows[0].linkNo
      // var everyResult = this.selectionRows.every( item => item.linkNo == firstRow );
      // if (!everyResult) {
      //   this.$message.warning(this.$t('请选择相同关联单号的数据进行打印!'))
      //   return
      // }
      this.$refs.printJDDJ.show(this.selectionRows)
    },
    initDictConfig() {},
    distribute(record) {
      postAction('/base/lwebapi/generateInOut', record).then((res) => {
        if (res.code == 200) {
          this.$message.success(res.message)
          this.loadData()
        } else {
          this.$message.error(res.message)
        }
        console.log(res)
      })
    },
    clickThenSelect(record) {
      return {
        on: {
          click: () => {
            this.onSelectChange(record.id.split(','), [record])
          },
        },
      }
    },
    onClearSelected() {
      this.selectedRowKeys = []
      this.selectionRows = []
      this.selectedMainId = ''
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedMainId = selectedRowKeys[0]
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      this.onClearSelected()
      var params = this.getQueryParams() //查询条件
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          this.dataSource = res.result.records
          this.ipagination.total = res.result.total
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'ordercode', text: '单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'line', text: '行项目', dictCode: '' })
      fieldList.push({ type: 'string', value: 'werks', text: '工厂', dictCode: '' })
      fieldList.push({ type: 'string', value: 'lgort', text: '库存地点', dictCode: '' })
      fieldList.push({ type: 'string', value: 'deliverydate', text: '交货日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'shopcal', text: '工厂日历', dictCode: '' })
      fieldList.push({ type: 'string', value: 'ship', text: '收货方', dictCode: '' })
      fieldList.push({ type: 'string', value: 'sold', text: '售达方', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stwae', text: '统计货币', dictCode: '' })
      fieldList.push({ type: 'string', value: 'aedat', text: '更改日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'aenam', text: '更改人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'lstel', text: '装货点', dictCode: '' })
      fieldList.push({ type: 'string', value: 'tragr', text: '运输组', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cmgst', text: '交货状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'lfstk', text: '总览状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'lfart', text: '交货类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'ebeln', text: '采购订单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'ebelp', text: '采购订单行项目', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bsart', text: '凭证类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bukrs', text: '公司代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'ekorg', text: '采购组织', dictCode: '' })
      fieldList.push({ type: 'string', value: 'ekgrp', text: '采购组', dictCode: '' })
      fieldList.push({ type: 'string', value: 'lifnr', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'name1', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'pstyp', text: '项目类别', dictCode: '' })
      fieldList.push({ type: 'string', value: 'loekz', text: '删除标识', dictCode: '' })
      fieldList.push({ type: 'string', value: 'procode', text: '生产订单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'proline', text: '生产订单行项目', dictCode: '' })
      fieldList.push({ type: 'string', value: 'asscode', text: '关联单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'assline', text: '关联行项目', dictCode: '' })
      fieldList.push({ type: 'string', value: 'reason', text: '原因信息', dictCode: '' })
      fieldList.push({ type: 'string', value: 'statusorder', text: '订单状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'type', text: '类型', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>