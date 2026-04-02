<template>
  <div class="app-container">
    <!-- 操作指引 -->
    <OperateGuidance
      :wfUrl="guidanceConfig.wfUrl"
      :stepTips="guidanceConfig.stepTips"
      :title="guidanceConfig.title"
      :tag="guidanceConfig.tag"
      :helpText="guidanceConfig.helpText"
      :helpDescription="guidanceConfig.helpDescription"
      :defaultExpanded="false"
      @expand-change="handleExpandChange"
    />

    <!-- 搜索表单 -->
    <a-card :bordered="false" class="search-card">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :md="8" :sm="24">
            <a-form-item label="对账日期">
              <a-date-picker v-model="queryParam.reconDate" format="YYYY-MM-DD" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-form-item label="对账类型">
              <a-select v-model="queryParam.reconType" placeholder="请选择" allowClear>
                <a-select-option value="INBOUND">入库对账</a-select-option>
                <a-select-option value="OUTBOUND">出库对账</a-select-option>
                <a-select-option value="COST">成本对账</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <span class="table-page-search-submitButtons">
              <a-button type="primary" @click="handleSearch">查询</a-button>
              <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </a-card>

    <!-- 操作按钮 -->
    <a-card :bordered="false" class="action-card">
      <a-button type="primary" icon="thunderbolt" @click="handleAutoReconcile">执行自动对账</a-button>
      <a-button icon="sync" @click="handleRefresh">刷新数据</a-button>
    </a-card>

    <!-- 数据表格 -->
    <a-card :bordered="false">
      <a-table
        ref="table"
        size="middle"
        :columns="columns"
        :dataSource="dataList"
        :loading="loading"
        :pagination="ipagination"
        @change="handleTableChange"
      >
        <!-- 状态格式化 -->
        <span slot="statusFormat" slot-scope="text">
          <a-badge 
            :status="text === 'MATCHED' ? 'success' : (text === 'DIFFERENCE' ? 'error' : 'processing')" 
            :text="text === 'MATCHED' ? '已匹配' : (text === 'DIFFERENCE' ? '有差异' : '已处理')"
          />
        </span>

        <!-- 金额格式化 -->
        <span slot="amountFormat" slot-scope="text">
          {{ text ? Number(text).toLocaleString('zh-CN', { minimumFractionDigits: 2 }) : '0.00' }}
        </span>

        <!-- 操作列 -->
        <span slot="actionSlot" slot-scope="text, record">
          <a v-if="record.reconStatus === 'DIFFERENCE'" @click="handleHandle(record)">处理</a>
          <a-divider type="vertical" v-if="record.reconStatus === 'DIFFERENCE'" />
          <a @click="handleDetail(record)">详情</a>
        </span>
      </a-table>
    </a-card>
  </div>
</template>

<script>
import { list, executeAutoReconciliation, handleVariance } from '@/api/wms/bms/bmsReconciliation'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BmsReconciliationList',
  mixins: [JeecgListMixin],
  components: {
    OperateGuidance
  },
  data () {
    return {
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      columns: [
        { title: '对账 ID', dataIndex: 'reconId', width: 150 },
        { title: '对账编号', dataIndex: 'reconNo', width: 180 },
        { title: '单据编号', dataIndex: 'documentNo', width: 150 },
        { title: '对账类型', dataIndex: 'reconType', width: 100 },
        { title: 'WMS 数量', dataIndex: 'wmsQty', width: 100, align: 'right' },
        { title: 'WMS 金额', dataIndex: 'wmsAmount', width: 120, align: 'right', scopedSlots: { customRender: 'amountFormat' } },
        { title: 'BMS 数量', dataIndex: 'bmsQty', width: 100, align: 'right' },
        { title: 'BMS 金额', dataIndex: 'bmsAmount', width: 120, align: 'right', scopedSlots: { customRender: 'amountFormat' } },
        { title: '差异金额', dataIndex: 'amountVariance', width: 120, align: 'right', scopedSlots: { customRender: 'amountFormat' } },
        { title: '状态', dataIndex: 'reconStatus', width: 80, align: 'center', scopedSlots: { customRender: 'statusFormat' } },
        {
          title: '操作',
          dataIndex: 'action',
          width: 150,
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'actionSlot' }
        }
      ]
    }
  },
  methods: {
    getDataSource () {
      return list(this.queryParam).then(res => {
        if (res.code === 200) return res.data
        throw new Error(res.msg || '查询失败')
      })
    },

    handleAutoReconcile () {
      this.$prompt('请输入对账日期', '执行自动对账', {
        inputValue: new Date().toISOString().split('T')[0],
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(({ value }) => {
        const reconType = this.queryParam.reconType || 'INBOUND'
        executeAutoReconciliation(value, reconType)
          .then(res => {
            if (res.code === 200) {
              this.$message.success(`对账完成，共生成${res.data.totalCount}条记录`)
              this.loadData()
            }
          })
      }).catch(() => {})
    },

    handleHandle (record) {
      this.$prompt('请输入处理结果', '处理对账差异', {
        inputValue: '同意 WMS 数据',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(({ value }) => {
        handleVariance(record.reconId, value, 'admin')
          .then(res => {
            if (res.code === 200) {
              this.$message.success('处理成功')
              this.loadData()
            }
          })
      }).catch(() => {})
    },

    handleDetail (record) {
      this.$message.info('详情功能待实现')
    },

    handleRefresh () {
      this.loadData()
    },

    // 展开/收起变化
    handleExpandChange (expanded) {
      console.log('操作指引展开状态:', expanded)
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('BMS_RECONCILIATION')
  }
}
</script>

<style lang="less" scoped>
.search-card { margin-bottom: 16px; }
.action-card { margin-bottom: 16px; }
</style>
