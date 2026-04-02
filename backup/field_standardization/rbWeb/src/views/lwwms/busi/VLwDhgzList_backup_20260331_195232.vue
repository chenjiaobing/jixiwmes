<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
             <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料编码">
                <a-input placeholder="请输入物料件号" v-model="queryParam.goodsNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料名称">
                <a-input placeholder="请输入物料名称" v-model="queryParam.goodsName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="到货单号">
                <a-input placeholder="请输入到货单号" v-model="queryParam.daohuoDn"></a-input>
              </a-form-item>
            </a-col>
           <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>

            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
       <a-button type="primary" icon="download" @click="handleExportXls('明细库存')">导出</a-button>

    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
        ref="table"
            headingCode="VLwHzcxList"
        size="middle"
        :scroll="{x:true}"
        bordered
        rowKey="stackNo"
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
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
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
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">详情</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <v-lw-hzcx-modal ref="modalForm" @ok="modalFormOk"></v-lw-hzcx-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import VLwHzcxModal from './modules/VLwHzcxModal'

  export default {
    name: 'VLwDhgzList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      VLwHz
      OperateGuidance,
    },
    data () {
      return {
        disableMixinCreated: true,
        isAddPoint:false,
        description: '到货跟踪管理页面',
        // 表头
        columns: [
          {
            title: '#',
            dataIndex: '',
            key:'',
            width:60,
            align:"center",
            customRender:function (t,r,index) {
              return parseInt(index)+1;
            }
          },

          {
            title:'到货单号',
            align:"center",
            dataIndex: 'daohuoDn'
          },
          {
            title:'物料编码',
            align:"center",
            dataIndex: 'goodsNo'
          },
          {
            title:'物料名称',
            align:"center",
            dataIndex: 'goodsName'
          },
          {
            title:'到货单数量',
            align:"center",
            dataIndex: 'dhSum'
          },
          {
            title:'箱码数量',
            align:"center",
            dataIndex: 'xmSum'
          },
          {
            title:'收货数量',
            align:"center",
            dataIndex: 'shSum'
          },
          {
            title:'上架数量',
            align:"center",
            dataIndex: 'sjSum'
          },
        ],
        isorter:{
          column: '',
          order: '',
        },
        url: {
          list: "/busi/vLDhgz/list",
          delete: "/busi/vLDhgz/delete",
          deleteBatch: "/busi/vLDhgz/deleteBatch",
          exportXlsUrl: "/busi/vLDhgz/exportXls",
          importExcelUrl: "busi/vLDhgz/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_VLWDHGZLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\VLwDhgzList.vue').then((res) => {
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
        // fieldList.push({type:'string',value:'storageType',text:'类型'})
        // fieldList.push({type:'string',value:'storageCode',text:'储位'})
        // fieldList.push({type:'string',value:'goodsNo',text:'物料编码'})
        // fieldList.push({type:'string',value:'goodsName',text:'物料名称'})
        // fieldList.push({type:'string',value:'useType',text:'特殊库存'})
        // fieldList.push({type:'string',value:'unit',text:'单位'})
        // fieldList.push({type:'string',value:'imBatchNo',text:'生产日期'})
        // fieldList.push({type:'string',value:'suplyCode',text:'供应商代码'})
        fieldList.push({type:'string',value:'daohuoDn',text:'到货单号'})
        fieldList.push({type:'string',value:'goodsNo',text:'物料编码'})
        fieldList.push({type:'string',value:'goodsName',text:'物料名称'})
        fieldList.push({type:'string',value:'dhSum',text:'到货单数量'})
        fieldList.push({type:'number',value:'xmSum',text:'箱码数量'})
        fieldList.push({type:'number',value:'shSum',text:'收货数量'})
        fieldList.push({type:'number',value:'sjSum',text:'上架数量'})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>