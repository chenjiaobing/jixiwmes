// 操作类型常量
export const OPERATION_TYPE: {
  CREATE: 'create'
  UPDATE: 'update'
  DELETE: 'delete'
  BATCH: 'batch'
}

// 操作上下文类型
export interface OperationContext {
  onUndo?: (operation: Operation) => Promise<void>
  onRedo?: (operation: Operation) => Promise<void>
  [key: string]: any
}

// 基础操作类型
export interface BaseOperation {
  type: string
  context: OperationContext
  timestamp: number
}

// 创建操作类型
export interface CreateOperation extends BaseOperation {
  type: typeof OPERATION_TYPE.CREATE
  data: any
  entityType: string
}

// 更新操作类型
export interface UpdateOperation extends BaseOperation {
  type: typeof OPERATION_TYPE.UPDATE
  oldData: any
  newData: any
  entityType: string
}

// 删除操作类型
export interface DeleteOperation extends BaseOperation {
  type: typeof OPERATION_TYPE.DELETE
  data: any
  entityType: string
}

// 批量操作类型
export interface BatchOperation extends BaseOperation {
  type: typeof OPERATION_TYPE.BATCH
  operations: Operation[]
}

// 操作类型联合
export type Operation = CreateOperation | UpdateOperation | DeleteOperation | BatchOperation

// 撤销状态类型
export interface UndoState {
  history: Operation[]
  historyIndex: number
  maxHistorySize: number
  isPerformingUndoRedo: boolean
}

// 撤销 Store 类型
export interface UndoStore {
  state: () => UndoState
  getters: {
    canUndo: (state: UndoState) => boolean
    canRedo: (state: UndoState) => boolean
    undoList: (state: UndoState) => Operation[]
    redoList: (state: UndoState) => Operation[]
  }
  actions: {
    addOperation(operation: Operation): void
    recordCreate(data: any, type: string, context?: OperationContext): void
    recordUpdate(oldData: any, newData: any, type: string, context?: OperationContext): void
    recordDelete(data: any, type: string, context?: OperationContext): void
    recordBatch(operations: Operation[], context?: OperationContext): void
    undo(): Promise<void>
    redo(): Promise<void>
    executeUndo(operation: Operation): Promise<void>
    executeRedo(operation: Operation): Promise<void>
    clearHistory(): void
    setMaxHistorySize(size: number): void
  }
}

// 类型声明
declare const useUndoStore: () => UndoStore
export { useUndoStore }
