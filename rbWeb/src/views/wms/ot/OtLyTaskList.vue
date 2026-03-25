<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('任务单号')">
              <a-input :placeholder="$t('请输入任务单号')" v-model="queryParam.taskNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('任务类型')">
              <a-input :placeholder="$t('请输入任务类型')" v-model="queryParam.taskType"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('子任务单号')">
                <a-input :placeholder="$t('请输入子任务单号')" v-model="queryParam.itemTaskNo"></a-input>
              </a-form-item>
            </a-col> -->
          <!-- <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('子任务类型')">
                <a-input :placeholder="$t('请输入子任务类型')" v-model="queryParam.itemTaskType"></a-input>
              </a-form-item>
            </a-col>-->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('关联单号')">
              <a-input :placeholder="$t('请输入关联单号')" v-model="queryParam.linkNo"></a-input>
            </a-form-item>
          </a-col>
          <!-- </template> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px">{{ $t('重置') }}</a-button>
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
      <a-button @click="handleAdd" type="primary" v-has="'admin:yyrwAdd'" icon="plus">{{ $t('新增') }}</a-button>
      <a-button
        type="primary"
        icon="download"
        v-has="'admin:yyrwExp'"
        @click="handleExportXls('领用任务表')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" v-has="'admin:yyrwImp'" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />{{ $t('删除') }}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px" v-has="'admin:yyrwPlOp'"> {{ $t('批量操作') }} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{
          selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:yyrwClear'">{{ $t('清空') }}</a>
      </div>

      <a-tabs @change="tabChange" defaultActiveKey="未完成">
        <a-tab-pane :tab="this.$t('未完成') + '(' + total1 + ')'" key="未完成">
          <e-table
            headingCode="OtLyTaskList"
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
            @expand="handleExpand"
            @change="handleTableChange">

            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>

            <template slot="imgSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
              <img
                v-else
                :src="getImgView(text)"
                height="25px"
                alt=""
                style="max-width:80px;font-size: 12px;font-style: italic;" />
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
                v-has="'admin:yyrwDwLoad'">
                {{ $t('下载') }}
              </a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="handleEdit(record)" v-has="'admin:yyrwCfReNum'">{{ $t('确认收货数量') }}</a>

              <a-divider type="vertical" v-has="'admin:yyrwCfReNum'" />
              <!-- <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">{{$t('详情')}}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <a-divider type="vertical" v-has="'admin:yyrwCyy'" />
              <a-popconfirm :title="$t('确定取消领用任务吗?')" @confirm="() => handleDelete(record.id)">
                <a v-has="'admin:yyrwCyy'">{{ $t('取消领用任务') }}</a>
              </a-popconfirm>
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="this.$t('已完成') + '(' + total2 + ')'" key="已完成">
          <e-table
            headingCode="OtLyTaskList"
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
            @expand="handleExpand"
            @change="handleTableChange">

            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>

            <template slot="imgSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
              <img
                v-else
                :src="getImgView(text)"
                height="25px"
                alt=""
                style="max-width:80px;font-size: 12px;font-style: italic;" />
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
                v-has="'admin:yyrwDwLoad'">
                {{ $t('下载') }}
              </a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->

              <!-- <a-divider type="vertical" /> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="this.$t('已取消') + '(' + total3 + ')'" key="已取消">
          <e-table
            headingCode="OtLyTaskList"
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
            @expand="handleExpand"
            @change="handleTableChange">

            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>

            <template slot="imgSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
              <img
                v-else
                :src="getImgView(text)"
                height="25px"
                alt=""
                style="max-width:80px;font-size: 12px;font-style: italic;" />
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
                v-has="'admin:yyrwDwLoad'">
                {{ $t('下载') }}
              </a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </span>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>

    <ot-ly-task-modal ref="modalForm" @ok="modalFormOk"></ot-ly-task-modal>
  </a-card>
</template>

<script>

import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OtLyTaskModal from './modules/OtLyTaskModal'
import { getAction } from '@/api/manage'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'

export default {
  name: 'OtLyTaskList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    OtLyTaskModal
  },
  data() {
    return {
      description: '领用任务表管理页面',
      total1: '0',
      total2: '0',
      total3: '0',
      imStatus: '未完成',
      disableMixinCreated: true,
      expandedRowKeys: [],
      // 表头
      columns: [
        // {
        //   title: '#',
        //   dataIndex: '',
        //   key:'rowIndex',
        //   width:60,
        //   align:"center",
        //   customRender:function (t,r,index) {
        //     return parseInt(index)+1;
        //   }
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'left',
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('任务单号'),
          align: 'center',
          dataIndex: 'taskNo'
        },
        {
          title: this.$t('任务类型'),
          align: 'center',
          dataIndex: 'taskType'
        },
        // {
        //   title: this.$t('子任务单号'),
        //   align:"center",
        //   dataIndex: 'itemTaskNo'
        // },
        // {
        //   title: this.$t('子任务类型'),
        //   align:"center",
        //   dataIndex: 'itemTaskType'
        // },
        {
          title: this.$t('关联单号'),
          align: 'center',
          dataIndex: 'linkNo'
        },
        // {
        //   title: this.$t('关联类型'),
        //   align:"center",
        //   dataIndex: 'linkType'
        // },
        // {
        //   title: this.$t('关联行项目号'),
        //   align:"center",
        //   dataIndex: 'linkLineItemNo'
        // },
        // {
        //   title: this.$t('请求人'),
        //   align:"center",
        //   dataIndex: 'reqUser'
        // },
        // {
        //   title: this.$t('请求人名称'),
        //   align:"center",
        //   dataIndex: 'reqUserName'
        // },
        // {
        //   title: this.$t('操作人'),
        //   align:"center",
        //   dataIndex: 'operUser'
        // },
        // {
        //   title: this.$t('操作人名称'),
        //   align:"center",
        //   dataIndex: 'operUserName'
        // },
        // {
        //   title: this.$t('供应商代码'),
        //   align:"center",
        //   dataIndex: 'suplyCode'
        // },
        // {
        //   title: this.$t('供应商名称'),
        //   align:"center",
        //   dataIndex: 'suplyName'
        // },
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
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit'
        },
        {
          title: this.$t('生产日期'),
          align: 'center',
          dataIndex: 'imBatchNo'
        },
        // {
        //   title: this.$t('供应商总库存'),
        //   align:"center",
        //   dataIndex: 'supStock'
        // },
        // {
        //   title: this.$t('批次数量'),
        //   align:"center",
        //   dataIndex: 'batchStock'
        // },
        // {
        //   title: this.$t('总数量'),
        //   align:"center",
        //   dataIndex: 'orderSum'
        // },
        {
          title: this.$t('不合格数量'),
          align: 'center',
          dataIndex: 'ngNum'
        },
        {
          title: this.$t('需回收数量'),
          align: 'center',
          dataIndex: 'returnSum'
        },
        {
          title: this.$t('责任单位编码'),
          align: 'center',
          dataIndex: 'relDepNo'
        },
        {
          title: this.$t('责任单位名称'),
          align: 'center',
          dataIndex: 'relDepName'
        },
        {
          title: this.$t('不良原因编码'),
          align: 'center',
          dataIndex: 'ngNo_dictText'
        },
        {
          title: this.$t('不良原因名称'),
          align: 'center',
          dataIndex: 'ngDesc'
        },
        {
          title: this.$t('处理建议编码'),
          align: 'center',
          dataIndex: 'operNo'
        },
        {
          title: this.$t('处理建议名称'),
          align: 'center',
          dataIndex: 'operDesc'
        },
        {
          title: this.$t('不合格描述'),
          align: 'center',
          dataIndex: 'ngOperDesc'
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status'
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          dataIndex: 'createBy_dictText'
        },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime'
        }
      ],
      url: {
        list: '/ot/otLyTask/list',
        delete: '/ot/otLyTask/delete',
        deleteBatch: '/ot/otLyTask/deleteBatch',
        exportXlsUrl: '/ot/otLyTask/exportXls',
        importExcelUrl: 'ot/otLyTask/importExcel'

      },
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
    this.loadData()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    tabChange(active) {
      this.imStatus = active
      this.loadData()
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
      const params = this.getQueryParams() // 查询条件
      params.status = this.imStatus
      this.loading = true
      getAction(this.url.list, params).then(res => {
        if (res.success) {
          // update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (this.imStatus == '未完成') {
            this.total1 = res.result.total
          } else if (this.imStatus == '已完成') {
            this.total2 = res.result.total
          } else if (this.imStatus == '已取消') {
            this.total3 = res.result.total
          }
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
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    initDictConfig() {
    },
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'taskNo', text: '任务单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'taskType', text: '任务类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'itemTaskNo', text: '子任务单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'itemTaskType', text: '子任务类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkLineItemNo', text: '关联行项目号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'reqUser', text: '请求人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'reqUserName', text: '请求人名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'operUser', text: '操作人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'operUserName', text: '操作人名称', dictCode: '' })
      fieldList.push({ type: 'popup', value: 'suplyCode', text: '供应商代码', popup: { code: 'base_supply', field: 'supply_no', orgFields: 'supply_no', destFields: 'suplyCode' } })
      fieldList.push({ type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'popup', value: 'goodsNo', text: '物料件号', popup: { code: 'base_goods', field: 'goods_no', orgFields: 'goods_no', destFields: 'goodsNo' } })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'unit', text: '单位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'imBatchNo', text: '生产日期', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'supStock', text: '供应商总库存', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'batchStock', text: '批次数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'orderSum', text: '总数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'ngNum', text: '不合格数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'returnSum', text: '需回收数量', dictCode: '' })
      fieldList.push({ type: 'popup', value: 'relDepNo', text: '责任单位编码', popup: { code: 'ot_ly_reldep', field: 'rel_dep_no', orgFields: 'rel_dep_no', destFields: 'relDepNo' } })
      fieldList.push({ type: 'string', value: 'relDepName', text: '责任单位名称', dictCode: '' })
      fieldList.push({ type: 'sel_search', value: 'ngNo', text: '不良原因编码', dictTable: 'ot_ly_ngreason', dictText: 'ngNo,ngDesc', dictCode: 'ng_no,ng_desc' })
      fieldList.push({ type: 'string', value: 'ngDesc', text: '不良原因名称', dictCode: '' })
      fieldList.push({ type: 'popup', value: 'operNo', text: '处理建议编码', popup: { code: 'ot_ly_oper', field: 'oper_no', orgFields: 'oper_no', destFields: 'operNo' } })
      fieldList.push({ type: 'string', value: 'operDesc', text: '处理建议名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'ngOperDesc', text: '不合格描述', dictCode: '' })
      fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'createTime', text: '创建日期', dictCode: '' })
      this.superFieldList = fieldList
    },
    handleEdit: function (record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = '编辑'
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.getFlagInfo = true
    }
  }
}
</script>

<style scoped>
@import '~@assets/less/common.less';
</style>
