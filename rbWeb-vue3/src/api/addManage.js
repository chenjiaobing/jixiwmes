import Vue from 'vue'
import { axios } from '@/utils/addRequest'
//post
export function postAction(url, parameter) {
  return axios({
    url: url,
    method: 'post',
    data: parameter,
  })
}

//post
export function postActionBlob(url, parameter) {
  return axios({
    url: url,
    method: 'post',
    data: parameter,
    responseType: 'blob',
  })
}

//post method= {post | put}
export function httpActions(url, parameter, method) {
  return axios({
    url: url,
    method: method,
    data: parameter,
  })
}

//put
export function putActions(url, parameter) {
  return axios({
    url: url,
    method: 'put',
    data: parameter,
  })
}

//get
export function getActions(url, parameter) {
  return axios({
    url: url,
    method: 'get',
    params: parameter,
  })
}
//post
export function postFormActions(url, parameter) {
  return axios({
    url: url,
    method: 'post',
    params: parameter,
  })
}
//deleteAction
export function deleteActions(url, parameter) {
  return axios({
    url: `${url}/${parameter}`,
    method: 'delete',
  })
}

/**
 * 下载文件 用于excel导出
 * @param url
 * @param parameter
 * @returns {*}
 */
export function downFiles(url, parameter) {
  return axios({
    url: url,
    params: parameter,
    method: 'get',
    responseType: 'blob',
  })
}
/**
 * 下载文件 用于excel导出 (不用传参)
 * @param url
 * @param parameter
 * @returns {*}
 */
export function downFile(url) {
  return axios({
    url: url,
    method: 'get',
    responseType: 'blob',
  })
}
/**
 * 下载文件
 * @param url 文件路径
 * @param fileName 文件名
 * @param parameter
 * @returns {*}
 */
export function downloadFiles(url, fileName="模板", parameter) {
  return downFiles(url, parameter).then((data) => {
    if (!data) {
      Vue.prototype['$message'].warning('文件下载失败')
      return
    }
    let blob = new Blob([data])
    if ( window.navigator.msSaveBlob) {
      window.navigator.msSaveBlob(blob, `${fileName}.xls`)
    } else {
      let url = window.URL.createObjectURL(blob)
      let link = document.createElement('a')
      link.style.display = 'none'
      link.href = url
      console.log(url)
      link.setAttribute('download', `${fileName}.xls`)
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link) // 下载完成移除元素
      window.URL.revokeObjectURL(url) // 释放掉 blob 对象
    }
  })
}

/**
 * 文件上传 用于excel
 * @param url
 * @param parameter
 * @returns {*}
 */
export function importExcel(file) {
  return request.post(`/components/base-container-record/import?file=${file}`);
}
/**
 * 文件上传 用于富文本上传图片
 * @param url
 * @param parameter
 * @returns {*}
 */
export function uploadActions(url, parameter) {
  return axios({
    url: url,
    data: parameter,
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data', // 文件上传
    },
  })
}

/**
 * 获取文件服务访问路径
 * @param avatar
 * @param subStr
 * @returns {*}
 */
export function getFileAccessHttpUrls(avatar, subStr) {
  if (!subStr) subStr = 'http'
  try {
    if (avatar && avatar.startsWith(subStr)) {
      return avatar
    } else {
      if (avatar && avatar.length > 0 && avatar.indexOf('[') == -1) {
        return window._CONFIG['staticDomainURL'] + '/' + avatar
      }
    }
  } catch (err) {

  }
}
export function getOperateLists(routerUrl) {
  return getAction(`/wmsConfig/comconfWf/list`, {
    moduleCode: routerUrl,
  }).then((res) => {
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
export function getFileAccessHttpUrl8782(avatar, subStr) {
  if (!subStr) subStr = 'http'
  try {
    if (avatar && avatar.startsWith(subStr)) {
      return avatar
    } else {
      if (avatar && avatar.length > 0 && avatar.indexOf('[') == -1) {
        return window._CONFIG['staticDomainURL8782'] + '/' + avatar
      }
    }
  } catch (err) {

  }
}
