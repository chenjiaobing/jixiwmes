<template>
  <div class="w-table" v-if="isfiltershow">
    <!-- 虚拟滚动容器 -->
    <div
      ref="virtualContainerRef"
      style="overflow: auto; height: 600px;"
      @scroll="onScroll"
    >
      <div
        :style="{
          height: `${itemHeight * dataSource.length}px`,
          width: '100%',
          position: 'relative'
        }"
      >
        <div
          :style="{
            transform: `translateY(${offsetTop}px)`,
            position: 'absolute',
            top: 0,
            left: 0,
            width: '100%'
          }"
        >
          <a-table
            :components="components"
            bordered
            v-bind="{ ...$props, ...$attrs }"
            :scroll="{ x: true, y: 'auto' }"
            :data-source="visibleData"
            :columns="filterColumn"
            :pagination="false"
            @click="handleTableClick"
          >
            <template #filterIcon>
              <a-icon type="setting" style="font-size: 16px; color: #108ee9" />
            </template>
            <template #filterDropdown>
              <a-card style="width: 400px">
                <a-row>
                  <a-checkbox-group @change="onColSettingsChange" :default-value="settingColumns">
                    <draggable group="people" @end="onDraggableend">
                      <a-col
                        :key="item.dataIndex"
                        span="12"
                        v-for="item in defColumns"
                        v-show="item.key != 'rowIndex' && item.dataIndex != 'action'"
                      >
                        <a-checkbox :value="item.dataIndex">
                          {{ item.title }}
                        </a-checkbox>
                      </a-col>
                    </draggable>
                  </a-checkbox-group>
                </a-row>
              </a-card>
            </template>

            <template v-for="(_, name) in $slots" #[name]>
              <slot :name="name" />
            </template>
            <template v-for="(_, name) in $scopedSlots" #[name]="scope">
              <slot :name="name" v-bind="scope" />
            </template>
          </a-table>

          <!-- 加载更多指示器 -->
          <div v-if="isLoading" class="virtual-loading-more">
            <a-spin size="small" />
            <span style="margin-left: 8px">加载中...</span>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div class="w-table" v-else></div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeMount, watch, computed } from 'vue'
import draggable from 'vuedraggable'
import { USER_NAME } from '@/store/mutation-types'
import { getAction, putAction } from '@/api/manage'
import { useRoute } from 'vue-router'
import { useVirtualizer } from '@tanstack/vue-virtual'

// 定义组件属性
const props = defineProps({
  columns: {
    type: Array,
    default: () => []
  },
  dataSource: {
    type: Array,
    default: () => []
  },
  headingCode: {
    type: String,
    default: '' // 需要给每个table都添加一个标识，这样读取表头才不会读错
  }
})

// 定义事件
const emit = defineEmits(['update:defaultValue', 'setChange', 'load-more'])

// 获取路由信息
const route = useRoute()

// 响应式数据
const components = reactive({
  header: { cell: changeTitle }
})
const settingColumns = ref([])
const filterColumn = ref([])
const defColumns = ref([...props.columns])
const isdrag = ref(false)
const username = ref(localStorage.getItem(USER_NAME))
const confNo = ref('CDLB')
const confItem = computed(() => route.name + ':colsettings' + props.headingCode)
const isfiltershow = ref(false)
const thDomRefs = ref({})
const draggingState = ref({})

// 虚拟滚动相关数据
const virtualContainerRef = ref(null)
const itemHeight = ref(50) // 默认行高
const overscan = ref(5) // 额外渲染的行数
const offsetTop = ref(0) // 滚动偏移量
const visibleStartIndex = ref(0) // 可见区域起始索引
const visibleEndIndex = ref(0) // 可见区域结束索引
const rowHeights = ref(new Map()) // 动态行高映射
const isLoading = ref(false) // 加载更多状态
const loadMoreThreshold = ref(100) // 距离底部多少像素时触发加载更多

// 计算可见数据
const visibleData = computed(() => {
  return props.dataSource.slice(visibleStartIndex.value, visibleEndIndex.value + 1)
})

// 虚拟滚动数据
const virtualItems = computed(() => {
  return visibleData.value
})

// 生命周期钩子
onBeforeMount(() => {
  renderColumns(props.columns)
})

onMounted(() => {
  initColumns()
})

// 监听dataSource变化
watch(() => props.dataSource, (newVal) => {
  Totalize(props.columns, newVal)
  renderColumns(props.columns)
}, { deep: true })

// 监听columns变化
watch(() => props.columns, (newVal) => {
  defColumns.value = [...newVal]
  renderColumns(newVal)
}, { deep: true })

// 表格点击事件处理
const handleTableClick = (e) => {
  if (!isdrag.value) {
    // 处理表格点击事件
  } else {
    isdrag.value = false
  }
}

// 滚动事件处理（添加防抖）
let scrollTimeout = null
const onScroll = () => {
  if (!virtualContainerRef.value) return

  // 防抖处理，减少计算频率
  if (scrollTimeout) {
    clearTimeout(scrollTimeout)
  }

  scrollTimeout = setTimeout(() => {
    const container = virtualContainerRef.value
    const scrollTop = container.scrollTop
    const containerHeight = container.clientHeight
    const scrollHeight = container.scrollHeight

    // 计算可见区域起始索引
    visibleStartIndex.value = Math.max(0, Math.floor(scrollTop / itemHeight.value) - overscan.value)

    // 计算可见区域结束索引
    visibleEndIndex.value = Math.min(
      props.dataSource.length - 1,
      Math.ceil((scrollTop + containerHeight) / itemHeight.value) + overscan.value
    )

    // 计算偏移量
    offsetTop.value = visibleStartIndex.value * itemHeight.value

    // 触发加载更多
    if (scrollHeight - scrollTop - containerHeight < loadMoreThreshold.value && !isLoading.value) {
      emit('load-more')
      isLoading.value = true
    }

    scrollTimeout = null
  }, 16) // 约60fps
}

// 动态计算行高
const calculateRowHeight = (index, content) => {
  // 简单实现：根据内容长度动态调整行高
  const baseHeight = 50
  const lineHeight = 20
  const contentLength = content?.toString().length || 0
  const lines = Math.ceil(contentLength / 50) // 假设每行50个字符
  return Math.max(baseHeight, lines * lineHeight)
}

// 设置行高
const setRowHeight = (index, height) => {
  rowHeights.value.set(index, height)
}

// 获取行高
const getRowHeight = (index) => {
  return rowHeights.value.get(index) || itemHeight.value
}

// 重置加载状态
const resetLoading = () => {
  isLoading.value = false
}

// 表头拖拽调整宽度和顺序
function changeTitle(h, props, children) {
  const { key, ...restProps } = props
  const col = filterColumn.value.find(col => {
    const k = col.dataIndex || col.key
    return k === key
  })

  if (!col || col.key == 'rowIndex') {
    return h('th', restProps, children)
  }

  const colIndex = filterColumn.value.findIndex(c => c.dataIndex === col.dataIndex && c.key !== 'rowIndex' && c.dataIndex !== 'action')

  const onDrag = (x) => {
    draggingState.value[key] = 0
    col.width = Math.max(x, 1)
    if (col.width < 160) {
      col.width = 160
    }
  }

  const onDragstop = () => {
    isdrag.value = true
    draggingState.value[key] = thDomRefs.value[key]?.getBoundingClientRect().width || col.width
    filterColumn.value = filterColumn.value.map(item => {
      if (item.dataIndex == col.dataIndex) {
        return col
      }
      return item
    })

    const data = {
      userNo: username.value,
      confNo: confNo.value,
      confItem: confItem.value,
      confVal: JSON.stringify(filterColumn.value)
    }
    putAction('/base/baseUser/userconfedit', data).then(() => {})
  }

  // 列头拖拽开始
  const onColumnDragStart = (e) => {
    e.dataTransfer.effectAllowed = 'move'
    e.dataTransfer.setData('text/plain', colIndex)
  }

  // 列头拖拽进入
  const onColumnDragEnter = (e) => {
    e.preventDefault()
    e.dataTransfer.dropEffect = 'move'
  }

  // 列头拖拽放下
  const onColumnDrop = (e) => {
    e.preventDefault()
    const oldIndex = parseInt(e.dataTransfer.getData('text/plain'))
    if (oldIndex !== colIndex) {
      const arr = []
      const arr2 = []

      filterColumn.value.forEach(v => {
        if (v.key == 'rowIndex' || v.dataIndex == 'action') {
          arr2.push(v)
        } else {
          arr.push(v)
        }
      })

      const currRow = arr.splice(oldIndex, 1)[0]
      const arr3 = [...arr]
      arr3.splice(colIndex, 0, currRow)
      const arr4 = [...arr2, ...arr3]

      arr4.forEach(item => {
        if (item.key != 'rowIndex') {
          item.customCell = () => {
            return {
              style: {
                wordWrap: 'break-word',
                wordBreak: 'break-all',
                whiteSpace: 'normal',
                minHeight: '50px',
                width: '160px'
              }
            }
          }
          item.customHeaderCell = () => {
            return {
              style: {
                whiteSpace: 'pre-wrap'
              }
            }
          }
        }
      })

      filterColumn.value = arr4

      const data = {
        userNo: username.value,
        confNo: confNo.value,
        confItem: confItem.value,
        confVal: JSON.stringify(arr4)
      }
      putAction('/base/baseUser/userconfedit', data).then(() => {})
    }
  }

  return h('th', {
    ...restProps,
    ref: (r) => { thDomRefs.value[key] = r },
    width: col.width,
    class: 'resize-table-th',
    onClick: handleTableClick,
    draggable: col.key !== 'rowIndex' && col.dataIndex !== 'action',
    ondragstart: onColumnDragStart,
    ondragover: (e) => e.preventDefault(),
    ondragenter: onColumnDragEnter,
    ondrop: onColumnDrop
  }, [
    // 拖拽图标
    h('span', {
      class: 'table-column-drag-icon'
    }, [
      h('a-icon', {
        type: 'drag'
      })
    ]),
    children,
    h('vue-draggable-resizable', {
      class: 'table-draggable-handle',
      w: 10,
      x: draggingState.value[key] || col.width,
      z: 1,
      axis: 'x',
      draggable: true,
      resizable: false,
      onDragging: onDrag,
      onDragstop
    })
  ])
}

// 列拖拽结束事件
const onDraggableend = (e) => {
  const arr = []
  const arr2 = []

  filterColumn.value.forEach(v => {
    if (v.key == 'rowIndex' || v.dataIndex == 'action') {
      arr2.push(v)
    } else {
      arr.push(v)
    }
  })

  const currRow = arr.splice(e.oldIndex - 1, 1)[0]
  const arr3 = [...arr]
  arr3.splice(e.newIndex - 1, 0, currRow)
  const arr4 = [...arr2, ...arr3]

  arr4.forEach(item => {
    if (item.key != 'rowIndex') {
      item.customCell = () => {
        return {
          style: {
            wordWrap: 'break-word',
            wordBreak: 'break-all',
            whiteSpace: 'normal',
            minHeight: '50px',
            width: '160px'
          }
        }
      }
      item.customHeaderCell = () => {
        return {
          style: {
            whiteSpace: 'pre-wrap'
          }
        }
      }
    }
  })

  filterColumn.value = arr4

  const data = {
    userNo: username.value,
    confNo: confNo.value,
    confItem: confItem.value,
    confVal: JSON.stringify(arr4)
  }
  putAction('/base/baseUser/userconfedit', data).then(() => {})
}

// 表格列头拖拽开始事件
const onColumnDragStart = (e, index) => {
  draggingState.value.draggingColumnIndex = index
  e.dataTransfer.effectAllowed = 'move'
  e.dataTransfer.setData('text/plain', index)
}

// 表格列头拖拽进入事件
const onColumnDragEnter = (e) => {
  e.preventDefault()
  e.dataTransfer.dropEffect = 'move'
}

// 表格列头拖拽结束事件
const onColumnDragEnd = (e, newIndex) => {
  const oldIndex = draggingState.value.draggingColumnIndex
  if (oldIndex === undefined || oldIndex === newIndex) return

  const arr = []
  const arr2 = []

  filterColumn.value.forEach(v => {
    if (v.key == 'rowIndex' || v.dataIndex == 'action') {
      arr2.push(v)
    } else {
      arr.push(v)
    }
  })

  const currRow = arr.splice(oldIndex, 1)[0]
  const arr3 = [...arr]
  arr3.splice(newIndex, 0, currRow)
  const arr4 = [...arr2, ...arr3]

  arr4.forEach(item => {
    if (item.key != 'rowIndex') {
      item.customCell = () => {
        return {
          style: {
            wordWrap: 'break-word',
            wordBreak: 'break-all',
            whiteSpace: 'normal',
            minHeight: '50px',
            width: '160px'
          }
        }
      }
      item.customHeaderCell = () => {
        return {
          style: {
            whiteSpace: 'pre-wrap'
          }
        }
      }
    }
  })

  filterColumn.value = arr4

  const data = {
    userNo: username.value,
    confNo: confNo.value,
    confItem: confItem.value,
    confVal: JSON.stringify(arr4)
  }
  putAction('/base/baseUser/userconfedit', data).then(() => {})

  draggingState.value.draggingColumnIndex = undefined
}

// 表格列头拖拽放下事件
const onColumnDrop = (e, newIndex) => {
  e.preventDefault()
  onColumnDragEnd(e, newIndex)
}

// 渲染列
const renderColumns = (columns) => {
  const updatedColumns = [...columns].map(item => {
    const updatedItem = { ...item }
    if (!updatedItem.width) {
      updatedItem.width = 160
    }

    if (updatedItem.dataIndex == 'action') {
      updatedItem.filterDropdown = true
      updatedItem.filterIcon = true
    } else {
      if (updatedItem.key != 'rowIndex') {
        updatedItem.sorter = true
      }
    }

    if (updatedItem.key != 'rowIndex') {
      updatedItem.customCell = () => {
        return {
          style: {
            wordWrap: 'break-word',
            wordBreak: 'break-all',
            whiteSpace: 'normal',
            minHeight: '50px',
            width: '160px'
          }
        }
      }
      updatedItem.customHeaderCell = () => {
        return {
          style: {
            whiteSpace: 'pre-wrap'
          }
        }
      }
    }

    return updatedItem
  })

  filterColumn.value = updatedColumns
}

// 计算列总计
const Totalize = (columns, dataSource) => {
  const updatedColumns = [...columns].map(item => {
    const updatedItem = { ...item }
    // 通过isTotalize字段判断是否计算总数
    if (updatedItem.isTotalize === true) {
      let total = 0
      const dataIndex = updatedItem.dataIndex

      dataSource.forEach(row => {
        if (row[dataIndex]) {
          total += Number(row[dataIndex])
        }
      })

      if (updatedItem.title.indexOf('(') != -1) {
        updatedItem.title = updatedItem.title.substring(0, updatedItem.title.indexOf('(') + 1)
        updatedItem.title = updatedItem.title + total + ')'
      } else {
        updatedItem.title = updatedItem.title + `(${total})`
      }
    }

    return updatedItem
  })

  defColumns.value = updatedColumns
}

// 表头展示隐藏变化时触发
const onColSettingsChange = (checkedValues) => {
  const arr = []
  defColumns.value.forEach(item => {
    if (item.key != 'rowIndex' && item.dataIndex != 'action') {
      checkedValues.forEach(v => {
        if (item.key == v || v == item.dataIndex) {
          arr.push(item.dataIndex)
        }
      })
    }
  })

  const arr2 = []
  props.columns.forEach(v => {
    if (v.key == 'rowIndex' || v.dataIndex == 'action') {
      arr2.push(v)
    }
    arr.forEach(item => {
      if (item == v.key || v.dataIndex == item) {
        arr2.push(v)
      }
    })
  })

  settingColumns.value = arr

  // 保留之前的列宽设置
  arr2.forEach(v => {
    const existingCol = filterColumn.value.find(item => item.dataIndex == v.dataIndex)
    if (existingCol && existingCol.width) {
      v.width = existingCol.width
    }
  })

  const data = {
    userNo: username.value,
    confNo: confNo.value,
    confItem: confItem.value,
    confVal: JSON.stringify(arr2)
  }
  putAction('/base/baseUser/userconfedit', data).then(() => {})

  emit('update:defaultValue', settingColumns.value)

  arr2.forEach(item => {
    if (item.key != 'rowIndex') {
      item.customCell = () => {
        return {
          style: {
            wordWrap: 'break-word',
            wordBreak: 'break-all',
            whiteSpace: 'normal',
            minHeight: '50px',
            width: '160px'
          }
        }
      }
      item.customHeaderCell = () => {
        return {
          style: {
            whiteSpace: 'pre-wrap'
          }
        }
      }
    }
  })

  filterColumn.value = arr2
  emit('setChange', filterColumn.value)
}

// 初始化表头展示的字段
const initColumns = () => {
  const data = {
    userNo: username.value,
    confNo: confNo.value,
    confItem: confItem.value
  }

  getAction('/base/baseUser/userconflist', data).then((res) => {
    if (res.result.records.length == 0) {
      // 查不到默认展示传递过来的
      const allSettingColumns = []
      defColumns.value.forEach(item => {
        allSettingColumns.push(item.dataIndex)
      })
      settingColumns.value = [...allSettingColumns]
      filterColumn.value = [...defColumns.value]
      isfiltershow.value = true
    } else {
      const arr3 = []
      const colSettings = JSON.parse(res.result.records[0].confVal)

      colSettings.forEach(item => {
        if (item.key != 'rowIndex' && item.dataIndex != 'action') {
          arr3.push(item.dataIndex)
        }
      })

      settingColumns.value = [...arr3]
      isfiltershow.value = true

      colSettings.forEach(item => {
        if (item.key != 'rowIndex') {
          item.customCell = () => {
            return {
              style: {
                wordWrap: 'break-word',
                wordBreak: 'break-all',
                whiteSpace: 'normal',
                minHeight: '50px',
                width: '160px'
              }
            }
          }
          item.customHeaderCell = () => {
            return {
              style: {
                whiteSpace: 'pre-wrap'
              }
            }
          }
        }
      })

      filterColumn.value = colSettings
    }

    emit('setChange', filterColumn.value)
  }).catch(() => {
    // 查不到默认展示传递过来的
    const allSettingColumns = []
    defColumns.value.forEach(item => {
      allSettingColumns.push(item.dataIndex)
    })
    settingColumns.value = [...allSettingColumns]
    filterColumn.value = [...defColumns.value]
    isfiltershow.value = true
  })
}
</script>

<style lang="scss">
.table-draggable-handle {
  height: 100% !important;
  left: auto !important;
  right: -5px;
  cursor: col-resize;
  touch-action: none;
  border: none;
  position: absolute;
  transform: none !important;
  bottom: 0;
}
.resize-table-th {
  position: relative;
  overflow-wrap: break-word;
  cursor: move;
  user-select: none;
  transition: all 0.2s ease;
}
.resize-table-th:hover {
  background-color: #f0f2f5;
}
.resize-table-th:active {
  cursor: grabbing;
  background-color: #e6f7ff;
}
.table-column-drag-icon {
  display: inline-block;
  margin-right: 4px;
  opacity: 0;
  transition: opacity 0.2s ease;
  cursor: move;
  color: #108ee9;
}
.resize-table-th:hover .table-column-drag-icon {
  opacity: 1;
}

// 加载更多样式
.virtual-loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background-color: #fafafa;
  border-top: 1px solid #e8e8e8;
  color: rgba(0, 0, 0, 0.65);
  font-size: 14px;
  transition: all 0.3s ease;
}
</style>
