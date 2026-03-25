<template>
  <j-modal :title="$t('打印')" width="500px" :visible="visible" :footer="null" @cancel="conceal">
    <div class="But" v-if="typew">
      <span>份额：</span>
      <a-input v-model="bqNum" class="input" />
      <a-button class="printPutInBut" v-print="'#printPutIn'" type="primary">{{ $t('打印') }}</a-button>
    </div>
    <a-button v-else class="printPutInBut" v-print="'#printPutIn'" type="primary">{{ $t('打印') }}</a-button>
    <!-- v-show="false" -->
    <div class="printBody" id="printPutIn">
      <!-- v-for="(item,index) in data" :key="index" -->
      <!-- style="page-break-after: always" 控制一页打印一个 -->
      <div class="item" v-for="(item,index) in data" :key="index" style="page-break-after: always">
        <div class="main">
          <table class="table">
            <tr class="noPrint">
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
            </tr>
            <tr class="fs13">
              <td colspan="3">物料号:{{ item.query02 }}</td>
              <td colspan="2">操作人:{{ item.query11 }}</td>
            </tr>
            <tr class="fs13">
              <td colspan="5">{{ item.query03 }}</td>
            </tr>
            <tr class="fs13">
              <td colspan="5">配置:{{ item.query12 }}</td>
            </tr>
            <tr class="fs13">
              <td colspan="3">规格:{{ item.query06 }}</td>
              <td rowspan="4" style="text-align:center;padding:5px" colspan="2">
                <vue-qr :text="item.query01" :margin="5" colorDark="#000" colorLight="#fff" :size="100"></vue-qr>
                <!-- {{item.goodsId}} -->
              </td>
            </tr>
            <tr class="fs13">
              <td colspan="3">供应商:{{ item.query05 }}</td>
            </tr>
            <tr class="fs13">
              <td colspan="3">箱号:{{ item.query01 }}</td>
            </tr>
            <tr class="fs13">
              <td colspan="3">数量:{{ item.query06 }}</td>
            </tr>
            <tr class="fs13">
              <td colspan="5">集配地址:{{ item.query09 }}</td>
            </tr>
            <tr class="fs13">
              <td colspan="5">线边储位:{{ item.query10 }}</td>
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
  props: {
    typew: {
      default: true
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
        const strLen = text.length
        return '54px'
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
      const list = []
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
      if (e.param) {
        this.type = e.param.type
        this.getdata(e)
      } else {
        this.data = e
      }
    },
    conceal() {
      this.visible = false
      this.data = []
      this.bqNum = 1
    },
    getdata(data) {
      const url = '/base/print/getPrintData'
      getAction(url, {
        printType: 'PRINTPC',
        dataId: data.param.id,
        type: data.param.type
      }).then(res => {
        this.Mark(data, res.result)
      })
    },
    // 箱唛/入库
    Mark(data, arr) {
      const arr1 = []

        arr.map((v, i) => {
            arr1.push({
              ...v,
              zhujima: v.ftpsbaseproperty
            })
        })
      this.data = arr1
    },
    Label() {
      JsBarcode('#barcode', '021351321231', {
        width: '3px',
        height: 65,
        displayValue: true,
        fontSize: 28,
        padding: 0,
        fontOptions: 'bold',
        margin: 0
      })
    },
    // 出库
    outLabel(data, arr) {
      const arr4 = []
      data.list.map((item, index) => {
        arr.map((v, i) => {
          if (v.boxNo == item.stackNo || v.id == item.id) {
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
        let a = 'A00001'
        let b = 'A00001'
        if (s.data02) {
          a = s.data02.toLowerCase()
        }
        if (t.data02) {
          b = t.data02.toLowerCase()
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
