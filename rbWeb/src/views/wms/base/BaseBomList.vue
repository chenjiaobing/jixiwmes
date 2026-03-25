<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="4" :md="4" :sm="4">
            <a-form-item :label="$t('BOM类型')">
              <j-dict-select-tag
                v-model="queryParam.assemblyType"
                dictCode="assemby_type"
                :placeholder="$t('请选择BOM类型')" />
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="4" :md="4" :sm="4">
            <a-form-item :label="$t('序号')">
              <a-input placeholder="请输入序号" v-model="queryParam.seq" />
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="4" :md="4" :sm="4">
            <a-form-item :label="$t('物料件号')">
              <a-input placeholder="请输入物料件号" v-model="queryParam.motherNo1"></a-input>
            </a-form-item>
          </a-col>

          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input placeholder="请输入物料名称" v-model="queryParam.wholeZhName"></a-input>
            </a-form-item>
          </a-col> -->

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('bom主表')">{{ $t('导出') }}</a-button>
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
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{
          selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BaseBomList"
        ref="table"
        size="middle"
        bordered
        rowKey="seq"
        class="j-table-force-nowrap"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type: 'radio', columnWidth: 50 }"
        :customRow="clickThenSelect"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;" />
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
          <a-dropdown>
            <a class="ant-dropdown-link">{{ $t('更多') }} <a-icon type="down" /></a>
            <a-menu slot="overlay">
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

    <a-tabs defaultActiveKey="1">
      <a-tab-pane :tab="$t('子件')" key="1">
        <BaseBomChildrenList :mainId="selectedMainId" />
      </a-tab-pane>
    </a-tabs>

    <baseBom-modal ref="modalForm" @ok="modalFormOk"></baseBom-modal>
  </a-card>
</template>

<script>

import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseBomModal from './modules/BaseBomModal'
import { getAction } from '@/api/manage'
import BaseBomChildrenList from './BaseBomChildrenList'
import '@/assets/less/TableExpand.less'

export default {
  name: 'BaseBomList',
  mixins: [JeecgListMixin],
  components: {
    BaseBomChildrenList,
    BaseBomModal
  },
  data() {
    return {
      description: 'bom主表管理页面',
      // 表头
      columns: [
        {
          title: this.$t('BOM类型'),
          align: 'center',
          dataIndex: 'assemblyType'
        },
        {
          title: this.$t('序号'),
          align: 'center',
          dataIndex: 'seq'
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'motherNo1'
        },

        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'wholeZhName',
          customCell: () => {
            return {
              style: {
                width: '200px',
                overflow: 'hidden',
                whiteSpace: 'nowrap',
                textOverflow: 'ellipsis',
                cursor: 'pointer'
              }
            }
          },
          customRender: (text, record) => (
            <a-tooltip placement="topLeft" title={text}>
              {text ? (text.length > 10 ? text.substring(0, 10) + '...' : text) : ''}
            </a-tooltip>
          )
        },
        {
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit'
        },

        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'wholeSupplyNo'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'wholeSupply'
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
        list: '/base/baseBom/list',
        delete: '/base/baseBom/delete',
        deleteBatch: '/base/baseBom/deleteBatch',
        exportXlsUrl: '/base/baseBom/exportXls',
        importExcelUrl: 'base/baseBom/importExcel'
      },
      dictOptions: {
      },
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
        total: 0
      },
      selectedMainId: '',
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    initDictConfig() {
    },
    clickThenSelect(record) {
      return {
        on: {
          click: () => {
            this.onSelectChange(record.seq.split(','), [record])
          }
        }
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
      // 加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      this.onClearSelected()
      const params = this.getQueryParams()// 查询条件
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
      const fieldList = []
      fieldList.push({ type: 'string', value: 'seq', text: '序号', dictCode: '' })
      fieldList.push({ type: 'popup', value: 'motherNo1', text: '母件号', popup: { code: 'base_goods', field: 'goods_no', orgFields: 'goods_no', destFields: 'motherNo1' } })
      // fieldList.push({type:'string',value:'motherNo2',text:'母件号2',dictCode:''})
      // fieldList.push({type:'string',value:'motherNo3',text:'母件号3',dictCode:''})
      fieldList.push({ type: 'string', value: 'wholeZhName', text: '总成中文名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'wholeEnName', text: '总成英文名称', dictCode: '' })
      fieldList.push({ type: 'popup', value: 'wholeSupplyNo', text: '总成供应商代码', popup: { code: 'base_supply', field: 'supply_no', orgFields: 'supply_no', destFields: 'supplyNo' } })
      fieldList.push({ type: 'string', value: 'wholeSupply', text: '总成供应商', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less'
</style>
