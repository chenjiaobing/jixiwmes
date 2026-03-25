<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('模板编号')">
              <a-input :placeholder="$t('请输入模板编号')" v-model="queryParam.tempNo"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('模板名称')">
              <a-input :placeholder="$t('请输入模板名称')" v-model="queryParam.tempName"></a-input>
            </a-form-item>
          </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('模板类型')">
              <a-input :placeholder="$t('请输入模板类型')" v-model="queryParam.tempType"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus"></template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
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
      <a-button type="primary" icon="download" @click="handleExportXls('print_temp')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />{{ $t('删除') }}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px">{{ $t('批量操作') }} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{
          selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="PrintTempList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;" />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            {{ $t('下载') }}
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
          <a-divider type="vertical" />
          <a @click="reformatTemplate(record)">{{ $t('调整模板格式') }}</a>
          <a-divider type="vertical" />

          <a-dropdown>
            <a class="ant-dropdown-link">{{ $t('更多') }} <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{ $t('删除') }}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </e-table>
    </div>
    <PrintLable ref="PrintLable" />
    <PrintNotice ref="PrintNotice" />
    <print-temp-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>

import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import PrintTempModal from './modules/PrintTempModal'
import PrintLable from '@/components/PrintConfiguration/PrintLable.vue'
import PrintNotice from '@/components/PrintConfiguration/PrintNotice.vue'
import '@/assets/less/TableExpand.less'

export default {
  name: 'PrintTempList',
  mixins: [JeecgListMixin],
  components: {
    PrintTempModal,
    PrintLable,
    PrintNotice
  },
  data() {
    return {
      description: 'print_temp管理页面',
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          }
        },
        {
          title: this.$t('模板编号'),
          align: 'center',
          dataIndex: 'tempNo'
        },
        {
          title: this.$t('模板名称'),
          align: 'center',
          dataIndex: 'tempName'
        },
        {
          title: this.$t('模板类型'),
          align: 'center',
          dataIndex: 'tempType'
        },
        {
          title: this.$t('前端或后台'),
          align: 'center',
          dataIndex: 'serverClient'
        },
        {
          title: this.$t('模板附件'),
          align: 'center',
          dataIndex: 'tempAtta'
        },
        {
          title: this.$t('主表SQL'),
          align: 'center',
          dataIndex: 'dataApi',
          customCell: () => {
            return {
              style: {
                width: '100px',
                overflow: 'hidden',
                whiteSpace: 'nowrap',
                textOverflow: 'ellipsis',
                cursor: 'pointer'
              }
            }
          },
          customRender: (text, record) => (
            <a-tooltip placement="topLeft" title={text}>
              {text ? (text.length > 10 ? text.substring(0, 10) + '...' : text) : ''}
            </a-tooltip>
          )
        },
        {
          title: this.$t('模板数据'),
          align: 'center',
          dataIndex: 'tempData',
          customCell: () => {
            return {
              style: {
                width: '100px',
                overflow: 'hidden',
                whiteSpace: 'nowrap',
                textOverflow: 'ellipsis',
                cursor: 'pointer'
              }
            }
          },
          customRender: (text, record) => (
            <a-tooltip placement="topLeft" title={text}>
              {text ? (text.length > 10 ? text.substring(0, 10) + '...' : text) : ''}
            </a-tooltip>
          )
        },
        {
          title: this.$t('子表SQL'),
          align: 'center',
          dataIndex: 'dataApiDetails',
          customCell: () => {
            return {
              style: {
                width: '100px',
                overflow: 'hidden',
                whiteSpace: 'nowrap',
                textOverflow: 'ellipsis',
                cursor: 'pointer'
              }
            }
          },
          customRender: (text, record) => (
            <a-tooltip placement="topLeft" title={text}>
              {text ? (text.length > 10 ? text.substring(0, 10) + '...' : text) : ''}
            </a-tooltip>
          )
        },
        {
          title: this.$t('主表参数1'),
          align: 'center',
          dataIndex: 'param1'
        },
        {
          title: this.$t('主表参数2'),
          align: 'center',
          dataIndex: 'param2'
        },
        {
          title: this.$t('主表参数3'),
          align: 'center',
          dataIndex: 'param3'
        },
        {
          title: this.$t('主表参数4'),
          align: 'center',
          dataIndex: 'param4'
        },
        {
          title: this.$t('主表参数5'),
          align: 'center',
          dataIndex: 'param5'
        },
        {
          title: this.$t('子表参数6'),
          align: 'center',
          dataIndex: 'param6'
        },
        {
          title: this.$t('子表参数7'),
          align: 'center',
          dataIndex: 'param7'
        },
        {
          title: this.$t('子表参数8'),
          align: 'center',
          dataIndex: 'param8'
        },
        {
          title: this.$t('子表参数9'),
          align: 'center',
          dataIndex: 'param9'
        },
        {
          title: this.$t('子表参数10'),
          align: 'center',
          dataIndex: 'param10'
        },
        {
          title: this.$t('末尾SQL'),
          align: 'center',
          dataIndex: 'endsql'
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
        list: '/print/printTemp/list',
        delete: '/print/printTemp/delete',
        deleteBatch: '/print/printTemp/deleteBatch',
        exportXlsUrl: '/print/printTemp/exportXls',
        importExcelUrl: 'print/printTemp/importExcel'

      },
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    reformatTemplate(e) {
      console.log(283, e.tempType)
      if (e.tempType === '2') {
        this.$refs.PrintNotice.open(e)
      } else {
        this.$refs.PrintLable.open(e)
      }
    },
    initDictConfig() {
    },
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'tempNo', text: '模板编号', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'tempName', text: '模板名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'tempType', text: '模板类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'serverClient', text: '前端或后台', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'tempAtta', text: '模板附件', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'dataApi', text: '数据API', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'tempData', text: '模板数据', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
