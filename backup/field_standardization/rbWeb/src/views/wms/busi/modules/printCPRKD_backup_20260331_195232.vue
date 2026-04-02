<template>
  <a-modal
    :maskClosable="false"
    :title="$t('打印')"
    :width="1200"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
     <div class="print" ref="print" v-if="visible" id="printContent">
      <h2>成品入库清单</h2>
      <div class="headerContent">
        <div>
          <div>单号：{{dataArray[0].linkNo}}</div>
          <div>生产部门：</div>
          <div>入库时间：</div>
        </div>
        <div>
          <div>生成订单号：</div>
          <div>收货仓库：</div>
          <div>库存地点：</div>
        </div>
        <div>
            <vue-qr
              :text="dataArray[0].linkNo"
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
          <td>规格型号</td>
          <td>批次号</td>
          <td>生产批次号</td>
          <td>单位</td>
          <td>箱号</td>
          <td>送货数量</td>
          <td>备注</td>
        </tr>
        <tr v-for="(item,v) in dataArray" :key="v">
          <td width="60px">{{v}}</td>
          <td>{{item.goodsNo}}</td>
          <td>{{item.goodsName}}</td>
          <td></td>
          <td>{{item.charg}}</td>
          <td>{{item.procharg}}</td>
          <td>{{item.unit}}</td>
          <td></td>
          <td></td>
          <td>{{item.remark}}</td>
        </tr>
      </table>
      <h2>总计：</h2>
      <div>
        <div class="paperBottom">
          <span>产线审核：</span>
          <span>仓库签收：</span>
        </div>
        <div class="paperBottom width70">
          <span>日期：</span>
          <span>日期：</span>
        </div>
        <div>注：烦请两个工作日内核对数量并确认，回复，逾期视为默认! 谢谢!</div>
      <div style="font-size:20px">使用场景:</div>
      <div>用于产线生产完成后成品入库，单据连同成品送达至仓库。</div>
      </div>
     </div>
     <template slot="footer">
        <a-button type="primary" v-print="'#printContent'">{{ $t('打印') }}</a-button>
     </template>
  </a-modal>
</template>

<script>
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
      dataArray:[]
    }
  },
  methods: {
    show(v) {
      this.visible = true
      console.log(v,'----');
      this.dataArray = v
      // this.$nextTick(() => {
      //   this.$refs.realForm.edit(record)
      // })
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
    }
  }
}
</script>
<style lang="less" scoped>
.headerContent{
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}
.table {
  // border: 1px solid #000;
  width: 100%;
  border-collapse: collapse;
  // .tableHeader{
  //   td{
  //     text-align: center;
  //   }
  // }
  td {
    border: 1px solid #000;
    // padding: 10px;
    // width: 4%;
    text-align: center;
    font-size: 14px;
    font-weight: 400;
    height: 40px;
  }
}
.print{
  h2{
    text-align: center;
  }
}
.paperBottom{
  display: flex;
  justify-content: space-between;
  width: 67%;
}
.width70{
  width: 63%;
  margin-left: 74px;
}
</style>