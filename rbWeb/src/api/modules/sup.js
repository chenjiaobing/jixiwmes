/**
 * 供应商协同门户 (sup) 模块 API 接口 - rbWeb (Vue2)
 * 
 * @author AI Assistant
 * @date 2026-04-01
 */

import { axios } from '@/utils/request'

const api = {
  supplier: '/wms/sup/supplierInfo',
  delivery: '/wms/sup/deliverySchedule',
  reconciliation: '/wms/sup/reconciliation',
  credit: '/wms/sup/credit'
}

export default api

// ==================== 供应商管理相关 ====================

/**
 * 获取供应商列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getSupplierList(params) {
  return axios.get(api.supplier + '/list', params)
}

/**
 * 获取供应商详情
 * @param {String} id - 供应商 ID
 * @returns {Promise}
 */
export function getSupplierDetail(id) {
  return axios.get(api.supplier + '/queryById', { id })
}

/**
 * 新增供应商
 * @param {Object} data - 供应商数据
 * @returns {Promise}
 */
export function addSupplier(data) {
  return axios.post(api.supplier + '/add', data)
}

/**
 * 编辑供应商
 * @param {Object} data - 供应商数据 (包含 id)
 * @returns {Promise}
 */
export function updateSupplier(data) {
  return axios.put(api.supplier + '/edit', data)
}

/**
 * 删除供应商
 * @param {String} id - 供应商 ID
 * @returns {Promise}
 */
export function deleteSupplier(id) {
  return axios.delete(api.supplier + '/delete', { id })
}

/**
 * 批量删除供应商
 * @param {Array} ids - 供应商 ID 数组
 * @returns {Promise}
 */
export function batchDeleteSupplier(ids) {
  return axios.delete(api.supplier + '/deleteBatch', { ids })
}

/**
 * 导出供应商 Excel
 * @param {Object} params - 查询参数
 * @returns {String} - 导出 URL
 */
export function exportSupplierExcel(params) {
  const queryParams = new URLSearchParams(params).toString()
  return `${api.supplier}/exportXls?${queryParams}`
}

/**
 * 评估供应商信用
 * @param {String} supplierCode - 供应商编码
 * @returns {Promise}
 */
export function assessCredit(supplierCode) {
  return axios.get(api.credit + '/assess', { supplierCode })
}

/**
 * 获取供应商绩效统计
 * @param {String} supplierCode - 供应商编码
 * @param {String} yearMonth - 年月 (yyyy-MM)
 * @returns {Promise}
 */
export function getPerformanceStats(supplierCode, yearMonth) {
  return axios.get(api.credit + '/performanceStats', { supplierCode, yearMonth })
}

// ==================== 交货计划相关 ====================

/**
 * 获取交货计划列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getDeliveryScheduleList(params) {
  return axios.get(api.delivery + '/list', params)
}

/**
 * 创建交货计划
 * @param {Object} data - 交货计划数据
 * @returns {Promise}
 */
export function createDeliverySchedule(data) {
  return axios.post(api.delivery + '/create', data)
}

/**
 * 更新交货计划
 * @param {Object} data - 交货计划数据 (包含 id)
 * @returns {Promise}
 */
export function updateDeliverySchedule(data) {
  return axios.put(api.delivery + '/update', data)
}

/**
 * 删除交货计划
 * @param {String} id - 交货计划 ID
 * @returns {Promise}
 */
export function deleteDeliverySchedule(id) {
  return axios.delete(api.delivery + '/delete', { id })
}

/**
 * 确认交货
 * @param {Object} data - 交货确认数据
 * @returns {Promise}
 */
export function confirmDelivery(data) {
  return axios.post(api.delivery + '/confirm', data)
}

/**
 * 取消交货计划
 * @param {Object} data - 取消数据
 * @returns {Promise}
 */
export function cancelDeliverySchedule(data) {
  return axios.post(api.delivery + '/cancel', data)
}

/**
 * 批量创建交货计划
 * @param {Array} schedules - 交货计划数组
 * @returns {Promise}
 */
export function batchCreateDeliverySchedules(schedules) {
  return axios.post(api.delivery + '/batchCreate', schedules)
}

// ==================== 对账管理相关 ====================

/**
 * 获取对账单列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getReconciliationList(params) {
  return axios.get(api.reconciliation + '/list', params)
}

/**
 * 创建对账单
 * @param {Object} data - 对账单数据
 * @returns {Promise}
 */
export function createReconciliation(data) {
  return axios.post(api.reconciliation + '/create', data)
}

/**
 * 确认对账
 * @param {Object} data - 确认数据
 * @returns {Promise}
 */
export function confirmReconciliation(data) {
  return axios.post(api.reconciliation + '/confirm', data)
}

/**
 * 取消对账
 * @param {Object} data - 取消数据
 * @returns {Promise}
 */
export function cancelReconciliation(data) {
  return axios.post(api.reconciliation + '/cancel', data)
}

/**
 * 导出对账报表
 * @param {String} supplierCode - 供应商编码
 * @param {String} yearMonth - 年月
 * @returns {String} - 导出 URL
 */
export function exportReconciliationReport(supplierCode, yearMonth) {
  return `${api.reconciliation}/exportReport?supplierCode=${supplierCode}&yearMonth=${yearMonth}`
}

/**
 * 批量生成对账单
 * @param {Array} supplierCodes - 供应商编码数组
 * @param {String} yearMonth - 年月
 * @returns {Promise}
 */
export function batchGenerateReconciliations(supplierCodes, yearMonth) {
  return axios.post(api.reconciliation + '/batchGenerate', { supplierCodes, yearMonth })
}

/**
 * 获取对账单详情
 * @param {String} id - 对账单 ID
 * @returns {Promise}
 */
export function getReconciliationDetail(id) {
  return axios.get(api.reconciliation + '/detail', { id })
}
