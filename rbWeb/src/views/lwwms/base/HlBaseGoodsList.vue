<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wf-url="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('卷烟名称')">
              <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入卷烟名称')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('卷烟编码')">
              <a-input v-model="queryParam.goodsNo" :placeholder="$t('请输入卷烟编码')" />
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('件条形码')">
              <a-input v-model="queryParam.jBar" :placeholder="$t('请输入件条形码')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{ $t('查询') }}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{ $t('重置') }}</a-button>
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
      <a-upload
        name="file"
        :show-upload-list="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelMainUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入物料主信息') }}</a-button>
      </a-upload>
      <a-upload
        name="file"
        :show-upload-list="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelSupUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入供应商物料信息') }}</a-button>
      </a-upload>
      <a-upload
        name="file"
        :show-upload-list="false"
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
        :field-list="superFieldList"
        ref="superQueryModalRef"
        @handle-super-query="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template #overlay>
          <a-menu>
            <a-menu-item key="1" @click="batchDel">
              <a-icon type="delete" />
              <span>{{ $t('删除') }}</span>
            </a-menu-item>
          </a-menu>
        </template>
        <a-button>
          <span>{{ $t('批量操作') }}</span>
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- 物料信息 -->
    <div class="hqhz">
      <a-modal v-model:visible="visiblehqhz" @ok="handleOkhqhz" @cancel="handleCancelhqhz" :confirm-loading="loadingHl">
        <p>物料信息</p>
        <a-form :label-col="labelCol" :wrapper-col="wrapperCol">
          <a-form-item label="仓库代码">
            <a-input v-model="formhqhz.WHSE_ID" id="WHSE_ID" placeholder="请输入仓库代码" />
          </a-form-item>
          <a-form-item label="卷烟编码">
            <a-input v-model="formhqhz.ITEM_ID" id="ITEM_ID" placeholder="请输入卷烟编码" />
          </a-form-item>
        </a-form>
      </a-modal>
    </div>

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" show-icon style="margin-bottom: 16px">
        <template #message>
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600; padding: 0 4px">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <e-table
        heading-code="HlBaseGoodsList"
        ref="tableRef"
        size="middle"
        bordered
        row-key="id"
        class="j-table-force-nowrap"
        :scroll="{ x: true }"
        :loading="loading"
        :columns="columns"
        :data-source="dataSource"
        :pagination="ipagination"
        :expanded-row-keys="expandedRowKeys"
        :row-selection="{ selectedRowKeys, onChange: onSelectChange }"
        @expand="handleExpand"
        @change="handleTableChange"
      >
        <!-- 内嵌table区域 begin -->
        <template #expanded-row-render="{ record }">
          <a-tabs tab-position="top" class="infoTabsTable">
            <a-tab-pane :tab="$t('供应商物料信息(子)')" key="baseGoodsSupply" force-render>
              <base-goods-supply-sub-table :record="record" />
            </a-tab-pane>
            <a-tab-pane :tab="$t('物料运输仓位信息(子)')" key="baseGoodsTransportStor" force-render>
              <base-goods-transport-stor-sub-table :record="record" />
            </a-tab-pane>
          </a-tabs>
        </template>

        <template #html-slot="{ text }">
          <div v-html="text"></div>
        </template>

        <template #img-slot="{ text }">
          <div style="font-size: 12px; font-style: italic">
            <span v-if="!text">{{ $t('无图片') }}</span>
            <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
          </div>
        </template>

        <template #file-slot="{ text }">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button
            v-else
            ghost
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            <span>{{ $t('下载') }}</span>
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
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <base-goods-modal ref="modalFormRef" @ok="modalFormOk" />
  </a-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseGoodsModal from './modules/HlBaseGoodsModal'
import BaseGoodsStorSubTable from './subTables/BaseGoodsStorSubTable'
import BaseGoodsSupplySubTable from './subTables/BaseGoodsSupplySubTable'
import BaseGoodsChangeUnitSubTable from './subTables/BaseGoodsChangeUnitSubTable'
import BaseGoodsTransportStorSubTable from './subTables/BaseGoodsTransportStorSubTable'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

// 使用mixin
const {
  dataSource, ipagination, loading, selectedRowKeys, queryParam, toggleSearchStatus,
  tokenHeader, tableRef, modalFormRef, superQueryModalRef,
  searchQuery, searchReset, handleToggleSearch, handleAdd, handleEdit,
  handleDelete, handleDetail, handleExportXls, handleImportExcel,
  modalFormOk, handleSuperQuery, batchDel, onClearSelected,
  onSelectChange, handleTableChange, getImgView, downloadFile,
  selectionRows, loadData
} = JeecgListMixin()

// 组件引用
const modalForm = modalFormRef
const table = tableRef
const superQueryModal = superQueryModalRef

// 响应式数据
const visiblehqhz = ref(false)
const loadingHl = ref(false)
const formhqhz = ref({
  WHSE_ID: '',
  ITEM_ID: ''
})
const expandedRowKeys = ref([])
const superFieldList = ref([])
const imgUrl = ref('')

// 表单布局
const labelCol = {
  xs: { span: 28 },
  sm: { span: 5 }
}
const wrapperCol = {
  xs: { span: 28 },
  sm: { span: 12 }
}

// URL配置
const url = {
  list: '/base/baseGoods/list',
  delete: '/base/baseGoods/delete',
  deleteBatch: '/base/baseGoods/deleteBatch',
  exportXlsUrl: '/base/baseGoods/exportXls',
  importExcelUrl: '/base/baseGoods/importExcel',
  importExcelMain: '/base/baseGoods/importExcelMain',
  importExcelSup: '/base/baseGoods/importExcelSup',
  importExcelTrans: '/base/baseGoods/importExcelTrans'
}

// 计算属性
const importExcelUrl = computed(() => {
  return window._CONFIG.domianURL + url.importExcelUrl
})
const importExcelMainUrl = computed(() => {
  return window._CONFIG.domianURL + url.importExcelMain
})
const importExcelSupUrl = computed(() => {
  return window._CONFIG.domianURL + url.importExcelSup
})
const importExcelTransUrl = computed(() => {
  return window._CONFIG.domianURL + url.importExcelTrans
})

// 表头配置
const columns = ref([
  {
    title: $t('操作'),
    dataIndex: 'action',
    align: 'center',
    fixed: 'left',
    width: 147,
    slots: { customRender: 'action' }
  },
  {
    title: $t('卷烟名称'),
    align: 'center',
    dataIndex: 'goodsName'
  },
  {
    title: $t('卷烟编码'),
    align: 'center',
    dataIndex: 'goodsNo'
  },
  {
    title: $t('件条形码'),
    align: 'center',
    dataIndex: 'jbar'
  },
  {
    title: $t('件长'),
    align: 'center',
    dataIndex: 'khlongs'
  },
  {
    title: $t('件宽'),
    align: 'center',
    dataIndex: 'khwidths'
  },
  {
    title: $t('件高'),
    align: 'center',
    dataIndex: 'khheighs'
  },
  {
    title: $t('件重'),
    align: 'center',
    dataIndex: 'gw'
  },
  {
    title: $t('剁型数量'),
    align: 'center',
    dataIndex: 'trayProp'
  },
  {
    title: $t('剁型代码'),
    align: 'center',
    dataIndex: 'attr1'
  },
  {
    title: $t('自然件条数'),
    align: 'center',
    dataIndex: 'mtrrateqty'
  },
  {
    title: $t('条支比率'),
    align: 'center',
    dataIndex: 'tsize'
  },
  {
    title: $t('件支比率'),
    align: 'center',
    dataIndex: 'jsize'
  },
  {
    title: $t('万支支比率'),
    align: 'center',
    dataIndex: 'wsize'
  }
])

// 物料信息模态框
const showModalHqhz = () => {
  visiblehqhz.value = true
}

const handleOkhqhz = () => {
  loadingHl.value = true
  const params = formhqhz.value
  postAction('/cqwz/receive/pushStoreIn', params).then((res) => {
    loadingHl.value = false
    if (res.success) {
      console.success(res.message)
      visiblehqhz.value = false
    } else {
      console.error(res.message)
    }
  })
}

const handleCancelhqhz = () => {
  visiblehqhz.value = false
}

// 导出Excel
const handleExportXls1 = (type) => {
  if (type == '物料资料(主)') {
    url.exportXlsUrl = '/base/baseGoods/exportXls'
    handleExportXls(type)
  } else if (type == '物料运输数据') {
    url.exportXlsUrl = '/base/baseGoods/exportXls1'
    handleExportXls(type)
  } else if (type == '全部数据') {
    url.exportXlsUrl = '/base/baseGoods/exportXls2'
    handleExportXls(type)
  } else if (type == '供应商物料信息') {
    url.exportXlsUrl = '/base/baseGoods/exportXlssup'
    handleExportXls(type)
  }
}

// 处理行展开
const handleExpand = (expanded, record) => {
  expandedRowKeys.value = []
  if (expanded === true) {
    expandedRowKeys.value.push(record.id)
  }
}

// 获取高级查询字段
const getSuperFieldList = () => {
  const fieldList = []
  fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
  fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'gw', text: '物料件号外部', dictCode: '' })
  fieldList.push({ type: 'string', value: 'jbar', text: '物料层次', dictCode: '' })
  fieldList.push({ type: 'string', value: 'jsize', text: '件支比率', dictCode: '' })
  fieldList.push({ type: 'string', value: 'tsize', text: '条支比率', dictCode: '' })
  fieldList.push({ type: 'string', value: 'wsize', text: '万支支比率', dictCode: '' })
  fieldList.push({ type: 'string', value: 'khheighs', text: '件高', dictCode: '' })
  fieldList.push({ type: 'int', value: 'khlongs', text: '件长', dictCode: '' })
  fieldList.push({ type: 'int', value: 'khwidths', text: '件宽', dictCode: '' })
  fieldList.push({ type: 'int', value: 'mtrrateqty', text: '自然件条数', dictCode: '' })
  fieldList.push({ type: 'int', value: 'trayProp', text: '垛型数量', dictCode: '' })
  fieldList.push({ type: 'string', value: 'attr1', text: '剁型代码', dictCode: '' })
  superFieldList.value = fieldList
}

// 生命周期
onMounted(() => {
  getSuperFieldList()
  getOperateList('wms/base/BaseGoodsList').then((res) => {
    imgUrl.value = res
  })
})
</script>
<style lang="less">
@import '~@assets/less/common.less';
</style>
