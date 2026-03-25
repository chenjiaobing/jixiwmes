<template>
  <a-layout-sider
    :collapsible="collapsible"
    :class="['siders', isDesktop() ? null : 'shadow', theme, fixSiderbar ? 'ant-fixed-sidemenu' : null ]"
    :trigger="null"
    :collapsed="localCollapsed"
    @update:collapsed="handleCollapsedChange"
    :theme="navTheme"
    :style="{ overflow: 'auto',minWidth:localCollapsed ?'80px':'200px', height: '100vh', position: 'fixed', left: 0, top: 0, bottom: 0, background: '#F2F5F8',zIndex:1000}"
  >
    <div class="logo_IN">
      <p>
        <a-icon
          v-if="device==='mobile'"
          class="trigger"
          :type="localCollapsed ? 'menu-fold' : 'menu-unfold'"
          @click="toggle"></a-icon>
        <a-icon
          v-else
          class="trigger"
          :type="localCollapsed ? 'menu-unfold' : 'menu-fold'"
          @click="toggle"/>
      </p>
      <router-link :to="{name:'dashboard'}" >

        <!-- 美国 -->
        <div v-if="PROJECT_TYPE == 'MG'">
          <span v-show="!localCollapsed" class="logo">
            <img src="@/assets/MGloso.png" alt="" class="logo_img">
            <span class="loginName2">Shipporo <span>{{ appStore.systemPattern }}</span></span>
          </span>
          <span v-show="localCollapsed" class="logo">
            <img src="@/assets/MGloso.png" alt="" class="logo_img">
          </span>
        </div>

        <!-- 桂格 -->
        <div v-else>
          <span v-show="!localCollapsed" class="logo">
            <span class="loginName2">{{ appStore.logoName }}</span>
          </span>
          <span v-show="localCollapsed" class="logo">
            <span class="loginName2">wms</span>
          </span>
        </div>

      </router-link>
    </div>
    <s-menu
      :collapsed="localCollapsed"
      :menu="menus"
      :theme="theme"
      @select="onSelect"
      :mode="mode"
      :style="smenuStyle"
    ></s-menu>

  </a-layout-sider>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import ALayoutSider from 'ant-design-vue/es/layout/Sider'
import Logo from '../tools/Logo.vue'
import SMenu from './index.js'
import { mixin, mixinDevice } from '@/utils/mixin.js'
import useAppStore from '@/stores/app'

// 获取store实例
const appStore = useAppStore()

// 定义属性
const props = defineProps({
  mode: {
    type: String,
    required: false,
    default: 'inline'
  },
  theme: {
    type: String,
    required: false,
    default: 'dark'
  },
  collapsible: {
    type: Boolean,
    required: false,
    default: false
  },
  collapsed: {
    type: Boolean,
    required: false,
    default: false
  },
  menus: {
    type: Array,
    required: true
  }
})

// 定义emit事件
const emit = defineEmits(['menuSelect', 'toggle', 'update:collapsed'])

// 使用ref创建本地collapsed状态
const localCollapsed = ref(props.collapsed)

// 监听props.collapsed变化，更新本地状态
watch(() => props.collapsed, (newVal) => {
  localCollapsed.value = newVal
})

// 处理collapsed变化事件
const handleCollapsedChange = (value) => {
  localCollapsed.value = value
  emit('update:collapsed', value)
}

// 计算属性
const smenuStyle = computed(() => {
  const style = { padding: '0' }
  if (props.fixSiderbar) {
    style.height = 'calc(100% - 100px)'
    style.overflow = 'auto'
    style['overflow-x'] = 'hidden'
  }
  return style
})

// 方法定义
const onSelect = (obj) => {
  emit('menuSelect', obj)
}

const toggle = () => {
  emit('toggle')
  handleCollapsedChange(!localCollapsed.value)
}

// 定义常量
const PROJECT_TYPE = 'OTHER'
const navTheme = computed(() => props.theme)

// 混入的方法和属性
const { isDesktop, device, fixSiderbar } = mixinDevice
</script>
<style lang="less">
.logo{
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 0px;
  padding: 0 10px;
  .logo_img{
    width: 45px;
    height: 25px;
  }
  .logo_img2{
    width: 156px;
    height: 50px;
  }
  .logo_img3{
    width: 35px;
    height: 35px;
  }
  .loginName2{
    flex: 1;
    font-size: 28px;
    line-height: 28px;
    span{
      font-size: 12px;
      color: #1AE4CC;
    }
  }
}
.logo_IN {
  width: 100%;
  height: 80px;
  text-align: center;
  // line-height: 60px;
  color: #70687a;
  font-weight: 800;
  font-size: 21px;

  p{
    margin: 0;
    font-size: 14px;
    font-weight: normal;
    line-height: 16px;
    text-align: right;
    color: #ccc;
    padding: 10px 10px 0 0;
  }
  h1 {
    width: 70%;
    height: 45px;
    margin-left: 50%;
    transform: translateX(-50%);
    // color:  @font-color;
    img {
      width: 100%;
      height: 100%;
    }
  }
  a {
    color: #70687a;
  }
  // .loginName{
  //   color: @background-color;
  // }
}
/* update_begin author:sunjianlei date:20190509 for: 修改侧边导航栏滚动条的样式 */
.siders {
  box-shadow:1px 0 10px -5px rgba(0, 0, 0, 0.25);
  @scrollBarSize: 10px;
  ::v-deep .ant-menu-inline {
    border-right: 1px solid #f2f5f8;
  }
  ::v-deep .ant-menu {
    // background: #f2f5f8 !important;
  }
  ul.ant-menu {
    // background-color: #f2f5f8 !important;
    /* 定义滚动条高宽及背景 高宽分别对应横竖滚动条的尺寸*/
    &::-webkit-scrollbar {
      width: @scrollBarSize;
      height: @scrollBarSize;
      background-color: transparent;
      display: none;
    }

    & .-o-scrollbar {
      display: none;
    }

    /* 兼容IE */
    -ms-overflow-style: none;
    -ms-scroll-chaining: chained;
    -ms-content-zooming: zoom;
    -ms-scroll-rails: none;
    -ms-content-zoom-limit-min: 100%;
    -ms-content-zoom-limit-max: 500%;
    -ms-scroll-snap-type: proximity;
    -ms-scroll-snap-points-x: snapList(100%, 200%, 300%, 400%, 500%);
    /* 定义滚动条轨道 */
    &::-webkit-scrollbar-track {
      background-color: transparent;
    }
    ::v-deep .ant-menu-submenu-title {
      font-size: 15px;
    }
    ::v-deep .ant-menu-item {
      // background-color: #f2f5f8 !important;
      border-top: 0;
      font-size: 15px;
    }
    ::v-deep .ant-menu-submenu-inline {
      border-bottom: 0 !important;
    }
    ::v-deep .ant-menu-item-selected {
      background: linear-gradient(270deg, #1AE4CC 0%, #5D5FEF 100%);
      border-radius: 0 30px 30px 0;
      &::after{
        content: none;
      }
      a{
        color: #fff!important;
      }
    }
    ::v-deep.ant-menu-submenu-open .ant-menu-submenu-selected .ant-menu-submenu-title{
        .ant-menu-submenu-arrow::before{
          background: linear-gradient(to right,#5D5FEF,#5D5FEF);
        }
        .ant-menu-submenu-arrow::after{
          background: linear-gradient(to right,#5D5FEF,#5D5FEF);
        }
    }
    /* 定义滑块 */
    &::-webkit-scrollbar-thumb {
      border-radius: @scrollBarSize;
      background-color: #eee;
      box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.1);

      &:hover {
        background-color: #dddddd;
      }

      &:active {
        background-color: #bbbbbb;
      }
    }
  }

  /** 暗色系滚动条样式 */
  &.dark ul.ant-menu {
    &::-webkit-scrollbar-thumb {
      background-color: #666666;

      &:hover {
        background-color: #808080;
      }

      &:active {
        background-color: #999999;
      }
    }
    background-color: rgb(48, 65, 86);
    ::v-deep .ant-menu-submenu-title:hover {
      background-color: #263445;
    }
    ::v-deep .ant-menu-item:hover {
      background-color: #263445;
    }
    ::v-deep .ant-menu-item-selected {
      background-color: #f900;
    }
    ::v-deep .ant-menu-item-selected i {
      color: rgb(24, 144, 255);
    }
    ::v-deep .ant-menu-item-selected span {
      color: rgb(24, 144, 255);
    }
    ::v-deep .ant-menu-inline.ant-menu-sub {
      background-color: #1f2d3d;
    }
    ::v-deep .ant-menu-inline.ant-menu-sub li:hover {
      background-color: #1f2d3d;
    }
    ::v-deep .ant-menu-inline.ant-menu-sub .ant-menu-submenu-title:hover {
      background-color: #f2f5f8;
    }
    ::v-deep .ant-menu-inline.ant-menu-sub .ant-menu-item-selected {
      background-color: #1f2d3d;
    }
    ::v-deep .ant-menu-inline.ant-menu-sub .ant-menu-item-selected span {
      color: rgb(24, 144, 255);
    }
    ::v-deep .ant-menu-inline.ant-menu-sub .ant-menu-item-selected i {
      color: rgb(24, 144, 255);
    }
  }
}

/* update_end author:sunjianlei date:20190509 for: 修改侧边导航栏滚动条的样式 */
</style>

<!-- update_begin author:sunjianlei date:20190530 for: 选中首页的时候不显示背景颜色 -->
<style lang="less">
.ant-menu.ant-menu-root {
  & > .ant-menu-item:first-child {
    background-color: transparent;

    & > a,
    & > a:hover {
      color: rgba(0, 0, 0, 0.65);
    }

    &.ant-menu-item-selected {
      & > a,
      & > a:hover {
        color: #1890ff;
      }
    }
  }

  &.ant-menu-dark > .ant-menu-item:first-child {
    & > a,
    & > a:hover {
      color: rgba(255, 255, 255, 0.65);
    }

    &.ant-menu-item-selected {
      & > a,
      & > a:hover {
        color: rgba(255, 255, 255, 1);
      }
    }
  }
  .menu{
    width: calc(100% - 55px);
    overflow-y: auto;
  }
}
</style>
<!-- update_end author:sunjianlei date:20190530 for: 选中首页的时候不显示背景颜色 -->
