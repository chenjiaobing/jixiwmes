// 应用状态类型
export interface AppState {
  sidebar: {
    opened: boolean
    withoutAnimation: boolean
  }
  device: 'desktop' | 'mobile'
  theme: 'light' | 'dark'
  color: string
  layout: string
  contentWidth: string
  fixedHeader: boolean
  fixedHeaderHidden: boolean
  fixedSiderbar: boolean
  colorWeak: boolean
  multiPage: boolean
  lang: string
  systemPattern: string
  logoName: string
  logoImg: string
  logoIco: string
  unitItem: any[]
  lengthUnit: string
  weightUnit: string
  systemName: string
  loading: boolean
  loadingCount: number
}

// 应用 Store 类型
export interface AppStore {
  state: () => AppState
  getters: {
    sidebarType: (state: AppState) => boolean
    device: (state: AppState) => 'desktop' | 'mobile'
    theme: (state: AppState) => 'light' | 'dark'
    color: (state: AppState) => string
    layout: (state: AppState) => string
    contentWidth: (state: AppState) => string
    fixedHeader: (state: AppState) => boolean
    fixedHeaderHidden: (state: AppState) => boolean
    fixedSiderbar: (state: AppState) => boolean
    colorWeak: (state: AppState) => boolean
    multiPage: (state: AppState) => boolean
    lang: (state: AppState) => string
    systemPattern: (state: AppState) => string
    logoName: (state: AppState) => string
    logoImg: (state: AppState) => string
    logoIco: (state: AppState) => string
    unitItem: (state: AppState) => any[]
    lengthUnit: (state: AppState) => string
    weightUnit: (state: AppState) => string
    systemName: (state: AppState) => string
  }
  actions: {
    toggleSideBar: (context: any) => void
    closeSideBar: (context: any, withoutAnimation: boolean) => void
    toggleDevice: (context: any, device: 'desktop' | 'mobile') => void
    toggleTheme: (context: any, theme: 'light' | 'dark') => void
    toggleLayoutMode: (context: any, mode: string) => void
    toggleColorWeak: (context: any, colorWeak: boolean) => void
    toggleFixedHeader: (context: any, fixedHeader: boolean) => void
    toggleFixedHeaderHidden: (context: any, show: boolean) => void
    toggleFixedSiderbar: (context: any, fixedSiderbar: boolean) => void
    toggleContentWidth: (context: any, type: string) => void
    toggleColor: (context: any, color: string) => void
    toggleMultiPage: (context: any, multiPage: boolean) => void
    setLanguage: (context: any, lang: string) => void
    setSystemPattern: (context: any, pattern: string) => void
    setLogoName: (context: any, name: string) => void
    setLogoImg: (context: any, img: string) => void
    setLogoIco: (context: any, ico: string) => void
    UnitItem: (context: any, unit: any[]) => void
    ToggleLengthUnit: (context: any, unit: string) => void
    ToggleWeightUnit: (context: any, unit: string) => void
    setSystemName: (context: any, name: string) => void
    startLoading: () => void
    endLoading: () => void
    resetLoading: () => void
  }
}

// 类型声明
declare const useAppStore: () => AppStore
export default useAppStore
