<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item label="单位代码">
              <a-input placeholder="请输入单位代码" v-model="queryParam.omsUnitCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item label="单位名称">
              <a-input placeholder="请输入单位名称" v-model="queryParam.omsUnitZhName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item label="英文名称">
              <a-input placeholder="请输入英文名称" v-model="queryParam.omsUnitEnName"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="国际度量衡换算值">
                <a-input placeholder="请输入国际度量衡换算值" v-model="queryParam.omsUnitChange"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="单位类型">
                <a-input placeholder="请输入单位类型" v-model="queryParam.omsUnitType"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="停用">
                <a-input placeholder="请输入停用" v-model="queryParam.omsUnitDel"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item label="备注">
                <a-input placeholder="请输入备注" v-model="queryParam.omsRemark"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开' ) }}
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
      <a-button type="primary" icon="download" @click="handleExportXls('oms_unit')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :show-upload-list="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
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
              <a-icon type="delete" />{{ $t('删除') }}
            </a-menu-item>
          </a-menu>
        </template>
        <a-button style="margin-left: 8px">
          批量操作
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <a-table
        ref="tableRef"
        size="middle"
        :scroll="{x:true}"
        bordered
        row-key="id"
        :columns="columns"
        :data-source="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :row-selection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
        <template #html-slot="{ text }">
          <div v-html="text"></div>
        </template>
        <template #img-slot="{ text }">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template #file-slot="{ text }">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
          >{{ $t('下载') }}</a-button>
        </template>

        <template #action="{ text, record }">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">
              更多
              <a-icon type="down" />
            </a>
            <template #overlay>
              <a-menu>
                <a-menu-item>
                  <a @click="handleDetail(record)">{{ $t('详情') }}</a>
                </a-menu-item>
                <a-menu-item>
                  <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                    <a>{{ $t('删除') }}</a>
                  </a-popconfirm>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </template>
      </a-table>
    </div>

    <oms-unit-modal ref="modalFormRef" @ok="modalFormOk"></oms-unit-modal>
  </a-card>
</template>

<script setup>
import '@/assets/less/TableExpand.less'
import { ref, computed, onMounted } from 'vue'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OmsUnitModal from './modules/OmsUnitModal'

// 使用mixin
const {
  dataSource, ipagination, loading, selectedRowKeys, queryParam, toggleSearchStatus,
  tokenHeader, tableRef, modalFormRef, superQueryModalRef,
  searchQuery, searchReset, handleToggleSearch, handleAdd, handleEdit,
  handleDelete, handleDetail, handleExportXls, handleImportExcel,
  modalFormOk, handleSuperQuery, batchDel, onClearSelected,
  onSelectChange, handleTableChange, getImgView, downloadFile
} = JeecgListMixin()

// 组件
const modalForm = modalFormRef
const table = tableRef
const superQueryModal = superQueryModalRef

// 表头配置
const columns = ref([
  {
    title: '#',
    dataIndex: '',
    key: 'rowIndex',
    width: 60,
    align: 'center',
    customRender: function(t, r, index) {
      return parseInt(index) + 1
    }
  },
  {
    title: '操作',
    dataIndex: 'action',
    align: 'center',
    width: 147,
    slots: { customRender: 'action' }
  },
  {
    title: '单位代码',
    align: 'center',
    dataIndex: 'omsUnitCode'
  },
  {
    title: '单位名称',
    align: 'center',
    dataIndex: 'omsUnitZhName'
  },
  {
    title: '英文名称',
    align: 'center',
    dataIndex: 'omsUnitEnName'
  },
  {
    title: '国际度量衡换算值',
    align: 'center',
    dataIndex: 'omsUnitChange'
  },
  {
    title: '单位类型',
    align: 'center',
    dataIndex: 'omsUnitType'
  },
  {
    title: '停用',
    align: 'center',
    dataIndex: 'omsUnitDel'
  },
  {
    title: '备注',
    align: 'center',
    dataIndex: 'omsRemark'
  }
])

// URL配置
const url = {
  list: '/jeeoms/omsUnit/list',
  delete: '/jeeoms/omsUnit/delete',
  deleteBatch: '/jeeoms/omsUnit/deleteBatch',
  exportXlsUrl: '/jeeoms/omsUnit/exportXls',
  importExcelUrl: 'jeeoms/omsUnit/importExcel'
}

// 导入Excel URL
const importExcelUrl = computed(() => {
  return `${window._CONFIG.domianURL}/${url.importExcelUrl}`
})

// 高级查询字段列表
const superFieldList = ref([])

// 初始化字典配置
const initDictConfig = () => {
}

// 获取高级查询字段
const getSuperFieldList = () => {
  const fieldList = []
  fieldList.push({ type: 'string', value: 'omsUnitCode', text: '单位代码', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsUnitZhName', text: '单位名称', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsUnitEnName', text: '英文名称', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsUnitChange', text: '国际度量衡换算值', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsUnitType', text: '单位类型', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsUnitDel', text: '停用', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omsRemark', text: '备注', dictCode: '' })
  superFieldList.value = fieldList
}

// 生命周期
onMounted(() => {
  getSuperFieldList()
})
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
