<template>
  <div class="main-content">
    <div class="chart-box" id="recentChart"></div>
  </div>
</template>

<script>
import { getAction } from '@api/manage'
export default {
  name: 'RecentDayData',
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
      id: '1442700444582813698',
      reportData: [],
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
            this.xAxisData.push(item.days)
            this.serierData.push(item.num)
          })
          this.initEchart()
        } else {
          this.$message.error(this.title + ':' + res.message)
        }
      })
    },
    initEchart() {
      this.myChart = this.$echarts.init(document.getElementById('recentChart'))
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
          right: '10%',
          bottom: '0%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: that.xAxisData,
          axisTick: {
            show: false
          },
          axisLabel: {
            color: '#666666'
          },
          axisLine: {
            lineStyle: {
              color: '#BABBBD',
              opacity: 0.5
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
            name: '成品数量',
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
              borderRadius: [5, 5, 0, 0],
              color: '#3DA8FF'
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
