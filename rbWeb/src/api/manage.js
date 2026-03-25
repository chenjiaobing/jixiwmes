import { message } from 'ant-design-vue'
import service from '@/utils/request'

const api = {
  user: '/mock/api/user',
  role: '/mock/api/role',
  service: '/mock/api/service',
  permission: '/mock/api/permission',
  permissionNoPager: '/mock/api/permission/no-pager'
}

export default api

// post
export function postAction(url, parameter) {
  return service({
    url,
    method: 'post',
    data: parameter
  })
}

// post
export function postActionBlob(url, parameter) {
  return service({
    url,
    method: 'post',
    data: parameter,
    responseType: 'blob'
  })
}

// post method= {post | put}
export function httpAction(url, parameter, method) {
  return service({
    url,
    method,
    data: parameter
  })
}

// put
export function putAction(url, parameter) {
  return service({
    url,
    method: 'put',
    data: parameter
  })
}

// get
export function getAction(url, parameter) {
  return service({
    url,
    method: 'get',
    params: parameter
  })
}
// post
export function postFormAction(url, parameter) {
  return service({
    url,
    method: 'post',
    params: parameter
  })
}
// deleteAction
export function deleteAction(url, parameter) {
  return service({
    url,
    method: 'delete',
    params: parameter
  })
}

export function getUserList(parameter) {
  return service({
    url: api.user,
    method: 'get',
    params: parameter
  })
}

export function getRoleList(parameter) {
  return service({
    url: api.role,
    method: 'get',
    params: parameter
  })
}

export function getServiceList(parameter) {
  return service({
    url: api.service,
    method: 'get',
    params: parameter
  })
}

export function getPermissions(parameter) {
  return service({
    url: api.permissionNoPager,
    method: 'get',
    params: parameter
  })
}

// id == 0 add     post
// id != 0 update  put
export function saveService(parameter) {
  return service({
    url: api.service,
    method: parameter.id == 0 ? 'post' : 'put',
    data: parameter
  })
}

/**
 * 下载文件 用于excel导出
 * @param url
 * @param parameter
 * @returns {*}
 */
export function downFile(url, parameter) {
  return service({
    url,
    params: parameter,
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 下载文件
 * @param url 文件路径
 * @param fileName 文件名
 * @param parameter
 * @returns {*}
 */
export function downloadFile(url, fileName, parameter) {
  return downFile(url, parameter).then((data) => {
    if (!data || data.size === 0) {
      message.warning('文件下载失败')
      return
    }
    if (typeof window.navigator.msSaveBlob !== 'undefined') {
      window.navigator.msSaveBlob(new Blob([data]), fileName)
    } else {
      const url = window.URL.createObjectURL(new Blob([data]))
      const link = document.createElement('a')
      link.style.display = 'none'
      link.href = url
      link.setAttribute('download', fileName)
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link) // 下载完成移除元素
      window.URL.revokeObjectURL(url) // 释放掉blob对象
    }
  })
}

/**
 * 文件上传 用于富文本上传图片
 * @param url
 * @param parameter
 * @returns {*}
 */
export function uploadAction(url, parameter) {
  return service({
    url,
    data: parameter,
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data' // 文件上传
    }
  })
}

/**
 * 获取文件服务访问路径
 * @param avatar
 * @param subStr
 * @returns {*}
 */
export function getFileAccessHttpUrl(avatar, subStr) {
  if (!subStr) subStr = 'http'
  try {
    if (avatar && avatar.startsWith(subStr)) {
      return avatar
    } else {
      if (avatar &&　avatar.length > 0 && avatar.indexOf('[') == -1) {
        return window._CONFIG.staticDomainURL + '/' + avatar
      }
    }
  } catch (err) {

  }
}
export function getOperateList(routerUrl) {
    return getAction('/wmsConfig/comconfWf/list', {
      moduleCode: routerUrl
    }).then(res => {
    if (res.success) {
      // console.log(res.result.records,'我是全部数据')
      // console.log(getFileAccessHttpUrl(res.result.records[0].wfUrl),'99999')
      if (res.result.records && res.result.records.length > 0 && res.result.records[0].wfUrl) {
        return getFileAccessHttpUrl(res.result.records[0].wfUrl)
      }
    }
  })
  }
/**
 * 获取文件服务访问路径
 * @param avatar
 * @param subStr
 * @returns {*}
 */
export function getFileAccessHttpUrl9000(avatar, subStr) {
  if (!subStr) subStr = 'http'
  try {
    if (avatar && avatar.startsWith(subStr)) {
      return avatar
    } else {
      if (avatar &&　avatar.length > 0 && avatar.indexOf('[') == -1) {
        return window._CONFIG.staticDomainURL9000 + '/' + avatar
      }
    }
  } catch (err) {

  }
}
