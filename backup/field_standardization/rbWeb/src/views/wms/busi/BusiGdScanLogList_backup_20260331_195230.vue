<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="外部UUID">
              <a-input placeholder="请输入外部UUID" v-model="queryParam.docnr"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="扫描点">
              <a-input placeholder="请输入扫描点" v-model="queryParam.dtype"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="订单号">
                <a-input placeholder="请输入订单号" v-model="queryParam.aufnr"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="工厂">
                <a-input placeholder="请输入工厂" v-model="queryParam.werks"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="发出库位">
                <a-input placeholder="请输入发出库位" v-model="queryParam.lgofr"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料编码">
                <a-input placeholder="请输入物料件号" v-model="queryParam.matnr"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="记账日期">
                <a-input placeholder="请输入记账日期" v-model="queryParam.budat"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="批次号">
                <a-input placeholder="请输入批次号" v-model="queryParam.zzpbatch"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="生产日期">
                <a-input placeholder="请输入生产日期" v-model="queryParam.hgzrq"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{$t('重置')}}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' )}}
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
       <a-button type="primary" icon="download" @click="handleExportXls('busi_gd_scan_log')">{{$t('导出')}}</a-button>

      <!-- </a-upload> -->
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>

      <e-table headingCode="BusiGdScanLogList"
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
        @change="handleTableChange">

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
            @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{$t('编辑')}}</a>

          <a-divider type="vertical" />
          <a-dropdown>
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
          </a-dropdown>
        </span>

      </e-table>
    </div>

    <busi-gd-scan-log-modal ref="modalForm" @ok="modalFormOk"></busi-gd-scan-log-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BusiGdScanLogModal from './modules/BusiGdScanLogModal'

  export default {
    name: 'BusiGdScanLogList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      
      OperateGuidance,
    },
    data () {
      return {
        description: 'busi_gd_scan_log管理页面',
        // 表头
        columns: [
          {
            title: '#',
            dataIndex: '',
            key:'rowIndex',
            width:60,
            align:"center",
            customRender:function (t,r,index) {
              return parseInt(index)+1;
            }
          },
          {
            title:'外部UUID',
            align:"center",
            dataIndex: 'docnr'
          },
          {
            title:'扫描点',
            align:"center",
            dataIndex: 'dtype'
          },
          {
            title:'订单号',
            align:"center",
            dataIndex: 'aufnr'
          },
          {
            title:'工厂',
            align:"center",
            dataIndex: 'werks'
          },
          {
            title:'发出库位',
            align:"center",
            dataIndex: 'lgofr'
          },
          {
            title:'接收库位',
            align:"center",
            dataIndex: 'lgoto'
          },
          {
            title:'物料编码',
            align:"center",
            dataIndex: 'matnr'
          },
          {
            title:'数量',
            align:"center",
            dataIndex: 'menge'
          },
          {
            title:'记账日期',
            align:"center",
            dataIndex: 'budat'
          },
          {
            title:'序列号',
            align:"center",
            dataIndex: 'sernr'
          },
          {
            title:'发动机型号',
            align:"center",
            dataIndex: 'zzfdjxh'
          },
          {
            title:'发动机编号',
            align:"center",
            dataIndex: 'zzfdjbh'
          },
          {
            title:'批次号',
            align:"center",
            dataIndex: 'zzpbatch'
          },
          {
            title:'生产日期',
            align:"center",
            dataIndex: 'hgzrq'
          },
          {
            title:'特殊需求',
            align:"center",
            dataIndex: 'ztsxq'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            fixed:"right",

            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/busi/busiGdScanLog/list",
          delete: "/busi/busiGdScanLog/delete",
          deleteBatch: "/busi/busiGdScanLog/deleteBatch",
          exportXlsUrl: "/busi/busiGdScanLog/exportXls",
          importExcelUrl: "busi/busiGdScanLog/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_GD_SCAN_LOG')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiGdScanLogList.vue').then((res) => {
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
        fieldList.push({type:'string',value:'docnr',text:'外部UUID',dictCode:''})
        fieldList.push({type:'string',value:'dtype',text:'扫描点',dictCode:''})
        fieldList.push({type:'string',value:'aufnr',text:'订单号',dictCode:''})
        fieldList.push({type:'string',value:'werks',text:'工厂',dictCode:''})
        fieldList.push({type:'string',value:'lgofr',text:'发出库位',dictCode:''})
        fieldList.push({type:'string',value:'lgoto',text:'接收库位',dictCode:''})
        fieldList.push({type:'string',value:'matnr',text:'物料编码',dictCode:''})
        fieldList.push({type:'string',value:'menge',text:'数量',dictCode:''})
        fieldList.push({type:'string',value:'budat',text:'记账日期',dictCode:''})
        fieldList.push({type:'string',value:'sernr',text:'序列号',dictCode:''})
        fieldList.push({type:'string',value:'zzfdjxh',text:'发动机型号',dictCode:''})
        fieldList.push({type:'string',value:'zzfdjbh',text:'发动机编号',dictCode:''})
        fieldList.push({type:'string',value:'zzpbatch',text:'批次号',dictCode:''})
        fieldList.push({type:'string',value:'hgzrq',text:'生产日期',dictCode:''})
        fieldList.push({type:'string',value:'ztsxq',text:'特殊需求',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>