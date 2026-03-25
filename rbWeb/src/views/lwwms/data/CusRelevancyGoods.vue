<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="客户">
              <a-input placeholder="请输入客户" v-model="queryParam.kunnr"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="物料编号">
              <a-input placeholder="请输入物料编号" v-model="queryParam.matnr"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="数据类型">
              <j-search-select-tag v-model="queryParam.query10" :dictOptions="dictOptions"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('客户物料数据')">导出</a-button>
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
        ref="table"
        size="middle"
        headingCode="LwCusWlDataList"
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

    <CusRelevancyGoodsModal ref="modalForm" @ok="modalFormOk"></CusRelevancyGoodsModal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import CusRelevancyGoodsModal from './modules/CusRelevancyGoodsModal'

  export default {
    name: 'LwCusWlDataList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      CusRelevancyGoodsModal
    },
    data () {
      return {
        description: '客户物料数据管理页面',
        dictOptions: [
          {
            text: '客户关联物料',
            value: 'KHGLJZ'
          },
          {
            text: '客户关联物料-GMA',
            value: 'KHGLJZGM-A'
          },
          {
            text: '客户关联物料-打印唛头',
            value: 'KHGLJZGMMT'
          }
        ],
        // 表头
        columns: [
          {
            title: '客户',
            align: 'center',
            width: 547,
            dataIndex: 'kunnr'
          },
          {
            title: '物料编号',
            width: 547,
            align: 'center',
            dataIndex: 'matnr'
          },
          {
            title: '机种略称',
            width: 547,
            align: 'center',
            dataIndex: 'query02'
          },
          {
            title: '叉板标签类型',
            width: 547,
            align: 'center',
            dataIndex: 'query03'
          },
          {
            title: '数据类型',
            width: 547,
            align: 'center',
            dataIndex: 'query10'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align: 'center',
            width: 147,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: '/data/lwCusWlData/list',
          delete: '/data/lwCusWlData/delete',
          deleteBatch: '/data/lwCusWlData/deleteBatch',
          exportXlsUrl: '/data/lwCusWlData/exportXls',
          importExcelUrl: 'data/lwCusWlData/importExcel'

        },
        superFieldList: [],
        queryParam: {
          query10: 'KHGLJZ'
        }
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
      searchReset() {
        this.queryParam = { query10: 'KHGLJZ' }
        this.loadData(1)
      },
      initDictConfig() {
      },
      getSuperFieldList() {
        const fieldList = []
        fieldList.push({ type: 'string', value: 'kunnr', text: '客户编号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'vkorg', text: '销售组织', dictCode: '' })
        fieldList.push({ type: 'string', value: 'vtweg', text: '分销渠道', dictCode: '' })
        fieldList.push({ type: 'string', value: 'matnr', text: '物料编号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'kdmat', text: '客户物料', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query01', text: '客户物料名称', dictCode: '' })
        fieldList.push({ type: 'string', value: 'postx', text: '参考的描述', dictCode: '' })
        fieldList.push({ type: 'string', value: 'zdel', text: '删除标识', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
