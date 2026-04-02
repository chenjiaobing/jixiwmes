import request from '@/utils/request'

/**
 * 计算销售订单毛利
 * @param {string} saleNo - 销售订单号
 * @param {string} saleDate - 销售日期
 * @returns {Promise}
 */
export function calculateGrossProfit(saleNo: string, saleDate: string) {
  return request({
    url: '/bms/api/profit/calculate',
    method: 'post',
    params: { saleNo, saleDate }
  })
}

/**
 * 查询期间毛利分析报告
 * @param {Object} query - 查询参数
 * @param {string} query.startDate - 开始日期
 * @param {string} query.endDate - 结束日期
 * @returns {Promise}
 */
export function profitReport(query: any) {
  return request({
    url: '/bms/api/profit/report',
    method: 'get',
    params: query
  })
}

/**
 * 客户毛利汇总
 * @param {string} customerCode - 客户代码
 * @param {string} profitMonth - 利润月份
 * @returns {Promise}
 */
export function summarizeByCustomer(customerCode: string, profitMonth: string) {
  return request({
    url: '/bms/api/profit/summarize/customer',
    method: 'get',
    params: { customerCode, profitMonth }
  })
}

/**
 * 产品毛利汇总
 * @param {string} materialCode - 物料编号
 * @param {string} profitMonth - 利润月份
 * @returns {Promise}
 */
export function summarizeByProduct(materialCode: string, profitMonth: string) {
  return request({
    url: '/bms/api/profit/summarize/product',
    method: 'get',
    params: { materialCode, profitMonth }
  })
}

/**
 * 查询 Top N 盈利产品
 * @param {string} profitMonth - 利润月份
 * @param {number} limit - 数量限制
 * @returns {Promise}
 */
export function topProfitProducts(profitMonth: string, limit: number) {
  return request({
    url: '/bms/api/profit/top/products',
    method: 'get',
    params: { profitMonth, limit }
  })
}

/**
 * 查询 Top N 盈利客户
 * @param {string} profitMonth - 利润月份
 * @param {number} limit - 数量限制
 * @returns {Promise}
 */
export function topProfitCustomers(profitMonth: string, limit: number) {
  return request({
    url: '/bms/api/profit/top/customers',
    method: 'get',
    params: { profitMonth, limit }
  })
}
