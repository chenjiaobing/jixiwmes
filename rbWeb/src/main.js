/** init domain config */
import './config'

import Vue from 'vue'
import App from './App.vue'
import Storage from 'vue-ls'
import router from './router'
import store from './store/'
import { VueAxios } from "@/utils/request"
import Viewer from 'v-viewer'
import 'viewerjs/dist/viewer.css'
require('@jeecg/antd-online-mini')
require('@jeecg/antd-online-mini/dist/OnlineForm.css')
import music from './utils/music.js'
import Antd, { version } from 'ant-design-vue'
console.log('ant-design-vue version:', version)

import common from './utils/common'

import './assets/font/font.less'
import Viser from 'viser-vue'
import 'ant-design-vue/dist/antd.less';  // or 'ant-design-vue/dist/antd.less'

import '@/permission' // permission control
import '@/utils/filter' // base filter
import Print from 'vue-print-nb-jeecg'
/*import '@babel/polyfill'*/
import preview from 'vue-photo-preview'
import 'vue-photo-preview/dist/skin.css'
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

// import LicenseKeyboard from 'vue-license-keyboard';
// import 'vue-license-keyboard/lib/vue-license-keyboard.css';
// Vue.use(LicenseKeyboard);


// 提示音注册
Vue.prototype.music = music

import {
  Modal
} from 'ant-design-vue'
Vue.prototype.$echarts = echarts
Vue.config.productionTip = false
Vue.use(Viewer);
Viewer.setDefaults({
  Options: {
    "inline": true,  //启用 inline 模式 默认false
    "button": true,　　//显示右上角关闭按钮 默认true
    "navbar": true,　　//显示缩略图导航 默认true
    "title": true,　　//显示当前图片的标题 默认true
    "toolbar": true,　　// 显示工具栏 默认true
    "tooltip": true,　　// 显示缩放百分比 默认true
    "movable": true,　　//图片是否可移动 默认true
    "zoomable": true,　　//图片是否可缩放 默认true
    "rotatable": true,　　//图片是否可旋转 默认true
    "scalable": true,　　//图片是否可翻转 默认true
    "transition": true,　　//使用css3过度 默认true
    "fullscreen": true,　　//是否全屏 默认true
    "keyboard": true,　　//是否支持键盘 默认true
    "url": "data-source" //设置大图片的URL
  }
});
Vue.use(Storage, config.storageOptions)
Vue.use(Antd)
Vue.use(ETable)
Vue.use(VueAxios, router)
Vue.use(Viser)
Vue.use(hasPermission)
Vue.use(JDictSelectTag)
Vue.use(preview)
Vue.use(vueBus);
Vue.use(Print);
Vue.use(JeecgComponents);
Vue.use(VueAreaLinkage);
Vue.use(common);//将全局函数当做插件来进行注册
Vue.component('vue-draggable-resizable', VueDraggableResizable)
Vue.component('VueQr', VueQr)
// Vue.use(ElementUI)
// 挂载全局使用的方法
import { getAction,postFormAction ,postAction} from "@/api/manage"
Vue.prototype.postFormAction = postFormAction;
Vue.prototype.postDataAction = postAction;
Vue.prototype.getAction = getAction;

// import VueI18n from 'vue-i18n'
import i18n from '@/components/lang/locale'
// Vue.use(VueI18n)
// 首页引导插件
import intro from 'intro.js' // introjs库
import 'intro.js/introjs.css' // introjs默认css样式
// introjs还提供了多种主题，可以通过以下方式引入
import 'intro.js/themes/introjs-modern.css' // introjs主题

// 把intro.js加入到vue的prototype中，方便使用，就可以直接通过this.$intro()来调用了
Vue.prototype.$intro = intro

// const messages = {
//   'en-US': {
//     ...enLocale,
//   },
//   'zh-': {
//     ...zhLocale,
//   },
//   'ja': {
//     ...jaLocale,
//   },
// }

// const i18n = new VueI18n({
//   locale: Vue.ls.get("language", "zh-CN"),
//   messages
// })

SSO.init(() => {
  main()
})
function main() {
  new Vue({
    router,
    store,
    i18n,
    mounted () {
      store.commit('SET_SIDEBAR_TYPE', Vue.ls.get(SIDEBAR_TYPE, true))
      store.commit('TOGGLE_THEME', Vue.ls.get(DEFAULT_THEME, config.navTheme))
      store.commit('TOGGLE_LAYOUT_MODE', Vue.ls.get(DEFAULT_LAYOUT_MODE, config.layout))
      store.commit('TOGGLE_FIXED_HEADER', config.fixedHeader)
      store.commit('TOGGLE_FIXED_SIDERBAR', config.fixSiderbar)
      // store.commit('TOGGLE_FIXED_HEADER', Vue.ls.get(DEFAULT_FIXED_HEADER, config.fixedHeader))
      // store.commit('TOGGLE_FIXED_SIDERBAR', Vue.ls.get(DEFAULT_FIXED_SIDEMENU, config.fixSiderbar))
      store.commit('TOGGLE_CONTENT_WIDTH', Vue.ls.get(DEFAULT_CONTENT_WIDTH_TYPE, config.contentWidth))
      store.commit('TOGGLE_FIXED_HEADER_HIDDEN', Vue.ls.get(DEFAULT_FIXED_HEADER_HIDDEN, config.autoHideHeader))
      store.commit('TOGGLE_WEAK', Vue.ls.get(DEFAULT_COLOR_WEAK, config.colorWeak))
      store.commit('TOGGLE_COLOR', Vue.ls.get(DEFAULT_COLOR, config.primaryColor))
      store.commit('SET_TOKEN', Vue.ls.get(ACCESS_TOKEN))
      store.commit('SET_MULTI_PAGE',Vue.ls.get(DEFAULT_MULTI_PAGE,config.multipage))
      store.commit('SET_SIDEBAR_TYPE', Vue.ls.get(SIDEBAR_TYPE, true))

    },
    render: h => h(App)
  }).$mount('#app')
}
