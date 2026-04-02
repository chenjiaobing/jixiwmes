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
      <div style="font-style: italic">广州乾锦数字智能技术有限公司:数字仓库生态</div>
      <h2>数字仓单（货权）转移指令</h2>
      <div class="headerContent">
        <div class="orderID">NO：{{ mainData.omNo }}</div>
        <div>致：{{ mainData.whNo}}:</div>
        <div class="supplyZhName">我公司（数字仓单（货权）出让方）现将以下数字仓单（货权），转让给<span>{{ mainData.baseSupplyTwo ? mainData.baseSupplyTwo.supplyZhName : '' }}</span>
          请贵司办理相关的数字仓单（货权）转移手续；</div>
        <div>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;需转移数字仓单（货权）明细如下：</div>
      </div>
      <table class="table">
        <!-- <tr class="tableHeader">
          <td :colspan="2" width="150px">货主信息</td>
          <td :colspan="2">数字仓单（货权）持有人：</td>
          <td :colspan="2">{{ mainData.baseSupplyOne ? mainData.baseSupplyOne.supplyZhName : '' }}</td>
        </tr> -->
        <tr>
          <!-- <td :rowspan="6" :colspan="2" width="150px">物料信息</td> -->
          <td :colspan="2">物料名称：</td>
          <td :colspan="2">{{ mainData.infos != null ? mainData.infos[0].materialName : '' }}</td>
        </tr>
        <tr>
          <td :colspan="2">物料数量：</td>
          <td :colspan="2">{{ mainData.infos != null ? mainData.infos[0].planNum : '' }}</td>
        </tr>
        <tr>
          <td :colspan="2">数量单位：</td>
          <td :colspan="2">{{ mainData.infos != null ? mainData.infos[0].unit : '' }}</td>
        </tr>
        <tr>
          <td :colspan="2">规格：</td>
          <td :colspan="2"></td>
        </tr>
        <tr>
          <td :colspan="2">材质：</td>
          <td :colspan="2"></td>
        </tr>
        <tr>
          <td :colspan="2">产地：</td>
          <td :colspan="2"></td>
        </tr>
        <tr>
          <!-- <td :rowspan="4" :colspan="2" width="150px">仓库信息</td> -->
          <td :colspan="2">仓储方：</td>
          <td :colspan="2">{{ mainData.baseSupplyOne ? mainData.baseSupplyOne.supplyZhName : '' }}</td>
        </tr>
        <tr>
          <td :colspan="2">仓储合同编号：</td>
          <td :colspan="2"></td>
        </tr>
        <tr>
          <td :colspan="2">仓库：</td>
          <td :colspan="2">{{ mainData.whNo }}</td>
        </tr>
        <tr>
          <td :colspan="2" style="border-right: none">堆放卡号：</td>
          <td :colspan="2" style="border-left: none">（混堆货物可空）</td>
        </tr>
        <tr>
          <td :colspan="2">数字仓单（货权）受让日期：</td>
          <td :colspan="2">{{ mainData.updateBy }}</td>
        </tr>
      </table>
      <div class="signature">
        <p>数字仓单（货权）出让方签章：</p>
        <p>{{ mainData.baseSupplyOne ? mainData.baseSupplyOne.supplyZhName : '' }}</p>
      </div>

      <div class="remarkDiv" style="margin-left: 120px; margin-top: -30px">
        <p>备注：</p>
        <p>1、如货权受让方需提货出库，则出库费用由货权受让方承担；</p>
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
      totalNum: 0,
    }
  },
  methods: {
    getDateTime(type) {
      // 获取当前日期
      let timestamp = Date.parse(new Date())
      let date = new Date(timestamp)
      if (type == 'tomorrow') {
        // 明天
        date.setDate(date.getDate() + 1)
      } else if (type == 'today') {
        // 今天
        date.setDate(date.getDate())
      }
      //获取年份
      var Y = date.getFullYear()
      //获取月份
      var M = date.getMonth() + 1 < 10 ? '0' + (date.getMonth() + 1) : date.getMonth() + 1
      //获取当日日期
      var D = date.getDate() < 10 ? '0' + date.getDate() : date.getDate()
      let todayDate = Y + '年' + M + '月' + D + '日'
      return todayDate
    },
    show(printInfo) {
      this.visible = true
      let params = {
        omNo: printInfo.omNo,
        type: 'html',
      }
      getAction('/busi/busiOm/getBusiOmPrintInfoContract', params).then((res) => {
        console.log(res)
        this.mainData = res.result
        let num = 0
        res.result.infos.map((item) => {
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
    },
  },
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
}
</style>