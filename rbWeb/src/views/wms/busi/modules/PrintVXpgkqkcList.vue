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
      <h2>盘点库存清单</h2>
      
      <table class="data-table">
        <thead>
          <tr>
            <th>序号</th>
            <th>{{ $t('卷烟编码') }}</th>
            <th>{{ $t('卷烟名称') }}</th>
            <th>{{ $t('烟仓库存(条)') }}</th>
            <th>{{ $t('小品规库存(条)') }}</th>
            <th>{{ $t('小品规库存(件)') }}</th>
            <th>{{ $t('小品规库存(万支)') }}</th>
            <th>{{ $t('库区') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, v) in infoDatas" :key="v">
            <td>{{ v + 1 }}</td>
            <td>{{ item.productcode }}</td>
            <td>{{ item.productname }}</td>
            <td>{{ item.ycqty }}</td>
            <td>{{ item.xpgtqty }}</td>
            <td>{{ item.xpgjqty }}</td>
            <td>{{ item.xpgwzqty }}</td>
            <td>{{ item.kuqu }}</td>
          </tr>
        </tbody>
      </table>
      
      <div class="footer-content">
        <table class="footer-table">
          <tr>
            <td class="fixed-content">盘点人：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">日期：</td>
            <td class="variable-content">{{ date }}</td>
          </tr>
        </table>
        
        <div class="total-section">
          <h2>烟仓总条数：{{ totalYcqtyTsizeNum }}</h2>
          <h2>小品规总条数：{{ totalXpgtqtyTsizeNum }}</h2>
          <h2>小品规总件数：{{ totalXpgtqtyJsizeNum }}</h2>
          <h2>小品规总万支数：{{ totalXpgtqtyWsizeNum }}</h2>
        </div>
      </div>
    </div>
    <template slot="footer">
      <a-button type="primary" v-print="'#printContent'">打印</a-button>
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
.print {
  h2 {
    text-align: center;
    margin-bottom: 20px;
  }
  
  @media print {
    width: 100%;
    margin: 5mm;
    box-sizing: border-box;
  }
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 20px;
  
  thead {
    border-top: 1px dashed #333333;
  }
  
  th, td {
    border: 1px solid #333333;
    padding: 10px;
    text-align: center;
    font-size: 14px;
  }
  
  th {
    font-weight: bold;
    background-color: #f5f5f5;
  }
  
  tr {
    page-break-inside: avoid;
  }
}

.footer-content {
  margin-top: 20px;
  
  .footer-table {
    width: 100%;
    border-collapse: collapse;
    margin-bottom: 20px;
    
    tr {
      border-top: 1px dashed #333333;
    }
    
    td {
      border: 1px solid #333333;
      padding: 10px;
      text-align: left;
      font-size: 14px;
    }
    
    .fixed-content {
      width: 25%;
      font-weight: bold;
    }
    
    .variable-content {
      width: 25%;
    }
  }
  
  .total-section {
    text-align: center;
    margin: 20px 0;
  }
  
  .total-section h2 {
    margin: 10px 0;
  }
}

@media print {
  body {
    margin: 0;
    padding: 0;
  }
  
  .print {
    width: 100%;
    margin: 5mm;
    box-sizing: border-box;
  }
  
  .data-table {
    font-size: 12px;
  }
  
  th, td {
    padding: 8px;
  }
  
  @page {
    margin: 5mm;
    size: auto;
  }
}
</style>
