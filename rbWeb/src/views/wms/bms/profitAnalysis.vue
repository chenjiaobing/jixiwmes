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
            <a-form-item label="开始日期">
              <a-date-picker v-model="queryParam.startDate" format="YYYY-MM-DD" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-form-item label="结束日期">
              <a-date-picker v-model="queryParam.endDate" format="YYYY-MM-DD" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-button type="primary" @click="handleQueryReport">查询</a-button>
          </a-col>
        </a-row>
      </a-form>
    </a-card>

    <!-- 统计卡片 -->
    <a-row :gutter="16" style="margin-bottom: 16px">
      <a-col :span="6">
        <a-statistic title="销售收入" :value="totalRevenue" prefix="¥" :precision="2" />
      </a-col>
      <a-col :span="6">
        <a-statistic title="销售成本" :value="totalCogs" prefix="¥" :precision="2" />
      </a-col>
      <a-col :span="6">
        <a-statistic title="毛利总额" :value="totalProfit" prefix="¥" :precision="2" />
      </a-col>
      <a-col :span="6">
        <a-statistic title="毛利率" :value="profitRate" suffix="%" :precision="2" />
      </a-col>
    </a-row>

    <!-- 数据表格 -->
    <a-card :bordered="false" title="毛利分析明细">
      <a-table
        :columns="columns"
        :dataSource="dataList"
        :loading="loading"
        :pagination="false"
        size="middle"
      >
        <span slot="amountFormat" slot-scope="text">
          ¥ {{ text ? Number(text).toLocaleString('zh-CN', { minimumFractionDigits: 2 }) : '0.00' }}
        </span>
        <span slot="rateFormat" slot-scope="text">
          {{ text ? (text * 100).toFixed(2) + '%' : '0.00%' }}
        </span>
      </a-table>
    </a-card>
  </div>
</template>

<script>
import { profitReport, summarizeByCustomer } from '@/api/wms/bms/bmsProfit'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BmsProfitAnalysis',
  components: {
    OperateGuidance
  },
  data () {
    return {
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      queryParam: {
        startDate: new Date(new Date().getFullYear(), 0, 1).toISOString().split('T')[0],
        endDate: new Date().toISOString().split('T')[0]
      },
      loading: false,
      dataList: [],
      totalRevenue: 0,
      totalCogs: 0,
      totalProfit: 0,
      profitRate: 0,
      columns: [
        { title: '客户代码', dataIndex: 'customerCode', width: 120 },
        { title: '销售收入', dataIndex: 'salesRevenue', width: 120, align: 'right', scopedSlots: { customRender: 'amountFormat' } },
        { title: '销售成本', dataIndex: 'cogsAmount', width: 120, align: 'right', scopedSlots: { customRender: 'amountFormat' } },
        { title: '毛利', dataIndex: 'grossProfit', width: 120, align: 'right', scopedSlots: { customRender: 'amountFormat' } },
        { title: '毛利率', dataIndex: 'grossProfitRate', width: 100, align: 'center', scopedSlots: { customRender: 'rateFormat' } }
      ]
    }
  },
  methods: {
    handleQueryReport () {
      this.loading = true
      profitReport(this.queryParam)
        .then(res => {
          if (res.code === 200) {
            this.dataList = res.data || []
            this.calculateTotal()
          }
        })
        .finally(() => {
          this.loading = false
        })
    },
    calculateTotal () {
      this.totalRevenue = this.dataList.reduce((sum, item) => sum + (item.salesRevenue || 0), 0)
      this.totalCogs = this.dataList.reduce((sum, item) => sum + (item.cogsAmount || 0), 0)
      this.totalProfit = this.dataList.reduce((sum, item) => sum + (item.grossProfit || 0), 0)
      this.profitRate = this.totalRevenue > 0 ? (this.totalProfit / this.totalRevenue * 100) : 0
    },

    // 展开/收起变化
    handleExpandChange (expanded) {
      console.log('操作指引展开状态:', expanded)
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('BMS_PROFIT')
  }
}
</script>

<style lang="less" scoped>
.search-card { margin-bottom: 16px; }
</style>
