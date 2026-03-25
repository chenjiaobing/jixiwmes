<template>
  <div class="main-content">
    <div class="chart-box" id="yearSubChart"></div>
  </div>
</template>

<script>
import { getAction } from '@api/manage'

export default {
  name: 'YearSubmitData',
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
      id: '1452913622277283842',
      xAxisData: [],
      serierData: [],
      color: ['#1F7EC2', '#16A3AD', '#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc']
    }
  },
  methods: {
    getList() {
      getAction('/onl_cgreport_head/onlCgreportHead/queryListByCond', { id: this.id, par: this.centerCode }).then(res => {
        if (res.success) {
          res.result.forEach(item => {
            this.xAxisData.push(item.machine_name)
            this.serierData.push((item.total / 3600).toFixed(1))
          })
          this.initEchart()
        } else {
          this.$message.error(this.title + ':' + res.message)
        }
      })
    },
    initEchart() {
      this.myChart = this.$echarts.init(document.getElementById('yearSubChart'))
      this.setOption()
    },
    setOption() {
      const that = this
      const option = {
        color: this.color,
        grid: {
          top: '15%',
          left: '3%',
          right: '10%',
          bottom: '0%',
          containLabel: true
        },
        // legend: {
        //   data: ['良品', '来料不良品'],
        //   textStyle: {
        //     color: "#fff"
        //   },
        //   itemGap: 20
        // },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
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
          name: '小时',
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
            name: '总耗时',
            data: that.serierData,
            type: 'bar',
            stack: 'total',
            barWidth: 14, // 柱子宽度
            label: {
              show: true,
              position: 'top',
              fontSize: 14
              // color: '#56DAFD'
            },
            itemStyle: {
              borderRadius: [5, 5, 0, 0]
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
  padding: 5px 5px;
  box-sizing: border-box;

  .chart-box {
    width: 100%;
    height: 100%;
  }
}

</style>
