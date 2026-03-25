<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('任务类型')">
              <a-input :placeholder="$t('请输入任务类型')" v-model="queryParam.taskType"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('任务类型描述')">
              <a-input :placeholder="$t('请输入任务类型描述')" v-model="queryParam.taskDesc"></a-input>
            </a-form-item>
          </a-col>
          <template>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('稽核编码')">
                <a-input :placeholder="$t('请输入稽核编码')" v-model="queryParam.recheckNo"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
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
      <a-button @click="handleAdd" v-has="'admin:jhbmAdd'" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" v-has="'admin:jhbmExp'" icon="download" @click="handleExportXls('稽核编码表')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" v-has="'admin:jhbmImp'" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{ $t('删除') }}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px" v-has="'admin:jhbmPlOp'" > {{ $t('批量操作') }} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:jhbmClear'">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="OtRecheckItemList"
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
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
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
            v-has="'admin:jhbmDwLoad'">
            {{ $t('下载') }}
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)" v-has="'admin:jhbmEdit'">{{ $t('编辑') }}</a>

          <a-divider type="vertical" v-has="'admin:jhbmEdit'"/>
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
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" v-has="'admin:jhbmDel'"/>
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a v-has="'admin:jhbmDel'">{{ $t('删除') }}</a>
          </a-popconfirm>
        </span>

      </e-table>
    </div>

    <ot-recheck-item-modal ref="modalForm" @ok="modalFormOk"></ot-recheck-item-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OtRecheckItemModal from './modules/OtRecheckItemModal'

  export default {
    name: 'OtRecheckItemList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      OtRecheckItemModal
    },
    data () {
      return {
        description: '稽核编码表管理页面',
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
            title: this.$t('任务类型'),
            align: 'center',
            dataIndex: 'taskType'
          },
          {
            title: this.$t('任务类型描述'),
            align: 'center',
            dataIndex: 'taskDesc'
          },
          {
            title: this.$t('稽核编码'),
            align: 'center',
            dataIndex: 'recheckNo'
          },
          {
            title: this.$t('稽核描述'),
            align: 'center',
            dataIndex: 'recheckDesc'
          },
          {
            title: this.$t('稽核备注'),
            align: 'center',
            dataIndex: 'recheckRemark'
          },
          {
            title: this.$t('创建人'),
            align: 'center',
            dataIndex: 'createBy_dictText'
          },
          {
            title: this.$t('创建日期'),
            align: 'center',
            dataIndex: 'createTime'
          }
        ],
        url: {
          list: '/ot/otRecheckItem/list',
          delete: '/ot/otRecheckItem/delete',
          deleteBatch: '/ot/otRecheckItem/deleteBatch',
          exportXlsUrl: '/ot/otRecheckItem/exportXls',
          importExcelUrl: 'ot/otRecheckItem/importExcel'

        },
        dictOptions: {},
        superFieldList: []
      }
    },
    created() {
    this.getSuperFieldList()
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
      }
    },
    methods: {
      initDictConfig() {
      },
      getSuperFieldList() {
        const fieldList = []
        fieldList.push({ type: 'string', value: 'taskType', text: '任务类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'taskDesc', text: '任务类型描述', dictCode: '' })
        fieldList.push({ type: 'string', value: 'recheckNo', text: '稽核编码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'recheckDesc', text: '稽核描述', dictCode: '' })
        fieldList.push({ type: 'string', value: 'recheckRemark', text: '稽核备注', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
