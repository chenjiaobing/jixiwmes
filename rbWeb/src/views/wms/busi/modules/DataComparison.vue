<template>
  <j-modal
    :maskClosable="false"
    :width="1380"
    :visible="visible"
    switchFullscreen
    @ok="close"
    dialogClass="isFixHeight"
    :disabled="true"
    :okButtonProps="{ class: { 'jee-hidden': disableSubmit } }"
    @cancel="close"
  >
    <a-card :bordered="false" :title="$t(item.tablename)" v-for="(item, index) in dataItem" :key="refKeys[index]">
      <a-table
        ref="table2"
        size="middle"
        :scroll="{ x: true }"
        bordered
        rowKey="dataVersion"
        :columns="item.columns"
        :dataSource="item.list"
        :pagination="false"
        class="table2"
      />
    </a-card>
  </j-modal>
</template>

<script>
import { getAction } from '@/api/manage'
export default {
  name: 'DataComparison',
  components: {},
  data() {
    return {
      refKeys: [],
      activeKey: '',
      dataItem: [],
      columns: [
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'left',
          width: 147,
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('收货计划单号'),
          align: 'center',
          dataIndex: 'imNo'
        },
        {
          title: this.$t('订单类型'),
          align: 'center',
          dataIndex: 'orderType_dictText'
        }
      ],
      baocai: [],
      title: this.$t('数据对比'),
      visible: false,
      disableSubmit: false,
      status: 0,
      loading: false
    }
  },
  methods: {
    open(e) {
      this.order = e.id
      this.visible = true
      this.getList()
    },
    getList() {
      getAction('/sys/dataLog/listlogByid', { id: this.order }).then((res) => {
        const objMap = res.result
        for (const key in objMap) {
          if (Object.hasOwnProperty.call(objMap, key)) {
            if (key == 'objectmain') {
              this.activeKey = key
              this.refKeys.unshift(key)
              const objdata = this.dataProcessing(objMap[key])
              this.dataItem.unshift(objdata)
            } else {
              this.refKeys.push(key)
              const objdata = this.dataProcessing(objMap[key])
              this.dataItem.push(objdata)
            }
          }
        }
        console.log(this.dataItem)
      })
    },
    dataProcessing(obj) {
      const list = JSON.parse(JSON.stringify(obj.list))
      // json转成对象
      const arr = []
      list.map((item, index) => {
        const dataContent = JSON.parse(item.dataContent)
        const obj = {}
        if (dataContent.length > 0) {
          // arr.push(Object.assign(item, dataContent[0]))
        } else {
          arr.push(Object.assign(item, dataContent))
        }
      })
      console.log(arr)
      // 处理表头数据为table可用数据
      obj.columns = []
      for (const key in obj.titlemap) {
        if (Object.hasOwnProperty.call(obj.titlemap, key)) {
          if (key == 'dataVersion') {
            obj.columns.unshift({
              align: 'center',
              width: 150,
              title: this.$t(obj.titlemap[key]),
              dataIndex: key
            })
          } else {
            obj.columns.push({
              align: 'center',
              width: 150,
              title: this.$t(obj.titlemap[key]),
              dataIndex: key
            })
          }
        }
      }
      obj.list = arr
      return obj
    },
    close() {
      this.visible = false
      this.dataItem = []
    }
  }
}
</script>

<style scoped>
</style>
