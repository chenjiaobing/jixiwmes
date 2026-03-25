<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入物料名称')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input v-model="queryParam.goodsNo" :placeholder="$t('请输入物料件号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料分类编码')">
              <a-input v-model="queryParam.goodsType" :placeholder="$t('请输入物料分类编码')" />
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料特殊属性')">
              <j-search-select-tag v-model="queryParam.goodsProperty" dict="goods_property" :placeholder="$t('请选择物料特殊属性')"/>
            </a-form-item>
          </a-col>
          <!--          <a-col :xl="6" :lg="7" :md="8" :sm="24">-->
          <!--            <a-form-item :label="$t('物料件号外部')">-->
          <!--              <a-input v-model="queryParam.goodsNoOut" :placeholder="$t('请输入物料件号外部')" />-->
          <!--            </a-form-item>-->
          <!--          </a-col>-->
          <!-- <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料层次')">
                <a-input v-model="queryParam.goodsFold" :placeholder="$t('请输入物料层次')" />
              </a-form-item>
            </a-col>
          </template> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{ $t('查询') }}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{ $t('重置') }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" icon="plus"v-has="'admin:goodsAdd'"@click="handleAdd">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls1('物料资料(主)')">{{
        $t('导出物料(主)')
      }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls1('物料运输数据')">{{
        $t('导出物料仓储运输信息')
      }}</a-button>
      <!-- <a-button type="primary" icon="download" @click="handleExportXls1('全部数据')">{{$t('全部数据')}}</a-button> -->
      <!-- <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{$t('导入物料全部信息')}}</a-button>
      </a-upload> -->
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelMainUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入物料主信息') }}</a-button>
      </a-upload>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelSupUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入供应商物料信息') }}</a-button>
      </a-upload>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelTransUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入物料仓储运输信息') }}</a-button>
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
              v-has="'admin:goodsdelete'"
              <a-icon type="delete" />
              <span>{{ $t('删除') }}</span>
            </a-menu-item>
          </a-menu>
        </template>
        <!--        <a-button>-->
        <!--          <span>{{ $t('批量操作') }}</span>-->
        <!--          <a-icon type="down" />-->
        <!--        </a-button>-->
      </a-dropdown>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px">
        <template #message>
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600; padding: 0 4px">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <e-table
        headingCode="BaseGoodsList"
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
        <template #expanded-row-render="{ record }">
          <a-tabs tab-position="top" class="infoTabsTable">
            <!-- <a-tab-pane :tab="$t('物料仓储数据(子)')" key="baseGoodsStor" force-render>
              <base-goods-stor-sub-table :record="record"/>
            </a-tab-pane>-->
            <a-tab-pane :tab="$t('供应商物料信息(子)')" key="baseGoodsSupply" force-render>
              <base-goods-supply-sub-table :record="record" />
            </a-tab-pane>
            <!-- <a-tab-pane :tab="$t('物料转换单位(子)')" key="baseGoodsChangeUnit" force-render>
              <base-goods-change-unit-sub-table :record="record"/>
            </a-tab-pane>-->
            <a-tab-pane :tab="$t('物料运输仓位信息(子)')" key="baseGoodsTransportStor" force-render>
              <base-goods-transport-stor-sub-table :record="record" />
            </a-tab-pane>
          </a-tabs>
        </template>
        <!-- 内嵌table区域 end -->

        <template #htmlSlot="{ text }">
          <div v-html="text"></div>
        </template>

        <template #imgSlot="{ text }">
          <div style="font-size: 12px; font-style: italic">
            <span v-if="!text">{{ $t('无图片') }}</span>
            <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
          </div>
        </template>

        <template #fileSlot="{ text }">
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
          <a v-has="'admin:handleEdit'" @click="handleEdit(record)">{{ $t('编辑') }}</a>
          <a-divider type="vertical" />
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">
              <span>更多 <a-icon type="down"/></span>
            </a>
            <template #overlay>
              <a-menu>
                <a-menu-item>
                  <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                    <a>{{$t('删除')}}</a>
                  </a-popconfirm>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>-->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" />

          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a v-has="'admin:handleDelete'">{{ $t('删除') }}</a>
          </a-popconfirm>
        </template>
      </e-table>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <base-goods-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseGoodsModal from './modules/BaseGoodsModal'
import BaseGoodsStorSubTable from './subTables/BaseGoodsStorSubTable'
import BaseGoodsSupplySubTable from './subTables/BaseGoodsSupplySubTable'
import BaseGoodsChangeUnitSubTable from './subTables/BaseGoodsChangeUnitSubTable'
import BaseGoodsTransportStorSubTable from './subTables/BaseGoodsTransportStorSubTable'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

// 组件注册
const components = {
  BaseGoodsModal,
  BaseGoodsStorSubTable,
  BaseGoodsSupplySubTable,
  BaseGoodsChangeUnitSubTable,
  BaseGoodsTransportStorSubTable,
  OperateGuidance
}

// 响应式数据
const imgUrl = ref('')
const expandedRowKeys = ref([])
const superFieldList = ref([])

// 定义表头
const columns = [
  {
    title: $t('物料名称'),
    align: 'center',
    dataIndex: 'goodsName'
  },
  {
    title: $t('物料件号'),
    align: 'center',
    dataIndex: 'goodsNo'
  },
  {
    title: $t('物料层次'),
    align: 'center',
    dataIndex: 'goodsFold'
  },
  {
    title: $t('基本单位'),
    align: 'center',
    dataIndex: 'basicUnit'
  },
  {
    title: $t('有效期（天）'),
    align: 'center',
    dataIndex: 'actDay'
  },
  {
    title: $t('物料分类'),
    align: 'center',
    dataIndex: 'goodsType'
  },
  {
    title: $t('物料用途'),
    align: 'center',
    dataIndex: 'goodsGroup_dictText'
  },
  {
    title: $t('是否启用效期管理'),
    align: 'center',
    dataIndex: 'isActDay_dictText'
  },
  {
    title: $t('是否需要复核数量'),
    align: 'center',
    dataIndex: 'isConfirm_dictText'
  },
  {
    title: $t('是否需要稽核'),
    align: 'center',
    dataIndex: 'isRecheck_dictText'
  },
  {
    title: $t('是否启用批次'),
    align: 'center',
    dataIndex: 'isBatch_dictText'
  },
  {
    title: $t('是否启用原厂批次'),
    align: 'center',
    dataIndex: 'isSourceBatch_dictText'
  },
  {
    title: $t('适用车型'),
    align: 'center',
    dataIndex: 'goodsGroupOut'
  },
  {
    title: $t('总库存上限'),
    align: 'center',
    dataIndex: 'maxStock'
  },
  {
    title: $t('总库存下限'),
    align: 'center',
    dataIndex: 'minStock'
  },
  {
    title: $t('备注'),
    align: 'center',
    dataIndex: 'remark'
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

// 使用混合器
const {
  dataSource,
  loading,
  ipagination,
  queryParam,
  selectedRowKeys,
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
  modalFormOk
} = JeecgListMixin({
  name: 'BaseGoodsList',
  columns,
  url,
  dictOptions: {}
})

// 自定义方法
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
  }
}

const initDictConfig = () => {
}

const handleExpand = (expanded, record) => {
  expandedRowKeys.value = []
  if (expanded === true) {
    expandedRowKeys.value.push(record.id)
  }
}

const getSuperFieldList = () => {
  const fieldList = []
  fieldList.push({ type: 'string', value: 'attr3', text: '备用3', dictCode: '' })
  fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
  fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'goodsNoOut', text: '物料件号外部', dictCode: '' })
  fieldList.push({ type: 'string', value: 'goodsFold', text: '物料层次', dictCode: '' })
  fieldList.push({ type: 'string', value: 'basicUnit', text: '基本单位', dictCode: '' })
  fieldList.push({ type: 'string', value: 'actDay', text: '有效期（天）', dictCode: '' })
  fieldList.push({ type: 'string', value: 'goodsType', text: '物料分类', dictCode: '' })
  fieldList.push({ type: 'string', value: 'goodsGroup', text: '物料用途', dictCode: '' })
  fieldList.push({ type: 'int', value: 'isActDay', text: '是否启用效期管理', dictCode: 'is_select' })
  fieldList.push({ type: 'int', value: 'isBatch', text: '是否启用批次', dictCode: 'is_select' })
  fieldList.push({ type: 'int', value: 'isSourceBatch', text: '是否启用原厂批次', dictCode: 'is_select' })
  fieldList.push({ type: 'string', value: 'goodsGroupOut', text: '适用车型', dictCode: '' })
  fieldList.push({ type: 'string', value: 'maxStock', text: '总库存上限', dictCode: '' })
  fieldList.push({ type: 'string', value: 'minStock', text: '总库存下限', dictCode: '' })
  fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
  superFieldList.value = fieldList
}

// 生命周期钩子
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
