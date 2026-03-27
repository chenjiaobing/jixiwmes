<template>
  <a-layout-sider
    :collapsible="collapsible"
    :class="['siders', isDesktop() ? null : 'shadow', theme, fixSiderbar ? 'ant-fixed-sidemenu' : null ]"
    :trigger="null"
    :collapsed="collapsed"
    @collapse="$emit('update:collapsed', true)"
    @expand="$emit('update:collapsed', false)"
    :theme="navTheme"
    :style="{ overflow: 'auto',minWidth:collapsed ?'80px':'200px', height: '100vh', position: 'fixed', left: 0, top: 0, bottom: 0, background: '#F2F5F8',zIndex:1000}"
  >
    <div class="logo_IN">
      <p>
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
      </p>
      <router-link :to="{name:'dashboard'}" >


        <!-- 美国 -->
        <div v-if="PROJECT_TYPE == 'MG'">
          <span v-show="!collapsed" class="logo">
            <img src="@/assets/MGloso.png" alt="" class="logo_img">
            <span class="loginName2">Shipporo <span>{{ $store.state.app.systemPattern }}</span></span>
          </span>
          <span v-show="collapsed" class="logo">
            <img src="@/assets/MGloso.png" alt="" class="logo_img">
          </span>
        </div>


        <!-- 桂格 -->
        <div v-else>
          <span v-show="!collapsed" class="logo">
            <span class="loginName2">{{ $store.getters.logoName }}</span>
          </span>
          <span v-show="collapsed" class="logo">
            <span class="loginName2">wms</span>
          </span>
        </div>



      </router-link>
    </div>
    <s-menu
      :collapsed="collapsed"
      :menu="menus"
      :theme="theme"
      @select="onSelect"
      :mode="mode"
      :style="smenuStyle"
    ></s-menu>

  </a-layout-sider>
</template>

<script>
import ALayoutSider from 'ant-design-vue/es/layout/Sider'
import Logo from '../tools/Logo'
import SMenu from './index'
import { mixin, mixinDevice } from '@/utils/mixin.js'
import Icon from 'ant-design-vue/es/icon'
export default {
  name: 'SideMenu',
  components: { ALayoutSider, Logo, SMenu,Icon },
  mixins: [mixin, mixinDevice],
  props: {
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
  },
  computed: {
    smenuStyle() {
      let style = { padding: '0' }
      if (this.fixSiderbar) {
        style['height'] = 'calc(100% - 100px)'
        style['overflow'] = 'auto'
        style['overflow-x'] = 'hidden'
      }
      return style
    }
  },
  methods: {
    onSelect(obj) {
      this.$emit('menuSelect', obj)
    },
    toggle() {
      this.$emit('toggle')
    },
  }
}
</script>
<style scoped>
.logo{
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 0px;
  padding: 0 10px;
}
.logo .logo_img{
  width: 45px;
  height: 25px;
}
.logo .logo_img2{
  width: 156px;
  height: 50px;
}
.logo .logo_img3{
  width: 35px;
  height: 35px;
}
.logo .loginName2{
  flex: 1;
  font-size: 28px;
  line-height: 28px;
}
.logo .loginName2 span{
  font-size: 12px;
  color: #1AE4CC;
}
.logo_IN {
  width: 100%;
  height: 80px;
  text-align: center;
  /* line-height: 60px; */
  color: #70687a;
  font-weight: 800;
  font-size: 21px;
}
.logo_IN p{
  margin: 0;
  font-size: 14px;
  font-weight: normal;
  line-height: 16px;
  text-align: right;
  color: #ccc;
  padding: 10px 10px 0 0;
}
.logo_IN h1 {
  width: 70%;
  height: 45px;
  margin-left: 50%;
  transform: translateX(-50%);
  /* color:  @font-color; */
}
.logo_IN h1 img {
  width: 100%;
  height: 100%;
}
.logo_IN a {
  color: #70687a;
}
/* .loginName{
  color: @background-color;
} */
/* update_begin author:sunjianlei date:20190509 for: 修改侧边导航栏滚动条的样式 */
.siders {
  box-shadow:1px 0 10px -5px rgba(0, 0, 0, 0.25);
}
.siders :deep(.ant-menu-inline) {
  border-right: 1px solid #f2f5f8;
}
.siders :deep(.ant-menu) {
  /* background: #f2f5f8 !important; */
}
.siders ul.ant-menu {
  /* background-color: #f2f5f8 !important; */
  /* 定义滚动条高宽及背景 高宽分别对应横竖滚动条的尺寸*/
  /* 兼容IE */
  -ms-overflow-style: none;
  -ms-scroll-chaining: chained;
  -ms-content-zooming: zoom;
  -ms-scroll-rails: none;
  -ms-content-zoom-limit-min: 100%;
  -ms-content-zoom-limit-max: 500%;
  -ms-scroll-snap-type: proximity;
  -ms-scroll-snap-points-x: snapList(100%, 200%, 300%, 400%, 500%);
}
.siders ul.ant-menu::-webkit-scrollbar {
  width: 10px;
  height: 10px;
  background-color: transparent;
  display: none;
}
.siders ul.ant-menu .-o-scrollbar {
  display: none;
}
/* 定义滚动条轨道 */
.siders ul.ant-menu::-webkit-scrollbar-track {
  background-color: transparent;
}
.siders ul.ant-menu :deep(.ant-menu-submenu-title) {
  font-size: 15px;
}
.siders ul.ant-menu :deep(.ant-menu-item) {
  /* background-color: #f2f5f8 !important; */
  border-top: 0;
  font-size: 15px;
}
.siders ul.ant-menu :deep(.ant-menu-submenu-inline) {
  border-bottom: 0 !important;
}
.siders ul.ant-menu :deep(.ant-menu-item-selected) {
  background: linear-gradient(270deg, #1AE4CC 0%, #5D5FEF 100%);
  border-radius: 0 30px 30px 0;
}
.siders ul.ant-menu :deep(.ant-menu-item-selected)::after{
  content: none;
}
.siders ul.ant-menu :deep(.ant-menu-item-selected) a{
  color: #fff!important;
}
.siders ul.ant-menu :deep(.ant-menu-submenu-open .ant-menu-submenu-selected .ant-menu-submenu-title) .ant-menu-submenu-arrow::before{
  background: linear-gradient(to right,#5D5FEF,#5D5FEF);
}
.siders ul.ant-menu :deep(.ant-menu-submenu-open .ant-menu-submenu-selected .ant-menu-submenu-title) .ant-menu-submenu-arrow::after{
  background: linear-gradient(to right,#5D5FEF,#5D5FEF);
}
/* 定义滑块 */
.siders ul.ant-menu::-webkit-scrollbar-thumb {
  border-radius: 10px;
  background-color: #eee;
  box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.1);
}
.siders ul.ant-menu::-webkit-scrollbar-thumb:hover {
  background-color: #dddddd;
}
.siders ul.ant-menu::-webkit-scrollbar-thumb:active {
  background-color: #bbbbbb;
}

/** 暗色系滚动条样式 */
.siders.dark ul.ant-menu {
  background-color: rgb(48, 65, 86);
}
.siders.dark ul.ant-menu::-webkit-scrollbar-thumb {
  background-color: #666666;
}
.siders.dark ul.ant-menu::-webkit-scrollbar-thumb:hover {
  background-color: #808080;
}
.siders.dark ul.ant-menu::-webkit-scrollbar-thumb:active {
  background-color: #999999;
}
.siders.dark ul.ant-menu :deep(.ant-menu-submenu-title:hover) {
  background-color: #263445;
}
.siders.dark ul.ant-menu :deep(.ant-menu-item:hover) {
  background-color: #263445;
}
.siders.dark ul.ant-menu :deep(.ant-menu-item-selected) {
  background-color: #f900;
}
.siders.dark ul.ant-menu :deep(.ant-menu-item-selected i) {
  color: rgb(24, 144, 255);
}
.siders.dark ul.ant-menu :deep(.ant-menu-item-selected span) {
  color: rgb(24, 144, 255);
}
.siders.dark ul.ant-menu :deep(.ant-menu-inline.ant-menu-sub) {
  background-color: #1f2d3d;
}
.siders.dark ul.ant-menu :deep(.ant-menu-inline.ant-menu-sub li:hover) {
  background-color: #1f2d3d;
}
.siders.dark ul.ant-menu :deep(.ant-menu-inline.ant-menu-sub .ant-menu-submenu-title:hover) {
  background-color: #f2f5f8;
}
.siders.dark ul.ant-menu :deep(.ant-menu-inline.ant-menu-sub .ant-menu-item-selected) {
  background-color: #1f2d3d;
}
.siders.dark ul.ant-menu :deep(.ant-menu-inline.ant-menu-sub .ant-menu-item-selected span) {
  color: rgb(24, 144, 255);
}
.siders.dark ul.ant-menu :deep(.ant-menu-inline.ant-menu-sub .ant-menu-item-selected i) {
  color: rgb(24, 144, 255);
}

/* update_end author:sunjianlei date:20190509 for: 修改侧边导航栏滚动条的样式 */
</style>

<!-- update_begin author:sunjianlei date:20190530 for: 选中首页的时候不显示背景颜色 -->
<style>
.ant-menu.ant-menu-root > .ant-menu-item:first-child {
  background-color: transparent;
}
.ant-menu.ant-menu-root > .ant-menu-item:first-child > a,
.ant-menu.ant-menu-root > .ant-menu-item:first-child > a:hover {
  color: rgba(0, 0, 0, 0.65);
}
.ant-menu.ant-menu-root > .ant-menu-item:first-child.ant-menu-item-selected > a,
.ant-menu.ant-menu-root > .ant-menu-item:first-child.ant-menu-item-selected > a:hover {
  color: var(--primary-color);
}
.ant-menu.ant-menu-root.ant-menu-dark > .ant-menu-item:first-child > a,
.ant-menu.ant-menu-root.ant-menu-dark > .ant-menu-item:first-child > a:hover {
  color: rgba(255, 255, 255, 0.65);
}
.ant-menu.ant-menu-root.ant-menu-dark > .ant-menu-item:first-child.ant-menu-item-selected > a,
.ant-menu.ant-menu-root.ant-menu-dark > .ant-menu-item:first-child.ant-menu-item-selected > a:hover {
  color: rgba(255, 255, 255, 1);
}
.ant-menu.ant-menu-root .menu{
  width: calc(100% - 55px);
  overflow-y: auto;
}
</style>
<!-- update_end author:sunjianlei date:20190530 for: 选中首页的时候不显示背景颜色 -->
