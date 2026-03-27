<template>
  <a-spin :spinning="loading" class="content">
    <div class="title">
      综合任务
    </div>
    <div class="content_body">
      <div class="content_body_title">
        <div @click="itemKey = 'PMZ'" :style="{ color: itemKey == 'PMZ' ? 'rgb(253,243,91)' : 'rgb(90,96,116)' }">
          材料 <sapn class="sanjiaoxing" style="background:rgb(253,243,91)" v-show="itemKey == 'PMZ'"></sapn>
        </div>
        <div @click="itemKey = 'PMC'" :style="{ color: itemKey == 'PMC' ? 'rgb(29,223,214)' : 'rgb(90,96,116)' }">
          成品 <sapn class="sanjiaoxing" style="background:rgb(29,223,214)" v-show="itemKey == 'PMC'"></sapn>
        </div>
        <div @click="itemKey = 'PMP'" :style="{ color: itemKey == 'PMP' ? 'rgb(105,152,62)' : 'rgb(90,96,116)' }">
          半成品 <sapn class="sanjiaoxing" style="background:rgb(105,152,62)" v-show="itemKey == 'PMP'"></sapn>
        </div>
      </div>
      <div class="content_body_chart" id="content_body_chart">
        <div class="content_body_chart_chart" id="sxBottom122" style="overflow: hidden;">
          <div id="sxBottom12" style="width: 100%;  height: 100%;"></div>
        </div>
        <div class="content_body_chart_lis">
          <p>今日计划出库总数</p>
          <p>{{ dataObj.query07 }}<span>台</span></p>
        </div>
      </div>
      <div class="content_body_chart2">
        <div class="content_body_chart_chart2">
          <a-progress type="dashboard" :percent="dataObj2.query01" :strokeWidth="10" />
          <p>已下架</p>
        </div>
        <div class="content_body_chart_chart2">
          <a-progress type="dashboard" :percent="dataObj2.query02" :strokeWidth="10" />
          <p>已归位</p>
        </div>
        <div class="content_body_chart_chart2">
          <a-progress type="dashboard" :percent="dataObj2.query03" :strokeWidth="10" />
          <p>已盘点</p>
        </div>
      </div>
      <div class="bottom_body">
        <div class="bottom_body_item">
          <div>
            <p>已下架</p>
            <p>{{ dataObj.query01 }} <span>个</span></p>
          </div>
          <div>
            <p>待下架</p>
            <p>{{ dataObj.query02 }} <span>个</span></p>
          </div>
        </div>
        <div class="bottom_body_item">
          <div>
            <p>已归位</p>
            <p>{{ dataObj.query05 }} <span>个</span></p>
          </div>
          <div>
            <p>待归位</p>
            <p>{{ dataObj.query06 }} <span>个</span></p>
          </div>
        </div>
        <div class="bottom_body_item">
          <div>
            <p>已盘点</p>
            <p>{{ dataObj.query03 }} <span>个</span></p>
          </div>
          <div>
            <p>待盘点</p>
            <p>{{ dataObj.query04 }} <span>个</span></p>
          </div>
        </div>
      </div>
    </div>
  </a-spin>
</template>

<script>
import { getAction } from '@/api/manage'
import * as echart from 'echarts';

export default {
  name: 'BIlargeSizeTopBottom12',
  components: {},
  data() {
    return {
      myChart: null,
      dataObj: {},
      dataObj2: {
        query01: 0,
        query02: 0,
        query03: 0
      },
      itemKey: "PMZ",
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
  methods: {
    animate(key, count, target, duration = 1000) {
      if (target == 0) {
        this.dataObj2[key] = target
        return
      }
      const stepTime = duration / target;
      const interval = setInterval(() => {
        count++;
        this.dataObj2[key] = count
        if (count >= target) {
          clearInterval(interval); // 达到目标后清除定时器
        }
        console.log(count, this.dataObj2);
      }, stepTime);
    },
    init(e) {
      if (e != 1) {
        this.loading = true
      }
      getAction('/base/lwpdaGapi/getList', { query02: this.itemKey, listType: 'biQuery' }).then((res) => {
        this.loading = false
        if (res.success && res.result.records.length != 0) {
          this.dataObj = res.result.records[0]
          let a = (this.dataObj.query01 / this.dataObj.query07) * 100
          let b = (this.dataObj.query05 / this.dataObj.query07) * 100
          let c = (this.dataObj.query03 / this.dataObj.query07) * 100
          if (!a || a <= 0) { a = 0 }
          if (!b || b <= 0) { b = 0 }
          if (!c || c <= 0) { c = 0 }
          this.animate('query01', 0, a, 1000)
          this.animate('query02', 0, b, 1000)
          this.animate('query03', 0, c, 1000)
          this.init2(this.dataObj.query08, this.dataObj.query09)
        }
      })
    },
    zhixingdonghua(e) {
      if (this.myChart) {
        this.loading = true
        let option = this.myChart.getOption();
        this.myChart.clear();
        this.$nextTick(()=>{
            let width = 0
            let height = 0
            let that = this
            setTimeout(() => {
                var chartContainer = document.getElementById('sxBottom122');
                width = chartContainer.clientWidth;
                height = chartContainer.clientHeight;
                that.myChart.setOption(option);
                console.log(width,height,option,chartContainer,chartContainer.offsetWidth,chartContainer.offsetHeight);
                that.myChart.resize({
                    width: width,
                    height: height
                });
                that.loading = false
            }, 300);
        })
      }
    },
    donghua() {
      if (this.myChart) {
        this.animate('query01', 0, this.dataObj2['query01'], 1000)
        this.animate('query02', 0, this.dataObj2['query02'], 1000)
        this.animate('query03', 0, this.dataObj2['query03'], 1000)
        let option = this.myChart.getOption();
        this.myChart.clear();
        this.myChart.setOption(option);
      }
    },
    init2(a, b) {
      var chartDom = document.getElementById('sxBottom12');
      this.width = chartDom.clientWidth;
      this.height = chartDom.clientHeight;
      this.myChart = echart.init(chartDom);
      let that = this
      var option;
      option = {
        grid: {
          left: '30%',   // 设置图表左边距
          right: '30%',  // 设置图表右边距
          top: '2%',    // 设置图表上边距
          bottom: '12%'  // 设置图表下边距
        },
        legend: {
          bottom: '5%', // 将标题移到底部
          left: 'center',
          textStyle: {
            color: '#ffffff' // 设置图例文本颜色为白色
          }
        },
        series: [
          {
            name: 'Access From',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            label: {
              alignTo: 'edge',
              formatter: '{name|{b}}\n{time|{c} 台}',
              minMargin: 5,
              edgeDistance: 10,
              lineHeight: 15,
              rich: {
                time: {
                  fontSize: 15,
                  lineHeight:30,
                  color: '#fff'
                },
                name: {
                  fontSize: 18,
                  lineHeight:30,
                  color: '#fff'
                }
              },
              margin: '-20%'
            },
            labelLine: {
              length: 15,
              length2: 0,
              maxSurfaceAngle: 80
            },
            labelLayout: function (params) {
              const isLeft = params.labelRect.x < that.myChart.getWidth() / 2;
              const points = params.labelLinePoints;
              // Update the end point.
              points[2][0] = isLeft
                ? params.labelRect.x
                : params.labelRect.x + params.labelRect.width;
              return {
                labelLinePoints: points
              };
            },
            data: [
              { value: a, name: '域内', itemStyle: { color: 'rgb(230,120,30)' } },
              { value: b, name: '出口', itemStyle: { color: 'rgb(47,141,205)' } },
            ]
          }
        ],
        graphic: [
          {
            type: 'text',
            left: 'center', // 文字水平居中
            top: 'center', // 文字垂直居中
            style: {
              text: '出荷总数', // 修改为你想要显示的文字
              textAlign: 'center',
              fill: '#fff', // 文字颜色
              fontSize: 12 // 文字大小
            }
          }
        ]
      };
      option && this.myChart.setOption(option);
    },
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
    flex: 1;
    margin-top: 20px;

    .content_body_title {
      width: 100%;
      height: 50px;
      display: flex;
      align-items: center;
      justify-content: flex-end;

      div {
        width: 15%;
        height: 100%;
        background-image: url('../../../../assets/Bi/CHKUANG.png');
        background-size: 100% 100%;
        background-position: center;
        background-repeat: no-repeat;
        margin-right: 20px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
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

    .content_body_chart {
      width: 100%;
      height: calc(100% - 330px);
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;

      .content_body_chart_chart {
        width: 55%;
        height: 100%;
      }

      .content_body_chart_lis {
        width: 25%;
        height: 90px;
        background-image: url('../../../../assets/Bi/CHUHEZHUANGSHU.png');
        background-size: 100% 100%;
        background-position: center;
        background-repeat: no-repeat;
        font-size: 16px;
        margin-bottom: 30px;
        padding: 0 20px;

        p {
          margin: 0;

          &:first-child {
            margin-top: 10px;
            color: rgb(165, 165, 240);
          }

          color: rgb(0, 245, 167);

          &:last-child {
            text-align: right;
            font-size: 22px;
            font-style: italic;

            span {
              font-size: 14px;
              font-style: normal;
            }

            margin-bottom: 10px;
          }
        }

      }
    }

    .content_body_chart2 {
      width: 100%;
      height: 150px;
      display: flex;
      justify-content: space-around;
      align-items: center;

      .content_body_chart_chart2 {
        width: 30%;
        height: 100%;
        display: flex;
        justify-content: center;
        align-items: center;
        position: relative;

        /deep/ .ant-progress-text {
          color: rgb(104, 189, 145);
          font-size: 24px;
        }

        p {
          width: 60px;
          height: 30px;
          border-radius: 40px;
          position: absolute;
          bottom: 0;
          left: 50%;
          transform: translateX(-50%);
          border: rgb(26, 58, 128) solid 1px;
          background: rgba(26, 58, 128, 0.1);
          color: rgb(41, 181, 230);
          line-height: 30px;
          text-align: center;
          font-weight: 600;
        }
      }
    }

    .bottom_body {
      width: 100%;
      height: 70px;
      display: flex;
      align-items: center;
      justify-content: space-around;

      .bottom_body_item {
        width: 30%;
        height: 100%;
        display: flex;
        background-image: url('../../../../assets/Bi/WENZHIXINX.png');
        background-size: 100% 100%;
        background-position: center;
        background-repeat: no-repeat;
        font-weight: 600;

        div {
          width: 50%;
          height: 100%;
          color: rgb(35, 164, 195);
          font-size: 16px;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-direction: column;

          p {
            margin: 0;
            text-align: center;
          }

          &:first-child {
            p {
              &:last-child {
                font-size: 18px;
                color: rgb(94, 170, 113);

                span {
                  font-size: 12px;
                }
              }
            }
          }

          &:last-child {
            p {
              &:last-child {
                font-size: 18px;
                color: rgb(241, 203, 79);

                span {
                  font-size: 12px;
                }
              }
            }
          }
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

