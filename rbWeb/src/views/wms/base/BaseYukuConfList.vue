<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('越库编号')">
              <a-input v-model="queryParam.yukuNo" :placeholder="$t('请输入越库编号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('规则类型')">
              <j-dict-select-tag
                type="list"
                v-model="queryParam.ruleType"
                dictCode="automation_rule_type"
                :placeholder="$t('请选择规则类型')"
                :triggerChange="true"
              />
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('越库配置表')">{{ $t('导出') }}</a-button>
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
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{ $t('删除') }}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> {{ $t('批量操作') }} <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BaseYukuConfList"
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
            @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

          <a-divider type="vertical" />
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗？')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </span>

      </e-table>
    </div>

    <!-- 自动化规则配置弹窗 -->
    <base-yuku-conf-modal ref="modalForm" @ok="modalFormOk"></base-yuku-conf-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BaseYukuConfModal from './modules/BaseYukuConfModal'

  export default {
    name: 'BaseYukuConfList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      BaseYukuConfModal
    },
    data () {
      return {
        description: '越库配置表管理页面',
        // 表头
        columns: [
          {
            title: this.$t('操作'),
            dataIndex: 'action',
            align: 'center',
            fixed: 'left',
            scopedSlots: { customRender: 'action' }
          },
          {
            title: this.$t('越库配置编号'),
            align: 'center',
            dataIndex: 'yukuNo'
          },
          {
            title: this.$t('规则类型'),
            align: 'center',
            dataIndex: 'ruleType'
          },
          {
            title: this.$t('预测周期'),
            align: 'center',
            dataIndex: 'forecastCycle'
          },
          {
            title: this.$t('预测算法'),
            align: 'center',
            dataIndex: 'forecastAlgorithm'
          },
          {
            title: this.$t('安全库存阈值'),
            align: 'center',
            dataIndex: 'safetyStockThreshold'
          },
          {
            title: this.$t('自动审核金额上限'),
            align: 'center',
            dataIndex: 'autoAuditAmountLimit'
          },
          {
            title: this.$t('最低库存警戒线'),
            align: 'center',
            dataIndex: 'minStockWarningLine'
          },
          {
            title: this.$t('最高库存上限'),
            align: 'center',
            dataIndex: 'maxStockUpperLimit'
          },
          {
            title: this.$t('最大临近时间（时）'),
            align: 'center',
            dataIndex: 'maxTime'
          },
          {
            title: this.$t('最小临近时间（时）'),
            align: 'center',
            dataIndex: 'minTime'
          },
          {
            title: this.$t('优先级'),
            align: 'center',
            dataIndex: 'priority'
          }
        ],
        url: {
          list: '/base/baseYukuConf/list',
          delete: '/base/baseYukuConf/delete',
          deleteBatch: '/base/baseYukuConf/deleteBatch',
          exportXlsUrl: '/base/baseYukuConf/exportXls',
          importExcelUrl: 'base/baseYukuConf/importExcel'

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
        const fieldList = [
          { type: 'string', value: 'yukuNo', text: '越库配置编号', dictCode: '' },
          { type: 'string', value: 'ruleType', text: '规则类型', dictCode: 'automation_rule_type' },
          { type: 'string', value: 'forecastCycle', text: '预测周期', dictCode: 'forecast_cycle' },
          { type: 'string', value: 'forecastAlgorithm', text: '预测算法', dictCode: 'forecast_algorithm' },
          { type: 'BigDecimal', value: 'safetyStockThreshold', text: '安全库存阈值', dictCode: '' },
          { type: 'BigDecimal', value: 'autoAuditAmountLimit', text: '自动审核金额上限', dictCode: '' },
          { type: 'BigDecimal', value: 'minStockWarningLine', text: '最低库存警戒线', dictCode: '' },
          { type: 'BigDecimal', value: 'maxStockUpperLimit', text: '最高库存上限', dictCode: '' },
          { type: 'string', value: 'maxTime', text: '最大临近时间（时）', dictCode: '' },
          { type: 'string', value: 'minTime', text: '最小临近时间（时）', dictCode: '' },
          { type: 'int', value: 'priority', text: '优先级', dictCode: '' }
        ]
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
