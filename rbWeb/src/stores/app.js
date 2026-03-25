import { defineStore } from 'pinia'
import { ACCESS_TOKEN, DEFAULT_COLOR, DEFAULT_THEME, DEFAULT_LAYOUT_MODE, DEFAULT_COLOR_WEAK, SIDEBAR_TYPE, DEFAULT_FIXED_HEADER, DEFAULT_FIXED_HEADER_HIDDEN, DEFAULT_FIXED_SIDEMENU, DEFAULT_CONTENT_WIDTH_TYPE, DEFAULT_MULTI_PAGE } from '@/store/mutation-types'

// 定义应用状态管理
const useAppStore = defineStore('app', {
  state: () => ({
    sidebar: {
      opened: true,
      withoutAnimation: false
    },
    device: 'desktop',
    theme: localStorage.getItem(DEFAULT_THEME) || 'light',
    color: localStorage.getItem(DEFAULT_COLOR) || '#1890ff',
    layout: localStorage.getItem(DEFAULT_LAYOUT_MODE) || 'sidemenu',
    contentWidth: localStorage.getItem(DEFAULT_CONTENT_WIDTH_TYPE) || 'Fluid',
    fixedHeader: localStorage.getItem(DEFAULT_FIXED_HEADER) ? localStorage.getItem(DEFAULT_FIXED_HEADER) === 'true' : true,
    fixedHeaderHidden: localStorage.getItem(DEFAULT_FIXED_HEADER_HIDDEN) ? localStorage.getItem(DEFAULT_FIXED_HEADER_HIDDEN) === 'true' : false,
    fixedSiderbar: localStorage.getItem(DEFAULT_FIXED_SIDEMENU) ? localStorage.getItem(DEFAULT_FIXED_SIDEMENU) === 'true' : true,
    colorWeak: localStorage.getItem(DEFAULT_COLOR_WEAK) ? localStorage.getItem(DEFAULT_COLOR_WEAK) === 'true' : false,
    multiPage: localStorage.getItem(DEFAULT_MULTI_PAGE) ? localStorage.getItem(DEFAULT_MULTI_PAGE) === 'true' : true,
    lang: localStorage.getItem('Language') || 'zh',
    systemPattern: localStorage.getItem('SystemPattern') || 'normal',
    // 自定义logo
    logoName: localStorage.getItem('logoName') || '',
    logoImg: localStorage.getItem('loginLogoImg') || '',
    logoIco: localStorage.getItem('logoIco') || '',
    // 单位换算字典
    unitItem: [],
    lengthUnit: localStorage.getItem('lengthUnit') || 'CM',
    weightUnit: localStorage.getItem('weightUnit') || 'KG',
    // 系统标题
    systemName: '',
    // 全局加载状态
    loading: false,
    // 加载计数，用于处理并发请求
    loadingCount: 0
  }),

  getters: {
    sidebarType: state => state.sidebar.opened,
    device: state => state.device,
    theme: state => state.theme,
    color: state => state.color,
    layout: state => state.layout,
    contentWidth: state => state.contentWidth,
    fixedHeader: state => state.fixedHeader,
    fixedHeaderHidden: state => state.fixedHeaderHidden,
    fixedSiderbar: state => state.fixedSiderbar,
    colorWeak: state => state.colorWeak,
    multiPage: state => state.multiPage,
    lang: state => state.lang,
    systemPattern: state => state.systemPattern,
    logoName: state => state.logoName,
    logoImg: state => state.logoImg,
    logoIco: state => state.logoIco,
    unitItem: state => state.unitItem,
    lengthUnit: state => state.lengthUnit,
    weightUnit: state => state.weightUnit,
    systemName: state => state.systemName
  },

  actions: {
    toggleSideBar ({ commit }) {
      this.sidebar.opened = !this.sidebar.opened
      this.sidebar.withoutAnimation = false
      if (this.sidebar.opened) {
        localStorage.setItem(SIDEBAR_TYPE, 'true')
      } else {
        localStorage.setItem(SIDEBAR_TYPE, 'false')
      }
    },
    closeSideBar ({ commit }, withoutAnimation) {
      localStorage.setItem(SIDEBAR_TYPE, 'false')
      this.sidebar.opened = false
      this.sidebar.withoutAnimation = withoutAnimation
    },
    toggleDevice ({ commit }, device) {
      this.device = device
    },
    toggleTheme ({ commit }, theme) {
      localStorage.setItem(DEFAULT_THEME, theme)
      this.theme = theme
    },
    toggleLayoutMode ({ commit }, mode) {
      localStorage.setItem(DEFAULT_LAYOUT_MODE, mode)
      this.layout = mode
    },
    toggleColorWeak ({ commit }, colorWeak) {
      localStorage.setItem(DEFAULT_COLOR_WEAK, colorWeak)
      this.colorWeak = colorWeak
    },
    toggleFixedHeader ({ commit }, fixedHeader) {
      localStorage.setItem(DEFAULT_FIXED_HEADER, fixedHeader)
      this.fixedHeader = fixedHeader
    },
    toggleFixedHeaderHidden ({ commit }, show) {
      localStorage.setItem(DEFAULT_FIXED_HEADER_HIDDEN, show)
      this.fixedHeaderHidden = show
    },
    toggleFixedSiderbar ({ commit }, fixedSiderbar) {
      localStorage.setItem(DEFAULT_FIXED_SIDEMENU, fixedSiderbar)
      this.fixedSiderbar = fixedSiderbar
    },
    toggleContentWidth ({ commit }, type) {
      localStorage.setItem(DEFAULT_CONTENT_WIDTH_TYPE, type)
      this.contentWidth = type
    },
    toggleColor ({ commit }, color) {
      localStorage.setItem(DEFAULT_COLOR, color)
      this.color = color
    },
    toggleMultiPage ({ commit }, multiPage) {
      localStorage.setItem(DEFAULT_MULTI_PAGE, multiPage)
      this.multiPage = multiPage
    },
    setLanguage ({ commit }, lang) {
      localStorage.setItem('Language', lang)
      this.lang = lang
    },
    setSystemPattern ({ commit }, pattern) {
      localStorage.setItem('SystemPattern', pattern)
      this.systemPattern = pattern
    },
    setLogoName ({ commit }, name) {
      localStorage.setItem('logoName', name)
      this.logoName = name
    },
    setLogoImg ({ commit }, img) {
      localStorage.setItem('loginLogoImg', img)
      this.logoImg = img
    },
    setLogoIco ({ commit }, ico) {
      localStorage.setItem('logoIco', ico)
      this.logoIco = ico
    },
    UnitItem ({ commit }, unit) {
      this.unitItem = unit
    },
    ToggleLengthUnit ({ commit }, unit) {
      localStorage.setItem('lengthUnit', unit)
      this.lengthUnit = unit
    },
    ToggleWeightUnit ({ commit }, unit) {
      localStorage.setItem('weightUnit', unit)
      this.weightUnit = unit
    },
    setSystemName ({ commit }, name) {
      this.systemName = name
    },
    // 开始加载
    startLoading () {
      this.loadingCount++
      this.loading = true
    },
    // 结束加载
    endLoading () {
      if (this.loadingCount > 0) {
        this.loadingCount--
      }
      if (this.loadingCount === 0) {
        this.loading = false
      }
    },
    // 重置加载状态
    resetLoading () {
      this.loadingCount = 0
      this.loading = false
    }
  }
})

export default useAppStore
