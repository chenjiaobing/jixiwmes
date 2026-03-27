<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="分组定义">
              <a-input placeholder="请输入分组定义" v-model="queryParam.configGroup"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="收件邮箱">
              <a-input placeholder="请输入收件邮箱" v-model="queryParam.recMail"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="发件邮箱">
                <a-input placeholder="请输入发件邮箱" v-model="queryParam.sendMail"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="邮件主题">
                <a-input placeholder="请输入邮件主题" v-model="queryParam.mailTitle"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="10" :lg="11" :md="12" :sm="24">
              <a-form-item label="接收时间">
                <j-date :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择开始时间" class="query-group-cust" v-model="queryParam.recTime_begin"></j-date>
                <span class="query-group-split-cust"></span>
                <j-date :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择结束时间" class="query-group-cust" v-model="queryParam.recTime_end"></j-date>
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
      <a-button type="primary" icon="download" @click="handleExportXls('邮箱日志')">导出</a-button>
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

    <base-mail-log-modal ref="modalForm" @ok="modalFormOk"></base-mail-log-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BaseMailLogModal from './modules/BaseMailLogModal'

  export default {
    name: 'BaseMailLogList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      BaseMailLogModal
    },
    data () {
      return {
        description: '邮箱日志管理页面',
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
            title:'分组定义',
            align:"center",
            dataIndex: 'configGroup'
          },
          {
            title:'收件邮箱',
            align:"center",
            dataIndex: 'recMail'
          },
          {
            title:'发件邮箱',
            align:"center",
            dataIndex: 'sendMail'
          },
          {
            title:'邮件主题',
            align:"center",
            dataIndex: 'mailTitle'
          },
          {
            title:'接收时间',
            align:"center",
            dataIndex: 'recTime'
          },
          {
            title:'邮件正文',
            align:"center",
            dataIndex: 'mailContent'
          },
          {
            title:'邮件附件',
            align:"center",
            dataIndex: 'mailAttach'
          },
          {
            title:'邮件ID',
            align:"center",
            dataIndex: 'mailId'
          },
          {
            title:'是否已经读取',
            align:"center",
            dataIndex: 'isRead'
          },
          {
            title:'读取时间',
            align:"center",
            dataIndex: 'readTime'
          },
          {
            title:'读取耗时',
            align:"center",
            dataIndex: 'readTotal'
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
          list: "/base/baseMailLog/list",
          delete: "/base/baseMailLog/delete",
          deleteBatch: "/base/baseMailLog/deleteBatch",
          exportXlsUrl: "/base/baseMailLog/exportXls",
          importExcelUrl: "base/baseMailLog/importExcel",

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
        fieldList.push({type:'string',value:'configGroup',text:'分组定义',dictCode:''})
        fieldList.push({type:'string',value:'recMail',text:'收件邮箱',dictCode:''})
        fieldList.push({type:'string',value:'sendMail',text:'发件邮箱',dictCode:''})
        fieldList.push({type:'string',value:'mailTitle',text:'邮件主题',dictCode:''})
        fieldList.push({type:'datetime',value:'recTime',text:'接收时间'})
        fieldList.push({type:'string',value:'mailContent',text:'邮件正文',dictCode:''})
        fieldList.push({type:'string',value:'mailAttach',text:'邮件附件',dictCode:''})
        fieldList.push({type:'string',value:'mailId',text:'邮件ID',dictCode:''})
        fieldList.push({type:'string',value:'isRead',text:'是否已经读取',dictCode:''})
        fieldList.push({type:'datetime',value:'readTime',text:'读取时间'})
        fieldList.push({type:'string',value:'readTotal',text:'读取耗时',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>

