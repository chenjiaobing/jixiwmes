<template>
  <j-modal
    :title="$t('打印')"
    :width="1200"
    :visible="visible"
    :maskClosable="false"
    :switchFullscreen="true"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <div class="print" ref="print" id="printContent">
      <div v-for="(item, i) in listData" :key="i" style="page-break-after: always">
        <!-- 单号信息和二维码 -->
        <div style="display: flex; flex-flow: row-reverse; margin-bottom: 20px; text-align: center">
          <div style="width: 20%; text-align: right; color: red">{{ item.docStatus }}</div>
          <div style="width: 60%; font-size: 16px; font-weight: 500; color: #000">{{ item.docTitle }}</div>
        </div>
        <div style="display: flex; justify-content: space-between">
          <!-- 单号相关信息 -->
          <div class="print-sheet" style="width: 85%">
            <pre
              v-for="(item, i) in item.headerVOList"
              :key="i"
              :style="item.headerStyle"
              v-html="item.headerContent"
            ></pre>
          </div>
          <div v-if="item.qrContent">
            <!-- 二维码 -->
            <img class="barcodesTop" id="barcodeTop" v-if="ifShowBar" />
            <vue-qr
              v-else
              :text="item.qrContent"
              style="height: 100px; width: 100px"
              :margin="0"
              ondragstart="return false;"
            ></vue-qr>
          </div>
        </div>
        <!-- 表格 -->
        <a-table bordered :columns="columns" rowKey="code" :data-source="item.data" :pagination="false">
          <template slot="code" slot-scope="text, record, index">
            <div v-if="text">
              <img class="barcodesSub" :id="`barcode${i + '' + index}`" style="margin-top: 10px" v-if="ifShowBar" />
              <vue-qr
                v-else
                :text="text"
                style="height: 40px; width: 40px"
                :margin="0"
                ondragstart="return false;"
              ></vue-qr>
            </div>
          </template>
        </a-table>

        <!-- 不良率 -->
        <div style="margin-top: 20px">
          <div v-for="(v, i) in listData.footerContentList" :key="i" :style="v.footerStyle">
            {{ v.footerContent }}
          </div>
        </div>
      </div>
    </div>
    <template slot="footer">
      <div>
        <a-button type="primary" v-print="'#printContent'">{{ $t('打印') }}</a-button>
      </div>
      <!-- <a-button type="primary">打印托盘标签（10）</a-button>
      <a-button type="primary">打印箱贴（20）</a-button>
      <a-button type="primary">打印物料标签（40）</a-button> -->
    </template>
  </j-modal>
</template>
<script>
import $ from 'jquery'
import QRCode from 'qrcodejs2'
import JsBarcode from 'jsbarcode'
import { log } from 'util'
import { ajaxGetDictItems } from '@/api/api'
import { getAction } from '@/api/manage'
export default {
  data() {
    return {
      ifShowBar: false,
      title: '',
      docStatus: '', //优先级
      visible: false,
      disableSubmit: false,
      labelCol: {
        xs: { span: 24 },
        sm: { span: 8 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      columns: [
        {
          title: this.$t('仓位'),
          align: 'center',
          dataIndex: 'query01',
        },
        {
          title: this.$t('托盘'),
          align: 'center',
          dataIndex: 'query02',
        },
        {
          title: this.$t('送检数量'),
          align: 'center',
          dataIndex: 'query03',
        },
        {
          title: this.$t('返库数量'),
          align: 'center',
          dataIndex: 'query04',
        },
        {
          title: this.$t('不合格数量'),
          align: 'center',
          dataIndex: 'query05',
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'query06',
        },
        {
          title: this.$t('物料编号'),
          align: 'center',
          scopedSlots: { customRender: 'code' },
        },
      ],
      data: [],
      listData: {},
    }
  },
  props: {
    printType: {
      type: String,
      default: '',
    },
    dataId: {
      type: String,
      default: '',
    },
  },
  created() {},
  methods: {
    barCode() {
      this.listData.map((item, index) => {
        this.$nextTick(() => {
          JsBarcode('#barcodeTop', item.qrContent, {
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
      this.columns.map((v, i) => {
        if (v.isQrcode === '是') {
          this.listData.map((item, index) => {
            item.data.map((y,u) => {
              console.log(`barcode${index + '' + u}`);
              this.$nextTick(() => {
                JsBarcode(`#barcode${index + '' + u}`, y[v.dataIndex], {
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
          })
        }
      })
    },
    GetDictItems(Code, printType, dataId) {
      getAction('/sys/dict/getDictItems/' + Code).then((res) => {
        if (res.result.length > 0) {
          let arr = res.result
          if (arr.length > 0) {
            this.ifShowBar = true
          } else {
            this.ifShowBar = false
          }
        }
        this.getData(printType, dataId)
      })
    },
    getData(printType, dataId) {
      getAction(`/base/print/getPrintData?printType=${printType}&dataId=${dataId}`).then((res) => {
        if (res.success) {
          res.result.map((item, index) => {
            let data = []
            item.tableRowList.forEach((item, i) => {
              let obj = { index: i }
              item.tableContentList.forEach((e) => {
                obj[e['dataIndex']] = e.tableContent
              })
              data.push(obj)
            })
            item.data = data
          })
          this.listData = res.result
          let columns = res.result[0].tableHeaderList.map((item, i) => {
            let obj = {
              title: item.headerContent,
              align: 'center',
              dataIndex: item.dataIndex,
              isQrcode: item.isQrcode,
            }
            if (item.isQrcode === '是') {
              obj.scopedSlots = { customRender: 'code' }
            }
            return obj
          })
          this.columns = columns

          if (this.ifShowBar) {
            this.barCode()
            this.barCode1()
          }
        }
      })
    },
    show(printType, dataId) {
      this.visible = true
      this.GetDictItems('printCode', printType, dataId)
    },
    handleOk() {},
    handleCancel() {
      this.close()
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
    openPage(url) {
      window.open(url)
    },
  },
}
</script>
<style lang="less" scoped>
.print {
  margin-bottom: 40px;
}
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
.barcodesTop {
  width: 170px;
  height: 45px;
}
.barcodesSub {
  width: 120px;
  height: 40px;
}
.qrcodes {
  width: 104px;
  height: 104px;
  margin-bottom: 14px;
  display: inline-block;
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