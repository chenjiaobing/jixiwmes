<template>
  <div class="main-content">
    <div class="chart-box" id="typeChart"></div>
  </div>
</template>

<script>
import { getAction } from '@api/manage'

export default {
  name: 'TypeQuality',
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
      id: '1442744546150064130',
      legendData: [],
      serierData: [],
      xAxisData: [],
      myChart: null,
      color: ['#19EF3C', '#F49E01', '#BF2D62', '#34F2FF', '#9700ED', '#1F7EC2', '#16A3AD', '#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc']
    }
  },
  methods: {
    getList() {
      getAction('/onl_cgreport_head/onlCgreportHead/queryListByParam', { id: this.id, par: this.centerCode }).then(res => {
        if (res.success) {
          res.result.forEach(item => {
            this.xAxisData.push(item.bad_reason)
            this.serierData.push(item.num)
          })
          this.initEchart()
        } else {
          this.$message.error(this.title + ':' + res.message)
        }
      })
    },
    initEchart() {
      this.myChart = this.$echarts.init(document.getElementById('typeChart'))
      this.setOption()
    },
    setOption() {
      const that = this
      const option = {
        color: this.color,
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          top: '15%',
          left: '3%',
          right: '5%',
          bottom: '0%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: that.xAxisData,
          axisTick: {
            show: false
          },
          axisLine: {
            show: true,
            lineStyle: {
              color: '#BABBBD',
              opacity: 0.5
            }
          },
          axisLabel: {
            margin: 10,
            color: '#666666',
            textStyle: {
              fontSize: 14
            }
          }
        },
        yAxis: {
          type: 'value',
          name: '数量',
          axisTick: {
            show: false
          },
          axisLine: {
            show: true,
            lineStyle: {
              color: '#BABBBD',
              opacity: 0.5
            }
          },
          axisLabel: {
            margin: 10,
            color: '#666666',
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
        },
        series: [
          {
            name: '数量',
            data: that.serierData,
            type: 'bar',
            barWidth: 14, // 柱子宽度
            label: {
              show: true,
              position: 'top',
              fontSize: 14,
              color: '#666666'
            },
            itemStyle: {
              normal: {
                borderRadius: [5, 5, 0, 0],
                color: {
                  type: 'linear',
                  x: 0,
                  y: 0,
                  x2: 0,
                  y2: 1,
                  colorStops: [
                    {
                      offset: 0,
                      color: '#a574ee' // 0% 处的颜色
                    },
                    {
                      offset: 1,
                      color: '#a533ea' // 100% 处的颜色
                    }
                  ],
                  global: false // 缺省为 false
                }
              }
            }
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
  box-sizing: border-box;

  .chart-box {
    width: 100%;
    height: 100%;
  }
}

</style>
