import { login, logout, phoneLogin, thirdLogin } from "@/api/login"
import { ACCESS_TOKEN, USER_NAME,USER_INFO,USER_AUTH,SYS_BUTTON_AUTH,UI_CACHE_DB_DICT_DATA,TENANT_ID,CACHE_INCLUDED_ROUTES } from "@/store/mutation-types"
import { welcome } from "@/utils/util"
import { queryPermissionsByUser } from '@/api/api'
import { getAction } from '@/api/manage'

// 使用 localStorage 替代 Vue.ls
const ls = {
  set: (key, value, expire) => {
    const data = {
      value: value,
      expire: expire ? Date.now() + expire : null
    }
    localStorage.setItem(key, JSON.stringify(data))
  },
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
  },
  remove: (key) => {
    localStorage.removeItem(key)
  }
}

const user = {
  state: {
    token: '11111111',
    username: '',
    realname: '',
    tenantid:'',
    welcome: '',
    avatar: '',
    permissionList: [],
    info: {},
    authSql:{},
    BDTcodeUrl:{},
    logoName:'',
    logoImg:'https://tjjr.oss-cn-beijing.aliyuncs.com/upload/2022-11-15/22154e66-fa72-4650-8f7f-7b535480daa7_1668495228109.png',
    loginLogoImg:'https://tjjr.oss-cn-beijing.aliyuncs.com/upload/2022-11-15/22154e66-fa72-4650-8f7f-7b535480daa7_1668495228109.png',
    logoIco:'https://tjjr.oss-cn-beijing.aliyuncs.com/upload/2022-11-12/a19a9d47-dc81-47ef-a9d4-7338863418d4_1668261995049.png',
    printTemIdList:{ // 尾程面单打印
    "圆通":"1643860317555425282",
    "中通":"1643913100174327809",
    "京东":"1644268859047313409",
    "韵达":"1645267305829060609",
    "八达通":"1645607831296102401",
    // 报关行
    "荣通": "1646043391840047105",
    "中外运": "1646334422477262849",
    "和安": "1646421787094896642",
    "威球": "1646771123448295426",
    "海盛": "1646831925014409217",
    "华惠": "1647121231041900546"
  },
  printerName:"", // pdd打印机默认名称
  },

  mutations: {
    SET_TOKEN: (state, token) => {
      state.token = token
    },
    SET_NAME: (state, { username, realname, welcome }) => {
      state.username = username
      state.realname = realname
      state.welcome = welcome
    },
    SET_AVATAR: (state, avatar) => {
      state.avatar = avatar
    },
    SET_PERMISSIONLIST: (state, permissionList) => {
      state.permissionList = permissionList
    },
    SET_INFO: (state, info) => {
      state.info = info
    },
    SET_TENANT: (state, id) => {
      state.tenantid = id
    },
    SET_AUTH_SQL: (state, authSql) => {
      state.authSql = authSql
    },
    SET_BDT_CODE_URL: (state, BDTcodeUrl) => {
      state.BDTcodeUrl = BDTcodeUrl
    },
    SET_LOGO_NAME: (state, logoName) => {
      state.logoName = logoName
    },
    SET_LOGO_IMG: (state, logoImg) => {
      state.logoImg = logoImg
    },
    SET_LOGIN_LOGO_IMG: (state, loginLogoImg) => {
      state.loginLogoImg = loginLogoImg
    },
    SET_LOGO_ICO: (state, logoIco) => {
      state.logoIco = logoIco
    },
  },

  actions: {
    // CAS验证登录
    ValidateLogin({ commit }, userInfo) {
      return new Promise((resolve, reject) => {
        getAction("/sys/cas/client/validateLogin",userInfo).then(response => {
          console.log("----cas 登录--------",response);
          if(response.success){
            const result = response.result
            const userInfo = result.userInfo
            ls.set(ACCESS_TOKEN, result.token, 7 * 24 * 60 * 60 * 1000)
            ls.set(USER_NAME, userInfo.username, 7 * 24 * 60 * 60 * 1000)
            ls.set(USER_INFO, userInfo, 7 * 24 * 60 * 60 * 1000)
            commit('SET_TOKEN', result.token)
            commit('SET_INFO', userInfo)
            commit('SET_NAME', { username: userInfo.username,realname: userInfo.realname, welcome: welcome() })
            commit('SET_AVATAR', userInfo.avatar)
            resolve(response)
          }else{
            resolve(response)
          }
        }).catch(error => {
          reject(error)
        })
      })
    },
    // 登录
    Login({ commit }, userInfo) {
      return new Promise((resolve, reject) => {
        login(userInfo).then(response => {
          if(response.success){
            const result = response.result
            const userInfo = result.userInfo
            ls.set(ACCESS_TOKEN, result.token, 7 * 24 * 60 * 60 * 1000)
            ls.set(USER_NAME, userInfo.username, 7 * 24 * 60 * 60 * 1000)
            ls.set(USER_INFO, userInfo, 7 * 24 * 60 * 60 * 1000)
            ls.set(UI_CACHE_DB_DICT_DATA, result.sysAllDictItems, 7 * 24 * 60 * 60 * 1000)
            ls.set("SET_AUTH_SQL", result.authSql, 7 * 24 * 60 * 60 * 1000)
            commit('SET_AUTH_SQL', result.authSql)
            commit('SET_TOKEN', result.token)
            commit('SET_LOGO_NAME', result.logo?result.logo.logoName:null)
            commit('SET_LOGO_IMG', result.logo?result.logo.logoImg:null)
            window.localStorage.setItem('logoImg', result.logo?result.logo.logoImg:null )
            window.localStorage.setItem('logoName', result.logo?result.logo.logoName:null )
            commit('SET_NAME', { username: userInfo.username,realname: userInfo.realname, welcome: welcome() })
            commit('SET_AVATAR', userInfo.avatar)
            resolve(response)
          }else{
            reject(response)
          }
        }).catch(error => {
          reject(error)
        })
      })
    },
    //手机号登录
    PhoneLogin({ commit }, userInfo) {
      return new Promise((resolve, reject) => {
          phoneLogin(userInfo).then(response => {
          if(response.code =='200'){
        const result = response.result
        const userInfo = result.userInfo
        ls.set(ACCESS_TOKEN, result.token, 7 * 24 * 60 * 60 * 1000)
        ls.set(USER_NAME, userInfo.username, 7 * 24 * 60 * 60 * 1000)
        ls.set(USER_INFO, userInfo, 7 * 24 * 60 * 60 * 1000)
        ls.set(UI_CACHE_DB_DICT_DATA, result.sysAllDictItems, 7 * 24 * 60 * 60 * 1000)
        commit('SET_TOKEN', result.token)
        commit('SET_INFO', userInfo)
        commit('SET_NAME', { username: userInfo.username,realname: userInfo.realname, welcome: welcome() })
        commit('SET_AVATAR', userInfo.avatar)
        resolve(response)
      }else{
        reject(response)
      }
    }).catch(error => {
        reject(error)
      })
    })
    },
    // 获取用户信息
    GetPermissionList({ commit }) {
      return new Promise((resolve, reject) => {
        queryPermissionsByUser().then(response => {
          const menuData = response.result.menu;
          const authData = response.result.auth;
          const allAuthData = response.result.allAuth;
          //Vue.ls.set(USER_AUTH,authData);
          sessionStorage.setItem(USER_AUTH,JSON.stringify(authData));
          sessionStorage.setItem(SYS_BUTTON_AUTH,JSON.stringify(allAuthData));
          if (menuData && menuData.length > 0) {
            //update--begin--autor:qinfeng-----date:20200109------for：JEECG-63 一级菜单的子菜单全部是隐藏路由，则一级菜单不显示------
            menuData.forEach((item, index) => {
              if (item["children"]) {
                let hasChildrenMenu = item["children"].filter((i) => {
                  return !i.hidden || i.hidden == false
                })
                if (hasChildrenMenu == null || hasChildrenMenu.length == 0) {
                  item["hidden"] = true
                }
              }
            })
            //console.log(" menu show json ", menuData)
            //update--end--autor:qinfeng-----date:20200109------for：JEECG-63 一级菜单的子菜单全部是隐藏路由，则一级菜单不显示------
            commit('SET_PERMISSIONLIST', menuData)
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
    Logout({ commit, state }) {
      return new Promise((resolve) => {
        let logoutToken = state.token;
        commit('SET_TOKEN', '')
        commit('SET_PERMISSIONLIST', [])
        ls.remove(ACCESS_TOKEN)
        ls.remove(UI_CACHE_DB_DICT_DATA)
        ls.remove(CACHE_INCLUDED_ROUTES)
        //console.log('logoutToken: '+ logoutToken)
        logout(logoutToken).then(() => {
          if (import.meta.env.VITE_APP_SSO == 'true') {
            let sevice = 'http://' + window.location.host + '/'
            let serviceUrl = encodeURIComponent(sevice)
            window.location.href = import.meta.env.VITE_APP_CAS_BASE_URL + '/logout?service=' + serviceUrl
          }
          resolve()
        }).catch(() => {
          resolve()
        })
      })
    },
    // 第三方登录
    ThirdLogin({ commit }, param) {
      return new Promise((resolve, reject) => {
        thirdLogin(param.token,param.thirdType).then(response => {
          if(response.code =='200'){
            const result = response.result
            const userInfo = result.userInfo
            ls.set(ACCESS_TOKEN, result.token, 7 * 24 * 60 * 60 * 1000)
            ls.set(USER_NAME, userInfo.username, 7 * 24 * 60 * 60 * 1000)
            ls.set(USER_INFO, userInfo, 7 * 24 * 60 * 60 * 1000)
            commit('SET_TOKEN', result.token)
            commit('SET_INFO', userInfo)
            commit('SET_NAME', { username: userInfo.username,realname: userInfo.realname, welcome: welcome() })
            commit('SET_AVATAR', userInfo.avatar)
            resolve(response)
          }else{
            reject(response)
          }
        }).catch(error => {
          reject(error)
        })
      })
    },
    saveTenant({ commit }, id){
      ls.set(TENANT_ID, id, 7 * 24 * 60 * 60 * 1000)
      commit('SET_TENANT', id)
    },
    postBDTCodeUrl({ commit }, BDTcodeUrl){
      commit('SET_BDT_CODE_URL', BDTcodeUrl)
    }
  }
}

export default user