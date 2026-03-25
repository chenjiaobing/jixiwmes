<template>
  <div class="main-content">
    <div class="chart-box" id="orderChart"></div>
  </div>
</template>

<script>
import { getAction } from '@api/manage'

export default {
  name: 'PlanBoard',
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
      id: '1452593304235364354',
      reportData: [],
      level: {
        二级: 'level-two',
        一级: 'level-one',
        正常: 'level-normal'
      },
      status: {
        生产中: 'order-status',
        准备中: 'order-status-normal',
        已完工: 'order-status-normal'
      },
      style: {
        未超期: '#05CC25',
        '超期0-3天': '#F49E01',
        '超期3-7天': '#BF2D62',
        超期7天以上: '#9700ED'
      },
      color: ['#F49E01', '#9700ED', '#BF2D62', '#05CC25', '#34F2FF', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc']
    }
  },
  methods: {
    getList() {
      getAction('/onl_cgreport_head/onlCgreportHead/queryListByParam', { id: this.id, par: this.centerCode }).then(res => {
        if (res.success) {
          this.reportData = res.result
          this.reportData.forEach(item => {
            item.itemStyle = {
              color: this.style[item.name]
            }
          })
          this.initEchart()
        } else {
          this.$message.error(this.title + ':' + res.message)
        }
      })
    },
    initEchart() {
      this.myChart = this.$echarts.init(document.getElementById('orderChart'))
      this.setOption()
    },
    setOption() {
      const that = this
      const option = {
        grid: {
          top: '4%',
          left: '3%',
          right: '10%',
          bottom: '0%',
          containLabel: true
        },
        legend: {
          top: 'center',
          right: '0',
          orient: 'vertical',
          itemGap: 50,
          formatter: function(name) {
            // 获取legend显示内容
            const data = option.series[0].data
            let total = 0
            let tarValue = 0
            for (let i = 0, l = data.length; i < l; i++) {
              total += data[i].value
              if (data[i].name == name) {
                tarValue = data[i].value
              }
            }
            const p = (tarValue / total * 100).toFixed(2)
            return name + ' ' + ' ' + p + '%'
          }
        },
        tooltip: {
          trigger: 'item'
        },
        series: [
          {
            name: '工单状态',
            type: 'pie',
            center: ['25%', '50%'],
            radius: '50%',
            itemStyle: {
              normal: {
                label: {
                  show: false,
                  position: 'outside',
                  // color: '#ddd',
                  fontSize: 16,
                  formatter: function(params) {
                    return params.name + '：' + params.value + '（' + params.percent + '%' + '）'
                  }
                },
                labelLine: {
                  length: 5,
                  length2: 10,
                  show: true,
                  color: '#00ffff'
                }
              }
            },
            data: that.reportData
          }
        ]
      }
      this.myChart.setOption(option)
      this.myChart.on('click', that.eConsole)
    },
    eConsole(param) {
      // clickFunc(param.dataIndex);//执行点击效果
      this.$router.push({ path: '/mwo/MwoOrderMainList?range=' + param.name + '&centerCode=' + this.centerCode })
    },
    toPercent(num, total) {
      if (num !== 0 && total !== 0) {
        return (Math.round(num / total * 10000) / 100.00 + '%')// 小数点后两位百分比
      } else {
        return '0%'// 小数点后两位百分比
      }
    },
    setWidth(num, total) {
      const a = (num / total * 100).toFixed(0)
      return a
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
