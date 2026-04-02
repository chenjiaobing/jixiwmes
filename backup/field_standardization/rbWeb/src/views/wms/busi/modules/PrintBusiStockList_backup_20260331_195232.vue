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
      <h2>库存清单</h2>
      <table class="table">
        <tr class="tableHeader">
          <td width="60px">序号</td>
          <td>{{ $t('卷烟编码') }}</td>
          <td>{{ $t('卷烟名称') }}</td>
          <td>{{ $t('库存类型') }}</td>
          <td>{{ $t('库存数量') }}</td>
          <td>{{ $t('库位编码') }}</td>
          <td>{{ $t('库区类型') }}</td>
        </tr>
        <tr v-for="(item,v) in infoDatas" :key="v">
          <td width="60px">{{v+1}}</td>
          <td>{{item.goodsNo}}</td>
          <td>{{item.goodsName}}</td>
          <td>{{item.storageType_dictText}}</td>
          <td>{{item.stockNum}}</td>
          <td>{{item.storageCode}}</td>
          <td>{{item.storTypeName}}</td>
        </tr>
      </table>
      <h2>总计：{{totalNum}}</h2>
     </div>
     <template slot="footer">
        <a-button type="primary" v-print="'#printContent'">{{ $t('打印') }}</a-button>
     </template>
  </a-modal>
</template>

<script>
export default {
  name: 'PrintBusiStockList',
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      title: '',
      visible: false,
      disableSubmit: false,
      mainData: {},
      infoDatas:[],
      totalNum: 0
    }
  },
  methods: {
    show(printInfo) {
      this.visible = true
      console.log("打印页面 ： "+printInfo,'----');
      this.infoDatas = printInfo;
      this.totalNum = 0;
      this.infoDatas.forEach((item) => {
        this.totalNum = this.totalNum + item.stockNum
      })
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
  width: 100%;
  border-collapse: collapse;
  td {
    border: 1px solid #000;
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