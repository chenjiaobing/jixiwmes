<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter="searchQuery">
        <a-row :gutter="24">




  <a-col :xl="6" :lg="7" :md="8" :sm="24">
  <a-form-item :label="$t('越库编号')">
  <a-input v-model="queryParam.yukuNo" :placeholder="$t('请输入越库编号')" />
  </a-form-item>
  </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('越库配置表')">{{$t('导出')}}</a-button>
      <a-upload name="file"
:showUploadList="false"
:multiple="false"
:headers="tokenHeader"
:action="importExcelUrl"
@change="handleImportExcel">
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template v-slot:overlay>
<a-menu >
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
</template>
        <a-button style="margin-left: 8px"> {{$t('批量操作')}} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>

      <e-table headingCode="BaseYukuConfList"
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

        <template v-slot:htmlSlot="text" >
          <div v-html="text"></div>
        </template>
        <template v-slot:imgSlot="text" >
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无图片')}}</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template v-slot:fileSlot="text" >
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

        <template v-slot:action="text, record">
<span  >
          <a @click="handleEdit(record)">{{$t('编辑')}}</a>

          <a-divider type="vertical" />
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
            <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm>
        </span>
</template>

      </e-table>
    </div>

    <base-yuku-conf-modal ref="modalForm" @ok="modalFormOk"></base-yuku-conf-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BaseYukuConfModal from './modules/BaseYukuConfModal'

  export default {
    name: 'BaseYukuConfList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      BaseYukuConfModal
    },
    data () {
      return {
        description: '越库配置表管理页面',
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
          fixed:'left',

            scopedSlots: { customRender: 'action' }
          },
          {
            title: this.$t('越库配置编号'),
            align:"center",
            dataIndex: 'yukuNo'
          },
          {
            title: this.$t('最大临近时间（时）'),
            align:"center",
            dataIndex: 'maxTime'
          },
          {
            title: this.$t('最小临近时间（时）'),
            align:"center",
            dataIndex: 'minTime'
          },
          {
            title: this.$t('优先级'),
            align:"center",
            dataIndex: 'priority'
          },
        ],
        url: {
          list: "/base/baseYukuConf/list",
          delete: "/base/baseYukuConf/delete",
          deleteBatch: "/base/baseYukuConf/deleteBatch",
          exportXlsUrl: "/base/baseYukuConf/exportXls",
          importExcelUrl: "base/baseYukuConf/importExcel",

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
        fieldList.push({type:'string',value:'yukuNo',text:'越库配置编号',dictCode:''})
        fieldList.push({type:'string',value:'maxTime',text:'最大临近时间（时）',dictCode:''})
        fieldList.push({type:'string',value:'minTime',text:'最小临近时间（时）',dictCode:''})
        fieldList.push({type:'string',value:'priority',text:'优先级',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
