<template>
  <div class="main-content">
    <div class="chart-box" id="todayProductChart"></div>
  </div>
</template>

<script>
import { getAction } from '@api/manage'
export default {
  name: 'TodayProduction',
  props: {
    centerCode: {
      type: String,
      default: ''
    }
  },
  watch: {
    centerCode: {
      immediate: true,
      handler(newVal) {
        this.getList()
      }
    }
  },
  data() {
    return {
      myChart: null,
      id: '1442754260896325634',
      reportData: {},
      total: 0,
      percent: 0,
      color: ['#3985C7', '#BABBBD']
    }
  },
  methods: {
    getList() {
      getAction('/onl_cgreport_head/onlCgreportHead/queryListByParam', { id: this.id, par: this.centerCode }).then(res => {
        if (res.success) {
          this.total = res.result[0].production_quantity
          const a = res.result[0].complete_quantity
          const b = res.result[0].uncomplete_quantity
          const c = res.result[0].complete_quantity + res.result[0].uncomplete_quantity

          this.percent = (a / c * 100).toFixed(2)
          this.reportData = [
            {
              name: '已完成',
              value: a,
              itemStyle: {
                color: '#3985C7'
              }
            },
            {
              name: '未完成',
              value: b,
              itemStyle: {
                color: '#BABBBD'
              }
            }
          ]
          this.initEchart()
        } else {
          this.$message.error(this.title + ':' + res.message)
        }
      })
    },
    initEchart() {
      this.myChart = this.$echarts.init(document.getElementById('todayProductChart'))
      this.setOption()
    },
    setOption() {
      const that = this
      const option = {
        title: {
          text: this.total,
          subtext: '任务总量',
          textStyle: {
            color: '#3985C7',
            fontSize: 26
          },
          subtextStyle: {
            color: '#3985C7'
          },
          itemGap: 0,
          top: 'center',
          left: '34%',
          textAlign: 'center'
        },
        tooltip: {
          trigger: 'item'
        },
        legend: {
          top: 'center',
          right: '0',
          orient: 'vertical',
          itemGap: 50,
          formatter: function(name) {
            let num = 0
            that.reportData.forEach(item => {
              if (item.name === name) {
                num = item.value
              }
            })
            return name + ' ' + num
          }
        },
        series: [
          {
            // name: 'Access From',
            type: 'pie',
            center: ['35%', '50%'],
            radius: ['40%', '60%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 0,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: false,
                fontSize: '20',
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: this.reportData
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
