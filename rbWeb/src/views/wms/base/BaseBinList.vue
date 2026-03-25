<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓库代码')">
              <j-search-select-tag
                v-model="queryParam.whNo"
                dict="conf_wh,wh_name,wh_no"
                :placeholder="$t('请选择仓库代码')"
              >
              </j-search-select-tag>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('存储类型名称')">
              <a-input v-model="queryParam.goodsStorTypeNo" :placeholder="$t('请输入存储类型名称')"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('库位编码')">
              <a-input :placeholder="$t('请输入库位编码')" v-model="queryParam.binNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('库位条码')">
              <a-input :placeholder="$t('请输入库位条码')" v-model="queryParam.binBarCode"></a-input>
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{
                $t('重置')
              }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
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
      <a-button @click="handlePrint('1')">{{ $t('库位码打印') }}</a-button>
      <a-button @click="handlePrint('2')">{{ $t('打印') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('仓位定义')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template #overlay>
          <a-menu>
            <a-menu-item key="1" @click="batchDel">
              <a-icon type="delete" />
              {{ $t('删除') }}
            </a-menu-item>
          </a-menu>
        </template>
        <a-button style="margin-left: 8px">
          {{ $t('批量操作') }}
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BaseBinList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
        <template #htmlSlot="{ text }">
          <div v-html="text"></div>
        </template>
        <template #imgSlot="{ text }">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width: 80px; font-size: 12px; font-style: italic"
          />
        </template>
        <template #fileSlot="{ text }">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
          >{{ $t('下载') }}
          </a-button>
        </template>

        <template #action="{ record }">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

          <a-divider type="vertical" />
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </template>
      </e-table>
    </div>

    <base-bin-modal ref="modalForm" @ok="modalFormOk"></base-bin-modal>
    <BaseBinListMark ref="BaseBinListMarkRef" />
  </a-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseBinModal from './modules/BaseBinModal'
import BaseBinListMark from '@/views/wms/base/modules/BaseBinListMark'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'

// 组件引用
const modalForm = ref(null)
const BaseBinListMarkRef = ref(null)
const table = ref(null)
const superQueryModal = ref(null)

// 响应式数据
const superFieldList = ref([])

// 定义表头
const columns = [
  {
    title: $t('仓库代码'),
    align: 'center',
    dataIndex: 'whNo_dictText'
  },
  {
    title: $t('仓库名称'),
    align: 'center',
    dataIndex: 'whName'
  },
  {
    title: $t('存储类型名称'),
    align: 'center',
    dataIndex: 'goodsStorTypeNo_dictText'
  },
  {
    title: $t('库位编码'),
    align: 'center',
    dataIndex: 'binNo'
  },
  {
    title: $t('库位条码'),
    align: 'center',
    dataIndex: 'binBarCode'
  },
  {
    title: $t('最大重量'),
    align: 'center',
    dataIndex: 'maxWeight'
  },
  {
    title: $t('最大托盘数'),
    align: 'center',
    dataIndex: 'maxTray'
  },
  {
    title: $t('长(cm)'),
    align: 'center',
    dataIndex: 'longs'
  },
  {
    title: $t('宽(cm)'),
    align: 'center',
    dataIndex: 'widths'
  },
  {
    title: $t('高(cm)'),
    align: 'center',
    dataIndex: 'heighs'
  },
  {
    title: $t('最大体积'),
    align: 'center',
    dataIndex: 'maxVolume'
  },
  {
    title: $t('停用'),
    align: 'center',
    dataIndex: 'stopUsing'
  },
  {
    title: $t('动线'),
    align: 'center',
    dataIndex: 'moveLine'
  },
  {
    title: $t('电子标签ID'),
    align: 'center',
    dataIndex: 'rfid'
  },
  {
    title: $t('最小批量'),
    align: 'center',
    dataIndex: 'minBatch'
  },
  {
    title: $t('最大批量'),
    align: 'center',
    dataIndex: 'maxBatch'
  },
  {
    title: $t('入库口'),
    align: 'center',
    dataIndex: 'grEntrance'
  },
  {
    title: $t('出库口'),
    align: 'center',
    dataIndex: 'giExit'
  },
  {
    title: $t('仓位组别'),
    align: 'center',
    dataIndex: 'binGroup'
  },
  {
    title: $t('X坐标'),
    align: 'center',
    dataIndex: 'axisX'
  },
  {
    title: $t('Y坐标'),
    align: 'center',
    dataIndex: 'axisY'
  },
  {
    title: $t('Z坐标'),
    align: 'center',
    dataIndex: 'axisZ'
  },
  {
    title: $t('操作'),
    dataIndex: 'action',
    align: 'center',
    fixed: 'right',
    slots: { customRender: 'action' }
  }
]

// API URL配置
const url = {
  list: '/base/baseBin/list',
  delete: '/base/baseBin/delete',
  deleteBatch: '/base/baseBin/deleteBatch',
  exportXlsUrl: '/base/baseBin/exportXls',
  importExcelUrl: 'base/baseBin/importExcel'
}

// 计算属性
const importExcelUrl = computed(() => {
  return `${window._CONFIG.domianURL}/${url.importExcelUrl}`
})

// 使用混合器
const {
  dataSource,
  loading,
  ipagination,
  queryParam,
  selectedRowKeys,
  selectionRows,
  toggleSearchStatus,
  tokenHeader,
  dictOptions,
  onSelectChange,
  onClearSelected,
  searchQuery,
  searchReset,
  handleAdd,
  handleEdit,
  handleDelete,
  handleDetail,
  handleTableChange,
  handleExportXls,
  handleImportExcel,
  batchDel,
  modalFormOk,
  handleToggleSearch,
  getImgView,
  downloadFile
} = JeecgListMixin({
  name: 'BaseBinList',
  columns,
  url,
  dictOptions: {}
})

// 自定义方法
const handlePrint = (e) => {
  if (selectedRowKeys.length < 1) {
    message.warning($t('请选择一条记录!'))
    return
  }
  const ids = selectedRowKeys.join(',')
  selectionRows.value.map((item, index) => {
    item.eachBox = item.baseGoodscount
    item.goodsCode = item.goodsId
    item.proData = item.createTime
  })
  const data = {
    list: selectionRows.value,
    type: e
  }
  BaseBinListMarkRef.value?.onShow(data)
}

const initDictConfig = () => {}

const getSuperFieldList = () => {
  const fieldList = []
  fieldList.push({
    type: 'sel_search',
    value: 'whNo',
    text: '仓库代码',
    dictTable: 'conf_wh',
    dictText: 'wh_no',
    dictCode: 'wh_no'
  })
  fieldList.push({
    type: 'sel_search',
    value: 'goodsStorTypeNo',
    text: '存储类型代码',
    dictTable: 'conf_stor_type',
    dictText: 'stor_type_no',
    dictCode: 'stor_type_no'
  })
  fieldList.push({ type: 'string', value: 'binNo', text: '库位编码', dictCode: '' })
  fieldList.push({ type: 'string', value: 'binBarCode', text: '库位条码', dictCode: '' })
  fieldList.push({ type: 'string', value: 'binType', text: '库位类型', dictCode: '' })
  fieldList.push({ type: 'string', value: 'binAttr', text: '库位属性', dictCode: '' })
  fieldList.push({ type: 'string', value: 'prodAttr', text: '产品属性', dictCode: '' })
  fieldList.push({ type: 'string', value: 'maxWeight', text: '最大重量', dictCode: '' })
  fieldList.push({ type: 'string', value: 'maxTray', text: '最大托盘数', dictCode: '' })
  fieldList.push({ type: 'BigDecimal', value: 'longs', text: '长(cm)', dictCode: '' })
  fieldList.push({ type: 'BigDecimal', value: 'widths', text: '宽(cm)', dictCode: '' })
  fieldList.push({ type: 'BigDecimal', value: 'heighs', text: '高(cm)', dictCode: '' })
  fieldList.push({ type: 'string', value: 'maxVolume', text: '最大体积', dictCode: '' })
  fieldList.push({ type: 'int', value: 'stopUsing', text: '停用', dictCode: '' })
  fieldList.push({ type: 'string', value: 'moveLine', text: '动线', dictCode: '' })
  fieldList.push({ type: 'string', value: 'rfid', text: '电子标签ID', dictCode: '' })
  fieldList.push({ type: 'string', value: 'minBatch', text: '最小批量', dictCode: '' })
  fieldList.push({ type: 'string', value: 'maxBatch', text: '最大批量', dictCode: '' })
  fieldList.push({ type: 'string', value: 'grEntrance', text: '入库口', dictCode: '' })
  fieldList.push({ type: 'string', value: 'giExit', text: '出库口', dictCode: '' })
  fieldList.push({ type: 'string', value: 'binGroup', text: '仓位组别', dictCode: '' })
  fieldList.push({ type: 'string', value: 'axisX', text: 'X坐标', dictCode: '' })
  fieldList.push({ type: 'string', value: 'axisY', text: 'Y坐标', dictCode: '' })
  fieldList.push({ type: 'string', value: 'axisZ', text: 'Z坐标', dictCode: '' })
  superFieldList.value = fieldList
}

// 高级查询
const handleSuperQuery = (params) => {
  searchQuery()
}

// 生命周期钩子
onMounted(() => {
  getSuperFieldList()
})
</script>

<style scoped>
@import '~@assets/less/common.less';
</style>
