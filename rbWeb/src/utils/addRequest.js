import axios from 'axios'
import { Modal, notification } from 'ant-design-vue'
import { ACCESS_TOKEN, TENANT_ID } from '@/store/mutation-types'
import { useUserStore } from '@/stores/user'

/**
 * 【指定 axios的 baseURL】
 * 如果手工指定 baseURL: '/base-boot'
 * 则映射后端域名，通过 vite.config.js
 * @type {*|string}
 */
const apiBaseUrl = import.meta.env.VITE_API_BASE_URLS
console.log('apiBaseUrl= ', apiBaseUrl)

// 创建 axios 实例
const service = axios.create({
  baseURL: apiBaseUrl, // api base_url
  timeout: 300000 // 请求超时时间
})

const err = (error) => {
  if (error.response) {
    const data = error.response.data
    const token = localStorage.getItem(ACCESS_TOKEN)
    const userStore = useUserStore()

    console.log('------异常响应------', token)
    console.log('------异常响应------', error.response.status)

    switch (error.response.status) {
      case 403:
        notification.error({ message: '系统提示', description: '拒绝访问', duration: 4 })
        break
      case 500:
        console.log('------error.response------', error.response)
        // 处理Blob情况
        const type = error.response.request.responseType
        if (type === 'blob') {
          blobToJson(data, userStore)
          break
        }

        if (token && data.message?.includes('Token失效')) {
          // Token失效采用弹框模式，不直接跳转
          Modal.error({
            title: '登录已过期',
            content: '很抱歉，登录已过期，请重新登录',
            okText: '重新登录',
            mask: false,
            onOk: () => {
              const BDTcodeUrl = userStore.BDTcodeUrl
              userStore.Logout().then(() => {
                localStorage.removeItem(ACCESS_TOKEN)
                try {
                  if (BDTcodeUrl.languageType) {
                    return window.open('http://110.41.168.57:8082/system/#/login', '_self')
                  }
                  const path = window.document.location.pathname
                  console.log('location pathname -> ' + path)
                  if (path !== '/' && path.indexOf('/user/login') === -1) {
                    window.location.reload()
                  }
                } catch (e) {
                  window.location.reload()
                }
              })
            }
          })
        }
        break
      case 404:
        notification.error({ message: '系统提示', description: '很抱歉，资源未找到!', duration: 4 })
        break
      case 504:
        notification.error({ message: '系统提示', description: '网络超时' })
        break
      case 401:
        notification.error({ message: '系统提示', description: '未授权，请重新登录', duration: 4 })
        if (token) {
          userStore.Logout().then(() => {
            setTimeout(() => {
              window.location.reload()
            }, 1500)
          })
        }
        break
      default:
        notification.error({
          message: '系统提示',
          description: data.message || '请求失败',
          duration: 4
        })
        break
    }
  }
  return Promise.reject(error)
}

// request interceptor
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem(ACCESS_TOKEN)
    if (token) {
      config.headers['X-Access-Token'] = token // 让每个请求携带自定义 token 请根据实际情况自行修改
    }

    // 多租户处理
    let tenantid = localStorage.getItem(TENANT_ID)
    if (!tenantid) {
      tenantid = 0
    }
    config.headers['tenant-id'] = tenantid

    // GET请求添加时间戳防缓存
    if (config.method === 'get') {
      if (config.url.indexOf('sys/dict/getDictItems') < 0) {
        config.params = {
          _t: Date.parse(new Date()) / 1000,
          ...config.params
        }
      }
    }

    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// response interceptor
service.interceptors.response.use(
  (response) => {
    return response.data
  },
  err
)

/**
 * Blob解析
 * @param data
 * @param userStore
 */
function blobToJson(data, userStore) {
  const fileReader = new FileReader()
  const token = localStorage.getItem(ACCESS_TOKEN)

  fileReader.onload = function() {
    try {
      const jsonData = JSON.parse(this.result) // 说明是普通对象数据，后台转换失败
      console.log('jsonData', jsonData)

      if (jsonData.status === 500) {
        console.log('token----------》', token)
        if (token && jsonData.message.includes('Token失效')) {
          Modal.error({
            title: '登录已过期',
            content: '很抱歉，登录已过期，请重新登录',
            okText: '重新登录',
            mask: false,
            onOk: () => {
              userStore.Logout().then(() => {
                localStorage.removeItem(ACCESS_TOKEN)
                window.location.reload()
              })
            }
          })
        }
      }
    } catch (err) {
      // 解析成对象失败，说明是正常的文件流
      console.log('blob解析fileReader返回err', err)
    }
  }

  fileReader.readAsText(data)
}

export default service
