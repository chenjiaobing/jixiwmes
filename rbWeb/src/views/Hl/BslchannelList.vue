<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="通道编码">
              <a-input placeholder="请输入通道编码" v-model="queryParam.bslid"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="卷烟编码">
              <a-input placeholder="请输入卷烟编码" v-model="queryParam.productcode"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="卷烟名称">
                <a-input placeholder="请输入卷烟名称" v-model="queryParam.productname"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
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
      <!--      <a-button @click='handleAdd' type='primary' icon='plus'>新增</a-button>-->
      <a-button type="primary" icon="download" @click="handleExportXls('倍速链库存')">导出</a-button>
      <!--      <a-button v-has="'admin:hl'" @click='printBusiStock()'>{{ $t('打印清单') }}</a-button>-->
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a
          style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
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
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;" />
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
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.bslid)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <bslchannel-modal ref="modalForm" @ok="modalFormOk"></bslchannel-modal>
    <print-hl-bslschannel-list ref="printModal"/>
  </a-card>
</template>

<script>

import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BslchannelModal from './modules/BslchannelModal'
import { getAction } from '@api/manage'
import PrintHlBslchannelList from '@views/Hl/modules/PrintHlBslchannelList.vue'
import PrintHlBslschannelList from '@views/Hl/modules/PrintHlBslchannelList.vue'

export default {
  name: 'BslchannelList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    PrintHlBslschannelList,
    BslchannelModal
  },
  data() {
    return {
      description: '倍速链通道管理页面',
      isorter: {
        column: '',
        order: ''
      },
      isAddPoint: false,
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function(t, r, index) {
            return parseInt(index) + 1
          }
        },
        {
          title: '通道编码',
          align: 'center',
          dataIndex: 'bslid'
        },
        {
          title: '卷烟编码',
          align: 'center',
          dataIndex: 'productcode'
        },
        {
          title: '卷烟名称',
          align: 'center',
          dataIndex: 'productname'
        },
        {
          title: '卷烟数量(件)',
          align: 'center',
          dataIndex: 'quantity'
        },
        {
          title: this.$t('库存数量(条)'),
          align: 'center',
          dataIndex: 'stockNum'
        },
        {
          title: this.$t('库存数量(万支)'),
          align: 'center',
          dataIndex: 'wstockNum'
        },
        {
          title: '启用状态',
          align: 'center',
          dataIndex: 'enable_dictText'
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
        list: '/Hl/bslchannel/list',
        delete: '/Hl/bslchannel/delete',
        deleteBatch: '/Hl/bslchannel/deleteBatch',
        exportXlsUrl: '/Hl/bslchannel/exportXls',
        importExcelUrl: 'Hl/bslchannel/importExcel'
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
    printBusiStock() {
      const params = this.getQueryParams()// 查询条件
      getAction(this.url.list, params).then(res => {
        if (res.success) {
          const datas = res.result.records || res.result
          console.log('盘点库存清单：' + JSON.stringify(datas))
          this.$refs.printHlGoodsGroup.show(datas)
        }
      })
    },
    initDictConfig() {
    },
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'bslid', text: '通道编码' })
      fieldList.push({ type: 'string', value: 'productcode', text: '卷烟编码' })
      fieldList.push({ type: 'string', value: 'productname', text: '卷烟名称' })
      fieldList.push({ type: 'string', value: 'quantity', text: '卷烟数量(件)' })
      fieldList.push({ type: 'BigDecimal', value: 'stockNum', text: '卷烟数量(条)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'wstockNum', text: '卷烟数量(万支)', dictCode: '' })
      fieldList.push({ type: 'string', value: 'enable', text: '启用状态', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
