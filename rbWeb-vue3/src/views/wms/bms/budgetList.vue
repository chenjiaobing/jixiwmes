<template>
  <div class="app-container">
    <!-- 使用指引卡片 -->
    <el-alert
      title="💡 预算管理操作指引"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 16px"
    >
      <template #default>
        <div class="guide-content">
          <p><strong>快速入门：</strong></p>
          <ol>
            <li>点击<strong>「编制预算」</strong>按钮创建新的部门预算</li>
            <li>在列表中查看各月预算执行情况和预警状态</li>
            <li>对需要调整的预算点击<strong>「调整」</strong>进行修改</li>
            <li>黄色预警（≥80%）表示接近预算上限，红色预警（≥100%）表示已超预算</li>
          </ol>
          <p><strong>温馨提示：</strong>超预算且启用控制的部门将无法提交费用申请。</p>
        </div>
      </template>
    </el-alert>

    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParam">
        <el-form-item label="部门编码">
          <el-input 
            v-model="queryParam.deptCode" 
            placeholder="请输入部门编码" 
            clearable 
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="预算年度">
          <el-input-number 
            v-model="queryParam.year" 
            :min="2020" 
            :max="2030" 
            placeholder="请输入年份" 
            controls-position="right"
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item label="预算月份">
          <el-select v-model="queryParam.month" placeholder="请选择" clearable style="width: 120px">
            <el-option label="1 月" :value="1" />
            <el-option label="2 月" :value="2" />
            <el-option label="3 月" :value="3" />
            <el-option label="4 月" :value="4" />
            <el-option label="5 月" :value="5" />
            <el-option label="6 月" :value="6" />
            <el-option label="7 月" :value="7" />
            <el-option label="8 月" :value="8" />
            <el-option label="9 月" :value="9" />
            <el-option label="10 月" :value="10" />
            <el-option label="11 月" :value="11" />
            <el-option label="12 月" :value="12" />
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
      <el-button type="primary" icon="plus" @click="handleAdd">
        编制预算
      </el-button>
      <el-button icon="refresh" @click="handleRefresh">
        刷新数据
      </el-button>
      <el-button icon="download" @click="handleExport">
        导出 Excel
      </el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>📋 预算列表</span>
          <el-tag v-if="totalBudget > 0" type="success">
            共 {{ totalBudget }} 条预算记录
          </el-tag>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="dataList"
        border
        stripe
        style="width: 100%"
        :row-class-name="tableRowClassName"
        @sort-change="handleSortChange"
      >
        <el-table-column type="index" label="序号" width="60" align="center" fixed />
        
        <el-table-column prop="budgetNo" label="预算编号" width="180" sortable="custom" />
        
        <el-table-column prop="deptCode" label="部门编码" width="120" sortable="custom" />
        
        <el-table-column prop="deptName" label="部门名称" width="150" />
        
        <el-table-column prop="budgetType" label="预算类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.budgetType === 'DEPT' ? 'blue' : 'orange'" size="small">
              {{ row.budgetType === 'DEPT' ? '部门预算' : '项目预算' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="budgetYear" label="预算年度" width="90" align="center" sortable="custom" />
        
        <el-table-column prop="budgetMonth" label="月份" width="70" align="center" sortable="custom" />
        
        <el-table-column 
          prop="budgetAmount" 
          label="预算金额" 
          width="130" 
          align="right" 
          sortable="custom"
        >
          <template #default="{ row }">
            <span class="amount-positive">¥{{ formatMoney(row.budgetAmount) }}</span>
          </template>
        </el-table-column>
        
        <el-table-column 
          prop="actualAmount" 
          label="实际金额" 
          width="130" 
          align="right" 
          sortable="custom"
        >
          <template #default="{ row }">
            <span :class="row.actualAmount > row.budgetAmount ? 'amount-negative' : 'amount-positive'">
              ¥{{ formatMoney(row.actualAmount) }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column 
          prop="executionRate" 
          label="执行率" 
          width="150" 
          align="center" 
          sortable="custom"
        >
          <template #default="{ row }">
            <el-progress 
              :percentage="(row.executionRate * 100).toFixed(1)" 
              :status="getProgressStatus(row.executionRate)"
              :format="percent => percent.toFixed(1) + '%'"
            />
          </template>
        </el-table-column>
        
        <el-table-column prop="remainingAmount" label="剩余金额" width="130" align="right" sortable="custom">
          <template #default="{ row }">
            <span :class="row.remainingAmount < 0 ? 'amount-negative' : 'amount-positive'">
              ¥{{ formatMoney(row.remainingAmount) }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column prop="controlFlag" label="控制方式" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.controlFlag === 'Y' ? 'danger' : 'info'" size="small">
              {{ row.controlFlag === 'Y' ? '强控' : '弱控' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'" size="small">
              {{ row.status === 'ACTIVE' ? '生效' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-tooltip content="查看详情" placement="top">
              <el-button link type="primary" icon="view" @click="handleQuery(row)" />
            </el-tooltip>
            
            <el-tooltip content="预算调整" placement="top">
              <el-button link type="warning" icon="edit" @click="handleAdjust(row)" />
            </el-tooltip>
            
            <el-tooltip content="删除预算" placement="top">
              <el-button 
                link 
                type="danger" 
                icon="delete" 
                @click="handleDelete(row)"
                :disabled="row.status === 'ACTIVE'"
              />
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

    <!-- 编制预算弹窗 -->
    <el-dialog 
      v-model="addModal.visible" 
      title="📝 编制预算" 
      width="650px"
      :close-on-click-modal="false"
    >
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="120px">
        <el-form-item label="部门编码" required>
          <el-input v-model="addForm.deptCode" placeholder="请输入部门编码" maxlength="50" show-word-limit />
        </el-form-item>
        
        <el-form-item label="部门名称" required>
          <el-input v-model="addForm.deptName" placeholder="请输入部门名称" maxlength="100" show-word-limit />
        </el-form-item>
        
        <el-form-item label="预算类型" required>
          <el-radio-group v-model="addForm.budgetType">
            <el-radio value="DEPT">部门预算</el-radio>
            <el-radio value="PROJECT">项目预算</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="预算年度" required>
          <el-input-number v-model="addForm.budgetYear" :min="2020" :max="2030" controls-position="right" />
        </el-form-item>
        
        <el-form-item label="预算月份" required>
          <el-select v-model="addForm.budgetMonth" placeholder="请选择月份" style="width: 100%">
            <el-option label="1 月" :value="1" />
            <el-option label="2 月" :value="2" />
            <el-option label="3 月" :value="3" />
            <el-option label="4 月" :value="4" />
            <el-option label="5 月" :value="5" />
            <el-option label="6 月" :value="6" />
            <el-option label="7 月" :value="7" />
            <el-option label="8 月" :value="8" />
            <el-option label="9 月" :value="9" />
            <el-option label="10 月" :value="10" />
            <el-option label="11 月" :value="11" />
            <el-option label="12 月" :value="12" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="预算金额" required>
          <el-input-number 
            v-model="addForm.budgetAmount" 
            :min="0" 
            :precision="2" 
            :step="1000"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="控制方式">
          <el-radio-group v-model="addForm.controlFlag">
            <el-radio value="Y">强控（超预算禁止）</el-radio>
            <el-radio value="N">弱控（仅预警）</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="备注说明">
          <el-input 
            v-model="addForm.remark" 
            type="textarea" 
            :rows="3"
            placeholder="请输入备注说明（选填）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="addModal.visible = false">取消</el-button>
        <el-button type="primary" @click="handleAddOk" :loading="addModal.loading">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 预算调整弹窗 -->
    <el-dialog 
      v-model="adjustModal.visible" 
      title="🔄 预算调整" 
      width="600px"
      :close-on-click-modal="false"
    >
      <el-alert
        title="调整前信息"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 16px"
      >
        <div>
          <p><strong>预算编号：</strong>{{ adjustForm.budgetNo }}</p>
          <p><strong>部门：</strong>{{ adjustForm.deptName }}</p>
          <p><strong>原预算金额：</strong>¥{{ formatMoney(adjustForm.budgetAmount) }}</p>
          <p><strong>已执行金额：</strong>¥{{ formatMoney(adjustForm.actualAmount) }}</p>
          <p><strong>执行率：</strong>{{ (adjustForm.executionRate * 100).toFixed(2) }}%</p>
        </div>
      </el-alert>
      
      <el-form ref="adjustFormRef" :model="adjustForm" :rules="adjustRules" label-width="120px">
        <el-form-item label="调整后金额" required>
          <el-input-number 
            v-model="adjustForm.newBudgetAmount" 
            :min="0" 
            :precision="2"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="调整原因" required>
          <el-input 
            v-model="adjustForm.adjustReason" 
            type="textarea" 
            :rows="3"
            placeholder="请详细说明调整原因"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="adjustModal.visible = false">取消</el-button>
        <el-button type="primary" @click="handleAdjustOk" :loading="adjustModal.loading">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog 
      v-model="detailModal.visible" 
      title="📊 预算执行详情" 
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="预算编号">{{ detailData.budgetNo }}</el-descriptions-item>
        <el-descriptions-item label="部门名称">{{ detailData.deptName }}</el-descriptions-item>
        <el-descriptions-item label="预算类型">
          <el-tag size="small">{{ detailData.budgetType === 'DEPT' ? '部门预算' : '项目预算' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预算期间">
          {{ detailData.budgetYear }}年{{ detailData.budgetMonth }}月
        </el-descriptions-item>
        <el-descriptions-item label="预算金额">
          <span class="amount-positive">¥{{ formatMoney(detailData.budgetAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="实际金额">
          <span :class="detailData.actualAmount > detailData.budgetAmount ? 'amount-negative' : 'amount-positive'">
            ¥{{ formatMoney(detailData.actualAmount) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="执行率" :span="2">
          <el-progress 
            :percentage="(detailData.executionRate * 100).toFixed(1)" 
            :status="getProgressStatus(detailData.executionRate)"
            :format="percent => percent.toFixed(1) + '%' + (detailData.executionRate >= 1 ? '（已超预算）' : '')"
          />
        </el-descriptions-item>
        <el-descriptions-item label="剩余金额" :span="2">
          <span :class="detailData.remainingAmount < 0 ? 'amount-negative' : 'amount-positive'">
            ¥{{ formatMoney(detailData.remainingAmount) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="控制方式">
          <el-tag size="small" :type="detailData.controlFlag === 'Y' ? 'danger' : 'info'">
            {{ detailData.controlFlag === 'Y' ? '强控' : '弱控' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag size="small" :type="detailData.status === 'ACTIVE' ? 'success' : 'info'">
            {{ detailData.status === 'ACTIVE' ? '生效中' : '已停用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { Search, RefreshRight } from '@element-plus/icons-vue'
import type { Budget, BudgetQuery, ApiResponse, PageResponse } from '@/types/bms'
import { list as getBudgetList, createBudget, adjustBudget } from '@/api/wms/bms/bmsBudget'

// 扩展 API 响应类型
interface ExtendedPageResponse extends PageResponse<Budget> {}
interface ExtendedApiResponse extends ApiResponse<ExtendedPageResponse> {}

// ==================== 数据定义 ====================

// 查询参数
const queryParam = reactive({
  deptCode: '',
  year: new Date().getFullYear(),
  month: undefined as number | undefined,
  current: 1,
  size: 10
})

// 表格数据
const dataList = ref<Budget[]>([])
const loading = ref(false)
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})
const totalBudget = ref(0)

// 添加弹窗
const addModal = reactive({
  visible: false,
  loading: false
})

const addForm = reactive({
  deptCode: '',
  deptName: '',
  budgetType: 'DEPT',
  budgetYear: new Date().getFullYear(),
  budgetMonth: 1,
  budgetAmount: 0,
  controlFlag: 'N',
  remark: ''
})

const addFormRef = ref()

const addRules = {
  deptCode: [{ required: true, message: '请输入部门编码', trigger: 'blur' }],
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  budgetType: [{ required: true, message: '请选择预算类型', trigger: 'change' }],
  budgetYear: [{ required: true, message: '请选择预算年度', trigger: 'change' }],
  budgetMonth: [{ required: true, message: '请选择预算月份', trigger: 'change' }],
  budgetAmount: [{ required: true, message: '请输入预算金额', trigger: 'change' }]
}

// 调整弹窗
const adjustModal = reactive({
  visible: false,
  loading: false
})

const adjustForm = reactive({
  budgetId: 0,
  budgetNo: '',
  deptName: '',
  budgetAmount: 0,
  actualAmount: 0,
  executionRate: 0,
  newBudgetAmount: 0,
  adjustReason: ''
})

const adjustFormRef = ref()

const adjustRules = {
  newBudgetAmount: [{ required: true, message: '请输入调整后金额', trigger: 'change' }],
  adjustReason: [{ required: true, message: '请输入调整原因', trigger: 'blur' }]
}

// 详情弹窗
const detailModal = reactive({
  visible: false
})

const detailData = reactive({
  budgetNo: '',
  deptName: '',
  budgetType: '',
  budgetYear: 0,
  budgetMonth: 0,
  budgetAmount: 0,
  actualAmount: 0,
  executionRate: 0,
  remainingAmount: 0,
  controlFlag: '',
  status: '',
  remark: ''
})

// ==================== 方法定义 ====================

// 格式化金额
const formatMoney = (value: number | string) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 获取进度条状态
const getProgressStatus = (rate: number) => {
  if (rate >= 1) return 'exception'
  if (rate >= 0.8) return 'warning'
  return 'success'
}

// 表格行类名
const tableRowClassName = ({ row }: any) => {
  if (row.executionRate >= 1) return 'warning-row'
  if (row.executionRate >= 0.8) return 'alert-row'
  return ''
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await getBudgetList(queryParam) as any as ExtendedApiResponse
    if (res.code === 200) {
      dataList.value = res.data?.records || []
      pagination.total = res.data?.total || 0
      totalBudget.value = pagination.total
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
  queryParam.deptCode = ''
  queryParam.year = new Date().getFullYear()
  queryParam.month = undefined
  handleSearch()
}

// 编制预算
const handleAdd = () => {
  // 重置表单
  Object.assign(addForm, {
    deptCode: '',
    deptName: '',
    budgetType: 'DEPT',
    budgetYear: new Date().getFullYear(),
    budgetMonth: 1,
    budgetAmount: 0,
    controlFlag: 'N',
    remark: ''
  })
  addModal.visible = true
}

// 添加确认
const handleAddOk = async () => {
  if (!addFormRef.value) return
  
  await addFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      addModal.loading = true
      try {
        const res = await createBudget(addForm) as any
        if ((res as any).code === 200) {
          ElMessage.success('预算编制成功')
          addModal.visible = false
          loadData()
        }
      } catch (error) {
        ElMessage.error('预算编制失败')
      } finally {
        addModal.loading = false
      }
    }
  })
}

// 查看详情
const handleQuery = (row: any) => {
  Object.assign(detailData, row)
  detailModal.visible = true
}

// 预算调整
const handleAdjust = (row: any) => {
  Object.assign(adjustForm, {
    budgetId: row.budgetId,
    budgetNo: row.budgetNo,
    deptName: row.deptName,
    budgetAmount: row.budgetAmount,
    actualAmount: row.actualAmount || 0,
    executionRate: row.executionRate || 0,
    newBudgetAmount: row.budgetAmount,
    adjustReason: ''
  })
  adjustModal.visible = true
}

// 调整确认
const handleAdjustOk = async () => {
  if (!adjustFormRef.value) return
  
  await adjustFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      // 检查调整幅度
      const changeRate = Math.abs(adjustForm.newBudgetAmount - adjustForm.budgetAmount) / adjustForm.budgetAmount * 100
      if (changeRate > 50) {
        try {
          await ElMessageBox.confirm(
            `调整幅度超过${changeRate.toFixed(1)}%，是否需要继续？`,
            '大幅调整提醒',
            {
              confirmButtonText: '继续',
              cancelButtonText: '取消',
              type: 'warning'
            }
          )
        } catch {
          return
        }
      }
      
      adjustModal.loading = true
      try {
        const res = await adjustBudget(adjustForm.budgetId, adjustForm.newBudgetAmount, adjustForm.adjustReason)
        if (res.code === 200) {
          ElMessage.success('预算调整成功')
          
          // 发送通知
          ElNotification({
            title: '预算调整成功',
            message: `${adjustForm.deptName}的预算已调整为¥${formatMoney(adjustForm.newBudgetAmount)}`,
            type: 'success',
            duration: 3000
          })
          
          adjustModal.visible = false
          loadData()
        }
      } catch (error) {
        ElMessage.error('预算调整失败')
      } finally {
        adjustModal.loading = false
      }
    }
  })
}

// 删除
const handleDelete = (row: any) => {
  if (row.status === 'ACTIVE') {
    ElMessage.warning('请先停用再生效删除')
    return
  }
  
  ElMessageBox.confirm(
    `确定要删除预算"${row.budgetNo}"吗？此操作不可恢复！`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // TODO: 调用删除 API
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 刷新
const handleRefresh = () => {
  loadData()
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能待实现')
}

// 排序变化
const handleSortChange = () => {
  loadData()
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

:deep(.el-table__row.warning-row) {
  background-color: #fef0f0 !important;
}

:deep(.el-table__row.alert-row) {
  background-color: #fdf6ec !important;
}
</style>
