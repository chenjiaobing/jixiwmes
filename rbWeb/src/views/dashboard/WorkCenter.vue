<template>
  <div class="container">
    <a-row :gutter="20" style="min-width: 1600px;overflow: auto;margin: 0 0">
      <a-col :span="18">
        <a-row :gutter="20">
          <a-col :span="8">
            <div class="card">
              <div class="title">本月订单生产概况</div>
              <TodayProduct :centerCode="centerCode"/>
            </div>
          </a-col>
          <a-col :span="8">
            <div class="card">
              <div class="title">未完成工单状态概况</div>
              <PlanBoard :centerCode="centerCode"/>
            </div>
          </a-col>
          <a-col :span="8">
            <div class="card">
              <div class="title">近十日工单按时完工率</div>
              <!--              <TypeQuality />-->
              <YearDefective :centerCode="centerCode"/>
            </div>
          </a-col>
        </a-row>
        <a-row style="margin-top: 20px" :gutter="20">
          <a-col :span="14">
            <a-row :gutter="20">
              <a-col :span="24">
                <div class="card" style="height: 315.5px;margin-bottom: 20px">
                  <div class="title">近十日报工数据</div>
                  <RecentDayData :centerCode="centerCode"/>
                </div>
              </a-col>
            </a-row>
            <a-row :gutter="20">
              <a-col :span="12">
                <div class="card" style="height: 315.5px;">
                  <div class="title">进行中工单不良率TOP10</div>
                  <TodayDefective :centerCode="centerCode"/>
                </div>
              </a-col>
              <a-col :span="12">
                <div class="card" style="height: 315.5px;">
                  <div class="title">本月质量原因</div>
                  <TypeQuality :centerCode="centerCode"/>
                </div>
              </a-col>
            </a-row>
          </a-col>
          <a-col :span="10">
            <div class="card" style="height: 315.5px;margin-bottom: 20px">
              <div class="title">本月关键设备开机率TOP10</div>
              <MachineTime :centerCode="centerCode"/>
            </div>
            <div class="card" style="height: 315.5px;">
              <div class="title">设备故障处理时间TOP10</div>
              <YearSubmitData :centerCode="centerCode"/>
            </div>
          </a-col>
        </a-row>
      </a-col>
      <a-col :span="6">
        <div class="card" style="height: 468px;margin-bottom: 20px">
          <div class="title">
            <div>车间今日工效TOP10</div>
            <div class="other">

              <div class="other-item" style="margin-right: 5px">
                <div class="point-red"></div>
                <span>高效</span>
              </div>

              <div class="other-item" style="margin-right: 5px">
                <div class="point-yellow"></div>
                <span>正常</span>
              </div>

              <div class="other-item" style="margin-right: 5px">
                <div class="point-white"></div>
                <span>低效</span>
              </div>

            </div>
          </div>
          <TodayEfficiency :centerCode="centerCode"/>
        </div>
        <div class="card" style="height: 468px">
          <div class="title">
            <div>车间本月工效TOP10</div>
            <div class="other">

              <div class="other-item" style="margin-right: 5px">
                <div class="point-red"></div>
                <span>高效</span>
              </div>

              <div class="other-item" style="margin-right: 5px">
                <div class="point-yellow"></div>
                <span>正常</span>
              </div>

              <div class="other-item" style="margin-right: 5px">
                <div class="point-white"></div>
                <span>低效</span>
              </div>

            </div>
          </div>
          <MonthEfficiency :centerCode="centerCode"/>
        </div>
      </a-col>
    </a-row>
  </div>
</template>

<script>
import { getAction } from '@api/manage'
import TodayProduct from './component/TodayProduct'
import TodayDefective from './component/TodayDefective'
import YearDefective from './component/YearDefective'
import MachineTime from './component/MachineTime'
import TypeQuality from './component/TypeQuality'
import RecentDayData from './component/RecentDayData'
import YearSubmitData from './component/YearSubmitData'
import PlanBoard from './component/PlanBoard'
import TodayEfficiency from './component/TodayEfficiency'
import MonthEfficiency from './component/MonthEfficiency'

export default {
  name: 'WorkCenter',
  components: {
    TodayProduct,
    TodayDefective,
    TypeQuality,
    RecentDayData,
    YearSubmitData,
    YearDefective,
    MachineTime,
    PlanBoard,
    TodayEfficiency,
    MonthEfficiency
  },
  data() {
    return {
      centerCode: ''
    }
  },
  mounted() {
    console.log('123', this.$store.getters.userInfo)
    getAction('/basic/mwoWorkCenter/queryPageListByName', {
      id: this.$store.getters.userInfo.id
    }).then(res => {
      if (res.success) {
        this.centerCode = res.result.centerCode
      }
    })
  },
  methods: {
   }
}
</script>

<style scoped lang="less">
.container {
  overflow: auto;
  .card {
    width: 100%;
    height: 286px;
    background: #FFFFFF;
    border-radius: 10px;
    padding: 15px 25px;
    display: flex;
    flex-direction: column;

    .title {
      font-size: 18px;
      font-weight: bold;
      color: #333333;
      display: flex;
      align-items: center;
      justify-content: space-between;
      .other {
        display: flex;
        align-items: center;

        .other-item {
          display: flex;
          align-items: center;
          font-size: 14px;
          font-family: SourceHanSansCN;
          color: #333333;

          .point-red {
            width: 14px;
            height: 14px;
            margin-right: 7px;
            background: #91CC75;
            border-radius: 50%;
          }

          .point-yellow {
            width: 14px;
            height: 14px;
            margin-right: 7px;
            background: #F5C053;
            border-radius: 50%;
          }

          .point-white {
            width: 14px;
            height: 14px;
            margin-right: 7px;
            background: #E61F1A;
            border-radius: 50%;
          }
        }

      }
    }

    .chart-box {
      flex: 1;
    }
  }
}

</style>
