<template>
  <div class="app-container">
    <!-- 使用指引 -->
    <el-alert
      title="💡 毛利分析操作指引"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 16px"
    >
      <template #default>
        <div class="guide-content">
          <p><strong>快速入门：</strong></p>
          <ol>
            <li>选择查询期间（开始日期和结束日期）</li>
            <li>点击<strong>「查询」</strong>按钮查看毛利分析数据</li>
            <li>查看顶部统计卡片了解整体盈利情况</li>
            <li>在明细表中查看各客户或产品的毛利贡献</li>
          </ol>
          <p><strong>温馨提示：</strong>毛利率 = (销售收入 - 销售成本) / 销售收入 × 100%</p>
        </div>
      </template>
    </el-alert>

    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :inline="true">
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="queryParam.startDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="请选择开始日期"
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="queryParam.endDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="请选择结束日期"
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQueryReport">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" style="margin-bottom: 16px">
      <el-col :span="6">
        <el-statistic title="销售收入" :value="stats.totalRevenue" precision={2}>
          <template #prefix>¥</template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic title="销售成本" :value="stats.totalCogs" precision={2}>
          <template #prefix>¥</template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic title="毛利总额" :value="stats.totalProfit" precision={2}>
          <template #prefix>¥</template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic title="毛利率" :value="stats.profitRate" :precision=1 suffix="%" />
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card title="📊 毛利分析明细">
      <el-table
        v-loading="loading"
        :data="dataList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" align="center" fixed />
        
        <el-table-column prop="customerCode" label="客户代码" width="150" />
        <el-table-column prop="customerName" label="客户名称" width="200" />
        
        <el-table-column 
          prop="salesRevenue" 
          label="销售收入" 
          width="140" 
          align="right"
          sortable="custom"
        >
          <template #default="{ row }">
            <span class="amount-positive">¥{{ formatMoney(row.salesRevenue) }}</span>
          </template>
        </el-table-column>
        
        <el-table-column 
          prop="cogsAmount" 
          label="销售成本" 
          width="140" 
          align="right"
          sortable="custom"
        >
          <template #default="{ row }">
            <span class="amount-positive">¥{{ formatMoney(row.cogsAmount) }}</span>
          </template>
        </el-table-column>
        
        <el-table-column 
          prop="grossProfit" 
          label="毛利" 
          width="140" 
          align="right"
          sortable="custom"
        >
          <template #default="{ row }">
            <span :class="row.grossProfit >= 0 ? 'amount-positive' : 'amount-negative'">
              ¥{{ formatMoney(row.grossProfit) }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column 
          prop="grossProfitRate" 
          label="毛利率" 
          width="120" 
          align="center"
          sortable="custom"
        >
          <template #default="{ row }">
            <el-tag :type="getRateTag(row.grossProfitRate)" size="small">
              {{ (row.grossProfitRate * 100).toFixed(2) }}%
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" icon="view" @click="handleDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import type { ProfitAnalysis, ProfitQuery } from '@/types/bms'
import { profitReport } from '@/api/wms/bms/bmsProfit'

// ==================== 数据定义 ====================

// 查询参数
const queryParam = reactive<ProfitQuery>({
  startDate: new Date(new Date().getFullYear(), 0, 1).toISOString().split('T')[0],
  endDate: new Date().toISOString().split('T')[0]
})

// 表格数据
const dataList = ref<ProfitAnalysis[]>([])
const loading = ref(false)
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 统计数据
const rawData = ref<ProfitAnalysis[]>([])

const stats = computed(() => {
  const totalRevenue = rawData.value.reduce((sum, item) => sum + (item.salesRevenue || 0), 0)
  const totalCogs = rawData.value.reduce((sum, item) => sum + (item.cogsAmount || 0), 0)
  const totalProfit = rawData.value.reduce((sum, item) => sum + (item.grossProfit || 0), 0)
  const profitRate = totalRevenue > 0 ? (totalProfit / totalRevenue * 100) : 0
  
  return {
    totalRevenue,
    totalCogs,
    totalProfit,
    profitRate
  }
})

// ==================== 方法定义 ====================

// 格式化金额
const formatMoney = (value: number | string) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 获取毛利率标签
const getRateTag = (rate: number) => {
  if (rate >= 0.3) return 'success'
  if (rate >= 0.1) return ''
  if (rate >= 0) return 'warning'
  return 'danger'
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await profitReport(queryParam) as any
    if ((res as any).code === 200) {
      rawData.value = (res as any).data || []
      dataList.value = rawData.value.slice(
        (pagination.current - 1) * pagination.size,
        pagination.current * pagination.size
      )
      pagination.total = rawData.value.length
    }
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 查询报表
const handleQueryReport = () => {
  pagination.current = 1
  loadData()
}

// 详情
const handleDetail = (row: any) => {
  ElMessage.info('详情功能待实现')
}

// 生命周期
onMounted(() => {
  loadData()
})
</script>

<style scoped lang="less">
.app-container {
  padding: 20px;
}

.guide-content {
  line-height: 1.6;
  
  ol {
    margin: 8px 0;
    padding-left: 20px;
  }
}

.search-card {
  margin-bottom: 16px;
}

.amount-positive {
  color: #67c23a;
  font-weight: 500;
}

.amount-negative {
  color: #f56c6c;
  font-weight: 500;
}
</style>
