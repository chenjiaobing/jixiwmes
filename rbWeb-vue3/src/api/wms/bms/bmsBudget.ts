import request from '@/utils/request'

/**
 * 编制预算
 * @param {Object} data - 预算数据
 * @returns {Promise}
 */
export function createBudget(data: any) {
  return request({
    url: '/bms/api/budget/create',
    method: 'post',
    data: data
  })
}

/**
 * 预算调整
 * @param {number} budgetId - 预算 ID
 * @param {number} adjustAmount - 调整后金额
 * @param {string} adjustReason - 调整原因
 * @returns {Promise}
 */
export function adjustBudget(budgetId: number, adjustAmount: number, adjustReason: string) {
  return request({
    url: '/bms/api/budget/adjust',
    method: 'put',
    params: { budgetId, adjustAmount, adjustReason }
  })
}

/**
 * 预算执行查询
 * @param {string} deptCode - 部门编码
 * @param {number} year - 年份
 * @param {number} month - 月份
 * @returns {Promise}
 */
export function queryBudget(deptCode: string, year: number, month: number) {
  return request({
    url: '/bms/api/budget/query',
    method: 'get',
    params: { deptCode, year, month }
  })
}

/**
 * 检查预算
 * @param {string} deptCode - 部门编码
 * @param {number} amount - 申请金额
 * @returns {Promise}
 */
export function checkBudget(deptCode: string, amount: number) {
  return request({
    url: '/bms/api/budget/check',
    method: 'get',
    params: { deptCode, amount }
  })
}

/**
 * 查询预算列表
 * @param {Object} query - 查询参数
 * @returns {Promise}
 */
export function list(query: any) {
  return request({
    url: '/bms/api/budget/list',
    method: 'get',
    params: query
  })
}

/**
 * 删除预算
 * @param {number} budgetId - 预算 ID
 * @returns {Promise}
 */
export function remove(budgetId: number) {
  return request({
    url: `/bms/api/budget/${budgetId}`,
    method: 'delete'
  })
}
