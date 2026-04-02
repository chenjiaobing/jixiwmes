<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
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
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('库位编码')">
                <a-input :placeholder="$t('请输入库位编码')" v-model="queryParam.storageCode"></a-input>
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
              <a-form-item :label="$t('存储类型编码')">
                <a-input :placeholder="$t('请输入存储类型编码')" v-model="queryParam.storTypeNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('存储类型名称')">
                <a-input :placeholder="$t('请输入存储类型名称')" v-model="queryParam.storTypeName"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{$t('重置')}}</a-button>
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
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button> -->
      <a-button type="primary" icon="download"
      v-has="'admin:tzExp'"
       @click="handleExportSetXls('调账记录')">{{$t('导出')}}</a-button>
      <!-- <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import" v-has="'admin:tzImp'">{{$t('导入')}}</a-button>
      </a-upload> -->
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:tzClear'">{{$t('清空')}}</a>
      </div>

      <e-table headingCode="BusiStockTrimLogList"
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
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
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
            v-has="'admin:tzDwLoad'">
            {{$t('下载')}}
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->

          <!-- <a-divider type="vertical" /> -->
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
          <a @click="handleDetail(record)">{{$t('详情')}}</a>
            <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm> -->
        </span>

      </e-table>
    </div>

    <busi-stock-trim-log-modal ref="modalForm" @ok="modalFormOk"></busi-stock-trim-log-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BusiStockTrimLogModal from './modules/BusiStockTrimLogModal'

  export default {
    name: 'BusiStockTrimLogList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      
      OperateGuidance,
    },
    data () {
      return {
        description: '调账记录管理页面',
        // 表头
        columns: [
          {
            title: this.$t('操作'),
            dataIndex: 'action',
            align:"center",
            fixed:'left',
            scopedSlots: { customRender: 'action' }
          },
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
            title: this.$t('物料件号'),
            align:"center",
            dataIndex: 'goodsNo'
          },
          {
            title: this.$t('物料名称'),
            align:"center",
            dataIndex: 'goodsName'
          },
          // {
          //   title: this.$t('是否虚拟件'),
          //   align:"center",
          //   dataIndex: 'isXuni_dictText'
          // },
          {
            title: this.$t('库位编码'),
            align:"center",
            dataIndex: 'storageCode'
          },
          {
            title: this.$t('库存数量'),
            align:"center",
            dataIndex: 'stockNum'
          },
          // {
          //   title: this.$t('可用数量'),
          //   align:"center",
          //   dataIndex: 'useableNum'
          // },
          // {
          //   title: this.$t('冻结状态'),
          //   align:"center",
          //   dataIndex: 'freezeStatus_dictText'
          // },
          // {
          //   title: this.$t('可用类型'),
          //   align:"center",
          //   dataIndex: 'useType_dictText'
          // },
          {
            title: this.$t('生产批次'),
            align:"center",
            dataIndex: 'produceBatchNo'
          },
          // {
          //   title: this.$t('单位'),
          //   align:"center",
          //   dataIndex: 'unit'
          // },
          {
            title: this.$t('库存类型'),
            align:"center",
            dataIndex: 'storageType_dictText'
          },
          {
            title: this.$t('载具码'),
            align:"center",
            dataIndex: 'stackNo'
          },
          {
            title: this.$t('调账时间'),
            align:"center",
            dataIndex: 'trimTime'
          },
          {
            title: this.$t('调账人'),
            align:"center",
            dataIndex: 'trimUser'
          },
          {
            title: this.$t('生产日期'),
            align:"center",
            dataIndex: 'imBatchNo'
          },
          // {
          //   title: this.$t('存储类型代码'),
          //   align:"center",
          //   dataIndex: 'storTypeNo'
          // },
          {
            title: this.$t('存储类型名称'),
            align:"center",
            dataIndex: 'storTypeName'
          },
          // {
          //   title: this.$t('收货单号'),
          //   align:"center",
          //   dataIndex: 'imNo'
          // },
          {
            title: this.$t('调账数量'),
            align:"center",
            dataIndex: 'trimStockNum'
          },
          // {
          //   title:this.$t('创建人'),
          //   align:"center",
          //   dataIndex: 'createBy'
          // },
          // {
          //   title:this.$t('创建日期'),
          //   align:"center",
          //   dataIndex: 'createTime'
          // }
        ],
        url: {
          list: "/busi/busiStockTrimLog/list",
          delete: "/busi/busiStockTrimLog/delete",
          deleteBatch: "/busi/busiStockTrimLog/deleteBatch",
          exportXlsUrl: "/busi/busiStockTrimLog/exportXls",
          importExcelUrl: "busi/busiStockTrimLog/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_STOCK_TRIM_LOG')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiStockTrimLogList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList();
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      },
    },
    methods: {
      initDictConfig(){
      },
      getSuperFieldList(){
        let fieldList=[];
        fieldList.push({type:'string',value:'goodsNo',text:'物料件号',dictCode:''})
        fieldList.push({type:'string',value:'goodsName',text:'物料名称',dictCode:''})
        fieldList.push({type:'int',value:'isXuni',text:'是否虚拟件',dictCode:''})
        fieldList.push({type:'string',value:'storageCode',text:'库位编码',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'stockNum',text:'库存数量',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'useableNum',text:'可用数量',dictCode:''})
        fieldList.push({type:'string',value:'freezeStatus',text:'冻结状态',dictCode:''})
        fieldList.push({type:'string',value:'useType',text:'可用类型',dictCode:''})
        fieldList.push({type:'string',value:'produceBatchNo',text:'生产批次',dictCode:''})
        fieldList.push({type:'string',value:'unit',text:'单位',dictCode:''})
        fieldList.push({type:'string',value:'storageType',text:'库存类型',dictCode:''})
        fieldList.push({type:'string',value:'stackNo',text:'载具码',dictCode:''})
        fieldList.push({type:'datetime',value:'trimTime',text:'调账时间'})
        fieldList.push({type:'string',value:'trimUser',text:'调账人',dictCode:''})
        fieldList.push({type:'string',value:'imBatchNo',text:'收货批次',dictCode:''})
        fieldList.push({type:'string',value:'suplyCode',text:'供应商代码',dictCode:''})
        fieldList.push({type:'string',value:'suplyName',text:'供应商名称',dictCode:''})
        fieldList.push({type:'string',value:'storTypeNo',text:'存储类型代码',dictCode:''})
        fieldList.push({type:'string',value:'storTypeName',text:'存储类型名称',dictCode:''})
        fieldList.push({type:'string',value:'imNo',text:'收货单号',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'trimStockNum',text:'调账数量',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>