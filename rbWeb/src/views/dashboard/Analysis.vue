<template>
  <div>
    <!--    <file-mangement uuId="ssss"></file-mangement>-->
    <!-- <button @click="printBtn">打印</button> -->
    <!-- <print ref="print" printType="test" dataId="1" /> -->
    <WorkCenter v-if="indexStyle === 4"></WorkCenter>
    <IndexWorkbench v-if="indexStyle === 5"></IndexWorkbench>
    <OmsHome v-if="indexStyle === 6"></OmsHome>
    <WmsXX v-if="indexStyle === 7"></WmsXX>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import useAppStore from '@/stores/app'
import WorkCenter from './WorkCenter'
import FileMangement from '@/extends/FileMangement/fileMangement'
import IndexWorkbench from './IndexWorkbench'
import OmsHome from './OmsHome'
import WmsXX from './WmsXX'

// 状态管理
const appStore = useAppStore()

// 响应式数据
const indexStyle = ref(5)

// 监听系统模式变化
const updateIndexStyle = () => {
  if (appStore.systemPattern === 'OMS') {
    indexStyle.value = 6
  } else {
    indexStyle.value = 5
  }
}

// 生命周期钩子
onMounted(() => {
  updateIndexStyle()
})

// 监听系统模式变化
watch(
  () => appStore.systemPattern,
  () => {
    updateIndexStyle()
  }
)
</script>
