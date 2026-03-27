import { ApiResponse, UserInfo, MenuItem } from '../types'

// 用户状态类型
export interface UserState {
  token: string
  username: string
  realname: string
  tenantid: string
  welcome: string
  avatar: string
  permissionList: MenuItem[]
  info: UserInfo
  authSql: Record<string, any>
  BDTcodeUrl: Record<string, any>
  logoName: string
  logoImg: string
  loginLogoImg: string
  logoIco: string
  printTemIdList: Record<string, string>
  printerName: string
}

// 用户 Store 类型
export interface UserStore {
  state: () => UserState
  getters: {
    token: (state: UserState) => string
    username: (state: UserState) => string
    realname: (state: UserState) => string
    tenantid: (state: UserState) => string
    welcome: (state: UserState) => string
    avatar: (state: UserState) => string
    permissionList: (state: UserState) => MenuItem[]
    info: (state: UserState) => UserInfo
    authSql: (state: UserState) => Record<string, any>
    BDTcodeUrl: (state: UserState) => Record<string, any>
    logoName: (state: UserState) => string
    logoImg: (state: UserState) => string
    loginLogoImg: (state: UserState) => string
    logoIco: (state: UserState) => string
    printTemIdList: (state: UserState) => Record<string, string>
    printerName: (state: UserState) => string
  }
  actions: {
    ValidateLogin(userInfo: Record<string, any>): Promise<ApiResponse>
    Login(userInfo: Record<string, any>): Promise<ApiResponse>
    PhoneLogin(userInfo: Record<string, any>): Promise<ApiResponse>
    GetPermissionList(): Promise<ApiResponse>
    Logout(): Promise<void>
    ThirdLogin(param: { token: string; thirdType: string }): Promise<ApiResponse>
    saveTenant(id: string): void
    postBDTCodeUrl(BDTcodeUrl: Record<string, any>): void
  }
}

// 类型声明
declare const useUserStore: () => UserStore
export { useUserStore }
