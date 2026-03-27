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
      <div v-for="(item, i) in listData" :key="i" style="page-break-after: always;margin-bottom: 20px;" v-html="item"> </div>
    </div>
    <template slot="footer">
      <div>
        <a-button type="primary" v-print="'#printContent'">{{ $t('打印') }}</a-button>
      </div>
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
    getData(dataId) {
      let data = {
        bcNo: dataId,
      }
      getAction(`/busi/callinginterface/faceSinglePrint`, data).then((res) => {
        if (res.success) {
          console.log(res)
          this.listData = res.result
        }
      })
    },
    show(printType, dataId) {
      this.visible = true
      this.getData(dataId)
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