<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">

    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('创建人')">
             <a-input v-model="queryParam.createBy" :placeholder="$t('请输入创建人')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('创建日期')">
          <j-date class="query-group-cust" v-model="queryParam.createTime_begin" :placeholder="$t('请选择开始时间')" show-time date-format="YYYY-MM-DD HH:mm:ss"/>
          <span class="query-group-split-cust"></span>
          <j-date class="query-group-cust" v-model="queryParam.createTime_end" :placeholder="$t('请选择结束时间')" show-time date-format="YYYY-MM-DD HH:mm:ss"/>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('编号')">
               <a-input v-model="queryParam.qtmNo" :placeholder="$t('请输入编号')"/>
              </a-form-item>
            </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('序号')">
             <a-input v-model="queryParam.seq" :placeholder="$t('请输入序号')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
             <a-input v-model="queryParam.goodsNo" :placeholder="$t('请输入物料件号')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
             <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入物料名称')"/>
            </a-form-item>
          </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{$t('查询')}}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{$t('重置')}}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' )}}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" icon="plus" @click="handleAdd">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls($t('齐套'))">{{$t('导出')}}</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-popconfirm :title="$t('确定要查缺齐套计算吗?')" @confirm="handleQiTao('查缺')">
        <a-button type="primary" :loading="loading2">{{$t('查缺齐套计算')}}</a-button>
      </a-popconfirm>
  <a-popconfirm :title="$t('确定要库存齐套计算吗?')" @confirm="handleQiTao('库存')">
  <a-button type="primary" :loading="loading2">{{$t('库存齐套计算')}}</a-button>
  </a-popconfirm>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete"/>
            <span>{{$t('删除')}}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>{{$t('批量操作')}}</span>
          <a-icon type="down"/>
        </a-button>
      </a-dropdown>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>

      <a-alert type="info" showIcon style="margin-bottom: 16px;">
        <template slot="message">
          <span>{{$t('已选择')}}</span>
          <a style="font-weight: 600;padding: 0 4px;">{{ selectedRowKeys.length }}</a>
          <span>{{$t('项')}}</span>
          <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
        </template>
      </a-alert>

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :scroll="{x:true}"
        :loading="loading"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :expandedRowKeys="expandedRowKeys"
        :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
        @expand="handleExpand"
        @change="handleTableChange"
      >

        <!-- 内嵌table区域 begin -->
        <template slot="expandedRowRender" slot-scope="record">
          <a-tabs tabPosition="top">
            <a-tab-pane :tab="$t('需求详情')" key="busiQitaoItem1" forceRender>
              <busi-qitao-item1-sub-table :record="record"/>
            </a-tab-pane>
            <a-tab-pane :tab="$t('齐套详情')" key="busiQitaoItem2" forceRender>
              <busi-qitao-item2-sub-table :record="record"/>
            </a-tab-pane>
            <a-tab-pane :tab="$t('齐套资源计划表')" key="busiQtResourcePlan" forceRender>
              <busi-qt-resource-plan-sub-table :record="record"/>
            </a-tab-pane>
          </a-tabs>
        </template>
        <!-- 内嵌table区域 end -->

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>

        <template slot="imgSlot" slot-scope="text">
          <div style="font-size: 12px;font-style: italic;">
            <span v-if="!text">{{$t('无图片')}}</span>
            <img v-else :src="getImgView(text)" alt="" style="max-width:80px;height:25px;"/>
          </div>
        </template>


        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
          <a-button
            v-else
            ghost
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
          >
            <span>{{$t('下载')}}</span>
          </a-button>
        </template>

        <template slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{$t('编辑')}}</a>
          <a-divider type="vertical"/>
          <a-dropdown>
            <a class="ant-dropdown-link">
              <span>{{$t('更多')}} <a-icon type="down"/></span>
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>

        </template>

      </a-table>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <busi-qitao-main-modal ref="modalForm" @ok="modalFormOk"/>

  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BusiQitaoMainModal from './modules/BusiQitaoMainModal'
  import BusiQitaoItem1SubTable from './subTables/BusiQitaoItem1SubTable'
  import BusiQitaoItem2SubTable from './subTables/BusiQitaoItem2SubTable'
  import BusiQtResourcePlanSubTable from './subTables/BusiQtResourcePlanSubTable'
  import JDate from '@/components/jeecg/JDate.vue'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'
  import '@/assets/less/TableExpand.less'
import { getAction } from '../../../api/manage'

  export default {
    name: 'BusiQitaoMainList',
    mixins: [JeecgListMixin],
    components: {
      BusiQitaoMa
      OperateGuidance,
      BusiQitaoItem1SubTable,
      BusiQtResourcePlanSubTable,
      BusiQitaoItem2SubTable,
      JDate,
    },
    data() {
      return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
        description: '齐套列表管理页面',
        // 表头
        loading2: false,
        columns: [

          {
            title: this.$t('创建人'),
            align: 'center',
            dataIndex: 'createBy_dictText',
          },
          {
            title: this.$t('创建日期'),
            align: 'center',
            dataIndex: 'createTime',
          },
          {
            title: this.$t('编号'),
            align: 'center',
            dataIndex: 'qtmNo',
          },

          {
            title: this.$t('序号'),
            align: 'center',
            dataIndex: 'seq',
          },
          {
            title: this.$t('物料件号'),
            align: 'center',
            dataIndex: 'goodsNo',
          },
          {
            title: this.$t('物料名称'),
            align: 'center',
            dataIndex: 'goodsName',
          },
          {
            title: this.$t('状态'),
            align: 'center',
            dataIndex: 'status'
          },
          {
            title: this.$t('数量'),
            align: 'center',
            dataIndex: 'plannum',
          },
          {
            title: this.$t('齐套数量'),
            align: 'center',
            dataIndex: 'qtnum',
          },
          {
            title: this.$t('不齐套数量'),
            align: 'center',
            dataIndex: 'bqtnum',
          },
          {
            title: this.$t('单位'),
            align: 'center',
            dataIndex: 'unit',
          },
          {
            title: this.$t('备注'),
            align: 'center',
            dataIndex: 'remark',
          },
          {
            title: this.$t('计算优先级'),
            align: 'center',
            dataIndex: 'attr1',
          },

          {
            title: this.$t('操作'),
            dataIndex: 'action',
            align: 'center',
            width:147,
          fixed:'left',
            scopedSlots: { customRender: 'action' },
          },
        ],
        // 字典选项
        dictOptions: {},
        // 展开的行test
        expandedRowKeys: [],
        url: {
          list: '/aps/busiQitaoMain/list',
          delete: '/aps/busiQitaoMain/delete',
          deleteBatch: '/aps/busiQitaoMain/deleteBatch',
          exportXlsUrl: '/aps/busiQitaoMain/exportXls',
          importExcelUrl: '/aps/busiQitaoMain/importExcel',
          qitaoUrl:'/aps/busiQitaoMain/qitaojisuan'
        },
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_APS_BUSIQITAOMAINLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\aps\BusiQitaoMainList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
      this.getSuperFieldList();
    },
    computed: {
      importExcelUrl() {
        return window._CONFIG['domianURL'] + this.url.importExcelUrl
      }
    },
    methods: {
      handleQiTao(type) {
        // if(this.selectedRowKeys.length == 0) return this.$message.error('请选择数据')
        if(this.selectedRowKeys.length > 0) {
          this.queryParam['selections'] = this.selectedRowKeys.join(",")
          console.log(this.queryParam['selections'],324)
        } else {
          if(!this.queryParam.goodsName && !this.queryParam.goodsNo
          && !this.queryParam.seq && !this.queryParam.qtmNo
          && !this.queryParam.createTime_end && !this.queryParam.createTime_begin && !this.queryParam.createBy ) return this.$message.warning(this.$t('请选择计算条件'))
          let queryArr = []
          for (let key in this.queryParam) {
           this.dataSource.map(item => {
            if(item[key] == this.queryParam[key]) {
              queryArr.push(item)
            }
           })
          }
          let idArr = []
          queryArr.map(item => {
            idArr.push(item.id)
          })
          this.queryParam['selections'] = idArr.join(",")
          console.log(this.queryParam['selections'],341)
        }
        this.loading2 = true
        getAction(this.url.qitaoUrl+"?type="+type,this.queryParam).then(res => {
          if(res.success){
            this.$message.success(res.result)
          }else{
            this.$message.error(res.message)
          }
          this.loading2 = false
        })
      },
      initDictConfig() {
      },

      handleExpand(expanded, record) {
        this.expandedRowKeys = []
        if (expanded === true) {
          this.expandedRowKeys.push(record.id)
        }
      },
      getSuperFieldList(){
        let fieldList=[];
        fieldList.push({type:'string',value:'createBy',text:'创建人',dictCode:''})
        fieldList.push({type:'datetime',value:'createTime',text:'创建日期'})
        fieldList.push({type:'string',value:'qtmNo',text:'编号',dictCode:''})
        fieldList.push({type:'string',value:'startTime',text:'开始计算时间',dictCode:''})
        fieldList.push({type:'string',value:'endTime',text:'完成计算时间',dictCode:''})
        fieldList.push({type:'string',value:'countDur',text:'耗时（秒）',dictCode:''})
        fieldList.push({type:'string',value:'seq',text:'序号',dictCode:''})
        fieldList.push({type:'string',value:'goodsNo',text:'物料件号',dictCode:''})
        fieldList.push({type:'string',value:'goodsName',text:'物料名称',dictCode:''})
        fieldList.push({type:'string',value:'status',text:'状态',dictCode:'qt_status'})
        fieldList.push({type:'string',value:'plannum',text:'数量',dictCode:''})
        fieldList.push({type:'string',value:'qtnum',text:'齐套数量',dictCode:''})
        fieldList.push({type:'string',value:'bqtnum',text:'不齐套数量',dictCode:''})
        fieldList.push({type:'string',value:'unit',text:'单位',dictCode:''})
        fieldList.push({type:'string',value:'remark',text:'备注',dictCode:''})
        fieldList.push({type:'string',value:'attr1',text:'备用1',dictCode:''})
        fieldList.push({type:'string',value:'attr2',text:'备用2',dictCode:''})
        fieldList.push({type:'string',value:'attr3',text:'备用3',dictCode:''})
        fieldList.push({type:'string',value:'attr4',text:'备用4',dictCode:''})
        fieldList.push({type:'string',value:'attr5',text:'备用5',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style lang="less" scoped>
  @import '~@assets/less/common.less';
</style>