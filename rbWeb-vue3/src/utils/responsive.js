// 响应式设计工具

// 设备类型枚举
export const DeviceType = {
  DESKTOP: 'desktop',
  TABLET: 'tablet',
  MOBILE: 'mobile'
}

// 断点配置
export const Breakpoints = {
  SMALL: 576,
  MEDIUM: 768,
  LARGE: 992,
  XLARGE: 1200,
  XXLARGE: 1600
}

// 媒体查询配置
export const MediaQueries = {
  SMALL: `(max-width: ${Breakpoints.SMALL - 1}px)`,
  MEDIUM: `(min-width: ${Breakpoints.SMALL}px) and (max-width: ${Breakpoints.MEDIUM - 1}px)`,
  LARGE: `(min-width: ${Breakpoints.MEDIUM}px) and (max-width: ${Breakpoints.LARGE - 1}px)`,
  XLARGE: `(min-width: ${Breakpoints.LARGE}px) and (max-width: ${Breakpoints.XLARGE - 1}px)`,
  XXLARGE: `(min-width: ${Breakpoints.XLARGE}px)`,
  TABLET: `(max-width: ${Breakpoints.LARGE - 1}px)`,
  MOBILE: `(max-width: ${Breakpoints.MEDIUM - 1}px)`,
  DESKTOP: `(min-width: ${Breakpoints.LARGE}px)`
}

/**
 * 获取当前设备类型
 * @returns {DeviceType}
 */
export const getDeviceType = () => {
  const width = window.innerWidth
  if (width < Breakpoints.MEDIUM) {
    return DeviceType.MOBILE
  } else if (width < Breakpoints.LARGE) {
    return DeviceType.TABLET
  } else {
    return DeviceType.DESKTOP
  }
}

/**
 * 检测是否为移动设备
 * @returns {boolean}
 */
export const isMobile = () => {
  return getDeviceType() === DeviceType.MOBILE
}

/**
 * 检测是否为平板设备
 * @returns {boolean}
 */
export const isTablet = () => {
  return getDeviceType() === DeviceType.TABLET
}

/**
 * 检测是否为桌面设备
 * @returns {boolean}
 */
export const isDesktop = () => {
  return getDeviceType() === DeviceType.DESKTOP
}

/**
 * 检测是否为大屏幕
 * @returns {boolean}
 */
export const isLargeScreen = () => {
  return window.innerWidth >= Breakpoints.XLARGE
}

/**
 * 添加媒体查询监听
 * @param {string} query - 媒体查询字符串
 * @param {Function} callback - 回调函数
 * @returns {Object} - 返回包含remove方法的对象，用于移除监听
 */
export const addMediaQueryListener = (query, callback) => {
  const mediaQuery = window.matchMedia(query)

  // 立即执行一次
  callback(mediaQuery.matches, mediaQuery)

  // 添加监听器
  const listener = (e) => {
    callback(e.matches, e)
  }

  mediaQuery.addEventListener('change', listener)

  // 返回移除方法
  return {
    remove: () => {
      mediaQuery.removeEventListener('change', listener)
    }
  }
}

/**
 * 响应式图片加载
 * @param {Object} sources - 不同断点的图片源
 * @param {Function} callback - 回调函数，返回匹配的图片源
 * @returns {Object} - 返回包含remove方法的对象，用于移除监听
 */
export const responsiveImage = (sources, callback) => {
  // 按断点从小到大排序
  const sortedSources = Object.entries(sources)
    .sort(([a], [b]) => {
      return Breakpoints[a.toUpperCase()] - Breakpoints[b.toUpperCase()]
    })
    .reverse() // 从大到小检查

  // 找到匹配的图片源
  const findMatch = () => {
    const width = window.innerWidth
    for (const [breakpoint, src] of sortedSources) {
      const bp = Breakpoints[breakpoint.toUpperCase()]
      if (width >= bp) {
        return src
      }
    }
    return sortedSources[sortedSources.length - 1][1] // 返回最小的图片源
  }

  // 执行回调
  const updateImage = () => {
    const match = findMatch()
    callback(match)
  }

  // 立即执行一次
  updateImage()

  // 添加窗口大小变化监听
  const handleResize = () => {
    updateImage()
  }

  window.addEventListener('resize', handleResize)

  // 返回移除方法
  return {
    remove: () => {
      window.removeEventListener('resize', handleResize)
    }
  }
}

/**
 * 防抖函数
 * @param {Function} func - 要执行的函数
 * @param {number} delay - 延迟时间（毫秒）
 * @returns {Function} - 防抖处理后的函数
 */
export const debounce = (func, delay = 250) => {
  let timeoutId
  return (...args) => {
    clearTimeout(timeoutId)
    timeoutId = setTimeout(() => func.apply(null, args), delay)
  }
}

/**
 * 节流函数
 * @param {Function} func - 要执行的函数
 * @param {number} limit - 时间限制（毫秒）
 * @returns {Function} - 节流处理后的函数
 */
export const throttle = (func, limit = 250) => {
  let inThrottle
  return (...args) => {
    if (!inThrottle) {
      func.apply(null, args)
      inThrottle = true
      setTimeout(() => inThrottle = false, limit)
    }
  }
}

/**
 * 获取视口尺寸
 * @returns {Object} - 包含width和height的对象
 */
export const getViewportSize = () => {
  return {
    width: window.innerWidth || document.documentElement.clientWidth || document.body.clientWidth,
    height: window.innerHeight || document.documentElement.clientHeight || document.body.clientHeight
  }
}

/**
 * 监听视口变化
 * @param {Function} callback - 回调函数
 * @param {boolean} [debounced=true] - 是否使用防抖
 * @returns {Object} - 返回包含remove方法的对象，用于移除监听
 */
export const onViewportChange = (callback, debounced = true) => {
  const handleResize = debounced ? debounce(callback) : callback

  window.addEventListener('resize', handleResize)

  // 立即执行一次
  callback(getViewportSize())

  return {
    remove: () => {
      window.removeEventListener('resize', handleResize)
    }
  }
}
