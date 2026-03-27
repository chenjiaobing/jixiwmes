import { USER_INFO, ENHANCE_PRE } from "@/store/mutation-types"

// 使用 localStorage 替代 Vue.ls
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

const getters = {
  device: state => state.app.device,
  theme: state => state.app.theme,
  color: state => state.app.color,
  token: state => state.user.token,
  logoName: state => window.localStorage.getItem('logoName') || state.user.logoName,
  logoImg: state => window.localStorage.getItem('logoImg') || state.user.logoImg,
  logoIco: state => window.localStorage.getItem('logoIco') || state.user.logoIco,
  loginLogoImg: state => window.localStorage.getItem('loginLogoImg') || state.user.loginLogoImg,
  authSql: state => {
    state.user.authSql = ls.get("SET_AUTH_SQL"); return state.user.authSql
  },
  avatar: state => {state.user.avatar = ls.get(USER_INFO).avatar; return state.user.avatar},
  username: state => state.user.username,
  nickname: state => {state.user.realname = ls.get(USER_INFO).realname; return state.user.realname},
  welcome: state => state.user.welcome,
  permissionList: state => state.user.permissionList,
  userInfo: state => {state.user.info = ls.get(USER_INFO); return state.user.info},
  addRouters: state => state.permission.addRouters,
  onlAuthFields: state => {return state.online.authFields },
  enhanceJs:(state) => (code) => {
    state.enhance.enhanceJs[code] = ls.get(ENHANCE_PRE+code);
    return state.enhance.enhanceJs[code]
  },
  weightUnit: state => window.localStorage.getItem('weightUnit') || state.app.weightUnit,
  lengthUnit: state => window.localStorage.getItem('lengthUnit') || state.app.lengthUnit,

}

export default getters
