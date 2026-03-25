<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('收货单号')" >
              <a-input :placeholder="$t('请输入')" v-model="queryParam.imNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('订单类型')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.orderType"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('原订单号')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.linkNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('状态')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsShipmentsStatus"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('oms_busi_im')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :show-upload-list="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :field-list="superFieldList" ref="superQueryModalRef" @handle-super-query="handleSuperQuery"></j-super-query>
      <a-button type="primary" icon="download" @click="downloadExcel('采购订单信息模板')">{{ $t('Excel模板下载') }}</a-button>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template #overlay>
          <a-menu>
            <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{ $t('删除') }}</a-menu-item>
          </a-menu>
        </template>
        <a-button style="margin-left: 8px"> {{ $t('批量操作') }} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}   <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }} </a>
      </div>

      <a-table
        ref="tableRef"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :scroll="{x:true}"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :row-selection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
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
            @click="downloadFile(text)">
            {{ $t('下载') }}
          </a-button>
        </template>

        <template #action="{ record }">
          <span v-if="record.omsShipmentsStatus == '待推送'">
            <a-popconfirm :title="$t('确定推送WMS吗?')" @confirm="() => pushWMS(record)">
              <a>{{ $t('推送WMS') }}</a>
            </a-popconfirm>
            <a-divider type="vertical" />
            <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
            <a-divider type="vertical" />
          </span>
          <a-dropdown>
            <a class="ant-dropdown-link">{{ $t('更多') }} <a-icon type="down" /></a>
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

    <OmsPutInListModel ref="modalFormRef" @ok="modalFormOk"/>
  </a-card>
</template>

<script setup>
  import { ref, computed, onMounted } from 'vue'
  import { getAction, downFile } from '@/api/manage'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OmsPutInListModel from './modules/OmsPutInListModel'
  import '@/assets/less/TableExpand.less'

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
  const superFieldList = ref([])

  // URL配置
  const url = {
    list: '/jeeoms/omsBusiIm/list',
    delete: '/jeeoms/omsBusiIm/delete',
    deleteBatch: '/jeeoms/omsBusiIm/deleteBatch',
    exportXlsUrl: '/jeeoms/omsBusiIm/exportXls',
    importExcelUrl: 'jeeoms/omsBusiIm/importExcel'
  }

  // 导入Excel URL
  const importExcelUrl = computed(() => {
    return `${window._CONFIG.domianURL}/${url.importExcelUrl}`
  })

  // 表头配置
  const columns = ref([
    {
      title: $t('操作'),
      dataIndex: 'action',
      align: 'center',
      width: 147,
      slots: { customRender: 'action' }
    },
    {
      title: $t('收货单号'),
      align: 'center',
      dataIndex: 'imNo'
    },
    {
      title: $t('订单类型'),
      align: 'center',
      dataIndex: 'orderType_dictText'
    },
    {
      title: $t('货物来源'),
      align: 'center',
      dataIndex: 'shPlace_dictText'
    },
    {
      title: $t('供应商代码'),
      align: 'center',
      dataIndex: 'suplyCode'
    },
    {
      title: $t('供应商名称'),
      align: 'center',
      dataIndex: 'suplyName'
    },
    {
      title: $t('原订单号'),
      align: 'center',
      dataIndex: 'omsOriginalorderNumber'
    },
    {
      title: $t('状态'),
      align: 'center',
      dataIndex: 'omsShipmentsStatus'
    },
    {
      title: $t('是否预约'),
      align: 'center',
      dataIndex: 'isYuyue_dictText'
    },
    {
      title: $t('实际到货时间'),
      align: 'center',
      dataIndex: 'actTime'
    },
    {
      title: $t('司机姓名'),
      align: 'center',
      dataIndex: 'driver'
    },
    {
      title: $t('司机电话'),
      align: 'center',
      dataIndex: 'driverTel'
    },
    {
      title: $t('车牌号'),
      align: 'center',
      dataIndex: 'carNo'
    },
    {
      title: $t('优先级'),
      align: 'center',
      dataIndex: 'priority_dictText'
    },
    {
      title: $t('创建人'),
      align: 'center',
      dataIndex: 'createBy_dictText'
    },
    {
      title: $t('创建日期'),
      align: 'center',
      dataIndex: 'createTime'
    },
    {
      title: $t('附件'),
      align: 'center',
      dataIndex: 'fileId',
      slots: { customRender: 'fileSlot' }
    },
    {
      title: $t('备注'),
      align: 'center',
      dataIndex: 'remark'
    }
  ])

  // 下载Excel模板
  const downloadExcel = (fileName) => {
    let str = window.location.pathname
    const strArr = str.split('/')
    str = strArr[strArr.length - 1]
    getAction('/jeeoms/omsTemplate/list', { omsPath: str }).then(res => {
      if (res.result.records.length != 0) {
        downloadFile(res.result.records[0].omsUrl)
      } else {
        if (!fileName || typeof fileName !== 'string') {
          fileName = '导出文件'
        }
        downFile('/jeeoms/omsBusiIm/downloadExcel').then((data) => {
          if (!data) {
            console.warning('文件下载失败')
            return
          }
          if (typeof window.navigator.msSaveBlob !== 'undefined') {
            window.navigator.msSaveBlob(new Blob([data], { type: 'application/vnd.ms-excel' }), fileName + '.xls')
          } else {
            const url = window.URL.createObjectURL(new Blob([data], { type: 'application/vnd.ms-excel' }))
            const link = document.createElement('a')
            link.style.display = 'none'
            link.href = url
            link.setAttribute('download', fileName + '.xls')
            document.body.appendChild(link)
            link.click()
            document.body.removeChild(link) // 下载完成移除元素
            window.URL.revokeObjectURL(url) // 释放掉blob对象
          }
        })
      }
    })
  }

  // 推送WMS
  const pushWMS = (record) => {
    getAction('/jeeoms/omsBusiIm/createRk', { id: record.imNo }).then(res => {
      if (res.success) {
        console.success(res.message)
        loadData()
      } else {
        console.warning(res.message)
      }
    })
  }

  // 获取高级查询字段
  const getSuperFieldList = () => {
    const fieldList = []
    fieldList.push({ type: 'int', value: 'isDel', text: '逻辑删除', dictCode: '' })
    fieldList.push({ type: 'string', value: 'attr1', text: '备用1', dictCode: '' })
    fieldList.push({ type: 'string', value: 'attr2', text: '备用2', dictCode: '' })
    fieldList.push({ type: 'string', value: 'attr3', text: '备用3', dictCode: '' })
    fieldList.push({ type: 'string', value: 'attr4', text: '备用4', dictCode: '' })
    fieldList.push({ type: 'string', value: 'attr5', text: '备用5', dictCode: '' })
    fieldList.push({ type: 'string', value: 'tenantId', text: '租户字段', dictCode: '' })
    fieldList.push({ type: 'string', value: 'imNo', text: '收货计划单号', dictCode: '' })
    fieldList.push({ type: 'string', value: 'orderType', text: '订单类型', dictCode: '' })
    fieldList.push({ type: 'string', value: 'suplyCode', text: '供应商代码', dictCode: '' })
    fieldList.push({ type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' })
    fieldList.push({ type: 'string', value: 'cusNo', text: '客户单号', dictCode: '' })
    fieldList.push({ type: 'string', value: 'platformCode', text: '月台编码', dictCode: '' })
    fieldList.push({ type: 'int', value: 'isYuyue', text: '是否预约', dictCode: '' })
    fieldList.push({ type: 'date', value: 'expectTime', text: '预计到货时间' })
    fieldList.push({ type: 'date', value: 'actTime', text: '实际到货时间' })
    fieldList.push({ type: 'string', value: 'driver', text: '司机', dictCode: '' })
    fieldList.push({ type: 'string', value: 'driverTel', text: '司机电话', dictCode: '' })
    fieldList.push({ type: 'string', value: 'carNo', text: '车号', dictCode: '' })
    fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
    fieldList.push({ type: 'int', value: 'isEmptyContainer', text: '是否盛具回空', dictCode: '' })
    fieldList.push({ type: 'string', value: 'priority', text: '优先级', dictCode: '' })
    fieldList.push({ type: 'string', value: 'whNo', text: '仓库代码', dictCode: '' })
    fieldList.push({ type: 'date', value: 'needTime', text: '需求时间' })
    fieldList.push({ type: 'string', value: 'status', text: '存储类型', dictCode: '' })
    fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
    fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
    fieldList.push({ type: 'string', value: 'fileId', text: 'fileId', dictCode: '' })
    fieldList.push({ type: 'string', value: 'actStatus', text: '审批状态', dictCode: '' })
    fieldList.push({ type: 'string', value: 'isGenerate', text: '是否生成收货任务', dictCode: '' })
    fieldList.push({ type: 'int', value: 'printNum', text: '打印次数', dictCode: '' })
    fieldList.push({ type: 'string', value: 'shPlace', text: '送货单位', dictCode: '' })
    fieldList.push({ type: 'date', value: 'rcTime', text: '入厂时间' })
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
