<template>
<div>
   <a-card :bordered='false' class='stepTips' v-if="wfUrl">
      <div class="top-tips">
        <span>{{$t('操作指引')}}</span>
        <a @click='stepTipsStatus = !stepTipsStatus' style='margin-left: 30px'>
          {{ stepTipsStatus ? $t('收起') : $t('展开') }}
          <a-icon :type="stepTipsStatus ? 'up' : 'down'" />
        </a>
      </div>
      <div class='stepTipLine' v-if='stepTipsStatus'>
          <img :src="wfUrl"/>
      </div>
    </a-card>
</div> 
</template>

<script>
 import Vue from 'vue'
 import '@assets/less/TableExpand.less'

 export default {
       name:"OperateGuidance",
       props:{
            wfUrl:String
       },
       data() {
           return {
        stepTipsStatus: false,
      //   stepTips: [
      //   {
      //     text: '开始',
      //     img: 'start.png'
      //   },
      //   {
      //     text: '制定入库计划（业务组）',
      //     img: 'step1.png'
      //   },
      // ],
      color: {
        10: 'red',
        20: 'pink',
        30: 'yellow',
        40: 'violet',
        50: 'grey',
        60: 'purple',
        25: 'orange',
        35: 'orange',
        45: 'orange',
        55: 'orange',
        65: 'orange',
        70: 'green',
        80: 'green'
      }
           }

       }
 }
</script>
<style lang="less" scoped>
.stepTipLine{
  width: 1186px;
  height: 200px;
}
.stepTipLine img{
  width: 100%;
  height: 100%;
  vertical-align:bottom;
}
</style>

