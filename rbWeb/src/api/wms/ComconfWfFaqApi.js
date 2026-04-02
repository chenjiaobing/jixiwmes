import { getAction, postAction, putAction, deleteAction } from '@/api/manage'

/**
 * 常见问题 FAQ API
 */

// 分页列表查询
export function queryFaqList (params) {
  return getAction('/wmsConfig/comconfWfFaq/list', params)
}

// 添加 FAQ
export function addFaq (obj) {
  return postAction('/wmsConfig/comconfWfFaq/add', obj)
}

// 编辑 FAQ
export function editFaq (obj) {
  return putAction('/wmsConfig/comconfWfFaq/edit', obj)
}

// 删除 FAQ
export function deleteFaq (id) {
  return deleteAction('/wmsConfig/comconfWfFaq/delete', { id })
}

// 批量删除
export function deleteBatchFaq (ids) {
  return deleteAction('/wmsConfig/comconfWfFaq/deleteBatch', { ids })
}

// 根据 ID 查询
export function queryFaqById (id) {
  return getAction('/wmsConfig/comconfWfFaq/queryById', { id })
}

// 按模块查询
export function queryFaqByModule (params) {
  return getAction('/wmsConfig/comconfWfFaq/queryByModule', params)
}

// 搜索 FAQ
export function searchFaq (params) {
  return getAction('/wmsConfig/comconfWfFaq/search', params)
}
