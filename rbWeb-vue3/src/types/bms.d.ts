/**
 * BMS 模块通用类型定义
 */

// API 响应结构
export interface ApiResponse<T = any> {
  code: number
  msg: string
  data: T
}

// 分页响应结构
export interface PageResponse<T = any> {
  records: T[]
  total: number
  size: number
  current: number
}

// 预算实体
export interface Budget {
  budgetId: number
  budgetNo: string
  deptCode: string
  deptName: string
  budgetType: 'DEPT' | 'PROJECT'
  budgetYear: number
  budgetMonth: number
  budgetAmount: number
  actualAmount?: number
  executionRate: number
  remainingAmount: number
  controlFlag: 'Y' | 'N'
  status: 'ACTIVE' | 'INACTIVE'
  remark?: string
  createTime?: string
  updateTime?: string
}

// 成本分摊实体
export interface Allocation {
  allocationId: number
  ruleId: number
  costObjNo: string
  allocBaseQty: number
  allocationRatio: number
  allocatedAmount: number
  status: 'POSTED' | 'PENDING'
  remark?: string
  createTime?: string
}

// 对账记录实体
export interface Reconciliation {
  reconId: number
  reconNo: string
  documentNo: string
  reconType: 'INBOUND' | 'OUTBOUND' | 'COST'
  wmsQty: number
  wmsAmount: number
  bmsQty: number
  bmsAmount: number
  amountVariance: number
  reconStatus: 'MATCHED' | 'HANDLED' | 'DIFFERENCE'
  handleResult?: string
  handler?: string
  handleTime?: string
  remark?: string
}

// 毛利分析实体
export interface ProfitAnalysis {
  customerCode: string
  customerName: string
  salesRevenue: number
  cogsAmount: number
  grossProfit: number
  grossProfitRate: number
}

// 查询参数
export interface BudgetQuery {
  deptCode?: string
  year?: number
  month?: number
  current?: number
  size?: number
}

export interface AllocationQuery {
  ruleId?: number
  allocDate?: string
  costObjNo?: string
  current?: number
  size?: number
}

export interface ReconciliationQuery {
  reconDate?: string
  reconType?: string
  reconStatus?: string
  current?: number
  size?: number
}

export interface ProfitQuery {
  startDate?: string
  endDate?: string
  customerCode?: string
  materialCode?: string
}
