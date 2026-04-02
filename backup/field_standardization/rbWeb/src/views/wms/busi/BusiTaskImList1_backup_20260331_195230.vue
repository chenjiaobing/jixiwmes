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
              <a-form-item :label="$t('班次')">
                <j-dict-select-tag type="list" v-model="queryParam.workClass" dictCode="bc" :placeholder="$t('请选择')" />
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
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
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
      <a-button type="primary" icon="download"
                v-has="'admin:ykTkExp'"
                @click="handleExportSetXls('欠料计划表')">{{$t('导出')}}</a-button>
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
      <a-button type="primary" @click="pickTask()"
                v-has="'admin:ykTkPlFp'"
                icon="swap">{{$t('批量分配')}}</a-button>
    </div>
    
    <!-- 操作指引 -->
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    
    <!-- table 区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:ykTkClear'">{{$t('清空')}}</a>
      </div>

      <e-table headingCode="BusiTaskImList1"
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
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无图片')}}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
            v-has="'admin:ykTkDwLoad'"
          >{{$t('下载')}}</a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{$t('编辑')}}</a>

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
          <a @click="handleDetail(record)">{{$t('详情')}}</a>
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm>-->
        </span>
      </e-table>
    </div>

    <busi-task-im-modal ref="modalForm" @ok="modalFormOk"></busi-task-im-modal>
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
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiTaskImModal from './modules/BusiTaskImModal'
import BusiPickUserModal from './modules/BusiPickUserModal'
import { getAction } from '@/api/manage'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BusiTaskImList1',
  mixins:[JeecgListMixin, mixinDevice],
  components: {
    BusiTaskImModal,
    BusiPickUserModal,
    OperateGuidance,
  },
  data () {
    return {
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      imgUrl: '',
      description: '任务 - 越库任务',
      /* 排序参数 */
      isorter:{
        column: 'approTime,suplyCode,goodsNo',
        order: 'asc,asc,asc',
      },
      // 表头
      columns: [
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align:"center",
          fixed:'left',
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('物料件号'),
          align:"center",
          dataIndex: 'goodsNo'
        },
        {
          title: this.$t('物料名称'),
          align:"center",
          dataIndex: 'goodsName'
        },
        {
          title: this.$t('供应商代码'),
          align:"center",
          dataIndex: 'suplyCode'
        },
        {
          title: this.$t('供应商名称'),
          align:"center",
          dataIndex: 'suplyName'
        },
        {
          title: this.$t('计划数量'),
          align:"center",
          dataIndex: 'attr2'
        },
        {
          title: this.$t('已下达数量'),
          align:"center",
          dataIndex: 'attr3'
        },
        {
          title: this.$t('欠料数量'),
          align:"center",
          dataIndex: 'taskNum'
        },
        {
          title: this.$t('已完成数量'),
          align:"center",
          dataIndex: 'completeNum'
        },
        {
          title: this.$t('剩余欠料数量'),
          align:"center",
          dataIndex: 'attr1'
        },
        {
          title: this.$t('来料类型'),
          align:"center",
          dataIndex: 'imGoodsType_dictText'
        },
        {
          title: this.$t('请求人'),
          align:"center",
          dataIndex: 'reqUser_dictText'
        },
        {
          title: this.$t('请求时间'),
          align:"center",
          dataIndex: 'reqTime',
          // customRender:function (text) {
          //   return !text?"":(text.length>10?text.substr(0,10):text)
          // }
        },
        {
          title: this.$t('任务优先级'),
          align:"center",
          dataIndex: 'priority_dictText'
        },
        {
          title: this.$t('计划类型'),
          align:"center",
          dataIndex: 'approUser'
        },
        {
          title: this.$t('计划需求时间'),
          align:"center",
          dataIndex: 'approTime',
          // customRender:function (text) {
          //   return !text?"":(text.length>10?text.substr(0,10):text)
          // }
        },
        {
          title: this.$t('关联单号'),
          align:"center",
          dataIndex: 'linkNo'
        },
        {
          title: this.$t('关联行项目号'),
          align:"center",
          dataIndex: 'linkLineItemNo'
        },
        {
          title: this.$t('备注'),
          align:"center",
          dataIndex: 'remark'
        },
      ],
      url: {
        list: "/busi/busiTaskIm/list",
        delete: "/busi/busiTaskIm/delete",
        deleteBatch: "/busi/busiTaskIm/deleteBatch",
        exportXlsUrl: "/busi/busiTaskIm/exportXls1",
        importExcelUrl: "busi/busiTaskIm/importExcel",
        pickTaskUrl: '/busi/busiTaskIm/pickTask'

      },
      dictOptions: {},
      superFieldList: [],
      taskIds: '',
      taskType:'yueku'
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('WMS_TASK_IM_1')
    
    // 保留原有的图片加载逻辑
    getOperateList('wms/busi/BusiTaskImList1').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
    this.loadData()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    initDictConfig() {},
    pickTask() {
      this.$refs.modalForm1.list()
      this.$refs.modalForm1.title = '人员列表'
      this.$refs.modalForm1.disableSubmit = false
      this.loadData()
    },
    loadData(arg) {
      if(!this.url.list){
        this.$message.error("请设置url.list属性!")
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1;
      }
      if(this.queryParam.binGroup){
        this.queryParam.binGroup = this.queryParam.binGroup+'_nlike'
      }
      this.queryParam.taskType = this.taskType+'_nlike'
      this.queryParam.taskStatus = 'dcl,wwc_nlike'
      var params = this.getQueryParams();//查询条件
      params.taskType = this.taskType
      this.loading = true;
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          this.dataSource = res.result.records||res.result;
          if(res.result.total)
          {
            this.ipagination.total = res.result.total;
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if(res.code===510){
          this.$message.warning(res.message)
        }
        this.loading = false;
      })
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys;
      this.selectionRows = selectionRows;
      this.taskIds = selectedRowKeys.join(",")
    },
    popupCallback(value,row){
      this.queryParam = Object.assign(this.queryParam, row);
    },
    getSuperFieldList(){
      let fieldList=[];
      fieldList.push({type:'string',value:'taskNo',text:'入库单号',dictCode:''})
      fieldList.push({type:'string',value:'goodsNo',text:'物料件号',dictCode:''})
      fieldList.push({type:'string',value:'goodsName',text:'物料名称',dictCode:''})
      fieldList.push({type:'string',value:'stackNo',text:'载具码',dictCode:''})
      fieldList.push({type:'string',value:'suplyCode',text:'供应商代码',dictCode:''})
      fieldList.push({type:'string',value:'suplyName',text:'供应商名称',dictCode:''})
      fieldList.push({type:'string',value:'taskType',text:'任务类型',dictCode:''})
      fieldList.push({type:'string',value:'linkName',text:'关联单号名称',dictCode:''})
      fieldList.push({type:'string',value:'sourceType',text:'源类型',dictCode:''})
      fieldList.push({type:'string',value:'sourceStorage',text:'源仓位',dictCode:''})
      fieldList.push({type:'string',value:'tarType',text:'目标类型',dictCode:''})
      fieldList.push({type:'string',value:'tarStorage',text:'目标仓位',dictCode:''})
      fieldList.push({type:'BigDecimal',value:'taskNum',text:'任务数量',dictCode:''})
      fieldList.push({type:'string',value:'taskUnit',text:'任务单位',dictCode:''})
      fieldList.push({type:'BigDecimal',value:'completeNum',text:'已完成数量',dictCode:''})
      fieldList.push({type:'int',value:'isChange',text:'单位是否转换',dictCode:'is_select'})
      fieldList.push({type:'string',value:'workClass',text:'班次',dictCode:''})
      fieldList.push({type:'string',value:'reqUser',text:'请求人',dictCode:''})
      fieldList.push({type:'date',value:'reqTime',text:'请求时间'})
      fieldList.push({type:'string',value:'operUser',text:'操作人',dictCode:''})
      fieldList.push({type:'date',value:'operTime',text:'最后操作时间'})
      fieldList.push({type:'BigDecimal',value:'standardHour',text:'标准工时(分)',dictCode:''})
      fieldList.push({type:'BigDecimal',value:'limitHour',text:'处理时限（分）',dictCode:''})
      fieldList.push({type:'string',value:'priority',text:'任务优先级',dictCode:''})
      fieldList.push({type:'string',value:'approUser',text:'审核人',dictCode:''})
      fieldList.push({type:'date',value:'approTime',text:'最后审核时间'})
      fieldList.push({type:'string',value:'dealStatus',text:'处理状态',dictCode:''})
      fieldList.push({type:'int',value:'isUnnormal',text:'是否异常单',dictCode:''})
      fieldList.push({type:'string',value:'produceBatchNo',text:'生产批次',dictCode:''})
      fieldList.push({type:'string',value:'imBatchNo',text:'生产日期',dictCode:''})
      fieldList.push({type:'string',value:'fileId',text:'附件ID',dictCode:''})
      fieldList.push({type:'string',value:'taskStatus',text:'任务状态',dictCode:''})
      fieldList.push({type:'string',value:'linkNo',text:'预约单号',dictCode:''})
      fieldList.push({type:'string',value:'linkType',text:'关联类型',dictCode:''})
      fieldList.push({type:'string',value:'linkLineItemNo',text:'关联行项目号',dictCode:''})
      fieldList.push({type:'Text',value:'remark',text:'备注',dictCode:''})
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