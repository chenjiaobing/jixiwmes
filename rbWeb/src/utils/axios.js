// Vue 3 中不再需要 VueAxios 插件，直接使用 axios 实例即可
// 此文件仅用于保持兼容性，建议直接导入 request.js 中的 axios 实例

import request from './request'

export const VueAxios = {
  install: (app, router = {}, instance = request) => {
    app.config.globalProperties.axios = instance
    app.config.globalProperties.$http = instance
  }
}

export default request
