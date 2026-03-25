<template>
  <!-- , width: fixedHeader ? `calc(100% - ${sidebarOpened ? 256 : 80}px)` : '100%'  -->
  <a-layout-header
    v-if="!headerBarFixed"
    :class="[fixedHeader && 'ant-header-fixedHeader', sidebarOpened ? 'ant-header-side-opened' : 'ant-header-side-closed', ]"
    :style="{ padding: '0' }">

    <div v-if="mode === 'sidemenu'" class="header" :class="theme">
      <a-icon
        v-if="device==='mobile'"
        class="trigger"
        :type="collapsed ? 'menu-fold' : 'menu-unfold'"
        @click="toggle"></a-icon>
      <a-icon
        v-else
        class="trigger"
        :type="collapsed ? 'menu-unfold' : 'menu-fold'"
        @click="toggle"/>

      <!--      <span v-if="device === 'desktop'">欢迎进入 运营管理平台</span>-->
      <span>Base-Boot</span>

      <user-menu :theme="theme"/>
    </div>
    <!-- 顶部导航栏模式 -->
    <div v-else :class="['top-nav-header-index', theme]">
      <div class="header-index-wide">
        <div class="header-index-left" :style="topMenuStyle.headerIndexLeft">
          <logo class="top-nav-header" :show-title="device !== 'mobile'" :style="topMenuStyle.topNavHeader"/>
          <div v-if="device !== 'mobile'" :style="topMenuStyle.topSmenuStyle">
            <s-menu
              mode="horizontal"
              :menu="menus"
              :theme="theme"></s-menu>
          </div>
          <a-icon
            v-else
            class="trigger"
            :type="collapsed ? 'menu-fold' : 'menu-unfold'"
            @click="toggle"></a-icon>
        </div>
        <user-menu class="header-index-right" :theme="theme" :style="topMenuStyle.headerIndexRight"/>
      </div>
    </div>
  </a-layout-header>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import UserMenu from '../tools/UserMenu.vue'
import SMenu from '../menu/index.js'
import Logo from '../tools/Logo.vue'
import { mixin } from '@/utils/mixin.js'

// 定义属性
const props = defineProps({
  mode: {
    type: String,
    // sidemenu, topmenu
    default: 'sidemenu'
  },
  menus: {
    type: Array,
    required: true
  },
  theme: {
    type: String,
    required: false,
    default: 'dark'
  },
  collapsed: {
    type: Boolean,
    required: false,
    default: false
  },
  device: {
    type: String,
    required: false,
    default: 'desktop'
  }
})

// 定义emit事件
const emit = defineEmits(['toggle'])

// 定义响应式变量
const headerBarFixed = ref(false)
const chatStatus = ref('')

// 定义topMenuStyle
const topMenuStyle = ref({
  headerIndexLeft: {},
  topNavHeader: {},
  headerIndexRight: {},
  topSmenuStyle: {}
})

// 监听设备变化
watch(() => props.device, (newVal) => {
  if (props.mode === 'topmenu') {
    buildTopMenuStyle()
  }
})

// 监听导航栏模式变化
watch(() => props.mode, (newVal) => {
  if (newVal === 'topmenu') {
    buildTopMenuStyle()
  }
})

// 生命周期钩子
onMounted(() => {
  window.addEventListener('scroll', handleScroll)
  if (props.mode === 'topmenu') {
    buildTopMenuStyle()
  }
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})

// 方法定义
const handleScroll = () => {
  // 简化实现，移除autoHideHeader的依赖
  const scrollTop = window.pageYOffset || document.documentElement.scrollTop || document.body.scrollTop
  if (scrollTop > 100) {
    headerBarFixed.value = true
  } else {
    headerBarFixed.value = false
  }
}

const toggle = () => {
  emit('toggle')
}

const buildTopMenuStyle = () => {
  if (props.mode === 'topmenu') {
    if (props.device === 'mobile') {
      // 手机端需要清空样式，否则显示会错乱
      topMenuStyle.value.topNavHeader = {}
      topMenuStyle.value.topSmenuStyle = {}
      topMenuStyle.value.headerIndexRight = {}
      topMenuStyle.value.headerIndexLeft = {}
    } else {
      const rightWidth = '360px'
      topMenuStyle.value.topNavHeader = { 'min-width': '165px' }
      topMenuStyle.value.topSmenuStyle = { width: 'calc(100% - 165px)' }
      topMenuStyle.value.headerIndexRight = { 'min-width': rightWidth }
      topMenuStyle.value.headerIndexLeft = { width: `calc(100% - ${rightWidth})` }
    }
  }
}
</script>

<style lang="less">
  /* update_begin author:scott date:20190220 for: 缩小首页布局顶部的高度*/

  @height: 45px;

  .layout {

    .top-nav-header-index {

      .header-index-wide {
        margin-left: 10px;
        .ant-menu.ant-menu-horizontal {
          height: @height;
          line-height: @height;
        }
      }
      .trigger {
        display: none;
        line-height: 64px;
        &:hover {
          background: rgba(0, 0, 0, 0.05);
        }
      }
    }

    .header {
      z-index: 2;
      color: white;
      height: @height;
      background-color: #1890ff;
      transition: background 300ms;

      /* dark 样式 */
      &.dark {
        color: #000000;
        box-shadow: 0 0 4px rgba(0, 0, 0, 0.2);
        background-color: white !important;
      }
    }

    .header, .top-nav-header-index {
      &.dark .trigger:hover {
        background: rgba(0, 0, 0, 0.05);
      }
    }
  }

  .ant-layout-header {
    height: @height;
    line-height: @height;
  }

  /* update_end author:scott date:20190220 for: 缩小首页布局顶部的高度*/

</style>
