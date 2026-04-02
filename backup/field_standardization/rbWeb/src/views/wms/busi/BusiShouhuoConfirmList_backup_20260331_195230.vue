<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('确认人')">
              <a-input :placeholder="$t('请输入确认人')" v-model="queryParam.operUser"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.goodsNo"></a-input>
            </a-form-item>
          </a-col>

            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商代码')">
                <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supplyNo"></a-input>
              </a-form-item>
            </a-col>
           <template v-if="toggleSearchStatus"></template>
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
       <a-button type="primary" icon="download" @click="handleExportXls('收货确认表')">{{$t('导出')}}</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
       </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> {{$t('批量操作')}} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>

      <e-table headingCode="BusiShouhuoConfirmList"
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
            <a class="ant-dropdown-link">{{$t('更多')}} <a-icon type="down" /></a>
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

    <busi-shouhuo-confirm-modal ref="modalForm" @ok="modalFormOk"></busi-shouhuo-confirm-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BusiShouhuoConfirmModal from './modules/BusiShouhuoConfirmModal'

  export default {
    name: 'BusiShouhuoConfirmList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      
      OperateGuidance,
    },
    data () {
      return {
        description: '收货确认表管理页面',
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
            title:this.$t('供应商代码'),
            align:"center",
            dataIndex: 'supplyNo'
          },
          {
            title:this.$t('供应商名称'),
            align:"center",
            dataIndex: 'supplyName'
          },
          {
            title:this.$t('物料件号'),
            align:"center",
            dataIndex: 'goodsNo'
          },
          {
            title:this.$t('物料名称'),
            align:"center",
            dataIndex: 'goodsName'
          },
          {
            title:this.$t('任务数量'),
            align:"center",
            dataIndex: 'taskNum'
          },
          {
            title:this.$t('确认人'),
            align:"center",
            dataIndex: 'operUser'
          },
          {
            title:this.$t('确认时间'),
            align:"center",
            dataIndex: 'operTime',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:this.$t('是否异常'),
            align:"center",
            dataIndex: 'isUnnormal'
          },
          {
            title:this.$t('源储位'),
            align:"center",
            dataIndex: 'sourceStorage'
          },
          {
            title:this.$t('目标储位'),
            align:"center",
            dataIndex: 'tarStorage'
          },
          {
            title:this.$t('班次'),
            align:"center",
            dataIndex: 'workClass'
          },
          {
            title:this.$t('关联单号'),
            align:"center",
            dataIndex: 'linkNo'
          },
          {
            title:this.$t('关联类型'),
            align:"center",
            dataIndex: 'linkType'
          },
          {
            title:this.$t('关联行项目号'),
            align:"center",
            dataIndex: 'linkLineItemNo'
          },
          {
            title:this.$t('操作'),
            dataIndex: 'action',
            align:"center",
            fixed:"right",
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/busi/busiShouhuoConfirm/list",
          delete: "/busi/busiShouhuoConfirm/delete",
          deleteBatch: "/busi/busiShouhuoConfirm/deleteBatch",
          exportXlsUrl: "/busi/busiShouhuoConfirm/exportXls",
          importExcelUrl: "busi/busiShouhuoConfirm/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_SHOUHUO_CONFIRM')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiShouhuoConfirmList.vue').then((res) => {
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
        fieldList.push({type:'BigDecimal',value:'taskNum',text:'任务数量',dictCode:''})
        fieldList.push({type:'string',value:'operUser',text:'确认人',dictCode:''})
        fieldList.push({type:'date',value:'operTime',text:'确认时间'})
        fieldList.push({type:'int',value:'isUnnormal',text:'是否异常',dictCode:''})
        fieldList.push({type:'string',value:'goodsNo',text:'物料件号',dictCode:''})
        fieldList.push({type:'string',value:'goodsName',text:'物料名称',dictCode:''})
        fieldList.push({type:'string',value:'supplyNo',text:'供应商',dictCode:''})
        fieldList.push({type:'string',value:'supplyName',text:'供应商',dictCode:''})
        fieldList.push({type:'string',value:'sourceStorage',text:'源储位',dictCode:''})
        fieldList.push({type:'string',value:'tarStorage',text:'目标储位',dictCode:''})
        fieldList.push({type:'string',value:'workClass',text:'班次',dictCode:''})
        fieldList.push({type:'string',value:'linkNo',text:'关联单号',dictCode:''})
        fieldList.push({type:'string',value:'linkType',text:'关联类型',dictCode:''})
        fieldList.push({type:'string',value:'linkLineItemNo',text:'关联行项目号',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>