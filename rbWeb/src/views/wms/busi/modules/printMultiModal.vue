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
    <a-button type="primary" v-print="'#printContent3'" style="margin-bottom:15px">打印</a-button>
    <div class="print" ref="print" id="printContent3">

      <div v-for="(v,i) in dataList" :key="i" style="page-break-after:always" class="print-page">
        <div class="table-list">
          <div class="table-header">
            <div class="title">{{ v.attr1 }}</div>
          </div>
          <table class="print-table">
            <tbody>
              <tr>
                <td class="label-cell">供应商代码:</td>
                <td class="value-cell">{{ v.suplyCode }}</td>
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
                <td class="label-cell">产品件号:</td>
                <td class="value-cell">{{ v.goodsNo }}</td>
              </tr>
              <tr>
                <td class="label-cell">生产日期:</td>
                <td class="value-cell">{{ v.imBatchNo }}</td>
              </tr>
              <tr>
                <td class="label-cell">生产批次:</td>
                <td class="value-cell">{{ v.produceBatchNo }}</td>
              </tr>
              <tr>
                <td class="label-cell">数量:</td>
                <td class="value-cell">{{ v.completeNum }}({{ v.taskUnit }})</td>
              </tr>
            </tbody>
          </table>
          <div class="content-right">
            <div class="qrcodes" :ref="`codeItem${v.id}`"></div>
            <div class="stack-no">{{ v.stackNo }}</div>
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
import vueQr from 'vue-qr'
import { log } from 'util'
import { getAction } from '@/api/manage'
export default {
  data() {
    return {
      title: '',
      docStatus: '', // 优先级
      visible: false,
      disableSubmit: false,
      listData: {},
      dataList: []
    }
  },
  components: {
    vueQr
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
  methods: {
    getData() {
      this.bindQRCode() // 组装完数据后调用生成二维码的方法
      // this.barCode()
    },
    show(datas) {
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
    bindQRCode: function () {
      this.$nextTick(() => {
        this.dataList.forEach((item, index) => {
          this.$refs[`codeItem${item.id}`][0].innerHTML = ''
            const qrcode = new QRCode(this.$refs[`codeItem${item.id}`][0], {
              text: item.stackNo, // 二维码内容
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
    barCode() {
      this.dataList.map((item, index) => {
        this.$nextTick(() => {
          JsBarcode(`#barcode${index}`, item.xianghao, {
            width: '3px',
            height: 60,
            displayValue: true,
            fontSize: 28,
            padding: 0,
            fontOptions: 'bold',
            margin: 0
          })
        })
      })
    },
    openPage(url) {
      window.open(url)
    }
  }
}
</script>
<style lang="less">
.priority {
  position: absolute;
  top: -35px;
  right: 120px;
  color: red;
}
.footer {
  width: 100%;
  position: absolute;
  bottom: 20px;
  display: flex;
  justify-content: center;
  button {
    margin-left: 20px;
  }
}
.table-list{
  width: 280px;
  position: relative;
  div{
    margin-top: 10px;
  }

}
.right-info{
  position: absolute;
  left: 170px;
  top: -14px;
}
.qrcodes {
  width: 104px;
  height: 80px;
  // margin-bottom: 14px;
  // display: inline-block;
}
.print-sheet {
  width: 85%;
  // justify-content: space-between;
  > div {
    font-size: 16px;
    margin-bottom: 10px;
  }
}
::v-deep {
  .ant-modal-body {
    position: relative;
    padding-bottom: 60px;
  }
}
</style>
