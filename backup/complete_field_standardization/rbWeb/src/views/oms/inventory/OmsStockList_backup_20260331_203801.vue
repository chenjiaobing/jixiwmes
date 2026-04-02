<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl='imgUrl'></OperateGuidance>
    <!-- 查询区域 -->
   <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('载具码')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.stackNo"></a-input>
              </a-form-item>
            </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料编码')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.materialCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.materialName"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.supplierCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.supplierName"></a-input>
            </a-form-item>
          </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('存储类型编码')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.storTypeNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('库存类型')">
              <j-dict-select-tag type="list" v-model="queryParam.storageType"
                dictCode="stack_type" :placeholder="$t('请选择')" />
             </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('库位编码')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.storageCode"></a-input>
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

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:sskcClear'">{{$t('清空')}}</a>
      </div>

      <e-table
        ref="table"
        size="middle"
        :scroll="{x:true}"
        bordered
        rowKey="index"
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
            @click="downloadFile(text)"
            v-has="'admin:sskcDwLoad'">
            {{$t('下载')}}
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
           <a @click="handleEdit(record)" v-has="'admin:sskcTz'">{{$t('调账')}}</a>
           <a-divider type="vertical" v-has="'admin:sskcTz'"/>
          <!--

          <a-divider type="vertical" v-has="'admin:sskcTz'"/> -->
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

    <oms-stock-modal ref="modalForm" @ok="modalFormOk"></oms-stock-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OmsStockModal from './modules/OmsStockModal'
  import { getAction,postAction,getOperateList} from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
  import OperateGuidance from '@/views/wms/lc/OperateGuidance'
  import { squareSqlKey} from '@/utils/util'

  export default {
    name: 'OmsStockList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      OmsSto
      OperateGuidance,
      OperateGuidance
    },
    data () {
      return {
        description: '实时库存',
        supplierCode: squareSqlKey(this.$store.getters.authSql.supplyAuthSql,'(',')').replace(/\'/g, ''),
        queryParam:{
            supplierCode: squareSqlKey(this.$store.getters.authSql.supplyAuthSql,'(',')').replace(/\'/g, '')
        },
        imgUrl:'',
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
            align:"center",
            fixed:"left",
            width:147,
            scopedSlots: { customRender: 'action' }
          },
          {
            title: this.$t('物料编码'),
            align:"center",
            dataIndex: 'materialCode'
          },
          {
            title: this.$t('物料名称'),
            align:"center",
            dataIndex: 'materialName'
          },
        //   {
        //     title: this.$t('供应商代码'),
        //     align:"center",
        //     dataIndex: 'supplierCode'
        //   },
          {
            title: this.$t('存储类型编码'),
            align:"center",
            dataIndex: 'storTypeNo'
          },
          {
            title: this.$t('库存类型'),
            align:"center",
            dataIndex: 'storageType'
          },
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
          {
            title: this.$t('可用数量'),
            align:"center",
            dataIndex: 'useableNum'
          },
          {
            title: this.$t('单位'),
            align:"center",
            dataIndex: 'unit'
          },
          // {
          //   title: this.$t('冻结状态'),
          //   align:"center",
          //   dataIndex: 'freezeStatus'
          // },
          // {
          //   title: this.$t('可用类型'),
          //   align:"center",
          //   dataIndex: 'useType'
          // },
          {
            title: this.$t('批次'),
            align:"center",
            dataIndex: 'produceBatchNo'
          },
          {
            title: this.$t('载具码'),
            align:"center",
            dataIndex: 'stackNo'
          },
          {
            title: this.$t('存储名称'),
            align:"center",
            dataIndex: 'storTypeName'
          },
          {
            title: this.$t('供应商名称'),
            align:"center",
            dataIndex: 'supplierName'
          },
          {
            title:this.$t('收货单号'),
            align:"center",
            dataIndex: 'imNo'
          },
          {
            title:this.$t('库存唯一编号'),
            align:"center",
            dataIndex: 'uniqueNo'
          },
          {
            title:this.$t('仓库'),
            align:"center",
            dataIndex: 'whNo'
          },
          {
            title: this.$t('生产日期'),
            align:"center",
            dataIndex: 'imBatchNo'
          },
        ],
        url: {
          list: "/busi/busiStock/getStockWvListPage",
          delete: "/busi/busiStock/delete",
          deleteBatch: "/busi/busiStock/deleteBatch",
          exportXlsUrl: "/busi/busiStock/exportXls",
          importExcelUrl: "busi/busiStock/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_OMS_INVENTORY_OMSSTOCKLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\oms\inventory\OmsStockList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList();
    getOperateList('wms/busi/BusiStockList').then(res => {
        console.log(res,'aoaoaoaoao')
        this.imgUrl = res
      })
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      },
    },
    methods: {
      searchReset() {
        this.queryParam = {supplierCode:this.supplierCode}
        this.loadData(1);
      },
      initDictConfig(){
      },
      getSuperFieldList(){
        let fieldList=[];
        fieldList.push({type:'string',value:'materialCode',text:'物料编码',dictCode:''})
        fieldList.push({type:'string',value:'materialName',text:'物料名称',dictCode:''})
        fieldList.push({type:'int',value:'isXuni',text:'是否虚拟件',dictCode:''})
        fieldList.push({type:'string',value:'storageType',text:'库存类型',dictCode:''})
        fieldList.push({type:'string',value:'storageCode',text:'库位编码',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'stockNum',text:'库存数量',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'useableNum',text:'可用数量',dictCode:''})
        fieldList.push({type:'string',value:'unit',text:'单位',dictCode:''})
        // fieldList.push({type:'string',value:'freezeStatus',text:'冻结状态',dictCode:''})
        // fieldList.push({type:'string',value:'useType',text:'可用类型',dictCode:''})
        fieldList.push({type:'string',value:'produceBatchNo',text:'生产批次',dictCode:''})
        fieldList.push({type:'string',value:'stackNo',text:'载具码',dictCode:''})
        this.superFieldList = fieldList
      },
      handleEdit: function (record) {
      this.$refs.modalForm.edit(record);
      this.$refs.modalForm.title = "调账";
      this.$refs.modalForm.disableSubmit = true;
      this.$refs.modalForm.status = 1;
    },
    handleDetail:function(record){
      this.$refs.modalForm.edit(record);
      this.$refs.modalForm.title=this.$t('详情');
      this.$refs.modalForm.disableSubmit = true;
      this.$refs.modalForm.disableSubmit1 = true;
      this.$refs.modalForm.status = 2;
    }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>