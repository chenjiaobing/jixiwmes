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
      <h2>成品入库清单</h2>
      <div class="headerContent">
        <table class="header-table">
          <tr>
            <td class="fixed-content">单号：</td>
            <td class="variable-content">{{ dataArray[0].linkNo }}</td>
            <td class="fixed-content">生成订单号：</td>
            <td class="variable-content"></td>
          </tr>
          <tr>
            <td class="fixed-content">生产部门：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">收货仓库：</td>
            <td class="variable-content"></td>
          </tr>
          <tr>
            <td class="fixed-content">入库时间：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">库存地点：</td>
            <td class="variable-content"></td>
          </tr>
        </table>
        <div class="qr-code">
          <vue-qr
            :text="dataArray[0].linkNo"
            style="height: 90px; width: 90px"
            :margin="0"
            ondragstart="return false;"
          ></vue-qr>
        </div>
      </div>
      
      <table class="data-table">
        <thead>
          <tr>
            <th>序号</th>
            <th>物料号</th>
            <th>物料描述</th>
            <th>规格型号</th>
            <th>批次号</th>
            <th>生产批次号</th>
            <th>单位</th>
            <th>箱号</th>
            <th>送货数量</th>
            <th>备注</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item,v) in dataArray" :key="v">
            <td>{{ v + 1 }}</td>
            <td>{{ item.goodsNo }}</td>
            <td>{{ item.goodsName }}</td>
            <td></td>
            <td>{{ item.charg }}</td>
            <td>{{ item.procharg }}</td>
            <td>{{ item.unit }}</td>
            <td></td>
            <td></td>
            <td>{{ item.remark }}</td>
          </tr>
        </tbody>
      </table>
      
      <div class="total-section">
        <h2>总计：</h2>
      </div>
      
      <div class="footer-content">
        <table class="footer-table">
          <tr>
            <td class="fixed-content">产线审核：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">仓库签收：</td>
            <td class="variable-content"></td>
          </tr>
          <tr>
            <td class="fixed-content">日期：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">日期：</td>
            <td class="variable-content"></td>
          </tr>
        </table>
        
        <div class="notes">
          <div>注：烦请两个工作日内核对数量并确认，回复，逾期视为默认! 谢谢!</div>
        </div>
        
        <div class="usage-scenario">
          <div class="scenario-title">使用场景:</div>
          <div class="scenario-description">用于产线生产完成后成品入库，单据连同成品送达至仓库。</div>
        </div>
      </div>
    </div>
    <template slot="footer">
      <a-button type="primary" v-print="'#printContent'">打印</a-button>
    </template>
  </a-modal>
</template>

<script>
// import BusiPandianCmpreForm from './BusiPandianCmpreForm'
export default {
  name: 'PrintXSCKD',
  data() {
    return {
      title: '',
      visible: false,
      disableSubmit: false,
      dataArray: []
    }
  },
  methods: {
    show(v) {
      this.visible = true
      console.log(v, '----')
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

.headerContent {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  
  .header-table {
    width: calc(100% - 100px);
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
  
  .qr-code {
    width: 90px;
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
  
  .notes {
    margin: 20px 0;
    font-size: 14px;
    line-height: 1.5;
  }
  
  .usage-scenario {
    margin-top: 20px;
    
    .scenario-title {
      font-size: 16px;
      font-weight: bold;
      margin-bottom: 10px;
    }
    
    .scenario-description {
      font-size: 14px;
      line-height: 1.5;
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
</style>
