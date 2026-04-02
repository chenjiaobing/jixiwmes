<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <!-- <OperateGuidance :wfUrl="imgUrl"></OperateGuidance> -->
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('入库单号')">
              <a-input v-model="queryParam.query12" :placeholder="$t('请输入检验单号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input v-model="queryParam.query14" :placeholder="$t('请输入物料件号')" />
            </a-form-item>
          </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料名称')">
                <a-input v-model="queryParam.query04" :placeholder="$t('请输入物料名称')" />
              </a-form-item>
            </a-col>
            <!-- <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('检验类型')">
                <a-input v-model="queryParam.checkType" :placeholder="$t('请输入检验类型')" />
              </a-form-item>
            </a-col>
          </template> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{$t('查询')}}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{$t('重置')}}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <!-- <div class="table-operator"> -->

      <!-- <a-button type="primary"
       v-has="'admin:jianyanExp'"
      icon="download" @click="handleExportXls('理货')">{{$t('导出')}}</a-button> -->
      <!-- <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      > -->
        <!-- <a-button type="primary" icon="import">{{$t('导入')}}</a-button> -->
      <!-- </a-upload> -->
      <!-- 高级查询区域 -->
      <!-- <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query> -->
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
    <!-- </div> -->
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px;">
        <template slot="message">
          <span>{{$t('已选择')}}</span>
          <a style="font-weight: 600;padding: 0 4px;">{{ selectedRowKeys.length }}</a>
          <span>{{$t('项')}}</span>
          <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:jianyanClear'">{{$t('清空')}}</a>
        </template>
      </a-alert>

      <a-table headingCode=""
        ref="table"
        size="middle"
        bordered
        class="j-table-force-nowrap"
        :loading="loading"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
      >

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>

        <template slot="imgSlot" slot-scope="text">
          <div style="font-size: 12px;font-style: italic;">
            <span v-if="!text">{{$t('无图片')}}</span>
            <img v-else :src="getImgView(text)" alt style="max-width:80px;height:25px;" />
          </div>
        </template>

        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
          <a-button
            v-else
            ghost
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
            v-has="'admin:jianyanDwLoad'"
          >
            <span>{{$t('下载')}}</span>
          </a-button>
        </template>

        <template slot="action" slot-scope="text, record">
          <a @click="handleTally(record)" v-has="'admin:jianyanUlAtta'">{{$t('理货')}}</a>
          <!-- <a-divider type="vertical" v-has="'admin:jianyanUlAtta'"/> -->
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
          <!-- <a @click="handleDetail(record)">{{$t('详情')}}</a> -->
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm>-->
        </template>
      </a-table>
    </div>
    <!-- table区域 end -->

    <j-modal
      :title="$t('理货详情')"
      width="800px"
      :visible="showModal"
      class="acceptModal"
      :confirmLoading="confirmLoading"
      switchFullscreen
      @ok="accept"
      @cancel="handleCancel"
    >
      <a-spin :spinning="confirmLoading">
        <a-form :form="form">
          <a-form-item  :label="$t('理货维度')" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['query09']" :disabled="true" />
          </a-form-item>
          <a-form-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['query04']" :disabled="true"></a-input>
          </a-form-item>
          <a-form-item :label="$t('物料编码')" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['query14']" :disabled="true"></a-input>
          </a-form-item>
          <a-form-item :label="$t('批次')" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['query02']" :disabled="true"></a-input>
          </a-form-item>
          <a-form-item :label="$t('生产日期')" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['query05']" :disabled="true"></a-input>
          </a-form-item>
          <a-form-item :label="$t('计划数量')" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['query13']" :disabled="true"></a-input>
          </a-form-item>
          <a-form-item :label="$t('未完成数量')" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['query21']" :disabled="true"></a-input>
          </a-form-item>
          <a-form-item :label="$t('理货数量')" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['query16',validatorRules.query16]"></a-input>
          </a-form-item>
          <a-form-item :label="$t('托码')" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['query17',validatorRules.query17]"></a-input>
          </a-form-item>
        </a-form>
      </a-spin>
    </j-modal>

  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import pick from 'lodash.pick'

export default {
  name: 'BusiTally',
  mixins: [JeecgListMixin],
  components: {

  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      isAddPoint:false,
      description: '理货页面',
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
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          width: 70,
          fixed: "left",
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('入库单号'),
          align: 'center',
          dataIndex: 'query12'
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'query04'
        },
        {
          title: this.$t('物料编码'),
          align: 'center',
          dataIndex: 'query14'
        },
        {
          title: this.$t('计划数量'),
          align: 'center',
          dataIndex: 'query13'
        },
        {
          title: this.$t('箱数'),
          align: 'center',
          dataIndex: 'query07'
        },
        {
          title: this.$t('托数'),
          align: 'center',
          dataIndex: 'query08'
        },
        {
          title: this.$t('理货维度'),
          align: 'center',
          dataIndex: 'query09'
        },
        {
          title: this.$t('生产日期'),
          align: 'center',
          dataIndex: 'query05'
        },

      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
    expandedRowKeys: [],
    url: {
    list: '/base/pdaGapi/getList',
    delete: '/busi/busiCheckLog/delete',
    deleteBatch: '/busi/busiCheckLog/deleteBatch',
    exportXlsUrl: '/busi/busiCheckLog/exportXls',
    importExcelUrl: '/busi/busiCheckLog/importExcel'
    },
    superFieldList: [],
    params: {
        pageNo: 1,
        pageSize: 3
    },
    labelCol: {
    xs: { span: 24 },
    sm: { span: 5 }
    },
    wrapperCol: {
    xs: { span: 24 },
    sm: { span: 16 }
    },
    validatorRules: {
        query16: {
            rules: [{ required: true, message: this.$t('请输入') }]
        },
        query17: {
            rules: [{ required: true, message: this.$t('请输入') }]
        }
    },
     allNum: 0,
     showModal: false,
     confirmLoading: false,
     form: this.$form.createForm(this),
     model: {}
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_TALLY')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiTally.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    // this.getSuperFieldList()
    // getOperateList('wms/busi/BusiCheckLogList').then(res => {
    //   // console.log(res,'aoaoaoaoao')
    //   this.imgUrl = res
    // })
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl
    }
  },
  methods: {
    // loadData() {
    //     let data = {
    //         listType: 'lihuo',
    //         query02: this.value1,
    //         query03: this.value2,
    //         ...this.params
    //     }
    //     // if(e == 1){ this.data = [] }
    //     getAction(this.url.list,data).then(res => {
    //         if(res.success) {
    //             this.dataSource = res.result.records
    //         }
    //     })
    // },
    loadData(arg) {
      if(!this.url.list){
        this.$message.error("请设置url.list属性!")
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1;
      }
      var params = {...this.getQueryParams(),listType: 'lhxq'};//查询条件
      this.loading = true;
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result;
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
    handleTally(record) {
       this.showModal = true
       this.model = Object.assign({}, record)
       this.$nextTick(() => {
        this.form.setFieldsValue(
          pick(
            this.model,
            'query09',
            'query04',
            'query14',
            'query02',
            'query05',
            'query13',
            'query21'
          )
        )
      })
      console.log(this.model,387)
    },
    accept() {

    },
    handleCancel() {
        this.showModal = false
    },
    initDictConfig() {},
    handleEdit: function(record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = "上传检验附件";
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.getFlagInfo = true
    },
    handleAdd: function() {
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
    }
  }
}
</script>
<style lang="less" scoped>
@import '~@assets/less/common.less';
</style>