<template>
  <div
    v-if="visible"
    :style="menuStyle"
    class="context-menu"
    @click.stop
    @contextmenu.prevent
  >
    <div
      v-for="item in menuItems"
      :key="item.key"
      class="context-menu-item"
      :class="{
        'context-menu-item-disabled': item.disabled,
        'context-menu-item-divider': item.type === 'divider'
      }"
      :disabled="item.disabled"
      @click="handleItemClick(item)"
      @mouseenter="handleItemHover(item)"
      @mouseleave="handleItemLeave"
    >
      <!-- 分隔线 -->
      <div v-if="item.type === 'divider'" class="context-menu-divider"></div>

      <!-- 正常菜单项 -->
      <template v-else>
        <div class="context-menu-item-content">
          <!-- 图标 -->
          <a-icon
            v-if="item.icon"
            :type="item.icon"
            class="context-menu-item-icon"
            :style="{ color: item.iconColor || '#108ee9' }"
          />

          <!-- 文本 -->
          <span class="context-menu-item-text">{{ item.label }}</span>

          <!-- 快捷键 -->
          <span v-if="item.shortcut" class="context-menu-item-shortcut">
            {{ item.shortcut }}
          </span>
        </div>

        <!-- 子菜单 -->
        <div
          v-if="item.children && item.children.length > 0 && hoverItemKey === item.key"
          class="context-menu-submenu"
        >
          <context-menu
            :menu-items="item.children"
            :visible="true"
            :position="{
              x: $el.offsetWidth,
              y: $el.offsetTop
            }"
            :trigger-element="$el"
            @menu-item-click="handleSubMenuItemClick"
          />
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { message } from 'ant-design-vue'

const props = defineProps({
  // 菜单数据
  menuItems: {
    type: Array,
    default: () => []
  },
  // 是否可见
  visible: {
    type: Boolean,
    default: false
  },
  // 菜单位置
  position: {
    type: Object,
    default: () => ({ x: 0, y: 0 })
  },
  // 触发元素
  triggerElement: {
    type: [HTMLElement, null],
    default: null
  },
  // 菜单宽度
  width: {
    type: [String, Number],
    default: 180
  },
  // 是否点击外部关闭
  clickOutsideClose: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['menu-item-click', 'update:visible'])

// 响应式数据
const hoverItemKey = ref(null)
const menuRef = ref(null)

// 计算菜单样式
const menuStyle = computed(() => {
  let { x, y } = props.position

  // 确保菜单不会超出视口
  const viewportWidth = window.innerWidth
  const viewportHeight = window.innerHeight
  const menuWidth = typeof props.width === 'string' ? parseInt(props.width) : props.width || 180

  // 计算菜单高度（粗略估计）
  const menuItemHeight = 36
  const dividerHeight = 10
  const menuHeight = props.menuItems.reduce((height, item) => {
    return height + (item.type === 'divider' ? dividerHeight : menuItemHeight)
  }, 0)

  // 调整x坐标
  if (x + menuWidth > viewportWidth) {
    x = viewportWidth - menuWidth - 10
  }

  // 调整y坐标
  if (y + menuHeight > viewportHeight) {
    y = viewportHeight - menuHeight - 10
  }

  return {
    position: 'absolute',
    left: `${x}px`,
    top: `${y}px`,
    width: props.width
  }
})

// 处理菜单项点击
const handleItemClick = (item) => {
  if (item.disabled || item.type === 'divider') return

  if (item.children && item.children.length > 0) {
    // 展开子菜单
    hoverItemKey.value = hoverItemKey.value === item.key ? null : item.key
  } else {
    // 触发点击事件
    emit('menu-item-click', item)
    emit('update:visible', false)
  }
}

// 处理子菜单项点击
const handleSubMenuItemClick = (item) => {
  emit('menu-item-click', item)
  emit('update:visible', false)
}

// 处理菜单项鼠标进入
const handleItemHover = (item) => {
  if (item.disabled || item.type === 'divider' || !item.children || item.children.length === 0) {
    hoverItemKey.value = null
    return
  }

  hoverItemKey.value = item.key
}

// 处理菜单项鼠标离开
const handleItemLeave = () => {
  // 延迟关闭子菜单，避免快速移动鼠标时子菜单闪烁
  setTimeout(() => {
    hoverItemKey.value = null
  }, 100)
}

// 点击外部关闭菜单
const handleClickOutside = (event) => {
  if (props.visible && props.clickOutsideClose) {
    const menuElement = menuRef.value
    const triggerElement = props.triggerElement

    // 检查点击是否在菜单内部或触发元素上
    const isClickInsideMenu = menuElement && menuElement.contains(event.target)
    const isClickOnTrigger = triggerElement && triggerElement.contains(event.target)

    if (!isClickInsideMenu && !isClickOnTrigger) {
      emit('update:visible', false)
    }
  }
}

// 监听键盘事件
const handleKeyDown = (event) => {
  // ESC键关闭菜单
  if (event.key === 'Escape' && props.visible) {
    emit('update:visible', false)
  }
}

// 生命周期钩子
onMounted(() => {
  // 添加全局事件监听
  document.addEventListener('click', handleClickOutside)
  document.addEventListener('contextmenu', handleClickOutside)
  document.addEventListener('keydown', handleKeyDown)
})

onUnmounted(() => {
  // 移除全局事件监听
  document.removeEventListener('click', handleClickOutside)
  document.removeEventListener('contextmenu', handleClickOutside)
  document.removeEventListener('keydown', handleKeyDown)
})
</script>

<style scoped>
.context-menu {
  background-color: #fff;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  padding: 4px 0;
  z-index: 10000;
  font-size: 14px;
  line-height: 1.5;
  user-select: none;
  overflow: hidden;
}

.context-menu-item {
  display: flex;
  align-items: center;
  height: 36px;
  padding: 0 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.context-menu-item:hover {
  background-color: #e6f7ff;
  color: #108ee9;
}

.context-menu-item-disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.context-menu-item-disabled:hover {
  background-color: transparent;
  color: inherit;
}

.context-menu-item-divider {
  height: auto;
  padding: 0;
  cursor: default;
  background-color: transparent;
}

.context-menu-divider {
  height: 1px;
  background-color: #f0f0f0;
  margin: 4px 0;
}

.context-menu-item-content {
  display: flex;
  align-items: center;
  width: 100%;
  justify-content: space-between;
}

.context-menu-item-icon {
  margin-right: 8px;
  font-size: 16px;
}

.context-menu-item-text {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.context-menu-item-shortcut {
  font-size: 12px;
  color: #999;
  margin-left: 12px;
  font-family: 'Courier New', Courier, monospace;
}

.context-menu-submenu {
  position: absolute;
  left: 100%;
  top: 0;
  z-index: 10001;
  margin-left: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}
</style>
