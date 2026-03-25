<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="4" :md="4" :sm="4">
            <a-form-item label="BOM类型">
              <j-dict-select-tag v-model="queryParam.assemblyType" dict-code="assemby_type" placeholder="请选择" />
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="4" :md="4" :sm="4">
            <a-form-item label="序号">
              <a-input placeholder=" " v-model="queryParam.seq" />
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="4" :md="4" :sm="4">
            <a-form-item label="物料件号">
              <a-input placeholder=" " v-model="queryParam.motherNo1"></a-input>
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="物料名称">
              <a-input placeholder="" v-model="queryParam.wholeZhName"></a-input>
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{$t('重置')}}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开' )}}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('bom主表')">{{$t('导出')}}</a-button>
      <a-upload 
        name="file" 
        :show-upload-list="false" 
        :multiple="false" 
        :headers="tokenHeader" 
        :action="importExcelUrl" 
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query 
        :field-list="superFieldList" 
        ref="superQueryModalRef" 
        @handle-super-query="handleSuperQuery"
      ></j-super-query>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>

      <a-table
        ref="tableRef"
        size="middle"
        bordered
        row-key="seq"
        class="j-table-force-nowrap"
        :scroll="{x:true}"
        :columns="columns"
        :data-source="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :row-selection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type:'radio'}"
        :custom-row="clickThenSelect"
        @change="handleTableChange"
      >
        <template #html-slot="{ text }">
          <div v-html="text"></div>
        </template>
        <template #img-slot="{ text }">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无图片')}}</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template #file-slot="{ text }">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
          >
            下载
          </a-button>
        </template>

        <template #action="{ text, record }">
          <a @click="handleEdit(record)">{{$t('编辑')}}</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <template #overlay>
              <a-menu>
                <a-menu-item>
                  <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                    <a>{{$t('删除')}}</a>
                  </a-popconfirm>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </template>
      </a-table>
    </div>

    <a-tabs default-active-key="1">
      <a-tab-pane tab="子件" key="1" >
        <OmsBomChildrenList :main-id="selectedMainId" />
      </a-tab-pane>
    </a-tabs>

    <omsBom-modal ref="modalFormRef" @ok="modalFormOk"></omsBom-modal>
  </a-card>
</template>

<script setup>
  import { ref, computed, onMounted } from 'vue'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OmsBomModal from './modules/OmsBomModal'
  import { getAction } from '@/api/manage'
  import OmsBomChildrenList from './OmsBomChildrenList'
  import '@/assets/less/TableExpand.less'

  // 使用mixin
  const {
    dataSource, ipagination, loading, selectedRowKeys, queryParam, toggleSearchStatus,
    tokenHeader, tableRef, modalFormRef, superQueryModalRef,
    searchQuery, searchReset, handleToggleSearch, handleAdd, handleEdit,
    handleDelete, handleDetail, handleExportXls, handleImportExcel,
    modalFormOk, handleSuperQuery, batchDel, onClearSelected,
    onSelectChange, handleTableChange, getImgView, downloadFile,
    selectionRows
  } = JeecgListMixin()

  // 组件引用
  const modalForm = modalFormRef
  const table = tableRef
  const superQueryModal = superQueryModalRef

  // 响应式数据
  const selectedMainId = ref('')
  const superFieldList = ref([])

  // 表头配置
  const columns = ref([
    {
      title: 'BOM类型',
      align: 'center',
      dataIndex: 'assemblyType'
    },
    {
      title: '序号',
      align: 'center',
      dataIndex: 'seq'
    },
    {
      title: '物料件号',
      align: 'center',
      dataIndex: 'motherNo1'
    },
    {
      title: '物料名称',
      align: 'center',
      dataIndex: 'wholeZhName',
      customCell: () => {
        return {
          style: {
            width: '200px',
            overflow: 'hidden',
            whiteSpace: 'nowrap',
            textOverflow: 'ellipsis',
            cursor: 'pointer',
          },
        }
      },
      customRender: (text, record) => {
        return h('a-tooltip', { placement: 'topLeft', title: text }, {
          default: () => text ? (text.length > 10 ? text.substring(0, 10) + '...' : text) : ''
        })
      },
    },
    {
      title: '单位',
      align: 'center',
      dataIndex: 'unit'
    },
    {
      title: '供应商代码',
      align: 'center',
      dataIndex: 'wholeSupplyNo'
    },
    {
      title: '供应商名称',
      align: 'center',
      dataIndex: 'wholeSupply'
    },
    {
      title: '操作',
      dataIndex: 'action',
      align: 'center',
      fixed: 'right',
      width: 147,
      slots: { customRender: 'action' },
    }
  ])

  // URL配置
  const url = {
    list: "/base/baseBom/list",
    delete: "/base/baseBom/delete",
    deleteBatch: "/base/baseBom/deleteBatch",
    exportXlsUrl: "/base/baseBom/exportXls",
    importExcelUrl: "base/baseBom/importExcel",
  }

  // 导入Excel URL
  const importExcelUrl = computed(() => {
    return `${window._CONFIG['domianURL']}/${url.importExcelUrl}`
  })

  // 自定义行点击事件
  const clickThenSelect = (record) => {
    return {
      on: {
        click: () => {
          onSelectChange(record.seq.split(","), [record])
        }
      }
    }
  }

  // 重写选择变更事件
  const originalOnSelectChange = onSelectChange
  const onSelectChange = (selectedRowKeys, selectionRows) => {
    selectedMainId.value = selectedRowKeys[0]
    originalOnSelectChange(selectedRowKeys, selectionRows)
  }

  // 重写清空选择事件
  const originalOnClearSelected = onClearSelected
  const onClearSelected = () => {
    originalOnClearSelected()
    selectedMainId.value = ''
  }

  // 重写加载数据方法
  const loadData = (arg) => {
    if (!url.list) {
      return
    }
    // 加载数据 若传入参数1则加载第一页的内容
    if (arg === 1) {
      ipagination.value.current = 1
    }
    onClearSelected()
    const params = getQueryParams() // 查询条件
    loading.value = true
    getAction(url.list, params).then((res) => {
      if (res.success) {
        dataSource.value = res.result.records
        ipagination.value.total = res.result.total
      }
      if (res.code === 510) {
        console.warn(res.message)
      }
      loading.value = false
    })
  }

  // 获取高级查询字段
  const getSuperFieldList = () => {
    let fieldList = []
    fieldList.push({ type: 'string', value: 'seq', text: '序号', dictCode: '' })
    fieldList.push({ type: 'popup', value: 'motherNo1', text: '母件号1', popup: { code: 'base_goods', field: 'goods_no', orgFields: 'goods_no', destFields: 'motherNo1' } })
    fieldList.push({ type: 'string', value: 'motherNo2', text: '母件号2', dictCode: '' })
    fieldList.push({ type: 'string', value: 'motherNo3', text: '母件号3', dictCode: '' })
    fieldList.push({ type: 'string', value: 'wholeZhName', text: '总成中文名称', dictCode: '' })
    fieldList.push({ type: 'string', value: 'wholeEnName', text: '总成英文名称', dictCode: '' })
    fieldList.push({ type: 'popup', value: 'wholeSupplyNo', text: '总成供应商代码', popup: { code: 'base_supply', field: 'supply_no', orgFields: 'supply_no', destFields: 'supplyNo' } })
    fieldList.push({ type: 'string', value: 'wholeSupply', text: '总成供应商', dictCode: '' })
    superFieldList.value = fieldList
  }

  // 初始化字典配置
  const initDictConfig = () => {
  }

  // 生命周期
  onMounted(() => {
    getSuperFieldList()
  })
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>