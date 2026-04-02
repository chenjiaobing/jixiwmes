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
    <a-button type="primary" v-print="'#printContent1'" style="margin-bottom:10px">打印</a-button>
    <div class="print" ref="print" id="printContent1">

      <div v-for="(v,i) in dataList" :key="i" style="page-break-after:always">
          <div class="table-list">
                    <div class="table-item" style="width: 200px;font-size:20px" v-if="type == 'xh'">箱标</div>
                    <div class="table-item" style="width: 200px;font-size:20px" v-else>托盘标</div>
                    <div  class="table-item" style="width: 200px;">供应商代码:&nbsp;&nbsp;{{v.suplyCode}}</div>
                    <div  class="table-item" style="width: 270px;">产品件号:&nbsp;&nbsp; {{v.goodsNo}}</div>
                    <div  class="table-item" style="width: 200px;">供应商名称:&nbsp;&nbsp;{{v.suplyName}}</div>
                    <div  class="table-item" style="width: 260px;">产品名称:&nbsp;&nbsp;{{v.goodsName}}</div>
                    <div  class="table-item" style="width: 260px;" v-if="type == 'xh'">数量:&nbsp;&nbsp;{{v.boxNum}}({{v.unit}})</div>
                    <div  class="table-item" style="width: 260px;" v-else>数量:&nbsp;&nbsp;{{v.stackNum}}({{v.unit}})</div>
                  <div class="right-info">
                    <div v-if="type == 'xh'">
                      <img class="qrcode-pic barcodes" :id="`barcode${i}`" style="margin-top:10px" v-if="ifShowBar"/>
                      <div class="qrcode-pic qrcodes" :ref="`codeItem${v.boxNo}`"  style="margin-top:10px" v-else ></div>
                      <!-- <div style="width: 200px;margin-top:-15px;margin-left:-10px">&nbsp;&nbsp;{{v.boxNo}}</div> -->
                    </div>
                  <div v-else>
                     <img class="qrcode-pic1 barcodes" :id="`barcode${i}`" style="margin-top:10px" v-if="ifShowBar"/>
                     <div class="qrcode-pic1 qrcodes" :ref="`codeItem1${v.stackNo}`"  style="margin-top:10px" v-else></div>
                    <!-- <div style="width: 200px;margin-top:-15px;margin-left:-10px">&nbsp;&nbsp;{{v.stackNo}}</div> -->
                  </div>
                  </div>
                  <!-- <div class="qrcode-pic qrcodes" :ref="`codeItem${v.id}`"  style="margin-top:10px"></div> -->

          </div>
      </div>
    </div>

    <footer class="footer">
    </footer>
  </j-modal>
</template>
<script>
import QRCode from 'qrcodejs2'
import JsBarcode from "jsbarcode";
import { log } from 'util'
import { ajaxGetDictItems } from '@/api/api'
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
export default {
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      title: '',
      docStatus: '', //优先级
      visible: false,
      disableSubmit: false,
      listData: {},
      dataList:[],
      type:'',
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
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTMULTIMODAL1')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\modules\printMultiModal1.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getPrintStatus()
  },
  methods: {
    getData(){
      if(this.type == 'xh'){
        if(this.ifShowBar) {
          this.barCode()
          return
        }
        this.bindQRCode(); //组装完数据后调用生成二维码的方法
      }else{
        if(this.ifShowBar) {
          this.barCode1()
          return
        }
        this.bindQRCode1(); //组装完数据后调用生成二维码的方法
      }
   },
   getPrintStatus() {
    ajaxGetDictItems('printCode', null).then((res) => {
        if (res.success) {
          let arr = res.result
          if(arr.length > 0){
            this.ifShowBar = true
          }else{
            this.ifShowBar = false
          }
        }
      })
   },
    show(datas,type) {
      this.type = type
      this.visible = true
      this.dataList = datas;//设置需要的数据
      console.log(this.dataList,'接收到的数据')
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
            margin: 0,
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
            margin: 0,
          })
        })
      })
    },
    bindQRCode: function () {
      this.$nextTick(() => {
        this.dataList.forEach((item,index)=>{
          this.$refs[`codeItem${item.boxNo}`][0].innerHTML="";
            var qrcode = new QRCode(this.$refs[`codeItem${item.boxNo}`][0], {
              text: item.boxNo, //二维码内容
              width: 60,
              height: 60,
              render: 'table',
              colorDark: "#333333", //二维码颜色
              colorLight: "#ffffff", //二维码背景色
              correctLevel : QRCode.CorrectLevel.H
            })
          var childs = document.getElementsByClassName('qrcode-pic')[index].childNodes;
          document.getElementsByClassName('qrcode-pic')[index].removeChild(childs[0]);
        });
      },500)
    },
    bindQRCode1: function () {
      this.$nextTick(() => {
        this.dataList.forEach((item,index)=>{
          this.$refs[`codeItem1${item.stackNo}`][0].innerHTML="";
            var qrcode = new QRCode(this.$refs[`codeItem1${item.stackNo}`][0], {
              text: item.stackNo, //二维码内容
              width: 60,
              height: 60,
              render: 'table',
              colorDark: "#333333", //二维码颜色
              colorLight: "#ffffff", //二维码背景色
              correctLevel : QRCode.CorrectLevel.H
            })
          var childs = document.getElementsByClassName('qrcode-pic1')[index].childNodes;
          document.getElementsByClassName('qrcode-pic1')[index].removeChild(childs[0]);
        });
      },500)
    },
    openPage(url){
      window.open(url);
    }
  }
}
</script>
<style lang="less" scoped>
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
  margin-bottom: 60px;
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
.barcodes {
  position: relative;
  bottom:-173px;
  left: -170px;
  width: 170px;
  height: 45px;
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