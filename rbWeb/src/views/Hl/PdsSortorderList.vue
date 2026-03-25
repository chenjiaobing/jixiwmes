<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="订单编码">
              <a-input placeholder="请输入订单编码" v-model="queryParam.ordercode"></a-input>
            </a-form-item>
          </a-col>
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
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button @click="showModalHqhz" type="primary" v-has="'admin:hl'" icon="branches">{{ $t('获取分拣订单信息') }}
      </a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('pds_sortorder')">导出</a-button>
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
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />
            删除
          </a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>

    <!--分拣订单信息 -->
    <div class="hqhz">
      <a-modal :form="formhqhz" :visible="visiblehqhz" @ok="handleOkhqhz" @cancel="handleCancelhqhz">
        <p>分拣订单信息</p>
        <a-form :form="formhqhz" :label-col="labelCol" :wrapper-col="wrapperCol">
          <a-form-item label="仓库代码">
            <a-input v-model="formhqhz.WHSE_ID " id="WHSE_ID" placeholder="请输入仓库代码" />
          </a-form-item>
          <a-form-item label="订单日期">
            <a-date-picker v-model="formhqhz.BORN_DATE" id="BORN_DATE" />
            <!-- <a-input v-model="formhqhz.BORN_DATE" id="BORN_DATE" placeholder="请输入订单日期" /> -->
          </a-form-item>
        </a-form>
      </a-modal>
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
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :scroll="{x:true}"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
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
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <pds-sortorder-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>

import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import PdsSortorderModal from './modules/PdsSortorderModal'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'

export default {
  name: 'PdsSortorderList',
  mixins: [JeecgListMixin],
  components: {
    PdsSortorderModal
  },
  data() {
    return {
      description: 'pds_sortorder管理页面',
      formhqhz: {},
      visiblehqhz: false,
      loadingHl: false,
      labelCol: {
        xs: { span: 28 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 28 },
        sm: { span: 12 }
      },
      isorter: {
        column: '',
        order: ''
      },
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
          title: '订单编码',
          align: 'center',
          dataIndex: 'ordercode'
        },
        {
          title: '公司编码',
          align: 'center',
          dataIndex: 'companyid'
        },
        {
          title: '订单日期',
          align: 'center',
          dataIndex: 'orderdate',
          customRender: function(text) {
            return !text ? '' : (text.length > 10 ? text.substr(0, 10) : text)
          }
        },
        {
          title: '批次任务',
          align: 'center',
          dataIndex: 'taskcode'
        },
        {
          title: '送货线路编码',
          align: 'center',
          dataIndex: 'linecode'
        },
        {
          title: '送货线路名称',
          align: 'center',
          dataIndex: 'linename'
        },
        {
          title: '送货线路顺序',
          align: 'center',
          dataIndex: 'lineseqno'
        },
        {
          title: '零售户编码',
          align: 'center',
          dataIndex: 'customercode'
        },
        {
          title: '零售户名称',
          align: 'center',
          dataIndex: 'customername'
        },
        {
          title: '订单送货顺序',
          align: 'center',
          dataIndex: 'customerseqno'
        },
        {
          title: '送货地址',
          align: 'center',
          dataIndex: 'distaddress'
        },
        {
          title: '收获电话',
          align: 'center',
          dataIndex: 'distphone'
        },
        {
          title: '法人名称',
          align: 'center',
          dataIndex: 'distmanager'
        },
        {
          title: '内管公司编码',
          align: 'center',
          dataIndex: 'companyidng'
        },
        {
          title: '许可证编码',
          align: 'center',
          dataIndex: 'licensecode'
        },
        {
          title: '签收人',
          align: 'center',
          dataIndex: 'receiver'
        },
        {
          title: '配送区域编码',
          align: 'center',
          dataIndex: 'regionid'
        },
        {
          title: '配送区域名称',
          align: 'center',
          dataIndex: 'regionname'
        },
        {
          title: '配送区域顺序',
          align: 'center',
          dataIndex: 'regionseq'
        },
        {
          title: '送货部编码',
          align: 'center',
          dataIndex: 'deliveryid'
        },
        {
          title: '送货部顺序',
          align: 'center',
          dataIndex: 'deliveryseq'
        },
        {
          title: '送货员',
          align: 'center',
          dataIndex: 'deliveryman'
        },
        {
          title: '送货车牌号',
          align: 'center',
          dataIndex: 'deliverycar'
        },
        {
          title: '配送单编码',
          align: 'center',
          dataIndex: 'distno'
        },
        {
          title: '配送日期',
          align: 'center',
          dataIndex: 'distributedate'
        },
        {
          title: '包装码',
          align: 'center',
          dataIndex: 'packbarcode'
        },
        {
          title: '订单订购数量',
          align: 'center',
          dataIndex: 'orderqty'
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
        list: '/Hl/pdsSortorder/list',
        delete: '/Hl/pdsSortorder/delete',
        deleteBatch: '/Hl/pdsSortorder/deleteBatch',
        exportXlsUrl: '/Hl/pdsSortorder/exportXls',
        importExcelUrl: 'Hl/pdsSortorder/importExcel'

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
    showModalHqhz() {
      this.visiblehqhz = true
    },
    handleOkhqhz() {
      // that.loadingHl = true
      // 处理确定按钮点击事件
      const that = this
      const params = this.formhqhz
      postAction('/cqwz/receive/pickDetail', params).then((res) => {
        if (res.success) {
          // that.loadingHl = true
          that.$message.success(res.message)
          that.visiblehqhz = false
        } else {
          // that.loadingHl = true
          that.$message.error(res.message)
        }
      })
    },
    handleCancelhqhz() {
      // 处理取消按钮点击事件
      this.visiblehqhz = false
    },
    initDictConfig() {
    },
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'ordercode', text: '订单编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'companyid', text: '公司编码', dictCode: '' })
      fieldList.push({ type: 'date', value: 'orderdate', text: '订单日期' })
      fieldList.push({ type: 'string', value: 'taskcode', text: '批次任务', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linecode', text: '送货线路编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linename', text: '送货线路名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'lineseqno', text: '送货线路顺序', dictCode: '' })
      fieldList.push({ type: 'string', value: 'customercode', text: '零售户编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'customername', text: '零售户名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'customerseqno', text: '订单送货顺序', dictCode: '' })
      fieldList.push({ type: 'string', value: 'distaddress', text: '送货地址', dictCode: '' })
      fieldList.push({ type: 'string', value: 'distphone', text: '收获电话', dictCode: '' })
      fieldList.push({ type: 'string', value: 'distmanager', text: '法人名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'companyidng', text: '内管公司编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'licensecode', text: '许可证编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'receiver', text: '签收人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'regionid', text: '配送区域编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'regionname', text: '配送区域名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'regionseq', text: '配送区域顺序', dictCode: '' })
      fieldList.push({ type: 'string', value: 'deliveryid', text: '送货部编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'deliveryseq', text: '送货部顺序', dictCode: '' })
      fieldList.push({ type: 'string', value: 'deliveryman', text: '送货员', dictCode: '' })
      fieldList.push({ type: 'string', value: 'deliverycar', text: '送货车牌号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'distno', text: '配送单编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'distributedate', text: '配送日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'packbarcode', text: '包装码', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'orderqty', text: '订单订购数量', dictCode: '' })
      fieldList.push({ type: 'int', value: 'deletemark', text: '删除标识（0 正常，1 删除）', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
