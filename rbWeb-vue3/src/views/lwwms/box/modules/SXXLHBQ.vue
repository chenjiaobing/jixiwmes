<template>
  <j-modal :title="$t('打印')" width="500px" :visible="visible" :footer="null" @cancel="conceal">
    <a-button  class="printPutInBut" v-print="'#printPutIn'" type="primary">{{ $t('打印') }}</a-button>
    <!-- v-show="false" -->
    <div class="printBody" id="printPutIn">
      <!-- v-for="(item,index) in data" :key="index" -->
      <!-- style="page-break-after: always" 控制一页打印一个 -->
      <div class="item" v-for="(item,index) in data" :key="index" style="page-break-after: always">
        <div class="main">
          <table class="table">
            <tr class="fs13">
              <td colspan="3">物料:{{item.query02}}</td>
              <td rowspan="4" style="text-align:center;padding:5px" colspan="2">
                <vue-qr :text="item.query30" :margin="5" colorDark="#000" colorLight="#fff" :size="100"></vue-qr>
              </td>
            </tr>
            <tr class="fs13">
              <td colspan="3">数量:{{item.query04}}</td>
            </tr>
          </table>
        </div>
      </div>
    </div>
  </j-modal>
</template>

<script>
import { getAction } from '@/api/manage'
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
      visible: false,
      data: [],
      type: 'rk',
      bqNum: 1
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
    onShow(e) {
      this.visible = true
      e.map((item,index)=>{
        if(item.query01 == "PMC") {
          item.query30 = item.query02 + " " +  item.query03
        }else if (item.query01 == "PMP") {
          item.query30 = item.query02 + " " + item.query04 + " " + item.query03
        }else if (item.query01 == "PMZ") {
          item.query30 = item.query02 + " " +  item.query03 + " " + 1 + " " + 1
        }
      })
      this.data = e
    },
    conceal() {
      this.visible = false
      this.data = []
      this.bqNum = 1
    },
    getLS(str) {
      let bi = ""
      if(str.startsWith("00") || str.startsWith("99")) {
        bi = str.substring(10,14);
      }else{
        bi = str.substring(10,16);
      }
      return bi
    },
  }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
.table {
  // border: 1px solid #000;
  width: 100%;
  border-collapse: collapse;
  .fs13{
    font-size: 12px;
    //white-space: nowrap;
  }
  .noPrint{
    td{
      border: none;
      width: 20%;
      padding: 0;
  }
  }
  .gdHeight{
    td{
      height: 38px;
    }
  }
  td {
    border: 1px solid #000;
    // padding: 10px;
    width: 4%;
    text-align: left;
    //font-size: 14px;
    font-size: 12px;
    font-weight: 400;
  }
}
.But {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  .input {
    width: 60%;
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
  width: 360px; //360px  450px
  height: 200px; // 320

  box-sizing: content-box;
  // border: 1px solid #333;
  padding: 10px;
  border-radius: 5px;
}

/* .printBody .item:nth-child(2) {
  margin-top: 200px;
} */

.printBody .item .main {
  display: flex;
  width: 100%;
  font-size: 14px; // 13px
  font-weight: 600;
  color: #000;
  align-items: center;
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
