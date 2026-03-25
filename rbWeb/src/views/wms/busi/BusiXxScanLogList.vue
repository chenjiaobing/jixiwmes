<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="创建日期">
              <j-date :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择创建日期" v-model="queryParam.createTime"></j-date>
            </a-form-item>
          </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('扫描类型')">
              <a-input :placeholder="$t('请输入扫描类型')" v-model="queryParam.scanType_dictText"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('载具码')">
              <a-input :placeholder="$t('请输入载具码')" v-model="queryParam.stackNo"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('vin')">
                <a-input :placeholder="$t('请输入vin')" v-model="queryParam.vin"></a-input>
              </a-form-item>
            </a-col> -->
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('仓位')">
                <a-input :placeholder="$t('请输入仓位')" v-model="queryParam.binNo"></a-input>
              </a-form-item>
            </a-col> -->
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('下线数量')">
                <a-input :placeholder="$t('请输入下线数量')" v-model="queryParam.num"></a-input>
              </a-form-item>
            </a-col> -->
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item ::label="$$t('t')('关联单号')">
                <a-input :placeholder="$t('请输入关联单号')" v-model="queryParam.linkNo"></a-input>
              </a-form-item>
            </a-col> -->
          <!-- <template v-if="toggleSearchStatus"> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('加工编号')">
              <a-input :placeholder="$t('请输入加工编号')" v-model="queryParam.workNo"></a-input>
            </a-form-item>
          </a-col>
          <!-- </template> -->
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
      <!-- <a-button @click="handleAdd" type="primary" icon="plus" v-has="'admin:xxsmAdd'">新增</a-button> -->
      <a-button type="primary" icon="download" v-has="'admin:xxsmExp'" @click="handleExportXls('加工下线扫描表')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import" v-has="'admin:xxsmImp'">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px" v-has="'admin:xxsmPlOp'"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:xxsmClear'">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BusiXxScanLogList"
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
            v-has="'admin:xxsmDwLoad'">
            {{ $t('下载') }}
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <!-- <a @click="handleEdit(record)" v-has="'admin:xxsmEdit'">{{$t('编辑')}}</a> -->

          <!-- <a-divider type="vertical" /> -->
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
          <!-- <a-divider type="vertical" v-has="'admin:xxsmDel'"/>
           <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
              <a v-has="'admin:xxsmDel'">{{$t('删除')}}</a>
          </a-popconfirm> -->
        </span>
      </e-table>
    </div>

    <busi-xx-scan-log-modal ref="modalForm" @ok="modalFormOk"></busi-xx-scan-log-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BusiXxScanLogModal from './modules/BusiXxScanLogModal'

  export default {
    name: 'BusiXxScanLogList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      BusiXxScanLogModal
    },
    data () {
      return {
        description: '下线扫描表管理页面',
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
            title: this.$t('创建日期'),
            align: 'center',
            dataIndex: 'createTime'
          },
          {
            title: this.$t('创建人'),
            align: 'center',
            dataIndex: 'createBy_dictText'
          },
          {
            title: this.$t('扫描类型'),
            align: 'center',
            dataIndex: 'scanType_dictText'
          },
          {
            title: this.$t('盛具编码'),
            align: 'center',
            dataIndex: 'stackNo'
          },
          {
            title: this.$t('物料件号'),
            align: 'center',
            dataIndex: 'vin'
          },
          {
            title: this.$t('仓位'),
            align: 'center',
            dataIndex: 'binNo'
          },
          {
            title: this.$t('加工编号'),
            align: 'center',
            dataIndex: 'workNo'
          },
          {
            title: this.$t('下线数量'),
            align: 'center',
            dataIndex: 'num'
          },
          {
            title: this.$t('关联单号'),
            align: 'center',
            dataIndex: 'linkNo'
          },
          {
            title: this.$t('关联类型'),
            align: 'center',
            dataIndex: 'linkType_dictText'
          },
          {
            title: this.$t('关联行项目号'),
            align: 'center',
            dataIndex: 'linkLineItemNo'
          },
          {
            title: this.$t('备注'),
            align: 'center',
            dataIndex: 'remark'
          }
        ],
        url: {
          list: '/busi/busiXxScanLog/list',
          delete: '/busi/busiXxScanLog/delete',
          deleteBatch: '/busi/busiXxScanLog/deleteBatch',
          exportXlsUrl: '/busi/busiXxScanLog/exportXls',
          importExcelUrl: 'busi/busiXxScanLog/importExcel'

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
        fieldList.push({ type: 'datetime', value: 'createTime', text: '创建日期' })
        fieldList.push({ type: 'string', value: 'scanType', text: '扫描类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'stackNo', text: '盛具编码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'vin', text: '物料件号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'binNo', text: '仓位', dictCode: '' })
        fieldList.push({ type: 'string', value: 'num', text: '下线数量', dictCode: '' })
        fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'linkLineItemNo', text: '关联行项目号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'workNo', text: '加工编号', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
