// 快捷键管理工具

/**
 * 快捷键管理类
 * 用于注册、注销和管理键盘快捷键
 */
export class ShortcutManager {
  constructor() {
    this.shortcuts = new Map()
    this.isEnabled = true
    this.currentScope = 'global'
    this.scopes = new Map()

    // 初始化全局作用域
    this.scopes.set('global', new Map())

    // 绑定事件监听
    this.handleKeyDown = this.handleKeyDown.bind(this)
    document.addEventListener('keydown', this.handleKeyDown)
  }

  /**
   * 处理键盘按下事件
   * @param {KeyboardEvent} event - 键盘事件对象
   */
  handleKeyDown(event) {
    if (!this.isEnabled) return

    // 生成组合键字符串
    const keyString = this.getKeyString(event)

    // 检查当前作用域的快捷键
    const currentScopeShortcuts = this.scopes.get(this.currentScope) || new Map()
    let shortcut = currentScopeShortcuts.get(keyString)

    // 如果当前作用域没有匹配的快捷键，检查全局作用域
    if (!shortcut) {
      const globalShortcuts = this.scopes.get('global') || new Map()
      shortcut = globalShortcuts.get(keyString)
    }

    // 执行快捷键回调
    if (shortcut && typeof shortcut.callback === 'function') {
      event.preventDefault()
      event.stopPropagation()
      shortcut.callback(event)
    }
  }

  /**
   * 生成快捷键字符串
   * @param {KeyboardEvent} event - 键盘事件对象
   * @returns {string} - 快捷键字符串，格式如 "Ctrl+Shift+A"
   */
  getKeyString(event) {
    const keys = []

    if (event.ctrlKey || event.metaKey) {
      keys.push('Ctrl')
    }
    if (event.altKey) {
      keys.push('Alt')
    }
    if (event.shiftKey) {
      keys.push('Shift')
    }

    // 获取按键名称，处理特殊按键
    let key = event.key.toLowerCase()

    // 处理特殊按键
    const specialKeys = {
      arrowup: 'Up',
      arrowdown: 'Down',
      arrowleft: 'Left',
      arrowright: 'Right',
      escape: 'Escape',
      enter: 'Enter',
      tab: 'Tab',
      space: 'Space',
      backspace: 'Backspace',
      delete: 'Delete',
      home: 'Home',
      end: 'End',
      pageup: 'PageUp',
      pagedown: 'PageDown',
      insert: 'Insert',
      f1: 'F1',
      f2: 'F2',
      f3: 'F3',
      f4: 'F4',
      f5: 'F5',
      f6: 'F6',
      f7: 'F7',
      f8: 'F8',
      f9: 'F9',
      f10: 'F10',
      f11: 'F11',
      f12: 'F12'
    }

    key = specialKeys[key] || key.toUpperCase()
    keys.push(key)

    return keys.join('+')
  }

  /**
   * 注册快捷键
   * @param {string} keyString - 快捷键字符串，格式如 "Ctrl+Shift+A"
   * @param {Function} callback - 回调函数
   * @param {Object} options - 选项
   * @param {string} options.scope - 作用域，默认为 'global'
   * @param {string} options.description - 快捷键描述
   * @returns {string} - 快捷键ID，用于注销
   */
  register(keyString, callback, options = {}) {
    const { scope = 'global', description = '' } = options

    // 确保作用域存在
    if (!this.scopes.has(scope)) {
      this.scopes.set(scope, new Map())
    }

    const scopeMap = this.scopes.get(scope)
    const id = `${scope}-${keyString}-${Date.now()}`

    // 注册快捷键
    scopeMap.set(keyString, {
      id,
      keyString,
      callback,
      scope,
      description
    })

    return id
  }

  /**
   * 注销快捷键
   * @param {string} id - 快捷键ID
   */
  unregister(id) {
    for (const [scope, scopeMap] of this.scopes.entries()) {
      for (const [keyString, shortcut] of scopeMap.entries()) {
        if (shortcut.id === id) {
          scopeMap.delete(keyString)
          return true
        }
      }
    }
    return false
  }

  /**
   * 注销指定作用域的所有快捷键
   * @param {string} scope - 作用域名称
   */
  unregisterScope(scope) {
    if (this.scopes.has(scope)) {
      this.scopes.get(scope).clear()
    }
  }

  /**
   * 注销所有快捷键
   */
  unregisterAll() {
    this.scopes.forEach(scopeMap => {
      scopeMap.clear()
    })
  }

  /**
   * 设置当前作用域
   * @param {string} scope - 作用域名称
   */
  setScope(scope) {
    this.currentScope = scope
    if (!this.scopes.has(scope)) {
      this.scopes.set(scope, new Map())
    }
  }

  /**
   * 获取当前作用域
   * @returns {string} - 当前作用域名称
   */
  getScope() {
    return this.currentScope
  }

  /**
   * 启用快捷键
   */
  enable() {
    this.isEnabled = true
  }

  /**
   * 禁用快捷键
   */
  disable() {
    this.isEnabled = false
  }

  /**
   * 获取所有快捷键
   * @returns {Object} - 所有快捷键按作用域分组
   */
  getAllShortcuts() {
    const result = {}
    for (const [scope, scopeMap] of this.scopes.entries()) {
      result[scope] = Array.from(scopeMap.values())
    }
    return result
  }

  /**
   * 获取当前作用域的快捷键
   * @returns {Array} - 当前作用域的快捷键数组
   */
  getCurrentShortcuts() {
    const scopeMap = this.scopes.get(this.currentScope) || new Map()
    return Array.from(scopeMap.values())
  }

  /**
   * 销毁快捷键管理器
   */
  destroy() {
    document.removeEventListener('keydown', this.handleKeyDown)
    this.unregisterAll()
  }
}

// 创建全局快捷键管理器实例
const shortcutManager = new ShortcutManager()

export default shortcutManager

// 常用快捷键注册函数
export const registerCommonShortcuts = () => {
  // 全局快捷键
  shortcutManager.register('Ctrl+S', (event) => {
    console.log('保存操作')
    // 触发全局保存事件
    const saveEvent = new CustomEvent('shortcut-save')
    document.dispatchEvent(saveEvent)
  }, {
    description: '保存当前操作'
  })

  shortcutManager.register('Ctrl+C', (event) => {
    console.log('复制操作')
    // 触发全局复制事件
    const copyEvent = new CustomEvent('shortcut-copy')
    document.dispatchEvent(copyEvent)
  }, {
    description: '复制选中内容'
  })

  shortcutManager.register('Ctrl+V', (event) => {
    console.log('粘贴操作')
    // 触发全局粘贴事件
    const pasteEvent = new CustomEvent('shortcut-paste')
    document.dispatchEvent(pasteEvent)
  }, {
    description: '粘贴内容'
  })

  shortcutManager.register('Ctrl+Z', (event) => {
    console.log('撤销操作')
    // 触发全局撤销事件
    const undoEvent = new CustomEvent('shortcut-undo')
    document.dispatchEvent(undoEvent)
  }, {
    description: '撤销上一步操作'
  })

  shortcutManager.register('Ctrl+Shift+Z', (event) => {
    console.log('重做操作')
    // 触发全局重做事件
    const redoEvent = new CustomEvent('shortcut-redo')
    document.dispatchEvent(redoEvent)
  }, {
    description: '重做上一步操作'
  })

  shortcutManager.register('Delete', (event) => {
    console.log('删除操作')
    // 触发全局删除事件
    const deleteEvent = new CustomEvent('shortcut-delete')
    document.dispatchEvent(deleteEvent)
  }, {
    description: '删除选中内容'
  })

  shortcutManager.register('Escape', (event) => {
    console.log('取消操作')
    // 触发全局取消事件
    const cancelEvent = new CustomEvent('shortcut-cancel')
    document.dispatchEvent(cancelEvent)
  }, {
    description: '取消当前操作'
  })

  // 表格常用快捷键
  shortcutManager.register('Ctrl+A', (event) => {
    console.log('全选操作')
    // 触发全局全选事件
    const selectAllEvent = new CustomEvent('shortcut-select-all')
    document.dispatchEvent(selectAllEvent)
  }, {
    description: '全选内容'
  })

  shortcutManager.register('Ctrl+F', (event) => {
    console.log('查找操作')
    // 触发全局查找事件
    const searchEvent = new CustomEvent('shortcut-search')
    document.dispatchEvent(searchEvent)
  }, {
    description: '打开查找功能'
  })

  shortcutManager.register('Ctrl+G', (event) => {
    console.log('定位操作')
    // 触发全局定位事件
    const gotoEvent = new CustomEvent('shortcut-goto')
    document.dispatchEvent(gotoEvent)
  }, {
    description: '定位到指定位置'
  })
}
