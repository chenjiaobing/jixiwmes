import { getAction, postAction, putAction, deleteAction } from '@/api/manage'

/**
 * 操作视频指引 API
 */

// 分页列表查询
export function queryVideoList (params) {
  return getAction('/wmsConfig/comconfWfVideo/list', params)
}

// 添加视频指引
export function addVideo (obj) {
  return postAction('/wmsConfig/comconfWfVideo/add', obj)
}

// 编辑视频指引
export function editVideo (obj) {
  return putAction('/wmsConfig/comconfWfVideo/edit', obj)
}

// 删除视频指引
export function deleteVideo (id) {
  return deleteAction('/wmsConfig/comconfWfVideo/delete', { id })
}

// 批量删除
export function deleteBatchVideo (ids) {
  return deleteAction('/wmsConfig/comconfWfVideo/deleteBatch', { ids })
}

// 根据 ID 查询
export function queryVideoById (id) {
  return getAction('/wmsConfig/comconfWfVideo/queryById', { id })
}

// 按模块查询
export function queryVideoByModule (params) {
  return getAction('/wmsConfig/comconfWfVideo/queryByModule', params)
}
