// 撤销功能管理类
class UndoManager {
  constructor(options = {}) {
    // 最大历史记录数量
    this.maxHistory = options.maxHistory || 50
    // 历史记录栈
    this.historyStack = []
    // 当前操作索引
    this.currentIndex = -1
  }

  /**
   * 添加操作到历史记录
   * @param {Object} action - 操作对象，包含：
   *   - id: 操作ID
   *   - type: 操作类型
   *   - data: 操作数据
   *   - undo: 撤销函数
   *   - redo: 重做函数
   */
  addAction(action) {
    if (!action || typeof action.undo !== 'function' || typeof action.redo !== 'function') {
      console.error('Invalid action format. Action must have undo and redo functions.')
      return
    }

    // 如果当前不是在最新记录，清除之后的记录
    if (this.currentIndex < this.historyStack.length - 1) {
      this.historyStack = this.historyStack.slice(0, this.currentIndex + 1)
    }

    // 添加新操作
    this.historyStack.push(action)

    // 如果超过最大历史记录数，移除最早的记录
    if (this.historyStack.length > this.maxHistory) {
      this.historyStack.shift()
    } else {
      this.currentIndex++
    }
  }

  /**
   * 撤销操作
   * @returns {boolean} - 是否撤销成功
   */
  undo() {
    if (this.canUndo()) {
      const action = this.historyStack[this.currentIndex]
      action.undo()
      this.currentIndex--
      return true
    }
    return false
  }

  /**
   * 重做操作
   * @returns {boolean} - 是否重做成功
   */
  redo() {
    if (this.canRedo()) {
      this.currentIndex++
      const action = this.historyStack[this.currentIndex]
      action.redo()
      return true
    }
    return false
  }

  /**
   * 检查是否可以撤销
   * @returns {boolean}
   */
  canUndo() {
    return this.currentIndex >= 0
  }

  /**
   * 检查是否可以重做
   * @returns {boolean}
   */
  canRedo() {
    return this.currentIndex < this.historyStack.length - 1
  }

  /**
   * 清除所有历史记录
   */
  clear() {
    this.historyStack = []
    this.currentIndex = -1
  }

  /**
   * 获取当前历史记录状态
   * @returns {Object}
   */
  getState() {
    return {
      canUndo: this.canUndo(),
      canRedo: this.canRedo(),
      historyLength: this.historyStack.length,
      currentIndex: this.currentIndex
    }
  }

  /**
   * 获取历史记录列表
   * @returns {Array}
   */
  getHistory() {
    return this.historyStack
  }
}

// 创建单例实例
const undoManager = new UndoManager()

export default undoManager
export { UndoManager }
