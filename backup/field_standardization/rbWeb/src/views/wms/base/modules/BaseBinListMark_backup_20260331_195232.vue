<template>
  <j-modal :title="$t('打印')" width="1200px" :visible="visible" :footer="null" @cancel="conceal">
    <div class="But">
      <span>份数：</span>
      <a-input v-model="bqNum" class="input" />
      <a-button class="printPutInBut" v-print="'#printPutIn'" type="primary">{{ $t('打印') }}</a-button>
    </div>
    <div class="But">
      <div>
      <span>库位编码大小：</span>
      <a-input v-model="binNoSize" class="input" />
      </div>
      <div>
      <span>库位条码大小：</span>
      <a-input v-model="binBarSize" class="input" />
      </div>
      <div>
      <span>编码大小：</span>
      <a-input v-model="codeSize" class="input" />
      </div>
    </div>
    <!-- <a-button v-else class="printPutInBut" v-print="'#printPutIn'" type="primary">{{ $t('打印') }}</a-button> -->
    <!-- v-show="false" -->
    <div class="printBody" id="printPutIn">
      <!-- v-for="(item,index) in data" :key="index" -->
      <!-- style="page-break-after: always" 控制一页打印一个 -->
      <div class="item" v-for="(item,index) in data" :key="index" style="page-break-after: always"  v-if="type =='1'">
        <div class="main">
            <div class="code">
                <vue-qr :text="item.binBarCode" :margin="0" colorDark="#000" colorLight="#fff"  :size="codeSize"></vue-qr>
            </div>
            <div class="code1" :style="{fontSize:binNoSize+'px'}">
              {{item.binNo}}
            </div>
            <div class="code2":style="{fontSize:binBarSize+'px'}">
              编码：{{item.binBarCode}}
            </div>

            <!-- <tr>
              <td colspan="2">物料描述:{{item.goodsName}}</td>
            </tr>
            <tr>
              <td>物料号:{{item.goodsNo}}</td>
              <td>状态:{{item.statusitem}}<span v-show="item.binv"> bin:{{item.binv}}</span></td>
            </tr>
            <tr>
              <td>供应商名称:{{item.suplyName}}</td>
              <td>批次号/生产批次号:</br>{{item.charg}}/{{item.procharg}}</td>
            </tr>
            <tr>
              <td>规格:{{item.scft}}</td>
              <td rowspan="2" style="text-align:right;padding:5px">
                <vue-qr :text="item.goodsId + ',' +  item.goodsBatch + ',' + item.eachBox" :margin="0" colorDark="#000" colorLight="#fff" :size="100"></vue-qr>
              </td>
            </tr>
            <tr>
              <td>数量/单位:{{item.boxNum}} / {{item.unit}}</td>
            </tr> -->
          <!-- </table> -->
        </div>
      </div>
      <div class="item2" v-for="(item,index) in data" :key="index"   v-if="type =='2'">
        <!-- <table class="table mgb" :style="(index+1) % 2 == 0 ? 'page-break-after: always':''" >
           <tr>
              <td :style="{fontSize:binNoSize+'px'}">{{item.binNo}}</td>
              <td rowspan="2">
                <vue-qr :text="item.binNo" :margin="0" colorDark="#000" colorLight="#fff" :size="codeSize"></vue-qr>
              </td>
            </tr>
            <tr>
              <td :style="{fontSize:binBarSize+'px'}">编码：{{item.binBarCode}}</td>
            </tr>
        </table> -->
        <div class="main" :style="(index+1) % 2 == 0 ? 'page-break-after: always':''" >
            <div class="codeleft">
              <div class="code1" :style="{fontSize:binNoSize+'px'}">
                {{item.binNo}}
              </div>
              <div class="code2">
                编码：{{item.binBarCode}}
              </div>
            </div>
            <div class="code">
                <vue-qr :text="item.binBarCode" :margin="0" colorDark="#000" colorLight="#fff" :size="codeSize"></vue-qr>
            </div>
        </div>
      </div>
    </div>
  </j-modal>
</template>

<script>
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import { getCurrentTime } from '@/utils/util'
import '@/assets/less/TableExpand.less'
import vueQr from 'vue-qr'
// 检验单，包装领料单
export default {
  name: 'ShippingMark',
  components: {
    vueQr
  },
  props:{
    typew:{
      default:true
    }
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      visible: false,
      data: [],
      type: 'rk',
      bqNum: 1,
      binNoSize:100,
      codeSize:150,
      binBarSize:50,
    }
  },
  watch: {
    bqNum(n, t) {
      if (n) {
        this.countArr(n)
      }
    }
  },
  computed: {
    setSize() {
      return (text, type) => {
        let strLen = text.length
        return '44px'
      }
    }
  },
  methods: {
    countArr(n) {
      let arr1 = JSON.parse(JSON.stringify(this.data))
      function uniqueFunc(arr, uniId) {
        const res = new Map()
        return arr.filter(item => !res.has(item[uniId]) && res.set(item[uniId], 1))
      }
      arr1 = uniqueFunc(arr1, 'id')
      let list = []
      arr1.map((item, index) => {
        for (let i = 0; i < n; i++) {
          list.push(item)
        }
      })
      this.data = list
      // if (this.type == 'rk') {
      //   this.Label()
      // }
    },
    onShow(e) {
      console.log(e)
      this.visible = true
      // if (e.param) {
        this.type = e.type
        // this.getdata(e)
      // } else {
        this.data = e.list
      // }
    },
    conceal() {
      this.visible = false
      this.data = []
      this.bqNum = 1
    },
    getdata(data) {
      let url = '/busi/busiIm/labelPrints3'
      getAction(url, data.param).then(res => {
        console.log(res,'----');
        this.Mark(data, res.result)
      })
    },
    // 箱唛/入库
    Mark(data, arr) {
      let arr1 = []
      data.list.map((item, index) => {
        arr.map((v, i) => {
          if (v.id == item.id) {
            arr1.push({
              ...item,
              zhujima: v.ftpsbaseproperty
            })
          }
        })
      })
      this.data = arr1
    },
    Label() {
      JsBarcode('#barcode', '021351321231', {
        width: '3px',
        height: 55,
        displayValue: true,
        fontSize: 28,
        padding: 0,
        fontOptions: 'bold',
        margin: 0
      })
    },
    // 出库
    outLabel(data, arr) {
      let arr4 = []
      data.list.map((item, index) => {
        arr.map((v, i) => {
          if (v.id == item.id) {
            arr4.push({
              ...item,
              data01: v.data01,
              data02: v.data02,
              data03: v.data03,
              data04: v.data04
            })
          }
        })
      })
      this.data = this.dateData(arr4)
    },
    dateData(arr) {
      arr.sort(function(s, t) {
        var a = 'A00001'
        var b = 'A00001'
        if (s['data02']) {
          a = s['data02'].toLowerCase()
        }
        if (t['data02']) {
          b = t['data02'].toLowerCase()
        }
        if (a.length === 2) {
          a = a.slice(0, a.length - 1) + '0' + a.slice(-1)
        }
        if (b.length === 2) {
          b = b.slice(0, b.length - 1) + '0' + b.slice(-1)
        }
        if (a < b) return -1
        if (a > b) return 1
        return 0
      })
      return arr
    }
  }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
.table {
  border: 1px solid #000;
  width: 100%;
  border-collapse: collapse;
  td {
    border: 1px solid #000;
    text-align: center;
    // padding: 10px;
    width: 4%;
    font-size: 12px;
  }
}
.mgb{
  margin-bottom: 100px;
}
.But {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  .input {
    width: 50%;
  }
}

.printBody .item .main .left p {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.printBody .item {
  // margin-left: 20px;
  position: relative;
  // margin-bottom: 200px;
  // width: 100%; //360px  450px
  // width: 360px; //360px  450px
  // height: 200px; // 320

  box-sizing: content-box;
  // border: 1px solid #333;
  padding: 10px;
  border-radius: 5px;
}

.printBody .item2 {
  // margin-left: 20px;
  position: relative;
  margin-bottom: 100px;
  // width: 100%; //360px  450px
  width: 99%; //360px  450px
  height: 200px; // 320

  box-sizing: content-box;
  // border: 1px solid #333;
  padding: 10px;
  border-radius: 5px;
  .main {
  display: flex;
  width: 100%;
  font-size: 14px; // 13px
  font-weight: 600;
  color: #000;
  align-items: center;
  border: 1px solid #000;
  margin: 10px 0;
  text-align: center;
  .code{
    width: 30%;
    text-align: center;
    // border-left: 1px solid #000;
    padding: 10px 0;
    // margin-right: 20px;
  }
  .code1{
    font-size: 100px;
    // padding-bottom: 18px;
  }
  .codeleft{
    width: 70%;
    display: flex;
    flex-direction: column;
    justify-content: center;
    border-right: 1px solid #000;
  }
  .code2{
    border-top: 1px solid #000;
    font-size: 40px;
    // font-weight: 700;
    // height: 15px;
    // padding-top: 8px;
  }
  }
}

/* .printBody .item:nth-child(2) {
  margin-top: 200px;
} */

.printBody .item .main {
  // display: flex;
  width: 100%;
  font-size: 14px; // 13px
  font-weight: 600;
  color: #000;
  align-items: center;
  border: 1px solid #000;
  padding: 10px 0;
  text-align: center;
  .code{
    width: 100%;
    text-align: center;
    padding-bottom: 10px;
    border-bottom: 1px solid #000;
  }
  .code2{
    border-top: 1px solid #000;
    font-weight: 700;
    font-size: 25px;
  }
}

.printBody .item .main .left {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 190px;
  // font-size: 16px;
}

.printBody .item .main .right {
  position: absolute;
  top: 20%;
  // padding-right: 10px;
  right: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  flex: 1;
  // margin-left: 40px;
}
.printBody .item .main .right .qrcode1 p {
  position: relative;
  top: 0;
  right: 15px;
  width: 130px;
  height: 30px;
  line-height: 30px;
  text-align: center;
}
.left .about {
  width: 80%;
  display: flex;
  // margin-bottom: 20px;
  /* margin-bottom: -10px; */
}

.left .about .title {
  width: 90px;  // 60px
}

.left .about .content {
  display: flex;
  flex-direction: column;
  flex: 1;
  font-weight: 400;
}
</style>