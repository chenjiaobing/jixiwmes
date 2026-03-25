<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('用户')">
              <a-input :placeholder="$t('请输入用户')" v-model="queryParam.printUser"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('模块编号')">
              <a-input :placeholder="$t('请输入模块编号')" v-model="queryParam.funModule"></a-input>
            </a-form-item>
          </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置')
              }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' )}}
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
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button> -->
      <a-button type="primary" icon="download" @click="handleExportXls('打印日志')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <!-- <a-button type="primary" icon="import">{{$t('导入')}}</a-button> -->
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{
          selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="PrintLogList"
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
          <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->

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
          <a-divider type="vertical" />
          <a @click="ZPLPrintPreviewclick(record)">{{ $t('预览') }}</a>
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm> -->
        </span>

      </e-table>
    </div>

    <input type="text" v-model="zplCode" placeholder="Enter ZPL code here...">
    <button @click="preview">Preview</button>
    <img :src="previewImage" alt="Print preview" v-if="previewImage">
    <print-log-modal ref="modalForm" @ok="modalFormOk"></print-log-modal>
    <ZPLPrintPreview ref="ZPLPrintPreview" @ok="modalFormOk"></ZPLPrintPreview>
  </a-card>
</template>

<script>

import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import PrintLogModal from './modules/PrintLogModal'
import ZPLPrintPreview from './modules/ZPLPrintPreview'

// import zplImage from 'zpl-image';
export default {
  name: 'PrintLogList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    PrintLogModal,
    ZPLPrintPreview
  },
  data() {
    return {
      description: '打印日志管理页面',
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
          title: this.$t('用户'),
          align: 'center',
          dataIndex: 'printUser'
        },
        {
          title: this.$t('模板编号'),
          align: 'center',
          dataIndex: 'tempNo'
        },
        {
          title: this.$t('打印份数'),
          align: 'center',
          dataIndex: 'printCopy'
        },
        {
          title: this.$t('打印时间'),
          align: 'center',
          dataIndex: 'printTime'
        },
        {
          title: this.$t('打印状态'),
          align: 'center',
          dataIndex: 'printStatus'
        },
        {
          title: this.$t('打印地址'),
          align: 'center',
          dataIndex: 'prtintUrl'
        },
        {
          title: this.$t('数据JSON'),
          align: 'center',
          width: 150,
          dataIndex: 'printData',
          customCell: () => {
            return {
              style: {
                width: '200px',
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
          title: this.$t('重打标识'),
          align: 'center',
          dataIndex: 'printCopyFlag'
        }
      ],
      url: {
        list: '/print/printLog/list',
        delete: '/print/printLog/delete',
        deleteBatch: '/print/printLog/deleteBatch',
        exportXlsUrl: '/print/printLog/exportXls',
        importExcelUrl: 'print/printLog/importExcel'
      },
      dictOptions: {},
      superFieldList: [],
      zplCode: '',
      previewImage: ''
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
    async preview() {
      try {
        console.log(zplImage)
        const imageBuffer = await render(this.zplCode)
        this.previewImage = URL.createObjectURL(new Blob([imageBuffer], { type: 'image/png' }))
      } catch (error) {
        console.error(error)
      }
    },
    ZPLPrintPreviewclick(e) {
      this.URL = 'https://api.labelary.com/v1/printers/8dpmm/labels/4x6/0/' + e.printData
      window.open(this.URL, '_blank')
    },
    initDictConfig() {
    },
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'printUser', text: '用户', dictCode: '' })
      fieldList.push({ type: 'string', value: 'tempNo', text: '模板编号', dictCode: '' })
      fieldList.push({ type: 'int', value: 'printCopy', text: '打印份数', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'printTime', text: '打印时间' })
      fieldList.push({ type: 'string', value: 'printStatus', text: '打印状态', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'prtintUrl', text: '打印地址', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'printData', text: '数据JSON', dictCode: '' })
      fieldList.push({ type: 'string', value: 'printCopyFlag', text: '重打标识', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
