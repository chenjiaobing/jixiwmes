<template>
  <a-card :bordered="false" :class="'cust-erp-sub-tab'">
    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="mainId">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('lw_document_item')">导出</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        :scroll="{x:true}"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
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
          <a-popconfirm :title="$t('确定编辑?')" @confirm="() => handleEdit(record)">
            <a>{{ $t('编辑') }}</a>
          </a-popconfirm>
          <!--          <a @click="handleEdit(record)">编辑</a>-->
          <a-divider type="vertical" />
          <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
            <a>删除</a>
          </a-popconfirm>
        </span>

      </a-table>
    </div>

    <lwDocumentItem-modal ref="modalForm" @ok="modalFormOk" :mainId="mainId"></lwDocumentItem-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import LwDocumentItemModal from './modules/LwDocumentItemModal'

  export default {
    name: 'LwDocumentItemList',
    mixins: [JeecgListMixin],
    components: { LwDocumentItemModal },
    props: {
      mainId: {
        type: String,
        default: '',
        required: false
      }
    },
    watch: {
      mainId: {
        immediate: true,
        handler(val) {
          if (!this.mainId) {
            this.clearList()
          } else {
            this.queryParam.otid = val
            this.loadData(1)
          }
        }
      }
    },
    data () {
      return {
        description: '单据表管理页面',
        disableMixinCreated: true,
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
            title: '项目类别',
            align: 'center',
            dataIndex: 'pstyp'
          },
          {
            title: '物料编码',
            align: 'center',
            dataIndex: 'matnr'
          },
          {
            title: '物料描述',
            align: 'center',
            dataIndex: 'maktx'
          }, {
            title: '状态',
            align: 'center',
            dataIndex: 'statusitem'
          },
          {
            title: '供应商代码',
            align: 'center',
            dataIndex: 'lifnr'
          },
          {
            title: '供应商名称',
            align: 'center',
            dataIndex: 'lifnrname'
          },
          {
            title: '批次',
            align: 'center',
            dataIndex: 'charg'
          },
          {
            title: '生产批次号',
            align: 'center',
            dataIndex: 'procharg'
          },
          {
            title: '短文本',
            align: 'center',
            dataIndex: 'txet'
          },
          {
            title: '数量',
            align: 'center',
            dataIndex: 'menge'
          },
          {
            title: '科目分配类别',
            align: 'center',
            dataIndex: 'knttp'
          },
          {
            title: '基本单位',
            align: 'center',
            dataIndex: 'lmein'
          },
          {
            title: '订单单位',
            align: 'center',
            dataIndex: 'meins'
          },
          {
            title: '工厂',
            align: 'center',
            dataIndex: 'werks'
          },
          {
            title: '库存地点',
            align: 'center',
            dataIndex: 'lgort'
          },
          {
            title: '交货日期',
            align: 'center',
            dataIndex: 'eindt'
          },
          {
            title: '物料用途',
            align: 'center',
            dataIndex: 'matkl'
          },
          {
            title: '条目单位',
            align: 'center',
            dataIndex: 'erfme'
          },
          {
            title: '客户物料',
            align: 'center',
            dataIndex: 'cuswlname'
          },
          {
            title: '基本单位',
            align: 'center',
            dataIndex: 'baseunit'
          },
          {
            title: '参考凭证',
            align: 'center',
            dataIndex: 'vgbel'
          },
          {
            title: '参考项目',
            align: 'center',
            dataIndex: 'vgpos'
          },
          {
            title: '审批标识',
            align: 'center',
            dataIndex: 'frgke'
          },
          {
            title: '采购订单号',
            align: 'center',
            dataIndex: 'ebeln'
          },
          {
            title: '采购订单行项目',
            align: 'center',
            dataIndex: 'ebelp'
          },
          {
            title: '生产订单号',
            align: 'center',
            dataIndex: 'procode'
          },
          {
            title: '生产订单行项目',
            align: 'center',
            dataIndex: 'proline'
          },
          {
            title: '关联单号',
            align: 'center',
            dataIndex: 'asscode'
          },
          {
            title: '关联行项目',
            align: 'center',
            dataIndex: 'assline'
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
          list: '/document/lwDocument/listLwDocumentItemByMainId',
          delete: '/document/lwDocument/deleteLwDocumentItem',
          deleteBatch: '/document/lwDocument/deleteBatchLwDocumentItem',
          exportXlsUrl: '/document/lwDocument/exportLwDocumentItem',
          importUrl: '/document/lwDocument/importLwDocumentItem'
        },
        dictOptions: {
        },
        superFieldList: []
      }
    },
    created() {
      this.getSuperFieldList()
    },
    computed: {
      importExcelUrl() {
        return `${window._CONFIG.domianURL}/${this.url.importUrl}/${this.mainId}`
      }
    },
    methods: {
      clearList() {
        this.dataSource = []
        this.selectedRowKeys = []
        this.ipagination.current = 1
      },
      getSuperFieldList() {
        const fieldList = []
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
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>
