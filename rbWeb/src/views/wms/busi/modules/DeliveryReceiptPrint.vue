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
  <div class="print" ref="print" v-if="visible" id="printContent">
      <!-- 单号信息和二维码 -->
      <div style="display: flex; flex-flow: row-reverse; margin-bottom: 20px; text-align: center">
        <div style="width: 20%; text-align: right; color: red"> </div>
        <div style="width: 60%; font-size: 20px; font-weight: 500;">{{$t('配送交接单')}} </div>
      </div>
      <div style="display: flex; justify-content: space-between">
        <!-- 单号相关信息 -->
        <div class="print-sheet" style="width: 85%">

        </div>
        <!-- 二维码 -->
      </div>
      <!-- 表格 -->
      <a-table  size="middle" bordered :columns="columns" rowKey="stackNo" :dataSource="dataSource" :pagination="false" class="j-table-force-nowrap">

      </a-table>
    </div>
    <template #footer>
      <a-button key="back" @click="handleCancel">{{ $t('关闭') }}</a-button>
      <a-button key="submit" type="primary" v-print="'#printContent'">{{ $t('打印') }}</a-button>
    </template>
  </j-modal>
</template>

<script>
export default {
  name: 'DeliveryReceiptPrint',
  components: {},
  data() {
    return {
      title: '打印',
      width: 1000,
      visible: false,
      columns:[{
          title: '序号',
          dataIndex: '',
          key:'rowIndex',
          width:100,
          align:"center",
          customRender:function (t,r,index) {
            return parseInt(index)+1;
          }
        },
        {
          title: this.$t('日期'),
          align: 'center',
          dataIndex: 'updateTime'
        },
        {
          title: this.$t('产品链路'),
          align: 'center',
          dataIndex: 'productLink'
        },
        {
          title: this.$t('袋号'),
          align: 'center',
          dataIndex: 'stackNo'
        },
        {
          title: this.$t('仓储单号'),
          align: 'center',
          dataIndex: 'warehouseCode'
        },
        {
          title: this.$t('交易单号'),
          align: 'center',
          dataIndex: 'omsOrderid'
        },
        {
          title: this.$t('配送单号'),
          align: 'center',
          dataIndex: 'expressNo'
        }],
      dataSource: [],
    }
  },
  methods: {
    open(e) {
      this.visible = true
      this.dataSource = e
    },
    handleOk() {},
    handleCancel() {
      this.visible = false
    },
  },
}
</script>

<style lang="less" scoped>
.table-list{
  width: 280px;
  position: relative;
  div{
    margin-top: 10px;
  }

}
.right-info{
  position: absolute;
  left: 170px;
  top: -14px;
}
.qrcodes {
  width: 104px;
  height: 80px;
  // margin-bottom: 14px;
  // display: inline-block;
}
.print-sheet {
  width: 85%;
  // justify-content: space-between;
  > div {
    font-size: 16px;
    margin-bottom: 10px;
  }
}
::v-deep {
  .ant-modal-body {
    position: relative;
    padding-bottom: 60px;
  }
}
</style>