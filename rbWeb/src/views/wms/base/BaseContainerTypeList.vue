<template>
  <a-card :bordered="false" :class="'cust-erp-sub-tab'"><!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('盛具编码')">
              <a-input :placeholder="$t('请输入盛具编码')" v-model="queryParam.containerNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('盛具名称')">
              <a-input :placeholder="$t('请输入盛具名称')" v-model="queryParam.containerType"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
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
    <div class="table-operator" v-if="mainId">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('盛具子表')">{{ $t('导出') }}</a-button>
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
      <a-button type="primary" @click="printOm2">{{ $t('打印标签') }}</a-button>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BaseContainerTypeList"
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
    <containerTag ref="containerTag"></containerTag>
    <baseContainerType-modal ref="modalForm" @ok="modalFormOk" :mainId="mainId"></baseContainerType-modal>
  </a-card>
</template>

<script>
import { getAction } from '@/api/manage'

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BaseContainerTypeModal from './modules/BaseContainerTypeModal'
  import containerTag from '@/components/print/containerTag'

  export default {
    name: 'BaseContainerTypeList',
    mixins: [JeecgListMixin],
    components: { BaseContainerTypeModal, containerTag },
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
            this.queryParam.containerType = val
            this.loadData(1)
          }
        }
      }
    },
    data () {
      return {
        description: '盛具主表管理页面',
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
            title: this.$t('盛具编码'),
            align: 'center',
            dataIndex: 'containerNo'
          },
          {
            title: this.$t('备注'),
            align: 'center',
            dataIndex: 'remark'
          },
          {
            title: this.$t('电子标签ID'),
            align: 'center',
            dataIndex: 'rfid'
          },
          {
            title: this.$t('是否有效'),
            align: 'center',
            dataIndex: 'isActive_dictText'
          },
          {
            title: this.$t('启用时间'),
            align: 'center',
            dataIndex: 'startDate'
          },
          {
            title: this.$t('价值'),
            align: 'center',
            dataIndex: 'price'
          },
          {
            title: this.$t('盛具名称'),
            align: 'center',
            dataIndex: 'containerType'
          },
          {
            title: this.$t('定位ID'),
            align: 'center',
            dataIndex: 'gpsId'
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
          list: '/base/baseContainer/listBaseContainerTypeByMainId',
          delete: '/base/baseContainer/deleteBaseContainerType',
          deleteBatch: '/base/baseContainer/deleteBatchBaseContainerType',
          exportXlsUrl: '/base/baseContainer/exportBaseContainerType',
          importUrl: 'base/baseContainer/importBaseContainerType'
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
      printOm2(record) {
        if (this.selectionRows.length > 0) {
          this.$refs.containerTag.show(this.selectionRows)
        } else {
          this.$message.error('请选择盛具')
        }
      },
      clearList() {
        this.dataSource = []
        this.selectedRowKeys = []
        this.ipagination.current = 1
      },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      // 加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      const params = this.getQueryParams()// 查询条件
      params.containerType = this.queryParam.containerType
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          // update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          // update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
      getSuperFieldList() {
        const fieldList = []
        fieldList.push({ type: 'sel_search', value: 'ownerNo', text: '所有者代码', dictTable: 'base_supply', dictText: 'supply_no', dictCode: 'supply_zh_name' })
        fieldList.push({ type: 'string', value: 'ownerName', text: '所有者名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'containerType', text: '盛具类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'longs', text: '长', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'widths', text: '宽', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'heighs', text: '高', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'useLimit', text: '生命周期(月)', dictCode: '' })
        fieldList.push({ type: 'string', value: 'volume', text: '容积', dictCode: '' })
        fieldList.push({ type: 'string', value: 'capacity', text: '容量', dictCode: '' })
        fieldList.push({ type: 'string', value: 'ownWeight', text: '自重', dictCode: '' })
        fieldList.push({ type: 'string', value: 'ownVolume', text: '自身体积', dictCode: '' })
        fieldList.push({ type: 'string', value: 'storeType', text: '存储类型', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>
