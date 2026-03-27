import { RouteRecordRaw } from 'vue-router'

// 扩展路由元信息类型
export interface RouteMeta {
  title: string
  icon?: string
  hidden?: boolean
  permission?: string[]
  keepAlive?: boolean
  hiddenHeaderContent?: boolean
  hideHeader?: boolean
  alwaysShow?: boolean
}

// 扩展路由记录类型
export interface AppRouteRecordRaw extends RouteRecordRaw {
  meta?: RouteMeta
  children?: AppRouteRecordRaw[]
  hidden?: boolean
  alwaysShow?: boolean
}

// 路由配置类型
export interface RouterConfig {
  asyncRouterMap: AppRouteRecordRaw[]
  constantRouterMap: AppRouteRecordRaw[]
}

// 路由实例类型
export const router: ReturnType<typeof import('vue-router').createRouter>

export default router
