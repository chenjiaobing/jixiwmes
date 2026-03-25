// 应用状态mixin（Vue 3 Composition API风格）
import { computed } from 'vue'
import useAppStore from '@/stores/app'

// 创建组合式函数，替代传统的mixin
export function useAppState() {
  const appStore = useAppStore()

  return {
    layoutMode: computed(() => appStore.layout),
    navTheme: computed(() => appStore.theme),
    primaryColor: computed(() => appStore.color),
    colorWeak: computed(() => appStore.colorWeak),
    multipage: computed(() => appStore.multiPage), // 多页签设置
    fixedHeader: computed(() => appStore.fixedHeader),
    fixSiderbar: computed(() => appStore.fixedSiderbar),
    contentWidth: computed(() => appStore.contentWidth),
    autoHideHeader: computed(() => appStore.fixedHeaderHidden),
    sidebarOpened: computed(() => appStore.sidebar.opened),
    device: computed(() => appStore.device),

    // 设备判断方法
    isMobile() {
      return appStore.device === 'mobile'
    },

    isDesktop() {
      return appStore.device === 'desktop'
    }
  }
}

// 保留传统mixin形式，用于兼容旧组件
export const mixin = {
  computed: {
    layoutMode: {
      get() {
        return this.$store.layout
      }
    },
    navTheme: {
      get() {
        return this.$store.theme
      }
    },
    primaryColor: {
      get() {
        return this.$store.color
      }
    },
    colorWeak: {
      get() {
        return this.$store.colorWeak
      }
    },
    multipage: {
      get() {
        return this.$store.multiPage
      }
    },
    fixedHeader: {
      get() {
        return this.$store.fixedHeader
      }
    },
    fixSiderbar: {
      get() {
        return this.$store.fixedSiderbar
      }
    },
    contentWidth: {
      get() {
        return this.$store.contentWidth
      }
    },
    autoHideHeader: {
      get() {
        return this.$store.fixedHeaderHidden
      }
    },
    sidebarOpened: {
      get() {
        return this.$store.sidebar.opened
      }
    },
    device: {
      get() {
        return this.$store.device
      }
    }
  },
  methods: {
    isMobile() {
      return this.device === 'mobile'
    },
    isDesktop() {
      return this.device === 'desktop'
    }
  }
}

export const mixinDevice = mixin
