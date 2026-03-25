<template>
  <a-dropdown :trigger="['click']">
    <div class="j-vxe-ds-icons">
      <a-icon type="align-left" />
      <a-icon type="align-right" />
    </div>

    <!--    <div class="j-vxe-ds-btns">
      <a-button icon="caret-up" size="small" :disabled="disabledMoveUp" @click="handleRowMoveUp" />
      <a-button icon="caret-down" size="small" :disabled="disabledMoveDown" @click="handleRowMoveDown" />
    </div>-->

    <template #overlay>
      <a-menu>
        <a-menu-item key="0" :disabled="disabledMoveUp" @click="handleRowMoveUp">向上移</a-menu-item>
        <a-menu-item key="1" :disabled="disabledMoveDown" @click="handleRowMoveDown">向下移</a-menu-item>
        <a-menu-divider />
        <a-menu-item key="3" @click="handleRowInsertDown">插入一行</a-menu-item>
      </a-menu>
    </template>
  </a-dropdown>
</template>

<script setup>
import { computed, inject } from 'vue'
import { Dropdown, Menu, Icon } from 'ant-design-vue'
import { getEnhancedMixins } from '@/components/jeecg/JVxeTable/utils/cellUtils'

const props = defineProps({
  value: {
    type: [String, Number, Object, Array],
    default: null
  },
  row: {
    type: Object,
    default: () => ({})
  },
  column: {
    type: Object,
    default: () => ({})
  },
  params: {
    type: Object,
    default: () => ({})
  },
  renderOptions: {
    type: Object,
    default: () => ({})
  },
  renderType: {
    type: String,
    default: 'default'
  }
})

const emit = defineEmits(['change', 'trigger'])

const getParentContainer = inject('getParentContainer', (node) => node.parentNode)

// 从params中获取rows和rowIndex
const rows = computed(() => props.params.data || [])
const rowIndex = computed(() => props.params.rowIndex || 0)

// 排序结果保存字段
const dragSortKey = computed(() => props.renderOptions.dragSortKey || 'orderNum')

// 计算是否可以向上移动
const disabledMoveUp = computed(() => rowIndex.value === 0)

// 计算是否可以向下移动
const disabledMoveDown = computed(() => rowIndex.value === (rows.value.length - 1))

// 通用事件触发方法
const trigger = (name, event, args = []) => {
  emit('trigger', name, { ...event, row: props.row, column: props.column })
}

/** 向上移 */
const handleRowMoveUp = () => {
  if (!disabledMoveUp.value) {
    trigger('rowMoveUp', rowIndex.value)
  }
}

/** 向下移 */
const handleRowMoveDown = () => {
  if (!disabledMoveDown.value) {
    trigger('rowMoveDown', rowIndex.value)
  }
}

/** 插入一行 */
const handleRowInsertDown = () => {
  trigger('rowInsertDown', rowIndex.value)
}

// 组件增强配置
defineExpose({
  enhanced: {
    // 【功能开关】
    switches: {
      editRender: false
    }
  }
})
</script>

<style lang="less">
.j-vxe-ds-icons {
  position: relative;
  /*cursor: move;*/
  cursor: pointer;
  width: 14px;
  height: 100%;
  display: inline-block;

  .anticon-align-left,
  .anticon-align-right {
    position: absolute;
    top: 30%;
  }

  .anticon-align-left {
    left: 0;
  }

  .anticon-align-right {
    right: 0;
  }
}

.j-vxe-ds-btns {
  position: relative;
  cursor: pointer;
  width: 24px;
  height: 100%;
  display: flex;
  justify-content: center;
  flex-direction: column;
  align-content: center;

  .ant-btn {
    border: none;

    z-index: 0;
    padding: 0;
    width: 100%;
    /*height: 30%;*/
    height: 40%;
    display: block;
    border-radius: 0;

    &:hover {
      z-index: 1;
      /*  height: 40%;*/

      /*  & .anticon-caret-up,
        & .anticon-caret-down {
          top: 2px;
        }*/
    }

    &:last-child {
      margin-top: -1px;
    }

    & .anticon-caret-up,
    & .anticon-caret-down {
      vertical-align: top;
      position: relative;
      top: 0;
      transition: top 0.3s;
    }
  }
}
</style>
