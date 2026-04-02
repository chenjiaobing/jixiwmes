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
          <td>{{ $t('库存数量(条)') }}</td>
          <td>{{ $t('库存数量(件)') }}</td>
          <td>{{ $t('库存数量(万支)') }}</td>
          <td>{{ $t('库位编码') }}</td>
          <td>{{ $t('库区类型') }}</td>
          <td>{{ $t('库位排') }}</td>
          <td>{{ $t('库位列') }}</td>
          <td>{{ $t('库位层') }}</td>
          <td>{{ $t('库位深') }}</td>
        </tr>
        <tr v-for="(item,v) in infoDatas" :key="v">
          <td width="60px">{{v+1}}</td>
          <td>{{item.goodsNo}}</td>
          <td>{{item.goodsName}}</td>
          <td>{{item.storageType}}</td>
          <td>{{item.stockNum}}</td>
          <td>{{item.jstocknum}}</td>
          <td>{{item.wstocknum}}</td>
          <td>{{item.storageCode}}</td>
          <td>{{item.storTypeName}}</td>
          <td>{{item.axisX}}</td>
          <td>{{item.axisY}}</td>
          <td>{{item.axisZ}}</td>
          <td>{{item.axisZ0}}</td>
        </tr>
      </table>
       <p><span>盘点人：                               </span></p>
       <p><span>日期：{{ date }}</span></p>
      <h2>总条数：{{totalTsizeNum}}</h2>
      <h2>总万支：{{totalWsizeNum}}</h2>
     </div>
     <template slot="footer">
        <a-button type="primary" v-print="'#printContent'">{{ $t('打印') }}</a-button>
     </template>
  </a-modal>
</template>

<script>
import moment from 'moment'
import Decimal from 'decimal.js'
export default {
  name: 'PrintBusiStockHLKWList',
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
      totalWsizeNum: 0,
      totalTsizeNum: 0,
      date:'',
    }
  },
  methods: {
    show(printInfo) {
      this.visible = true
      this.date = moment().format("YYYY-MM-DD HH:mm:ss");
      console.log("打印页面 ： "+printInfo,'----');
      this.infoDatas = printInfo;
      const totalStock = this.infoDatas.reduce((total, stock) => {
        return new Decimal(total).add(stock.stockNum == null || stock.stockNum == '' ? 0 : stock.stockNum)
      }, 0)
      this.totalTsizeNum = totalStock.toFixed(3)

      const totalWStock = this.infoDatas.reduce((total, stock) => {
        return new Decimal(total).add(stock.wstockNum == null || stock.wstocknum == '' ? 0 : stock.wstocknum)
      }, 0)
      this.totalWsizeNum = totalWStock.toFixed(3)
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