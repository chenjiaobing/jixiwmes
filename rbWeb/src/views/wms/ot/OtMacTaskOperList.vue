<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('处理单号')">
              <a-input :placeholder="$t('请输入处理单号')" v-model="queryParam.operTaskNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('处理子单号')">
              <a-input :placeholder="$t('请输入处理子单号')" v-model="queryParam.operITaskNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('项目类型')">
              <!-- <j-popup :placeholder="$t('请选择项目类型')" v-model="queryParam.itemTypeNo" code="ot_mac_oper_item" org-fields="item_type_no,item_type_name" dest-fields="itemTypeNo,itemTypeName" :field="getPopupField('itemTypeNo,itemTypeName')" :multi="true"/> -->
              <a-input :placeholder="$t('请输入项目类型')" v-model="queryParam.itemTypeNo"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('项目名称')">
                <a-input :placeholder="$t('请输入项目名称')" v-model="queryParam.itemTypeName"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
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
      <a-button @click="handleAdd" v-has="'admin:sbwxclAdd'" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" v-has="'admin:sbwxclExp'" icon="download" @click="handleExportXls('设备任务处理')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" v-has="'admin:sbwxclImp'" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> {{$t('批量操作')}} <a-icon type="down" /></a-button>
      </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:sbwxclClear'" >{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="OtMacTaskOperList"
        ref="table"
        size="middle"

        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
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
            v-has="'admin:sbwxclDwLoad'">
            {{ $t('下载') }}
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)" v-has="'admin:sbwxclEdit'">{{ $t('编辑') }}</a>

          <a-divider type="vertical" v-has="'admin:sbwxclEdit'"/>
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
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm> -->
        </span>

      </e-table>
    </div>

    <ot-mac-task-oper-modal ref="modalForm" @ok="modalFormOk"></ot-mac-task-oper-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OtMacTaskOperModal from './modules/OtMacTaskOperModal'

  export default {
    name: 'OtMacTaskOperList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      OtMacTaskOperModal
    },
    data () {
      return {
        description: '设备任务处理管理页面',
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
            title: this.$t('处理单号'),
            align: 'center',
            dataIndex: 'operTaskNo'
          },
          {
            title: this.$t('处理子单号'),
            align: 'center',
            dataIndex: 'operITaskNo'
          },
          {
            title: this.$t('项目类型'),
            align: 'center',
            dataIndex: 'itemTypeNo'
          },
          {
            title: this.$t('项目名称'),
            align: 'center',
            dataIndex: 'itemTypeName'
          },
          {
            title: this.$t('项目费用'),
            align: 'center',
            dataIndex: 'itemTypeCost'
          },
          {
            title: this.$t('任务单号'),
            align: 'center',
            dataIndex: 'taskNo'
          },
          {
            title: this.$t('任务类型'),
            align: 'center',
            dataIndex: 'taskType_dictText'
          },
          {
            title: this.$t('子任务单号'),
            align: 'center',
            dataIndex: 'itemTaskNo'
          },
          {
            title: this.$t('子任务类型'),
            align: 'center',
            dataIndex: 'itemTaskType_dictText'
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
          },
          {
            title: this.$t('图片'),
            align: 'center',
            dataIndex: 'attr1',
            scopedSlots: { customRender: 'imgSlot' }
          }
        ],
        url: {
          list: '/ot/otMacTaskOper/list',
          delete: '/ot/otMacTaskOper/delete',
          deleteBatch: '/ot/otMacTaskOper/deleteBatch',
          exportXlsUrl: '/ot/otMacTaskOper/exportXls',
          importExcelUrl: 'ot/otMacTaskOper/importExcel'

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
        fieldList.push({ type: 'string', value: 'operTaskNo', text: '处理单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'operITaskNo', text: '处理子单号', dictCode: '' })
        fieldList.push({ type: 'popup', value: 'itemTypeNo', text: '项目类型', popup: { code: 'ot_mac_oper_item', field: 'item_type_no', orgFields: 'item_type_no', destFields: 'itemTypeNo' } })
        fieldList.push({ type: 'string', value: 'itemTypeName', text: '项目名称', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'itemTypeCost', text: '项目费用', dictCode: '' })
        fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
        fieldList.push({ type: 'string', value: 'taskNo', text: '任务单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'taskType', text: '任务类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'itemTaskNo', text: '子任务单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'itemTaskType', text: '子任务类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'attr1', text: '图片', dictCode: '' })
        this.superFieldList = fieldList
      },
      handleEdit: function (record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = '编辑'
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.getFlagInfo = true
    }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
