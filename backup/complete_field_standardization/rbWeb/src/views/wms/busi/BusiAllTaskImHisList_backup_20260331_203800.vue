<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('任务类型')">
              <!-- <a-input :placeholder="$t('请选择任务类型')" v-model="queryParam.taskType"></a-input> -->
              <j-dict-select-tag v-model="queryParam.taskType" dictCode="operation" :placeholder="$t('请选择任务类型')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓库代码')">
              <a-input :placeholder="$t('请输入仓库代码')" v-model="queryParam.whNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('关联类型')">
              <!-- <a-input :placeholder="$t('请输入关联类型')" v-model="queryParam.linkType"></a-input> -->
              <j-dict-select-tag :placeholder="$t('请选择关联类型')" v-model="queryParam.linkType" dictCode="task_link_type" />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('关联单号')">
                <a-input :placeholder="$t('请输入关联单号')" v-model="queryParam.linkNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('生产批次')">
                <a-input :placeholder="$t('请输入生产批次')" v-model="queryParam.imBatchNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料件号')">
                <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.materialCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料名称')">
                <a-input :placeholder="$t('请输入物料名称')" v-model="queryParam.materialName"></a-input>
              </a-form-item>
            </a-col>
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
              <a-form-item :label="$t('载具码')">
                <a-input :placeholder="$t('请输入载具码')" v-model="queryParam.stackNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('源载具码')">
                <a-input :placeholder="$t('请输入源载具码')" v-model="queryParam.sourceStackNo"></a-input>
              </a-form-item>
            </a-col>
<!--            <a-col :xl="9" :lg="14" :md="12" :sm="24">-->
<!--              <a-form-item :label="$t('创建时间')">-->
<!--                <j-date :placeholder="$t('请选择开始日期')" class="query-group-cust" dateFormat="YYYY-MM-DD HH:mm:ss"-->
<!--                  v-model="queryParam.createTime_begin"></j-date>-->
<!--                <span class="query-group-split-cust"></span>-->
<!--                <j-date :placeholder="$t('请选择结束日期')" class="query-group-cust" dateFormat="YYYY-MM-DD HH:mm:ss"-->
<!--                  v-model="queryParam.createTime_end"></j-date>-->
<!--              </a-form-item>-->
<!--            </a-col>-->
            <!--          <a-col :xl="3" :lg="7" :md="8" :sm="24">-->
            <!--            <a-form-item :label="$t('凭证状态')">-->
            <!--              <a-select  v-model="queryParam.dealStatus" :placeholder="$t('请选择')">-->
            <!--                <a-select-option value="1">已推送</a-select-option>-->
            <!--                <a-select-option value="0">未推送</a-select-option>-->
            <!--              </a-select>-->
            <!--            </a-form-item>-->
            <!--          </a-col>-->
            <!-- <a-col :xl="3" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('特殊库存')">
              <a-input :placeholder="$t('请输入特殊库存')" v-model="queryParam.imGoodsType"></a-input>
            </a-form-item>
          </a-col> -->

            <!--            <a-col :xl="6" :lg="7" :md="8" :sm="24">-->
            <!--              <a-form-item :label="$t('关联类型')">-->
            <!--                <j-dict-select-tag v-model="queryParam.linkType" dictCode="operation" :placeholder="$t('请选择')"  />-->
            <!--              </a-form-item>-->
            <!--            </a-col>-->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('操作人')">
                <j-search-select-tag v-model="queryParam.user_name" dict="base_user,user_no,user_name"
                  :placeholder="$t('请选择操作人')"></j-search-select-tag>
              </a-form-item>
            </a-col>
            <a-col :xl="3" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('创建人')">
                <a-input :placeholder="$t('请输入创建人')" v-model="queryParam.createBy"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('上一环节操作人')">
                <a-input :placeholder="$t('请输入上一环节操作人')" v-model="queryParam.reqUser"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="3" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('班次')">
                <j-dict-select-tag type="list" v-model="queryParam.workClass" dictCode="bc"
                  :placeholder="$t('请选择班次')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商代码')">
                <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supplierCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.supplierName"></a-input>
              </a-form-item>
            </a-col>
            <!--            <a-col :xl="3" :lg="7" :md="8" :sm="24">-->
            <!--              <a-form-item :label="$t('操作人')">-->
            <!--                <a-input :placeholder="$t('请输入')" v-model="queryParam.operUser"></a-input>-->
            <!--              </a-form-item>-->
            <!--            </a-col>-->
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
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload"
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
      <!-- <a-popconfirm :title="$t('确定推送凭据吗?')" @confirm="() => menuPush()">
        <a-button>{{$t('推送SAP')}}</a-button>
      </a-popconfirm> -->
      <!-- <a-divider type="vertical" /> -->
      <a-button type="primary" icon="download" v-has="'admin:allTkExp'"
        @click="handleExportXls('历史任务-全部记录')">{{ $t('导出') }}</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <!-- <a-button type="primary" icon="import">{{$t('导入')}}</a-button> -->
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-button @click="handlePrint('taskHis')">批量打印标签</a-button>
      <!--      <a-button @click="printOm()">{{$t('打印成品入库清单')}}</a-button>-->
      <!--      <a-button @click="menuPush()">{{$t('推送SAP')}}</a-button>-->
      <!--      <a-button type="primary" icon @click="pushtosap" :loading="loading1"  >{{-->
      <!--          $t('批量推送SAP')-->
      <!--        }}</a-button>-->
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>-->
    </div>
    
    <!-- 操作指引 -->
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    
    <!-- table 区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table headingCode="BusiAllTaskImHisList" ref="table" size="middle" bordered rowKey="id" :columns="columns"
        :dataSource="dataSource" :pagination="false" :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" class="j-table-force-nowrap"
        @change="handleTableChange">
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img v-else :src="getImgView(text)" height="25px" alt
            style="max-width:80px;font-size: 12px;font-style: italic;" />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)"
            v-has="'admin:allTkDwLoad'">{{ $t('下载') }}</a-button>
        </template>

        <span slot="action" slot-scope="text, record" v-show="record.id != '合计'">
          <a-popconfirm :title="$t('确定编辑?')" @confirm="() => handleEdit(record)">
            <a>{{ $t('编辑') }}</a>
          </a-popconfirm>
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
      <Pagination v-model="ipagination.current" :total="ipagination.total" show-size-changer
        :page-size="ipagination.pageSize" @onShowSizeChange="onShowSizeChange"
        :pageSizeOptions="ipagination.pageSizeOptions"></Pagination>
    </div>

    <busi-all-task-im-his-modal ref="modalForm" @ok="modalFormOk"></busi-all-task-im-his-modal>
    <HisListPush ref="HisListPush" />
    <printCPRKD ref="printCPRKD" />
    <ShippingMark ref="ShippingMark" />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiAllTaskImHisModal from './modules/BusiAllTaskImHisModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import HisListPush from '@/views/wms/busi/modules/hisListPush'
import printCPRKD from './modules/printCPRKD'
import { getAction, postAction, getOperateList } from '@/api/manage'
import Pagination from '@/components/page/Pagination.vue'
import ShippingMark from '@/views/lwwms/box/modules/ShippingMark'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BusiAllTaskImHisList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiAllTaskImHisModal,
    HisListPush,
    printCPRKD,
    ShippingMark,
    Pagination,
    OperateGuidance,
  },
  data() {
    return {
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      imgUrl: '',
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + "-" + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0
      },
      initPageSize: 10,
      disableMixinCreated: true,
      isAddPoint: false,
      description: '历史任务-管理页面',
      // 表头
      columns: [
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: "center",
          fixed: 'left',
          // width:82,
          scopedSlots: { customRender: 'action' }
        },
        /*          {
                    title: '#',
                    dataIndex: '',
                    key:'rowIndex',
                    width:60,
                    align:"center",
                    customRender:function (t,r,index) {
                      return parseInt(index)+1;
                    }
                  },*/
        {
          title: this.$t('仓库'),
          align: "center",
          dataIndex: 'whNo'
        },
        {
          title: this.$t('关联类型'),
          align: "center",
          dataIndex: 'linkType_dictText'
        },
        {
          title: this.$t('关联单号'),
          align: "center",
          dataIndex: 'linkNo'
        },
        {
          title: this.$t('供应商代码'),
          align: "center",
          dataIndex: 'supplierCode'
        },
        {
          title: this.$t('供应商名称'),
          align: "center",
          dataIndex: 'supplierName'
        },
        {
          title: this.$t('物料件号'),
          align: "center",
          dataIndex: 'materialCode'
        },
        {
          title: this.$t('物料名称'),
          align: "center",
          dataIndex: 'materialName'
        },
        {
          title: this.$t('当前载具码'),
          align: "center",
          dataIndex: 'stackNo'
        },
        {
          title: this.$t('源载具码'),
          align: 'center',
          dataIndex: 'sourceStackNo',
        },
        {
          title: this.$t('任务单号'),
          align: "center",
          dataIndex: 'taskNo'
        },
        {
          title: this.$t('库存类型'),
          align: "center",
          dataIndex: 'imGoodsType'
        },
        {
          title: this.$t('任务类型'),
          align: "center",
          dataIndex: 'taskType_dictText'
        },
        // {
        //   title: this.$t('binv'),
        //   align: "center",
        //   dataIndex: 'binv'
        // },
        // {
        //   title: this.$t('转K凭证'),
        //   align:"center",
        //   dataIndex: 'linkName'
        // },
        {
          title: this.$t('源类型'),
          align: "center",
          dataIndex: 'sourceType_dictText'
        },
        {
          title: this.$t('源仓位'),
          align: "center",
          dataIndex: 'sourceStorage'
        },
        // {
        //   title: this.$t('调入货主'),
        //   align:"center",
        //   dataIndex: 'huozhu'
        // },
        {
          title: this.$t('目标类型'),
          align: "center",
          dataIndex: 'tarType_dictText'
        },
        {
          title: this.$t('目标仓位'),
          align: "center",
          dataIndex: 'tarStorage'
        },
        {
          title: this.$t('任务数量'),
          align: "center",
          dataIndex: 'taskNum'
        },
        // {
        //   title: this.$t('任务单位'),
        //   align:"center",
        //   dataIndex: 'taskUnit'
        // },
        {
          title: this.$t('已完成数量'),
          align: "center",
          dataIndex: 'completeNum'
        },
        // {
        //   title: this.$t('单位是否转换'),
        //   align:"center",
        //   dataIndex: 'isChange_dictText'
        // },
        {
          title: this.$t('班次'),
          align: "center",
          dataIndex: 'workClass_dictText'
        },
        {
          title: this.$t('请求人'),
          align: "center",
          dataIndex: 'reqUser'
        },
        {
          title: this.$t('请求时间'),
          align: "center",
          dataIndex: 'reqTime',
          // customRender:function (text) {
          //   return !text?"":(text.length>10?text.substr(0,10):text)
          // }
        },
        {
          title: this.$t('操作人'),
          align: "center",
          dataIndex: 'operUser'
        },
        {
          title: this.$t('最后操作时间'),
          align: "center",
          dataIndex: 'operTime',
          // customRender:function (text) {
          //   return !text?"":(text.length>10?text.substr(0,10):text)
          // }
        },
        {
          title: this.$t('标准工时(分)'),
          align: "center",
          dataIndex: 'standardHour'
        },
        {
          title: this.$t('处理时限（分）'),
          align: "center",
          dataIndex: 'limitHour'
        },
        {
          title: this.$t('任务优先级'),
          align: "center",
          dataIndex: 'priority_dictText'
        },
        {
          title: this.$t('审核人'),
          align: "center",
          dataIndex: 'approUser'
        },
        {
          title: this.$t('最后审核时间'),
          align: "center",
          dataIndex: 'approTime',
          // customRender:function (text) {
          //   return !text?"":(text.length>10?text.substr(0,10):text)
          // }
        },
        {
          title: this.$t('处理状态'),
          align: "center",
          dataIndex: 'dealStatus'
        },
        // {
        //   title: this.$t('凭证号'),
        //   align:"center",
        //   dataIndex: 'omsOrderid'
        // },
        {
          title: this.$t('是否异常单'),
          align: "center",
          dataIndex: 'isUnnormal_dictText'
        },
        {
          title: this.$t('生产批次'),
          align: "center",
          dataIndex: 'produceBatchNo'
        },
        {
          title: this.$t('生产日期'),
          align: "center",
          dataIndex: 'imBatchNo'
        },
        {
          title: this.$t('附件ID'),
          align: "center",
          dataIndex: 'fileId'
        },
        {
          title: this.$t('任务状态'),
          align: "center",
          dataIndex: 'taskStatus_dictText'
        },
        // {
        //   title: this.$t('关联行项目号'),
        //   align:"center",
        //   dataIndex: 'linkLineItemNo'
        // },
        // {
        //   title: this.$t('备份时间'),
        //   align:"center",
        //   dataIndex: 'bakTime',
        // customRender:function (text) {
        //   return !text?"":(text.length>10?text.substr(0,10):text)
        // }
        // },
        {
          title: this.$t('创建人'),
          align: "center",
          dataIndex: 'createBy_dictText'
        },
        {
          title: this.$t('创建日期'),
          align: "center",
          dataIndex: 'createTime'
        },
        {
          title: this.$t('备注'),
          align: "center",
          dataIndex: 'remark'
        },
      ],
      url: {
        list: "/busi/busiTaskImHis/list",
        delete: "/busi/busiTaskImHis/delete",
        deleteBatch: "/busi/busiTaskImHis/deleteBatch",
        exportXlsUrl: "/busi/busiTaskImHis/exportXls",
        importExcelUrl: "busi/busiTaskImHis/importExcel",
        pushUrl: "/push/lwPushItem/migo"
      },
      dictOptions: {},
      superFieldList: [],
      // taskType:'naru'
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('WMS_ALL_TASK_IM_HIS')
    
    // 保留原有的图片加载逻辑
    getOperateList('wms/busi/BusiAllTaskImHisList').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    //初始化每页条数
    this.initPageSize = this.ipagination.pageSize
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    handlePrint(e) {
      if (this.selectedRowKeys.length < 1) {
        this.$message.warning(this.$t('请选择一条记录!'))
        return
      }
      let ids = this.selectedRowKeys.join(',')
      let data = {
        list: this.selectionRows,
        param: {
          id: ids,
          type: e,
          pageType: 'SHDJ',
        },
      }
      this.$refs.ShippingMark.onShow(data)
    },
    // 分页改变时调用组件里的方法
    onShowSizeChange(current, pageSize) {
      this.ipagination.current = current
      this.ipagination.pageSize = pageSize
      //调整每页请求数值
      this.initPageSize = this.ipagination.pageSize
      this.loadData()
    },
    dataHandling() {
      //动态新增每页条数
      this.ipagination.pageSize = this.initPageSize + 1
      let completeNum = 0
      let taskNum = 0
      this.dataSource.map((item, index) => {
        completeNum = Number(completeNum) + Number(item.completeNum)
        taskNum = Number(taskNum) + Number(item.taskNum)
      })
      let obj = { completeNum, taskNum, id: '合计' }
      this.dataSource.push(obj)
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      //设置请求的条数为初始值
      this.ipagination.pageSize = this.initPageSize
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1;
      }
      var params = this.getQueryParams();//查询条件
      this.loading = true;
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result;
          this.dataHandling()
          if (res.result.total) {
            this.ipagination.total = res.result.total;
          }
          //update-end---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false;
      })
    },
    printOm() {
      if (this.selectedRowKeys.length < 1) {
        this.$message.warning(this.$t('请选择记录!'))
        return
      }
      var firstRow = this.selectionRows[0].linkNo
      var everyResult = this.selectionRows.every(item => item.linkNo == firstRow);
      if (!everyResult) {
        this.$message.warning(this.$t('请选择相同关联单号的数据进行打印!'))
        return
      }
      this.$refs.printCPRKD.show(this.selectionRows)


    },
    menuPush() {
      if (this.selectedRowKeys.length != 1) {
        this.$message.warning(this.$t('请选择一条记录!'))
        return
      }
      // let ids = this.selectedRowKeys.join(',')
      // this.selectionRows.map((item, index) => {
      //   // item.goodsId = item.goodsCode
      //   item.eachBox = item.baseGoodscount
      //   item.goodsCode = item.goodsId
      //   item.proData = item.createTime
      // })
      let obj = {
        linkNo: this.selectionRows[0].linkNo
      }
      this.$refs.HisListPush.onShow(obj)



      console.log(this.selectionRows, '----');
      // if (this.selectedRowKeys.length <= 0) {
      //   this.$message.warning(this.$t('请选择一条记录！'));
      //   return;
      // } else {
      // }
      // linkno
      // ?linkno=DN202306160044&ruleno=10
      // getAction(this.url.menuPushUrl,{ username:record.userNo}).then(res=>{
      //     if(res.code === 200){
      //       this.$message.success(res.message)
      //     }else{
      //       this.$message.error(res.message)
      //     }
      //   })
    },
    pushtosap() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      } else {
        this.Ids = []
        this.selectionRows.forEach((item) => {
          let choseId = {
            id: item.id,
          }
          this.Ids.push(choseId)
        })
        console.log(this.Ids, '我是id和数量')
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否批量推送SAP?'),
        onOk: function () {
          that.loading1 = true
          postAction(`/push/lwPushItem/posttosap`, {
            list01: that.Ids,
            sourceType: 'pushtosap',
          }).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        },
      })
    },
    initDictConfig() {
    },
    //   loadData(arg) {
    //   if(!this.url.list){
    //     this.$message.error("请设置url.list属性!")
    //     return
    //   }
    //   //加载数据 若传入参数1则加载第一页的内容
    //   if (arg === 1) {
    //     this.ipagination.current = 1;
    //   }
    //   var params = this.getQueryParams();//查询条件
    //   params.taskType = this.taskType
    //   this.loading = true;
    //   getAction(this.url.list, params).then((res) => {
    //     if (res.success) {
    //       this.dataSource = res.result.records||res.result;
    //       if(res.result.total)
    //       {
    //         this.ipagination.total = res.result.total;
    //       }
    //       //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
    //     }
    //     if(res.code===510){
    //       this.$message.warning(res.message)
    //     }
    //     this.loading = false;
    //   })
    // },
    getSuperFieldList() {
      let fieldList = [];
      fieldList.push({ type: 'string', value: 'taskNo', text: '任务单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'materialCode', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'materialName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stackNo', text: '载具码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplierCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplierName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'taskType', text: '任务类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkName', text: '关联单号名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'sourceType', text: this.$t('源类型'), dictCode: '' })
      fieldList.push({ type: 'string', value: 'sourceStorage', text: this.$t('源仓位'), dictCode: '' })
      // fieldList.push({type:'string',value:'huozhu',text:'调入货主',dictCode:''})
      fieldList.push({ type: 'string', value: 'tarType', text: this.$t('目标类型'), dictCode: '' })
      fieldList.push({ type: 'string', value: 'tarStorage', text: this.$t('目标仓位'), dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'taskNum', text: '任务数量', dictCode: '' })
      // fieldList.push({type:'string',value:'taskUnit',text:'任务单位',dictCode:''})
      fieldList.push({ type: 'BigDecimal', value: 'completeNum', text: '已完成数量', dictCode: '' })
      // fieldList.push({type:'int',value:'isChange',text:'单位是否转换',dictCode:'is_select'})
      fieldList.push({ type: 'string', value: 'workClass', text: '班次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'reqUser', text: '请求人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'reqTime', text: '请求时间' })
      fieldList.push({ type: 'string', value: 'operUser', text: this.$t('操作人'), dictCode: '' })
      fieldList.push({ type: 'date', value: 'operTime', text: '最后操作时间' })
      // fieldList.push({ type: 'BigDecimal', value: 'standardHour', text: '标准工时(分)', dictCode: '' })
      // fieldList.push({ type: 'BigDecimal', value: 'limitHour', text: '处理时限（分）', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'priority', text: '任务优先级', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'approUser', text: '审核人', dictCode: '' })
      // fieldList.push({ type: 'date', value: 'approTime', text: '最后审核时间' })
      // fieldList.push({ type: 'string', value: 'dealStatus', text: '处理状态', dictCode: '' })
      // fieldList.push({ type: 'int', value: 'isUnnormal', text: '是否异常单', dictCode: '' })
      fieldList.push({ type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'imBatchNo', text: '生产日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'fileId', text: '附件ID', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'taskStatus', text: '任务状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
      // fieldList.push({type:'string',value:'linkLineItemNo',text:'关联行项目号',dictCode:''})
      // fieldList.push({type:'date',value:'bakTime',text:'备份时间'})
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';

.ant-table-row-cell-break-word {
  text-align: center;
}
</style>