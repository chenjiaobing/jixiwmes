<template>
  <a-card :bordered="false" :class="'cust-erp-sub-tab'">
    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="mainId">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('供应商附件')">{{ $t('导出') }}</a-button>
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

      <e-table
        headingCode="BaseSupplyFileList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"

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
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </span>

      </e-table>
    </div>

    <baseSupplyFile-modal ref="modalForm" @ok="modalFormOk" :mainId="mainId"></baseSupplyFile-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BaseSupplyFileModal from './modules/BaseSupplyFileModal'

  export default {
    name: 'BaseSupplyFileList',
    mixins: [JeecgListMixin],
    components: { BaseSupplyFileModal },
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
            this.queryParam.supplyNo = val
            this.loadData(1)
          }
        }
      }
    },
    data () {
      return {
        description: '供应商主表管理页面',
        disableMixinCreated: true,
        // 表头
        columns: [
          // {
          //   title: '#',
          //   dataIndex: '',
          //   key:'rowIndex',
          //   width:60,
          //   align:"center",
          //   customRender:function (t,r,index) {
          //     return parseInt(index)+1;
          //   }
          // },
          {
            title: this.$t('供应商代码'),
            align: 'center',
            dataIndex: 'supplyNo'
          },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'supplyName'
          },
          {
            title: this.$t('供应商附件模板'),
            align: 'center',
            dataIndex: 'fileTem',
            scopedSlots: { customRender: 'fileSlot' }
          },
          {
            title: this.$t('供应商附件'),
            align: 'center',
            dataIndex: 'fileUrl',
            scopedSlots: { customRender: 'fileSlot' }
          },
          {
            title: this.$t('操作'),
            dataIndex: 'action',
            align: 'center',
            fixed: 'right',

            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: '/base/baseSupply/listBaseSupplyFileByMainId',
          delete: '/base/baseSupply/deleteBaseSupplyFile',
          deleteBatch: '/base/baseSupply/deleteBatchBaseSupplyFile',
          exportXlsUrl: '/base/baseSupply/exportBaseSupplyFile',
          importUrl: 'base/baseSupply/importBaseSupplyFile'
        },
        dictOptions: {
         comfiNo: []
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
        fieldList.push({ type: 'string', value: 'supplyAttr', text: '供应商属性', dictCode: '' })
        fieldList.push({ type: 'string', value: 'supplyNo', text: '供应商代码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'supplyZhName', text: '中文名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'contractNo', text: '合同号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'zhucehao', text: '营业执照号码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'yyzz', text: '营业执照', dictCode: '' })
        fieldList.push({ type: 'string', value: 'addr', text: '地址', dictCode: '' })
        fieldList.push({ type: 'string', value: 'contacts1', text: '联系人1', dictCode: '' })
        fieldList.push({ type: 'string', value: 'phoneNum1', text: '手机1', dictCode: '' })
        fieldList.push({ type: 'string', value: 'landlineNum1', text: '座机1', dictCode: '' })
        fieldList.push({ type: 'string', value: 'contacts2', text: '联系人2', dictCode: '' })
        fieldList.push({ type: 'string', value: 'phoneNum2', text: '手机2', dictCode: '' })
        fieldList.push({ type: 'string', value: 'landlineNum2', text: '座机2', dictCode: '' })
        fieldList.push({ type: 'string', value: 'email', text: '邮箱', dictCode: '' })
        fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
        fieldList.push({ type: 'string', value: 'supplyFileId', text: '供应商附件', dictCode: '' })
        fieldList.push({ type: 'string', value: 'comfiNo', text: '账单主体', dictCode: 'bms_fi_company,comfi_name,comfi_No' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>
