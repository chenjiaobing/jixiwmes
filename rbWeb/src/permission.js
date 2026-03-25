import router from './router'
import { useUserStore } from './stores/user'
import { usePermissionStore } from './stores/permission'
import NProgress from 'nprogress' // progress bar
import 'nprogress/nprogress.css' // progress bar style
import { ACCESS_TOKEN, INDEX_MAIN_PAGE_PATH } from '@/store/mutation-types'
import { generateIndexRouter } from '@/utils/util'

NProgress.configure({ showSpinner: false }) // NProgress Configuration

// 免登录白名单 - 添加根路径和首页路径
const whiteList = [
  '/',
  '/test/cesium',
  '/user/login',
  '/user/register',
  '/user/register-result',
  '/user/alteration'
] // no redirect whitelist

router.beforeEach((to, from, next) => {
  NProgress.start() // start progress bar
  const userStore = useUserStore()
  const permissionStore = usePermissionStore()
  const token = localStorage.getItem(ACCESS_TOKEN)

  if (token) {
    /* has token */
    if (to.path === '/user/login') {
      // 已登录用户访问登录页，重定向到首页
      next({ path: INDEX_MAIN_PAGE_PATH || '/dashboard/analysis' })
      NProgress.done()
    } else {
      // 检查用户权限列表是否已加载
      if (userStore.permissionList?.length === 0) {
        userStore.GetPermissionList().then(res => {
          const menuData = res.result?.menu
          if (!menuData) {
            // 没有菜单数据，可能是权限问题，跳转到登录页
            userStore.Logout().then(() => {
              next({ path: '/user/login', query: { redirect: to.fullPath } })
              NProgress.done()
            })
            return
          }
          const constRoutes = generateIndexRouter(menuData)
          // 添加主界面路由
          permissionStore.UpdateAppRouter({ constRoutes }).then(() => {
            // 根据roles权限生成可访问的路由表
            // 动态添加可访问路由表
            permissionStore.addRouters.forEach(route => {
              router.addRoute(route)
            })
            // 确保根路径重定向正确
            const redirect = decodeURIComponent(from.query.redirect || to.path)
            if (to.path === redirect) {
              // hack方法 确保addRoute已完成 ,set the replace: true so the navigation will not leave a history record
              next({ ...to, replace: true })
            } else {
              // 跳转到目的路由
              next({ path: redirect })
            }
          })
        }).catch((error) => {
          console.error('获取权限列表失败:', error)
          userStore.Logout().then(() => {
            next({ path: '/user/login', query: { redirect: to.fullPath } })
            NProgress.done()
          })
        })
      } else {
        // 权限已加载，正常访问
        next()
      }
    }
  } else {
    /* 无 token */
    if (whiteList.includes(to.path)) {
      // 在免登录白名单，直接进入
      next()
    } else {
      // 处理第三方登录回调
      if (to.query.code) {
        const obj = { code: to.query.code, url: to.path, languageType: to.query.languageType }
        userStore.postBDTCodeUrl(obj)
      }
      // 未登录且不在白名单，重定向到登录页
      next({ path: '/user/login', query: { redirect: to.fullPath } })
      NProgress.done() // if current page is login will not trigger afterEach hook, so manually handle it
    }
  }
})

router.afterEach(() => {
  NProgress.done() // finish progress bar
})
