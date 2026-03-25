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
      
      <table class="data-table">
        <thead>
          <tr>
            <th>序号</th>
            <th>{{ $t('卷烟编码') }}</th>
            <th>{{ $t('卷烟名称') }}</th>
            <th>{{ $t('库存类型') }}</th>
            <th>{{ $t('库存数量(条)') }}</th>
            <th>{{ $t('库存数量(件)') }}</th>
            <th>{{ $t('库存数量(万支)') }}</th>
            <th>{{ $t('库位编码') }}</th>
            <th>{{ $t('库区类型') }}</th>
            <th>{{ $t('库位排') }}</th>
            <th>{{ $t('库位列') }}</th>
            <th>{{ $t('库位层') }}</th>
            <th>{{ $t('库位深') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, v) in infoDatas" :key="v">
            <td>{{ v + 1 }}</td>
            <td>{{ item.goodsNo }}</td>
            <td>{{ item.goodsName }}</td>
            <td>{{ item.storageType }}</td>
            <td>{{ item.stockNum }}</td>
            <td>{{ item.jstocknum }}</td>
            <td>{{ item.wstocknum }}</td>
            <td>{{ item.storageCode }}</td>
            <td>{{ item.storTypeName }}</td>
            <td>{{ item.axisX }}</td>
            <td>{{ item.axisY }}</td>
            <td>{{ item.axisZ }}</td>
            <td>{{ item.axisZ0 }}</td>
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
          <h2>总条数：{{ totalTsizeNum }}</h2>
          <h2>总万支：{{ totalWsizeNum }}</h2>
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
  name: 'PrintBusiStockHLKWList',
  data() {
    return {
      title: '',
      visible: false,
      disableSubmit: false,
      mainData: {},
      infoDatas: [],
      totalWsizeNum: 0,
      totalTsizeNum: 0,
      date: ''
    }
  },
  methods: {
    show(printInfo) {
      this.visible = true
      this.date = moment().format('YYYY-MM-DD HH:mm:ss')
      console.log('打印页面 ： ' + printInfo, '----')
      this.infoDatas = printInfo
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
<style lang="less">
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
