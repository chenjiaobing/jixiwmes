<template>
  <a-modal
    :maskClosable="false"
    :title="$t('打印')"
    :width="1200"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class: { 'jee-hidden': disableSubmit } }"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
    <div class="print" ref="print" v-if="visible" id="printContent">
      <h2>销售出库单</h2>
      <div class='headerContent'>
        <div>
        </div>
        <div class='Content2'>
          <div>表单号:FM-L040 A1</div>
        </div>
      </div>
      <div class="headerContent">
        <div>
          <div>发货日期:{{ mainData.updateTime }}</div>
          <div>销售单号：{{ mainData.omNo }}</div>
          <div>发货公司：</div>
          <div>车型: {{ mainData.motorcyCle }} 车牌号: {{ mainData.carNumber }}</div>
        </div>
        <div>
          <div>单号：{{ mainData.omNo }}</div>
          <div>库存地点：{{ mainData.whNo }}</div>
          <div>收货公司：{{ mainData.attr1 }}</div>
          <div>联系方式:{{ mainData.contAct }}</div>
        </div>
        <div>
          <vue-qr
            :text="mainData.omNo"
            style="height: 90px; width: 90px"
            :margin="0"
            ondragstart="return false;"
          ></vue-qr>
        </div>
      </div>
      <table class="table">
        <tr class="tableHeader">
          <td width="60px">序号</td>
          <td>物料号</td>
          <td>物料描述</td>
          <td>主机图号</td>
          <td>规格型号</td>
          <td>批次号</td>
          <td>单位</td>

          <td>送货数量</td>
          <td>物料类型</td>
          <td>体积</td>
          <td>备注</td>
        </tr>
        <tr v-for="(item, v) in infoDatas" :key="v">
          <td width="60px">{{ v + 1 }}</td>
          <td>{{ item.materialCode }}</td>
          <td>{{ item.materialName }}</td>
          <td>{{ item.attr5 }}</td>
          <td>{{ item.specs }}</td>
          <td>{{ item.batchNo }}</td>
          <td>{{ item.unit }}</td>

          <td>{{ item.planNum }}</td>
          <td>{{ item.imGoodsType }}</td>

          <td>{{ item.sumvolume }}</td>

          <td>{{ item.remark }}</td>
        </tr>
      </table>
      <h2>总计：{{ totalNum }} 总体积 (立方米)：{{ volumeNum }}</h2>
      <div>
        <div class="paperBottom">
          <span>仓库审核：</span>
          <span>物流签字/车牌号：</span>
          <span>收货签收:</span>
        </div>
        <div>
          <span>实际计划需求数量:{{ deliveryNum }}</span>
        </div>
        <div class="paperBottom width70">
          <span>日期：{{ date }}</span>
          <span>日期：</span>
          <span>日期：</span>
        </div>
        <div>注：烦请两个工作日内核对数量并确认，回复，逾期视为默认! 谢谢!</div>
      </div>
    </div>
    <template slot="footer">
      <a-button type="primary" v-print="'#printContent'">{{ $t('打印') }}</a-button>
    </template>
  </a-modal>
</template>

<script>
import moment from 'moment'
// import BusiPandianCmpreForm from './BusiPandianCmpreForm'
export default {
  name: 'printXSCKD',
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      title: '',
      visible: false,
      disableSubmit: false,
      mainData: {},
      infoDatas: [],
      totalNum: 0,
      volumeNum: 0,
      deliveryNum: 0,
    }
  },
  methods: {
    show(printInfo) {
      this.visible = true
      console.log(printInfo, '----')
      this.mainData = printInfo
      this.infoDatas = printInfo.infos
      this.totalNum = 0
      this.volumeNum = 0
      this.deliveryNum = 0
      this.infoDatas.forEach((item) => {
        this.totalNum = this.totalNum + item.planNum
        this.volumeNum = this.volumeNum + item.sumvolume
        this.deliveryNum = this.deliveryNum + item.planNum
      })
      this.date = moment().format('YYYY-MM-DD HH:mm:ss')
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
    },
  },
}
</script>
<style lang="less" scoped>
#printContent {
  font-family: Microsoft YaHei;
  color: #000;
}
.headerContent {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  align-items: center;
}
.table {
  width: 100%;
  border-collapse: collapse;
  td {
    border: 1px solid #000;
    text-align: center;
    font-size: 14px;
    font-weight: 400;
    height: 40px;
    color: #000;
  }
}
.print {
  h2 {
    text-align: center;
    font-size: 16px;
    font-weight: bold;
    color: #000;
  }
}
.paperBottom {
  display: flex;
  justify-content: space-between;
  width: 67%;
}
.width70 {
  width: 63%;
  margin-left: 74px;
}
</style>
