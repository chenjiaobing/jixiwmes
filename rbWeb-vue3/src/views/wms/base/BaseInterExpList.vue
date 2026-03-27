<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="中文关键字">
              <a-input placeholder="请输入中文关键字" v-model="queryParam.cnMsg"></a-input>
            </a-form-item>
          </a-col>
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
      <a-button type="primary" icon="download" @click="handleExportXls('国际化翻译表')">导出</a-button>
      <a-upload name="file"
:showUploadList="false"
:multiple="false"
:headers="tokenHeader"
:action="importExcelUrl"
@change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template v-slot:overlay>
<a-menu >
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
</template>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        :scroll="{x:true}"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange">

        <template v-slot:htmlSlot="text" >
          <div v-html="text"></div>
        </template>
        <template v-slot:imgSlot="text" >
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template v-slot:fileSlot="text" >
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

        <template v-slot:action="text, record">
<span  >
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <template v-slot:overlay>
<a-menu >
              <a-menu-item>
                <a @click="handleDetail(record)">详情</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
</template>
          </a-dropdown>
        </span>
</template>

      </a-table>
    </div>

    <base-inter-exp-modal ref="modalForm" @ok="modalFormOk"></base-inter-exp-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BaseInterExpModal from './modules/BaseInterExpModal'

  export default {
    name: 'BaseInterExpList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      BaseInterExpModal
    },
    data () {
      return {
        description: '国际化翻译表管理页面',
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
            title:'中文关键字',
            align:"center",
            dataIndex: 'cnMsg'
          },
          {
            title:'语言1',
            align:"center",
            dataIndex: 'lan1'
          },
          {
            title:'翻译1',
            align:"center",
            dataIndex: 'exp1'
          },
          {
            title:'语言2',
            align:"center",
            dataIndex: 'lan2'
          },
          {
            title:'翻译2',
            align:"center",
            dataIndex: 'exp2'
          },
          {
            title:'语言3',
            align:"center",
            dataIndex: 'lan3'
          },
          {
            title:'翻译3',
            align:"center",
            dataIndex: 'exp3'
          },
          {
            title:'语言4',
            align:"center",
            dataIndex: 'lan4'
          },
          {
            title:'翻译4',
            align:"center",
            dataIndex: 'exp4'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            fixed:"right",
            width:147,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/jeewl/baseInterExp/list",
          delete: "/jeewl/baseInterExp/delete",
          deleteBatch: "/jeewl/baseInterExp/deleteBatch",
          exportXlsUrl: "/jeewl/baseInterExp/exportXls",
          importExcelUrl: "jeewl/baseInterExp/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    },
    created() {
    this.getSuperFieldList();
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      },
    },
    methods: {
      initDictConfig() {
      },
      getSuperFieldList() {
        let fieldList=[];
        fieldList.push({type:'string',value:'cnMsg',text:'中文关键字',dictCode:''})
        fieldList.push({type:'string',value:'lan1',text:'语言1',dictCode:''})
        fieldList.push({type:'string',value:'exp1',text:'翻译1',dictCode:''})
        fieldList.push({type:'string',value:'lan2',text:'语言2',dictCode:''})
        fieldList.push({type:'string',value:'exp2',text:'翻译2',dictCode:''})
        fieldList.push({type:'string',value:'lan3',text:'语言3',dictCode:''})
        fieldList.push({type:'string',value:'exp3',text:'翻译3',dictCode:''})
        fieldList.push({type:'string',value:'lan4',text:'语言4',dictCode:''})
        fieldList.push({type:'string',value:'exp4',text:'翻译4',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
