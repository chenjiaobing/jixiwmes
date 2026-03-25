<template>
  <div class="OmsHome">
    <div class="OmsHome_Itme">
      <a-row :gutter="16">
        <!-- 头部左侧 -->
        <a-col :span="5">
          <a-card :bordered="false" :hoverable="true">
            <div class="user">
              <div>
                <!-- {{ userInfo.username }} -->
                <h2>{{ $t('welcome') }}，</h2>
                <h2>{{ nickname() }}</h2>
                <p>{{ curDate }}</p>
              </div>
              <!-- <img :src="getAvatar(avatar())" alt /> -->
            </div>
          </a-card>
        </a-col>
        <!-- 头部右侧 -->
        <a-col :span="18">
          <a-card :bordered="false" :hoverable="true">
            <h2>Order Data
              <date-select :options="options" :values="values" @changeOption="changeValue" style="float: right"></date-select>
            </h2>
            <div class="dataTitle dataT">
              <span>Total Orders</span>
              <span>Inbound Total</span>
              <span>Outbound Total</span>
              <span>Total Returns</span>
            </div>
            <div class="dataTitle orderNumber">
              <span>500</span>
              <span>300</span>
              <span>235</span>
              <span>5</span>
            </div>
          </a-card>
        </a-col>
      </a-row>
    </div>
    <div class="OmsHome_Itme">
      <a-row :gutter="16">
        <!-- 中间左侧 -->
        <a-col :span="5">
          <a-card :bordered="false" :hoverable="true">
            <div>
              <h2>Platform Order Data</h2>
              <div class="plaform_context">
                <date-select :options="options" :values="values" @changeOption="changeValue" style="margin:20px 0 10px 0"></date-select>
                <div v-for="(item,index) in plaformData" :key="index">
                  <p>{{ item.tit }}</p>
                  <a-progress :percent="item.num" />
                </div>
              </div>
            </div>
          </a-card>
        </a-col>
        <!-- 中间图表 -->
        <a-col :span="13">
          <a-card :bordered="false" :hoverable="true">
            <div>
              <h2>Seven-Day Order Data
                <date-select :options="options" :values="values" @changeOption="changeValue" style="float: right"></date-select>
              </h2>
            </div>
            <div class="echart" id="mychart" :style="myChartStyle"></div>
          </a-card>
        </a-col>
        <!-- 中间右侧 -->
        <a-col :span="5">
          <div class="Goods">
            <a-card :bordered="false" :hoverable="true" >
              <p>Goods Shipped Today</p>
              <h2>111</h2>
            </a-card>
            <a-card :bordered="false" :hoverable="true">
              <p>Goods Shipped Today</p>
              <h2>111</h2>
            </a-card>
            <a-card :bordered="false" :hoverable="true">
              <p>Goods Shipped Today</p>
              <h2>111</h2>
            </a-card>
          </div>
        </a-col>
      </a-row>
    </div>
    <div class="OmsHome_Itme">
      <a-row :gutter="16">
        <a-col :span="5">
          <a-card :bordered="false" :hoverable="true">
            <div>
              <h2>Regional Order Data</h2>
              <date-select :options="options" :values="values" @changeOption="changeValue" style="margin:10px 0"></date-select>
              <div class="regional">
                <span>Los Angeles</span>
                <span>150</span>
              </div>
              <div class="regional">
                <span>Los Angeles</span>
                <span>150</span>
              </div>
              <div class="regional">
                <span>Los Angeles</span>
                <span>150</span>
              </div>
              <div class="regional">
                <span>Los Angeles</span>
                <span>150</span>
              </div>
            </div>
          </a-card>
        </a-col>
        <a-col :span="18">
          <a-card :bordered="false" :hoverable="true">
            <div>
              <h2>Best Seller Info
                <date-select :options="options" :values="values" @changeOption="changeValue" style="margin:13px 0"></date-select>
              </h2>
              <div class="info_content">
                <div class="info_detail">
                  <span class="red">#1</span>
                  <span>SKU: BL001</span>
                  <span>Product Name: Bumper</span>
                  <span>Best Selling Region: Los Angeles</span>
                  <span>Best Selling Platform: Shopify</span>
                  <span>No. Sold: 8000</span>
                </div>
                <div class="info_detail">
                  <span class="red">#2</span>
                  <span>SKU: BL001</span>
                  <span>Product Name: Bumper</span>
                  <span>Best Selling Region: Los Angeles</span>
                  <span>Best Selling Platform: Shopify</span>
                  <span>No. Sold: 8000</span>
                </div>
                <div class="info_detail">
                  <span class="red">#3</span>
                  <span>SKU: BL001</span>
                  <span>Product Name: Bumper</span>
                  <span>Best Selling Region: Los Angeles</span>
                  <span>Best Selling Platform: Shopify</span>
                  <span>No. Sold: 8000</span>
                </div>
              </div>
            </div>
          </a-card>
        </a-col>
      </a-row>
    </div>
  </div>
</template>

<script>
import { mapActions, mapGetters, mapState } from 'vuex'
import { getFileAccessHttpUrl, getAction } from '@/api/manage'
import { parseTime } from '@/utils/index'
import moment from 'dayjs'
import dateSelect from './component/dateSelect.vue'
import * as echarts from 'echarts'
export default {
  name: 'OmsHome',
  components: { dateSelect },
  data() {
    return {
      myLineChart: null,
      myColumnarChart: null,
      dataObj: {},
      userName: {},
      curDate: parseTime(new Date().getTime()), // 当前日期 yyyy-MM-dd 格式
      plaformData: [{
        tit: 'Amazon',
        num: 10
      }, {
        tit: 'eBay',
        num: 60
      }, {
        tit: 'Shopify',
        num: 30
      }, {
        tit: 'Walmart',
        num: 50
      }],
      xData: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'], // 横坐标
      yData: [23, 24, 18, 25, 27, 28, 25], // 数据
      myChartStyle: { float: 'left', width: '100%', height: '400px' }, // 图表样式
        options: [{
            label: 'lucy',
            value: 1
        }, {
            label: 'lucy1',
            value: 2
        }, {
            label: 'lucy2',
            value: 3
        }, {
            label: 'lucy3',
            value: 4
        }],
        values: 1
    }
  },
  mounted() {
    this.initEcharts()
    this.initLineEchart()
    this.initColumnarEchart()
    this.userName = this.$store.getters.userInfo
    this.getData()
  },
  methods: {
    ...mapGetters(['nickname', 'avatar', 'userInfo']),
    changeValue(e) {
      console.log(e)
    },
    initEcharts() {
      // 基本柱状图
      const option = {
        xAxis: {
          data: this.xData,
          axisTick: {
            show: false
          }, // 刻度去除
          axisLine: { show: false }// x轴线去除
        },
        yAxis: {
          splitLine: { show: false }, // 去除网格线
          show: false// 是否显示y轴
        },
        series: [
          {
            type: 'bar', // 形状为柱状图
            data: this.yData,
            barWidth: '50%', // 柱子宽度
            itemStyle: {
                normal: {
                    // 这里设置柱形图圆角 [左上角，右上角，右下角，左下角]
                    barBorderRadius: [50, 50, 50, 50],
                    label: {
                      show: true, // 开启显示
                      position: 'top', // 在上方显示
                      textStyle: {
                        // 数值样式
                        color: '#47494C',
                        fontSize: 14,
                        fontWeight: 700
                      }
                    }

                }
            }
          }
        ]
      }
      const myChart = echarts.init(document.getElementById('mychart'))
      myChart.setOption(option)
      // 随着屏幕大小调节图表
      window.addEventListener('resize', () => {
        myChart.resize()
      })
    },
    // ...mapGetters(['avatar']),
    getAvatar(e) {
      return getFileAccessHttpUrl(e)
    },
    getData() {
      const obj = {}
      getAction('/jeeoms/omsFrontPage/queryOmsConfigNum').then((res) => {
        if (res.success) {
          res.result.map((item, index) => {
            obj[item.omsType] = item
          })
          this.dataObj = obj
          this.dataObj3()
          this.dataObj6()
        }
      })
    },
    dataObj3() {
      const arr1 = []
      const arr2 = []
      const List = this.dataObj[3].omsFrontPageDetailList
      List.map((item) => {
        arr1.push(item.query01)
        arr2.push(item.query02)
      })
      this.dataObj[3].arr1 = arr1
      this.dataObj[3].arr2 = arr2
      this.setLineOption()
    },
    dataObj6() {
      const arr1 = []
      const arr2 = []
      const List = this.dataObj[6].omsFrontPageDetailList
      List.map((item) => {
        arr1.push(item.query01)
        arr2.push(item.query02)
      })
      this.dataObj[6].arr1 = arr1
      this.dataObj[6].arr2 = arr2
      this.setColumnarOption()
    },
    initLineEchart() {
      this.myLineChart = this.$echarts.init(document.getElementById('machineChart'))
    },
    initColumnarEchart() {
      this.myColumnarChart = this.$echarts.init(document.getElementById('ColumnarEchart'))
    },
    setLineOption() {
      const that = this
      const option = {
        xAxis: {
          type: 'category',
          data: this.dataObj[3].arr2
          // data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']
        },
        yAxis: {
          type: 'value'
        },
        grid: {
          left: '3%',
          right: '3%',
          bottom: '5%',
          containLabel: true
        },
        series: [
          {
            // data: [820, 932, 901, 934, 1290, 1330, 1320],
            data: this.dataObj[3].arr1,
            type: 'line',
            smooth: true,
            lineStyle: {
              normal: {
                color: '#9155FD'
              }
            },
            itemStyle: {
              normal: {
                color: '#9155FD'
              }
            },
            areaStyle: {
              color: 'rgba(230,222,251)'
            }
          }
        ]
      }
      this.myLineChart.setOption(option)
    },
    setColumnarOption() {
      const that = this
      const option = {
        xAxis: {
          type: 'category',
          // data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun York'],
          data: this.dataObj[6].arr2,
          axisLabel: {
            show: true,
            interval: 0 // 使x轴上的文字显示完全
          }
        },
        yAxis: {
          type: 'value'
        },
        grid: {
          left: '3%',
          right: '3%',
          bottom: '5%',
          containLabel: true
        },
        series: [
          {
            data: this.dataObj[6].arr1,
            // data: [120, 200, 150, 80, 70, 110, 130],
            type: 'bar',
            lineStyle: {
              normal: {
                color: '#9155FD'
              }
            },
            itemStyle: {
              normal: {
                color: '#9155FD'
              }
            },
            areaStyle: {
              color: 'rgba(230,222,251)'
            }
          }
        ]
      }
      this.myColumnarChart.setOption(option)
    }
  }
}
</script>
<style lang="less">
* {
  color: #47494c;
}
::v-deep .ant-select-selection__rendered,
::v-deep .ant-select-selection-selected-value,
::v-deep svg,
::v-deep .ant-select-arrow-icon{
  background:transparent !important;
}

.OmsHome_Itme {
  padding-bottom: 20px;
  .ant-card {
    border-radius: 20px;
  }
  h2 {
    font-size: 23px;
    font-family: Microsoft YaHei-Bold, Microsoft YaHei;
    font-weight: bold;
    // color: #47494c;
    margin: 0;
  }
  p {
    margin: 0;
  }
  .user {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 0;
    p {
      font-size: 20px;
      font-family: Microsoft YaHei-Regular, Microsoft YaHei;
      font-weight: 400;
      // color: #47494c;
      margin-top: 10px;
    }

    // img {
    //   width: 108px;
    //   height: 108px;
    //   border-radius: 50%;
    // }
  }
  .dataT {
    margin: 22px 0;
  }
  .dataTitle {
    display: flex;
    flex-direction: row;
    justify-content: space-between;
    font-size: 16px;
    font-weight: 700;
  }
  .orderNumber {
    font-size: 20px;
  }
  .plaform_context{
    p{
    font-size:21px;
    font-weight: 700;
    }
  }
  .Goods{
    .ant-card:nth-child(2){
      margin:20px 0;
    }
    p{
      font-size: 13px;
      font-weight: 700;
    }
  }
  .regional{
    display:flex;
    padding:5px 10px;
        flex-direction: row;
    justify-content: space-between;
    span{
            font-size: 13px;
      font-weight: 700;
    }
  }
  .info_content{
        display: flex;
        flex-direction: row;
    justify-content: space-between;
  }
  .info_detail{
        display: flex;
    flex-direction: column;
    justify-content: space-between;
      font-weight: 700;
      span:nth-child(1){
        font-size:23px;
        margin-bottom:10px
      }
  }
  .red{
    color:red
  }
  ::v-deep .ant-select-selection{
    border-radius:20px;
    background:#737373;
  }
  ::v-deep .ant-select-selection-selected-value{
    color:#000 !important
  }

  .orderData {
    .orderData_list {
      display: flex;
      width: 100%;
      margin-top: 48px;
      .orderData_list_item {
        display: flex;
        width: 25%;
        align-items: center;
        .orderData_list_item_text {
          margin-left: 10px;
          font-size: 14px;
          font-family: Microsoft YaHei-Regular, Microsoft YaHei;
          font-weight: 400;
          color: rgba(94, 86, 105, 0.87);
          line-height: 14px;
          p {
            font-size: 18px;
            font-family: Microsoft YaHei-Bold, Microsoft YaHei;
            font-weight: bold;
            color: #403a47;
            line-height: 21px;
            margin-top: 10px;
          }
        }
      }
      img {
        width: 48px;
        height: 48px;
        border-radius: 8px 8px 8px 8px;
      }
    }
  }
  .platformData {
    .title {
      p {
        font-size: 32px;
        font-family: Microsoft YaHei-Bold, Microsoft YaHei;
        font-weight: bold;
        color: #403a47;
        line-height: 38px;
      }
    }
    .platformData_list {
      .platformData_list_item {
        width: 100%;
        height: 60px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        font-size: 14px;
        font-family: Microsoft YaHei-Regular, Microsoft YaHei;
        font-weight: 400;
        color: rgba(94, 86, 105, 0.87);
        img {
          width: 56px;
          height: 56px;
        }
        .barType {
          width: 70px;
          height: 100%;
          display: flex;
          align-items: center;
          flex-direction: column;
          justify-content: center;
          div {
            width: 70px;
            height: 8px;
            background: #c4c4c4;
            border-radius: 9px 9px 9px 9px;
            opacity: 0.8;
            overflow: hidden;
            p {
              width: 0;
              height: 8px;
              background: #9155fd;
              border-radius: 9px 9px 9px 9px;
              opacity: 1;
            }
          }
        }
      }
      width: 100%;
      max-height: 300px;
      min-height: 300px;
      // overflow: auto;
    }
  }
  .chart {
    width: 100%;
    height: 368px;
    .chart-box {
      width: 100%;
      height: 100%;
    }
  }
  .volumeOfBusiness {
    width: 100%;
    height: 77px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 18px;
    font-family: Microsoft YaHei-Regular, Microsoft YaHei;
    font-weight: 400;
    color: #000000;
    line-height: 16px;
    div {
      display: flex;
      flex-direction: column;
      justify-content: center;
      p {
        font-size: 12px;
        color: rgba(94, 86, 105, 0.4);
        margin: 5px 0;
      }
      span {
        font-size: 18px;
        font-family: Microsoft YaHei-Bold, Microsoft YaHei;
        font-weight: bold;
        color: #403a47;
        line-height: 21px;
      }
    }
    img {
      width: 40px;
      height: 40px;
      border-radius: 50%;
    }
  }

  .area {
    width: 100%;
    height: 397px;
    .chart-box {
      width: 100%;
      height: 100%;
    }
    .firstTitle {
      width: 100%;
      height: 40px;
    }
    .area_list {
      width: 100%;
      height: 357px;
      margin-top: 10px;
      overflow: auto;
      &::-webkit-scrollbar {
        width: 10px;
        background-color: pink;
      }
      .area_list_item {
        width: 100%;
        height: 30px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-top: 15px;
        .title {
          flex: 1;
          // width: 200px;
          height: 30px;
          font-size: 18px;
          text-align: left;
          line-height: 30px;
          font-family: Microsoft YaHei-Regular, Microsoft YaHei;
          color: #5e5669;
          font-weight: 600;
        }
        // .barType {
        //   width: 70px;
        //   height: 100%;
        //   display: flex;
        //   align-items: center;
        //   flex-direction: column;
        //   justify-content: center;
        //   // background-color: pink;
        //   div {
        //     width: 70px;
        //     height: 8px;
        //     background: #c4c4c4;
        //     border-radius: 9px 9px 9px 9px;
        //     opacity: 0.8;
        //     overflow: hidden;
        //     p {
        //       width: 0;
        //       height: 8px;
        //       background: #9155fd;
        //       border-radius: 9px 9px 9px 9px;
        //       opacity: 1;
        //     }
        //   }
        // }
        .quantity {
          width: 70px;
          height: 100%;
          font-size: 16px;
          font-family: Microsoft YaHei-Bold, Microsoft YaHei;
          font-weight: bold;
          color: #5e5669;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-direction: column;
          // background-color: pink;
          p {
            font-size: 14px;
            font-family: Microsoft YaHei-Regular, Microsoft YaHei;
            font-weight: 400;
            color: rgba(94, 86, 105, 0.4);
          }
        }
        .down {
          display: flex;
          align-items: center;
          justify-content: space-between;
          color: #fd4e56;
          p {
            margin-right: 5px;
            width: 0;
            height: 0;
            border-left: 4px solid transparent;
            border-right: 4px solid transparent;
            border-top: 7px solid red;
          }
        }
        .up {
          display: flex;
          align-items: center;
          justify-content: space-between;
          color: #5bc824;
          p {
            margin-right: 5px;
            width: 0;
            height: 0;
            border-left: 4px solid transparent;
            border-right: 4px solid transparent;
            border-bottom: 7px solid #5bc824;
          }
        }
      }
    }
  }
}
</style>
