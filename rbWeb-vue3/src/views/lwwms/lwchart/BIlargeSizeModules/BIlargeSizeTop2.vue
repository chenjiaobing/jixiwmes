<template>
  <a-spin :spinning="loading" class="content">
    <div class="title"> 在库推移 </div>
    <div class="content_body">
      <div class="" id="sxtop22" style="overflow: hidden;">
        <div id="sxtop2" style="  width: 100%;  height: 100%;"></div>
      </div>
      <div class="right">
        <div
          :style="{ color: itemKey == 'PMZ' ? 'rgb(253,243,91)' : 'rgb(90,96,116)', borderColor: itemKey == 'PMZ' ? 'rgb(253,243,91)' : 'rgb(90,96,116)' }"
          @click="itemKey = 'PMZ'">
          材料 <sapn class="sanjiaoxing" style="background:rgb(253,243,91)" v-show="itemKey == 'PMZ'"></sapn>
        </div>
        <div
          :style="{ color: itemKey == 'PMC' ? 'rgb(29,223,214)' : 'rgb(90,96,116)', borderColor: itemKey == 'PMC' ? 'rgb(29,223,214)' : 'rgb(90,96,116)' }"
          @click="itemKey = 'PMC'">
          成品
          <sapn class="sanjiaoxing" style="background:rgb(29,223,214)" v-show="itemKey == 'PMC'"></sapn>
        </div>
        <div
          :style="{ color: itemKey == 'PMP' ? 'rgb(105,152,62)' : 'rgb(90,96,116)', borderColor: itemKey == 'PMP' ? 'rgb(105,152,62)' : 'rgb(90,96,116)' }"
          @click="itemKey = 'PMP'">
          半成品 <sapn class="sanjiaoxing" style="background:rgb(105,152,62)" v-show="itemKey == 'PMP'"></sapn>
        </div>
      </div>
    </div>
  </a-spin>
</template>

<script>
import { getAction } from '@/api/manage'
import * as echart from 'echarts';
import moment from 'moment';
export default {
  name: 'BIlargeSizeTop2',
  components: {},
  data() {
    return {
      myChart: null,
      itemKey: 'PMZ',
      data: [],
      data1: [],
      data2: [],
      loading: false,
      width: 0,
      height: 0,
      maxWidth: 0,
      maxHeight: 0,
      isMax: 0
    }
  },
  watch: {
    itemKey(N, V) {
      this.init()
    }
  },
  created() {
  },
  mounted() {
    // this.init()
  },
  methods: {
    init(e) {
      if (e != 1) {
        this.loading = true
      }
      let arr3 = []
      let daysInMonth = moment().daysInMonth()
      for (let index = 0; index < daysInMonth; index++) {
        arr3.push({ query01: index + 1, query02: moment().date(index + 1).format('YYYY-MM-DD') })
      }
      //本月第一天
      let start = moment().startOf('month').format('YYYY-MM-DD'); //2020-12-01
      //本月最后一天
      let end = moment().endOf('month').format('YYYY-MM-DD'); //2020-12-31
      getAction('/base/lwpdaGapi/getList', { query02: this.itemKey, query03: start, query04: end, listType: 'bitop02' }).then((res) => {
        this.loading = false
        if (res.success && res.result.records.length != 0) {
          arr3.map((item, index) => {
            res.result.records.map(v => {
              if (item.query02 == v.query02) {
                item.query03 = v.query01
              }
            })
          })
          let arr1 = []
          let arr2 = []
          arr3.map(item => {
            arr1.push(item.query01)
            arr2.push(item.query03 ? item.query03 : 0)
          })
          console.log(arr3, arr1, arr2);
          this.data = arr1
          this.data2 = arr2
          this.init2(arr1, arr2)
        } else {
          let arr1 = []
          let arr2 = []
          for (let index = 0; index < daysInMonth; index++) {
            arr1.push(index + 1)
            arr2.push(0)
          }
          this.data = arr1
          this.data2 = arr2
          this.init2(arr1, arr2)
          this.$message.error(this.$t('查询不到数据'))
        }
      })
    },
    zhixingdonghua(W, H) {
      if (this.myChart) {
        let option = this.myChart.getOption();
        this.myChart.clear();
        this.$nextTick(() => {
          let width = 0
          let height = 0
          let that = this
          setTimeout(() => {
            var chartContainer = document.getElementById('sxtop22');
            width = chartContainer.clientWidth;
            height = chartContainer.clientHeight;
            that.myChart.setOption(option);
            that.myChart.resize({
              width: width,
              height: height
            });
            that.loading = false
          }, 600);
        })
      }
    },
    donghua() {
      let option = this.myChart.getOption();
      this.myChart.clear();
      this.myChart.setOption(option);
    },
    init2(datatitle, data) {
      var chartDom = document.getElementById('sxtop2');
      this.width = chartDom.clientWidth;
      this.height = chartDom.clientHeight;
      this.myChart = echart.init(chartDom);
      let jt = moment().date();
      let zt = moment().subtract(1, 'days').date();
      var option;
      option = {
        color: ['rgb(33,81,163)'], // 设置柱子颜色
        grid: {
          left: '10%',   // 设置图表左边距
          right: '2%',  // 设置图表右边距
          top: '10%',    // 设置图表上边距
          bottom: '12%'  // 设置图表下边距
        },
        xAxis: {
          type: 'category',
          data: datatitle,
          axisLine: { // 设置X轴线颜色
            lineStyle: {
              color: 'rgb(22,32,62)' // X轴线颜色
            }
          },
          axisLabel: { // 设置X轴文字样式
            color: 'rgb(255,255,255)' // X轴文字颜色
          },
          axisTick: { // 去除X轴刻度线
            show: false
          }
        },
        yAxis: {
          type: 'value',
          axisLine: { // 设置Y轴线颜色
            lineStyle: {
              color: 'rgb(22,32,62)' // Y轴线颜色
            }
          },
          splitLine: { // 设置分割线样式
            lineStyle: {
              color: ['rgb(22,32,62)'], // 分割线颜色
            }
          },
          axisLabel: { // 设置Y轴文字样式
            color: 'rgb(255,255,255)' // Y轴文字颜色
          }
        },
        series: [
          {
            data: data,
            type: 'bar',
            barWidth: '40%', // 设置柱子宽度
            label: { // 设置柱子上的文字样式
              show: false,
              position: 'top', // 文字显示在柱子顶部
              color: "#fff"
            },
            itemStyle: { // 添加这一段来设置柱子的样式
              color: new echart.graphic.LinearGradient(0, 0, 0, 1, [ // 渐变色的定义
                { offset: 0, color: 'rgb(96,1,254)' }, // 渐变起始颜色
                { offset: 1, color: 'rgb(188,1,254)' }   // 渐变结束颜色
              ])
            }
          },
          {
            name: 'Line Chart',
            type: 'line',
            data: data,
            smooth: false, // 是否平滑曲线
            lineStyle: {
              width: 2, // 线宽
            },
            // 使用visualMap控制颜色，因此不需要直接指定颜色
            color: 'rgb(120,107,160)',
            label: { // 设置折线上的文字样式
              show: true, // 显示数值
              position: 'top', // 文字显示在折线顶部
              color: "#fff",
              formatter: function (params) {
                if (params.dataIndex == (jt -1) || params.dataIndex == (zt -1) ) {
                  return Number(params.value) ;
                } else {
                  return '';
                }
              }
            },
          }
        ]
      };

      option && this.myChart.setOption(option);
    }
  }
}
</script>
<style scoped lang="less">
.content {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 300;

  .title {
    margin: 5px auto 0;
    width: 45%;
    height: 40px;
    background-image: url('../../../../assets/Bi/title.png');
    background-size: 100% 100%;
    background-position: center;
    background-repeat: no-repeat;
    text-align: center;
    line-height: 40px;
    font-size: 24px;
    font-weight: 500;
    color: rgb(57, 214, 254);
  }

  .content_body {
    display: flex;
    color: rgb(57, 214, 254);
    flex: 1;
    height: calc(100% - 60px);

    #sxtop22 {
      width: 85%;
      height: 100%;
    }

    .right {
      width: 15%;
      height: 100%;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: space-around;

      p {
        margin: 0;
      }

      div {
        width: 100%;
        height: 25%;
        margin-right: 20px;
        padding: 15px;
        display: flex;
        align-items: center;
        justify-content: center;
        border: 1px solid rgb(20, 102, 161);
        background: rgb(8, 23, 50);
        font-size: 20px;
        cursor: pointer;
        position: relative;

        .sanjiaoxing {
          width: 10px;
          height: 10px;
          clip-path: polygon(0 100%, 0 100%, 100% 100%, 100% 0);
          display: block;
          position: absolute;
          bottom: 5px;
          right: 5px;
        }
      }
    }
  }
}

/deep/ .ant-spin-nested-loading {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

/deep/ .ant-spin-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}
</style>

