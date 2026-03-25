<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('关联单号')">
              <a-input :placeholder="$t('请输入关联单号')" v-model="queryParam.linkNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('资源类型')">
              <a-input :placeholder="$t('请输入资源类型')" v-model="queryParam.resourceType"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('资源编号')">
              <a-input :placeholder="$t('请输入资源编号')" v-model="queryParam.resourseNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="12" :lg="10" :md="12" :sm="24">
            <a-form-item :label="$t('创建时间')">
              <j-date
                :placeholder="$t('请选择开始时间')"
                class="query-group-cust"
                v-model="queryParam.createTime_begin"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                :placeholder="$t('请选择结束时间')"
                class="query-group-cust"
                v-model="queryParam.createTime_end"
              ></j-date>
            </a-form-item>
          </a-col>
          <!-- <template v-if="toggleSearchStatus">
            <a-col :xl="12" :lg="10" :md="12" :sm="24">
              <a-form-item :label="$t('结束时间')">
                <j-date placeholder="请选择开始日期" class="query-group-cust" v-model="queryParam.endTime_begin"></j-date>
                <span class="query-group-split-cust"></span>
                <j-date placeholder="请选择结束日期" class="query-group-cust" v-model="queryParam.endTime_end"></j-date>
              </a-form-item>
            </a-col>
          </template>-->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{ $t('重置') }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button
        type="primary"
        icon="download"
        v-has="'admin:zysyExp'"
        @click="handleExportSetXls('资源使用表')">{{ $t('导出') }}</a-button>
      <!-- @click="handleExportXls('资源使用表')">{{$t('导出')}}</a-button> -->
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <!-- <a-button type="primary" icon="import">{{$t('导入')}}</a-button> -->
      </a-upload>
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
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:zysyClear'">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BusiResourseUseList"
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
        @change="handleTableChange"
        @setChange="handleSetChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
            v-has="'admin:zysyDwLoad'"
          >{{ $t('下载') }}</a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a-popconfirm :title="$t('释放资源?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('释放资源') }}</a>
          </a-popconfirm>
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
          </a-dropdown>-->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm>-->
        </span>
      </e-table>
    </div>

    <busi-resourse-use-modal ref="modalForm" @ok="modalFormOk"></busi-resourse-use-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiResourseUseModal from './modules/BusiResourseUseModal'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
// import {ExportTemplate} from '@/utils/ExportTemplate'
// import {BusiResourseUseLists} from '@/utils/ExportHeader'
// import ExportExcel from '@/utils/setExcel'
export default {
  name: 'BusiResourseUseList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiResourseUseModal,
    OperateGuidance
  },
  data() {
    return {
      description: '资源使用表管理页面',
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
          align: 'center',
          fixed: 'left',
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('资源类型'),
          align: 'center',
          dataIndex: 'resourceType'
        },
        {
          title: this.$t('资源编号'),
          align: 'center',
          dataIndex: 'resourseNo'
        },

        {
          title: this.$t('计划时间'),
          align: 'center',
          dataIndex: 'beginTime'
          // customRender: function(text) {
          //   return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          // }
        },
        // {
        //   title:'结束时间',
        //   align:"center",
        //   dataIndex: 'endTime',
        //   customRender:function (text) {
        //     return !text?"":(text.length>10?text.substr(0,10):text)
        //   }
        // },
        {
          title: this.$t('使用数量'),
          align: 'center',
          dataIndex: 'useNum'
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status_dictText'
        },
        {
          title: this.$t('关联单号'),
          align: 'center',
          dataIndex: 'linkNo'
        },
        // {
        //   title: this.$t('关联类型'),
        //   align: 'center',
        //   dataIndex: 'linkType'
        // },
        {
          title: this.$t('关联行项目号'),
          align: 'center',
          dataIndex: 'linkLineItemNo'
        },
        {
            title: this.$t('占用人员'),
            align: 'center',
            dataIndex: 'createBy_dictText'
          },
          {
            title: this.$t('占用日期'),
            align: 'center',
            dataIndex: 'createTime'
          },
          {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        }
      ],
      url: {
        list: '/busi/busiResourseUse/list',
        delete: '/busi/busiResourseUse/delete',
        deleteBatch: '/busi/busiResourseUse/deleteBatch',
        exportXlsUrl: '/busi/busiResourseUse/exportXls',
        importExcelUrl: 'busi/busiResourseUse/importExcel'
      },
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiResourseUseList').then(res => {
      // console.log(res,'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    // handleExportSetXls(e){
    //   console.log(this.queryParam,'---');
    //   this.getIdExportXls(e)
    // },
    // handleSetChange(e){
    //   let arr = JSON.parse(JSON.stringify(e))
    //   this.selectExcel = []
    //   arr.shift()
    //   arr.forEach((item) => {
    //         this.selectExcel.push({ header: item.title,key:item.dataIndex})
    //   })
    // },
    initDictConfig() {},
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'resourceType', text: '资源类型', dictCode: '' })
      fieldList.push({ type: 'date', value: 'beginTime', text: '开始时间' })
      fieldList.push({ type: 'date', value: 'endTime', text: '结束时间' })
      fieldList.push({ type: 'BigDecimal', value: 'useNum', text: '使用数量', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkLineItemNo', text: '关联行项目号', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
