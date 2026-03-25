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
            <th>{{ $t('库存数量') }}</th>
            <th>{{ $t('库位编码') }}</th>
            <th>{{ $t('库区类型') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, v) in infoDatas" :key="v">
            <td>{{ v + 1 }}</td>
            <td>{{ item.goodsNo }}</td>
            <td>{{ item.goodsName }}</td>
            <td>{{ item.storageType_dictText }}</td>
            <td>{{ item.stockNum }}</td>
            <td>{{ item.storageCode }}</td>
            <td>{{ item.storTypeName }}</td>
          </tr>
        </tbody>
      </table>
      
      <div class="total-section">
        <h2>总计：{{ totalNum }}</h2>
      </div>
    </div>
    <template slot="footer">
      <a-button type="primary" v-print="'#printContent'">打印</a-button>
    </template>
  </a-modal>
</template>

<script>
export default {
  name: 'PrintBusiStockList',
  data() {
    return {
      title: '',
      visible: false,
      disableSubmit: false,
      mainData: {},
      infoDatas: [],
      totalNum: 0
    }
  },
  methods: {
    show(printInfo) {
      this.visible = true
      console.log('打印页面 ： ' + printInfo, '----')
      this.infoDatas = printInfo
      this.totalNum = 0
      this.infoDatas.forEach((item) => {
        this.totalNum = this.totalNum + (item.stockNum || 0)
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

.total-section {
  margin: 20px 0;
  text-align: center;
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
