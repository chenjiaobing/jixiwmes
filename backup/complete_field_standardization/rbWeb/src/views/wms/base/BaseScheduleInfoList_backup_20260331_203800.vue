<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="仓库代码">
              <a-input placeholder="请输入仓库代码" v-model="queryParam.whNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="员工编号">
              <a-input placeholder="请输入员工编号" v-model="queryParam.userNo"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="操作人">
                <a-input placeholder="请输入操作人" v-model="queryParam.userName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="员工技能">
                <a-input placeholder="请输入员工技能" v-model="queryParam.userSkill"></a-input>
              </a-form-item>
            </a-col>
          </template>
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
      <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('工厂日历排班表')">{{$t('导出')}}</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>

      <e-table headingCode="BaseScheduleInfoList"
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
          </a-dropdown>
        </span>

      </e-table>
    </div>

    <base-schedule-info-modal ref="modalForm" @ok="modalFormOk"></base-schedule-info-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BaseScheduleInfoModal from './modules/BaseScheduleInfoModal'

  export default {
    name: 'BaseScheduleInfoList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      BaseScheduleIn
      OperateGuidance,
    },
    data () {
      return {
        description: '工厂日历排班表管理页面',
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
            title:'仓库代码',
            align:"center",
            dataIndex: 'whNo'
          },
          {
            title:'员工编号',
            align:"center",
            dataIndex: 'userNo'
          },
          {
            title:'操作人',
            align:"center",
            dataIndex: 'userName'
          },
          {
            title:'员工技能',
            align:"center",
            dataIndex: 'userSkill'
          },
          {
            title:'员工部门',
            align:"center",
            dataIndex: 'orgCode'
          },
          {
            title:'员工操作优先级',
            align:"center",
            dataIndex: 'priority'
          },
          {
            title:'员工关联物料用途',
            align:"center",
            dataIndex: 'groupType'
          },
          {
            title:'排班日期',
            align:"center",
            dataIndex: 'planDate'
          },
          {
            title:'排班时间(json)',
            align:"center",
            dataIndex: 'planDateTime'
          },
          {
            title:'已占用时间(分钟)',
            align:"center",
            dataIndex: 'occupyTime'
          },
          {
            title:'空闲时间(分钟)',
            align:"center",
            dataIndex: 'freeTime'
          },
          {
            title:'是否休息',
            align:"center",
            dataIndex: 'isRest'
          },
          {
            title:'关联id',
            align:"center",
            dataIndex: 'linkId'
          },
          {
            title:'行项目号',
            align:"center",
            dataIndex: 'lineItemNo'
          },
          {
            title:'备用字段',
            align:"center",
            dataIndex: 'attr1'
          },
          {
            title:'备用字段',
            align:"center",
            dataIndex: 'attr2'
          },
          {
            title:'备用字段',
            align:"center",
            dataIndex: 'attr3'
          },
          {
            title:'备用字段',
            align:"center",
            dataIndex: 'attr4'
          },
          {
            title:'备用字段',
            align:"center",
            dataIndex: 'attr5'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            fixed:"right",

            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/base/baseScheduleInfo/list",
          delete: "/base/baseScheduleInfo/delete",
          deleteBatch: "/base/baseScheduleInfo/deleteBatch",
          exportXlsUrl: "/base/baseScheduleInfo/exportXls",
          importExcelUrl: "base/baseScheduleInfo/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BASE_BASESCHEDULEINFOLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\base\BaseScheduleInfoList.vue').then((res) => {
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
        fieldList.push({type:'string',value:'whNo',text:'仓库代码',dictCode:''})
        fieldList.push({type:'string',value:'userNo',text:'员工编号',dictCode:''})
        fieldList.push({type:'string',value:'userName',text:'操作人',dictCode:''})
        fieldList.push({type:'string',value:'userSkill',text:'员工技能',dictCode:''})
        fieldList.push({type:'string',value:'orgCode',text:'员工部门',dictCode:''})
        fieldList.push({type:'int',value:'priority',text:'员工操作优先级',dictCode:''})
        fieldList.push({type:'string',value:'groupType',text:'员工关联物料用途',dictCode:''})
        fieldList.push({type:'datetime',value:'planDate',text:'排班日期'})
        fieldList.push({type:'Text',value:'planDateTime',text:'排班时间(json)',dictCode:''})
        fieldList.push({type:'int',value:'occupyTime',text:'已占用时间(分钟)',dictCode:''})
        fieldList.push({type:'int',value:'freeTime',text:'空闲时间(分钟)',dictCode:''})
        fieldList.push({type:'string',value:'isRest',text:'是否休息',dictCode:''})
        fieldList.push({type:'string',value:'linkId',text:'关联id',dictCode:''})
        fieldList.push({type:'string',value:'lineItemNo',text:'行项目号',dictCode:''})
        fieldList.push({type:'string',value:'attr1',text:'备用字段',dictCode:''})
        fieldList.push({type:'string',value:'attr2',text:'备用字段',dictCode:''})
        fieldList.push({type:'string',value:'attr3',text:'备用字段',dictCode:''})
        fieldList.push({type:'string',value:'attr4',text:'备用字段',dictCode:''})
        fieldList.push({type:'string',value:'attr5',text:'备用字段',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>