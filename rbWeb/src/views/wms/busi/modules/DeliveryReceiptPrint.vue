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
      <!-- 标题 -->
      <h2>{{ $t('配送交接单') }}</h2>
      
      <!-- 表格 -->
      <table class="data-table">
        <thead>
          <tr>
            <th>序号</th>
            <th>日期</th>
            <th>产品链路</th>
            <th>袋号</th>
            <th>仓储单号</th>
            <th>交易单号</th>
            <th>配送单号</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, index) in dataSource" :key="item.stackNo">
            <td>{{ index + 1 }}</td>
            <td>{{ item.updateTime }}</td>
            <td>{{ item.productLink }}</td>
            <td>{{ item.stackNo }}</td>
            <td>{{ item.warehouseCode }}</td>
            <td>{{ item.omsOrderid }}</td>
            <td>{{ item.expressNo }}</td>
          </tr>
        </tbody>
      </table>
      
      <!-- 底部信息 -->
      <div class="footer-content">
        <table class="footer-table">
          <tr>
            <td class="fixed-content">发货人：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">收货人：</td>
            <td class="variable-content"></td>
          </tr>
          <tr>
            <td class="fixed-content">日期：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">日期：</td>
            <td class="variable-content"></td>
          </tr>
        </table>
      </div>
    </div>
    <template #footer>
      <a-button key="back" @click="handleCancel">关闭</a-button>
      <a-button key="submit" type="primary" v-print="'#printContent'">打印</a-button>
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
      dataSource: []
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
    }
  }
}
</script>

<style lang="less">
.print {
  h2 {
    text-align: center;
    margin-bottom: 20px;
    font-size: 20px;
    font-weight: 500;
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

::v-deep {
  .ant-modal-body {
    position: relative;
    padding-bottom: 60px;
  }
}
</style>
