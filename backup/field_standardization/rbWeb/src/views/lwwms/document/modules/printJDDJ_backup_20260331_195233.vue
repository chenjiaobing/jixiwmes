<template>
  <a-modal
    :maskClosable="false"
    :title="$t('打印')"
    :width="1200"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
    <div class="print" ref="print" v-if="visible" id="printContent">
      <h2>冻结解冻单</h2>
      <div class="headerContent">
        <div>
          <div>单号：{{dataArray[0].ordercode}}</div>
          <div>订单状态：{{dataArray[0].statusorder}}</div>
          <div>类型：{{dataArray[0].type}}</div>
          <div>工厂：{{dataArray[0].werks}}</div>
        </div>
        <div>
          <div>原因：{{dataArray[0].reason}}</div>
          <div>库存地点：{{dataArray[0].lgort}}</div>
          <div>审批时间：{{dataArray[0].bedat}}</div>
        </div>
        <div>
          <vue-qr
            :text="dataArray[0].ordercode"
            style="height: 90px; width: 90px"
            :margin="0"
            ondragstart="return false;"
          ></vue-qr>
        </div>
      </div>

    </div>
    <template slot="footer">
      <a-button type="primary" v-print="'#printContent'">{{ $t('打印') }}</a-button>
    </template>
  </a-modal>
</template>

<script>
// import BusiPandianCmpreForm from './BusiPandianCmpreForm'
export default {
  name: 'printJDDJ',
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      title: '',
      visible: false,
      disableSubmit: false,
      dataArray:[]
    }
  },
  methods: {
    show(v) {
      this.visible = true
      console.log(v,'----');
      this.dataArray = v
      // this.$nextTick(() => {
      //   this.$refs.realForm.edit(record)
      // })
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
    handleOk() {
      this.$refs.realForm.submitForm()
    },
    submitCallback() {
      this.$emit('ok')
      this.visible = false
    },
    handleCancel() {
      this.close()
    }
  }
}
</script>
<style lang="less" scoped>
.headerContent{
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}
.table {
  // border: 1px solid #000;
  width: 100%;
  border-collapse: collapse;
  // .tableHeader{
  //   td{
  //     text-align: center;
  //   }
  // }
  td {
    border: 1px solid #000;
    // padding: 10px;
    // width: 4%;
    text-align: center;
    font-size: 14px;
    font-weight: 400;
    height: 40px;
  }
}
.print{
  h2{
    text-align: center;
  }
}
.paperBottom{
  display: flex;
  justify-content: space-between;
  width: 67%;
}
.width70{
  width: 63%;
  margin-left: 74px;
}
</style>