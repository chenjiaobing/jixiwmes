/**
 * 供应商协同门户 (sup) 模块 Vuex Store
 * 
 * @author AI Assistant
 * @date 2026-04-01
 */

import Vue from 'vue'
import Vuex from 'vuex'
import { getSupplierDetail, assessCredit, getPerformanceStats } from '@/api/modules/sup'

Vue.use(Vuex)

const state = {
  // 当前选中的供应商信息
  currentSupplier: null,
  
  // 信用评估结果
  creditResult: null,
  
  // 绩效统计数据
  statsData: {},
  
  // 加载状态
  loading: false,
  
  // 错误信息
  error: null
}

const mutations = {
  /**
   * 设置当前供应商信息
   */
  SET_CURRENT_SUPPLIER(state, supplier) {
    state.currentSupplier = supplier
  },
  
  /**
   * 设置信用评估结果
   */
  SET_CREDIT_RESULT(state, result) {
    state.creditResult = result
  },
  
  /**
   * 设置绩效统计数据
   */
  SET_STATS_DATA(state, data) {
    state.statsData = data
  },
  
  /**
   * 设置加载状态
   */
  SET_LOADING(state, loading) {
    state.loading = loading
  },
  
  /**
   * 设置错误信息
   */
  SET_ERROR(state, error) {
    state.error = error
  },
  
  /**
   * 清除错误
   */
  CLEAR_ERROR(state) {
    state.error = null
  },
  
  /**
   * 重置状态
   */
  RESET_STATE(state) {
    state.currentSupplier = null
    state.creditResult = null
    state.statsData = {}
    state.error = null
  }
}

const actions = {
  /**
   * 加载供应商详情
   */
  async loadSupplier({ commit }, id) {
    try {
      commit('SET_LOADING', true)
      commit('CLEAR_ERROR')
      
      const res = await getSupplierDetail(id)
      
      if (res.success) {
        commit('SET_CURRENT_SUPPLIER', res.result)
        return res.result
      } else {
        commit('SET_ERROR', res.message || '加载失败')
        throw new Error(res.message || '加载失败')
      }
    } catch (error) {
      commit('SET_ERROR', error.message)
      throw error
    } finally {
      commit('SET_LOADING', false)
    }
  },
  
  /**
   * 评估供应商信用
   */
  async evaluateCredit({ commit, state }, supplierCode) {
    try {
      commit('SET_LOADING', true)
      commit('CLEAR_ERROR')
      
      const res = await assessCredit(supplierCode)
      
      if (res.success) {
        commit('SET_CREDIT_RESULT', res.result)
        
        // 更新当前供应商的信用信息
        if (state.currentSupplier) {
          const updatedSupplier = {
            ...state.currentSupplier,
            creditLevel: res.result.creditLevel,
            creditScore: res.result.creditScore,
            lastAssessTime: new Date().toLocaleString()
          }
          commit('SET_CURRENT_SUPPLIER', updatedSupplier)
        }
        
        return res.result
      } else {
        commit('SET_ERROR', res.message || '评估失败')
        throw new Error(res.message || '评估失败')
      }
    } catch (error) {
      commit('SET_ERROR', error.message)
      throw error
    } finally {
      commit('SET_LOADING', false)
    }
  },
  
  /**
   * 加载绩效统计
   */
  async loadStats({ commit }, { supplierCode, yearMonth }) {
    try {
      commit('SET_LOADING', true)
      commit('CLEAR_ERROR')
      
      const res = await getPerformanceStats(supplierCode, yearMonth)
      
      if (res.success && res.result) {
        commit('SET_STATS_DATA', res.result)
        return res.result
      } else {
        // 如果没有数据，返回默认值
        const defaultStats = {
          totalOrders: 0,
          onTimeDeliveries: 0,
          totalQty: 0,
          passQty: 0,
          reconciliationCount: 0,
          accurateReconciliations: 0
        }
        commit('SET_STATS_DATA', defaultStats)
        return defaultStats
      }
    } catch (error) {
      commit('SET_ERROR', error.message)
      // 返回默认值
      const defaultStats = {
        totalOrders: 0,
        onTimeDeliveries: 0,
        totalQty: 0,
        passQty: 0,
        reconciliationCount: 0,
        accurateReconciliations: 0
      }
      commit('SET_STATS_DATA', defaultStats)
      return defaultStats
    } finally {
      commit('SET_LOADING', false)
    }
  },
  
  /**
   * 更新供应商信息
   */
  updateSupplier({ commit }, supplier) {
    commit('SET_CURRENT_SUPPLIER', supplier)
  },
  
  /**
   * 清除当前供应商
   */
  clearCurrentSupplier({ commit }) {
    commit('RESET_STATE')
  }
}

const getters = {
  /**
   * 获取当前供应商编码
   */
  supplierCode: state => state.currentSupplier?.supplierCode,
  
  /**
   * 获取当前供应商名称
   */
  supplierName: state => state.currentSupplier?.supplierName,
  
  /**
   * 获取信用等级
   */
  creditLevel: state => state.currentSupplier?.creditLevel,
  
  /**
   * 获取信用分数
   */
  creditScore: state => state.currentSupplier?.creditScore,
  
  /**
   * 计算交货及时率
   */
  onTimeRate: state => {
    const stats = state.statsData
    if (!stats.totalOrders || stats.totalOrders === 0) return 0
    return ((stats.onTimeDeliveries / stats.totalOrders) * 100).toFixed(2)
  },
  
  /**
   * 计算质量合格率
   */
  qualityPassRate: state => {
    const stats = state.statsData
    if (!stats.totalQty || stats.totalQty === 0) return 0
    return ((Number(stats.passQty) / Number(stats.totalQty)) * 100).toFixed(2)
  },
  
  /**
   * 是否正在加载
   */
  isLoading: state => state.loading,
  
  /**
   * 是否有错误
   */
  hasError: state => !!state.error,
  
  /**
   * 错误信息
   */
  errorMessage: state => state.error
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}
