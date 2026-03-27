﻿  <!-- <a-table<template></template>
    :components="components"
    bordered
    v-bind="{ ...$props, ...$attrs }"
    :scroll="{ x: true, y: 600 }"
    v-on="on"
    :dataSource="dataSource"
    :columns="filterColumn"
  >
    <a-icon slot="filterIcon" type="setting" style="font-size: 16px; color: #108ee9" />
    <a-card slot="filterDropdown" style="width: 400px">
      <a-row>
        <a-checkbox-group @change="onColSettingsChange" :defaultValue="settingColumns">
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

    <template v-for="(index, name) in $slots" v-slot:[name]>
      <slot :name="name" />
    </template>
      <template v-for="(slot, name) in $scopedSlots" :slot="name" slot-scope="text,record,index">
        <slot :name="name" v-bind="{text,record,index}"/> 
      </template>
  </a-table> -->


<script>
import draggable from 'vuedraggable'
import { USER_NAME } from '@/store/mutation-types'
import { getAction, putAction } from '@/api/manage'

// 使用 localStorage 替代 Vue.ls
const ls = {
  get: (key) => {
    const item = localStorage.getItem(key)
    if (!item) return null
    try {
      const data = JSON.parse(item)
      if (data.expire && data.expire < Date.now()) {
        localStorage.removeItem(key)
        return null
      }
      return data.value
    } catch (e) {
      return item
    }
  }
}

export default {
  components: {
    draggable,
  },
  name: 'Etable',
  data() {
    return {
      components: { header: { cell: this.changeTitle } },
      settingColumns: [],
      filterColumn: [],
      defColumns: this.columns,
      isdrag: false,
      username: ls.get(USER_NAME),
      confNo: 'CDLB',
      confItem: this.$route.name + ':colsettings' + this.headingCode,
      isfiltershow: false,
      key: this.$route.name,
      on: {},
      slots: [],
      scopedSlots: [],
    }
  },
  props: {
    columns: Array,
    dataSource: Array,
    headingCode: String, // 需要给每个table都添加一个标识，这样读取表头才不会读错
  },
  created() {
    this.on = {
      ...this.$listeners,
    }
    let arr = []
    Object.keys(this.$slots).map((slot) => {
      arr.push([slot, this.$slots[slot]])
    })
    this.slots = arr
    this.initColumns()
    this.renderColumns(this.columns)
  },
  mounted() {
    // this.$children[0].$scopedSlots = {...this.$children[0].$scopedSlots,...this.$scopedSlots}
    // this.$nextTick(()=>{
    //   this.$set(this.$children[0],'$scopedSlots',{...this.$children[0].$scopedSlots,...this.$scopedSlots})
    // })
  },
  render(h) {
    const on = {
      ...this.$listeners,
    }
    const props = {
      ...this.$attrs,
      ...this.$props,
      ...{
        dataSource: this.dataSource,
        columns: this.filterColumn,
      },
    }
    if (props.rowSelection && !props.rowSelection.columnWidth) {
      props.rowSelection.columnWidth = 50
    }
    if(this.isfiltershow) {
      return h('div', {
        class: 'w-table'
      }, [
        h('a-table', {
          components: this.components,
          bordered: true,
          props: props,
          scroll: { x: true, y: 600 },
          scopedSlots: this.$scopedSlots,
          on: on
        }, [
          h('a-icon', {
            slot: 'filterIcon',
            type: 'setting',
            style: 'font-size:16px;color:#108ee9'
          }),
          h('a-card', {
            slot: 'filterDropdown',
            style: 'width:400px'
          }, [
            h('a-row', {
              key: this.key
            }, [
              h('a-checkbox-group', {
                onChange: this.onColSettingsChange,
                defaultValue: this.settingColumns
              }, [
                h('draggable', {
                  group: 'people',
                  onEnd: this.onDraggableend
                }, this.defColumns.map((item, index) => {
                  if (item.key != 'rowIndex' && item.dataIndex != 'action') {
                    return h('a-col', {
                      key: item.dataIndex,
                      span: 12
                    }, [
                      h('a-checkbox', {
                        value: item.dataIndex
                      }, item.title)
                    ])
                  }
                }))
              ])
            ])
          ]),
          Object.keys(this.$slots).map((slot) => {
            return h('template', {
              slot: slot
            }, this.$slots[slot])
          })
        ])
      ])
    }else{
      return h('div', {
        class: 'w-table'
      })
    }
  },
  watch: {
    dataSource: {
      handler(newVal, oldVal) {
        this.Totalize(this.columns, newVal)
        this.renderColumns(this.columns)
      },
      deep: true, // 加这个属性，深度监听
    },
  },
  methods: {
    changeTitle(h, props, children) {
      let draggingState = {}
      this.filterColumn.forEach((col) => {
        draggingState[col.key] = col.width
      })
      const { key, ...restProps } = props
      let thDom = null
      const col = this.filterColumn.find((col) => {
        const k = col.dataIndex || col.key
        return k === key
      })
      if (!col || !col.width || col.key == 'rowIndex') {
        return h('th', restProps, children)
      }
      const onDrag = (x) => {
        draggingState[key] = 0
        col.width = Math.max(x, 1)
        if (col.width < 160) {
          col.width = 160
        }
        this.$forceUpdate()
      }
      const onDragstop = () => {
        this.isdrag = true
        draggingState[key] = thDom.getBoundingClientRect().width
        this.filterColumn.map((item, index) => {
          if (item.dataIndex == col.dataIndex) {
            this.filterColumn.splice(index, 1, col)
          }
        })
        let data = {
          userNo: this.username,
          confNo: this.confNo,
          confItem: this.confItem,
          confVal: JSON.stringify(this.filterColumn),
        }
        putAction('/base/baseUser/userconfedit', data).then((res) => {})
      }
      let click = () => {
        if (!this.isdrag) {
          console.log()
          arguments[1].on && arguments[1].on.click()
        } else {
          this.isdrag = false
        }
      }
      restProps.on = { click }
      restProps.width = col.width
      restProps.class = 'resize-table-th'
      restProps.ref = key
      restProps['v-ant-ref'] = (r) => (thDom = r)
      return h('th', restProps, [
        children,
        h('vue-draggable-resizable', {
          key: col.key,
          class: 'table-draggable-handle',
          w: 10,
          x: draggingState[key] || col.width,
          z: 1,
          axis: 'x',
          draggable: true,
          resizable: false,
          onDragging: onDrag,
          onDragstop: onDragstop
        })
      ])
    },
    onDraggableend(e) {
      let arr = []
      let arr2 = []
      this.filterColumn.map((v) => {
        if (v.key == 'rowIndex' || v.dataIndex == 'action') {
          arr2.push(v)
        } else {
          arr.push(v)
        }
      })
      const currRow = arr.splice(e.oldIndex - 1, 1)[0]
      let arr3 = JSON.parse(JSON.stringify(arr))
      arr3.splice(e.newIndex - 1, 0, currRow)
      let arr4 = [...arr2, ...arr3]
      arr4.map((item) => {
        if (item.key != 'rowIndex') {
          item.customCell = () => {
            return {
              style: {
                wordWrap: 'break-word',
                wordBreak: 'break-all',
                whiteSpace: 'normal',
                minHeight: '50px',
                width: '160px',
              },
            }
          }
          item.customHeaderCell = () => {
            return {
              style: {
                whiteSpace: 'pre-wrap',
              },
            }
          }
        }
      })
      this.filterColumn = arr4
      let data = {
        userNo: this.username,
        confNo: this.confNo,
        confItem: this.confItem,
        confVal: JSON.stringify(this.filterColumn),
      }
      putAction('/base/baseUser/userconfedit', data).then((res) => {})
    },
    renderColumns(columns) {
      columns.map((item, index) => {
        if (!item.width) {
          item.width = 160
        }
        // 在哪里做列显示隐藏
        if (item.dataIndex == 'action') {
          item.scopedSlots.filterDropdown = 'filterDropdown'
          // item.onFilterDropdownVisibleChange = (visible) => {
          //   this.isfiltershow = visible
          //   this.$forceUpdate()
          // }
          item.scopedSlots.filterIcon = 'filterIcon'
        } else {
          if (item.key != 'rowIndex') {
            item.sorter = true
          }
        }
        if (item.key != 'rowIndex') {
          item.customCell = () => {
            return {
              style: {
                wordWrap: 'break-word',
                wordBreak: 'break-all',
                whiteSpace: 'normal',
                minHeight: '50px',
                width: '160px',
              },
            }
          }
          item.customHeaderCell = () => {
            return {
              style: {
                whiteSpace: 'pre-wrap',
              },
            }
          }
        }
      })
      console.log(columns)
      this.columns = columns
    },
    Totalize(columns, dataSource) {
      columns.map((item, index) => {
        // 通过isTotalize字段判断是否计算总数
        let total = 0
        if (item.isTotalize === true) {
          let dataIndex = item.dataIndex
          dataSource.map((item, index) => {
            if (item[dataIndex]) {
              total += Number(item[dataIndex])
            }
          })
          if (item.title.indexOf('(') != -1) {
            item.title = item.title.substring(0, item.title.indexOf('(') + 1)
            item.title = item.title + total + ')'
          } else {
            item.title = item.title + `(${total})`
          }
        }
      })
      this.columns = columns
    },
    // 表头展示隐藏变化时触发
    onColSettingsChange(checkedValues) {
      let arr = []
      this.defColumns.map((item) => {
        if (item.key != 'rowIndex' && item.dataIndex != 'action') {
          checkedValues.map((v) => {
            if (item.key == v || v == item.dataIndex) {
              arr.push(item.dataIndex)
            }
          })
        }
      })
      let arr2 = []
      this.columns.map((v) => {
        if (v.key == 'rowIndex' || v.dataIndex == 'action') {
          arr2.push(v)
        }
        arr.map((item) => {
          if (item == v.key || v.dataIndex == item) {
            arr2.push(v)
          }
        })
      })
      this.settingColumns = arr
      this.filterColumn.map((item) => {
        arr2.map((v) => {
          if (v.dataIndex == item.dataIndex) {
            v.width = item.width
          }
        })
      })
      let data = {
        userNo: this.username,
        confNo: this.confNo,
        confItem: this.confItem,
        confVal: JSON.stringify(arr2),
      }
      putAction('/base/baseUser/userconfedit', data).then((res) => {})
      this.$emit('update:defaultValue', this.settingColumns)
      arr2.map((item) => {
        if (item.key != 'rowIndex') {
          item.customCell = () => {
            return {
              style: {
                wordWrap: 'break-word',
                wordBreak: 'break-all',
                whiteSpace: 'normal',
                minHeight: '50px',
                width: '160px',
              },
            }
          }
          item.customHeaderCell = () => {
            return {
              style: {
                whiteSpace: 'pre-wrap',
              },
            }
          }
        }
      })
      this.filterColumn = arr2
      this.$emit('setChange', this.filterColumn)
    },
    // 初始化表头展示的字段
    initColumns() {
      let data = {
        userNo: this.username,
        confNo: this.confNo,
        confItem: this.confItem,
      }
      // let allSettingColumns = []
      // this.defColumns.forEach(function (item, i, array) {
      //   allSettingColumns.push(item.dataIndex)
      // })
      // this.settingColumns = JSON.parse(JSON.stringify(allSettingColumns))
      // this.filterColumn = this.defColumns
      getAction('/base/baseUser/userconflist', data).then((res) => {
        if (res.result.records.length == 0) {
          // 查不到默认展示传递过来的
          let allSettingColumns = []
          this.defColumns.forEach(function (item, i, array) {
            allSettingColumns.push(item.dataIndex)
          })
          this.settingColumns = JSON.parse(JSON.stringify(allSettingColumns))
          this.filterColumn = this.defColumns
          this.isfiltershow = true
        } else {
          let arr3 = []
          let colSettings = JSON.parse(res.result.records[0].confVal)
          colSettings.map((item) => {
            if (item.key != 'rowIndex' && item.dataIndex != 'action') {
              arr3.push(item.dataIndex)
            }
          })
          this.settingColumns = JSON.parse(JSON.stringify(arr3))
          this.isfiltershow = true
          colSettings.map((item) => {
            if (item.key != 'rowIndex') {
              item.customCell = () => {
                return {
                  style: {
                    wordWrap: 'break-word',
                    wordBreak: 'break-all',
                    whiteSpace: 'normal',
                    minHeight: '50px',
                    width: '160px',
                  },
                }
              }
              item.customHeaderCell = () => {
                return {
                  style: {
                    whiteSpace: 'pre-wrap',
                  },
                }
              }
            }
          })
          this.filterColumn = colSettings
        }
        this.$emit('setChange', this.filterColumn)
      }).catch(()=>{
          // 查不到默认展示传递过来的
          let allSettingColumns = []
          this.defColumns.forEach(function (item, i, array) {
            allSettingColumns.push(item.dataIndex)
          })
          this.settingColumns = JSON.parse(JSON.stringify(allSettingColumns))
          this.filterColumn = this.defColumns
          this.isfiltershow = true
      })
    },
  },
}
</script>
<style lang="scss">
.table-draggable-handle {
  /* width: 10px !important; */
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
}
</style>

