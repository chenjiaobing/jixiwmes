import axios from 'axios'
import { Modal, notification } from 'ant-design-vue'
import { ACCESS_TOKEN, TENANT_ID } from '@/store/mutation-types'
import { useUserStore } from '@/stores/user'
import useAppStore from '@/stores/app'

/**
 * 【指定 axios的 baseURL】
 * 如果手工指定 baseURL: '/base-boot'
 * 则映射后端域名，通过 vite.config.js
 * @type {*|string}
 */
const apiBaseUrl = window._CONFIG?.domianURL || '/base-boot'

// 是否启用 Mock 数据（开发环境且后端不可用时启用）
const isMockEnabled = import.meta.env.DEV && true

// Mock 数据配置
const mockData = {
  // 登录接口
  'post:/sys/login': () => ({
    success: true,
    message: '登录成功',
    result: {
      token: 'mock-token-' + Date.now(),
      userInfo: {
        id: '1',
        username: 'admin',
        realname: '管理员',
        avatar: null
      }
    }
  }),
  // 获取用户信息
  'get:/sys/user/getUserInfo': () => ({
    success: true,
    message: '获取成功',
    result: {
      id: '1',
      username: 'admin',
      realname: '管理员',
      avatar: null,
      roles: ['admin']
    }
  }),
  // 获取权限列表
  'get:/sys/permission/getUserPermissionByToken': () => ({
    success: true,
    message: '获取成功',
    result: {
      menu: [
        {
          id: '1',
          name: '首页',
          path: '/dashboard/analysis',
          component: 'dashboard/Analysis',
          meta: { title: '首页', icon: 'home' }
        }
      ],
      auth: []
    }
  }),
  // 获取 Logo 配置
  'get:/sys/common/loginLogo': () => ({
    success: true,
    message: '获取成功',
    result: {
      loginLogoImg: null,
      logoName: 'JixiWMS',
      logoIco: '/favicon.ico'
    }
  }),
  // 获取字典项 - alternate_unit
  'get:/sys/dict/getDictItems/alternate_unit': () => ({
    success: true,
    message: '获取成功',
    result: [
      { value: '© 2024 JixiWMS', text: '版权信息' }
    ]
  }),
  // 获取字典项 - version_info/path
  'get:/sys/dict/getDictText/version_info/path': () => ({
    success: true,
    message: '获取成功',
    result: '/download'
  }),
  // 获取登录配置
  'get:/sys/dict/getDictItems/loginWEB': () => ({
    success: true,
    message: '获取成功',
    result: [
      { title: 'http://localhost:3001', value: '1' }
    ]
  }),
  // 验证码接口
  'get:/sys/randomImage': () => ({
    success: true,
    message: '获取成功',
    result: 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=='
  }),
  // 获取租户列表
  'get:/sys/tenant/list': () => ({
    success: true,
    message: '获取成功',
    result: {
      records: [
        { id: '1', name: '默认租户' }
      ]
    }
  }),
  // 获取单位换算字典
  'get:/sys/dict/getDictItems/alternate_unit': () => ({
    success: true,
    message: '获取成功',
    result: [
      { value: '1', text: '厘米' },
      { value: '2', text: '米' },
      { value: '3', text: '千克' },
      { value: '4', text: '克' }
    ]
  })
}

// 获取 Mock 数据
const getMockData = (method, url) => {
  const key = `${method.toLowerCase()}:${url}`
  const mockHandler = mockData[key]
  if (mockHandler) {
    console.log('[Mock]', method, url)
    return Promise.resolve({ data: mockHandler() })
  }
  return null
}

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

    // 显示全局加载状态
    if (!config.hideLoading) {
      // 使用动态导入避免Hook在非组件环境使用
      import('@/stores/app').then(({ default: useAppStore }) => {
        const appStore = useAppStore()
        appStore.startLoading()
      })
    }

    return config
  },
  (error) => {
    // 隐藏全局加载状态
    import('@/stores/app').then(({ default: useAppStore }) => {
      const appStore = useAppStore()
      appStore.endLoading()
    })
    return Promise.reject(error)
  }
)

// response interceptor
service.interceptors.response.use(
  (response) => {
    // 隐藏全局加载状态
    import('@/stores/app').then(({ default: useAppStore }) => {
      const appStore = useAppStore()
      appStore.endLoading()
    })
    return response.data
  },
  (error) => {
    // 隐藏全局加载状态
    import('@/stores/app').then(({ default: useAppStore }) => {
      const appStore = useAppStore()
      appStore.endLoading()
    })
    return err(error)
  }
)

/**
 * 封装请求方法，支持 Mock 数据
 * @param config
 */
const request = (config) => {
  // 如果启用 Mock，先尝试获取 Mock 数据
  if (isMockEnabled) {
    const mockResponse = getMockData(config.method || 'get', config.url)
    if (mockResponse) {
      // 显示全局加载状态
      if (!config.hideLoading) {
        import('@/stores/app').then(({ default: useAppStore }) => {
          const appStore = useAppStore()
          appStore.startLoading()
          // 模拟网络延迟
          setTimeout(() => {
            appStore.endLoading()
          }, 300)
        })
      }
      return mockResponse.then(res => res.data)
    }
  }
  // 否则使用真实请求
  return service(config)
}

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

export default request
