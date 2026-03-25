<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('单号')">
              <a-input :placeholder="$t('请输入单号')" v-model="queryParam.linkNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.goodsNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入物料名称')" v-model="queryParam.goodsName"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('载具码')">
                <a-input :placeholder="$t('请输入载具码')" v-model="queryParam.stackNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="10" :lg="14" :md="12" :sm="24">
              <a-form-item :label="$t('班次时间')">
                <j-date
                  :placeholder="$t('请选择开始日期')"
                  class="query-group-cust"
                  date-format="YYYY-MM-DD"
                  v-model="queryParam.workClassDate_begin"
                ></j-date>
                <span class="query-group-split-cust"></span>
                <j-date
                  :placeholder="$t('请选择结束日期')"
                  class="query-group-cust"
                  date-format="YYYY-MM-DD"
                  v-model="queryParam.workClassDate_end"
                ></j-date>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('班次')">
                <j-dict-select-tag type="list" v-model="queryParam.workClass" dict-code="bc" :placeholder="$t('请选择')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('操作人')">
                <j-search-select-tag
                  v-model="queryParam.operUser"
                  dict="base_user,user_name,user_no"
                  :placeholder="$t('请选择')"></j-search-select-tag>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('源仓位')">
                <a-input :placeholder="$t('请输入源仓位')" v-model="queryParam.sourceStorage"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('目标仓位')">
                <a-input :placeholder="$t('请输入目标仓位')" v-model="queryParam.tarStorage"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('目标仓位组')">
                <j-popup
                  v-model="queryParam.binGroup"
                  field="binGroup"
                  org-fields="bin_group"
                  dest-fields="binGroup"
                  code="online_bin_group"
                  :multi="false"
                  @input="popupCallback"
                />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{ $t('重置') }}</a-button>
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
      <a-button
        type="primary"
        icon="download"
        v-has="'admin:rkTkExp'"
        @click="handleExportSetXls('任务-入库')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :show-upload-list="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
      </a-upload>
      <a-button
        type="primary"
        v-has="'admin:rkTkPlFp'"
        @click="pickTask()"
        icon="swap">{{ $t('批量分配') }}</a-button>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:rkTkClear'">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BfBusiTaskImList"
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
        @set-change="handleSetChange"
      >
        <template #htmlSlot="{text}">
          <div v-html="text"></div>
        </template>
        <template #imgSlot="{text}">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template #fileSlot="{text}">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
            v-has="'admin:rkTkDwLoad'"
          >{{ $t('下载') }}</a-button>
        </template>

        <template #action="{text, record}">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
          <a-divider type="vertical" />
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
        </template>
      </e-table>
    </div>

    <busi-task-im-modal ref="modalFormRef" @ok="modalFormOk"></busi-task-im-modal>
    <busi-pick-user-modal
      ref="modalForm1Ref"
      :task-ids="taskIds"
      :pick-task-url="url.pickTaskUrl"
      @ok="modalFormOk"
    ></busi-pick-user-modal>
  </a-card>
</template>

<script setup>
import '@/assets/less/TableExpand.less'
import { ref, computed, onMounted } from 'vue'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiTaskImModal from './modules/BusiTaskImModal'
import BusiPickUserModal from './modules/BusiPickUserModal'
import { getAction } from '@/api/manage'

// 使用mixin
const {
  dataSource, ipagination, loading, selectedRowKeys, queryParam, superFieldList,
  tokenHeader, tableRef, modalFormRef, superQueryModalRef,
  searchQuery, searchReset, handleToggleSearch, handleAdd, handleEdit,
  handleDelete, handleDetail, handleExportXls, handleImportExcel,
  modalFormOk, handleSuperQuery, batchDel, onClearSelected,
  onSelectChange, handleTableChange, getImgView, downloadFile,
  selectionRows, loadData, getQueryParams, toggleSearchStatus
} = JeecgListMixin()

// 组件引用
const modalForm1Ref = ref(null)

// 页面数据
const taskIds = ref('')
const taskType = ref('naru')

// URL配置
const url = {
  list: '/busi/busiTaskIm/list',
  delete: '/busi/busiTaskIm/delete',
  deleteBatch: '/busi/busiTaskIm/deleteBatch',
  exportXlsUrl: '/busi/busiTaskIm/exportXls',
  importExcelUrl: 'busi/busiTaskIm/importExcel',
  pickTaskUrl: '/busi/busiTaskIm/pickTask'
}

// 计算属性
const importExcelUrl = computed(() => {
  return `${window._CONFIG.domianURL}/${url.importExcelUrl}`
})

// 表头配置
const columns = [
  {
    title: $t('操作'),
    dataIndex: 'action',
    align: 'center',
    fixed: 'left',
    width: 147,
    slots: { customRender: 'action' }
  },
  {
    title: $t('入库单号'),
    align: 'center',
    dataIndex: 'taskNo'
  },
  {
    title: $t('物料件号'),
    align: 'center',
    dataIndex: 'goodsNo'
  },
  {
    title: $t('物料名称'),
    align: 'center',
    dataIndex: 'goodsName'
  },
  {
    title: $t('载具码'),
    align: 'center',
    dataIndex: 'stackNo'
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
    title: $t('任务类型'),
    align: 'center',
    dataIndex: 'taskType_dictText'
  },
  {
    title: $t('源类型'),
    align: 'center',
    dataIndex: 'sourceType_dictText'
  },
  {
    title: $t('源仓位'),
    align: 'center',
    dataIndex: 'sourceStorage'
  },
  {
    title: $t('目标类型'),
    align: 'center',
    dataIndex: 'tarType_dictText'
  },
  {
    title: $t('目标仓位'),
    align: 'center',
    dataIndex: 'tarStorage'
  },
  {
    title: $t('任务数量'),
    align: 'center',
    dataIndex: 'taskNum'
  },
  {
    title: $t('任务单位'),
    align: 'center',
    dataIndex: 'taskUnit'
  },
  {
    title: $t('已完成数量'),
    align: 'center',
    dataIndex: 'completeNum'
  },
  {
    title: $t('单位是否转换'),
    align: 'center',
    dataIndex: 'isChange_dictText'
  },
  {
    title: $t('班次'),
    align: 'center',
    dataIndex: 'workClass_dictText'
  },
  {
    title: $t('班次时间'),
    align: 'center',
    dataIndex: 'workClassDate'
  },
  {
    title: $t('请求人'),
    align: 'center',
    dataIndex: 'reqUser_dictText'
  },
  {
    title: $t('请求时间'),
    align: 'center',
    dataIndex: 'reqTime'
  },
  {
    title: $t('操作人'),
    align: 'center',
    dataIndex: 'operUser_dictText'
  },
  {
    title: $t('最后操作时间'),
    align: 'center',
    dataIndex: 'operTime'
  },
  {
    title: $t('标准工时(分)'),
    align: 'center',
    dataIndex: 'standardHour'
  },
  {
    title: $t('处理时限（分）'),
    align: 'center',
    dataIndex: 'limitHour'
  },
  {
    title: $t('任务优先级'),
    align: 'center',
    dataIndex: 'priority_dictText'
  },
  {
    title: $t('审核人'),
    align: 'center',
    dataIndex: 'approUser'
  },
  {
    title: $t('最后审核时间'),
    align: 'center',
    dataIndex: 'approTime'
  },
  {
    title: $t('处理状态'),
    align: 'center',
    dataIndex: 'dealStatus_dictText'
  },
  {
    title: $t('是否异常单'),
    align: 'center',
    dataIndex: 'isUnnormal_dictText'
  },
  {
    title: $t('生产批次'),
    align: 'center',
    dataIndex: 'produceBatchNo'
  },
  {
    title: $t('生产日期'),
    align: 'center',
    dataIndex: 'imBatchNo'
  },
  {
    title: $t('附件ID'),
    align: 'center',
    dataIndex: 'fileId',
    slots: { customRender: 'fileSlot' }
  },
  {
    title: $t('任务状态'),
    align: 'center',
    dataIndex: 'taskStatus_dictText'
  },
  {
    title: $t('预约单号'),
    align: 'center',
    dataIndex: 'linkNo'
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
    title: $t('备注'),
    align: 'center',
    dataIndex: 'remark'
  }
]

// 自定义加载数据方法
const loadDataCustom = async (arg) => {
  if (!url.list) {
    console.error('请设置url.list属性!')
    return
  }

  // 加载数据 若传入参数1则加载第一页的内容
  if (arg === 1) {
    ipagination.value.current = 1
  }

  if (queryParam.value.binGroup) {
    queryParam.value.binGroup = queryParam.value.binGroup + '_nlike'
  }
  queryParam.value.taskType = taskType.value + '_nlike'
  queryParam.value.taskStatus = 'dcl,yrc,wwc_nlike'

  const params = getQueryParams()
  params.taskType = taskType.value

  loading.value = true
  try {
    const res = await getAction(url.list, params)
    if (res.success) {
      dataSource.value = res.result.records || res.result
      if (res.result.total) {
        ipagination.value.total = res.result.total
      }
    }
    if (res.code === 510) {
      console.warning(res.message)
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 批量分配任务
const pickTask = () => {
  modalForm1Ref.value.list()
  modalForm1Ref.value.title = '人员列表'
  modalForm1Ref.value.disableSubmit = false
  loadDataCustom()
}

// 监听选中行变化
const onSelectChangeCustom = (selectedRowKeysVal, selectionRowsVal) => {
  selectedRowKeys.value = selectedRowKeysVal
  taskIds.value = selectedRowKeysVal.join(',')
}

// 弹窗回调
const popupCallback = (value, row) => {
  queryParam.value = Object.assign(queryParam.value, row)
}

// 初始化
onMounted(() => {
  // 获取高级查询字段
  const fieldList = [
    { type: 'string', value: 'taskNo', text: '入库单号', dictCode: '' },
    { type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' },
    { type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' },
    { type: 'string', value: 'stackNo', text: '载具码', dictCode: '' },
    { type: 'string', value: 'suplyCode', text: '供应商代码', dictCode: '' },
    { type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' },
    { type: 'string', value: 'taskType', text: '任务类型', dictCode: '' },
    { type: 'string', value: 'linkName', text: '关联单号名称', dictCode: '' },
    { type: 'string', value: 'sourceType', text: '源类型', dictCode: '' },
    { type: 'string', value: 'sourceStorage', text: '源仓位', dictCode: '' },
    { type: 'string', value: 'tarType', text: '目标类型', dictCode: '' },
    { type: 'string', value: 'tarStorage', text: '目标仓位', dictCode: '' },
    { type: 'BigDecimal', value: 'taskNum', text: '任务数量', dictCode: '' },
    { type: 'string', value: 'taskUnit', text: '任务单位', dictCode: '' },
    { type: 'BigDecimal', value: 'completeNum', text: '已完成数量', dictCode: '' },
    { type: 'int', value: 'isChange', text: '单位是否转换', dictCode: 'is_select' },
    { type: 'string', value: 'workClass', text: '班次', dictCode: '' },
    { type: 'string', value: 'reqUser', text: '请求人', dictCode: '' },
    { type: 'date', value: 'reqTime', text: '请求时间' },
    { type: 'string', value: 'operUser', text: '操作人', dictCode: '' },
    { type: 'date', value: 'operTime', text: '最后操作时间' },
    { type: 'BigDecimal', value: 'standardHour', text: '标准工时(分)', dictCode: '' },
    { type: 'BigDecimal', value: 'limitHour', text: '处理时限（分）', dictCode: '' },
    { type: 'string', value: 'priority', text: '任务优先级', dictCode: '' },
    { type: 'string', value: 'approUser', text: '审核人', dictCode: '' },
    { type: 'date', value: 'approTime', text: '最后审核时间' },
    { type: 'string', value: 'dealStatus', text: '处理状态', dictCode: '' },
    { type: 'int', value: 'isUnnormal', text: '是否异常单', dictCode: '' },
    { type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' },
    { type: 'string', value: 'imBatchNo', text: '生产日期', dictCode: '' },
    { type: 'string', value: 'fileId', text: '附件ID', dictCode: '' },
    { type: 'string', value: 'taskStatus', text: '任务状态', dictCode: '' },
    { type: 'string', value: 'linkNo', text: '预约单号', dictCode: '' },
    { type: 'string', value: 'linkType', text: '关联类型', dictCode: '' },
    { type: 'string', value: 'linkLineItemNo', text: '关联行项目号', dictCode: '' },
    { type: 'Text', value: 'remark', text: '备注', dictCode: '' }
  ]

  // 覆盖默认的loadData方法
  // 注意：这里需要根据实际情况决定是否覆盖

  // 初始化加载数据
  loadDataCustom()
})

// 导出方法
const handleExportSetXls = (fileName) => {
  handleExportXls(fileName)
}

// 处理设置变更
const handleSetChange = (data) => {
  console.log('handleSetChange:', data)
}
</script>

<style scoped lang="less">
@import '~@assets/less/common.less';
.ant-table-row-cell-break-word {
  text-align: center;
}
</style>
