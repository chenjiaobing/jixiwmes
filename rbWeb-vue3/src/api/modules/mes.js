/**
 * MES 生产管理模块 API 接口 - rbWeb-vue3 (Vue 3)
 * 
 * @author AI Assistant
 * @date 2026-04-02
 */

import { axios } from '@/utils/request'

const api = {
  productionOrder: '/wms/mes/productionOrder',
  operationPlan: '/wms/mes/operationPlan'
}

export default api

// ==================== 生产工单相关 ====================

/**
 * 获取生产工单列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getProductionOrderList(params) {
  return axios.get(api.productionOrder + '/list', params)
}

/**
 * 获取工单详情
 * @param {String} id - 工单 ID
 * @returns {Promise}
 */
export function getProductionOrderDetail(id) {
  return axios.get(api.productionOrder + '/queryById', { id })
}

/**
 * 新建工单
 * @param {Object} data - 工单数据
 * @returns {Promise}
 */
export function addProductionOrder(data) {
  return axios.post(api.productionOrder + '/add', data)
}

/**
 * 编辑工单
 * @param {Object} data - 工单数据 (包含 id)
 * @returns {Promise}
 */
export function updateProductionOrder(data) {
  return axios.put(api.productionOrder + '/edit', data)
}

/**
 * 删除工单
 * @param {String} id - 工单 ID
 * @returns {Promise}
 */
export function deleteProductionOrder(id) {
  return axios.delete(api.productionOrder + '/delete', { id })
}

/**
 * 批量删除工单
 * @param {Array} ids - 工单 ID 数组
 * @returns {Promise}
 */
export function batchDeleteProductionOrder(ids) {
  return axios.delete(api.productionOrder + '/deleteBatch', { ids })
}

/**
 * 下达工单
 * @param {String} orderNo - 工单编号
 * @returns {Promise}
 */
export function releaseOrder(orderNo) {
  return axios.post(api.productionOrder + '/release', { orderNo })
}

/**
 * 开始生产
 * @param {String} orderNo - 工单编号
 * @returns {Promise}
 */
export function startProduction(orderNo) {
  return axios.post(api.productionOrder + '/start', { orderNo })
}

/**
 * 完工汇报
 * @param {String} orderNo - 工单编号
 * @param {Number} completedQty - 完成数量
 * @param {Number} rejectQty - 不合格数量
 * @returns {Promise}
 */
export function finishReport(orderNo, completedQty, rejectQty) {
  return axios.post(api.productionOrder + '/finishReport', { 
    orderNo, 
    completedQty, 
    rejectQty 
  })
}

/**
 * 关闭工单
 * @param {String} orderNo - 工单编号
 * @returns {Promise}
 */
export function closeOrder(orderNo) {
  return axios.post(api.productionOrder + '/close', { orderNo })
}

/**
 * 获取工单进度
 * @param {String} orderNo - 工单编号
 * @returns {Promise}
 */
export function getOrderProgress(orderNo) {
  return axios.get(api.productionOrder + '/progress', { orderNo })
}

/**
 * 批量创建工单
 * @param {Array} orders - 工单数组
 * @returns {Promise}
 */
export function batchCreateProductionOrders(orders) {
  return axios.post(api.productionOrder + '/batchCreate', orders)
}

// ==================== 工序计划相关 ====================

/**
 * 获取工序计划列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getOperationPlanList(params) {
  return axios.get(api.operationPlan + '/list', params)
}

/**
 * 根据工单号查询工序列表
 * @param {String} orderNo - 工单编号
 * @returns {Promise}
 */
export function getOperationsByOrder(orderNo) {
  return axios.get(api.operationPlan + '/listByOrder', { orderNo })
}

/**
 * 获取工序详情
 * @param {String} id - 工序 ID
 * @returns {Promise}
 */
export function getOperationDetail(id) {
  return axios.get(api.operationPlan + '/queryById', { id })
}

/**
 * 新建工序
 * @param {Object} data - 工序数据
 * @returns {Promise}
 */
export function addOperation(data) {
  return axios.post(api.operationPlan + '/add', data)
}

/**
 * 编辑工序
 * @param {Object} data - 工序数据 (包含 id)
 * @returns {Promise}
 */
export function updateOperation(data) {
  return axios.put(api.operationPlan + '/edit', data)
}

/**
 * 删除工序
 * @param {String} id - 工序 ID
 * @returns {Promise}
 */
export function deleteOperation(id) {
  return axios.delete(api.operationPlan + '/delete', { id })
}

/**
 * 批量删除工序
 * @param {Array} ids - 工序 ID 数组
 * @returns {Promise}
 */
export function batchDeleteOperation(ids) {
  return axios.delete(api.operationPlan + '/deleteBatch', { ids })
}

/**
 * 开始工序
 * @param {String} id - 工序 ID
 * @returns {Promise}
 */
export function startOperation(id) {
  return axios.post(api.operationPlan + '/start', { id })
}

/**
 * 暂停工序
 * @param {String} id - 工序 ID
 * @returns {Promise}
 */
export function pauseOperation(id) {
  return axios.post(api.operationPlan + '/pause', { id })
}

/**
 * 恢复工序
 * @param {String} id - 工序 ID
 * @returns {Promise}
 */
export function resumeOperation(id) {
  return axios.post(api.operationPlan + '/resume', { id })
}

/**
 * 完成工序
 * @param {String} id - 工序 ID
 * @param {Number} passQty - 合格数量
 * @param {Number} rejectQty - 不合格数量
 * @param {Number} scrapQty - 报废数量
 * @returns {Promise}
 */
export function completeOperation(id, passQty, rejectQty, scrapQty) {
  return axios.post(api.operationPlan + '/complete', { 
    id, 
    passQty, 
    rejectQty, 
    scrapQty 
  })
}

/**
 * 报工
 * @param {String} id - 工序 ID
 * @param {Number} actualTime - 实际工时 (分钟)
 * @param {String} operatorCode - 操作工编码
 * @returns {Promise}
 */
export function reportWork(id, actualTime, operatorCode) {
  return axios.post(api.operationPlan + '/reportWork', { 
    id, 
    actualTime, 
    operatorCode 
  })
}

/**
 * 获取工序进度
 * @param {String} id - 工序 ID
 * @returns {Promise}
 */
export function getOperationProgress(id) {
  return axios.get(api.operationPlan + '/progress', { id })
}

/**
 * 批量创建工序
 * @param {Array} operations - 工序数组
 * @returns {Promise}
 */
export function batchCreateOperations(operations) {
  return axios.post(api.operationPlan + '/batchCreate', operations)
}
