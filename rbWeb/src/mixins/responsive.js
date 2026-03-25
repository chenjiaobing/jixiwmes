// 响应式设计Mixin
import { ref, onMounted, onUnmounted } from 'vue'
import {
  getDeviceType,
  isMobile,
  isTablet,
  isDesktop,
  isLargeScreen,
  addMediaQueryListener,
  onViewportChange
} from '@/utils/responsive'

/**
 * 响应式设计Mixin
 * 提供设备检测和响应式相关功能
 */
export default function useResponsive() {
  // 响应式数据
  const deviceType = ref(getDeviceType())
  const viewportSize = ref({
    width: window.innerWidth,
    height: window.innerHeight
  })
  const isMobileDevice = ref(isMobile())
  const isTabletDevice = ref(isTablet())
  const isDesktopDevice = ref(isDesktop())
  const isLargeScreenDevice = ref(isLargeScreen())

  // 媒体查询监听引用
  let mediaQueryListeners = []

  // 更新设备类型
  const updateDeviceType = () => {
    deviceType.value = getDeviceType()
    isMobileDevice.value = isMobile()
    isTabletDevice.value = isTablet()
    isDesktopDevice.value = isDesktop()
    isLargeScreenDevice.value = isLargeScreen()
  }

  // 更新视口尺寸
  const updateViewportSize = () => {
    viewportSize.value = {
      width: window.innerWidth,
      height: window.innerHeight
    }
  }

  // 添加媒体查询监听
  const addMediaListener = (query, callback) => {
    const listener = addMediaQueryListener(query, callback)
    mediaQueryListeners.push(listener)
    return listener
  }

  // 生命周期钩子
  onMounted(() => {
    // 监听窗口大小变化
    const viewportListener = onViewportChange(() => {
      updateDeviceType()
      updateViewportSize()
    })

    mediaQueryListeners.push(viewportListener)
  })

  onUnmounted(() => {
    // 移除所有监听
    mediaQueryListeners.forEach(listener => {
      if (listener && typeof listener.remove === 'function') {
        listener.remove()
      }
    })
    mediaQueryListeners = []
  })

  // 返回响应式数据和方法
  return {
    // 设备类型
    deviceType,
    viewportSize,
    isMobile: isMobileDevice,
    isTablet: isTabletDevice,
    isDesktop: isDesktopDevice,
    isLargeScreen: isLargeScreenDevice,

    // 方法
    addMediaListener,
    updateDeviceType,
    updateViewportSize
  }
}
