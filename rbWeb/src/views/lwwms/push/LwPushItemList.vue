<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="过账日期">
              <a-input placeholder="请输入过账日期" v-model="queryParam.budat"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="凭证日期">
              <a-input placeholder="请输入凭证日期" v-model="queryParam.bldat"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="项目号">
                <a-input placeholder="请输入项目号" v-model="queryParam.zeile"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="移动类型">
                <a-input placeholder="请输入移动类型" v-model="queryParam.bwart"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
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
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('数据推送表')">导出</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <e-table
        headingCode="LwPushItemList"
        ref="table"
        size="middle"
        :scroll="{x:true}"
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
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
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
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">详情</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </e-table>
    </div>

    <lw-push-item-modal ref="modalForm" @ok="modalFormOk"></lw-push-item-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import LwPushItemModal from './modules/LwPushItemModal'

  export default {
    name: 'LwPushItemList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      LwPushItemModal
    },
    data () {
      return {
        description: '数据推送表管理页面',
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
            title: '识别码',
            align: 'center',
            dataIndex: 'smCode'
          },
          {
            title: '功能码',
            align: 'center',
            dataIndex: 'gmCode'
          },
          {
            title: '过账日期',
            align: 'center',
            dataIndex: 'budat'
          },
          {
            title: '凭证日期',
            align: 'center',
            dataIndex: 'bldat'
          },
          {
            title: '项目号',
            align: 'center',
            dataIndex: 'zeile'
          },
          {
            title: '移动类型',
            align: 'center',
            dataIndex: 'bwart'
          },
          {
            title: '移动标识',
            align: 'center',
            dataIndex: 'kzbew'
          },
          {
            title: '物料编号',
            align: 'center',
            dataIndex: 'matnr'
          },
          {
            title: '工厂',
            align: 'center',
            dataIndex: 'werks'
          },
          {
            title: '存储地点',
            align: 'center',
            dataIndex: 'lgort'
          },
          {
            title: '基本数量',
            align: 'center',
            dataIndex: 'menge'
          },
          {
            title: '单位',
            align: 'center',
            dataIndex: 'meins'
          },
          {
            title: '特殊库存标识',
            align: 'center',
            dataIndex: 'sobkz'
          },
          {
            title: '采购订单号',
            align: 'center',
            dataIndex: 'ebeln'
          },
          {
            title: '采购订单行号',
            align: 'center',
            dataIndex: 'ebelp'
          },
          {
            title: '生产订单号',
            align: 'center',
            dataIndex: 'procode'
          },
          {
            title: '生产订单行项目',
            align: 'center',
            dataIndex: 'proline'
          },
          {
            title: '订单编号',
            align: 'center',
            dataIndex: 'aufnr'
          },
          {
            title: '预留',
            align: 'center',
            dataIndex: 'rsnum'
          },
          {
            title: '预留行',
            align: 'center',
            dataIndex: 'rspos'
          },
          {
            title: 'SRM单号',
            align: 'center',
            dataIndex: 'srmdh'
          },
          {
            title: '成本中心',
            align: 'center',
            dataIndex: 'kostl'
          },
          {
            title: '收货/发货库存地点',
            align: 'center',
            dataIndex: 'umlgo'
          },
          {
            title: '状态',
            align: 'center',
            dataIndex: 'pushstatus'
          },
          {
            title: '回传信息',
            align: 'center',
            dataIndex: 'backmes'
          },
          {
            title: '回传状态',
            align: 'center',
            dataIndex: 'backstatus'
          },
          {
            title: '回传物料凭证',
            align: 'center',
            dataIndex: 'backwlpz'
          },
          {
            title: '回传年份',
            align: 'center',
            dataIndex: 'backyear'
          },
          {
            title: '类型',
            align: 'center',
            dataIndex: 'type'
          },
          {
            title: '系统',
            align: 'center',
            dataIndex: 'system'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align: 'center',
            fixed: 'right',
            width: 147,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: '/push/lwPushItem/list',
          delete: '/push/lwPushItem/delete',
          deleteBatch: '/push/lwPushItem/deleteBatch',
          exportXlsUrl: '/push/lwPushItem/exportXls',
          importExcelUrl: 'push/lwPushItem/importExcel'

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
        fieldList.push({ type: 'string', value: 'smCode', text: '识别码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'gmCode', text: '功能码', dictCode: '' })
        fieldList.push({ type: 'string', value: 'budat', text: '过账日期', dictCode: '' })
        fieldList.push({ type: 'string', value: 'bldat', text: '凭证日期', dictCode: '' })
        fieldList.push({ type: 'string', value: 'zeile', text: '项目号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'bwart', text: '移动类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'kzbew', text: '移动标识', dictCode: '' })
        fieldList.push({ type: 'string', value: 'matnr', text: '物料编号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'werks', text: '工厂', dictCode: '' })
        fieldList.push({ type: 'string', value: 'lgort', text: '存储地点', dictCode: '' })
        fieldList.push({ type: 'string', value: 'menge', text: '基本数量', dictCode: '' })
        fieldList.push({ type: 'string', value: 'meins', text: '单位', dictCode: '' })
        fieldList.push({ type: 'string', value: 'sobkz', text: '特殊库存标识', dictCode: '' })
        fieldList.push({ type: 'string', value: 'ebeln', text: '采购订单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'ebelp', text: '采购订单行号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'procode', text: '生产订单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'proline', text: '生产订单行项目', dictCode: '' })
        fieldList.push({ type: 'string', value: 'aufnr', text: '订单编号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'rsnum', text: '预留', dictCode: '' })
        fieldList.push({ type: 'string', value: 'rspos', text: '预留行', dictCode: '' })
        fieldList.push({ type: 'string', value: 'srmdh', text: 'SRM单号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'kostl', text: '成本中心', dictCode: '' })
        fieldList.push({ type: 'string', value: 'umlgo', text: '收货/发货库存地点', dictCode: '' })
        fieldList.push({ type: 'string', value: 'pushstatus', text: '状态', dictCode: '' })
        fieldList.push({ type: 'string', value: 'backmes', text: '回传信息', dictCode: '' })
        fieldList.push({ type: 'string', value: 'backstatus', text: '回传状态', dictCode: '' })
        fieldList.push({ type: 'string', value: 'backwlpz', text: '回传物料凭证', dictCode: '' })
        fieldList.push({ type: 'string', value: 'backyear', text: '回传年份', dictCode: '' })
        fieldList.push({ type: 'string', value: 'type', text: '类型', dictCode: '' })
        fieldList.push({ type: 'string', value: 'system', text: '系统', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
