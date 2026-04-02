<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收货单号')" >
                <a-input :placeholder="$t('请输入')" v-model="queryParam.imNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('订单类型')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.orderType"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商代码')">
                <a-input placeholder="请输入供应商代码" v-model="queryParam.supplierCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input placeholder="请输入供应商名称" v-model="queryParam.supplierName"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('客户单号')">
                <a-input placeholder="请输入客户单号" v-model="queryParam.cusNo"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('月台编码')">
                <a-input placeholder="请输入月台编码" v-model="queryParam.platformCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('是否预约')">
                <a-input placeholder="请输入是否预约" v-model="queryParam.isYuyue"></a-input>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('预计到货时间')">
                <j-date placeholder="请选择预计到货时间" v-model="queryParam.expectTime"></j-date>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('实际到货时间')">
                <j-date placeholder="请选择实际到货时间" v-model="queryParam.actTime"></j-date>
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('司机')">
                <a-input placeholder="请输入司机" v-model="queryParam.driver"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('司机电话')">
                <a-input placeholder="请输入司机电话" v-model="queryParam.driverTel"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('车号')">
                <a-input placeholder="请输入车号" v-model="queryParam.carNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('备注')">
                <a-input placeholder="请输入备注" v-model="queryParam.remark"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('是否盛具回空')">
                <a-input placeholder="请输入是否盛具回空" v-model="queryParam.isEmptyContainer"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('优先级')">
                <a-input placeholder="请输入优先级" v-model="queryParam.priority"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('仓库代码')">
                <a-input placeholder="请输入仓库代码" v-model="queryParam.whNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('需求时间')">
                <j-date placeholder="请选择需求时间" v-model="queryParam.needTime"></j-date>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('存储类型')">
                <a-input placeholder="请输入存储类型" v-model="queryParam.status"></a-input>
              </a-form-item>
            </a-col> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('原订单号')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.linkNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('状态')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsShipmentsStatus"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('关联类型')">
                <a-input placeholder="请输入关联类型" v-model="queryParam.linkType"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('fileId')">
                <a-input placeholder="请输入fileId" v-model="queryParam.fileId"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('审批状态')">
                <a-input placeholder="请输入审批状态" v-model="queryParam.actStatus"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('是否生成收货任务')">
                <a-input placeholder="请输入是否生成收货任务" v-model="queryParam.isGenerate"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('打印次数')">
                <a-input placeholder="请输入打印次数" v-model="queryParam.printNum"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('送货单位')">
                <a-input placeholder="请输入送货单位" v-model="queryParam.shPlace"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('入厂时间')">
                <j-date placeholder="请选择入厂时间" v-model="queryParam.rcTime"></j-date>
              </a-form-item>
            </a-col>
          </template>-->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{$t('重置')}}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' )}}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('oms_busi_im')">{{$t('导出')}}</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-button type="primary" icon="download" @click="downloadExcel('采购订单信息模板')">{{$t('Excel模板下载')}}</a-button>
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
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}}   <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}} </a>
      </div>

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :scroll="{x:true}"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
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
            {{$t('下载')}}
          </a-button>
        </template>

        <template slot="action" slot-scope="text, record">
          <span v-if="record.omsShipmentsStatus == '待推送'">
            <a-popconfirm :title="$t('确定推送WMS吗?')" @confirm="() => pushWMS(record)">
              <a>{{$t('推送WMS')}}</a>
            </a-popconfirm>
            <a-divider type="vertical" />
            <a @click="handleEdit(record)">{{$t('编辑')}}</a>
            <a-divider type="vertical" />
          </span>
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
        </template>

      </a-table>
    </div>

    <OmsPutInListModel ref="modalForm" @ok="modalFormOk"/>
  </a-card>
</template>

<script>

  import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OmsPutInListModel from './modules/OmsPutInListModel'
  import '@/assets/less/TableExpand.less'
  import { downFile } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

  export default {
    name: "OmsBusiImList",
    mixins:[JeecgListMixin],
    components: {
      OmsPutInListModel
    },
    data () {
      return {
        description: 'oms_busi_im管理页面',
        // 表头
        columns: [
          {
            title: this.$t('操作'),
            dataIndex: 'action',
            align: 'center',
            width:147,
            scopedSlots: { customRender: 'action' },
          },
          {
            title: this.$t('收货单号'),
            align: 'center',
            dataIndex: 'imNo',
          },
          {
            title: this.$t('订单类型'),
            align: 'center',
            dataIndex: 'orderType_dictText',

          },
          {
            title: this.$t('货物来源'),
            align: 'center',
            dataIndex: 'shPlace_dictText',
          },
          {
            title: this.$t('供应商代码'),
            align: 'center',
            dataIndex: 'supplierCode',
          },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'supplierName',
          },
          // {
          //   title: this.$t('采购订单'),
          //   align: 'center',
          //   dataIndex: 'omsOriginalorderNumber',
          // },
          {
            title: this.$t('原订单号'),
            align: 'center',
            dataIndex: 'omsOriginalorderNumber',
          },
          {
            title: this.$t('状态'),
            align: 'center',
            dataIndex: 'omsShipmentsStatus',
          },
          // {
          //   title: this.$t('月台编码'),
          //   align: 'center',
          //   dataIndex: 'platformCode',
          // },
          {
            title: this.$t('是否预约'),
            align: 'center',
            dataIndex: 'isYuyue_dictText',
          },
          {
            title: this.$t('实际到货时间'),
            align: 'center',
            dataIndex: 'actTime',
          },
          {
            title: this.$t('司机姓名'),
            align: 'center',
            dataIndex: 'driver',
          },
          {
            title: this.$t('司机电话'),
            align: 'center',
            dataIndex: 'driverTel',
          },
          {
            title: this.$t('车牌号'),
            align: 'center',
            dataIndex: 'carNo',
          },
          // {
          //   title: this.$t('是否盛具回空'),
          //   align: 'center',
          //   dataIndex: 'isEmptyContainer',
          // },
          {
            title: this.$t('优先级'),
            align: 'center',
            dataIndex: 'priority_dictText',
          },
          {
            title:this.$t('创建人'),
            align:"center",
            dataIndex: 'createBy_dictText'
          },
          {
            title:this.$t('创建日期'),
            align:"center",
            dataIndex: 'createTime'
          },
          {
            title:this.$t('附件'),
            align:"center",
            dataIndex: 'fileId',
            scopedSlots: {customRender: 'fileSlot'},
          },
          {
            title: this.$t('备注'),
            align: 'center',
            dataIndex: 'remark',
          },
        ],
        url: {
          list: "/jeeoms/omsBusiIm/list",
          delete: "/jeeoms/omsBusiIm/delete",
          deleteBatch: "/jeeoms/omsBusiIm/deleteBatch",
          exportXlsUrl: "/jeeoms/omsBusiIm/exportXls",
          importExcelUrl: "jeeoms/omsBusiIm/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_OMS_PUTIN_OMSPUTINLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\oms\putIn\OmsPutInList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
      this.getSuperFieldList();
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      }
    },
    methods: {
      downloadExcel(){
        let str = this.$router.history.current.fullPath
        let strArr = str.split('/')
        str = strArr[strArr.length-1]
        getAction('/jeeoms/omsTemplate/list',{omsPath:str}).then(res=>{
          if(res.result.records.length != 0){
            this.downloadFile(res.result.records[0].omsUrl)
          }else{
            if(!fileName || typeof fileName != "string"){
              fileName = "导出文件"
            }
            downFile('/jeeoms/omsBusiIm/downloadExcel').then((data)=>{
              if (!data) {
                this.$message.warning("文件下载失败")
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
          }

        })
      },
      pushWMS(e){
        getAction('/jeeoms/omsBusiIm/createRk',{id:e.imNo}).then(res=>{
          if(res.success){
            this.$message.success(res.message)
            this.loadData()
          }else{
            this.$message.warning(res.message)
          }
        })
      },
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
         fieldList.push({type:'string',value:'imNo',text:'收货计划单号',dictCode:''})
         fieldList.push({type:'string',value:'orderType',text:'订单类型',dictCode:''})
         fieldList.push({type:'string',value:'supplierCode',text:'供应商代码',dictCode:''})
         fieldList.push({type:'string',value:'supplierName',text:'供应商名称',dictCode:''})
         fieldList.push({type:'string',value:'cusNo',text:'客户单号',dictCode:''})
         fieldList.push({type:'string',value:'platformCode',text:'月台编码',dictCode:''})
         fieldList.push({type:'int',value:'isYuyue',text:'是否预约',dictCode:''})
         fieldList.push({type:'date',value:'expectTime',text:'预计到货时间'})
         fieldList.push({type:'date',value:'actTime',text:'实际到货时间'})
         fieldList.push({type:'string',value:'driver',text:'司机',dictCode:''})
         fieldList.push({type:'string',value:'driverTel',text:'司机电话',dictCode:''})
         fieldList.push({type:'string',value:'carNo',text:'车号',dictCode:''})
         fieldList.push({type:'Text',value:'remark',text:'备注',dictCode:''})
         fieldList.push({type:'int',value:'isEmptyContainer',text:'是否盛具回空',dictCode:''})
         fieldList.push({type:'string',value:'priority',text:'优先级',dictCode:''})
         fieldList.push({type:'string',value:'whNo',text:'仓库代码',dictCode:''})
         fieldList.push({type:'date',value:'needTime',text:'需求时间'})
         fieldList.push({type:'string',value:'status',text:'存储类型',dictCode:''})
         fieldList.push({type:'string',value:'linkNo',text:'关联单号',dictCode:''})
         fieldList.push({type:'string',value:'linkType',text:'关联类型',dictCode:''})
         fieldList.push({type:'string',value:'fileId',text:'fileId',dictCode:''})
         fieldList.push({type:'string',value:'actStatus',text:'审批状态',dictCode:''})
         fieldList.push({type:'string',value:'isGenerate',text:'是否生成收货任务',dictCode:''})
         fieldList.push({type:'int',value:'printNum',text:'打印次数',dictCode:''})
         fieldList.push({type:'string',value:'shPlace',text:'送货单位',dictCode:''})
         fieldList.push({type:'date',value:'rcTime',text:'入厂时间'})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>