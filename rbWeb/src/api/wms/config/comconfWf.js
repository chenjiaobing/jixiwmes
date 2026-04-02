import request from '@/api/manage'

/**
 * 分页查询操作指引列表
 * @param {Object} query - 查询参数
 * @returns {Promise}
 */
export function list(query) {
  return request({
    url: '/wmsConfig/comconfWf/list',
    method: 'get',
    params: query
  })
}

/**
 * 添加操作指引配置
 * @param {Object} data - 配置数据
 * @returns {Promise}
 */
export function add(data) {
  return request({
    url: '/wmsConfig/comconfWf/add',
    method: 'post',
    data: data
  })
}

/**
 * 编辑操作指引配置
 * @param {Object} data - 配置数据（需包含 id）
 * @returns {Promise}
 */
export function edit(data) {
  return request({
    url: '/wmsConfig/comconfWf/edit',
    method: 'put',
    data: data
  })
}

/**
 * 删除操作指引配置
 * @param {string} id - 配置 ID
 * @returns {Promise}
 */
export function remove(id) {
  return request({
    url: '/wmsConfig/comconfWf/delete',
    method: 'delete',
    params: { id }
  })
}

/**
 * 批量删除操作指引配置
 * @param {string} ids - 多个 ID，逗号分隔
 * @returns {Promise}
 */
export function deleteBatch(ids) {
  return request({
    url: '/wmsConfig/comconfWf/deleteBatch',
    method: 'delete',
    params: { ids }
  })
}

/**
 * 通过 ID 查询操作指引配置
 * @param {string} id - 配置 ID
 * @returns {Promise}
 */
export function queryById(id) {
  return request({
    url: '/wmsConfig/comconfWf/queryById',
    method: 'get',
    params: { id }
  })
}

/**
 * 按模块编码查询操作指引配置
 * @param {Object} params - 查询参数
 * @param {string} params.moduleCode - 模块编码（必填）
 * @param {string} [params.role] - 角色编码（可选）
 * @param {string} [params.type] - 类型（可选）
 * @returns {Promise}
 */
export function queryByModule(params) {
  return request({
    url: '/wmsConfig/comconfWf/queryByModule',
    method: 'get',
    params: params
  })
}

/**
 * 导出 Excel
 * @param {Object} query - 查询参数
 * @returns {Promise}
 */
export function exportXls(query) {
  return request({
    url: '/wmsConfig/comconfWf/exportXls',
    method: 'get',
    params: query,
    responseType: 'blob'
  })
}

/**
 * 导入 Excel
 * @param {FormData} formData - FormData 对象
 * @returns {Promise}
 */
export function importExcel(formData) {
  return request({
    url: '/wmsConfig/comconfWf/importExcel',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
