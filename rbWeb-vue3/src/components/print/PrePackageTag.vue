<template>
  <j-modal
    :maskClosable="false"
    :title="$t('打印')"
    :width="1080"
    :visible="visible"
    :switchFullscreen="true"
    @ok="handleCancel"
    :footer="null"
    @cancel="handleCancel"
  >
    <!-- <div class="priority">{{docStatus}}</div> -->
    <a-button type="primary" v-print="'#printContent1'" style="margin-bottom: 10px">{{ $t('打印') }}</a-button>
    <div class="print" ref="print" id="printContent1">
      <div v-for="(v, i) in dataList" :key="i" style="page-break-after: always" class="print_boty">
        <div class="table-list">
          <div class="table-item" style="width: 200px">{{ $t('波次单号') }}：{{ v.omNo }}</div>
          <div class="table-item" style="width: 260px" v-for="(item, index) in v.list" :key="index">
            {{ item.materialCode }}/{{ item.materialName }}：{{ item.num }}
          </div>
        </div>
        <div class="right-info">
            <vue-qr
                :text="v.expressNo"
                style="height: 100px; width: 100px"
                :margin="0"
                ondragstart="return false;"
          ></vue-qr>
          </div>
      </div>
    </div>

    <footer class="footer"></footer>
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
      docStatus: '', //优先级
      visible: false,
      disableSubmit: false,
      listData: {},
      dataList: [],
      type: '',
      ifShowBar: false,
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
  created() {
    // this.getPrintStatus()
  },
  methods: {
    show(datas) {
      this.visible = true
      this.dataList = datas //设置需要的数据
    },
    handleCancel() {
      this.close()
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
  },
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
.table-list {
  div {
    margin-top: 10px;
  }
}
.print_boty{
    align-items: center;
    width: 200px;
    display: flex;
    margin-bottom: 20px;
}


</style>
