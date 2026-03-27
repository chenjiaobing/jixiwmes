<template>
  <div class="drag-board">
    <div class="drag-board-header">
      <h3>{{ title }}</h3>
      <slot name="header-extra"></slot>
    </div>
    <div class="drag-board-content">
      <draggable
        v-model="boards"
        group="boards"
        @end="onBoardDragEnd"
        item-key="id"
        ghost-class="drag-ghost"
        chosen-class="drag-chosen"
        drag-class="drag-drag"
      >
        <div
          v-for="board in boards"
          :key="board.id"
          class="drag-board-column"
          :style="{
            width: columnWidth,
            minWidth: columnMinWidth
          }"
        >
          <div class="drag-board-column-header">
            <div class="drag-board-column-title">
              <span>{{ board.title }}</span>
              <span class="drag-board-column-count">{{ board.items.length }}</span>
            </div>
            <slot name="column-extra" :board="board"></slot>
          </div>
          <div class="drag-board-column-content">
            <draggable
              v-model="board.items"
              group="cards"
              @end="(e) => onCardDragEnd(e, board.id)"
              item-key="id"
              ghost-class="card-ghost"
              chosen-class="card-chosen"
              drag-class="card-drag"
              animation="300"
              :swap-threshold="0.5"
              :distance="5"
            >
              <div
                v-for="item in board.items"
                :key="item.id"
                class="drag-board-card"
                :class="['drag-board-card-' + item.status, { 'drag-board-card-urgent': item.urgent }]"
                @click="handleCardClick(item)"
              >
                <slot name="card" :item="item" :board="board"></slot>
              </div>
            </draggable>
            <div class="drag-board-column-placeholder" v-if="board.items.length === 0">
              <slot name="empty-column" :board="board"></slot>
            </div>
            <div class="drag-board-column-footer">
              <slot name="column-footer" :board="board"></slot>
            </div>
          </div>
        </div>
      </draggable>
    </div>
  </div>
</template>

<script setup>
import { ref, defineProps, defineEmits, watch } from 'vue'
import draggable from 'vuedraggable'

const props = defineProps({
  // 看板标题
  title: {
    type: String,
    default: '任务看板'
  },
  // 看板数据
  modelValue: {
    type: Array,
    required: true
  },
  // 列宽度
  columnWidth: {
    type: String,
    default: '300px'
  },
  // 列最小宽度
  columnMinWidth: {
    type: String,
    default: '250px'
  }
})

const emit = defineEmits(['update:modelValue', 'card-click', 'card-drag-end', 'board-drag-end'])

// 响应式看板数据
const boards = ref([...props.modelValue])

// 监听外部数据变化
watch(
  () => props.modelValue,
  (newValue) => {
    boards.value = [...newValue]
  },
  { deep: true }
)

// 监听内部数据变化
watch(
  boards,
  (newValue) => {
    emit('update:modelValue', [...newValue])
  },
  { deep: true }
)

// 卡片点击事件
const handleCardClick = (item) => {
  emit('card-click', item)
}

// 卡片拖拽结束事件
const onCardDragEnd = (e, boardId) => {
  const oldIndex = e.oldIndex
  const newIndex = e.newIndex
  const oldBoard = boards.value.find(b => b.id === boardId)
  const card = oldBoard.items[newIndex]

  // 检查卡片是否从一个看板移动到另一个看板
  let newBoardId = boardId
  let sourceBoardId = boardId

  if (e.to !== e.from) {
    // 查找目标看板
    const toBoardId = e.to.dataset.boardId
    if (toBoardId) {
      newBoardId = toBoardId
      sourceBoardId = boardId
    }
  }

  emit('card-drag-end', {
    card,
    oldIndex,
    newIndex,
    sourceBoardId,
    targetBoardId: newBoardId,
    event: e
  })
}

// 看板拖拽结束事件
const onBoardDragEnd = (e) => {
  emit('board-drag-end', {
    oldIndex: e.oldIndex,
    newIndex: e.newIndex,
    event: e
  })
}
</script>

<style lang="scss">
.drag-board {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
  border-radius: 4px;
  overflow: hidden;
}

.drag-board-header {
  padding: 16px 20px;
  background-color: #fff;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
  z-index: 10;
  h3 {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
    color: rgba(0, 0, 0, 0.85);
  }
}

.drag-board-content {
  flex: 1;
  display: flex;
  overflow-x: auto;
  overflow-y: hidden;
  padding: 20px;
  gap: 16px;
  background-color: #f5f7fa;

  // 自定义滚动条
  &::-webkit-scrollbar {
    height: 6px;
  }

  &::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
  }

  &::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;
  }

  &::-webkit-scrollbar-thumb:hover {
    background: #a8a8a8;
  }
}

.drag-board-column {
  background-color: #ebecf0;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
  }
}

.drag-board-column-header {
  padding: 12px 16px;
  background-color: #ebecf0;
  border-bottom: 1px solid #dddfe1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.drag-board-column-title {
  font-weight: 600;
  font-size: 14px;
  color: rgba(0, 0, 0, 0.85);
  display: flex;
  align-items: center;
  gap: 8px;
}

.drag-board-column-count {
  background-color: #dfe1e6;
  color: rgba(0, 0, 0, 0.65);
  font-size: 12px;
  font-weight: 400;
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 20px;
  text-align: center;
}

.drag-board-column-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: calc(100vh - 200px);

  // 自定义滚动条
  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;
  }

  &::-webkit-scrollbar-thumb:hover {
    background: #a8a8a8;
  }
}

.drag-board-column-placeholder {
  padding: 20px 0;
  text-align: center;
  color: rgba(0, 0, 0, 0.45);
  font-size: 14px;
  font-style: italic;
}

.drag-board-column-footer {
  padding: 8px 0;
  margin-top: auto;
}

.drag-board-card {
  background-color: #fff;
  border-radius: 4px;
  padding: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: move;
  transition: all 0.3s ease;
  user-select: none;
  border: 1px solid #e8e8e8;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
    transform: translateY(-2px);
  }

  &:active {
    cursor: grabbing;
  }

  &.drag-board-card-urgent {
    border-left: 4px solid #f5222d;
  }

  &.drag-board-card-todo {
    border-left: 4px solid #1890ff;
  }

  &.drag-board-card-doing {
    border-left: 4px solid #faad14;
  }

  &.drag-board-card-done {
    border-left: 4px solid #52c41a;
  }

  &.drag-board-card-canceled {
    border-left: 4px solid #8c8c8c;
    opacity: 0.7;
  }
}

// 拖拽动画效果
.drag-ghost {
  opacity: 0.5;
  transform: rotate(5deg);
}

.drag-chosen {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.drag-drag {
  opacity: 0.8;
  transform: scale(1.02);
}

.card-ghost {
  opacity: 0.5;
  transform: rotate(3deg);
}

.card-chosen {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.card-drag {
  opacity: 0.8;
  transform: scale(1.02);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
}
</style>

