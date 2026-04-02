<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    :cancelText="$t('关闭')"
    @cancel="handleCancel"
  >
    <a-table
      size="middle"
      bordered
      :columns="columns"
      rowKey="stackNo"
      :dataSource="dataSource"
      :pagination="false"
      class="j-table-force-nowrap"
      :rowSelection="{selectedRowKeys, onChange: onSelectChange,type:'radio'}"
    >
    </a-table>
    <template #footer>
      <a-button key="back" @click="handleCancel">{{ $t('关闭') }}</a-button>
      <a-button key="submit" type="primary" @click="handleOk">{{ $t('确认') }}</a-button>
    </template>
  </j-modal>
</template>

<script>
export default {
  name: 'DeliveryReceiptPrint',
  components: {},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      title: '选择扫描的物料',
      width: 1000,
      visible: false,
      columns: [
        {
          title: '序号',
          dataIndex: '',
          key: 'rowIndex',
          width: 100,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          },
        },
       {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName'
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'goodsNo'
        },
        {
          title: this.$t('物料件号外部'),
          align: 'center',
          dataIndex: 'goodsNoOut'
        },
        {
          title: this.$t('物料层次'),
          align: 'center',
          dataIndex: 'goodsFold'
        },
        {
          title: this.$t('基本单位'),
          align: 'center',
          dataIndex: 'basicUnit'
        },
        {
          title: this.$t('有效期（天）'),
          align: 'center',
          dataIndex: 'actDay'
        },
        {
          title: this.$t('物料分类'),
          align: 'center',
          dataIndex: 'goodsType'
        },
      ],
      dataSource: [],
      selectedRowKeys:[],
      selectionRows:[],
    }
  },
  methods: {
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys;
      this.selectionRows = selectionRows;
    },
    open(e) {
      this.visible = true
      this.dataSource = e
      this.selectedRowKeys = [];
      this.selectionRows = [];
    },
    handleOk() {
      this.$emit("goodsNumberCallBack",this.selectionRows[0].goodsNo)
      this.handleCancel()
    },
    handleCancel() {
      this.visible = false
    },
  },
}
</script>

<style lang="less" scoped>
</style>