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
            <a-form-item :label="$t('进行中任务')">
              <j-dict-select-tag
                type="list"
                v-model="queryParam.attr1"
                dictCode="is_select"
                :placeholder="$t('请选择')"
              />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.goodsNo"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入物料名称')" v-model="queryParam.goodsName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.suplyCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('出库类型')">
              <j-dict-select-tag
                type="list"
                v-model="queryParam.linkType"
                dictCode="order_types"
                :placeholder="$t('请选择出库类型')"
              />
            </a-form-item>
          </a-col>
          <!-- <a-col :span="span">
                <a-form-model-item
                  :label="$t('出库类型')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="outmType"
                >
                   <j-dict-select-tag
                    type="list"
                    v-model="model.outmType"
                    dictCode="out_type"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col> -->
          <a-col :xl="10" :lg="14" :md="12" :sm="24">
            <a-form-item :label="$t('要求上线时间')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class="query-group-cust"
                dateFormat="YYYY-MM-DD"
                v-model="queryParam.approTime_begin"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class="query-group-cust"
                dateFormat="YYYY-MM-DD"
                v-model="queryParam.approTime_end"
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('操作人')">
              <j-popup
                v-model="queryParam.operUser_t"
                field="operUser_t"
                org-fields="username,realname"
                dest-fields="operUser,operUser_t"
                code="sys_user"
                :multi="false"
                @input="popupCallback"
              />
              <!-- <a-input :placeholder="$t('请输入操作人')" v-model="queryParam.operUser"></a-input> -->
            </a-form-item>
          </a-col>

            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('班次')">
                <j-dict-select-tag
                  type="list"
                  v-model="queryParam.workClass"
                  dictCode="bc"
                  :placeholder="$t('请选择')"
                />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('源载具码')">
                <a-input :placeholder="$t('请输入源载具码')" v-model="queryParam.sourceStackNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('载具码')">
                <a-input :placeholder="$t('请输入载具码')" v-model="queryParam.stackNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('当前仓位')">
                <a-input :placeholder="$t('请输入当前仓位')" v-model="queryParam.sourceStorage"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('目标仓位')">
                <a-input :placeholder="$t('请输入目标仓位')" v-model="queryParam.tarStorage"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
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
            </a-col> -->
          </template>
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
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button> -->
      <a-button type="primary" icon="export" v-has="'admin:flTkExp'" @click="handleExportSetXls('在线-发料')">{{
        $t('导出')
      }}</a-button>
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
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>-->
      <a-button type="primary" @click="pickTask()" v-has="'admin:flTkPlFp'" icon="swap">{{ $t('批量分配') }}</a-button>
    </div>
    
    <!-- 操作指引 -->
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    
    <!-- table 区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:flTkClear'">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BusiTaskFaliaoList"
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
        @setChange="handleSetChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width: 80px; font-size: 12px; font-style: italic"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
            v-has="'admin:flTkDwLoad'"
            >{{ $t('下载') }}</a-button
          >
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

          <a-divider type="vertical" />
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
          </a-dropdown>-->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm>-->
        </span>
      </e-table>
    </div>

    <busi-task-faliao-modal ref="modalForm" @ok="modalFormOk"></busi-task-faliao-modal>
    <busi-pick-user-modal
      ref="modalForm1"
      :taskIds="taskIds"
      :pickTaskUrl="url.pickTaskUrl"
      @ok="modalFormOk"
    ></busi-pick-user-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { getAction } from '@/api/manage'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiTaskFaliaoModal from './modules/BusiTaskFaliaoModal'
import BusiPickUserModal from './modules/BusiPickUserModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BusiTaskFaliaoList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiTaskFaliaoModal,
    BusiPickUserModal,
    OperateGuidance,
  },
  data() {
    return {
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      imgUrl: '',
      description: '任务 - 发料管理页面',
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
          fixed: "left",
          scopedSlots: { customRender: 'action' },
        },
        {
          title: this.$t('关联单号'),
          align: 'center',
          dataIndex: 'linkNo',
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'suplyCode',
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'suplyName',
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'goodsNo',
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName',
        },
        {
          title: this.$t('操作人'),
          align: 'center',
          dataIndex: 'operUser_dictText',
        },
        {
          title: this.$t('上线时间'),
          align: 'center',
          dataIndex: 'approTime',
        },
        {
          title: this.$t('任务优先级'),
          align: 'center',
          dataIndex: 'priority_dictText',
        },
        {
          title: this.$t('出库类型'),
          align: 'center',
          dataIndex: 'approUser',
        },
        {
          title: this.$t('源仓位'),
          align: 'center',
          dataIndex: 'sourceStorage',
        },
        {
          title: this.$t('任务数量'),
          align: 'center',
          dataIndex: 'taskNum',
        },
        {
          title: this.$t('拣选已完成未交付数量'),
          align: 'center',
          dataIndex: 'completeNum',
        },
        {
          title: this.$t('班次'),
          align: 'center',
          dataIndex: 'workClass_dictText',
        },
        {
          title: this.$t('当前载具码'),
          align: 'center',
          dataIndex: 'stackNo',
        },
        {
          title: this.$t('源载具码'),
          align: 'center',
          dataIndex: 'sourceStackNo',
        },
        {
          title: '源储位',
          align: 'center',
          dataIndex: 'sourceType_dictText',
        },
        {
          title: this.$t('目标类型'),
          align: 'center',
          dataIndex: 'tarType_dictText',
        },
        {
          title: this.$t('目标仓位'),
          align: 'center',
          dataIndex: 'tarStorage',
        },
        // {
        //   title: this.$t('任务单位'),
        //   align:"center",
        //   dataIndex: 'taskUnit'
        // },
        {
          title: this.$t('请求人'),
          align: 'center',
          dataIndex: 'reqUser_dictText',
        },
        {
          title: this.$t('请求时间'),
          align: 'center',
          dataIndex: 'reqTime',
          // customRender:function (text) {
          //   return !text?"":(text.length>10?text.substr(0,10):text)
          // }
        },
        {
          title: this.$t('最后操作时间'),
          align: 'center',
          dataIndex: 'operTime',
          // customRender:function (text) {
          //   return !text?"":(text.length>10?text.substr(0,10):text)
          // }
        },
        {
          title: this.$t('任务单号'),
          align: 'center',
          dataIndex: 'taskNo',
        },
        {
          title: this.$t('生产批次'),
          align: 'center',
          dataIndex: 'produceBatchNo',
        },
        {
          title: this.$t('生产日期'),
          align: 'center',
          dataIndex: 'imBatchNo',
        },
        {
          title: this.$t('任务状态'),
          align: 'center',
          dataIndex: 'taskStatus_dictText',
        },
        {
          title: this.$t('任务类型'),
          align: 'center',
          dataIndex: 'taskType_dictText',
        },
        // {
        //   title: this.$t('关联单号名称'),
        //   align:"center",
        //   dataIndex: 'linkName'
        // },
        // {
        //   title: this.$t('单位是否转换'),
        //   align:"center",
        //   dataIndex: 'isChange_dictText'
        // },
        {
          title: this.$t('要求发料班次时间'),
          align: 'center',
          dataIndex: 'workClassDate',
          // customRender:function (text) {
          //   return !text?"":(text.length>10?text.substr(0,10):text)
          // }
        },
        // {
        //   title: this.$t('标准工时(分)'),
        //   align:"center",
        //   dataIndex: 'standardHour'
        // },
        // {
        //   title: this.$t('处理时限（分）'),
        //   align:"center",
        //   dataIndex: 'limitHour'
        // },
        // {
        //   title: this.$t('最后审核时间'),
        //   align:"center",
        //   dataIndex: 'approTime',
        //   // customRender:function (text) {
        //   //   return !text?"":(text.length>10?text.substr(0,10):text)
        //   // }
        // },
        {
          title: this.$t('处理状态'),
          align: 'center',
          dataIndex: 'dealStatus_dictText',
        },
        {
          title: this.$t('是否异常单'),
          align: 'center',
          dataIndex: 'isUnnormal_dictText',
        },
        // {
        //   title: this.$t('附件ID'),
        //   align:"center",
        //   dataIndex: 'fileId'
        // },
        // {
        //   title: this.$t('关联类型'),
        //   align:"center",
        //   dataIndex: 'linkType_dictText'
        // },
        // {
        //   title: this.$t('关联行项目号'),
        //   align:"center",
        //   dataIndex: 'linkLineItemNo'
        // },
        {
          title: this.$t('创建人'),
          align:"center",
          dataIndex: 'createBy_dictText'
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
        },
      ],
      url: {
        // list: "/busi/busiTaskFaliao/list",
        list: '/busi/busiTaskIm/list',
        delete: '/busi/busiTaskFaliao/delete',
        deleteBatch: '/busi/busiTaskFaliao/deleteBatch',
        // exportXlsUrl: "/busi/busiTaskFaliao/exportXls",
        exportXlsUrl: '/busi/busiTaskIm/exportXls',
        importExcelUrl: 'busi/busiTaskFaliao/importExcel',
        // pickTaskUrl: '/busi/busiTaskFaliao/pickTask'
        pickTaskUrl: '/busi/busiTaskIm/pickTask',
      },
      dictOptions: {},
      superFieldList: [],
      taskIds: '',
      taskType: 'faliao',
    }
  },
  created() {
    this.getSuperFieldList()
    this.loadData()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  // add 2024-11-22
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('WMS_TASK_FALIAO')
    
    // 保留原有的图片加载逻辑和定时器
    getOperateList('wms/busi/BusiTaskFaliaoList').then((res) => {
      this.imgUrl = res
    })
    this.startTimer()
  },
  // 组件销毁前清除定时器 add 2024-11-22
  beforeDestroy() {
    this.stopTimer()
  },
  methods: {
    initDictConfig() {},
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      if (this.queryParam.binGroup) {
        this.queryParam.binGroup = this.queryParam.binGroup + '_nlike'
      }
      this.queryParam.taskType = this.taskType + '_nlike'
      this.queryParam.taskStatus = 'dcl,wwc_nlike'
      var params = this.getQueryParams() //查询条件
      console.log(params,'params')
      params.taskType = this.taskType
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          this.dataSource = res.result.records || res.result
          this.dataSource = this.dataSource.filter((item) => item.taskNum !== 0)
          // add wujunyang 2024-6-20
          for (const item of this.dataSource) {
            if(item.completeNum>0){
              item.taskStatus_dictText = "进行中"
            }
          }
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    // 启动定时器 add 2024-11-22
    startTimer() {
      this.loadData(1) // 可立即执行一次
      this.timer = setInterval(() => {
        this.loadData(1)
      }, 10000) // 10S
    },
    // 停止定时器 add 2024-11-22
    stopTimer() {
      if (this.timer) {
        clearInterval(this.timer)
        this.timer = null
      }
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
      this.taskIds = selectedRowKeys.join(',')
    },
    pickTask() {
      this.$refs.modalForm1.list()
      this.$refs.modalForm1.title = '人员列表'
      this.$refs.modalForm1.disableSubmit = false
    },
    popupCallback(value, row) {
      this.queryParam = Object.assign(this.queryParam, row)
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'taskNo', text: '任务单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stackNo', text: '载具码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'suplyCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'taskType', text: '任务类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkName', text: '关联单号名称', dictCode: '' })
     fieldList.push({ type: 'string', value: 'sourceType', text: this.$t('源类型'), dictCode: '' })
      fieldList.push({ type: 'string', value: 'sourceStorage', text: this.$t('源仓位'), dictCode: '' })
            fieldList.push({ type: 'string', value: 'tarType', text: this.$t('目标类型'), dictCode: '' })

      fieldList.push({ type: 'string', value: 'tarStorage', text: this.$t('目标仓位'), dictCode: '' })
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
      fieldList.push({ type: 'string', value: 'approUser', text: '审核人', dictCode: '' })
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
    },
  },
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
.ant-table-row-cell-break-word {
  text-align: center;
}
</style>
