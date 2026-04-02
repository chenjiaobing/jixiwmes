<template>
  <div class="supplier-detail-container">
    <a-card :bordered="false" class="detail-card">
      <!-- 返回按钮 -->
      <a-page-header
        title="供应商详情"
        @back="handleBack"
      />

      <a-divider/>

      <!-- 基本信息 -->
      <a-descriptions title="基本信息" bordered :column="2">
        <a-descriptions-item label="供应商编码">{{ detail.supplierCode }}</a-descriptions-item>
        <a-descriptions-item label="供应商名称">{{ detail.supplierName }}</a-descriptions-item>
        <a-descriptions-item label="联系人">{{ detail.contactPerson || '-' }}</a-descriptions-item>
        <a-descriptions-item label="联系电话">{{ detail.contactPhone || '-' }}</a-descriptions-item>
        <a-descriptions-item label="邮箱">{{ detail.email || '-' }}</a-descriptions-item>
        <a-descriptions-item label="地址">{{ detail.address || '-' }}</a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-badge :status="detail.status === 'ACTIVE' ? 'success' : 'default'" 
                   :text="detail.status === 'ACTIVE' ? '启用' : '停用'"/>
        </a-descriptions-item>
        <a-descriptions-item label="备注">{{ detail.remark || '-' }}</a-descriptions-item>
      </a-descriptions>

      <a-divider/>

      <!-- 信用信息 -->
      <a-descriptions title="信用信息" bordered :column="2">
        <a-descriptions-item label="信用等级">
          <a-tag :color="getCreditLevelColor(detail.creditLevel)">{{ detail.creditLevel || '未评估' }}</a-tag>
        </a-descriptions-item>
        <a-descriptions-item label="信用分数">{{ detail.creditScore || '-' }}</a-descriptions-item>
        <a-descriptions-item label="最后评估时间">{{ detail.lastAssessTime || '-' }}</a-descriptions-item>
      </a-descriptions>

      <a-divider/>

      <!-- 绩效统计 -->
      <h3>本月绩效统计</h3>
      <a-row :gutter="16" style="margin-top: 16px;">
        <a-col span="6">
          <a-statistic title="总订单数" :value="stats.totalOrders || 0"/>
        </a-col>
        <a-col span="6">
          <a-statistic title="及时交货数" :value="stats.onTimeDeliveries || 0"/>
        </a-col>
        <a-col span="6">
          <a-statistic title="交货及时率" :value="onTimeRate" suffix="%"/>
        </a-col>
        <a-col span="6">
          <a-statistic title="质量合格率" :value="qualityPassRate" suffix="%"/>
        </a-col>
      </a-row>

      <a-divider/>

      <!-- 最近交货记录 -->
      <h3>最近交货记录</h3>
      <a-table
        :columns="deliveryColumns"
        :dataSource="deliveryData"
        :rowKey="'id'"
        :pagination="false"
        size="middle"
        style="margin-top: 16px;"
      >
        <template slot="status" slot-scope="text">
          <a-badge :status="getStatusBadge(text)" :text="getStatusText(text)"/>
        </template>
      </a-table>

      <!-- 操作按钮 -->
      <div class="action-buttons" style="margin-top: 24px; text-align: center;">
        <a-button type="primary" @click="handleEdit">编辑</a-button>
        <a-button style="margin-left: 8px" @click="handleCreditAssess">信用评估</a-button>
        <a-button style="margin-left: 8px" @click="handleDeliverySchedule">交货计划</a-button>
        <a-button style="margin-left: 8px" @click="handleReconciliation">对账单</a-button>
      </div>
    </a-card>
  </div>
</template>

<script>
import { getAction, postAction } from '@/api/manage'
import moment from 'moment'

export default {
  name: 'SupSupplierDetail',
  data() {
    return {
      loading: false,
      detail: {},
      stats: {},
      deliveryColumns: [
        {
          title: '交货单号',
          dataIndex: 'deliveryNo',
          key: 'deliveryNo',
          width: 180
        },
        {
          title: '计划交货日期',
          dataIndex: 'planDeliveryDate',
          key: 'planDeliveryDate',
          width: 120
        },
        {
          title: '实际交货日期',
          dataIndex: 'actualDeliveryDate',
          key: 'actualDeliveryDate',
          width: 120
        },
        {
          title: '状态',
          dataIndex: 'status',
          key: 'status',
          width: 100,
          scopedSlots: { customRender: 'status' }
        }
      ],
      deliveryData: []
    }
  },
  computed: {
    onTimeRate() {
      if (!this.stats.totalOrders || this.stats.totalOrders === 0) return 0
      return ((this.stats.onTimeDeliveries / this.stats.totalOrders) * 100).toFixed(2)
    },
    qualityPassRate() {
      if (!this.stats.totalQty || this.stats.totalQty === 0) return 0
      return ((Number(this.stats.passQty) / Number(this.stats.totalQty)) * 100).toFixed(2)
    }
  },
  mounted() {
    this.loadDetail()
    this.loadStats()
    this.loadDeliveryRecords()
  },
  methods: {
    formatDate(value) {
      if (!value) return '-'
      return moment(value).format('YYYY-MM-DD')
    },
    getCreditLevelColor(level) {
      const colorMap = {
        'AAA': 'green', 'AA': 'lime', 'A': 'blue',
        'BBB': 'cyan', 'BB': 'purple', 'B': 'orange',
        'CCC': 'volcano', 'CC': 'red', 'C': 'magenta'
      }
      return colorMap[level] || 'default'
    },
    getStatusBadge(status) {
      const badgeMap = {
        'PLANNED': 'default',
        'SCHEDULED': 'processing',
        'COMPLETED': 'success',
        'CANCELLED': 'default'
      }
      return badgeMap[status] || 'default'
    },
    getStatusText(status) {
      const textMap = {
        'PLANNED': '计划',
        'SCHEDULED': '已排程',
        'COMPLETED': '已完成',
        'CANCELLED': '已取消'
      }
      return textMap[status] || status
    },
    loadDetail() {
      const id = this.$route.query.id
      if (!id) {
        this.$message.error('缺少参数 ID')
        return
      }
      
      this.loading = true
      getAction('/wms/sup/supplierInfo/queryById', { id })
        .then((res) => {
          if (res.success) {
            this.detail = res.result
          } else {
            this.$message.error(res.message || '加载失败')
          }
        })
        .catch((e) => {
          this.$message.error('加载失败：' + e.message)
        })
        .finally(() => {
          this.loading = false
        })
    },
    loadStats() {
      const supplierCode = this.detail.supplierCode
      if (!supplierCode) return
      
      const yearMonth = moment().format('YYYY-MM')
      getAction('/wms/sup/credit/performanceStats', { supplierCode, yearMonth })
        .then((res) => {
          if (res.success && res.result) {
            this.stats = res.result
          }
        })
        .catch(() => {})
    },
    loadDeliveryRecords() {
      const supplierCode = this.detail.supplierCode
      if (!supplierCode) return
      
      getAction('/wms/sup/deliverySchedule/list', { 
        supplierCode,
        pageSize: 5,
        pageNo: 1
      }).then((res) => {
        if (res.success && res.result && res.result.records) {
          this.deliveryData = res.result.records
        }
      }).catch(() => {})
    },
    handleBack() {
      this.$router.push('/wms/sup/supplierList')
    },
    handleEdit() {
      this.$emit('edit', this.detail)
      // TODO: 打开编辑弹窗或跳转到编辑页
    },
    handleCreditAssess() {
      this.$confirm({
        title: '确认评估',
        content: `确定要对供应商 ${this.detail.supplierName} 进行信用评估吗？`,
        onOk: () => {
          postAction('/wms/sup/credit/assess', { supplierCode: this.detail.supplierCode })
            .then((res) => {
              if (res.success) {
                this.$message.success('评估成功')
                this.loadDetail()
              } else {
                this.$message.error(res.message || '评估失败')
              }
            })
            .catch((e) => {
              this.$message.error('评估失败：' + e.message)
            })
        }
      })
    },
    handleDeliverySchedule() {
      this.$router.push(`/wms/sup/deliverySchedule?supplierCode=${this.detail.supplierCode}`)
    },
    handleReconciliation() {
      this.$router.push(`/wms/sup/reconciliation?supplierCode=${this.detail.supplierCode}`)
    }
  }
}
</script>

<style scoped lang="less">
.supplier-detail-container {
  padding: 24px;
}

.detail-card {
  min-height: calc(100vh - 100px);
}

.action-buttons {
  margin-bottom: 24px;
}
</style>
