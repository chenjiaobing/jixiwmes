<template>
  <div class="main-content">
    <div class="subs-title">
      <div class="sub-item" style="width: 10%;">排行</div>
      <div class="sub-item" style="width: 22.5%;">姓名</div>
      <div class="sub-item" style="width: 22.5%;">工效(%)</div>
      <div class="sub-item" style="width: 22.5%;">实际工时(h)</div>
      <div class="sub-item" style="width: 22.5%;">标准(h)</div>
      <!--      <div class="sub-item" style="width: 15%;">调机(分钟)</div>-->
      <!--      <div class="sub-item" style="width: 15%;">返工(分钟)</div>-->
    </div>
    <div class="top-item" v-for="(item,index) in reportData" :key="index" :style="{color:efficiency[item.efficiency]}">
      <div class="row-item" style="width: 10%;">
        <div class="top-num" :style="{background:bagColor(index),color:color(index)}">{{ index+1 }}</div>
      </div>
      <div class="row-item" style="width: 22.5%;">{{ item.person_name }}</div>
      <div class="row-item" style="width: 22.5%;">{{ item.percentage }}</div>
      <div class="row-item" style="width: 22.5%;">{{ item.actual_minute }}</div>
      <div class="row-item" style="width: 22.5%;">{{ item.standard_minute }}</div>
      <!--      <div class="row-item" style="width: 15%;">{{ item.machine_time }}</div>-->
      <!--      <div class="row-item" style="width: 15%;">{{ item.repair_time }}</div>-->
    </div>
  </div>
</template>

<script>
import { getAction } from '@api/manage'
export default {
  name: 'TodayEfficiency',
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
        getAction('/onl_cgreport_head/onlCgreportHead/getDictData?dictCode=work_efficiency_range').then(res => {
          if (res.success) {
            this.rate = res.result[0].value
            this.getList()
          }
        })
      }
    }
  },
  data() {
    return {
      id: '1442782406597156866',
      reportData: [],
      rate: '',
      efficiency: {
        高效: '#91CC75',
        正常: '#F5C053',
        低效: '#E61F1A'
      }
    }
  },
  methods: {
    getList() {
      getAction('/onl_cgreport_head/onlCgreportHead/queryListByParam', { id: this.id, rate: this.rate, par: this.centerCode }).then(res => {
        if (res.success) {
          this.reportData = res.result
        } else {
          this.$message.error(this.title + ':' + res.message)
        }
      })
    },
    bagColor(index) {
      // if (index+1 === 1){
      //   return '#FF0000'
      // }else if (index+1 === 2){
      //   return '#FF9000'
      // }else if (index+1 === 3){
      //   return '#E4E400'
      // }else{
      //   return ''
      // }
      return ''
    },
    color(index) {
      // if (index+1 < 4){
      //   return '#ffffff'
      // }else{
      //   return '#666666'
      // }
      return '#666666'
    }
  }
}
</script>

<style scoped lang="less">
.main-content {
  flex: 1;
  padding: 4px 5px 4px 5px;
  box-sizing: border-box;
  overflow-y: auto;
  .subs-title {
    display: flex;
    align-items: center;
    margin-bottom: 10px;
    .sub-item {
      text-align: center;
    }
  }
  .top-box {
    display: flex;
    flex-flow: row-reverse;
    .sub-title {
      display: flex;
      align-items: center;
      font-size: 14px;
      line-height: 14px;
      color: #333333;
      margin-right: 10px;
      .tiaoji {
        margin-right: 13px;
      }
    }
  }

  .top-item {
    display: flex;
    align-items: center;
    margin-bottom: 15px;
    .row-item {
      display: flex;
      align-items: center;
      justify-content: space-around;
      text-align: center;
      .top-num {
        width: 20px;
        height: 20px;
        line-height: 20px;
        text-align: center;
        border-radius: 50%;
        font-size: 16px;
        color: #FFFFFF;
      }
    }

    .top-name {
      font-size: 16px;
      line-height: 16px;
      color: #666666;
      margin-right: 18px;
    }
    .process-box {
      display: flex;
      align-items: center;
      .process-red {
        width: 8px;
        height: 11px;
        margin-right: 4px;
        background: #FF0000;
        border-radius: 1px;
      }
      .process-orange {
        width: 8px;
        height: 11px;
        margin-right: 4px;
        background: #FF9000;
        border-radius: 1px;
      }
      .process-blue {
        width: 8px;
        height: 11px;
        margin-right: 4px;
        background: #02D7FF;
        border-radius: 1px;
      }
      .process-gray {
        width: 8px;
        height: 11px;
        margin-right: 4px;
        background: #05183B;
        border-radius: 1px;
      }

    }
    .work-time {
      margin-left: 16px;
      margin-right: 33px;
      font-size: 16px;
      line-height: 16px;
      color: #666666;
    }
    .tiaojitime {
      font-size: 16px;
      line-height: 16px;
      margin-right: 53px;
      color: #666666;
    }
    .fangongnum {
      font-size: 16px;
      line-height: 16px;
      color: #666666;
    }
  }
}

</style>
