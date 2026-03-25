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
      <h2>盘点单</h2>
      <div class="headerContent">
        <table class="header-table">
          <tr>
            <td class="fixed-content">单号：</td>
            <td class="variable-content">{{ dataArray[0].taskNo }}</td>
          </tr>
        </table>
        <div class="qr-code">
          <vue-qr
            :text="dataArray[0].taskNo"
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
            <th>物料编码</th>
            <th>物料描述</th>
            <th>规格型号</th>
            <th>库位编码</th>
            <th>盘点类型</th>
            <th>状态</th>
            <th>批次号</th>
            <th>单位</th>
            <th>库存数量</th>
            <th>盘点数量</th>
            <th>抽盘数量</th>
            <th>差异数量</th>
            <th>备注</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item,v) in dataArray" :key="v">
            <td>{{ v+1 }}</td>
            <td>{{ item.goodsno }}</td>
            <td>{{ item.goodsname }}</td>
            <td>{{ item.specs }}</td>
            <td>{{ item.goodsbinno }}</td>
            <td>{{ item.pandianType }}</td>
            <td>{{ item.status }}</td>
            <td>{{ item.batch }}</td>
            <td>{{ item.unit }}</td>
            <td>{{ item.stocknum }}</td>
            <td>{{ item.completeNum }}</td>
            <td>{{ item.taskNum }}</td>
            <td>{{ item.diffNum }}</td>
            <td>{{ item.remark }}</td>
          </tr>
        </tbody>
      </table>
      
      <div class="footer-content">
        <table class="footer-table">
          <tr>
            <td class="fixed-content">盘点人员：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">抽检人员：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">监盘人员：</td>
            <td class="variable-content"></td>
          </tr>
          <tr>
            <td class="fixed-content">日期：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">日期：</td>
            <td class="variable-content"></td>
            <td class="fixed-content">日期：</td>
            <td class="variable-content"></td>
          </tr>
        </table>
        
        <div class="usage-scenario">
          <div class="scenario-title">使用场景:</div>
          <div class="scenario-description">用于现场人员执行盘点任务的时候进行填写</div>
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
      dataArray: [],
      totalNum: 0
    }
  },
  methods: {
    show(printInfo) {
      this.visible = true
      console.log(printInfo, '----')
      this.dataArray = printInfo
      this.totalNum = 0
      this.dataArray.forEach((item) => {
        this.totalNum = this.totalNum + (item.planNum || 0)
      })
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
  align-items: center;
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
      width: 50%;
      font-weight: bold;
    }
    
    .variable-content {
      width: 50%;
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
      width: 15%;
      font-weight: bold;
    }
    
    .variable-content {
      width: 20%;
    }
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
