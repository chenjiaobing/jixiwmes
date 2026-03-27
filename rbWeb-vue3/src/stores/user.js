import { defineStore } from 'pinia'
import { login, logout, phoneLogin, thirdLogin } from '@/api/login'
import { ACCESS_TOKEN, USER_NAME, USER_INFO, USER_AUTH, SYS_BUTTON_AUTH, UI_CACHE_DB_DICT_DATA, TENANT_ID, CACHE_INCLUDED_ROUTES } from '@/store/mutation-types'
import { welcome } from '@/utils/util'
import { queryPermissionsByUser } from '@/api/api'
import { getAction } from '@/api/manage'

// 定义用户状态管理
const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(ACCESS_TOKEN) || '',
    username: '',
    realname: '',
    tenantid: localStorage.getItem(TENANT_ID) || '',
    welcome: '',
    avatar: '',
    permissionList: [],
    info: {},
    authSql: {},
    BDTcodeUrl: {},
    logoName: '',
    logoImg: 'https://tjjr.oss-cn-beijing.aliyuncs.com/upload/2022-11-15/22154e66-fa72-4650-8f7f-7b535480daa7_1668495228109.png',
    loginLogoImg: 'https://tjjr.oss-cn-beijing.aliyuncs.com/upload/2022-11-15/22154e66-fa72-4650-8f7f-7b535480daa7_1668495228109.png',
    logoIco: 'https://tjjr.oss-cn-beijing.aliyuncs.com/upload/2022-11-12/a19a9d47-dc81-47ef-a9d4-7338863418d4_1668261995049.png',
    printTemIdList: {
      // 尾程面单打印
      圆通: '1643860317555425282',
      中通: '1643913100174327809',
      京东: '1644268859047313409',
      韵达: '1645267305829060609',
      八达通: '1645607831296102401',
      // 报关行
      荣通: '1646043391840047105',
      中外运: '1646334422477262849',
      和安: '1646421787094896642',
      威球: '1646771123448295426',
      海盛: '1646831925014409217',
      华惠: '1647121231041900546'
    },
    printerName: '' // pdd打印机默认名称
  }),

  getters: {
    token: (state) => state.token,
    username: (state) => state.username,
    realname: (state) => state.realname,
    tenantid: (state) => state.tenantid,
    welcome: (state) => state.welcome,
    avatar: (state) => state.avatar,
    permissionList: (state) => state.permissionList,
    info: (state) => state.info,
    authSql: (state) => state.authSql,
    BDTcodeUrl: (state) => state.BDTcodeUrl,
    logoName: (state) => state.logoName,
    logoImg: (state) => state.logoImg,
    loginLogoImg: (state) => state.loginLogoImg,
    logoIco: (state) => state.logoIco,
    printTemIdList: (state) => state.printTemIdList,
    printerName: (state) => state.printerName
  },

  actions: {
    // CAS验证登录
    ValidateLogin(userInfo) {
      return new Promise((resolve, reject) => {
        getAction('/sys/cas/client/validateLogin', userInfo).then(response => {
          console.log('----cas 登录--------', response)
          if (response.success) {
            const result = response.result
            const userInfo = result.userInfo
            localStorage.setItem(ACCESS_TOKEN, result.token, { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem(USER_NAME, userInfo.username, { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem(USER_INFO, JSON.stringify(userInfo), { expires: 7 * 24 * 60 * 60 * 1000 })

            this.token = result.token
            this.info = userInfo
            this.username = userInfo.username
            this.realname = userInfo.realname
            this.welcome = welcome()
            this.avatar = userInfo.avatar

            resolve(response)
          } else {
            resolve(response)
          }
        }).catch(error => {
          reject(error)
        })
      })
    },

    // 登录
    Login(userInfo) {
      return new Promise((resolve, reject) => {
        login(userInfo).then(response => {
          if (response.success) {
            const result = response.result
            const userInfo = result.userInfo
            localStorage.setItem(ACCESS_TOKEN, result.token, { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem(USER_NAME, userInfo.username, { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem(USER_INFO, JSON.stringify(userInfo), { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem(UI_CACHE_DB_DICT_DATA, JSON.stringify(result.sysAllDictItems), { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem('SET_AUTH_SQL', JSON.stringify(result.authSql), { expires: 7 * 24 * 60 * 60 * 1000 })

            this.authSql = result.authSql
            this.token = result.token
            this.logoName = result.logo ? result.logo.logoName : null
            this.logoImg = result.logo ? result.logo.logoImg : null
            window.localStorage.setItem('logoImg', result.logo ? result.logo.logoImg : null)
            window.localStorage.setItem('logoName', result.logo ? result.logo.logoName : null)
            this.username = userInfo.username
            this.realname = userInfo.realname
            this.welcome = welcome()
            this.avatar = userInfo.avatar

            resolve(response)
          } else {
            reject(response)
          }
        }).catch(error => {
          reject(error)
        })
      })
    },

    // 手机号登录
    PhoneLogin(userInfo) {
      return new Promise((resolve, reject) => {
        phoneLogin(userInfo).then(response => {
          if (response.code == '200') {
            const result = response.result
            const userInfo = result.userInfo
            localStorage.setItem(ACCESS_TOKEN, result.token, { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem(USER_NAME, userInfo.username, { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem(USER_INFO, JSON.stringify(userInfo), { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem(UI_CACHE_DB_DICT_DATA, JSON.stringify(result.sysAllDictItems), { expires: 7 * 24 * 60 * 60 * 1000 })

            this.token = result.token
            this.info = userInfo
            this.username = userInfo.username
            this.realname = userInfo.realname
            this.welcome = welcome()
            this.avatar = userInfo.avatar

            resolve(response)
          } else {
            reject(response)
          }
        }).catch(error => {
          reject(error)
        })
      })
    },

    // 获取用户信息和权限列表
    GetPermissionList() {
      return new Promise((resolve, reject) => {
        queryPermissionsByUser().then(response => {
          const menuData = response.result.menu
          const authData = response.result.auth
          const allAuthData = response.result.allAuth

          sessionStorage.setItem(USER_AUTH, JSON.stringify(authData))
          sessionStorage.setItem(SYS_BUTTON_AUTH, JSON.stringify(allAuthData))

          if (menuData && menuData.length > 0) {
            // update--begin--autor:qinfeng-----date:20200109------for：JEECG-63 一级菜单的子菜单全部是隐藏路由，则一级菜单不显示------
            menuData.forEach((item, index) => {
              if (item.children) {
                const hasChildrenMenu = item.children.filter((i) => {
                  return !i.hidden || i.hidden == false
                })
                if (hasChildrenMenu == null || hasChildrenMenu.length == 0) {
                  item.hidden = true
                }
              }
            })
            // update--end--autor:qinfeng-----date:20200109------for：JEECG-63 一级菜单的子菜单全部是隐藏路由，则一级菜单不显示------

            this.permissionList = menuData
          } else {
            reject('getPermissionList: permissions must be a non-null array !')
          }

          resolve(response)
        }).catch(error => {
          reject(error)
        })
      })
    },

    // 登出
    Logout() {
      return new Promise((resolve) => {
        const logoutToken = this.token

        // 清空状态
        this.token = ''
        this.permissionList = []

        // 移除本地存储
        localStorage.removeItem(ACCESS_TOKEN)
        localStorage.removeItem(UI_CACHE_DB_DICT_DATA)
        localStorage.removeItem(CACHE_INCLUDED_ROUTES)

        logout(logoutToken).then(() => {
          if (import.meta.env.VITE_SSO === 'true') {
            const sevice = 'http://' + window.location.host + '/'
            const serviceUrl = encodeURIComponent(sevice)
            window.location.href = import.meta.env.VITE_CAS_BASE_URL + '/logout?service=' + serviceUrl
          }
          resolve()
        }).catch(() => {
          resolve()
        })
      })
    },

    // 第三方登录
    ThirdLogin(param) {
      return new Promise((resolve, reject) => {
        thirdLogin(param.token, param.thirdType).then(response => {
          if (response.code == '200') {
            const result = response.result
            const userInfo = result.userInfo
            localStorage.setItem(ACCESS_TOKEN, result.token, { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem(USER_NAME, userInfo.username, { expires: 7 * 24 * 60 * 60 * 1000 })
            localStorage.setItem(USER_INFO, JSON.stringify(userInfo), { expires: 7 * 24 * 60 * 60 * 1000 })

            this.token = result.token
            this.info = userInfo
            this.username = userInfo.username
            this.realname = userInfo.realname
            this.welcome = welcome()
            this.avatar = userInfo.avatar

            resolve(response)
          } else {
            reject(response)
          }
        }).catch(error => {
          reject(error)
        })
      })
    },

    // 保存租户ID
    saveTenant(id) {
      localStorage.setItem(TENANT_ID, id, { expires: 7 * 24 * 60 * 60 * 1000 })
      this.tenantid = id
    },

    // 设置BDTcodeUrl
    postBDTCodeUrl(BDTcodeUrl) {
      this.BDTcodeUrl = BDTcodeUrl
    }
  }
})

export { useUserStore }
