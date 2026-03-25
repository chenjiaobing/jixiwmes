// 动画工具库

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
 * 平滑滚动到指定元素
 * @param {HTMLElement|string} element - 目标元素或选择器
 * @param {Object} options - 滚动选项
 * @param {number} options.duration - 滚动持续时间（毫秒）
 * @param {number} options.offset - 偏移量（像素）
 * @param {Function} options.callback - 回调函数
 */
export const scrollToElement = (element, options = {}) => {
  const {
    duration = 500,
    offset = 0,
    callback = () => {}
  } = options

  const targetElement = typeof element === 'string' ? document.querySelector(element) : element
  if (!targetElement) return

  const startPosition = window.pageYOffset
  const targetPosition = targetElement.getBoundingClientRect().top + startPosition - offset
  const distance = targetPosition - startPosition
  const startTime = performance.now()

  const easeInOutCubic = (t) => {
    return t < 0.5 ? 4 * t * t * t : (t - 1) * (2 * t - 2) * (2 * t - 2) + 1
  }

  const animation = (currentTime) => {
    const timeElapsed = currentTime - startTime
    const progress = Math.min(timeElapsed / duration, 1)
    const easeProgress = easeInOutCubic(progress)

    window.scrollTo(0, startPosition + distance * easeProgress)

    if (timeElapsed < duration) {
      requestAnimationFrame(animation)
    } else {
      callback()
    }
  }

  requestAnimationFrame(animation)
}

/**
 * 平滑滚动到顶部
 * @param {Object} options - 滚动选项
 */
export const scrollToTop = (options = {}) => {
  scrollToElement('html', { ...options, offset: 0 })
}

/**
 * 添加元素进入视口动画
 * @param {HTMLElement} element - 目标元素
 * @param {string} animationClass - 动画类名
 * @param {number} threshold - 触发阈值（0-1）
 */
export const addInViewAnimation = (element, animationClass, threshold = 0.1) => {
  const observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add(animationClass)
          observer.unobserve(entry.target)
        }
      })
    },
    { threshold }
  )

  observer.observe(element)
  return observer
}

/**
 * 批量添加元素进入视口动画
 * @param {string} selector - 选择器
 * @param {string} animationClass - 动画类名
 * @param {number} threshold - 触发阈值（0-1）
 */
export const addBatchInViewAnimation = (selector, animationClass, threshold = 0.1) => {
  const elements = document.querySelectorAll(selector)
  const observers = []

  elements.forEach((element) => {
    const observer = addInViewAnimation(element, animationClass, threshold)
    observers.push(observer)
  })

  return observers
}

/**
 * 创建淡入效果
 * @param {HTMLElement} element - 目标元素
 * @param {number} duration - 动画持续时间（毫秒）
 * @param {Function} callback - 回调函数
 */
export const fadeIn = (element, duration = 300, callback = () => {}) => {
  element.style.opacity = '0'
  element.style.transition = `opacity ${duration}ms ease-in-out`
  element.style.display = 'block'

  // 触发重排
  void element.offsetWidth

  element.style.opacity = '1'

  setTimeout(() => {
    callback()
  }, duration)
}

/**
 * 创建淡出效果
 * @param {HTMLElement} element - 目标元素
 * @param {number} duration - 动画持续时间（毫秒）
 * @param {Function} callback - 回调函数
 */
export const fadeOut = (element, duration = 300, callback = () => {}) => {
  element.style.opacity = '1'
  element.style.transition = `opacity ${duration}ms ease-in-out`

  // 触发重排
  void element.offsetWidth

  element.style.opacity = '0'

  setTimeout(() => {
    element.style.display = 'none'
    callback()
  }, duration)
}

/**
 * 创建滑动效果
 * @param {HTMLElement} element - 目标元素
 * @param {string} direction - 滑动方向（left, right, top, bottom）
 * @param {number} duration - 动画持续时间（毫秒）
 * @param {string} mode - 动画模式（in, out）
 * @param {Function} callback - 回调函数
 */
export const slide = (element, direction = 'left', duration = 300, mode = 'in', callback = () => {}) => {
  const startValues = {
    left: { in: { x: '-100%', opacity: 0 }, out: { x: '0%', opacity: 1 } },
    right: { in: { x: '100%', opacity: 0 }, out: { x: '0%', opacity: 1 } },
    top: { in: { y: '-100%', opacity: 0 }, out: { y: '0%', opacity: 1 } },
    bottom: { in: { y: '100%', opacity: 0 }, out: { y: '0%', opacity: 1 } }
  }

  const endValues = {
    left: { in: { x: '0%', opacity: 1 }, out: { x: '-100%', opacity: 0 } },
    right: { in: { x: '0%', opacity: 1 }, out: { x: '100%', opacity: 0 } },
    top: { in: { y: '0%', opacity: 1 }, out: { y: '-100%', opacity: 0 } },
    bottom: { in: { y: '0%', opacity: 1 }, out: { y: '100%', opacity: 0 } }
  }

  const start = startValues[direction][mode]
  const end = endValues[direction][mode]

  element.style.position = 'relative'
  element.style.transform = `translate${direction === 'left' || direction === 'right' ? 'X' : 'Y'}(${start.x})`
  element.style.opacity = start.opacity
  element.style.transition = `transform ${duration}ms ease-in-out, opacity ${duration}ms ease-in-out`

  if (mode === 'in') {
    element.style.display = 'block'
  }

  // 触发重排
  void element.offsetWidth

  element.style.transform = `translate${direction === 'left' || direction === 'right' ? 'X' : 'Y'}(${end.x})`
  element.style.opacity = end.opacity

  setTimeout(() => {
    if (mode === 'out') {
      element.style.display = 'none'
    }
    callback()
  }, duration)
}

/**
 * 创建缩放效果
 * @param {HTMLElement} element - 目标元素
 * @param {number} duration - 动画持续时间（毫秒）
 * @param {string} mode - 动画模式（in, out）
 * @param {Function} callback - 回调函数
 */
export const scale = (element, duration = 300, mode = 'in', callback = () => {}) => {
  const start = mode === 'in' ? { scale: 0.8, opacity: 0 } : { scale: 1, opacity: 1 }
  const end = mode === 'in' ? { scale: 1, opacity: 1 } : { scale: 0.8, opacity: 0 }

  element.style.transform = `scale(${start.scale})`
  element.style.opacity = start.opacity
  element.style.transition = `transform ${duration}ms ease-in-out, opacity ${duration}ms ease-in-out`

  if (mode === 'in') {
    element.style.display = 'block'
  }

  // 触发重排
  void element.offsetWidth

  element.style.transform = `scale(${end.scale})`
  element.style.opacity = end.opacity

  setTimeout(() => {
    if (mode === 'out') {
      element.style.display = 'none'
    }
    callback()
  }, duration)
}

/**
 * 脉冲动画
 * @param {HTMLElement} element - 目标元素
 * @param {number} duration - 动画持续时间（毫秒）
 * @param {number} iterations - 动画次数（infinite表示无限）
 */
export const pulse = (element, duration = 1000, iterations = 'infinite') => {
  element.style.animation = `pulse ${duration}ms ease-in-out ${iterations}`
}

/**
 * 摇摆动画
 * @param {HTMLElement} element - 目标元素
 * @param {number} duration - 动画持续时间（毫秒）
 * @param {number} iterations - 动画次数（infinite表示无限）
 */
export const shake = (element, duration = 500, iterations = 1) => {
  element.style.animation = `shake ${duration}ms ease-in-out ${iterations}`
}

/**
 * 旋转动画
 * @param {HTMLElement} element - 目标元素
 * @param {number} duration - 动画持续时间（毫秒）
 * @param {number} iterations - 动画次数（infinite表示无限）
 */
export const rotate = (element, duration = 2000, iterations = 'infinite') => {
  element.style.animation = `rotate ${duration}ms linear ${iterations}`
}

/**
 * 暂停动画
 * @param {HTMLElement} element - 目标元素
 */
export const pauseAnimation = (element) => {
  element.style.animationPlayState = 'paused'
}

/**
 * 恢复动画
 * @param {HTMLElement} element - 目标元素
 */
export const resumeAnimation = (element) => {
  element.style.animationPlayState = 'running'
}

/**
 * 停止动画
 * @param {HTMLElement} element - 目标元素
 */
export const stopAnimation = (element) => {
  element.style.animation = 'none'
}

/**
 * 创建关键帧动画
 * @param {string} name - 动画名称
 * @param {Object} keyframes - 关键帧对象
 * @param {Object} options - 动画选项
 * @returns {string} - 动画名称
 */
export const createKeyframesAnimation = (name, keyframes, options = {}) => {
  const { duration = 300, timingFunction = 'ease', delay = 0, iterationCount = 1, direction = 'normal', fillMode = 'forwards' } = options

  // 创建样式元素
  const styleElement = document.createElement('style')
  styleElement.type = 'text/css'

  // 生成关键帧CSS
  let keyframesCSS = `@keyframes ${name} {`
  for (const [percentage, properties] of Object.entries(keyframes)) {
    keyframesCSS += `${percentage}% {`
    for (const [prop, value] of Object.entries(properties)) {
      keyframesCSS += `${prop}: ${value};`
    }
    keyframesCSS += '}'
  }
  keyframesCSS += '}'

  // 添加到文档
  styleElement.innerHTML = keyframesCSS
  document.head.appendChild(styleElement)

  // 返回动画类名
  return `${name}-animation`
}
