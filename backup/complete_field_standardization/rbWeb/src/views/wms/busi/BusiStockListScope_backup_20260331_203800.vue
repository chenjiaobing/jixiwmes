<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('仓库代码')">
                <a-input :placeholder="$t('请输入仓库代码')" v-model="queryParam.whNo"></a-input>
              </a-form-item>
            </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料编号')">
              <a-input :placeholder="$t('请输入物料编号')" v-model="queryParam.materialCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supplierCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('时间')">
              <a-range-picker v-model="queryParam.value4" @change="value4Change" showTime @calendarChange="value4Change" style="width"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- <a-button @click="handleAdd"
      v-has="'admin:kcxxInit'"
      type="primary" icon="plus">{{$t('库存初始化')}}</a-button> -->
      <a-button type="primary" icon="download" v-has="'admin:kcxxExp'" @click="handleExportSetXls('库存表')">{{$t('导出')}}</a-button>
      <!-- <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import" v-has="'admin:kcxxImpQcKc'">{{$t('导入期初库存')}}</a-button>
      </a-upload> -->
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>-->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:kcxxClear'">{{$t('清空')}}</a>
      </div>

      <e-table headingCode="BusiStockListScope"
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
        @setChange="handleSetChange"
        @change="handleTableChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无图片')}}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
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
            v-has="'admin:kcxxDwLoad'"
          >{{$t('下载')}}</a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <!-- <a @click="handleEdit(record)">调账</a> -->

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
          </a-dropdown>-->
          <a @click="handleDetail(record)">{{$t('详情')}}</a>
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm>-->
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
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
  import moment from 'moment'
export default {
  name: 'BusiStockListScope',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    
      OperateGuidance,
    OperateGuidance
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '库存表管理页面',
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
          fixed: "left",
          align: 'center',
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('仓库'),
          align: 'center',
          dataIndex: 'whNo'
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'materialCode'
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'materialName'
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplierCode'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplierName'
        },
        {
          title: this.$t('存储类型'),
          align: 'center',
          dataIndex: 'storTypeNo'
        },
        {
          title: this.$t('存储名称'),
          align: 'center',
          dataIndex: 'storTypeName'
        },
        {
          title: this.$t('来料类型'),
          align: 'center',
          dataIndex: 'useType'
        },
        {
          title: this.$t('是否虚拟件'),
          align: 'center',
          dataIndex: 'isXuni_dictText'
        },
        {
          title: this.$t('库存类型'),
          align: 'center',
          dataIndex: 'storageType'
        },
        {
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'storageCode'
        },
        {
          title: this.$t('库存数量'),
          align: 'center',
          dataIndex: 'stockNum'
        },
        {
          title: this.$t('可用数量'),
          align: 'center',
          dataIndex: 'useableNum'
        },
        {
          title: this.$t('可用数量'),
          align: 'center',
          dataIndex: 'useableNum'
        },
        {
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit'
        },
        // {
        //   title:'冻结状态',
        //   align:"center",
        //   dataIndex: 'freezeStatus'
        // },
        // {
        //   title:'可用类型',
        //   align:"center",
        //   dataIndex: 'useType_dictText'
        // },
        {
          title: this.$t('生产日期'),
          align: 'center',
          dataIndex: 'im_batch_no'
        },
        {
          title: this.$t('生产批次'),
          align: 'center',
          dataIndex: 'produceBatchNo'
        },
        {
          title: this.$t('载具码'),
          align: 'center',
          dataIndex: 'stackNo'
        },
        {
            title:this.$t('收货单号'),
            align:"center",
            dataIndex: 'imNo'
          },
        {
          title: this.$t('冻结状态'),
          align: 'center',
          dataIndex: 'freezeStatus'
        },
        {
            title:this.$t('库存唯一编号'),
            align:"center",
            dataIndex: 'uniqueNo'
          },
        {
            title:this.$t('返修标志'),
            align:"center",
            dataIndex: 'fxFlag'
          },
        {
            title:this.$t('bin值'),
            align:"center",
            dataIndex: 'binv'
          },
          {
            title:this.$t('入库日期'),
            align:"center",
            dataIndex: 'imDate'
          },
          {
            title:this.$t('更新时间'),
            align:"center",
            dataIndex: 'updateTime'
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
        list: '/base/jmReport/getkccx',
        delete: '/busi/busiStock/delete',
        deleteBatch: '/busi/busiStock/deleteBatch',
        exportXlsUrl: '/busi/jmReport/exportXls1',
        importExcelUrl: 'busi/busiStock/importExcel'
      },
      dictOptions: {},
      superFieldList: [],
      isAddPoint:false
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_STOCK_SCOPE')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiStockListScope.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiStockList').then(res => {
      console.log(res, 'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    value4Change(e){
      console.log(e);
      if(e && e.length > 0){
        this.queryParam.startTime =  moment(e[0]).format('YYYY-MM-DD HH:mm:ss')
        this.queryParam.endTime =  moment(e[1]).format('YYYY-MM-DD HH:mm:ss')
         console.log(this.queryParam);
      }else{
        this.queryParam.startTime = ''
        this.queryParam.endTime =   ''
      }
    },
    loadData(arg) {
      if(!this.url.list){
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1;
      }
      var params = this.getQueryParams();//查询条件
      console.log(params);
      // if(params.value4){
      //   let str = params.value4.split(',')
      //   params.startTime =
      // }
      this.loading = true;
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result;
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
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'materialCode', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'materialName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isXuni', text: '是否虚拟件', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageType', text: '库存类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageCode', text: '库位编码', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'stockNum', text: '库存数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'useableNum', text: '可用数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'unit', text: '单位', dictCode: '' })
      // fieldList.push({type:'string',value:'freezeStatus',text:'冻结状态',dictCode:''})
      // fieldList.push({type:'string',value:'useType',text:'可用类型',dictCode:''})
      fieldList.push({ type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stackNo', text: '载具码', dictCode: '' })
      this.superFieldList = fieldList
    },
    handleDetail:function(record){
      this.$refs.modalForm.edit(record);
      this.$refs.modalForm.title=this.$t('详情');
      this.$refs.modalForm.disableSubmit = true;
      this.$refs.modalForm.status = 2;
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>