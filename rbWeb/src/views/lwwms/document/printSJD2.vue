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
    :cancelText="$t('关闭') "
  >
    <div class="print" ref="print" id="printContent">
      <div v-if="visible" v-for="(item,v) in Array.prototype.reverse.call(infoDatas)" :key="v"  style="page-break-after:always">
        <h2>采购产品送检单</h2>
        <div class="headerContent">
          <div class="Content">
            <vue-qr
              :text="mainData.ordercode"
              style="height: 50px; width: 50px"
              :margin="0"
              ondragstart="return false;"
            ></vue-qr>
          </div>
          <div>
          </div>
          <div class="Content2">
            <div>Q.GN-CG-D-01-2020</div>
          </div>
        </div>
        <div class="headerContent">
          <div>
            <div>供应商：{{ mainData.lifnrname }}</div>
          </div>
          <div>
            <div>到货日期：
              {{ today }}
            </div>
          </div>
          <!--        <div>-->
          <!--          <div>供应商代码：{{ mainData.lifnr }}</div>-->
          <!--        </div>-->
          <div>
            <div>单据号：{{ mainData.ordercode }}</div>
          </div>
          <!--        <div>-->
          <!--          <vue-qr-->
          <!--            :text='mainData.ordercode'-->
          <!--            style='height: 90px; width: 90px'-->
          <!--            :margin='0'-->
          <!--            ondragstart='return false;'-->
          <!--          ></vue-qr>-->
          <!--        </div>-->
        </div>
        <table class="table" >
          <tr class="tableHeader">
            <!--          <td width='60px'>序号</td>-->
            <td>存货编码</td>
            <td>货物名称</td>
            <!--          <td>规格型号</td>-->
            <td>单位</td>
            <td>数量</td>
            <td>批号</td>
            <td>厂家批号</td>
            <!--          <td>二维码编码</td>-->
            <!--          <td>箱号</td>-->
            <!--          <td>采购订单号</td>-->
          </tr>
          <tr>
            <!--          <td width='60px'>{{ v + 1 }}</td>-->
            <td>{{ item.matnr }}</td>
            <td>{{ item.maktx }}</td>
            <!--          <td>{{item.scft}}</td>-->
            <td>{{ item.meins }}</td>
            <td>{{ item.menge }}</td>
            <td>{{ item.charg }}</td>
            <td>{{ item.procharg }}</td>

            <!--          <td>{{ item.qrcode }}</td>-->
            <!--          <td>{{ item.boxno }}</td>-->
            <!--          <td>{{ item.ebeln }}</td>-->
          </tr>
        </table>
        <br>
        <div class="headerContent">
          <div>
            <div>⬜︎新品送样</div>
          </div>
          <div>
            <div>⬜︎整改送样</div>
          </div>
          <div>
            <div>⬜︎小批验证</div>
          </div>
          <div>
            <div>☑︎正常批量</div>
          </div>
          <div>
            <div>⬜︎五菱调拨</div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
        </div>
        <div class="headerContent">
          <div>
            <div>
              抽样：外观&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp只：尺寸&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp只，性能&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp只
            </div>
          </div>
        </div>
        <div class="headerContent">
          <div>
            <div>检验结果:</div>
          </div>
        </div>
        <div class="headerContent">
          <div>
            <div>是否合格供应商：⬜︎是&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp⬜︎否
            </div>
          </div>
        </div>
        <div class="headerContent">
          <div>
            <div>来货报告：⬜︎符合&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp⬜︎不符合
            </div>
          </div>
          <div>
            <div>外观检验：⬜︎合格&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp⬜︎不合格
            </div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
        </div>
        <div class="headerContent">
          <div>
            <div>尺寸检验：⬜︎合格&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp⬜︎不合格&nbsp&nbsp</div>
          </div>
          <div>
            <div>性能检验：⬜︎合格&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp⬜︎不合格，项目：</div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
        </div>
        <div class="headerContent">
          <div>
            <div>判定结果:</div>
          </div>
        </div>
        <div class="headerContent">
          <div>
            <div>不合格具体描述:</div>
          </div>
        </div>
        <div class="headerContent">
          <div>
            <div>送检人:</div>
          </div>
          <div>
            <div>&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp检验人：</div>
          </div>
          <div>
            <div>&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp
              年&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp
              月&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp
              日</div>
          </div>
          <div>
            <div><span></span></div>
          </div>
          <div>
            <div><span></span></div>
          </div>
        </div>
        <br>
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
  name: 'PrintSJD',
  data() {
    return {
      title: '',
      visible: false,
      disableSubmit: false,
      // dataArray:[],
      infoDatas: [],
      mainData: {},
      today: ''
    }
  },
  mounted() {
    this.today = this.getCurrentDate()
  },
  methods: {
    getCurrentDate() {
      const now = new Date()
      const year = now.getFullYear()
      const month = now.getMonth() + 1
      const day = now.getDate()
      return year + '-' + month + '-' + day
    },
    show(v) {
      this.visible = true
      console.log(v, '----')
      // this.dataArray = v
      this.mainData = v
      // this.$nextTick(() => {
      //   this.$refs.realForm.edit(record)
      // })

      console.log(v.list, '----')
      this.infoDatas = v.list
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
<style lang='less' scoped>
.headerContent {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}
.Content {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}
.Content2 {
  display: flex;
  justify-content: space-between;
  margin-top: 30px;
}

div {
  font-size: 18px;
  //font-family: Microsoft YaHei-Bold, Microsoft YaHei;
  font-weight: bold;
  // color: #47494c;
  margin:-5px 0px 0px 0px;
  //font-family: 宋体;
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
    //font-size: 14px;
    //font-weight: 400;
    height: 40px;

    //font-size: 25px;
    //font-family: 宋体;
    font-weight: bold;
    // color: #47494c;
    margin: 0;
  }
}

.print {
  h2 {
    text-align: center;
    font-size: 25px;
    //font-family: Microsoft YaHei-Bold, Microsoft YaHei;
    font-weight: bold;
    //font-family: 宋体;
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
