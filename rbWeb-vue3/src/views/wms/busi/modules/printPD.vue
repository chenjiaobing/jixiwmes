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
      <h2>盘点单</h2>
       <div class="headerContent">
         <div>
           <div>单号：{{dataArray[0].taskNo}}</div>
         </div>
         <div>
           <vue-qr
             :text="dataArray[0].taskNo"
             style="height: 90px; width: 90px"
             :margin="0"
             ondragstart="return false;"
           ></vue-qr>
         </div>
       </div>

      <table class="table">
        <tr class="tableHeader">

          <td>序号</td>
          <td>物料编码</td>
          <td>物料描述</td>
          <td>规格型号</td>
          <td>库位编码</td>
          <td>盘点类型</td>
          <td>状态</td>
          <td>批次号</td>
          <td>单位</td>
          <td>库存数量</td>
          <td>盘点数量</td>
          <td>抽盘数量</td>
          <td>差异数量</td>
          <td>备注</td>
        </tr>
        <tr v-for="(item,v) in dataArray" :key="v">
          <td width="60px">{{v+1}}</td>
          <td>{{item.goodsno}}</td>
          <td>{{item.goodsname}}</td>
          <td>{{item.specs}}</td>
          <td>{{item.goodsbinno}}</td>
          <td>{{item.pandianType}}</td>
          <td>{{item.status}}</td>
          <td>{{item.batch}}</td>
          <td>{{item.unit}}</td>
          <td>{{item.stocknum}}</td>
          <td>{{item.completeNum}}</td>
          <td>{{item.taskNum}}</td>
          <td>{{item.diffNum}}</td>
          <td>{{item.remark}}</td>
        </tr>
      </table>
      <div>

        <div class="paperBottom">
          <span>盘点人员：</span>
          <span>抽检人员：</span>
          <span>监盘人员：</span>
        </div>
        <div class="paperBottom width70">
          <span>日期：</span>
          <span>日期：</span>
          <span>日期：</span>
        </div>
      <div style="font-size:20px">使用场景:</div>
      <div>用于现场人员执行盘点任务的时候进行填写</div>
      </div>
      <!-- <div>
        <pre>工厂编码：                         库存地点：
盘点人员：                                                  抽检人员：                                            监盘人员：
        日期：                                                     日期：                                                 日期：
        </pre>
      </div>
      <div style="font-size:20px">使用场景:</div>
      <div>用于现场人员执行盘点任务的时候进行填写</div> -->
     </div>
     <template v-slot:footer>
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
      title: '',
      visible: false,
      disableSubmit: false,
      dataArray:[],
      totalNum: 0
    }
  },
  methods: {
    show(printInfo) {
      this.visible = true;
      console.log(printInfo,'----');
      this.dataArray = printInfo;
      this.totalNum = 0;
      this.dataArray.forEach((item) => {
        this.totalNum = this.totalNum + item.planNum
      })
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
  align-items: center;
}

.table {
  // border: 1px solid #000;
  width: 100%;
  border-collapse: collapse;
  .tableHeader{
    td{
      text-align: center;
    }
  }
  td {
    border: 1px solid #000;
    // padding: 10px;
    // width: 4%;
    text-align: left;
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
.widthsmall{
  width: 61%;
}
.width70{
  width: 63%;
  margin-left: 74px;
}
</style>
