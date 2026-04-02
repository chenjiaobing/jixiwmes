import request from '@/utils/request'

// 生产报表列表
export function getProReportList(params) {
  return request({
    url: '/mes/pro/report/list',
    method: 'get',
    params
  })
}

// 生产报表详情
export function getProReportDetail(id) {
  return request({
    url: '/mes/pro/report/' + id,
    method: 'get'
  })
}

// 保存生产报表
export function saveProReport(data) {
  return request({
    url: '/mes/pro/report/save',
    method: 'post',
    data
  })
}

// 删除生产报表
export function deleteProReport(id) {
  return request({
    url: '/mes/pro/report/delete/' + id,
    method: 'delete'
  })
}

// 导出生产报表
export function exportProReport(params) {
  return request({
    url: '/mes/pro/report/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
