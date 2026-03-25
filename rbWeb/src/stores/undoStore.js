import { defineStore } from 'pinia'

// 定义操作历史类型
const OPERATION_TYPE = {
  CREATE: 'create',
  UPDATE: 'update',
  DELETE: 'delete',
  BATCH: 'batch'
}

export const useUndoStore = defineStore('undo', {
  state: () => ({
    // 操作历史栈
    history: [],
    // 当前历史位置索引
    historyIndex: -1,
    // 最大历史记录数
    maxHistorySize: 20,
    // 是否正在执行撤销/重做操作（防止递归）
    isPerformingUndoRedo: false
  }),

  getters: {
    // 是否可以撤销
    canUndo: (state) => state.historyIndex > 0,
    // 是否可以重做
    canRedo: (state) => state.historyIndex < state.history.length - 1,
    // 可撤销操作列表
    undoList: (state) => state.history.slice(0, state.historyIndex + 1).reverse(),
    // 可重做操作列表
    redoList: (state) => state.history.slice(state.historyIndex + 1)
  },

  actions: {
    // 添加操作到历史记录
    addOperation(operation) {
      if (this.isPerformingUndoRedo) return

      // 如果当前不是最新位置，清除后面的历史记录
      if (this.historyIndex < this.history.length - 1) {
        this.history = this.history.slice(0, this.historyIndex + 1)
      }

      // 添加新操作
      this.history.push(operation)
      this.historyIndex++

      // 限制历史记录数量
      if (this.history.length > this.maxHistorySize) {
        this.history.shift()
        this.historyIndex--
      }
    },

    // 记录创建操作
    recordCreate(data, type, context = {}) {
      this.addOperation({
        type: OPERATION_TYPE.CREATE,
        data: JSON.parse(JSON.stringify(data)),
        entityType: type,
        context,
        timestamp: Date.now()
      })
    },

    // 记录更新操作
    recordUpdate(oldData, newData, type, context = {}) {
      this.addOperation({
        type: OPERATION_TYPE.UPDATE,
        oldData: JSON.parse(JSON.stringify(oldData)),
        newData: JSON.parse(JSON.stringify(newData)),
        entityType: type,
        context,
        timestamp: Date.now()
      })
    },

    // 记录删除操作
    recordDelete(data, type, context = {}) {
      this.addOperation({
        type: OPERATION_TYPE.DELETE,
        data: JSON.parse(JSON.stringify(data)),
        entityType: type,
        context,
        timestamp: Date.now()
      })
    },

    // 记录批量操作
    recordBatch(operations, context = {}) {
      this.addOperation({
        type: OPERATION_TYPE.BATCH,
        operations: JSON.parse(JSON.stringify(operations)),
        context,
        timestamp: Date.now()
      })
    },

    // 撤销操作
    async undo() {
      if (!this.canUndo) return

      this.isPerformingUndoRedo = true
      const operation = this.history[this.historyIndex]
      
      try {
        // 执行撤销操作
        await this.executeUndo(operation)
        // 更新历史索引
        this.historyIndex--
      } catch (error) {
        console.error('撤销操作失败:', error)
      } finally {
        this.isPerformingUndoRedo = false
      }
    },

    // 重做操作
    async redo() {
      if (!this.canRedo) return

      this.isPerformingUndoRedo = true
      const operation = this.history[this.historyIndex + 1]
      
      try {
        // 执行重做操作
        await this.executeRedo(operation)
        // 更新历史索引
        this.historyIndex++
      } catch (error) {
        console.error('重做操作失败:', error)
      } finally {
        this.isPerformingUndoRedo = false
      }
    },

    // 执行撤销逻辑
    async executeUndo(operation) {
      switch (operation.type) {
        case OPERATION_TYPE.CREATE:
          // 撤销创建：删除创建的数据
          if (operation.context.onUndo) {
            await operation.context.onUndo(operation)
          }
          break
        case OPERATION_TYPE.UPDATE:
          // 撤销更新：恢复旧数据
          if (operation.context.onUndo) {
            await operation.context.onUndo(operation)
          }
          break
        case OPERATION_TYPE.DELETE:
          // 撤销删除：恢复删除的数据
          if (operation.context.onUndo) {
            await operation.context.onUndo(operation)
          }
          break
        case OPERATION_TYPE.BATCH:
          // 撤销批量操作：逐个撤销子操作
          for (let i = operation.operations.length - 1; i >= 0; i--) {
            await this.executeUndo(operation.operations[i])
          }
          break
      }
    },

    // 执行重做逻辑
    async executeRedo(operation) {
      switch (operation.type) {
        case OPERATION_TYPE.CREATE:
          // 重做创建：重新创建数据
          if (operation.context.onRedo) {
            await operation.context.onRedo(operation)
          }
          break
        case OPERATION_TYPE.UPDATE:
          // 重做更新：重新应用新数据
          if (operation.context.onRedo) {
            await operation.context.onRedo(operation)
          }
          break
        case OPERATION_TYPE.DELETE:
          // 重做删除：重新删除数据
          if (operation.context.onRedo) {
            await operation.context.onRedo(operation)
          }
          break
        case OPERATION_TYPE.BATCH:
          // 重做批量操作：逐个重做子操作
          for (const subOperation of operation.operations) {
            await this.executeRedo(subOperation)
          }
          break
      }
    },

    // 清空历史记录
    clearHistory() {
      this.history = []
      this.historyIndex = -1
    },

    // 设置最大历史记录数
    setMaxHistorySize(size) {
      this.maxHistorySize = Math.max(1, size)
      // 如果当前历史记录超过新限制，截断
      if (this.history.length > this.maxHistorySize) {
        const excess = this.history.length - this.maxHistorySize
        this.history = this.history.slice(excess)
        this.historyIndex -= excess
        this.historyIndex = Math.max(-1, this.historyIndex)
      }
    }
  }
})

// 导出操作类型常量
export { OPERATION_TYPE }