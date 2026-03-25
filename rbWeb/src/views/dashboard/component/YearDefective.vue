<template>
  <div class="main-content">
    <div class="chart-box" id="yearChart"></div>
  </div>
</template>

<script>
import { getAction } from '@api/manage'

export default {
  name: 'YearDefective',
  props: {
    centerCode: {
      type: String,
      default: ''
    }
  },
  watch: {
    centerCode: {
      // immediate:true,
      handler(newVal) {
        this.getList()
      }
    }
  },
  data() {
    return {
      myChart: null,
      id: '1452956501133615106',
      xAxisData: [],
      serierData: [],
      color: ['#1F7EC2', '#16A3AD', '#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc']
    }
  },
  methods: {
    getList() {
      getAction('/onl_cgreport_head/onlCgreportHead/queryListByParam', { id: this.id, par: this.centerCode }).then(res => {
        if (res.success) {
          res.result.forEach(item => {
            this.xAxisData.push(item.day + '日')
            if (item.shoud_end === 0) {
              this.serierData.push(0)
            } else {
              this.serierData.push(Number((item.has_end / item.shoud_end).toFixed(2) * 100))
            }
          })
          this.initEchart()
        } else {
          this.$message.error(this.title + ':' + res.message)
        }
      })
    },
    initEchart() {
      this.myChart = this.$echarts.init(document.getElementById('yearChart'))
      this.setOption()
    },
    setOption() {
      const that = this
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            lineStyle: {
              color: '#57617B'
            }
          }
        },
        grid: {
          top: '20%',
          left: '3%',
          right: '4%',
          bottom: '0%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          axisTick: {
            show: false
          },
          axisLabel: {
            color: '#666666'
          },
          axisLine: {
            lineStyle: {
              color: '#BABBBD',
              opacity: 0.1
            }
          },
          data: that.xAxisData
        },
        yAxis: [{
          type: 'value',
          name: '%',
          axisTick: {
            show: false
          },
          axisLine: {
            show: true,
            lineStyle: {
              color: '#BABBBD',
              opacity: 0.1
            }
          },
          axisLabel: {
            color: '#666666',
            margin: 10,
            textStyle: {
              fontSize: 14
            }
          },
          splitLine: {
            show: false,
            lineStyle: {
              color: '#57617B'
            }
          }
        }],
        series: [
          {
            name: '完工率',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 5,
            showSymbol: false,
            lineStyle: {
              normal: {
                width: 1
              }
            },
            areaStyle: {
              normal: {
                color: new this.$echarts.graphic.LinearGradient(0, 0, 0, 1, [{
                  offset: 0,
                  color: '#6190E8'
                }, {
                  offset: 1,
                  color: '#f2fcfe'
                }], false),
                // shadowColor: 'rgba(0, 0, 0, 0.1)',
                shadowBlur: 10
              }
            },
            itemStyle: {
              normal: {
                color: '#6190E8',
                borderColor: '#f2fcfe',
                borderWidth: 12
              }
            },
            data: that.serierData
          }
        ]
      }
      this.myChart.setOption(option)
    }
  }
}
</script>

<style scoped lang="less">
.main-content {
  flex: 1;
  padding: 5px 5px;
  box-sizing: border-box;

  .chart-box {
    width: 100%;
    height: 100%;
  }
}

</style>
