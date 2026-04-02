<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl='imgUrl'></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('异常名称')">
               <j-dict-select-tag type="list" v-model="queryParam.unnarmalDesc"
                dictCode="base_unnormal,unnormal_name,unnormal_name,1=1 group by unnormal_name"
                :placeholder="$t('请选择异常名称')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('异常类型')">
              <a-input v-model="queryParam.unnarmalType" :placeholder="$t('请输入异常类型')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('上报人')">
              <a-input v-model="queryParam.reportUser" :placeholder="$t('请输入上报人')" />
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('操作人')">
              <j-popup
                v-model="queryParam.reportUser_t"
                field="reportUser_t"
                org-fields="reportUser,realname"
                dest-fields="reportUser,reportUser_t"
                code="sys_user"
                :multi="false"
                @input="popupCallback"
              />
               <a-input :placeholder="$t('请输入操作人')" v-model="queryParam.operUser"></a-input>
            </a-form-item>
          </a-col> -->
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料件号')">
                <a-input v-model="queryParam.goodsNo" :placeholder="$t('请输入物料件号')" />
              </a-form-item>
            </a-col>

            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料名称')">
                <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入物料名称')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商代码')">
                <a-input v-model="queryParam.suplyCode" :placeholder="$t('请输入供应商代码')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input v-model="queryParam.suplyName" :placeholder="$t('请输入供应商名称')" />
              </a-form-item>
            </a-col>
            <a-col :xl='10' :lg='14' :md='12' :sm='24'>
              <a-form-item :label="$t('创建时间')">
                <j-date
                  :placeholder="$t('请选择开始日期')"
                  class='query-group-cust'
                  dateFormat='YYYY-MM-DD'
                  v-model='queryParam.createTime_begin'
                ></j-date>
                <span class='query-group-split-cust'></span>
                <j-date
                  :placeholder="$t('请选择结束日期')"
                  class='query-group-cust'
                  dateFormat='YYYY-MM-DD'
                  v-model='queryParam.createTime_end'
                ></j-date>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{ $t('查询') }}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <!-- <a-button type="primary" icon="plus" @click="handleAdd">{{$t('新增')}}</a-button> -->
      <a-button type="primary" icon="download" v-has="'admin:ycExp'" @click="handleExportXls('异常登记表')">{{ $t('导出')
        }}</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <!-- <a-button type="primary" icon="import">{{$t('导入')}}</a-button> -->
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete"/>
            <span>{{$t('删除')}}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>批量操作</span>
          <a-icon type="down"/>
        </a-button>
      </a-dropdown> -->
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>

      <a-alert type="info" showIcon style="margin-bottom: 16px;">

        <template slot="message">
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600;padding: 0 4px;">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:ycClear'">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <a-tabs @change="tabChange" defaultActiveKey="未处理">
        <a-tab-pane :tab="$t('未处理') + '(' + statusTotal1.wcl + ')'" key="未处理">
          <e-table headingCode="BusiUnnormalList" ref="table" size="middle" bordered rowKey="id"
            class="j-table-force-nowrap" :loading="loading" :columns="columns" :dataSource="dataSource"
            :pagination="ipagination" :expandedRowKeys="expandedRowKeys"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }" @expand="handleExpand"
            @change="handleTableChange">

            <!-- 内嵌table区域 begin -->

            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top" class="infoTabsTable">
                <a-tab-pane :tab="$t('异常处理表')" key="busiUnnaomalDeal" forceRender>
                  <busi-unnaomal-deal-sub-table :record="record" />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>

            <template slot="imgSlot" slot-scope="text">
              <div style="font-size: 12px;font-style: italic;">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt="" style="max-width:80px;height:25px;" />
              </div>
            </template>


            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
              <a-button v-else ghost type="primary" icon="download" size="small" @click="downloadFile(text)"
                v-has="'admin:ycDwLoad'">
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <span v-if="record.unnarmalDesc == '每箱数量不符'">
              <a @click="handleEdit1(record)" v-has="'admin:ycEdit'">{{$t('编辑')}}</a>
              <a-divider type="vertical" v-has="'admin:ycEdit'"/>
          </span> -->
              <a @click="handleEdit1(record)" v-has="'admin:ycEdit'" v-if="record.unnarmalDesc == '每箱数量不符'"
                style="color:red;">处理异常</a>
              <a @click="handleEdit(record)" v-has="'admin:ycHdyc'" v-else>处理异常</a>
              <a-divider type="vertical" v-has="'admin:ycHdyc'" />
              <!-- <a-dropdown>
            <a class="ant-dropdown-link">
              <span>更多 <a-icon type="down"/></span>
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm> -->

            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已处理') + '(' + statusTotal1.ycl + ')'" key="已处理">
          <e-table headingCode="BusiUnnormalList" ref="table" size="middle" bordered rowKey="id"
            class="j-table-force-nowrap" :loading="loading" :columns="columns" :dataSource="dataSource"
            :pagination="ipagination" :expandedRowKeys="expandedRowKeys"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }" @expand="handleExpand"
            @change="handleTableChange">

            <!-- 内嵌table区域 begin -->

            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top">
                <a-tab-pane :tab="$t('异常处理表')" key="busiUnnaomalDeal" forceRender>
                  <busi-unnaomal-deal-sub-table :record="record" />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>

            <template slot="imgSlot" slot-scope="text">
              <div style="font-size: 12px;font-style: italic;">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt="" style="max-width:80px;height:25px;" />
              </div>
            </template>


            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
              <a-button v-else ghost type="primary" icon="download" size="small" @click="downloadFile(text)"
                v-has="'admin:ycDwLoad'">
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </template>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>
    <!-- table区域 end -->

    <!-- <a-modal
      :visible="visible1"
      ok-text="下一步"
      cancel-text="取消"
      @ok="handleOk"
      @cancel="handleCancel"
    >
      <a-form-model-item :label="$t('每箱数量')" props="boxNum" :labelCol="labelCol" :wrapperCol="wrapperCol">
         <a-input placeholder="请输入每箱数量" v-model="boxNum"></a-input>
        </a-form-model-item>
    </a-modal> -->
    <!-- 表单区域 -->
    <busi-unnormal-modal ref="modalForm" @ok="modalFormOk" />
    <base-goods-supply-modal ref="modalForm1" @ok="modalFormOk" />
  </a-card>
</template>

<script>

import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiUnnormalModal from './modules/BusiUnnormalModal'
import BaseGoodsSupplyModal from '.././base/modules/BaseGoodsSupplyModal'
import BusiUnnaomalDealSubTable from './subTables/BusiUnnaomalDealSubTable'
import '@/assets/less/TableExpand.less'
import { getAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import JDictSelectTag from '../../../components/dict/JDictSelectTag.vue'

export default {
  name: 'BusiUnnormalList',
  mixins: [JeecgListMixin],
  components: {
    
      OperateGuidance,
    BusiUnnaomalDealSubTable,
    OperateGuidance,
    BaseGoodsSupplyModal
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '异常登记表列表管理页面',
      imgUrl: '',
      total1: '0',
      total2: '0',
      disableMixinCreated: true,
      imStatus: '未处理',
      visible1: false,
      obj: {},
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 14 },
      },
      // 表头
      columns: [
        // {
        //   title: '#',
        //   key: 'rowIndex',
        //   width: 60,
        //   align: 'center',
        //   customRender: (t, r, index) => parseInt(index) + 1
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          scopedSlots: { customRender: 'action' },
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
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'suplyCode',
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'suplyName',
        },
        // {
        //   title: this.$t('存储类型代码'),
        //   align: 'center',
        //   dataIndex: 'storTypeNo',
        // },
        {
          title: this.$t('存储类型名称'),
          align: 'center',
          dataIndex: 'storTypeName',
        },
        {
          title: this.$t('异常编号'),
          align: 'center',
          dataIndex: 'unnarmalNo',
        },
        // {
        //   title: this.$t('异常类型'),
        //   align: 'center',
        //   dataIndex: 'unnarmalType_dictText',
        // },
        {
          title: '异常原因',
          align: 'center',
          dataIndex: 'unnarmalDesc',
        },
        {
          title: this.$t('上报人'),
          align: 'center',
          dataIndex: 'reportUser_dictText'
        },
        {
          title: this.$t('上报时间'),
          align: 'center',
          dataIndex: 'reprtTime',
        },
        {
          title: '审核人',
          align: 'center',
          dataIndex: 'approUser_dictText'
        },
        {
          title: '最后审核时间',
          align: 'center',
          dataIndex: 'approTime',
        },
        // {
        //   title: this.$t('审批结果'),
        //   align: 'center',
        //   dataIndex: 'act_status',
        // },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status_dictText',
        },
        // {
        //   title: this.$t('处理结果'),
        //   align: 'center',
        //   dataIndex: 'dealResult',
        // },
        {
          title: this.$t('预计处理时长(分)'),
          align: 'center',
          dataIndex: 'planHour',
        },
        {
          title: this.$t('实际处理时长(分)'),
          align: 'center',
          dataIndex: 'sctHour',
        },
        {
          title: this.$t('优先级'),
          align: 'center',
          dataIndex: 'priority_dictText',
        },
        {
          title: this.$t('关联单号'),
          align: 'center',
          dataIndex: 'linkNo',
        },
        {
          title: this.$t('关联类型'),
          align: 'center',
          dataIndex: 'linkType_dictText',
        },
        // {
        //   title: this.$t('关联行项目号'),
        //   align: 'center',
        //   dataIndex: 'linkLineItemNo',
        // },
        // {
        //   title: this.$t('创建人'),
        //   align: "center",
        //   dataIndex: 'createBy_dictText'
        // },
        {
          title: this.$t('创建日期'),
          align: "center",
          dataIndex: 'createTime'
        },
        //   {
        //   title: this.$t('附件ID'),
        //   align: 'center',
        //   dataIndex: 'fileId',
        //   scopedSlots: { customRender: 'fileSlot' },
        // },
        // {
        //   title: this.$t('备注'),
        //   align: 'center',
        //   dataIndex: 'remark',
        // },
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/busi/busiUnnormal/list',
        delete: '/busi/busiUnnormal/delete',
        getStatusTotal: '/busi/busiUnnormal/getStatusTotal',
        deleteBatch: '/busi/busiUnnormal/deleteBatch',
        exportXlsUrl: '/busi/busiUnnormal/exportXls',
        importExcelUrl: '/busi/busiUnnormal/importExcel',
      },
      superFieldList: [],
      statusTotal1: {}
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_UNNORMAL')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiUnnormalList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList();
    getOperateList('wms/busi/BusiUnnormalList').then(res => {
      // console.log(res,'aoaoaoaoao')
      this.imgUrl = res
    })
    this.loadData()
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl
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
    handleCancel() {
      this.visible1 = false
    },
    tabChange(active) {
      this.imStatus = active
      this.loadData()
    },
    loadData(arg) {
      this.statusTotal()
      if (!this.url.list) {
        this.$message.error("请设置url.list属性!")
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1;
      }
      var params = this.getQueryParams();//查询条件
      params.status = this.imStatus
      this.loading = true;
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result;
          if (this.imStatus == '未处理') {
            this.total1 = res.result.total;
          } else if (this.imStatus == '已处理') {
            this.total2 = res.result.total;
          }

          if (res.result.total) {
            this.ipagination.total = res.result.total;
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false;
      })
    },
    initDictConfig() {
    },
    handleEdit: function (record) {
      this.$refs.modalForm.edit(record);
      this.$refs.modalForm.title = "处理异常";
      this.$refs.modalForm.disableSubmit = false;
      this.$refs.modalForm.getFlagInfo = true;
    },
    handleEdit1: function (record) {
      getAction('base/baseGoodsSupply/list', {
        goodsNo: record.goodsNo,
        goodsName: record.goodsName,
        supplyNo: record.suplyCode
      }).then((res) => {
        if (res.success) {
          // console.log(res,'我是record')
          this.obj = res.result.records[0]
          //  console.log(this.obj,record,'我是拿到的对象')
          if (record.unnarmalDesc == '每箱数量不符') {
            this.$refs.modalForm1.edit1(this.obj, record);
            this.$refs.modalForm1.title = "确定每箱数量";
            this.$refs.modalForm1.disableSubmit = false;
            this.$refs.modalForm1.flag = true
            this.$refs.modalForm1.title1 = '下一步'
          }
        }
      })

    },
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      let fieldList = [];
      fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'suplyCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storTypeNo', text: '存储类型代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storTypeName', text: '存储类型名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'unnarmalNo', text: '异常编号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'unnarmalType', text: '异常类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'unnarmalDesc', text: '异常描述', dictCode: '' })
      fieldList.push({ type: 'string', value: 'reportUser', text: '上报人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'reprtTime', text: '上报时间' })
      fieldList.push({ type: 'string', value: 'approUser', text: '审核人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'approTime', text: '最后审核时间' })
      fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'dealResult', text: '处理结果', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'planHour', text: '预计处理时长(分)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'sctHour', text: '实际处理时长(分）', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      fieldList.push({ type: 'string', value: 'priority', text: '优先级', dictCode: '' })
      fieldList.push({ type: 'string', value: 'fileId', text: '附件ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkLineItemNo', text: '关联行项目号', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>

<style lang="less" scoped>
@import '~@assets/less/common.less';
</style>