<template>
  <div class="make">
    <div class="list" v-if="PROJECT_WATERMARK == 'YES'">
      <div class="item" v-for="i in 500" :key="i">
        <span>{{ info }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
// 定义属性
const props = defineProps({
  info: {
    type: String,
    default: '全局水印'
  }
})

// 定义PROJECT_WATERMARK常量
const PROJECT_WATERMARK = 'YES'
</script>

<style lang="less">
.make {
  position: fixed;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  z-index: 9999;
  background-color: rgba(0, 0, 0, 0) !important;
  background: rgba(0, 0, 0, 0);
  pointer-events: none;
  
  .list {
    width: 250%;
    height: 450%;
    position: absolute;
    top: -50%;
    left: -50%;
    transform: rotate(-45deg);
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    pointer-events: none;
    
    .item {
      font-size: 18px;
      padding: 120px;
      pointer-events: none;
      
      span {
        color: rgba(220, 220, 220, 0.4) !important;
      }
    }
  }
}

.make * {
  background-color: rgba(0, 0, 0, 0) !important;
}
</style>
