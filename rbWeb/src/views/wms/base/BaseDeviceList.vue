<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('设备编号')">
              <a-input :placeholder="$t('请输入设备编号')" v-model="queryParam.macNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('设备名称')">
              <a-input :placeholder="$t('请输入设备名称')" v-model="queryParam.macName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('设备类型')">
              <a-input :placeholder="$t('请输入设备类型')" v-model="queryParam.macType"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('设备用途')">
                <a-input :placeholder="$t('请输入设备用途')" v-model="queryParam.macUse"></a-input>
              </a-form-item>
            </a-col> -->
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{ $t('重置') }}</a-button>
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
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('设备管理')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />{{ $t('删除') }}
          </a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px">
          {{ $t('批量操作') }}
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BaseDeviceList"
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
          <a v-else @click="downloadFile(text)" >{{ $t('下载') }}</a>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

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
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </span>
      </e-table>
    </div>

    <base-device-modal ref="modalForm" @ok="modalFormOk"></base-device-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseDeviceModal from './modules/BaseDeviceModal'

export default {
  name: 'BaseDeviceList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BaseDeviceModal
  },
  data() {
    return {
      description: '设备管理管理页面',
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
        // }
        {
          title: this.$t('设备编号'),
          align: 'center',
          dataIndex: 'macNo'
        },
        {
          title: this.$t('设备名称'),
          align: 'center',
          dataIndex: 'macName'
        },
        {
          title: this.$t('设备类型'),
          align: 'center',
          dataIndex: 'macType'
        },
        {
          title: this.$t('设备描述'),
          align: 'center',
          dataIndex: 'macDesc'
        },
        {
          title: this.$t('设备用途'),
          align: 'center',
          dataIndex: 'macUse_dictText'
        },
        {
          title: this.$t('设备价值'),
          align: 'center',
          dataIndex: 'devicePrice'
        },
        {
          title: this.$t('是否有效'),
          align: 'center',
          dataIndex: 'isActive_dictText'
        },
        {
          title: this.$t('责任人'),
          align: 'center',
          dataIndex: 'macCharge'
        },
        {
          title: this.$t('录入时间'),
          align: 'center',
          dataIndex: 'inTime'
          // customRender: function(text) {
          //   return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          // }
        },
        {
          title: this.$t('归属单位'),
          align: 'center',
          dataIndex: 'belongOrg_dictText'
        },
        {
          title: this.$t('购买时间'),
          align: 'center',
          dataIndex: 'buyDate'
        },
        {
          title: this.$t('生命周期(月)'),
          align: 'center',
          dataIndex: 'cycle'
        },
        {
          title: this.$t('使用说明'),
          align: 'center',
          dataIndex: 'useDesc'
        },
        // {
        //   title: this.$t('附件'),
        //   align: 'center',
        //   dataIndex: 'macFileId',
        //   scopedSlots: { customRender: 'fileSlot' }
        // },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: '/base/baseDevice/list',
        delete: '/base/baseDevice/delete',
        deleteBatch: '/base/baseDevice/deleteBatch',
        exportXlsUrl: '/base/baseDevice/exportXls',
        importExcelUrl: 'base/baseDevice/importExcel'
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
    initDictConfig() {},
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'macNo', text: '设备编号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'macName', text: '设备名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'macType', text: '设备类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'macDesc', text: '设备描述', dictCode: '' })
      fieldList.push({ type: 'string', value: 'macUse', text: '设备用途', dictCode: '' })
      fieldList.push({ type: 'string', value: 'devicePrice', text: '设备价值', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isActive', text: '是否有效', dictCode: '' })
      fieldList.push({ type: 'string', value: 'macCharge', text: '责任人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'inTime', text: '录入时间' })
      fieldList.push({ type: 'string', value: 'belongOrg', text: '归属单位', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'useDesc', text: '使用说明', dictCode: '' })
      fieldList.push({ type: 'string', value: 'macFileId', text: '附件', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
