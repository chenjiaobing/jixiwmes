<template>
  <j-modal
    :maskClosable="false"
    title="打印"
    :width="1080"
    :visible="visible"
    :switchFullscreen="true"
    @ok="handleOk"
    :footer="null"
    @cancel="handleCancel"
  >
    <!-- <div class="priority">{{docStatus}}</div> -->
    <a-button type="primary" v-print="'#printContent1'" style="margin-bottom:15px">打印</a-button>
    <div class="print" ref="print" id="printContent1">

      <div v-for="(v,i) in dataList" :key="i" style="page-break-after:always" class="print-page">
        <div class="table-list">
          <div class="table-header">
            <div class="title" v-if="type == 'xh'">箱标</div>
            <div class="title" v-else>托盘标</div>
          </div>
          <table class="print-table">
            <tbody>
              <tr>
                <td class="label-cell">供应商代码:</td>
                <td class="value-cell">{{ v.suplyCode }}</td>
              </tr>
              <tr>
                <td class="label-cell">产品件号:</td>
                <td class="value-cell">{{ v.goodsNo }}</td>
              </tr>
              <tr>
                <td class="label-cell">供应商名称:</td>
                <td class="value-cell">{{ v.suplyName }}</td>
              </tr>
              <tr>
                <td class="label-cell">产品名称:</td>
                <td class="value-cell">{{ v.goodsName }}</td>
              </tr>
              <tr>
                <td class="label-cell">数量:</td>
                <td class="value-cell" v-if="type == 'xh'">{{ v.boxNum }}({{ v.unit }})</td>
                <td class="value-cell" v-else>{{ v.stackNum }}({{ v.unit }})</td>
              </tr>
            </tbody>
          </table>
          <div class="content-right">
            <div v-if="type == 'xh'">
              <img class="barcodes" :id="`barcode${i}`" v-if="ifShowBar"/>
              <div class="qrcodes" :ref="`codeItem${v.boxNo}`" v-else ></div>
            </div>
            <div v-else>
              <img class="barcodes" :id="`barcode${i}`" v-if="ifShowBar"/>
              <div class="qrcodes" :ref="`codeItem1${v.stackNo}`" v-else></div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <footer class="footer">
    </footer>
  </j-modal>
</template>
<script>
import QRCode from 'qrcodejs2'
import JsBarcode from 'jsbarcode'
import { log } from 'util'
import { ajaxGetDictItems } from '@/api/api'
import { getAction } from '@/api/manage'
export default {
  data() {
    return {
      title: '',
      docStatus: '', // 优先级
      visible: false,
      disableSubmit: false,
      listData: {},
      dataList: [],
      type: '',
      ifShowBar: false
    }
  },

  props: {
    printType: {
      type: String,
      default: ''
    },
    dataId: {
      type: String,
      default: ''
    }
  },
  created() {
    this.getPrintStatus()
  },
  methods: {
    getData() {
      if (this.type == 'xh') {
        if (this.ifShowBar) {
          this.barCode()
          return
        }
        this.bindQRCode() // 组装完数据后调用生成二维码的方法
      } else {
        if (this.ifShowBar) {
          this.barCode1()
          return
        }
        this.bindQRCode1() // 组装完数据后调用生成二维码的方法
      }
   },
   getPrintStatus() {
    ajaxGetDictItems('printCode', null).then((res) => {
        if (res.success) {
          const arr = res.result
          if (arr.length > 0) {
            this.ifShowBar = true
          } else {
            this.ifShowBar = false
          }
        }
      })
   },
    show(datas, type) {
      this.type = type
      this.visible = true
      this.dataList = datas// 设置需要的数据
      console.log(this.dataList, '接收到的数据')
      this.getData()
    },
    handleOk() {},
    handleCancel() {
      this.close()
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
    barCode() {
      this.dataList.map((item, index) => {
        this.$nextTick(() => {
          JsBarcode(`#barcode${index}`, item.boxNo, {
            width: '3px',
            height: 60,
            displayValue: false,
            fontSize: 28,
            padding: 0,
            fontOptions: 'bold',
            margin: 0
          })
        })
      })
    },
    barCode1() {
      this.dataList.map((item, index) => {
        this.$nextTick(() => {
          JsBarcode(`#barcode${index}`, item.stackNo, {
            width: '3px',
            height: 60,
            displayValue: false,
            fontSize: 28,
            padding: 0,
            fontOptions: 'bold',
            margin: 0
          })
        })
      })
    },
    bindQRCode: function () {
      this.$nextTick(() => {
        this.dataList.forEach((item, index) => {
          this.$refs[`codeItem${item.boxNo}`][0].innerHTML = ''
            const qrcode = new QRCode(this.$refs[`codeItem${item.boxNo}`][0], {
              text: item.boxNo, // 二维码内容
              width: 60,
              height: 60,
              render: 'table',
              colorDark: '#333333', // 二维码颜色
              colorLight: '#ffffff', // 二维码背景色
              correctLevel: QRCode.CorrectLevel.H
            })
          const childs = document.getElementsByClassName('qrcode-pic')[index].childNodes
          document.getElementsByClassName('qrcode-pic')[index].removeChild(childs[0])
        })
      }, 500)
    },
    bindQRCode1: function () {
      this.$nextTick(() => {
        this.dataList.forEach((item, index) => {
          this.$refs[`codeItem1${item.stackNo}`][0].innerHTML = ''
            const qrcode = new QRCode(this.$refs[`codeItem1${item.stackNo}`][0], {
              text: item.stackNo, // 二维码内容
              width: 60,
              height: 60,
              render: 'table',
              colorDark: '#333333', // 二维码颜色
              colorLight: '#ffffff', // 二维码背景色
              correctLevel: QRCode.CorrectLevel.H
            })
          const childs = document.getElementsByClassName('qrcode-pic1')[index].childNodes
          document.getElementsByClassName('qrcode-pic1')[index].removeChild(childs[0])
        })
      }, 500)
    },
    openPage(url) {
      window.open(url)
    }
  }
}
</script>
<style lang="less">
// 全局字体样式
@font-family: 'Microsoft YaHei', Arial, sans-serif;
@font-size-base: 14px;
@font-size-title: 18px;
@font-size-content: 14px;

// 全局样式
.print {
  font-family: @font-family;
  font-size: @font-size-base;
  color: #333;
  padding: 30px;
  line-height: 1.6;
}

.print-page {
  page-break-after: always;
  margin-bottom: 40px;
}

.priority {
  position: absolute;
  top: -35px;
  right: 120px;
  color: red;
  font-family: @font-family;
}

.footer {
  width: 100%;
  position: absolute;
  bottom: 20px;
  display: flex;
  justify-content: center;
  font-family: @font-family;
  button {
    margin-left: 20px;
  }
}

.table-list{
  width: 420px;
  margin: 0 auto 50px;
  padding: 25px;
  position: relative;
  font-family: @font-family;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.table-header {
  text-align: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.title {
  font-size: @font-size-title;
  font-weight: bold;
  color: #000;
  line-height: 1.3;
}

.print-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 20px;
  page-break-inside: avoid;
  border-top: 1px dashed #333333;
}

.print-table td {
  padding: 10px;
  line-height: 1.6;
  border: 1px solid #333333;
}

.label-cell {
  width: 50%;
  font-weight: bold;
  color: #666;
  text-align: left;
}

.value-cell {
  width: 50%;
  color: #333;
  text-align: left;
  word-break: break-all;
}

.content-right {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 20px;
}

.qrcodes {
  width: 110px;
  height: 110px;
  margin-bottom: 15px;
  border: 1px solid #f0f0f0;
  padding: 5px;
  background-color: #fff;
}

.barcodes {
  width: 170px;
  height: 50px;
  margin-bottom: 15px;
  border: 1px solid #f0f0f0;
  padding: 5px;
  background-color: #fff;
}

.print-sheet {
  width: 85%;
  font-family: @font-family;
  > div {
    font-size: @font-size-content;
    margin-bottom: 10px;
  }
}

::v-deep {
  .ant-modal-body {
    position: relative;
    padding-bottom: 60px;
    font-family: @font-family;
  }
}

// 打印样式
@media print {
  body {
    margin: 0;
    padding: 0;
    font-family: @font-family;
    font-size: 12px;
  }
  
  .print {
    padding: 0;
    margin: 0;
  }
  
  .print-page {
    page-break-after: always;
    margin-bottom: 10px;
  }
  
  .table-list {
    width: 100%;
    max-width: 100%;
    margin: 0 auto 15px;
    padding: 10px;
    box-shadow: none;
    border: 1px solid #333333;
    border-radius: 0;
  }
  
  .table-header {
    margin-bottom: 10px;
    padding-bottom: 5px;
  }
  
  .title {
    font-size: 16px;
  }
  
  .print-table {
    width: 100%;
    font-size: 11px;
  }
  
  .print-table td {
    padding: 6px 8px;
  }
  
  .ant-modal,
  .ant-modal-content,
  .ant-modal-body {
    padding: 0;
    margin: 0;
    border: none;
    box-shadow: none;
  }
  
  .ant-modal-header,
  .ant-modal-footer,
  .ant-btn {
    display: none;
  }
  
  .qrcodes {
    width: 80px;
    height: 80px;
    border: none;
    padding: 0;
  }
  
  .barcodes {
    width: 140px;
    height: 35px;
    border: none;
    padding: 0;
  }
  
  .content-right {
    margin-top: 10px;
  }
  
  // 适配箱标标签纸(60mm×40mm)
  @media print and (max-width: 60mm) {
    .table-list {
      padding: 5px;
    }
    
    .title {
      font-size: 14px;
    }
    
    .print-table {
      font-size: 10px;
    }
    
    .print-table td {
      padding: 4px 6px;
    }
    
    .qrcodes {
      width: 60px;
      height: 60px;
    }
    
    .barcodes {
      width: 100px;
      height: 30px;
    }
  }
  
  // 适配A4纸张及普通1/2票据打印纸
  @media print and (min-width: 210mm) {
    .table-list {
      max-width: 400px;
      padding: 15px;
    }
    
    .title {
      font-size: 18px;
    }
    
    .print-table {
      font-size: 12px;
    }
    
    .print-table td {
      padding: 8px 10px;
    }
  }
  
  @page {
    margin: 5mm;
  }
}
</style>
