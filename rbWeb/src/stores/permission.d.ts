// 路由配置类型
export interface RouteConfig {
  path: string
  name: string
  component?: any
  meta?: {
    title: string
    icon?: string
    hidden?: boolean
    permission?: string[]
    roles?: string[]
  }
  children?: RouteConfig[]
}

// 权限状态类型
export interface PermissionState {
  routers: RouteConfig[]
  addRouters: RouteConfig[]
}

// 权限 Store 类型
export interface PermissionStore {
  state: () => PermissionState
  getters: {
    routers: (state: PermissionState) => RouteConfig[]
    addRouters: (state: PermissionState) => RouteConfig[]
  }
  actions: {
    GenerateRoutes(data: { roles: { permissionList: string[] } }): Promise<void>
    UpdateAppRouter(routes: { constRoutes: RouteConfig[] }): Promise<void>
  }
}

// 类型声明
declare const usePermissionStore: () => PermissionStore
export { usePermissionStore }
