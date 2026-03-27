// Vue 3 中使用 mitt 或其他事件总线库替代 Vue 2 的事件总线
// 这里使用简单的 EventTarget 实现

class EventBus extends EventTarget {
  constructor() {
    super()
  }

  on(event, callback) {
    this.addEventListener(event, callback)
  }

  off(event, callback) {
    this.removeEventListener(event, callback)
  }

  emit(event, data) {
    this.dispatchEvent(new CustomEvent(event, { detail: data }))
  }
}

const bus = new EventBus()

let install = function (app) {
  // Vue 3 中使用 globalProperties 替代 prototype
  app.config.globalProperties.$bus = bus
  // 同时提供全局导入方式
  app.provide('bus', bus)
}

export default { install }
export { bus }
