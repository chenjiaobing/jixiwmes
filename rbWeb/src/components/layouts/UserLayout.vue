<template>
  <div class="back" v-if="PROJECT_TYPE == 'BDT' || PROJECT_TYPE == 'MG'">
    <RouteView />
  </div>
  <div id="userLayout" :class="['user-layout-wrapper', device]" v-else>
    <div class="container" :style="setBgColor()">
      <RouteView />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import RouteView from './RouteView.vue'
import useAppStore from '@/stores/app'

const appStore = useAppStore()

// 获取设备类型
const device = computed(() => appStore.device)

// 设置背景颜色
const setBgColor = () => {
  return { background: '#f0f2f5 url(' + appStore.logoImg + ') no-repeat 50%' }
}

// 组件挂载时添加类名
onMounted(() => {
  document.body.classList.add('userLayout')
})

// 组件卸载时移除类名
onUnmounted(() => {
  document.body.classList.remove('userLayout')
})
</script>

<style lang="less">
.back{
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(270deg, #1AE4CC 0%, #5D5FEF 100%);
  .main {
          background: #FFFFFF;
          box-shadow: 4px 4px 40px rgba(0, 0, 0, 0.3);
          border-radius: 40px;
          overflow: hidden;
        }
}

  #userLayout.user-layout-wrapper {
    height: 100%;

    &.mobile {
      .container {
        .main {
          max-width: 368px;
          width: 98%;
        }
      }
    }

    .container {
      width: 100%;
      min-height: 100%;
      background: #f0f2f5  no-repeat 50%;
      background-size: 100%;
      padding: 110px 0 144px;
      position: relative;

      a {
        text-decoration: none;
      }

      .top {
        text-align: center;

        .header {
          height: 44px;
          line-height: 44px;

          .badge {
            position: absolute;
            display: inline-block;
            line-height: 1;
            vertical-align: middle;
            margin-left: -12px;
            margin-top: -10px;
            opacity: 0.8;
          }

          .logo {
            height: 44px;
            vertical-align: top;
            margin-right: 16px;
            border-style: none;
          }

          .title {
            font-size: 33px;
            color: rgba(0, 0, 0, .85);
            font-family: "Chinese Quote", -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Helvetica Neue", Helvetica, Arial, sans-serif, "Apple Color Emoji", "Segoe UI Emoji", "Segoe UI Symbol";
            font-weight: 600;
            position: relative;
            top: 2px;
          }
        }
        .desc {
          font-size: 14px;
          color: rgba(0, 0, 0, 0.45);
          margin-top: 12px;
          margin-bottom: 40px;
        }
      }

      .main {
        min-width: 260px;
        width: 368px;
        position: fixed;
        right: 15%;
        top: 30%;
      }

      .footer {
        position: absolute;
        width: 100%;
        bottom: 0;
        padding: 0 16px;
        margin: 48px 0 24px;
        text-align: center;

        .links {
          margin-bottom: 8px;
          font-size: 14px;
          a {
            color: rgba(0, 0, 0, 0.45);
            transition: all 0.3s;
            &:not(:last-child) {
              margin-right: 40px;
            }
          }
        }
        .copyright {
          color: rgba(0, 0, 0, 0.45);
          font-size: 14px;
        }
      }
    }
  }
</style>
