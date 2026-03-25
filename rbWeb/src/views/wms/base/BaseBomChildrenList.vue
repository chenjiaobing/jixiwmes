<template>
  <a-card :bordered="false" :class="'cust-erp-sub-tab'">
    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="mainId">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('bom子表')">{{ $t('导出') }}</a-button>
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
        headingCode="BaseBomChildrenList"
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

    <baseBomChildren-modal ref="modalForm" @ok="modalFormOk" :mainId="mainId"></baseBomChildren-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BaseBomChildrenModal from './modules/BaseBomChildrenModal'

  export default {
    name: 'BaseBomChildrenList',
    mixins: [JeecgListMixin],
    components: { BaseBomChildrenModal },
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
            this.queryParam.seq = val + '_nlike'
            this.loadData(1)
          }
        }
      }
    },
    data () {
      return {
        description: 'bom主表管理页面',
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
          // {
          //   title:this.$t('序号'),
          //   align:"center",
          //   dataIndex: 'seq'
          // },
          // {
          //   title:this.$t('母件号1'),
          //   align:"center",
          //   dataIndex: 'motherNo1'
          // },
          // {
          //   title:this.$t('母件号2'),
          //   align:"center",
          //   dataIndex: 'motherNo2'
          // },
          // {
          //   title:this.$t('母件号3'),
          //   align:"center",
          //   dataIndex: 'motherNo3'
          // },
          {
            title: this.$t('物料件号'),
            align: 'center',
            dataIndex: 'sonNo1'
          },
          // {
          //   title:this.$t('子件号2'),
          //   align:"center",
          //   dataIndex: 'sonNo2'
          // },
          // {
          //   title:this.$t('子件号3'),
          //   align:"center",
          //   dataIndex: 'sonNo3'
          // },
          {
            title: this.$t('物料名称'),
            align: 'center',
            dataIndex: 'goodsZhName'
          },
          {
            title: this.$t('来料类型'),
            align: 'center',
            dataIndex: 'sonNo3_dictText'
          },
          {
            title: this.$t('用量'),
            align: 'center',
            dataIndex: 'bomNum'
          },
          {
            title: this.$t('单位'),
            align: 'center',
            dataIndex: 'unit'
          },
          {
            title: this.$t('供应商代码'),
            align: 'center',
            dataIndex: 'zjSupplyNo'
          },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'zjSupply'
          },
          {
            title: this.$t('工位'),
            align: 'center',
            dataIndex: 'vspvb'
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
          list: '/base/baseBom/listBaseBomChildrenByMainId',
          delete: '/base/baseBom/deleteBaseBomChildren',
          deleteBatch: '/base/baseBom/deleteBatchBaseBomChildren',
          exportXlsUrl: '/base/baseBom/exportBaseBomChildren',
          importUrl: 'base/baseBom/importBaseBomChildren'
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
        fieldList.push({ type: 'string', value: 'sonNo1', text: '子件号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'goodsZhName', text: '物料中文名', dictCode: '' })
        fieldList.push({ type: 'string', value: 'zjSupplyNo', text: '子件供应商代码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'zjSupply', text: '子件供应商', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>
