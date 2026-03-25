<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('关联单号')">
              <a-input :placeholder="$t('请输入关联单号')" v-model="queryParam.linkNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('任务状态')">
              <j-search-select-tag
                v-model="queryParam.taskStatus"
                dict="task_status"
                :placeholder="$t('请选择任务状态')"
              >
              </j-search-select-tag>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('小车号')">
              <a-input :placeholder="$t('请输入小车号')" v-model="queryParam.attr1"></a-input>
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
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('线路')">
              <a-input :placeholder="$t('请输入线路')" v-model="queryParam.belongLine"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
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
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button> -->
      <!-- <a-button type="primary" icon="download"
      v-has="'admin:fbTkExp'"
      @click="handleExportXls('任务-入库')">{{$t('导出')}}</a-button> -->
      <a-button
        type="primary"
        icon="download"
        v-has="'admin:fbTkExp'"
        @click="handleExportSetXls('任务-SPS分拣任务')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <!-- <a-button type="primary" icon="import">{{$t('导入')}}</a-button> -->
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:fbTkClear'">{{ $t('清空') }}</a>
      </div>

      <a-tabs @change="tabChange" defaultActiveKey="等待中">
        <a-tab-pane :tab="$t('等待中') + '(' + statusTotal1.wwc + ')'" key="wwc">
          <e-table
            headingCode="BusiTaskFanbaoList1"
            ref="table"
            size="middle"

            bordered
            rowKey="id"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :loading="loading"
            :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
            class="j-table-force-nowrap"
            @change="handleTableChange"
            @setChange="handleSetChange"
          >
            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>
            <template slot="imgSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
              <img
                v-else
                :src="getImgView(text)"
                height="25px"
                alt
                style="max-width:80px;font-size: 12px;font-style: italic;"
              />
            </template>
            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:fbTkDwLoad'"
              >{{ $t('下载') }}</a-button>
            </template>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('分拣中') + '(' + statusTotal1.fjz + ')'" key="fjz">
          <e-table
            headingCode="BusiTaskFanbaoList1"
            ref="table"
            size="middle"

            bordered
            rowKey="id"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :loading="loading"
            :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
            class="j-table-force-nowrap"
            @change="handleTableChange"
            @setChange="handleSetChange"
          >
            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>
            <template slot="imgSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
              <img
                v-else
                :src="getImgView(text)"
                height="25px"
                alt
                style="max-width:80px;font-size: 12px;font-style: italic;"
              />
            </template>
            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:fbTkDwLoad'"
              >{{ $t('下载') }}</a-button>
            </template>
            <span slot="action" slot-scope="text, record">
              <a-popconfirm :title="$t('点亮墨水瓶?')" @confirm="() => dlmsp(record.id,'1')">
                <a>{{ $t('点亮墨水瓶') }}</a>
              </a-popconfirm>
            </span>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('已完成') + '(' + statusTotal1.ywc + ')'" key="ywc">
          <e-table
            headingCode="BusiTaskFanbaoList1"
            ref="table"
            size="middle"

            bordered
            rowKey="id"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :loading="loading"
            :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
            class="j-table-force-nowrap"
            @change="handleTableChange"
            @setChange="handleSetChange"
          >
            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>
            <template slot="imgSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
              <img
                v-else
                :src="getImgView(text)"
                height="25px"
                alt
                style="max-width:80px;font-size: 12px;font-style: italic;"
              />
            </template>
            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:fbTkDwLoad'"
              >{{ $t('下载') }}</a-button>
            </template>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction } from '@/api/manage'

  export default {
    name: 'BusiTaskFanbaoList1',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
    },
    data () {
      return {
        description: '任务-分拣管理页面',
        // 表头
        columns: [
          {
            title: this.$t('操作'),
            dataIndex: 'action',
            align: 'center',
            scopedSlots: { customRender: 'action' }
          },
          {
            title: this.$t('关联单号'),
            align: 'center',
            dataIndex: 'linkNo'
          },
          {
            title: this.$t('线路'),
            align: 'center',
            dataIndex: 'belongLine'
          },
          {
            title: this.$t('绑定小车'),
            align: 'center',
            dataIndex: 'attr1'
          },
          {
            title: this.$t('是否点亮'),
            align: 'center',
            dataIndex: 'attr2'
          },
          {
            title: this.$t('物料件号'),
            align: 'center',
            dataIndex: 'goodsNo'
          },
          {
            title: this.$t('物料名称'),
            align: 'center',
            dataIndex: 'goodsName'
          },
          {
            title: this.$t('任务数量'),
            align: 'center',
            dataIndex: 'taskNum'
          },
          {
            title: this.$t('已完成数量'),
            align: 'center',
            dataIndex: 'completeNum'
          },
          {
            title: this.$t('操作人'),
            align: 'center',
            dataIndex: 'operUser_dictText'
          },
          {
            title: this.$t('供应商代码'),
            align: 'center',
            dataIndex: 'suplyCode'
          },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'suplyName'
          },
          {
            title: this.$t('任务类型'),
            align: 'center',
            dataIndex: 'taskType_dictText'
          },
          {
            title: this.$t('源类型'),
            align: 'center',
            dataIndex: 'sourceType_dictText'
          },
          {
            title: this.$t('源仓位'),
            align: 'center',
            dataIndex: 'sourceStorage'
          },
          {
            title: this.$t('目标类型'),
            align: 'center',
            dataIndex: 'tarType_dictText'
          },
          {
            title: this.$t('目标仓位'),
            align: 'center',
            dataIndex: 'tarStorage'
          },
          {
            title: this.$t('任务单位'),
            align: 'center',
            dataIndex: 'taskUnit'
          },
          {
            title: this.$t('最后操作时间'),
            align: 'center',
            dataIndex: 'operTime'
            // customRender:function (text) {
            //   return !text?"":(text.length>10?text.substr(0,10):text)
            // }
          },
          {
            title: this.$t('任务状态'),
            align: 'center',
            dataIndex: 'taskStatus_dictText'
          },
          {
            title: this.$t('关联行项目号'),
            align: 'center',
            dataIndex: 'linkLineItemNo'
          },
          {
            title: this.$t('创建时间'),
            align: 'center',
            dataIndex: 'createTime'
          },
          {
            title: this.$t('创建人'),
            align: 'center',
            dataIndex: 'createBy_dictText'
          }
        ],
        url: {
          list: '/busi/busiTaskFanbao/list',
          delete: '/busi/busiTaskFanbao/delete',
          getStatusTotal: '/busi/busiTaskFanbao/getStatusTotal',
          deleteBatch: '/busi/busiTaskFanbao/deleteBatch',
          exportXlsUrl: '/busi/busiTaskFanbao/exportXls',
          importExcelUrl: 'busi/busiTaskFanbao/importExcel',
          pickTaskUrl: '/busi/busiTaskFanbao/pickTask'
        },
        dictOptions: {},
        superFieldList: [],
        taskStatus: 'wwc',
        statusTotal1: {},
        isorter: {
          column: 'sourceStorage',
          order: 'asc'
        },
        taskIds: '',
        isAddPoint: false
      }
    },
    created() {
      this.getSuperFieldList()
      this.loadData()
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
      }
    },
    methods: {
      initDictConfig() {
      },
      statusTotal() {
        getAction(this.url.getStatusTotal).then((res) => {
          if (res.success) {
            this.statusTotal1 = res.result
          }
        })
      },
      dlmsp(id, type) {
        getAction('/sps/busi/dlmsp', {
          id,
          type
        }).then((res) => {
          if (res.success) {
            this.$message.success('操作成功')
          } else {
            this.$message.error(res.message)
          }
        })
      },
      pickTask() {
      this.$refs.modalForm1.list()
      this.$refs.modalForm1.title = '人员列表'
      this.$refs.modalForm1.disableSubmit = false
      this.loadData()
    },
    tabChange(active) {
      this.taskStatus = active
      this.loadData()
    },
      loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      this.statusTotal()
      // 加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      if (this.queryParam.binGroup) {
        this.queryParam.binGroup = this.queryParam.binGroup + '_nlike'
      }
      const params = this.getQueryParams()// 查询条件
      this.loading = true
      params.taskStatus = this.taskStatus
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          this.dataSource = res.result.records || res.result
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          // update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
      popupCallback(value, row) {
        this.queryParam = Object.assign(this.queryParam, row)
      },
    onSelectChange(selectedRowKeys, selectionRows) {
        this.selectedRowKeys = selectedRowKeys
        this.selectionRows = selectionRows
        this.taskIds = selectedRowKeys.join(',')
      },
      getSuperFieldList() {
        const fieldList = []
        fieldList.push({ type: 'string', value: 'taskNo', text: '任务单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'stackNo', text: '载具码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'suplyCode', text: '供应商代码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'taskType', text: '任务类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkName', text: '关联单号名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'sourceType', text: '源类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'sourceStorage', text: '源仓位', dictCode: '' })
        fieldList.push({ type: 'string', value: 'tarType', text: '目标类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'tarStorage', text: '目标仓位', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'taskNum', text: '任务数量', dictCode: '' })
        fieldList.push({ type: 'string', value: 'taskUnit', text: '任务单位', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'completeNum', text: '已完成数量', dictCode: '' })
        fieldList.push({ type: 'int', value: 'isChange', text: '单位是否转换', dictCode: 'is_select' })
        fieldList.push({ type: 'string', value: 'workClass', text: '班次', dictCode: '' })
        fieldList.push({ type: 'string', value: 'reqUser', text: '请求人', dictCode: '' })
        fieldList.push({ type: 'date', value: 'reqTime', text: '请求时间' })
        fieldList.push({ type: 'string', value: 'operUser', text: '操作人', dictCode: '' })
        fieldList.push({ type: 'date', value: 'operTime', text: '最后操作时间' })
        fieldList.push({ type: 'BigDecimal', value: 'standardHour', text: '标准工时(分)', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'limitHour', text: '处理时限（分）', dictCode: '' })
        fieldList.push({ type: 'string', value: 'priority', text: '任务优先级', dictCode: '' })
        fieldList.push({ type: 'string', value: 'approUser', text: '出库类型', dictCode: '' })
        fieldList.push({ type: 'date', value: 'approTime', text: '最后审核时间' })
        fieldList.push({ type: 'string', value: 'dealStatus', text: '处理状态', dictCode: '' })
        fieldList.push({ type: 'int', value: 'isUnnormal', text: '是否异常单', dictCode: '' })
        fieldList.push({ type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' })
        fieldList.push({ type: 'string', value: 'imBatchNo', text: '生产日期', dictCode: '' })
        fieldList.push({ type: 'string', value: 'fileId', text: '附件ID', dictCode: '' })
        fieldList.push({ type: 'string', value: 'taskStatus', text: '任务状态', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkLineItemNo', text: '关联行项目号', dictCode: '' })
        fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
}
</script>
<style scoped  lang="less">
@import '~@assets/less/common.less';
.ant-table-row-cell-break-word {
  text-align: center;
}
</style>
