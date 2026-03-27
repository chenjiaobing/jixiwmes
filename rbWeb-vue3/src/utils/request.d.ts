import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'

// 扩展 AxiosRequestConfig 接口
export interface RequestConfig extends AxiosRequestConfig {
  hideLoading?: boolean
}

// 响应数据类型
export interface ResponseData<T = any> {
  success: boolean
  message: string
  result: T
  timestamp: number
  code?: number
}

// 创建的 axios 实例类型
export const service: AxiosInstance

// blobToJson 函数类型
export function blobToJson(data: Blob, userStore: any): void

// 错误处理函数类型
export function err(error: any): Promise<never>

export default service
