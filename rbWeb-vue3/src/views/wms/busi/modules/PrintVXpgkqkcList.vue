<template>
  <a-modal
    :maskClosable='false'
    :title="$t('打印')"
    :width='1200'
    :visible='visible'
    switchFullscreen
    @ok='handleOk'
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel='handleCancel'
    :cancelText="$t('关闭')"
  >
    <div class='print' ref='print' v-if='visible' id='printContent'>
      <h2>盘点库存清单</h2>
      <table class='table'>
        <tr class='tableHeader'>
          <td width='60px'>序号</td>
          <td>{{ $t('卷烟编码') }}</td>
          <td>{{ $t('卷烟名称') }}</td>
          <td>{{ $t('烟仓库存(条)') }}</td>
          <td>{{ $t('小品规库存(条)') }}</td>
          <td>{{ $t('小品规库存(件)') }}</td>
          <td>{{ $t('小品规库存(万支)') }}</td>
          <td>{{ $t('库区') }}</td>
        </tr>
        <tr v-for='(item,v) in infoDatas' :key='v'>
          <td width='60px'>{{ v + 1 }}</td>
          <td>{{ item.productcode }}</td>
          <td>{{ item.productname }}</td>
          <td>{{ item.ycqty }}</td>
          <td>{{ item.xpgtqty }}</td>
          <td>{{ item.xpgjqty }}</td>
          <td>{{ item.xpgwzqty }}</td>
          <td>{{ item.kuqu }}</td>
        </tr>
      </table>
      <p><span>盘点人：                               </span></p>
      <p><span>日期：{{ date }}</span></p>
      <h2>烟仓总条数：{{ totalYcqtyTsizeNum }}</h2>
<!--      <h2>烟仓总万支：{{ totalYcqtyWsizeNum }}</h2>-->
      <h2>小品规总条数：{{ totalXpgtqtyTsizeNum }}&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;小品规总件数：{{ totalXpgtqtyJsizeNum }}&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;小品规总万支数：{{ totalXpgtqtyWsizeNum }}</h2>
<!--      <h2>小品规总万支：{{ totalXpgtqtyWsizeNum }}</h2>-->
    </div>
    <template v-slot:footer>
      <a-button type='primary' v-print="'#printContent'">{{ $t('打印') }}</a-button>
    </template>
  </a-modal>
</template>

<script>
import moment from 'moment'
import Decimal from 'decimal.js'

export default {
  name: 'PrintHlBusiStockGoodsGroupList',
  data() {
    return {
      title: '',
      visible: false,
      disableSubmit: false,
      mainData: {},
      infoDatas: [],
      date: '',
      totalYcqtyTsizeNum: 0,
      totalYcqtyWsizeNum: 0,
      totalXpgtqtyTsizeNum: 0,
      totalXpgtqtyJsizeNum: 0,
      totalXpgtqtyWsizeNum: 0
    }
  },
  methods: {
    show(printInfo) {
      this.visible = true
      this.date = moment().format('YYYY-MM-DD HH:mm:ss')
      console.log('打印页面 ： ' + printInfo, '----')
      this.infoDatas = printInfo
      const totalStock1 = this.infoDatas.reduce((total, stock) => {
        return new Decimal(total).add(stock.ycqty == null || stock.ycqty == '' ? 0 : stock.ycqty)
      }, 0)
      this.totalYcqtyTsizeNum = totalStock1.toFixed(3)

      // const totalStock2 = this.infoDatas.reduce((total, stock) => {
      //   return new Decimal(total).add(stock.ycqty == null || stock.ycqty == '' ? 0 : stock.ycqty)
      // }, 0)
      // this.totalYcqtyWsizeNum = totalStock2.toFixed(3)

      const totalStock3 = this.infoDatas.reduce((total, stock) => {
        return new Decimal(total).add(stock.xpgtqty == null || stock.xpgtqty == '' ? 0 : stock.xpgtqty)
      }, 0)
      this.totalXpgtqtyTsizeNum = totalStock3.toFixed(3)

      const totalStock4 = this.infoDatas.reduce((total, stock) => {
        return new Decimal(total).add(stock.xpgwzqty == null || stock.xpgwzqty == '' ? 0 : stock.xpgwzqty)
      }, 0)
      this.totalXpgtqtyWsizeNum = totalStock4.toFixed(3)

      const totalStock5 = this.infoDatas.reduce((total, stock) => {
        return new Decimal(total).add(stock.xpgjqty == null || stock.xpgjqty == '' ? 0 : stock.xpgjqty)
      }, 0)
      this.totalXpgtqtyJsizeNum = totalStock5.toFixed(3)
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
<style lang='less' scoped>
.headerContent {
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

.print {
  h2 {
    text-align: center;
  }
}

.paperBottom {
  display: flex;
  justify-content: space-between;
  width: 67%;
}

.width70 {
  width: 63%;
  margin-left: 74px;
}
</style>
