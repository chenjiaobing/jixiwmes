<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('检验编码')">
              <a-input v-model="queryParam.checkCode" :placeholder="$t('请输入检验编码')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('检验名称')">
              <a-input v-model="queryParam.checkName" :placeholder="$t('请输入检验名称')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('检验类型')">
              <a-input v-model="queryParam.checkType" :placeholder="$t('请输入检验类型')" />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料分类')">
              <!-- <j-search-select-tag
                :placeholder="$t('请选择物料分类')"
                v-model="queryParam.gtypeName"
                dict="conf_mat_stor_type_marked,mat_stor_type_no,mat_stor_type_desc"
              /> -->
              <a-input v-model="queryParam.gtypeName" :placeholder="$t('请输入物料分类')" />
            </a-form-item>
          </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料件号')">
                <a-input v-model="queryParam.goodsNo" :placeholder="$t('请输入物料件号')" />
              </a-form-item>
            </a-col> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料名称')">
                <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入物料名称')" />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{$t('查询')}}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{$t('重置')}}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" icon="plus" @click="handleAdd">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('检验配置')">{{$t('导出')}}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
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
            <a-icon type="delete" />
            <span>{{$t('删除')}}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>{{$t('批量操作')}}</span>
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px;">
        <template slot="message">
          <span>{{$t('已选择')}}</span>
          <a style="font-weight: 600;padding: 0 4px;">{{ selectedRowKeys.length }}</a>
          <span>{{$t('项')}}</span>
          <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
        </template>
      </a-alert>

      <e-table headingCode="BaseCheckitemList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"

        :loading="loading"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :expandedRowKeys="expandedRowKeys"
        :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
        @expand="handleExpand"
        @change="handleTableChange"
      >
        <!-- 内嵌table区域 begin -->
        <template slot="expandedRowRender" slot-scope="record">
          <a-tabs tabPosition="top" class="infoTabsTable">
            <a-tab-pane :tab="$t('不良说明')" key="baseCheckDesc" forceRender>
              <base-check-desc-sub-table :record="record" />
            </a-tab-pane>
          </a-tabs>
        </template>
        <!-- 内嵌table区域 end -->

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>

        <template slot="imgSlot" slot-scope="text">
          <div style="font-size: 12px;font-style: italic;">
            <span v-if="!text">{{$t('无图片')}}</span>
            <img v-else :src="getImgView(text)" alt style="max-width:80px;height:25px;" />
          </div>
        </template>

        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
          <a-button
            v-else
            ghost
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
          >
            <span>{{$t('下载')}}</span>
          </a-button>
        </template>

        <template slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{$t('编辑')}}</a>
          <a-divider type="vertical" />
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">
              <span>更多 <a-icon type="down"/></span>
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>-->
          <a @click="handleDetail(record)">{{$t('详情')}}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{$t('删除')}}</a>
          </a-popconfirm>
        </template>
      </e-table>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <base-checkitem-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseCheckitemModal from './modules/BaseCheckitemModal'
import BaseCheckDescSubTable from './subTables/BaseCheckDescSubTable'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import JSearchSelectTag from '@/components/dict/JSearchSelectTag'
import '@/assets/less/TableExpand.less'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BaseCheckitemList',
  mixins: [JeecgListMixin],
  components: {
    BaseCheckitemModal,
    BaseCheckDescSubTable,
    JSearchSelectTag,
    OperateGuidance,
  },
  data() {
    return {
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      description: '检验配置列表管理页面',
      // 表头
      columns: [
        // {
        //   title: '#',
        //   key: 'rowIndex',
        //   width: 60,
        //   align: 'center',
        //   customRender: (t, r, index) => parseInt(index) + 1
        // },
        {
          title: this.$t('物料分类'),
          align: 'center',
          dataIndex: 'gtypeName'
        },
        // {
        //   title: this.$t('物料件号'),
        //   align: 'center',
        //   dataIndex: 'goodsNo'
        // },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName'
        },
        {
          title: this.$t('检验编码'),
          align: 'center',
          dataIndex: 'checkCode'
        },
        {
          title: this.$t('检验名称'),
          align: 'center',
          dataIndex: 'checkName'
        },
        {
          title: this.$t('检验类型'),
          align: 'center',
          dataIndex: 'checkType_dictText'
        },
        // {
        //   title: this.$t('是否通用'),
        //   align: 'center',
        //   dataIndex: 'isAll_dictText'
        // },
        {
          title: this.$t('检验时效(时)'),
          align: 'center',
          dataIndex: 'checkHour'
        },
        // {
        //   title: this.$t('是否有效'),
        //   align: 'center',
        //   dataIndex: 'isActive_dictText'
        // },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
          customCell: () => {
            return {
              style: {
                width: '100px',
                overflow: 'hidden',
                whiteSpace: 'nowrap',
                textOverflow: 'ellipsis',
                cursor: 'pointer',
              },
            }
          },
          customRender: (text, record) => (
            <a-tooltip placement="topLeft" title={text}>
              {text ? (text.length > 10 ? text.substring(0, 10) + '...' : text) : ''}
            </a-tooltip>
          ),
        },
        {
          title: this.$t('输入类型'),
          align: 'center',
          dataIndex: 'inputType_dictText'
        },
        {
          title: this.$t('输入选项'),
          align: 'center',
          dataIndex: 'inputItem'
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        },
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/base/baseCheckitem/list',
        delete: '/base/baseCheckitem/delete',
        deleteBatch: '/base/baseCheckitem/deleteBatch',
        exportXlsUrl: '/base/baseCheckitem/exportXls',
        importExcelUrl: '/base/baseCheckitem/importExcel'
      },
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl
    }
  },
  methods: {
    initDictConfig() {},

    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'checkCode', text: '检验编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'checkName', text: '检验名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'checkType', text: '检验类型', dictCode: 'check_type' })
      fieldList.push({
        type: 'sel_search',
        value: 'gtypeName',
        text: '物料分类',
        dictTable: 'conf_mat_stor_type_marked',
        dictText: 'mat_stor_type_no',
        dictCode: 'mat_stor_type_desc'
      })
      fieldList.push({
        type: 'popup',
        value: 'goodsNo',
        text: '物料件号',
        popup: { code: 'base_goods', field: 'goods_no', orgFields: 'goods_no', destFields: 'goodsNo' }
      })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isAll', text: '是否通用', dictCode: 'is_select' })
      fieldList.push({ type: 'BigDecimal', value: 'checkHour', text: '检验时效(时)', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isActive', text: '是否有效', dictCode: 'is_select' })
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      fieldList.push({ type: 'string', value: 'inputType', text: '输入类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'inputItem', text: '输入选项', dictCode: '' })
      this.superFieldList = fieldList
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('BASE')
  }
}
</script>
<style lang="less" scoped>
@import '~@assets/less/common.less';
</style>