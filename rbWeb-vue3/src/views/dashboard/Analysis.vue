<template>
  <div>
    <!--    <file-mangement uuId="ssss"></file-mangement>-->
    <!-- <button @click="printBtn">打印</button> -->
    <!-- <print ref="print" printType="test" dataId="1" /> -->
    <WorkCenter v-if="indexStyle==4"></WorkCenter>
    <IndexWorkbench v-if="indexStyle==5"></IndexWorkbench>
    <OmsHome v-if="indexStyle==6"></OmsHome>
    <WmsXX v-if="indexStyle==7"></WmsXX>

    <!-- <a-form layout="inline" >
        <a-row :gutter="24">
          <a-col :span="12">
            <a-form-item label="省市县级联1">
              <Linkage v-if="indexStyle==5" @change="ceshi" :value="value" :linkChild="value1" :dataList="provinceData"></Linkage>
            </a-form-item>
          </a-col>
        </a-row>
    </a-form>-->
    <!--    <div style="width: 100%;text-align: right;margin-top: 20px">-->
    <!--      请选择首页样式：-->
    <!--      <a-radio-group v-model="indexStyle">-->
    <!--        <a-radio :value="1">统计图表</a-radio>-->
    <!--        <a-radio :value="2">统计图表2</a-radio>-->
    <!--        <a-radio :value="3">任务表格</a-radio>-->
    <!--      </a-radio-group>-->
    <!--    </div>-->
  </div>
</template>

<script>
import WorkCenter from './WorkCenter'
import FileMangement from '@/extends/FileMangement/fileMangement'
import IndexWorkbench from './IndexWorkbench'
import OmsHome from './OmsHome'
import WmsXX from './WmsXX'
// import print from '@/components/print/print'
import { getAction } from '@api/manage'
// import Linkage from '@/components/linkage/Linkage'

export default {
  name: 'Analysis',
  components: {
    FileMangement,
    WorkCenter,
    IndexWorkbench,
    OmsHome,
    WmsXX
    // print,
    // Linkage
  },
  data() {
    return {
      indexStyle: 5
      //   value:'1',
      //   value1:'3',
      //   provinceData: [{title:'Jiangsu',key:'1',value:'1',
      //   child: [
      //  {title:'qqqqa',key:'1',value:'1'},
      //  {title:'qqqqb',key:'2',value:'2'},
      //  {title:'qqqqc',key:'3',value:'3'},
      //   ]
      //   },
      //   {title:'shanghai',key:'2',value:'2',
      //   child: [
      //   {title:'q123a',key:'1',value:'1'},
      //   {title:'qqwe',key:'2',value:'2'},
      //   {title:'qqqq',key:'3',value:'3'},
      //   ]}],
    }
  },
  created() {},
  mounted() {
    if (this.$store.state.app.systemPattern == 'OMS') {
      this.indexStyle = 6
    }
  },
  methods: {
    // ceshi(value,value1) {
    //     console.log(value,value1,'aoaoaoaoaoa')
    // },
    printBtn() {
      this.$refs.print.show()
    }
  }
}
</script>
