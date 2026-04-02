import request from '@/utils/request'

/**
 * 执行自动对账
 * @param {string} reconDate - 对账日期
 * @param {string} reconType - 对账类型 (INBOUND/OUTBOUND/COST)
 * @returns {Promise}
 */
export function executeAutoReconciliation(reconDate: string, reconType: string) {
  return request({
    url: '/bms/api/reconcile/auto',
    method: 'post',
    params: { reconDate, reconType }
  })
}

/**
 * 处理对账差异
 * @param {number} reconId - 对账 ID
 * @param {string} handleResult - 处理结果
 * @param {string} handler - 处理人
 * @returns {Promise}
 */
export function handleVariance(reconId: number, handleResult: string, handler: string) {
  return request({
    url: '/bms/api/reconcile/handle',
    method: 'post',
    params: { reconId, handleResult, handler }
  })
}

/**
 * 查询对账记录列表
 * @param {Object} query - 查询参数
 * @param {string} query.reconDate - 对账日期
 * @param {string} [query.reconType] - 对账类型
 * @param {string} [query.reconStatus] - 对账状态
 * @returns {Promise}
 */
export function list(query: any) {
  return request({
    url: '/bms/api/reconcile/list',
    method: 'get',
    params: query
  })
}

/**
 * 查询未处理差异
 * @param {string} reconType - 对账类型
 * @param {string} startDate - 开始日期
 * @param {string} endDate - 结束日期
 * @returns {Promise}
 */
export function listUnhandleDifferences(reconType: string, startDate: string, endDate: string) {
  return request({
    url: '/bms/api/reconcile/unhandle',
    method: 'get',
    params: { reconType, startDate, endDate }
  })
}
