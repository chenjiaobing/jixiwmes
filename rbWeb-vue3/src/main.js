/** init domain config */
import './config'

import * as Vue from 'vue'
import { createApp } from 'vue'

// 为了兼容 @jeecg/antd-online-mini 插件，创建一个可修改的对象
window.Vue = {
  // 复制 Vue 模块的所有属性
  ...Vue,
  // 添加 use 方法
  use: function(plugin) {
    // 空实现，因为插件会在 app.use() 中注册
  }
}

import App from './App.vue'
import Storage from 'vue-ls'
import router from './router'
import store from './store/'
import { VueAxios } from "@/utils/request"
import Viewer from 'v-viewer'
import 'viewerjs/dist/viewer.css'
// 移除 @jeecg/antd-online-mini 插件的导入，使用空对象代替以避免兼容性问题
import music from './utils/music.js'
import Antd from 'ant-design-vue'
import 'ant-design-vue/dist/reset.css'

import common from './utils/common'

import './assets/font/font.less'
import '@/permission' // permission control
import '@/utils/filter' // base filter
import Print from 'vue-print-nb-jeecg'
import SSO from '@/cas/sso.js'
import {
  ACCESS_TOKEN,
  DEFAULT_COLOR,
  DEFAULT_THEME,
  DEFAULT_LAYOUT_MODE,
  DEFAULT_COLOR_WEAK,
  SIDEBAR_TYPE,
  DEFAULT_FIXED_HEADER,
  DEFAULT_FIXED_HEADER_HIDDEN,
  DEFAULT_FIXED_SIDEMENU,
  DEFAULT_CONTENT_WIDTH_TYPE,
  DEFAULT_MULTI_PAGE
} from "@/store/mutation-types"
import config from '@/defaultSettings'

import VueDraggableResizable from 'vue-draggable-resizable'
import JDictSelectTag from './components/dict/index.js'
import ETable from './components/ETable/index.js'
import hasPermission from '@/utils/hasPermission'
import vueBus from '@/utils/vueBus';
import JeecgComponents from '@/components/jeecg/index'
import '@/assets/less/JAreaLinkage.less'
import VueAreaLinkage from 'vue-area-linkage'
import '@/components/jeecg/JVxeTable/install'
import '@/components/JVxeCells/install'
import './assets/common/common.css'
import * as echarts from 'echarts'
import VueQr from 'vue-qr'

// 提示音注册
const app = createApp(App)
app.config.globalProperties.music = music

import { Modal } from 'ant-design-vue'
app.config.globalProperties.$echarts = echarts

// Viewer 配置
Viewer.setDefaults({
  Options: {
    "inline": true,
    "button": true,
    "navbar": true,
    "title": true,
    "toolbar": true,
    "tooltip": true,
    "movable": true,
    "zoomable": true,
    "rotatable": true,
    "scalable": true,
    "transition": true,
    "fullscreen": true,
    "keyboard": true,
    "url": "data-source"
  }
})

// 使用插件
// 为 vue-ls 创建兼容层，因为它是为 Vue 2 设计的
const storageOptions = config.storageOptions || {}
const storage = storageOptions.storage || 'local'
let storageStore = null

switch(storage) {
  case 'local':
    storageStore = localStorage
    break
  case 'session':
    storageStore = sessionStorage
    break
  default:
    storageStore = localStorage
}

// 创建一个简单的存储实例
const ls = {
  set: (key, value, expire) => {
    const data = {
      value: value,
      expire: expire ? Date.now() + expire : null
    }
    storageStore.setItem(key, JSON.stringify(data))
  },
  get: (key) => {
    const item = storageStore.getItem(key)
    if (!item) return null
    try {
      const data = JSON.parse(item)
      if (data.expire && data.expire < Date.now()) {
        storageStore.removeItem(key)
        return null
      }
      return data.value
    } catch (e) {
      return item
    }
  },
  remove: (key) => {
    storageStore.removeItem(key)
  },
  clear: () => {
    storageStore.clear()
  }
}

// 将 ls 添加到全局
app.config.globalProperties.$ls = ls
window.ls = ls

// 继续使用其他插件
app.use(Antd)
app.use(ETable)
app.use(VueAxios, router)
app.use(hasPermission)
app.use(JDictSelectTag)

app.use(vueBus)
app.use(Print)
app.use(JeecgComponents)
app.use(VueAreaLinkage)
app.use(common)

// 全局组件
app.component('vue-draggable-resizable', VueDraggableResizable)
app.component('VueQr', VueQr)

// 挂载全局使用的方法
import { getAction, postFormAction, postAction } from "@/api/manage"
app.config.globalProperties.postFormAction = postFormAction
app.config.globalProperties.postDataAction = postAction
app.config.globalProperties.getAction = getAction

// i18n
import i18n from '@/components/lang/locale'
app.use(i18n)

// 首页引导插件
import intro from 'intro.js'
import 'intro.js/introjs.css'
import 'intro.js/themes/introjs-modern.css'
app.config.globalProperties.$intro = intro

// 初始化应用
SSO.init(() => {
  main()
})

function main() {
  const vm = app.use(router).use(store).mount('#app')
  
  // 初始化配置
  store.commit('SET_SIDEBAR_TYPE', ls.get(SIDEBAR_TYPE, true))
  store.commit('TOGGLE_THEME', ls.get(DEFAULT_THEME, config.navTheme))
  store.commit('TOGGLE_LAYOUT_MODE', ls.get(DEFAULT_LAYOUT_MODE, config.layout))
  store.commit('TOGGLE_FIXED_HEADER', config.fixedHeader)
  store.commit('TOGGLE_FIXED_SIDERBAR', config.fixSiderbar)
  store.commit('TOGGLE_CONTENT_WIDTH', ls.get(DEFAULT_CONTENT_WIDTH_TYPE, config.contentWidth))
  store.commit('TOGGLE_FIXED_HEADER_HIDDEN', ls.get(DEFAULT_FIXED_HEADER_HIDDEN, config.autoHideHeader))
  store.commit('TOGGLE_WEAK', ls.get(DEFAULT_COLOR_WEAK, config.colorWeak))
  store.commit('TOGGLE_COLOR', ls.get(DEFAULT_COLOR, config.primaryColor))
  store.commit('SET_TOKEN', ls.get(ACCESS_TOKEN))
  store.commit('SET_MULTI_PAGE', ls.get(DEFAULT_MULTI_PAGE, config.multipage))
  store.commit('SET_SIDEBAR_TYPE', ls.get(SIDEBAR_TYPE, true))
}
