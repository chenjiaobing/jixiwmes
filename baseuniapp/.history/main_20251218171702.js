import Vue from 'vue'
import App from './App'
import store from './store'
import MinCache from './common/util/MinCache.js'
import tip from './common/util/tip.js'
import configService from './common/service/config.service.js'
import router from './common/router'
import { RouterMount } from './plugin/uni-simple-router/index.js'
import music from './utils/music.js'
import messages from './locale/index'
import VueI18n from 'vue-i18n'
import titleBar from 'components/titleBar/titleBar.vue'
import myButton from 'components/myButton/myButton.vue'
import detailCard from 'components/detailCard/detailCard.vue'

Vue.component('titleBar',titleBar)
Vue.component('myButton',myButton)
Vue.component('detailCard',detailCard)






// 开关
Vue.prototype.SYSTEM = 'RB' // BDT:八达通，RB：瑞博,TY: 通用，SXMD：松下马达 SXMDPB:松下马达平板,TYQT: 通用一二级
Vue.prototype.WATERMARK = 'NO' // YES:水印显示，NO：水印隐藏




// 引入全局uView
import uView from 'uview-ui';
Vue.use(uView);




let i18nConfig = {
  locale: uni.getLocale(),
  messages
}
Vue.use(VueI18n)
const i18n = new VueI18n(i18nConfig)

uni.setStorageSync('baseIp', configService.apiUrl);

// confirm防抖处理 -- 最后执行
const on = Vue.prototype.$on
Vue.prototype.$on = function(event, func) {
	let timer
	let newFunc = func
	if (event === 'confirm') {
		newFunc = function() {
			clearTimeout(timer)
			timer = setTimeout(function() {
				func.apply(this, arguments)
			}, 500)
		}
	}
	on.call(this, event, newFunc)
}


// Vue.prototype.ScanAudio = function() {
//     var music = null;
//     music = uni.createInnerAudioContext(); //创建播放器对象
//     music.src = "../../static/mp3/fy-cn.mp3";
//     music.play(); //执行播放
//     music.onEnded(() => {
//         //播放结束
//         music = null;
// });}
// 提示音注册
Vue.prototype.music = music

// 注册缓存器
Vue.use(MinCache, {
	timeout: 6
})

// store
Vue.prototype.$store = store;
// tip
Vue.prototype.$tip = tip;
// config
Vue.prototype.$config = configService;

// request请求
import {
	http
} from '@/common/service/service.js'
Vue.prototype.$http = http

import home from './pages/home/home.vue'
Vue.component('home', home)


import people from './pages/user/people.vue'
Vue.component('people', people)

// 自定义组件
import mySelect from './components/my-componets/my-select.vue'
Vue.component('mySelect', mySelect)

import myImageUpload from './components/my-componets/my-image-upload.vue'
Vue.component('myImageUpload', myImageUpload)


import myPage from './components/my-componets/my-page.vue'
Vue.component('myPage', myPage)

import myDate from './components/my-componets/my-date.vue'
Vue.component('myDate', myDate)


import basics from './pages/basics/home.vue'
Vue.component('basics', basics)

import components from './pages/component/home.vue'
Vue.component('components', components)

import plugin from './pages/plugin/home.vue'
Vue.component('plugin', plugin)

import cuCustom from './plugin/colorui/components/cu-custom.vue'
Vue.component('cu-custom', cuCustom)

// import VConsole from './js_sdk/vconsole.min'

//   var vConsole = new VConsole();

Vue.config.productionTip = false

App.mpType = 'app'

const app = new Vue({
	store,
	MinCache,
	i18n,
	...App
})
//v1.3.5起 H5端 你应该去除原有的app.$mount();使用路由自带的渲染方式
// #ifdef H5
RouterMount(app, '#app');
// #endif

// #ifndef H5
app.$mount(); //为了兼容小程序及app端必须这样写才有效果
// #endif
// #ifdef VUE3
import { createSSRApp } from 'vue'
import { createI18n } from 'vue-i18n'
const i18n = createI18n(i18nConfig)
export function createApp() {
  const app = createSSRApp(App)
  app.use(i18n)
  return {
    app
  }
}
// #endif
