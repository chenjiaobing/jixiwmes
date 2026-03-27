import router from './router'
import store from './store'
import NProgress from 'nprogress' // progress bar
import 'nprogress/nprogress.css' // progress bar style
import notification from 'ant-design-vue/es/notification'
import { ACCESS_TOKEN, INDEX_MAIN_PAGE_PATH } from '@/store/mutation-types'
import { generateIndexRouter } from "@/utils/util"

// 使用 localStorage 替代 vue-ls
const ls = {
  get: (key) => {
    const item = localStorage.getItem(key)
    if (!item) return null
    try {
      const data = JSON.parse(item)
      if (data.expire && data.expire < Date.now()) {
        localStorage.removeItem(key)
        return null
      }
      return data.value
    } catch (e) {
      return item
    }
  }
}

NProgress.configure({ showSpinner: false }) // NProgress Configuration

const whiteList = ['/test/cesium', '/user/login', '/user/register', '/user/register-result', '/user/alteration'] // no redirect whitelist

router.beforeEach(async (to, from) => {
  NProgress.start() // start progress bar

  const hasToken = ls.get(ACCESS_TOKEN)

  if (hasToken) {
    /* has token */
    if (to.path === '/user/login') {
      next({ path: INDEX_MAIN_PAGE_PATH })
      NProgress.done()
    } else {
      if (store.getters.permissionList.length === 0) {
        try {
          const res = await store.dispatch('GetPermissionList')
          const menuData = res.result.menu;
          
          if (menuData === null || menuData === "" || menuData === undefined) {
            return;
          }
          
          let constRoutes = [];
          constRoutes = generateIndexRouter(menuData);
          
          // 添加主界面路由
          await store.dispatch('UpdateAppRouter', { constRoutes })
          
          // 根据 roles 权限生成可访问的路由表
          // 动态添加可访问路由表
          router.addRoute(...store.getters.addRouters)
          
          const redirect = decodeURIComponent(from.query.redirect || to.path)
          if (to.path === redirect) {
            // hack 方法 确保 addRoutes 已完成，set the replace: true so the navigation will not leave a history record
            return { ...to, replace: true }
          } else {
            // 跳转到目的路由
            return { path: redirect }
          }
        } catch (error) {
          /* notification.error({
            message: '系统提示',
            description: '请求用户信息失败，请重试！'
          })*/
          await store.dispatch('Logout')
          return { path: '/user/login', query: { redirect: to.fullPath } }
        }
      } else {
        return true
      }
    }
  } else {
    if (whiteList.indexOf(to.path) !== -1) {
      // 在免登录白名单，直接进入
      return true
    } else {
      if (to.query.code) {
        let obj = { code: to.query.code, url: to.path, languageType: to.query.languageType }
        store.dispatch('postBDTCodeUrl', obj)
      }
      NProgress.done() // if current page is login will not trigger afterEach hook, so manually handle it
      return { path: '/user/login', query: { redirect: to.fullPath } }
    }
  }
})

router.afterEach(() => {
  NProgress.done() // finish progress bar
})
