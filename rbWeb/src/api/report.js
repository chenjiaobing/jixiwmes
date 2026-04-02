/**
 * 报表分析系统 API 封装
 */

import request from '@/utils/request'

/**
 * 查询销售计划执行列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function querySalesPlanList(params) {
  return request({
    url: '/api/report/sales-plan/list',
    method: 'get',
    params
  })
}

/**
 * 统计销售计划执行情况
 * @param {Object} params 统计参数
 * @returns {Promise}
 */
export function statisticsSalesPlan(params) {
  return request({
    url: '/api/report/sales-plan/statistics',
    method: 'get',
    params
  })
}

/**
 * 查询月度汇总数据
 * @param {String} statsMonth 统计月份
 * @param {String} customerCode 客户编码
 * @returns {Promise}
 */
export function queryMonthlyStats(statsMonth, customerCode) {
  return request({
    url: '/api/report/sales-plan/monthly-stats',
    method: 'get',
    params: { statsMonth, customerCode }
  })
}

/**
 * 分析执行率趋势
 * @param {String} startDate 开始日期
 * @param {String} endDate 结束日期
 * @returns {Promise}
 */
export function analyzeExecutionTrend(startDate, endDate) {
  return request({
    url: '/api/report/sales-plan/trend',
    method: 'get',
    params: { startDate, endDate }
  })
}

/**
 * 统计延迟原因分布
 * @param {String} statsMonth 统计月份
 * @returns {Promise}
 */
export function analyzeDelayReasons(statsMonth) {
  return request({
    url: '/api/report/sales-plan/delay-reasons',
    method: 'get',
    params: { statsMonth }
  })
}

/**
 * 导出 Excel
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function exportToExcel(params) {
  return request({
    url: '/api/report/sales-plan/export',
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}

// ==================== Task 2: 采购及时率报表 ====================

/**
 * 查询采购订单列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function queryPurchaseOrderList(params) {
  return request({
    url: '/api/report/purchase-timeliness/list',
    method: 'get',
    params
  })
}

/**
 * 统计采购订单执行情况
 * @param {Object} params 统计参数
 * @returns {Promise}
 */
export function statisticsPurchaseOrder(params) {
  return request({
    url: '/api/report/purchase-timeliness/statistics',
    method: 'get',
    params
  })
}

/**
 * 查询供应商交货月度汇总
 * @param {String} statsMonth 统计月份
 * @param {String} supplierCode 供应商编码
 * @returns {Promise}
 */
export function querySupplierMonthlyStats(statsMonth, supplierCode) {
  return request({
    url: '/api/report/purchase-timeliness/supplier-stats',
    method: 'get',
    params: { statsMonth, supplierCode }
  })
}

/**
 * 分析供应商交货及时率趋势
 * @param {String} startDate 开始日期
 * @param {String} endDate 结束日期
 * @returns {Promise}
 */
export function analyzeSupplierDeliveryTrend(startDate, endDate) {
  return request({
    url: '/api/report/purchase-timeliness/trend',
    method: 'get',
    params: { startDate, endDate }
  })
}

/**
 * 统计延迟原因分布
 * @param {String} statsMonth 统计月份
 * @returns {Promise}
 */
export function analyzeDelayReasonsForPurchase(statsMonth) {
  return request({
    url: '/api/report/purchase-timeliness/delay-reasons',
    method: 'get',
    params: { statsMonth }
  })
}

/**
 * 导出采购订单执行数据为 Excel
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function exportPurchaseToExcel(params) {
  return request({
    url: '/api/report/purchase-timeliness/export',
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}

// ==================== Task 3: 缺料统计分析报表 ====================

/**
 * 查询缺料统计列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function queryMaterialShortageList(params) {
  return request({
    url: '/api/report/material-shortage/list',
    method: 'get',
    params
  })
}

/**
 * 统计缺料情况
 * @param {Object} params 统计参数
 * @returns {Promise}
 */
export function statisticsMaterialShortage(params) {
  return request({
    url: '/api/report/material-shortage/statistics',
    method: 'get',
    params
  })
}

/**
 * 查询仓库缺料汇总
 * @param {String} statsDate 统计日期
 * @param {String} warehouseCode 仓库编码
 * @returns {Promise}
 */
export function queryWarehouseShortageSummary(statsDate, warehouseCode) {
  return request({
    url: '/api/report/material-shortage/warehouse-summary',
    method: 'get',
    params: { statsDate, warehouseCode }
  })
}

/**
 * 分析缺料趋势
 * @param {String} startDate 开始日期
 * @param {String} endDate 结束日期
 * @returns {Promise}
 */
export function analyzeShortageTrend(startDate, endDate) {
  return request({
    url: '/api/report/material-shortage/trend',
    method: 'get',
    params: { startDate, endDate }
  })
}

/**
 * 统计缺料等级分布
 * @param {String} statsDate 统计日期
 * @returns {Promise}
 */
export function analyzeShortageLevelDistribution(statsDate) {
  return request({
    url: '/api/report/material-shortage/level-distribution',
    method: 'get',
    params: { statsDate }
  })
}

/**
 * 导出缺料数据为 Excel
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function exportMaterialShortageToExcel(params) {
  return request({
    url: '/api/report/material-shortage/export',
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}

// ==================== Task 4: 供应商绩效报表 ====================

/**
 * 查询供应商绩效列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function querySupplierPerformanceList(params) {
  return request({
    url: '/api/report/supplier-performance/list',
    method: 'get',
    params
  })
}

/**
 * 统计供应商绩效情况
 * @param {Object} params 统计参数
 * @returns {Promise}
 */
export function statisticsSupplierPerformance(params) {
  return request({
    url: '/api/report/supplier-performance/statistics',
    method: 'get',
    params
  })
}

/**
 * 查询供应商绩效排名 TOP10
 * @param {String} statsMonth 统计月份
 * @returns {Promise}
 */
export function queryTop10Suppliers(statsMonth) {
  return request({
    url: '/api/report/supplier-performance/top10',
    method: 'get',
    params: { statsMonth }
  })
}

/**
 * 分析供应商绩效趋势
 * @param {String} supplierCode 供应商编码
 * @param {String} startDate 开始日期
 * @param {String} endDate 结束日期
 * @returns {Promise}
 */
export function analyzeSupplierPerformanceTrend(supplierCode, startDate, endDate) {
  return request({
    url: '/api/report/supplier-performance/trend',
    method: 'get',
    params: { supplierCode, startDate, endDate }
  })
}

/**
 * 统计绩效等级分布
 * @param {String} statsMonth 统计月份
 * @returns {Promise}
 */
export function analyzePerformanceLevelDistribution(statsMonth) {
  return request({
    url: '/api/report/supplier-performance/level-distribution',
    method: 'get',
    params: { statsMonth }
  })
}

/**
 * 导出供应商绩效数据为 Excel
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function exportSupplierPerformanceToExcel(params) {
  return request({
    url: '/api/report/supplier-performance/export',
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}

// ==================== Phase 5 Task 1: 销售智能预测系统 ====================

/**
 * 查询销售预测列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function querySalesForecastList(params) {
  return request({
    url: '/api/report/sales-forecast/list',
    method: 'get',
    params
  })
}

/**
 * 统计销售预测情况
 * @param {Object} params 统计参数
 * @returns {Promise}
 */
export function statisticsSalesForecast(params) {
  return request({
    url: '/api/report/sales-forecast/statistics',
    method: 'get',
    params
  })
}

/**
 * 生成销售预测 (AI 算法)
 * @param {Object} params 预测参数
 * @returns {Promise}
 */
export function generateSalesForecast(params) {
  return request({
    url: '/api/report/sales-forecast/generate',
    method: 'post',
    data: params
  })
}

/**
 * 分析销售预测趋势
 * @param {String} startDate 开始日期
 * @param {String} endDate 结束日期
 * @returns {Promise}
 */
export function analyzeSalesForecastTrend(startDate, endDate) {
  return request({
    url: '/api/report/sales-forecast/trend',
    method: 'get',
    params: { startDate, endDate }
  })
}

/**
 * 查询算法配置
 * @returns {Promise}
 */
export function queryAlgorithmConfig() {
  return request({
    url: '/api/report/sales-forecast/algorithms',
    method: 'get'
  })
}

/**
 * 查询预测准确率评估
 * @param {String} evaluationDate 评估日期
 * @returns {Promise}
 */
export function queryAccuracyEvaluation(evaluationDate) {
  return request({
    url: '/api/report/sales-forecast/accuracy-evaluation',
    method: 'get',
    params: { evaluationDate }
  })
}

// ==================== Phase 5 Task 2: 库存优化与智能补货 ====================

/**
 * 查询库存优化策略列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function queryOptimizationStrategyList(params) {
  return request({
    url: '/api/report/inventory-optimization/strategy/list',
    method: 'get',
    params
  })
}

/**
 * 计算经济订货批量 (EOQ)
 * @param {Object} params 计算参数
 * @returns {Promise}
 */
export function calculateEOQ(params) {
  return request({
    url: '/api/report/inventory-optimization/calculate/eoq',
    method: 'post',
    data: params
  })
}

/**
 * 计算安全库存和再订货点
 * @param {Object} params 计算参数
 * @returns {Promise}
 */
export function calculateSafetyStock(params) {
  return request({
    url: '/api/report/inventory-optimization/calculate/safety-stock',
    method: 'post',
    data: params
  })
}

/**
 * 生成智能补货建议
 * @param {Object} params 补货参数
 * @returns {Promise}
 */
export function generateReplenishment(params) {
  return request({
    url: '/api/report/inventory-optimization/replenishment/generate',
    method: 'post',
    data: params
  })
}

/**
 * 查询库存周转分析
 * @param {String} startDate 开始日期
 * @param {String} endDate 结束日期
 * @param {String} materialCode 物料编码
 * @returns {Promise}
 */
export function queryInventoryTurnoverAnalysis(startDate, endDate, materialCode) {
  return request({
    url: '/api/report/inventory-optimization/turnover/analysis',
    method: 'get',
    params: { startDate, endDate, materialCode }
  })
}

/**
 * 查询库存预警
 * @param {String} warningType 预警类型
 * @param {String} warehouseCode 仓库编码
 * @returns {Promise}
 */
export function queryInventoryWarning(warningType, warehouseCode) {
  return request({
    url: '/api/report/inventory-optimization/warning/list',
    method: 'get',
    params: { warningType, warehouseCode }
  })
}

// ==================== Phase 5 Task 3: 供应商风险评估与预警 ====================

/**
 * 查询风险评估指标列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function queryRiskIndicatorList(params) {
  return request({
    url: '/api/report/supplier-risk/indicator/list',
    method: 'get',
    params
  })
}

/**
 * 计算供应商综合风险评分
 * @param {String} supplierCode 供应商编码
 * @param {Object} params 计算参数
 * @returns {Promise}
 */
export function calculateSupplierRiskScore(supplierCode, params) {
  return request({
    url: `/api/report/supplier-risk/calculate/${supplierCode}`,
    method: 'post',
    data: params
  })
}

/**
 * 生成风险预警
 * @param {String} supplierCode 供应商编码
 * @returns {Promise}
 */
export function generateRiskWarning(supplierCode) {
  return request({
    url: `/api/report/supplier-risk/warning/generate/${supplierCode}`,
    method: 'post'
  })
}

/**
 * 查询供应商风险概览
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function querySupplierRiskOverview(params) {
  return request({
    url: '/api/report/supplier-risk/overview',
    method: 'get',
    params
  })
}

/**
 * 处理风险预警
 * @param {Object} params 处理参数
 * @returns {Promise}
 */
export function handleRiskWarning(params) {
  return request({
    url: '/api/report/supplier-risk/warning/handle',
    method: 'post',
    data: params
  })
}
