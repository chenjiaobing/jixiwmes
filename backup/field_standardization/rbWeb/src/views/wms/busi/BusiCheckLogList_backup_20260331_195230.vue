<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('检验单号')">
              <a-input v-model="queryParam.checkNo" :placeholder="$t('请输入检验单号')" />
            </a-form-item>
          </a-col>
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
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('检验类型')">
                <a-input v-model="queryParam.checkType" :placeholder="$t('请输入检验类型')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('关联单号')">
                <a-input v-model="queryParam.linkNo" :placeholder="$t('请输入关联单号')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('状态')">
                <a-input v-model="queryParam.status" :placeholder="$t('请输入状态')" />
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
      <a-button type="primary" v-has="'admin:jianyanExp'" icon="download" @click="handleExportXls('检验记录表')">{{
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
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete"/>
            <span>{{$t('删除')}}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>批量操作</span>
          <a-icon type="down"/>
        </a-button>
      </a-dropdown>-->
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px">
        <template slot="message">
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600; padding: 0 4px">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:jianyanClear'">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <e-table
        headingCode="BusiCheckLogList"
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
        :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
        @expand="handleExpand"
        @change="handleTableChange"
      >
        <!-- 内嵌table区域 begin -->
        <template slot="expandedRowRender" slot-scope="record">
          <a-tabs tabPosition="top" class="infoTabsTable">
            <a-tab-pane :tab="$t('检验明细')" key="busiCheckInfo" forceRender>
              <busi-check-info-sub-table :record="record" />
            </a-tab-pane>
          </a-tabs>
        </template>
        <!-- 内嵌table区域 end -->

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>

        <template slot="imgSlot" slot-scope="text">
          <div style="font-size: 12px; font-style: italic">
            <span v-if="!text">{{ $t('无图片') }}</span>
            <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
          </div>
        </template>

        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button
            v-else
            ghost
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
            v-has="'admin:jianyanDwLoad'"
          >
            <span>{{ $t('下载') }}</span>
          </a-button>
        </template>

        <template slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)" v-has="'admin:jianyanUlAtta'">上传检验附件</a>
          <a-divider type="vertical" v-has="'admin:jianyanUlAtta'" />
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
          </a-dropdown>-->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm>-->
        </template>
      </e-table>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <busi-check-log-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiCheckLogModal from './modules/BusiCheckLogModal'
import BusiCheckInfoSubTable from './subTables/BusiCheckInfoSubTable'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'BusiCheckLogList',
  mixins: [JeecgListMixin],
  components: {
    
      OperateGuidance,
    BusiCheckInfoSubTable,
    OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '检验记录表列表管理页面',
      imgUrl: '',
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
          title: this.$t('检验单号'),
          align: 'center',
          dataIndex: 'checkNo',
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
        // {
        //   title: this.$t('检验结果'),
        //   align: 'center',
        //   dataIndex: 'checkResult'
        // },
        {
          title: this.$t('检验类型'),
          align: 'center',
          dataIndex: 'checkType_dictText',
        },
        {
          title: this.$t('检验数量'),
          align: 'center',
          dataIndex: 'checkNum',
        },
        {
          title: this.$t('不良数量'),
          align: 'center',
          dataIndex: 'ngNum',
        },
        {
          title: this.$t('收货数量'),
          align: 'center',
          dataIndex: 'allNum',
        },
        {
          title: this.$t('良品数量'),
          align: 'center',
          dataIndex: 'imNum',
        },
        // {
        //   title: this.$t('退货数量'),
        //   align: 'center',
        //   dataIndex: 'backNum',
        // },
        {
          title: this.$t('确认人'),
          align: 'center',
          dataIndex: 'confirmUser',
        },
        {
          title: this.$t('确认时间'),
          align: 'center',
          dataIndex: 'confirmTime',
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status',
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
        {
          title: this.$t('关联行项目号'),
          align: 'center',
          dataIndex: 'linkLineItemNo',
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          dataIndex: 'createBy_dictText',
        },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime',
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' },
        },
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/busi/busiCheckLog/list',
        delete: '/busi/busiCheckLog/delete',
        deleteBatch: '/busi/busiCheckLog/deleteBatch',
        exportXlsUrl: '/busi/busiCheckLog/exportXls',
        importExcelUrl: '/busi/busiCheckLog/importExcel',
      },
      superFieldList: [],
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_CHECK_LOG')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiCheckLogList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiCheckLogList').then((res) => {
      // console.log(res,'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl
    },
  },
  methods: {
    initDictConfig() {},
    handleEdit: function (record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = '上传检验附件'
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.getFlagInfo = true
    },
    handleAdd: function () {
      this.$refs.modalForm.add()
      this.$refs.modalForm.title = '新增'
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.getFlagInfo = false
    },

    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'checkNo', text: '检验单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'checkResult', text: '检验结果', dictCode: '' })
      fieldList.push({ type: 'string', value: 'checkType', text: '检验类型', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'checkNum', text: '检验数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'ngNum', text: '不良数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'allNum', text: '总数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'imNum', text: '收货数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'backNum', text: '退货数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'confirmUser', text: '确认人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'confirmTime', text: '确认时间' })
      fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'imBatchNo', text: '生产日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'priority', text: '优先级', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkLineItemNo', text: '关联行项目号', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style lang="less" scoped>
@import '~@assets/less/common.less';
</style>