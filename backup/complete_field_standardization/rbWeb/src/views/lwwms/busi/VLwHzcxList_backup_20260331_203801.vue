<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="类型">
              <a-input placeholder="请输入类型" v-model="queryParam.storageType"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="储位">
              <a-input placeholder="请输入储位" v-model="queryParam.storageCode"></a-input>
            </a-form-item>
          </a-col>
             <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料编码">
                <a-input placeholder="请输入物料件号" v-model="queryParam.materialCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料名称">
                <a-input placeholder="请输入物料名称" v-model="queryParam.materialName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="特殊库存">
                <a-input placeholder="请输入特殊库存" v-model="queryParam.useType"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="单位">
                <a-input placeholder="请输入单位" v-model="queryParam.unit"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="生产日期">
                <a-input placeholder="请输入生产日期" v-model="queryParam.imBatchNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="供应商代码">
                <a-input placeholder="请输入供应商代码" v-model="queryParam.supplierCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="供应商名称">
                <a-input placeholder="请输入供应商名称" v-model="queryParam.supplierName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="生产批次">
                <a-input placeholder="请输入生产批次" v-model="queryParam.produceBatchNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="仓库">
                <a-input placeholder="请输入仓库" v-model="queryParam.whNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="箱码">
                <a-input placeholder="请输入箱码" v-model="queryParam.stackNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="库存">
                <a-input placeholder="请输入库存" v-model="queryParam.stockNum"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="可用数量">
                <a-input placeholder="请输入可用数量" v-model="queryParam.useableNum"></a-input>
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
        :pagination="false"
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

        <span slot="action" slot-scope="text, record" v-show="record.id != '合计'">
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
      <Pagination
        v-model="ipagination.current"
        :total="ipagination.total"
        show-size-changer
        :page-size="ipagination.pageSize"
        @onShowSizeChange="onShowSizeChange"
        :pageSizeOptions="ipagination.pageSizeOptions"
      ></Pagination>
    </div>

    <v-lw-hzcx-modal ref="modalForm" @ok="modalFormOk"></v-lw-hzcx-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
  import VLwHzcxModal from './modules/VLwHzcxModal'
  import Pagination from '@/components/page/Pagination.vue'

  export default {
    name: 'VLwHzcxList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      VLwHz
      OperateGuidance,
      Pagination
    },
    data () {
      return {
        /* 分页参数 */
        ipagination:{
          current: 1,
          pageSize: 10,
          pageSizeOptions: ['10', '30', '50', '100'],
          showTotal: (total, range) => {
            return range[0] + "-" + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
          },
          showQuickJumper: true,
          showSizeChanger: true,
          total: 0
        },
        initPageSize:10,
        disableMixinCreated: true,
        isAddPoint:false,
        description: '明细库存管理页面',
        // 表头
        columns: [
          {
            title: '#',
            dataIndex: 'rowIndex',
            key:'',
            width:60,
            align:"center",
            customRender:function (t,r,index) {
              return t?t:parseInt(index)+1;
            }
          },

          {
            title:'类型',
            align:"center",
            dataIndex: 'storageType'
          },
          {
            title:'储位',
            align:"center",
            dataIndex: 'storageCode'
          },
          {
            title:'物料编码',
            align:"center",
            dataIndex: 'materialCode'
          },
          {
            title:'物料名称',
            align:"center",
            dataIndex: 'materialName'
          },
          {
            title:'特殊库存',
            align:"center",
            dataIndex: 'useType'
          },
          {
            title:'单位',
            align:"center",
            dataIndex: 'unit'
          },
          {
            title:'生产日期',
            align:"center",
            dataIndex: 'imBatchNo'
          },
          {
            title:'供应商代码',
            align:"center",
            dataIndex: 'supplierCode'
          },
          {
            title:'供应商名称',
            align:"center",
            dataIndex: 'supplierName'
          },
          {
            title:'生产批次',
            align:"center",
            dataIndex: 'produceBatchNo'
          },
          {
            title:'仓库',
            align:"center",
            dataIndex: 'whNo'
          },
          {
            title:'箱码',
            align:"center",
            dataIndex: 'stackNo'
          },
          {
            title:'库存',
            align:"center",
            dataIndex: 'stockNum'
          },
          {
            title:'可用数量',
            align:"center",
            dataIndex: 'useableNum'
          }
        ],
        url: {
          list: "/busi/vLwHzcx/list",
          delete: "/busi/vLwHzcx/delete",
          deleteBatch: "/busi/vLwHzcx/deleteBatch",
          exportXlsUrl: "/busi/vLwHzcx/exportXls",
          importExcelUrl: "busi/vLwHzcx/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_VLWHZCXLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\VLwHzcxList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
      //初始化每页条数
      this.initPageSize = this.ipagination.pageSize
      this.getSuperFieldList();
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      },
    },
    methods: {
    // 分页改变时调用组件里的方法
    onShowSizeChange(current, pageSize) {
      this.ipagination.current = current
      this.ipagination.pageSize = pageSize
      //调整每页请求数值
      this.initPageSize = this.ipagination.pageSize
      this.loadData()
    },
    dataHandling(){
      //动态新增每页条数
      this.ipagination.pageSize = this.initPageSize + 1
      let stockNum = 0
      let useableNum = 0
      this.dataSource.map((item,index)=>{
        stockNum=Number(stockNum)  + Number(item.stockNum)
        useableNum= Number(useableNum) + Number(item.useableNum)
      })
      let obj = {stockNum,useableNum,id:'合计',rowIndex:'合计'}
      this.dataSource.push(obj)
    },
    loadData(arg) {
      if(!this.url.list){
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      //设置请求的条数为初始值
      this.ipagination.pageSize = this.initPageSize
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1;
      }
      var params = this.getQueryParams();//查询条件
      this.loading = true;
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result;
          this.dataHandling()
          if(res.result.total)
          {
            this.ipagination.total = res.result.total;
          }
          //update-end---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
        }
        if(res.code===510){
          this.$message.warning(res.message)
        }
        this.loading = false;
      })
    },
      initDictConfig(){
      },
      getSuperFieldList(){
        let fieldList=[];
        fieldList.push({type:'string',value:'storageType',text:'类型'})
        fieldList.push({type:'string',value:'storageCode',text:'储位'})
        fieldList.push({type:'string',value:'materialCode',text:'物料编码'})
        fieldList.push({type:'string',value:'materialName',text:'物料名称'})
        fieldList.push({type:'string',value:'useType',text:'特殊库存'})
        fieldList.push({type:'string',value:'unit',text:'单位'})
        fieldList.push({type:'string',value:'imBatchNo',text:'生产日期'})
        fieldList.push({type:'string',value:'supplierCode',text:'供应商代码'})
        fieldList.push({type:'string',value:'supplierName',text:'供应商名称'})
        fieldList.push({type:'string',value:'produceBatchNo',text:'生产批次'})
        fieldList.push({type:'string',value:'whNo',text:'仓库'})
        fieldList.push({type:'string',value:'stackNo',text:'箱码'})
        fieldList.push({type:'number',value:'stockNum',text:'库存'})
        fieldList.push({type:'number',value:'useableNum',text:'可用数量'})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>