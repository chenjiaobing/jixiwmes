import request from '@/utils/request'

// 生产任务列表
export function getProTaskList(params) {
  return request({
    url: '/mes/pro/task/list',
    method: 'get',
    params
  })
}

// 生产任务详情
export function getProTaskDetail(id) {
  return request({
    url: '/mes/pro/task/' + id,
    method: 'get'
  })
}

// 保存生产任务
export function saveProTask(data) {
  return request({
    url: '/mes/pro/task/save',
    method: 'post',
    data
  })
}

// 更新生产任务
export function updateProTask(data) {
  return request({
    url: '/mes/pro/task/update',
    method: 'post',
    data
  })
}

// 删除生产任务
export function deleteProTask(id) {
  return request({
    url: '/mes/pro/task/delete/' + id,
    method: 'delete'
  })
}

// 下达生产任务
export function releaseProTask(id) {
  return request({
    url: '/mes/pro/task/release/' + id,
    method: 'post'
  })
}

// 暂停生产任务
export function pauseProTask(id) {
  return request({
    url: '/mes/pro/task/pause/' + id,
    method: 'post'
  })
}

// 恢复生产任务
export function resumeProTask(id) {
  return request({
    url: '/mes/pro/task/resume/' + id,
    method: 'post'
  })
}

// 完成生产任务
export function completeProTask(id) {
  return request({
    url: '/mes/pro/task/complete/' + id,
    method: 'post'
  })
}
