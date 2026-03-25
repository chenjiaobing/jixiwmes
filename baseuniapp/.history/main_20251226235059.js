import { createSSRApp } from 'vue'
import App from './App'
import store from './store'
import MinCache from './common/util/MinCache.js'
import tip from './common/util/tip.js'
import configService from './common/service/config.service.js'
import router from './common/router'
import { RouterMount } from './plugin/uni-simple-router/index.js'
import music from './utils/music.js'
import messages from './locale/index'
import { createI18n } from 'vue-i18n'
import titleBar from 'components/titleBar/titleBar.vue'
import myButton from 'components/myButton/myButton.vue'
import detailCard from 'components/detailCard/detailCard.vue'

// 开关配置
const SYSTEM = 'RB' // BDT:八达通，RB：瑞博,TY: 通用，SXMD：松下马达 SXMDPB:松下马达平板,TYQT: 通用一二级
const WATERMARK = 'NO' // YES:水印显示，NO：水印隐藏

// 引入全局uView
import uView from 'uview-ui';

// i18n配置
let i18nConfig = {
  locale: uni.getLocale(),
  messages
}
const i18n = createI18n(i18nConfig)

// 基础配置
uni.setStorageSync('baseIp', configService.apiUrl);

export function createApp() {
  const app = createSSRApp(App)
  
  // 注册组件
  app.component('titleBar', titleBar)
  app.component('myButton', myButton)
  app.component('detailCard', detailCard)
  
  // 注册uView
  app.use(uView)
  
  // 注册i18n
  app.use(i18n)
  
  // 注册store
  app.use(store)
  
  // 注册缓存器
  app.use(MinCache, {
    timeout: 6
  })
  
  // 全局属性
  app.config.globalProperties.SYSTEM = SYSTEM
  app.config.globalProperties.WATERMARK = WATERMARK
  app.config.globalProperties.$store = store
  app.config.globalProperties.$tip = tip
  app.config.globalProperties.$config = configService
  app.config.globalProperties.music = music
  
  // request请求
  import {
    http
  } from '@/common/service/service.js'
  app.config.globalProperties.$http = http
  
  // 注册更多组件
  import home from './pages/home/home.vue'
  app.component('home', home)
  
  import people from './pages/user/people.vue'
  app.component('people', people)
  
  // 自定义组件
  import mySelect from './components/my-componets/my-select.vue'
  app.component('mySelect', mySelect)
  
  import myImageUpload from './components/my-componets/my-image-upload.vue'
  app.component('myImageUpload', myImageUpload)
  
  import myPage from './components/my-componets/my-page.vue'
  app.component('myPage', myPage)
  
  import myDate from './components/my-componets/my-date.vue'
  app.component('myDate', myDate)
  
  import basics from './pages/basics/home.vue'
  app.component('basics', basics)
  
  import components from './pages/component/home.vue'
  app.component('components', components)
  
  import plugin from './pages/plugin/home.vue'
  app.component('plugin', plugin)
  
  import cuCustom from './plugin/colorui/components/cu-custom.vue'
  app.component('cu-custom', cuCustom)
  
  return {
    app
  }
}

//v1.3.5起 H5端 你应该去除原有的app.$mount();使用路由自带的渲染方式
// #ifdef H5
// RouterMount(app, '#app');
// #endif
