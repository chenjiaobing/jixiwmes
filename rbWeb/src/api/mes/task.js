import request from '@/utils/request'

// 任务列表
export function getTaskList(params) {
  return request({
    url: '/mes/task/list',
    method: 'get',
    params
  })
}

// 任务详情
export function getTaskDetail(id) {
  return request({
    url: '/mes/task/' + id,
    method: 'get'
  })
}

// 保存任务
export function saveTask(data) {
  return request({
    url: '/mes/task/save',
    method: 'post',
    data
  })
}

// 更新任务
export function updateTask(data) {
  return request({
    url: '/mes/task/update',
    method: 'post',
    data
  })
}

// 删除任务
export function deleteTask(id) {
  return request({
    url: '/mes/task/delete/' + id,
    method: 'delete'
  })
}

// 分配任务
export function assignTask(data) {
  return request({
    url: '/mes/task/assign',
    method: 'post',
    data
  })
}

// 领取任务
export function claimTask(id) {
  return request({
    url: '/mes/task/claim/' + id,
    method: 'post'
  })
}

// 开始任务
export function startTask(id) {
  return request({
    url: '/mes/task/start/' + id,
    method: 'post'
  })
}

// 暂停任务
export function pauseTask(id) {
  return request({
    url: '/mes/task/pause/' + id,
    method: 'post'
  })
}

// 完成任务
export function completeTask(data) {
  return request({
    url: '/mes/task/complete',
    method: 'post',
    data
  })
}
