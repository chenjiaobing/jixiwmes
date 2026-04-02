<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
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
            <a-form-item :label="$t('仓库代码')">
              <a-input :placeholder="$t('请输入仓库代码')" v-model="queryParam.whNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓位编码')">
              <a-input :placeholder="$t('请输入仓位编码')" v-model="queryParam.goodsbinno"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
<!--          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('存储类型')">
              <a-input :placeholder="$t('请输入存储类型')" v-model="queryParam.stortypeno"></a-input>
            </a-form-item>
          </a-col>-->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.goodsno"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="9" :lg="14" :md="12" :sm="24">
            <a-form-item :label="$t('创建时间')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class="query-group-cust"
                dateFormat="YYYY-MM-DD"
                v-model="queryParam.createTime_begin"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class="query-group-cust"
                dateFormat="YYYY-MM-DD"
                v-model="queryParam.createTime_end"
              ></j-date>
            </a-form-item>
          </a-col>

            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('载具码')">
                <a-input :placeholder="$t('请输入载具码')" v-model="queryParam.stackno"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料名称')">
                <a-input :placeholder="$t('请输入物料名称')" v-model="queryParam.goodsname"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="3" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('创建人')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.createBy"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('批次')">
                <a-input :placeholder="$t('请输入批次')" v-model="queryParam.batch"></a-input>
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
      <a-button type="primary" @click="generateMingTask()">{{ $t('生成盘点任务') }}</a-button>
      <a-button type="primary" @click="generateDongAnTask('dongtaianpan')">生成动态暗盘任务</a-button>
      <a-button type="primary" @click="generateJingMingTask('jingtaimingpan')" >生成静态明盘任务</a-button>
      <a-button type="primary" @click="generateJingAnTask('jingtaianpan')">生成静态暗盘任务</a-button>

      <a-button type="primary" icon="download" v-has="'admin:zhpdExp'" @click="handleExportSetXls('综合盘点')">{{
        $t('导出')
      }}</a-button>

      <a-button type="primary" icon="download" v-has="'admin:zhpdExp'" @click="handleExportXls('综合盘点')">{{
        $t('导入模板')
      }}</a-button>
<a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
  <a-button type="primary" icon="import">EXCEL导入生成盘点任务</a-button>
  </a-upload>

      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:zhpdClear'">{{ $t('清空') }}</a>
      </div>

      <a-tabs @change="tabChange" defaultActiveKey="未完成">
        <a-tab-pane :tab="$t('未完成') + '(' + statusTotal1.wwc + ')'" key="未完成">
          <e-table headingCode="BusiPandianCmpreList"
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
                v-has="'admin:zhpdDwLoad'"
                >{{ $t('下载') }}</a-button
              >
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <a-divider type="vertical" />
              <a @click="handlePrint('盘点详情',record)">{{ $t('打印') }}</a>
              <a-divider type="vertical" v-has="'admin:zhpdCp'" />
              <a-popconfirm :title="$t('确定取消盘点任务吗?')" @confirm="handleDelete(record.id)">
                <a v-has="'admin:zhpdCp'">{{ $t('取消盘点任务') }}</a>
              </a-popconfirm>
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已完成') + '(' + statusTotal1.ywc + ')'" key="已完成">
          <e-table headingCode="BusiPandianCmpreList"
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
                v-has="'admin:zhpdDwLoad'"
                >{{ $t('下载') }}</a-button
              >
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已取消') + '(' + statusTotal1.yqx + ')'" key="已取消">
          <e-table headingCode="BusiPandianCmpreList"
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
                v-has="'admin:zhpdDwLoad'"
                >{{ $t('下载') }}</a-button
              >
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </span>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>

    <busi-pandian-cmpre-modal ref="modalForm" @ok="modalFormOk"></busi-pandian-cmpre-modal>
    <printPD ref="pddy" @ok="modalFormOk"></printPD>
    <busi-pandian-kc-modal ref="modalForm1" @close="close()" @ok="modalFormOk"></busi-pandian-kc-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiPandianCmpreModal from './modules/BusiPandianCmpreModal'
import printPD from './modules/printPD'
import BusiPandianKcModal from './modules/BusiPandianKcModal'
import { getAction, postAction, getOperateList,downFile } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'BusiPandianCmpreList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiPandianCmpreModal,
    
      OperateGuidance,
    OperateGuidance,
    printPD,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '综合盘点管理页面',
      imgUrl: '',
      total1: '0',
      total2: '0',
      total3: '0',
      disableMixinCreated: true,
      // 表头
      columns: [
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          scopedSlots: { customRender: 'action' },
        },
        {
          title: this.$t('任务单号'),
          align: 'center',
          dataIndex: 'taskNo',
        },
        {
          title: this.$t('存储类型编码'),
          align: 'center',
          dataIndex: 'stortypeno_dictText',
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'goodsno',
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsname',
        },
        // {
        //   title: this.$t('仓位编码'),
        //   align: 'center',
        //   dataIndex: 'goodsbinno',
        // },
        {
          title: this.$t('批次'),
          align: 'center',
          dataIndex: 'batch',
        },
        {
          title: this.$t('库存数量'),
          align: 'center',
          dataIndex: 'stocknum',
        },
        {
          title: this.$t('库存类型'),
          align: 'center',
          dataIndex: 'useType',
        },
        // {
        //   title: this.$t('物料单位'),
        //   align: 'center',
        //   dataIndex: 'unit',
        // },
        {
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'storagecode',
        },
        {
          title: this.$t('载具码'),
          align: 'center',
          dataIndex: 'stackno',
        },
        {
          title: this.$t('盘点负责人'),
          align: 'center',
          dataIndex: 'chkUser_dictText',
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status',
        },
        // {
        //   title: this.$t('创建人'),
        //   align: 'center',
        //   dataIndex: 'createBy_dictText',
        // },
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
      ],
      expandedRowKeys: [],
      url: {
        list: '/busi/busiPandianCmpre/list',
        delete: '/busi/busiPandianCmpre/delete',
        getStatusTotal: '/busi/busiPandianCmpre/getStatusTotal',
        deleteBatch: '/busi/busiPandianCmpre/deleteBatch',
        exportXlsUrl: '/base/webPapi/exportXls',
        importExcelUrl: 'base/webPapi/importExcel',
        exportPrintXls: 'busi/busiPandianCmpre/exportPrintXls',
        getPrintInfoUrl: 'busi/busiPandianCmpre/getPrintInfo',
      },
      dictOptions: {},
      superFieldList: [],
      imStatus: '未完成',
      statusTotal1: {},
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_PANDIAN_CMPRE')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiPandianCmpreList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    // 查询数据
    this.loadData()
    // 高级查询
    this.getSuperFieldList()
    // 操作指引
    getOperateList('wms/busi/BusiPandianCmpreList').then((res) => {
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  methods: {
    handlePrint: function (fileName,record) {
      if(!fileName || typeof fileName != "string"){
        fileName = "导出文件"
      }
      downFile(this.url.exportPrintXls,{taskNo:record.taskNo}).then((data)=>{
        if (!data) {
          this.$message.warning(this.$t('文件下载失败'))
          return
        }
        if (typeof window.navigator.msSaveBlob !== 'undefined') {
          window.navigator.msSaveBlob(new Blob([data],{type: 'application/vnd.ms-excel'}), fileName+'.xls')
        }else{
          let url = window.URL.createObjectURL(new Blob([data],{type: 'application/vnd.ms-excel'}))
          let link = document.createElement('a')
          link.style.display = 'none'
          link.href = url
          link.setAttribute('download', fileName+'.xls')
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link); //下载完成移除元素
          window.URL.revokeObjectURL(url); //释放掉blob对象
        }
      })
    },
    statusTotal() {
      getAction(this.url.getStatusTotal).then((res) => {
        if (res.success) {
          this.statusTotal1 = res.result
        }
      })
    },
    close() {
      this.loadData()
    },
    tabChange(active) {
      this.imStatus = active
      this.loadData()
    },
    loadData(arg) {
      this.statusTotal()
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      params.status = this.imStatus
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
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
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    initDictConfig() {},
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'stortypeno', text: '存储类型编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stortypename', text: '存储类型名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsno', text: ' 物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsname', text: ' 物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsbinno', text: '仓位编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'batch', text: '批次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stocknum', text: '库存数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'useType', text: '特殊库存', dictCode: '' })
      fieldList.push({ type: 'string', value: 'unit', text: '单位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storagecode', text: '库位编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stackno', text: '载具码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isDel', text: '是否删除', dictCode: '' })
      this.superFieldList = fieldList
    },
    generateMingTask() {
      this.$refs.modalForm1.list()
      this.$refs.modalForm1.title = '库存表'
      this.$refs.modalForm1.disableSubmit = false
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>