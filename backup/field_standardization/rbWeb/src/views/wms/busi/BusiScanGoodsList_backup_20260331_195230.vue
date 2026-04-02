<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="扫描类型">
              <a-input placeholder="请输入扫描类型" v-model="queryParam.scanType"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="标签类型">
              <a-input placeholder="请输入标签类型" v-model="queryParam.markType"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="标签编码">
                <a-input placeholder="请输入标签编码" v-model="queryParam.markNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="硬件ID">
                <a-input placeholder="请输入硬件ID" v-model="queryParam.macId"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料件号">
                <a-input placeholder="请输入物料件号" v-model="queryParam.goodsNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="供应商代码">
                <a-input placeholder="请输入供应商代码" v-model="queryParam.suplyCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料类型">
                <a-input placeholder="请输入物料类型" v-model="queryParam.imGoodsType"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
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
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('物料扫描表')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <e-table headingCode="BusiScanGoodsList"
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

      </e-table>
    </div>

    <busi-scan-goods-modal ref="modalForm" @ok="modalFormOk"></busi-scan-goods-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BusiScanGoodsModal from './modules/BusiScanGoodsModal'

  export default {
    name: 'BusiScanGoodsList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      
      OperateGuidance,
    },
    data () {
      return {
        description: '物料扫描表管理页面',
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
            title:'逻辑删除',
            align:"center",
            dataIndex: 'isDel'
          },
          {
            title:'备用1',
            align:"center",
            dataIndex: 'attr1'
          },
          {
            title:'备用2',
            align:"center",
            dataIndex: 'attr2'
          },
          {
            title:'备用3',
            align:"center",
            dataIndex: 'attr3'
          },
          {
            title:'备用4',
            align:"center",
            dataIndex: 'attr4'
          },
          {
            title:'备用5',
            align:"center",
            dataIndex: 'attr5'
          },
          {
            title:'租户字段',
            align:"center",
            dataIndex: 'tenantId'
          },
          {
            title:'页面路径',
            align:"center",
            dataIndex: 'path'
          },
          {
            title:'扫描类型',
            align:"center",
            dataIndex: 'scanType'
          },
          {
            title:'标签类型',
            align:"center",
            dataIndex: 'markType'
          },
          {
            title:'标签编码',
            align:"center",
            dataIndex: 'markNo'
          },
          {
            title:'硬件ID',
            align:"center",
            dataIndex: 'macId'
          },
          {
            title:'物料件号',
            align:"center",
            dataIndex: 'goodsNo'
          },
          {
            title:'物料名称',
            align:"center",
            dataIndex: 'goodsName'
          },
          {
            title:'供应商代码',
            align:"center",
            dataIndex: 'suplyCode'
          },
          {
            title:'供应商名称',
            align:"center",
            dataIndex: 'suplyName'
          },
          {
            title:'生产批次',
            align:"center",
            dataIndex: 'produceBatchNo'
          },
          {
            title:'物料类型',
            align:"center",
            dataIndex: 'imGoodsType'
          },
          {
            title:'关联单号',
            align:"center",
            dataIndex: 'linkNo'
          },
          {
            title:'关联行项目号',
            align:"center",
            dataIndex: 'lineLinkItemNo'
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
          list: "/busi/busiScanGoods/list",
          delete: "/busi/busiScanGoods/delete",
          deleteBatch: "/busi/busiScanGoods/deleteBatch",
          exportXlsUrl: "/busi/busiScanGoods/exportXls",
          importExcelUrl: "busi/busiScanGoods/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_SCAN_GOODS')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiScanGoodsList.vue').then((res) => {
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
        fieldList.push({type:'int',value:'isDel',text:'逻辑删除',dictCode:''})
        fieldList.push({type:'string',value:'attr1',text:'备用1',dictCode:''})
        fieldList.push({type:'string',value:'attr2',text:'备用2',dictCode:''})
        fieldList.push({type:'string',value:'attr3',text:'备用3',dictCode:''})
        fieldList.push({type:'string',value:'attr4',text:'备用4',dictCode:''})
        fieldList.push({type:'string',value:'attr5',text:'备用5',dictCode:''})
        fieldList.push({type:'string',value:'tenantId',text:'租户字段',dictCode:''})
        fieldList.push({type:'string',value:'path',text:'页面路径',dictCode:''})
        fieldList.push({type:'string',value:'scanType',text:'扫描类型',dictCode:''})
        fieldList.push({type:'string',value:'markType',text:'标签类型',dictCode:''})
        fieldList.push({type:'string',value:'markNo',text:'标签编码',dictCode:''})
        fieldList.push({type:'string',value:'macId',text:'硬件ID',dictCode:''})
        fieldList.push({type:'string',value:'goodsNo',text:'物料件号',dictCode:''})
        fieldList.push({type:'string',value:'goodsName',text:'物料名称',dictCode:''})
        fieldList.push({type:'string',value:'suplyCode',text:'供应商代码',dictCode:''})
        fieldList.push({type:'string',value:'suplyName',text:'供应商名称',dictCode:''})
        fieldList.push({type:'string',value:'produceBatchNo',text:'生产批次',dictCode:''})
        fieldList.push({type:'string',value:'imGoodsType',text:'物料类型',dictCode:''})
        fieldList.push({type:'string',value:'linkNo',text:'关联单号',dictCode:''})
        fieldList.push({type:'string',value:'lineLinkItemNo',text:'关联行项目号',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>