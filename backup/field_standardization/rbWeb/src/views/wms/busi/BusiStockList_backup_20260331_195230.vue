<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('载具码')">
              <a-input :placeholder="$t('请输入载具码')" v-model="queryParam.stackNo"></a-input>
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
              <a-form-item :label="$t('供应商代码')">
                <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.suplyCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.suplyName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('库位编码')">
                <a-input :placeholder="$t('请输入库位编码')" v-model="queryParam.storageCode"></a-input>
              </a-form-item>
            </a-col>
            <!--            <a-col :xl="6" :lg="7" :md="8" :sm="24">-->
            <!--              <a-form-item :label="$t('物料条码')">-->
            <!--                <a-input :placeholder="$t('请输入物料条码')" v-model="queryParam.barCode"></a-input>-->
            <!--              </a-form-item>-->
            <!--            </a-col>-->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('存储名称')">
                <j-popup v-model="queryParam.storTypeNo" field="stor_type_no" org-fields="stor_type_no,stor_type_name"
                  dest-fields="stor_type_no,stor_type_name" code="get_conf_stor_type" :multi="false"
                  :placeholder="$t('请选择')" />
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
      <a-button @click="handleAdd" v-has="'admin:kcxxInit'" type="primary" icon="plus">{{ $t('库存初始化') }}</a-button>
      <a-button type="primary" icon="download" v-has="'admin:kcxxExp'" @click="handleExportSetXls('库存表')">{{
        $t('导出')
      }}</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import" v-has="'admin:kcxxImpQcKc'">{{ $t('导入期初库存') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>-->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:kcxxClear'">{{ $t('清空') }}</a>
      </div>

      <e-table headingCode="BusiStockList" ref="table" size="middle" bordered rowKey="id" :columns="columns"
        :dataSource="dataSource" :pagination="ipagination" :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" class="j-table-force-nowrap"
        @setChange="handleSetChange" @change="handleTableChange">
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无图片') }}</span>
          <img v-else :src="getImgView(text)" height="25px" alt
            style="max-width: 80px; font-size: 12px; font-style: italic" />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)"
            v-has="'admin:kcxxDwLoad'">{{ $t('下载') }}</a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <!-- <a @click="handleEdit(record)">调账</a>
          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{ $t('删除') }}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown> -->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <!-- <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm> -->
        </span>
      </e-table>
    </div>

    <busi-stock-modal ref="modalForm" @ok="modalFormOk"></busi-stock-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiStockModal from './modules/BusiStockModal'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BusiStockList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiStockModal,
    OperateGuidance,
  },
  data() {
    return {
      description: '库存表管理页面',
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      imgUrl: '',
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
        // {
        //   title: this.$t('物料条码'),
        //   align: 'center',
        //   dataIndex: 'barCode',
        // },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName',
        },
        {
          title: this.$t('存储类型'),
          align: 'center',
          dataIndex: 'storTypeNo',
        },
        {
          title: this.$t('存储名称'),
          align: 'center',
          dataIndex: 'storTypeName',
        },
        // {
        //   title: this.$t('是否虚拟件'),
        //   align: 'center',
        //   dataIndex: 'isXuni_dictText',
        // },
        {
          title: this.$t('库存类型'),
          align: 'center',
          dataIndex: 'storageType',
        },
        {
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'storageCode',
        },
        {
          title: this.$t('库存数量'),
          align: 'center',
          dataIndex: 'stockNum',
        },
        // {
        //   title: this.$t('可用数量'),
        //   align: 'center',
        //   dataIndex: 'useableNum',
        // },
        // {
        //   title: this.$t('单位'),
        //   align: 'center',
        //   dataIndex: 'unit',
        // },
        // {
        //   title:'冻结状态',
        //   align:"center",
        //   dataIndex: 'freezeStatus'
        // },
        {
          title: '可用类型',
          align: "center",
          dataIndex: 'useType_dictText'
        },
        {
          title: this.$t('生产批次'),
          align: 'center',
          dataIndex: 'produceBatchNo',
        },
        {
          // title: this.$t('载具码'),
          title: '载具码',
          align: 'center',
          dataIndex: 'stackNo',
        },

        {
          title: this.$t('关联业务单号'),
          align: 'center',
          dataIndex: 'imNo',
        },
        {
          title: this.$t('操作时间'),
          align: 'center',
          dataIndex: 'createTime',
        },
        // {
        //   title:this.$t('源订单号'),
        //   align:"center",
        //   dataIndex: 'omsOrderid'
        // },
        // {
        //   title:this.$t('仓储单号'),
        //   align:"center",
        //   dataIndex: 'warehouseCode'
        // },
      ],
      url: {
        list: '/busi/busiStock/list',
        delete: '/busi/busiStock/delete',
        deleteBatch: '/busi/busiStock/deleteBatch',
        exportXlsUrl: '/busi/busiStock/exportXls',
        importExcelUrl: 'busi/busiStock/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
    }
  },
  created() {
    this.loadData()
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiStockList').then((res) => {
      this.imgUrl = res
    })
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('INVENTORY_STOCK')
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  methods: {
    initDictConfig() { },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isXuni', text: '是否虚拟件', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageType', text: '库存类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageCode', text: '库位编码', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'stockNum', text: '库存数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'useableNum', text: '可用数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'unit', text: '单位', dictCode: '' })
      // fieldList.push({type:'string',value:'freezeStatus',text:'冻结状态',dictCode:''})
      fieldList.push({ type: 'string', value: 'useType', text: '可用类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stackNo', text: '载具码', dictCode: '' })
      this.superFieldList = fieldList
    },
    handleDetail: function (record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t('详情')
      this.$refs.modalForm.disableSubmit = true
      this.$refs.modalForm.status = 2
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>