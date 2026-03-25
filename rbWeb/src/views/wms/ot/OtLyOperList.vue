<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('处理建议编码')">
              <a-input :placeholder="$t('请输入处理建议编码')" v-model="queryParam.operNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('处理建议名称')">
              <a-input :placeholder="$t('请输入处理建议名称')" v-model="queryParam.operDesc"></a-input>
            </a-form-item>
          </a-col>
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
      <a-button @click="handleAdd" type="primary" v-has="'admin:cljyAdd'" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" v-has="'admin:cljyExp'" icon="download" @click="handleExportXls('处理建议')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" v-has="'admin:cljyImp'" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{ $t('删除') }}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px" v-has="'admin:cljyPlOp'" > {{ $t('批量操作') }} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:cljyClear'">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="OtLyOperList"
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
            v-has="'admin:cljyDwLoad'">
            {{ $t('下载') }}
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)" v-has="'admin:cljyEdit'">{{ $t('编辑') }}</a>

          <a-divider type="vertical" v-has="'admin:cljyEdit'"/>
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
          <a-divider type="vertical" v-has="'admin:cljyDel'"/>
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a v-has="'admin:cljyDel'">{{ $t('删除') }}</a>
          </a-popconfirm>
        </span>

      </e-table>
    </div>

    <ot-ly-oper-modal ref="modalForm" @ok="modalFormOk"></ot-ly-oper-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OtLyOperModal from './modules/OtLyOperModal'

  export default {
    name: 'OtLyOperList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      OtLyOperModal
    },
    data () {
      return {
        description: '处理建议管理页面',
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
            title: this.$t('处理建议编码'),
            align: 'center',
            dataIndex: 'operNo'
          },
          {
            title: this.$t('处理建议名称'),
            align: 'center',
            dataIndex: 'operDesc'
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
          },
          {
            title: this.$t('备注'),
            align: 'center',
            dataIndex: 'remark'
          }
        ],
        url: {
          list: '/ot/otLyOper/list',
          delete: '/ot/otLyOper/delete',
          deleteBatch: '/ot/otLyOper/deleteBatch',
          exportXlsUrl: '/ot/otLyOper/exportXls',
          importExcelUrl: 'ot/otLyOper/importExcel'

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
        fieldList.push({ type: 'string', value: 'operNo', text: '处理建议编码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'operDesc', text: '处理建议名称', dictCode: '' })
        fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
