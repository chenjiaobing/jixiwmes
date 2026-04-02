<template>
  <div class="app-container">
    <!-- 使用指引 -->
    <el-alert
      title="💡 对账管理操作指引"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 16px"
    >
      <template #default>
        <div class="guide-content">
          <p><strong>快速入门：</strong></p>
          <ol>
            <li>点击<strong>「执行自动对账」</strong>按钮，系统自动对比 WMS 和 BMS 数据</li>
            <li>查看对账结果，状态包括：<el-tag size="small" type="success">已匹配</el-tag>、<el-tag size="small" type="warning">已处理</el-tag>、<el-tag size="small" type="danger">有差异</el-tag></li>
            <li>对有差异的记录点击<strong>「处理」</strong>按钮进行处理</li>
            <li>支持入库、出库、成本三种对账类型</li>
          </ol>
          <p><strong>温馨提示：</strong>差异金额超过 0.01 元将标记为"有差异"状态。</p>
        </div>
      </template>
    </el-alert>

    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParam">
        <el-form-item label="对账日期">
          <el-date-picker
            v-model="queryParam.reconDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="请选择日期"
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="对账类型">
          <el-select v-model="queryParam.reconType" placeholder="请选择" clearable style="width: 150px">
            <el-option label="入库对账" value="INBOUND" />
            <el-option label="出库对账" value="OUTBOUND" />
            <el-option label="成本对账" value="COST" />
          </el-select>
        </el-form-item>
        <el-form-item label="对账状态">
          <el-select v-model="queryParam.reconStatus" placeholder="请选择" clearable style="width: 120px">
            <el-option label="已匹配" value="MATCHED" />
            <el-option label="已处理" value="HANDLED" />
            <el-option label="有差异" value="DIFFERENCE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshRight /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="action-card">
      <el-button type="primary" icon="lightning" @click="handleAutoReconcile">
        执行自动对账
      </el-button>
      <el-button icon="refresh" @click="handleRefresh">
        刷新数据
      </el-button>
      <el-button icon="document" @click="handleExport">
        导出报表
      </el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>📋 对账记录</span>
          <div>
            <el-tag v-if="stats.total > 0" style="margin-right: 8px">共 {{ stats.total }} 条</el-tag>
            <el-tag v-if="stats.matched > 0" type="success" style="margin-right: 8px">
              已匹配 {{ stats.matched }}
            </el-tag>
            <el-tag v-if="stats.difference > 0" type="danger">
              有差异 {{ stats.difference }}
            </el-tag>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="dataList"
        border
        stripe
        style="width: 100%"
        :row-class-name="tableRowClassName"
      >
        <el-table-column type="index" label="序号" width="60" align="center" fixed />
        
        <el-table-column prop="reconNo" label="对账编号" width="180" />
        <el-table-column prop="documentNo" label="单据编号" width="150" />
        <el-table-column prop="reconType" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="getTypeTag(row.reconType)">
              {{ getTypeLabel(row.reconType) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="wmsQty" label="WMS 数量" width="100" align="right" />
        <el-table-column prop="wmsAmount" label="WMS 金额" width="130" align="right">
          <template #default="{ row }">¥{{ formatMoney(row.wmsAmount) }}</template>
        </el-table-column>
        
        <el-table-column prop="bmsQty" label="BMS 数量" width="100" align="right" />
        <el-table-column prop="bmsAmount" label="BMS 金额" width="130" align="right">
          <template #default="{ row }">¥{{ formatMoney(row.bmsAmount) }}</template>
        </el-table-column>
        
        <el-table-column prop="amountVariance" label="差异金额" width="130" align="right">
          <template #default="{ row }">
            <span :class="Math.abs(row.amountVariance) > 0.01 ? 'amount-negative' : 'amount-positive'">
              {{ Math.abs(row.amountVariance) > 0.01 ? '-' : '' }}¥{{ formatMoney(Math.abs(row.amountVariance)) }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column prop="reconStatus" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="getStatusTag(row.reconStatus)">
              {{ getStatusLabel(row.reconStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-tooltip content="查看详情" placement="top">
              <el-button link type="primary" icon="view" @click="handleDetail(row)" />
            </el-tooltip>
            
            <el-tooltip v-if="row.reconStatus === 'DIFFERENCE'" content="处理差异" placement="top">
              <el-button link type="warning" icon="edit" @click="handleHandle(row)" />
            </el-tooltip>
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

    <!-- 执行对账弹窗 -->
    <el-dialog 
      v-model="reconcileModal.visible" 
      title="⚡ 执行自动对账" 
      width="500px"
    >
      <el-form :model="reconcileForm" label-width="100px">
        <el-form-item label="对账日期" required>
          <el-date-picker
            v-model="reconcileForm.reconDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="请选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="对账类型" required>
          <el-select v-model="reconcileForm.reconType" placeholder="请选择" style="width: 100%">
            <el-option label="入库对账" value="INBOUND" />
            <el-option label="出库对账" value="OUTBOUND" />
            <el-option label="成本对账" value="COST" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="reconcileModal.visible = false">取消</el-button>
        <el-button type="primary" @click="handleReconcileOk" :loading="reconcileModal.loading">
          开始对账
        </el-button>
      </template>
    </el-dialog>

    <!-- 处理差异弹窗 -->
    <el-dialog 
      v-model="handleModal.visible" 
      title="🔧 处理对账差异" 
      width="600px"
    >
      <el-alert
        title="差异信息"
        type="warning"
        :closable="false"
        show-icon
        style="margin-bottom: 16px"
      >
        <div>
          <p><strong>单据编号：</strong>{{ handleForm.documentNo }}</p>
          <p><strong>WMS 金额：</strong>¥{{ formatMoney(handleForm.wmsAmount) }}</p>
          <p><strong>BMS 金额：</strong>¥{{ formatMoney(handleForm.bmsAmount) }}</p>
          <p><strong>差异金额：</strong>
            <span class="amount-negative">¥{{ formatMoney(Math.abs(handleForm.amountVariance)) }}</span>
          </p>
        </div>
      </el-alert>
      
      <el-form ref="handleFormRef" :model="handleForm" :rules="handleRules" label-width="100px">
        <el-form-item label="处理结果" required>
          <el-radio-group v-model="handleForm.handleResult">
            <el-radio value="AGREE_WMS">同意 WMS 数据</el-radio>
            <el-radio value="AGREE_BMS">同意 BMS 数据</el-radio>
            <el-radio value="MANUAL_ADJUST">手动调整</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="处理说明" required>
          <el-input 
            v-model="handleForm.handlerRemark" 
            type="textarea" 
            :rows="3"
            placeholder="请详细说明处理方式和原因"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="handleModal.visible = false">取消</el-button>
        <el-button type="primary" @click="handleHandleOk" :loading="handleModal.loading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, RefreshRight, Lightning } from '@element-plus/icons-vue'
import type { Reconciliation, ReconciliationQuery } from '@/types/bms'
import { list as getReconciliationList, executeAutoReconciliation, handleVariance } from '@/api/wms/bms/bmsReconciliation'

// ==================== 数据定义 ====================

// 查询参数
const queryParam = reactive<ReconciliationQuery>({
  reconDate: new Date().toISOString().split('T')[0],
  reconType: undefined,
  reconStatus: undefined,
  current: 1,
  size: 10
})

// 表格数据
const dataList = ref<Reconciliation[]>([])
const loading = ref(false)
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 统计信息
const stats = computed(() => ({
  total: pagination.total,
  matched: dataList.value.filter(r => r.reconStatus === 'MATCHED').length,
  difference: dataList.value.filter(r => r.reconStatus === 'DIFFERENCE').length
}))

// 对账弹窗
const reconcileModal = reactive({
  visible: false,
  loading: false
})

const reconcileForm = reactive({
  reconDate: new Date().toISOString().split('T')[0],
  reconType: 'INBOUND'
})

// 处理弹窗
const handleModal = reactive({
  visible: false,
  loading: false
})

const handleForm = reactive({
  reconId: 0,
  documentNo: '',
  wmsAmount: 0,
  bmsAmount: 0,
  amountVariance: 0,
  handleResult: 'AGREE_WMS',
  handlerRemark: ''
})

const handleFormRef = ref()

const handleRules = {
  handleResult: [{ required: true, message: '请选择处理结果', trigger: 'change' }],
  handlerRemark: [{ required: true, message: '请输入处理说明', trigger: 'blur' }]
}

// ==================== 方法定义 ====================

// 格式化金额
const formatMoney = (value: number | string) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 获取类型标签
const getTypeTag = (type: string) => {
  const map: Record<string, any> = {
    'INBOUND': '',
    'OUTBOUND': 'success',
    'COST': 'warning'
  }
  return map[type] || ''
}

// 获取类型标签文字
const getTypeLabel = (type: string) => {
  const map: Record<string, string> = {
    'INBOUND': '入库',
    'OUTBOUND': '出库',
    'COST': '成本'
  }
  return map[type] || type
}

// 获取状态标签
const getStatusTag = (status: string) => {
  const map: Record<string, any> = {
    'MATCHED': 'success',
    'HANDLED': '',
    'DIFFERENCE': 'danger'
  }
  return map[status] || ''
}

// 获取状态标签文字
const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    'MATCHED': '已匹配',
    'HANDLED': '已处理',
    'DIFFERENCE': '有差异'
  }
  return map[status] || status
}

// 表格行类名
const tableRowClassName = ({ row }: any) => {
  if (row.reconStatus === 'DIFFERENCE') return 'danger-row'
  return ''
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await getReconciliationList(queryParam) as any
    if ((res as any).code === 200) {
      dataList.value = (res as any).data?.records || []
      pagination.total = (res as any).data?.total || 0
    }
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  queryParam.reconDate = new Date().toISOString().split('T')[0]
  queryParam.reconType = undefined
  queryParam.reconStatus = undefined
  handleSearch()
}

// 执行自动对账
const handleAutoReconcile = () => {
  reconcileModal.visible = true
}

// 对账确认
const handleReconcileOk = async () => {
  reconcileModal.loading = true
  try {
    const res = await executeAutoReconciliation(
      reconcileForm.reconDate,
      reconcileForm.reconType
    ) as any
    
    if ((res as any).code === 200) {
      ElMessage.success(`对账完成！共生成${(res as any).data?.totalCount || 0}条记录`)
      reconcileModal.visible = false
      loadData()
    }
  } catch (error) {
    ElMessage.error('对账失败')
  } finally {
    reconcileModal.loading = false
  }
}

// 处理差异
const handleHandle = (row: any) => {
  Object.assign(handleForm, {
    reconId: row.reconId,
    documentNo: row.documentNo,
    wmsAmount: row.wmsAmount,
    bmsAmount: row.bmsAmount,
    amountVariance: row.amountVariance,
    handleResult: 'AGREE_WMS',
    handlerRemark: ''
  })
  handleModal.visible = true
}

// 处理确认
const handleHandleOk = async () => {
  if (!handleFormRef.value) return
  
  await handleFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      handleModal.loading = true
      try {
        const res = await handleVariance(
          handleForm.reconId,
          handleForm.handleResult,
          handleForm.handlerRemark
        ) as any
        
        if ((res as any).code === 200) {
          ElMessage.success('处理成功')
          handleModal.visible = false
          loadData()
        }
      } catch (error) {
        ElMessage.error('处理失败')
      } finally {
        handleModal.loading = false
      }
    }
  })
}

// 详情
const handleDetail = (row: any) => {
  ElMessageBox.alert(
    `<div>
      <p><strong>对账编号：</strong>${row.reconNo}</p>
      <p><strong>单据编号：</strong>${row.documentNo}</p>
      <p><strong>类型：</strong>${getTypeLabel(row.reconType)}</p>
      <p><strong>WMS 数量：</strong>${row.wmsQty}</p>
      <p><strong>WMS 金额：</strong>¥${formatMoney(row.wmsAmount)}</p>
      <p><strong>BMS 数量：</strong>${row.bmsQty}</p>
      <p><strong>BMS 金额：</strong>¥${formatMoney(row.bmsAmount)}</p>
      <p><strong>差异金额：</strong>¥${formatMoney(row.amountVariance)}</p>
      <p><strong>状态：</strong>${getStatusLabel(row.reconStatus)}</p>
    </div>`,
    '对账详情',
    { dangerouslyUseHTMLString: true }
  )
}

// 刷新
const handleRefresh = () => {
  loadData()
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能待实现')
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

.action-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.amount-positive {
  color: #67c23a;
  font-weight: 500;
}

.amount-negative {
  color: #f56c6c;
  font-weight: 500;
}

:deep(.el-table__row.danger-row) {
  background-color: #fef0f0 !important;
}
</style>
