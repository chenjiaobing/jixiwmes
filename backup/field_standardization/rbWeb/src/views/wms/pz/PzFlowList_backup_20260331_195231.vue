<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">

    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('流程编号')">
             <a-input v-model="queryParam.flowNo" :placeholder="$t('请输入流程编号')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('流程名称')">
             <a-input v-model="queryParam.flowName" :placeholder="$t('请输入流程名称')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('流程类型')">
             <a-input v-model="queryParam.flowType" :placeholder="$t('请输入流程类型')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{$t('查询')}}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{$t('重置')}}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' )}}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" icon="plus" @click="handleAdd">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls($t('流程配置主'))">{{$t('导出')}}</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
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

      <e-table headingCode="PzFlowList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"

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
            <a-tab-pane :tab="$t('流程配置子')" key="pzFlowTask" forceRender>
              <pz-flow-task-sub-table :record="record"/>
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
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">
              <span>更多 <a-icon type="down"/></span>
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown> -->
          <a @click="handleDetail(record)">{{$t('详情')}}</a>
            <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{$t('删除')}}</a>
            </a-popconfirm>
        </template>

      </e-table>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <pz-flow-modal ref="modalForm" @ok="modalFormOk"/>

  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import PzFlowModal from './modules/PzFlowModal'
  import PzFlowTaskSubTable from './subTables/PzFlowTaskSubTable'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'
  import '@/assets/less/TableExpand.less'

  export default {
    name: 'PzFlowList',
    mixins: [JeecgListMixin],
    components: {
      PzFl
      OperateGuidance,
      PzFlowTaskSubTable,
    },
    data() {
      return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
        description: '流程配置主列表管理页面',
        // 表头
        columns: [
          // {
          //   title: '#',
          //   key: 'rowIndex',
          //   width: 60,
          //   align: 'center',
          //   customRender: (t, r, index) => parseInt(index) + 1
          // },
          {
            title: this.$t('操作'),
            dataIndex: 'action',
            align: 'center',
            fixed: "left",
            scopedSlots: { customRender: 'action' },
          },
          {
            title: this.$t('流程编号'),
            align: 'center',
            dataIndex: 'flowNo',
          },
          {
            title: this.$t('流程名称'),
            align: 'center',
            dataIndex: 'flowName',
          },
          {
            title: this.$t('流程描述'),
            align: 'center',
            dataIndex: 'flowDesc',
          },
          {
            title: this.$t('流程类型'),
            align: 'center',
            dataIndex: 'flowType',
          },
          // {
          //   title: '物料分类',
          //   align: 'center',
          //   dataIndex: 'gtypeCode_dictText'
          // },
          // {
          //   title: '物料分类',
          //   align: 'center',
          //   dataIndex: 'gtypeName',
          // },
          // {
          //   title: '物料件号',
          //   align: 'center',
          //   dataIndex: 'goodsNo_dictText'
          // },
          // {
          //   title: '物料名称',
          //   align: 'center',
          //   dataIndex: 'goodsName',
          // },
          // {
          //   title: '仓库代码',
          //   align: 'center',
          //   dataIndex: 'wareCode_dictText'
          // },
          // {
          //   title: '仓库名称',
          //   align: 'center',
          //   dataIndex: 'wareName',
          // },
          // {
          //   title: '库区编码',
          //   align: 'center',
          //   dataIndex: 'areaCode',
          // },
          // {
          //   title: '库区名称',
          //   align: 'center',
          //   dataIndex: 'areaName',
          // },
          // {
          //   title: '供应商代码',
          //   align: 'center',
          //   dataIndex: 'suplyCode_dictText'
          // },
          // {
          //   title: '供应商名称',
          //   align: 'center',
          //   dataIndex: 'suplyName',
          // },
        ],
        // 字典选项
        dictOptions: {},
        // 展开的行test
        expandedRowKeys: [],
        url: {
          list: '/pz/pzFlow/list',
          delete: '/pz/pzFlow/delete',
          deleteBatch: '/pz/pzFlow/deleteBatch',
          exportXlsUrl: '/pz/pzFlow/exportXls',
          importExcelUrl: '/pz/pzFlow/importExcel',
        },
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_PZ_PZFLOWLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\pz\PzFlowList.vue').then((res) => {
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
        fieldList.push({type:'string',value:'flowNo',text:'流程编号',dictCode:''})
        fieldList.push({type:'string',value:'flowName',text:'流程名称',dictCode:''})
        fieldList.push({type:'string',value:'flowDesc',text:'流程描述',dictCode:''})
        // fieldList.push({type:'sel_search',value:'gtypeCode',text:'物料分类',dictTable:'conf_mat_stor_type_marked', dictText:'mat_stor_type_desc', dictCode:'mat_stor_type_no'})
        // fieldList.push({type:'string',value:'gtypeName',text:'物料分类',dictCode:''})
        // fieldList.push({type:'sel_search',value:'goodsNo',text:'物料件号',dictTable:'base_goods', dictText:'goods_name', dictCode:'goods_no'})
        // fieldList.push({type:'string',value:'goodsName',text:'物料名称',dictCode:''})
        // fieldList.push({type:'sel_search',value:'wareCode',text:'仓库代码',dictTable:'conf_wh', dictText:'wh_name', dictCode:'wh_no'})
        // fieldList.push({type:'string',value:'wareName',text:'仓库名称',dictCode:''})
        // fieldList.push({type:'string',value:'areaCode',text:'库区编码',dictCode:''})
        // fieldList.push({type:'string',value:'areaName',text:'库区名称',dictCode:''})
        // fieldList.push({type:'sel_search',value:'suplyCode',text:'供应商代码',dictTable:'base_supply', dictText:'supply_zh_name', dictCode:'supply_no'})
        // fieldList.push({type:'string',value:'supplyZhName',text:'供应商名称',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style lang="less" scoped>
  @import '~@assets/less/common.less';
</style>