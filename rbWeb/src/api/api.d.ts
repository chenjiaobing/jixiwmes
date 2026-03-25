import { ApiResponse } from '../types'

// API 响应类型
export type ApiPromise<T = any> = Promise<ApiResponse<T>>

// API 调用参数类型
export type ApiParams = Record<string, any>

// 基础 API 操作函数类型
export interface ApiActions {
  postAction: <T = any>(url: string, parameter: ApiParams) => ApiPromise<T>
  postActionBlob: (url: string, parameter: ApiParams) => Promise<Blob>
  httpAction: <T = any>(url: string, parameter: ApiParams, method: string) => ApiPromise<T>
  putAction: <T = any>(url: string, parameter: ApiParams) => ApiPromise<T>
  getAction: <T = any>(url: string, parameter?: ApiParams) => ApiPromise<T>
  postFormAction: <T = any>(url: string, parameter: ApiParams) => ApiPromise<T>
  deleteAction: <T = any>(url: string, parameter: ApiParams) => ApiPromise<T>
  downFile: (url: string, parameter: ApiParams) => Promise<Blob>
  downloadFile: (url: string, fileName: string, parameter: ApiParams) => Promise<void>
  uploadAction: <T = any>(url: string, parameter: FormData) => ApiPromise<T>
  getFileAccessHttpUrl: (avatar: string, subStr?: string) => string | undefined
  getFileAccessHttpUrl9000: (avatar: string, subStr?: string) => string | undefined
  getOperateList: (routerUrl: string) => Promise<string | undefined>
}

// 角色管理 API
export interface RoleApi {
  addRole: (params: ApiParams) => ApiPromise
  editRole: (params: ApiParams) => ApiPromise
  checkRoleCode: (params: ApiParams) => ApiPromise
  queryall: (params: ApiParams) => ApiPromise
}

// 用户管理 API
export interface UserApi {
  addUser: (params: ApiParams) => ApiPromise
  editUser: (params: ApiParams) => ApiPromise
  queryUserRole: (params: ApiParams) => ApiPromise
  getUserList: (params: ApiParams) => ApiPromise
  frozenBatch: (params: ApiParams) => ApiPromise
  checkOnlyUser: (params: ApiParams) => ApiPromise
  changePassword: (params: ApiParams) => ApiPromise
}

// 权限管理 API
export interface PermissionApi {
  addPermission: (params: ApiParams) => ApiPromise
  editPermission: (params: ApiParams) => ApiPromise
  getPermissionList: (params: ApiParams) => ApiPromise
  getSystemMenuList: (params: ApiParams) => ApiPromise
  getSystemSubmenu: (params: ApiParams) => ApiPromise
  getSystemSubmenuBatch: (params: ApiParams) => ApiPromise
  queryTreeList: (params: ApiParams) => ApiPromise
  queryTreeListForRole: (params: ApiParams) => ApiPromise
  queryListAsync: (params: ApiParams) => ApiPromise
  queryRolePermission: (params: ApiParams) => ApiPromise
  saveRolePermission: (params: ApiParams) => ApiPromise
  queryPermissionsByUser: () => ApiPromise
  loadAllRoleIds: (params: ApiParams) => ApiPromise
  getPermissionRuleList: (params: ApiParams) => ApiPromise
  queryPermissionRule: (params: ApiParams) => ApiPromise
}

// 部门管理 API
export interface DepartApi {
  queryDepartTreeList: (params: ApiParams) => ApiPromise
  queryIdTree: (params: ApiParams) => ApiPromise
  queryParentName: (params: ApiParams) => ApiPromise
  searchByKeywords: (params: ApiParams) => ApiPromise
  deleteByDepartId: (params: ApiParams) => ApiPromise
  queryDepartPermission: (params: ApiParams) => ApiPromise
  saveDepartPermission: (params: ApiParams) => ApiPromise
  queryTreeListForDeptRole: (params: ApiParams) => ApiPromise
  queryDeptRolePermission: (params: ApiParams) => ApiPromise
  saveDeptRolePermission: (params: ApiParams) => ApiPromise
  queryMyDepartTreeList: (params: ApiParams) => ApiPromise
}

// 日志管理 API
export interface LogApi {
  deleteLog: (params: ApiParams) => ApiPromise
  deleteLogList: (params: ApiParams) => ApiPromise
  getLoginfo: (params: ApiParams) => ApiPromise
  getVisitInfo: (params: ApiParams) => ApiPromise
}

// 数据字典 API
export interface DictApi {
  addDict: (params: ApiParams) => ApiPromise
  editDict: (params: ApiParams) => ApiPromise
  treeList: (params: ApiParams) => ApiPromise
  addDictItem: (params: ApiParams) => ApiPromise
  editDictItem: (params: ApiParams) => ApiPromise
  ajaxGetDictItems: (code: string, params?: ApiParams) => ApiPromise
  getDictItemsFromCache: (dictCode: string) => any[] | null
}

// 系统通告 API
export interface AnnouncementApi {
  doReleaseData: (params: ApiParams) => ApiPromise
  doReovkeData: (params: ApiParams) => ApiPromise
  getUserNoticeInfo: (params: ApiParams) => ApiPromise
}

// 其他 API
export interface OtherApi {
  queryUserByDepId: (params: ApiParams) => ApiPromise
  duplicateCheck: (params: ApiParams) => ApiPromise
  loadCategoryData: (params: ApiParams) => ApiPromise
  checkRuleByCode: (params: ApiParams) => ApiPromise
  getTransitURL: (url: string) => string
  transitRESTful: {
    get: <T = any>(url: string, parameter: ApiParams) => ApiPromise<T>
    post: <T = any>(url: string, parameter: ApiParams) => ApiPromise<T>
    put: <T = any>(url: string, parameter: ApiParams) => ApiPromise<T>
    http: <T = any>(url: string, parameter: ApiParams) => ApiPromise<T>
  }
}
