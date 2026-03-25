<template>
  <a-card :bordered="false">
    <OperateGuidance :wf-url="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('载具码')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.stackNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料编码')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.goodsNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.goodsName"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.suplyCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.suplyName"></a-input>
            </a-form-item>
          </a-col> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('存储类型编码')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.storTypeNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('库存类型')">
                <j-dict-select-tag
                  type="list"
                  v-model="queryParam.storageType"
                  dict-code="stack_type"
                  :placeholder="$t('请选择')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('库位编码')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.storageCode"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:sskcClear'">{{ $t('清空') }}</a>
      </div>

      <e-table
        ref="tableRef"
        size="middle"
        :scroll="{x:true}"
        bordered
        row-key="index"
        :columns="columns"
        :data-source="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :row-selection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange">

        <template #html-slot="{ text }">
          <div v-html="text"></div>
        </template>
        <template #img-slot="{ text }">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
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
            v-has="'admin:sskcDwLoad'">
            {{ $t('下载') }}
          </a-button>
        </template>

        <template #action="{ text, record }">
          <a @click="handleEdit(record)" v-has="'admin:sskcTz'">{{ $t('调账') }}</a>
          <a-divider type="vertical" v-has="'admin:sskcTz'"/>
          <!--

          <a-divider type="vertical" v-has="'admin:sskcTz'"/> -->
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <template #overlay>
              <a-menu>
                <a-menu-item>
                  <a @click="handleDetail(record)">{{$t('详情')}}</a>
                </a-menu-item>
                <a-menu-item>
                  <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                    <a>{{$t('删除')}}</a>
                  </a-popconfirm>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown> -->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm> -->
        </template>

      </e-table>
    </div>

    <oms-stock-modal ref="modalFormRef" @ok="modalFormOk"></oms-stock-modal>
  </a-card>
</template>

<script setup>
  import '@/assets/less/TableExpand.less'
  import { ref, computed, onMounted } from 'vue'
  import { useStore } from 'vuex'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OmsStockModal from './modules/OmsStockModal'
  import { getAction, postAction, getOperateList } from '@/api/manage'
  import OperateGuidance from '@/views/wms/lc/OperateGuidance'
  import { squareSqlKey } from '@/utils/util'

  // 使用store
  const store = useStore()

  // 计算默认supplierCode
  const getDefaultSupplierCode = () => {
    return squareSqlKey(store.getters.authSql.supplyAuthSql, '(', ')').replace(/\'/g, '')
  }

  // 使用mixin
  const {
    dataSource, ipagination, loading, selectedRowKeys, queryParam, toggleSearchStatus,
    tokenHeader, tableRef, modalFormRef, superQueryModalRef,
    searchQuery, searchReset: originalSearchReset, handleToggleSearch, handleAdd, handleEdit: originalHandleEdit,
    handleDelete, handleDetail: originalHandleDetail, handleExportXls, handleImportExcel,
    modalFormOk, handleSuperQuery, batchDel, onClearSelected,
    onSelectChange, handleTableChange, getImgView, downloadFile,
    loadData
  } = JeecgListMixin()

  // 组件引用
  const modalForm = modalFormRef
  const table = tableRef

  // 响应式数据
  const imgUrl = ref('')
  const suplyCode = ref(getDefaultSupplierCode())
  const superFieldList = ref([])

  // 初始化queryParam
  queryParam.value = {
    suplyCode: suplyCode.value
  }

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
      title: $t('物料编码'),
      align: 'center',
      dataIndex: 'goodsNo'
    },
    {
      title: $t('物料名称'),
      align: 'center',
      dataIndex: 'goodsName'
    },
    {
      title: $t('存储类型编码'),
      align: 'center',
      dataIndex: 'storTypeNo'
    },
    {
      title: $t('库存类型'),
      align: 'center',
      dataIndex: 'storageType'
    },
    {
      title: $t('库位编码'),
      align: 'center',
      dataIndex: 'storageCode'
    },
    {
      title: $t('库存数量'),
      align: 'center',
      dataIndex: 'stockNum'
    },
    {
      title: $t('可用数量'),
      align: 'center',
      dataIndex: 'useableNum'
    },
    {
      title: $t('单位'),
      align: 'center',
      dataIndex: 'unit'
    },
    {
      title: $t('批次'),
      align: 'center',
      dataIndex: 'produceBatchNo'
    },
    {
      title: $t('载具码'),
      align: 'center',
      dataIndex: 'stackNo'
    },
    {
      title: $t('存储名称'),
      align: 'center',
      dataIndex: 'storTypeName'
    },
    {
      title: $t('供应商名称'),
      align: 'center',
      dataIndex: 'suplyName'
    },
    {
      title: $t('收货单号'),
      align: 'center',
      dataIndex: 'imNo'
    },
    {
      title: $t('库存唯一编号'),
      align: 'center',
      dataIndex: 'uniqueNo'
    },
    {
      title: $t('仓库'),
      align: 'center',
      dataIndex: 'whNo'
    },
    {
      title: $t('生产日期'),
      align: 'center',
      dataIndex: 'imBatchNo'
    }
  ])

  // URL配置
  const url = {
    list: '/busi/busiStock/getStockWvListPage',
    delete: '/busi/busiStock/delete',
    deleteBatch: '/busi/busiStock/deleteBatch',
    exportXlsUrl: '/busi/busiStock/exportXls',
    importExcelUrl: 'busi/busiStock/importExcel'
  }

  // 导入Excel URL
  const importExcelUrl = computed(() => {
    return `${window._CONFIG.domianURL}/${url.importExcelUrl}`
  })

  // 重写searchReset方法
  const searchReset = () => {
    queryParam.value = { suplyCode: suplyCode.value }
    loadData(1)
  }

  // 重写handleEdit方法
  const handleEdit = (record) => {
    modalForm.value.edit(record)
    modalForm.value.title = '调账'
    modalForm.value.disableSubmit = true
    modalForm.value.status = 1
  }

  // 重写handleDetail方法
  const handleDetail = (record) => {
    modalForm.value.edit(record)
    modalForm.value.title = $t('详情')
    modalForm.value.disableSubmit = true
    modalForm.value.disableSubmit1 = true
    modalForm.value.status = 2
  }

  // 初始化字典配置
  const initDictConfig = () => {
  }

  // 获取高级查询字段
  const getSuperFieldList = () => {
    const fieldList = []
    fieldList.push({ type: 'string', value: 'goodsNo', text: '物料编码', dictCode: '' })
    fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
    fieldList.push({ type: 'int', value: 'isXuni', text: '是否虚拟件', dictCode: '' })
    fieldList.push({ type: 'string', value: 'storageType', text: '库存类型', dictCode: '' })
    fieldList.push({ type: 'string', value: 'storageCode', text: '库位编码', dictCode: '' })
    fieldList.push({ type: 'BigDecimal', value: 'stockNum', text: '库存数量', dictCode: '' })
    fieldList.push({ type: 'BigDecimal', value: 'useableNum', text: '可用数量', dictCode: '' })
    fieldList.push({ type: 'string', value: 'unit', text: '单位', dictCode: '' })
    fieldList.push({ type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' })
    fieldList.push({ type: 'string', value: 'stackNo', text: '载具码', dictCode: '' })
    superFieldList.value = fieldList
  }

  // 生命周期
  onMounted(() => {
    getSuperFieldList()
    getOperateList('wms/busi/BusiStockList').then(res => {
      console.log(res, 'aoaoaoaoao')
      imgUrl.value = res
    })
  })
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
