<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="邮箱HOST">
              <a-input placeholder="请输入邮箱HOST" v-model="queryParam.mailHost"></a-input>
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
      <a-button type="primary" icon="download" @click="handleExportXls('邮箱配置表')">导出</a-button>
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

    <base-mail-config-modal ref="modalForm" @ok="modalFormOk"></base-mail-config-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BaseMailConfigModal from './modules/BaseMailConfigModal'

  export default {
    name: 'BaseMailConfigList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      BaseMailConfigModal
    },
    data () {
      return {
        description: '邮箱配置表管理页面',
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
            title:'邮箱HOST',
            align:"center",
            dataIndex: 'mailHost'
          },
          {
            title:'邮件账户',
            align:"center",
            dataIndex: 'mailUser'
          },
          {
            title:'邮箱密码',
            align:"center",
            dataIndex: 'mailPass'
          },
          {
            title:'邮箱下载代理组',
            align:"center",
            dataIndex: 'mailProtrol'
          },
          {
            title:'附件保存位置',
            align:"center",
            dataIndex: 'savepath'
          },
          {
            title:'是否保存全部邮箱',
            align:"center",
            dataIndex: 'allSave'
          },
          {
            title:'白名单邮箱',
            align:"center",
            dataIndex: 'whiteMail'
          },
          {
            title:'是否保存全部邮箱',
            align:"center",
            dataIndex: 'allMail'
          },
          {
            title:'白名单文件后缀',
            align:"center",
            dataIndex: 'whiteFile'
          },
          {
            title:'分组定义',
            align:"center",
            dataIndex: 'configGroup'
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
          list: "/base/baseMailConfig/list",
          delete: "/base/baseMailConfig/delete",
          deleteBatch: "/base/baseMailConfig/deleteBatch",
          exportXlsUrl: "/base/baseMailConfig/exportXls",
          importExcelUrl: "base/baseMailConfig/importExcel",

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
        fieldList.push({type:'string',value:'mailHost',text:'邮箱HOST',dictCode:''})
        fieldList.push({type:'string',value:'mailUser',text:'邮件账户',dictCode:''})
        fieldList.push({type:'string',value:'mailPass',text:'邮箱密码',dictCode:''})
        fieldList.push({type:'string',value:'mailProtrol',text:'邮箱下载代理组',dictCode:''})
        fieldList.push({type:'string',value:'savepath',text:'附件保存位置',dictCode:''})
        fieldList.push({type:'string',value:'allSave',text:'是否保存全部邮箱',dictCode:''})
        fieldList.push({type:'string',value:'whiteMail',text:'白名单邮箱',dictCode:''})
        fieldList.push({type:'string',value:'allMail',text:'是否保存全部邮箱',dictCode:''})
        fieldList.push({type:'string',value:'whiteFile',text:'白名单文件后缀',dictCode:''})
        fieldList.push({type:'string',value:'configGroup',text:'分组定义',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
