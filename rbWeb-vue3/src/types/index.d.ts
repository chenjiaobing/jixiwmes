// 全局类型定义

// 扩展 Vue 全局属性
declare module '@vue/runtime-core' {
  interface ComponentCustomProperties {
    $axios: import('axios').AxiosInstance
  }
}

// 扩展 Window 接口
declare interface Window {
  __APP__: any
  $message: any
  $notification: any
  $modal: any
}

// API 响应类型
export interface ApiResponse<T = any> {
  success: boolean
  message: string
  result: T
  timestamp: number
}

// 用户信息类型
export interface UserInfo {
  id: string
  username: string
  realname: string
  avatar: string
  roles: string[]
  permissions: string[]
}

// 菜单类型
export interface MenuItem {
  id: string
  name: string
  path: string
  component: string
  meta: {
    title: string
    icon: string
    hidden: boolean
    permission: string[]
  }
  children: MenuItem[]
}
