import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import Antd from 'ant-design-vue'
import 'ant-design-vue/dist/reset.css'
import axios from 'axios'
import './assets/font/font.less'
import './assets/common/common.css'
import './permission' // permission control
import './utils/filter' // base filter
import i18n from './components/lang/locale' // 导入i18n配置

// 创建应用实例
const app = createApp(App)

// 创建pinia实例
const pinia = createPinia()

// 配置全局属性
app.config.globalProperties.$axios = axios

// 注册全局组件和插件
app.use(pinia)
app.use(router)
app.use(Antd)
app.use(i18n) // 使用i18n

// 挂载应用
app.mount('#app')
