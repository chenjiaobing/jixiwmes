import request from '@/utils/request'

/**
 * 执行费用分摊
 * @param {Object} data - 请求参数
 * @param {number} data.ruleId - 规则 ID
 * @param {string} data.allocDate - 分摊日期
 * @param {number} data.totalAmount - 待分摊总额
 * @returns {Promise}
 */
export function executeAllocation(data: any) {
  return request({
    url: '/bms/api/allocation/execute',
    method: 'post',
    params: data
  })
}

/**
 * 查询分摊明细列表
 * @param {Object} query - 查询参数
 * @param {number} [query.ruleId] - 规则 ID
 * @param {string} [query.allocDate] - 分摊日期
 * @param {string} [query.costObjNo] - 成本对象编号
 * @param {number} [query.current=1] - 当前页码
 * @param {number} [query.size=10] - 每页数量
 * @returns {Promise}
 */
export function list(query: any) {
  return request({
    url: '/bms/api/allocation/list',
    method: 'get',
    params: query
  })
}

/**
 * 导出 Excel
 * @param {Object} query - 查询参数
 * @returns {Promise}
 */
export function exportExcel(query: any) {
  return request({
    url: '/bms/api/allocation/export',
    method: 'get',
    params: query,
    responseType: 'blob'
  })
}
