<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('所有者代码')">
              <a-input :placeholder="$t('请输入所有者代码')" v-model="queryParam.ownerNo"></a-input>
              <!-- <j-search-select-tag :placeholder="$t('请选择所有者代码')" v-model="queryParam.ownerNo" dict="base_supply,supply_no,supply_zh_name"/> -->
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('所有者名称')">
              <a-input :placeholder="$t('请输入所有者名称')" v-model="queryParam.ownerName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('盛具名称')">
              <a-input :placeholder="$t('请输入盛具名称')" v-model="queryParam.containerType"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('耗材区分')">
              <j-dict-select-tag :placeholder="$t('请选择耗材区分')" v-model="queryParam.containerGenre" dictCode="container_Genre"/>
            </a-form-item>
          </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <!--              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' )}}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('盛具主表')">{{ $t('导出') }}</a-button>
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
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BaseContainerList"
        ref="table"
        size="middle"
        bordered
        rowKey="containerType"
        class="j-table-force-nowrap"

        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type:'radio'}"
        :customRow="clickThenSelect"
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
          <!--          <a-dropdown>
            <a class="ant-dropdown-link">{{$t('更多')}} <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>-->
        </span>

      </e-table>
    </div>

    <a-tabs defaultActiveKey="1">
      <a-tab-pane :tab="$t('盛具子表')" key="1" >
        <BaseContainerTypeList :mainId="selectedMainId" />
      </a-tab-pane>
    </a-tabs>
    <baseContainer-modal ref="modalForm" @ok="modalFormOk"></baseContainer-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BaseContainerModal from './modules/BaseContainerModal'
  import { getAction } from '@/api/manage'
  import BaseContainerTypeList from './BaseContainerTypeList'
  import { initDictOptions, filterMultiDictText } from '@/components/dict/JDictSelectUtil'
  import '@/assets/less/TableExpand.less'

  export default {
    name: 'BaseContainerList',
    mixins: [JeecgListMixin],
    components: {
      BaseContainerTypeList,
      BaseContainerModal
    },
    data () {
      return {
        description: '盛具主表管理页面',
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
          title: this.$t('所有者代码'),
          align: 'center',
          dataIndex: 'ownerNo'
        },
        {
          title: this.$t('所有者名称'),
          align: 'center',
          dataIndex: 'ownerName'
        },
        {
          title: this.$t('盛具类别'),
          align: 'center',
          dataIndex: 'containerLb'
        },
        {
          title: this.$t('盛具名称'),
          align: 'center',
          dataIndex: 'containerType'
        },
        {
          title: this.$t('长(cm)'),
          align: 'center',
          dataIndex: 'longs'
        },
        {
          title: this.$t('宽(cm)'),
          align: 'center',
          dataIndex: 'widths'
        },
        {
          title: this.$t('高(cm)'),
          align: 'center',
          dataIndex: 'heighs'
        },
        {
          title: this.$t('生命周期(月)'),
          align: 'center',
          dataIndex: 'useLimit'
        },
        {
          title: this.$t('容积(cm³)'),
          align: 'center',
          dataIndex: 'volume'
        },
        // {
        //   title: this.$t('容量'),
        //   align: 'center',
        //   dataIndex: 'capacity',
        // },
        {
          title: this.$t('自重(kg)'),
          align: 'center',
          dataIndex: 'ownWeight'
        },
        {
          title: this.$t('自身体积(cm³)'),
          align: 'center',
          dataIndex: 'ownVolume'
        },
        {
          title: this.$t('存储类型'),
          align: 'center',
          dataIndex: 'storeType'
        },
        {
          title: this.$t('存放区域'),
          align: 'center',
          dataIndex: 'storageArea'
        },
        {
          title: this.$t('库存上限'),
          align: 'center',
          dataIndex: 'maxStock'
        },
        {
          title: this.$t('库存下限'),
          align: 'center',
          dataIndex: 'minStock'
        },
        {
          title: this.$t('耗材区分'),
          align: 'center',
          dataIndex: 'containerGenre'
        },
        {
          title: this.$t('是否生成库存'),
          align: 'center',
          dataIndex: 'containerSta'
        },
        {
          title: this.$t('库存'),
          align: 'center',
          dataIndex: 'containerNumber'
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
        url: {
          list: '/base/baseContainer/list',
          delete: '/base/baseContainer/delete',
          deleteBatch: '/base/baseContainer/deleteBatch',
          exportXlsUrl: '/base/baseContainer/exportXls',
          importExcelUrl: 'base/baseContainer/importExcel'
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
      importExcelUrl: function() {
        return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
      }
    },
    methods: {
      initDictConfig() {
        initDictOptions('base_supply,supply_no,supply_zh_name').then((res) => {
          if (res.success) {
            this.$set(this.dictOptions, 'ownerNo', res.result)
          }
        })
      },
      clickThenSelect(record) {
        return {
          on: {
            click: () => {
              this.onSelectChange(record.containerType.split(','), [record])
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
