<template>
  <a-modal :maskClosable="false" :title="$t('打印')" :width="1200" :visible="visible" switchFullscreen @ok="handleOk"
    :okButtonProps="{ class: { 'jee-hidden': disableSubmit } }" @cancel="handleCancel" :cancelText="$t('关闭')">
    <div class="print" ref="print" v-if="visible" id="printContent">
      <h2>提货通知书</h2>
      <div class="headerContent">
        <div class="orderID">NO：{{ mainData.omNo }}</div>
        <div>{{ mainData.whNo}}:</div>
        <div class="supplyZhName">我公司现委派<span>{{ mainData.baseSupplyTwo ? mainData.baseSupplyTwo.supplyZhName : '' }}</span>
          前去办理提货，提运如下表所
          列: <span>\ </span>件、重量 <span>{{ totalNum }}</span> 吨，请贵司给予出站放行手续为盼</div>

      </div>
      <table class="table">
        <tr class="tableHeader">
          <td :rowspan="2" width="60px">货物名称</td>
          <td :rowspan="2">商标</td>
          <td :rowspan="2">规格</td>
          <td :rowspan="2">火车号、箱号</td>
          <td :colspan="2">数量</td>
          <td :rowspan="2">备注</td>
        </tr>
        <tr class="tableHeader">
          <td>件数</td>
          <td>重量（吨）</td>
        </tr>
        <tr v-for="(item, v) in mainData.infos" :key="v">
          <td width="60px">{{ item.materialName }}</td>
          <td>{{ item.materialCode }}</td>
          <td></td>
          <td></td>
          <td></td>
          <td>{{ item.planNum }}</td>
          <td :rowspan="3 + 1" v-if="v == 0">货权转至{{ mainData.baseSupplyTwo ? mainData.baseSupplyTwo.supplyZhName : '' }}名下，清
            卡</td>
        </tr>
        <tr>
          <td width="60px">合计</td>
          <td></td>
          <td></td>
          <td></td>
          <td></td>
          <td>{{ totalNum }}</td>
        </tr>
      </table>
      <div>注：出库费由{{ mainData.baseSupplyTwo ? mainData.baseSupplyTwo.supplyZhName : '' }}承担。</div>
      <div class="signature">
        <p>（签字）：</p>
        <p>{{ mainData.baseSupplyTwo ? mainData.baseSupplyTwo.supplyZhName : '' }}</p>
        <p>{{ getDateTime('today') }}</p>
      </div>
    </div>
    <template slot="footer">
      <a-button type="primary" v-print="'#printContent'">{{ $t('打印') }}</a-button>
    </template>
  </a-modal>
</template>

<script>
// import BusiPandianCmpreForm from './BusiPandianCmpreForm'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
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
      totalNum: 0
    }
  },
  methods: {
    getDateTime(type) {
      // 获取当前日期
      let timestamp = Date.parse(new Date());
      let date = new Date(timestamp);
      if (type == 'tomorrow') { // 明天
        date.setDate(date.getDate() + 1);

      } else if (type == 'today') { // 今天
        date.setDate(date.getDate());
      }
      //获取年份  
      var Y = date.getFullYear();
      //获取月份  
      var M = (date.getMonth() + 1 < 10 ? '0' + (date.getMonth() + 1) : date.getMonth() + 1);
      //获取当日日期 
      var D = date.getDate() < 10 ? '0' + date.getDate() : date.getDate();
      let todayDate = Y + '年' + M + '月' + D + '日';
      return todayDate
    },
    show(printInfo) {
      this.visible = true
      let params = {
        omNo: printInfo.omNo,
        type: "html"
      }
      getAction("/busi/busiOm/getBusiOmPrintInfoContract", params).then(res => {
        console.log(res)
        this.mainData = res.result
        let num = 0
        res.result.infos.map(item => {
          num = Number(num) + Number(item.planNum)
        })
        this.totalNum = num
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
.headerContent {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  margin-bottom: 10px;

  .orderID {
    text-align: right;
  }

  span {
    text-decoration: underline;
    margin: 0 5px;
  }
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

.print {
  padding: 20px;
  box-sizing: border-box;

  h2 {
    text-align: center;
    margin-bottom: 40px;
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

.signature {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  margin: 20px;

  p {
    width: 30%;
    font-weight: 600;
  }
}

.supplyZhName {
  text-indent: 25px;
}</style>