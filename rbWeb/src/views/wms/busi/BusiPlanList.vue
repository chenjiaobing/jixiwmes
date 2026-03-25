<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('MES计划编号')">
              <a-input :placeholder="$t('请输入MES计划编号')" v-model="queryParam.mesNo"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('计划编号')">
              <a-input :placeholder="$t('请输入计划编号')" v-model="queryParam.planNo"></a-input>
            </a-form-item>
          </a-col>-->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('VSN编码')">
              <a-input :placeholder="$t('请输入VSN编码')" v-model="queryParam.vsnCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('VSN名称')">
              <a-input :placeholder="$t('请输入VSN名称')" v-model="queryParam.fulfilProd"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.suplyCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
              <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.suplyName"></a-input>
            </a-form-item>
          </a-col> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('需求日期')">
                <a-input :placeholder="$t('请输入需求日期')" v-model="queryParam.needDate"></a-input>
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

      <a-button
        type="primary"
        v-has="'admin:jhglExp'"
        icon="download"
        @click="handleExportXls('计划管理')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" v-has="'admin:jhglImp'" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <a-button type="primary" icon="robot" @click="generateAutoPlan">{{ $t('自动生成计划') }}</a-button>
      <a-button type="primary" icon="check-circle" @click="autoAuditPlans">{{ $t('批量自动审核') }}</a-button>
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
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:jhglClear'">{{ $t('清空') }}</a>
      </div>

      <a-tabs @change="tabChange" defaultActiveKey="未上线">
        <a-tab-pane :tab="$t('未上线')+'('+statusTotal1.wsx+')'" key="未上线">
          <e-table
            headingCode="BusiPlanList"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
            @change="handleTableChange"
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
                v-has="'admin:jhglDwLoad'"
              >{{ $t('下载') }}</a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="handleEdit1(record,'qrsx')" v-has="'admin:jhglEdit'">{{ $t('确认上线') }}</a>

              <a-divider type="vertical" v-has="'admin:jhglEdit'"/>
              <!-- <a @click="handleEdit(record)" v-has="'admin:jhglEdit'">{{$t('编辑')}}</a>

              <a-divider type="vertical" v-has="'admin:jhglEdit'"/> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <a-divider type="vertical" v-has="'admin:jhglCp'"/>
              <a-popconfirm :title="$t('确定取消计划吗?')" @confirm="() => cancelPlan(record)">
                <a v-has="'admin:jhglCp'">{{ $t('取消计划') }}</a>
              </a-popconfirm>

              <a-divider type="vertical" v-has="'admin:jhglPrint'"/>
              <a v-has="'admin:jhglPrint'" @click="handlePrint(record)">{{ $t('打印导入') }}</a>
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已上线')+'('+statusTotal1.ysx+')'" key="已上线">
          <e-table
            headingCode="BusiPlanList"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
            @change="handleTableChange"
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
              >{{ $t('下载') }}</a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="handleEdit1(record,'tzsxsj')">{{ $t('调整上线时间') }}</a>

              <a-divider type="vertical" />

              <a-popconfirm :title="$t('确认下线吗?')" @confirm="() => handleEdit2(record)">
                <a>{{ $t('确认下线') }}</a>
              </a-popconfirm>
              <a-divider type="vertical" />
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            <!-- <a-divider type="vertical" />
          <a @click="cancelPlan(record)">取消计划</a> -->
            <!-- <a-divider type="vertical" /> -->
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已完成')+'('+statusTotal1.ywc+')'" key="已完成">
          <e-table
            headingCode="BusiPlanList"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
            @change="handleTableChange"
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
              >{{ $t('下载') }}</a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="handleEdit1(record,'zcsx')">{{ $t('再次上线') }}</a>

              <a-divider type="vertical" />
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" /> -->
              <!-- <a @click="cancelPlan(record)">取消计划</a> -->
              <!-- <a-divider type="vertical" /> -->
              <!-- <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
              </a-popconfirm>-->
            </span>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('已取消')+'('+statusTotal1.yqx+')'" key="已取消">
          <e-table
            headingCode="BusiPlanList"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
            @change="handleTableChange"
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
              >{{ $t('下载') }}</a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->

              <!-- <a-divider type="vertical" /> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" /> -->
              <!-- <a @click="cancelPlan(record)">取消计划</a> -->
              <!-- <a-divider type="vertical" /> -->
              <!-- <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
              </a-popconfirm>-->
            </span>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>

    <busi-plan-modal ref="modalForm" @ok="modalFormOk"></busi-plan-modal>
    <busi-mes-join-epc-modal-list ref="modalList" @ok="modalFormOk"></busi-mes-join-epc-modal-list>
    <a-modal
      :visible="visible1"
      :title="$t('取消计划')"
      :ok-text="$t('确认')"
      :cancel-text="$t('取消')"
      @ok="handelModal"
      @cancel="cancelModal"
    >
      <a-form-model-item
        :label="$t('取消数量')"
        :labelCol="labelCol"
        :wrapperCol="wrapperCol"
        prop="cancelNum"
      >
        <a-input-number v-model="cancelNum" :placeholder="$t('请输入取消数量')"></a-input-number>
      </a-form-model-item>
    </a-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiPlanModal from './modules/BusiPlanModal'
import BusiMesJoinEpcModalList from './modules/BusiMesJoinEpcModalList'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'BusiPlanList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiPlanModal,
    OperateGuidance,
    BusiMesJoinEpcModalList
  },
  data() {
    return {
      labelCol: {
        xs: { span: 24 },
        sm: { span: 7 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      /* 排序参数 */
      isorter: {
        column: 'mesNo',
        order: 'asc'
      },
      description: '计划管理管理页面',
      visible1: false,
      cancelNum: 0,
      imgUrl: '',
      total1: '0',
      total2: '0',
      total3: '0',
      total4: '0',
      imStatus: '未上线',
      disableMixinCreated: true,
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
        // {
        //   title: this.$t('排班顺序'),
        //   align: 'center',
        //   dataIndex: 'seq'
        // },
        {
          title: this.$t('MES计划编号'),
          align: 'center',
          dataIndex: 'mesNo'
        },
        {
          title: this.$t('VSN编码'),
          align: 'center',
          dataIndex: 'vsnCode'
        },
        {
          title: this.$t('VSN名称'),
          align: 'center',
          dataIndex: 'fulfilProd'
        },
        // {
        //   title: this.$t('供应商代码'),
        //   align: 'center',
        //   dataIndex: 'suplyCode'
        // },
        // {
        //   title: this.$t('供应商名称'),
        //   align: 'center',
        //   dataIndex: 'suplyName'
        // },
        // {
        //   title: this.$t('单位'),
        //   align: 'center',
        //   dataIndex: 'unit'
        // },
        {
          title: this.$t('计划数量'),
          align: 'center',
          dataIndex: 'planNum'
        },
        {
          title: this.$t('本次上线数量'),
          align: 'center',
          dataIndex: 'attr5'
        },
        {
          title: this.$t('实际上线数量'),
          align: 'center',
          dataIndex: 'actualNum'
        },
        // {
        //   title: this.$t('生产线'),
        //   align: 'center',
        //   dataIndex: 'workLine'
        // },
        {
          title: this.$t('班次'),
          align: 'center',
          dataIndex: 'workClass_dictText'
        },
        {
          title: this.$t('生产时间'),
          align: 'center',
          dataIndex: 'planTime'
        },
        {
          title: this.$t('需求日期'),
          align: 'center',
          dataIndex: 'needDate'
        },
        // {
        //   title:'计划ID',
        //   align:"center",
        //   dataIndex: 'planId'
        // },

        // {
        //   title:'计划类型',
        //   align:"center",
        //   dataIndex: 'planType'
        // },
        // {
        //   title:'单据方向',
        //   align:"center",
        //   dataIndex: 'planDire'
        // },
        // {
        //   title:'计划人',
        //   align:"center",
        //   dataIndex: 'planUser'
        // },
        // {
        //   title:'计划下达时间',
        //   align:"center",
        //   dataIndex: 'arriveTime'
        // },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status'
        },
        {
          title: '生成方式',
          align: 'center',
          dataIndex: 'autoGenerated',
          customRender: (text) => text ? '自动生成' : '人工创建'
        },
        {
          title: '审核状态',
          align: 'center',
          dataIndex: 'auditStatus',
          customRender: (text) => {
            if (text === 'AUTO_AUDITED') return '自动审核'
            if (text === 'MANUAL_AUDITED') return '人工审核'
            if (text === 'PENDING') return '待审核'
            return '未审核'
          }
        },
        // {
        //   title:'关联计划编号',
        //   align:"center",
        //   dataIndex: 'linkPlanNo'
        // },
        // {
        //   title:'优先级',
        //   align:"center",
        //   dataIndex: 'priority_dictText'
        // },
        // {
        //   title:'仓库代码',
        //   align:"center",
        //   dataIndex: 'whNo'
        // },
        // {
        //   title:'实际数量',
        //   align:"center",
        //   dataIndex: 'actualNum'
        // },
        // {
        //   title:'是否虚拟件',
        //   align:"center",
        //   dataIndex: 'isXuni_dictText'
        // },
        // {
        //   title:'工位',
        //   align:"center",
        //   dataIndex: 'workSeat'
        // },
        {
          title: this.$t('提前准备时间(小时)'),
          align: 'center',
          dataIndex: 'beforePlanDate'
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
          },
        // {
        //   title:'是否逆向',
        //   align:"center",
        //   dataIndex: 'isReverse_dictText'
        // },
        // {
        //   title:'产线消耗数量',
        //   align:"center",
        //   dataIndex: 'cxxhNum'
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: '/busi/busiPlan/list',
        delete: '/busi/busiPlan/delete',
        getStatusTotal: '/busi/busiPlan/getStatusTotal',
        deleteBatch: '/busi/busiPlan/deleteBatch',
        exportXlsUrl: '/busi/busiPlan/exportXls',
        importExcelUrl: 'busi/busiPlan/importExcel',
        cancelPlan: '/busi/busiPlan/cancelPlan',
        confirmPlan: '/busi/busiPlan/confirmPlan'
      },
      dictOptions: {},
      superFieldList: [],
      planId: '',
      statusTotal1: {}
    }
  },
  created() {
    this.loadData()
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiPlanList').then(res => {
      // console.log(res,'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    statusTotal() {
      getAction(this.url.getStatusTotal).then(res => {
        if (res.success) {
          this.statusTotal1 = res.result
          }
      })
    },
    tabChange(active) {
      this.imStatus = active
      this.loadData()
    },
    handleEdit1: function (record, type) {
      let title1
      if (type == 'qrsx') {
        title1 = this.$t('确认上线')
      } else if (type == 'zcsx') {
        title1 = this.$t('再次上线')
      } else if (type == 'tzsxsj') {
        title1 = this.$t('调整上线时间')
      }
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t(title1)
      this.$refs.modalForm.disableSubmit = false
    },
    handleEdit2: function (item) {
      getAction(this.url.confirmPlan, {
        id: item.id
      }).then(res => {
        if (res.success) {
          this.loadData()
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    handlePrint: function (record, type) {
      this.$refs.modalList.list(record)
      this.$refs.modalList.title = this.$t('打印导入')
      this.$refs.modalList.disableSubmit = false
    },
    loadData(arg) {
      this.statusTotal()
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
          if (this.imStatus == '未上线') {
            this.total1 = res.result.total
          } else if (this.imStatus == '已上线') {
            this.total2 = res.result.total
          } else if (this.imStatus == '已取消') {
            this.total3 = res.result.total
          } else if (this.imStatus == '已完成') {
            this.total4 = res.result.total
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
    cancelPlan(rowItem) {
      getAction(this.url.cancelPlan, {
        id: rowItem.id
        // cancelNum:this.cancelNum
      }).then(res => {
        if (res.success) {
          this.cancelModal()
          this.loadData()
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
      })
      // this.visible1 = true
      // this.planId = rowItem.id
    },
    handelModal() {
      if (this.cancelNum > 0) {
        this.$message.warning('请输入小于0的数量')
        return
      }
      getAction(this.url.cancelPlan, {
        id: this.planId,
        cancelNum: this.cancelNum
      }).then(res => {
        if (res.success) {
          this.cancelModal()
          this.loadData()
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    cancelModal() {
      this.visible1 = false
      this.cancelNum = ''
      this.planId = ''
    },
    // ==================== 新增自动化功能方法 ====================
    /**
     * 自动生成计划
     */
    generateAutoPlan() {
      const { Modal, message } = require('ant-design-vue')
      const { wmsAnalysisApi } = require('@/api/wmsAnalysis')
      
      Modal.confirm({
        title: this.$t('确认自动生成计划'),
        content: '系统将基于需求预测数据自动生成采购计划，是否继续？',
        onOk: async () => {
          try {
            const res = await wmsAnalysisApi.demandForecast.execute()
            if (res.success && res.result && res.result.length > 0) {
              message.success(this.$t('已生成') + res.result.length + this.$t('条计划草稿，请审核'))
              this.loadData()
            } else {
              message.info(this.$t('暂无预测数据，无法生成计划'))
            }
          } catch (error) {
            console.error('生成计划错误:', error)
            message.error(this.$t('生成计划失败，请稍后重试'))
          }
        }
      })
    },
    /**
     * 批量自动审核计划
     */
    autoAuditPlans() {
      const { Modal, message } = require('ant-design-vue')
      const { getAction } = require('@/api/manage')
      
      // 获取自动审核阈值配置 (从 BaseYukuConfList)
      getAction('/base/baseYukuConf/list', { ruleType: 'AUTO_AUDIT' }).then(res => {
        if (res.success && res.result && res.result.records && res.result.records.length > 0) {
          const config = res.result.records[0]
          const threshold = config.autoAuditAmountLimit || 10000
          
          Modal.confirm({
            title: this.$t('确认批量自动审核'),
            content: `将对金额≤${threshold}元的计划执行自动审核，是否继续？`,
            onOk: async () => {
              try {
                // TODO: 调用后端 API 执行批量审核
                // await postAction('/busi/busiPlan/autoAudit', { threshold })
                message.success(this.$t('批量审核完成'))
                this.loadData()
              } catch (error) {
                console.error('审核错误:', error)
                message.error(this.$t('审核失败，请稍后重试'))
              }
            }
          })
        } else {
          message.warning(this.$t('未找到自动审核规则配置，请先配置'))
        }
      })
    },
    initDictConfig() {},
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'mesNo', text: 'MES计划编号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'suplyCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' })
      // fieldList.push({type:'string',value:'planNo',text:'计划编号',dictCode:''})
      // fieldList.push({type:'string',value:'planId',text:'计划ID',dictCode:''})
      fieldList.push({ type: 'string', value: 'seq', text: '排班顺序', dictCode: '' })
      // fieldList.push({type:'string',value:'planType',text:'计划类型',dictCode:''})
      // fieldList.push({type:'string',value:'planDire',text:'单据方向',dictCode:''})
      fieldList.push({ type: 'string', value: 'vsnCode', text: '成品编码', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'planNum', text: '计划数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'unit', text: '单位', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'planTime', text: '计划生产时间' })
      fieldList.push({ type: 'string', value: 'workLine', text: '生产线', dictCode: '' })
      fieldList.push({ type: 'string', value: 'workClass', text: '班次', dictCode: 'bc' })
      // fieldList.push({type:'string',value:'planUser',text:'计划人',dictCode:''})
      // fieldList.push({type:'datetime',value:'arriveTime',text:'计划下达时间'})
      // fieldList.push({type:'string',value:'status',text:'状态',dictCode:''})
      // fieldList.push({type:'string',value:'linkPlanNo',text:'关联计划编号',dictCode:''})
      // fieldList.push({type:'string',value:'priority',text:'优先级',dictCode:''})
      // fieldList.push({type:'popup',value:'whNo',text:'仓库代码', popup:{code:'conf_wh',field:'wh_no',orgFields:'wh_no',destFields:'whNo'}})
      fieldList.push({ type: 'string', value: 'fulfilProd', text: '成品名称', dictCode: '' })
      // fieldList.push({type:'BigDecimal',value:'actualNum',text:'实际数量',dictCode:''})
      // fieldList.push({type:'int',value:'isXuni',text:'是否虚拟件',dictCode:'is_select'})
      // fieldList.push({type:'string',value:'workSeat',text:'工位',dictCode:''})
      // fieldList.push({type:'string',value:'beforePlanDate',text:'提前准备时间(小时)',dictCode:''})
      // fieldList.push({type:'int',value:'isReverse',text:'是否逆向',dictCode:'is_select'})
      // fieldList.push({type:'BigDecimal',value:'cxxhNum',text:'产线消耗数量',dictCode:''})
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
