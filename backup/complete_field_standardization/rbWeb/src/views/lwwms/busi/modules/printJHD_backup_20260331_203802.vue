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
      <h2>拣货单</h2>
       <div class='headerContent'>
         <div>
         </div>
         <div class='Content2'>
           <div>表单号:FM-L039 A1</div>
         </div>
       </div>
      <div class="headerContent">
        <div>
          <div>单号：{{mainData.omNo}}</div>
        </div>
        <div>
<div>仓库：{{mainData.whNo}}</div>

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
          <td>库位号</td>
          <td>规格型号</td>
          <td>批次号</td>
          <td>单位</td>
          <td>需求数量</td>
          <td>已生成数量</td>
          <td>已下架数量</td>
          <td>备注</td>
        </tr>
        <tr v-for="(item,v) in infoDatas" :key="v">
          <td width="60px">{{v+1}}</td>
          <td>{{item.materialCode}}</td>
          <td>{{item.materialName}}</td>
          <td>{{item.attr5}}</td>
          <td>{{item.uniqueNo}}</td>
          <td>{{item.specs}}</td>
          <td>{{item.batchNo}}</td>
          <td>{{item.unit}}</td>
          <td>{{item.planNum}}</td>
          <td>{{item.genNum}}</td>
          <td>{{item.completeNum}}</td>
          <td>{{item.remark}}</td>
        </tr>
      </table>
      <h2>总计：{{totalNum}}</h2>
<!--      <div>-->
<!--      <div style="font-size:20px">使用场景:</div>-->
<!--      <div>针对有下架需求的单据生成拣货单，便于现场人员执行下架任务</div>-->
<!--      </div>-->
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
      mainData: {},
      infoDatas:[],
      totalNum: 0
    }
  },
  methods: {
    show(printInfo) {
      this.visible = true
      console.log(printInfo, '----');
      this.mainData = printInfo;
      this.infoDatas = printInfo.infos;
      this.totalNum = 0;
      this.infoDatas.forEach((item) => {
        this.totalNum = this.totalNum + item.planNum
      })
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
#printContent{
  font-family: Microsoft YaHei;
  color: #000;
}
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