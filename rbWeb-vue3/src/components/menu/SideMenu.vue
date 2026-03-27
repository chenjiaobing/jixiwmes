<template>
  <a-layout-sider
    :class="['sider', isDesktop() ? null : 'shadow', theme, fixSiderbar ? 'ant-fixed-sidemenu' : null ]"
    width="210px"
    :collapsible="collapsible"
    :collapsed="collapsed"
    @collapse="$emit('update:collapsed', true)"
    @expand="$emit('update:collapsed', false)"
    :trigger="null">
    <logo />
    <s-menu
      :collapsed="collapsed"
      :menu="menus"
      :theme="theme"
      @select="onSelect"
      :mode="mode"
      :style="smenuStyle">
    </s-menu>
  </a-layout-sider>

</template>

<script>
  import ALayoutSider from "ant-design-vue/es/layout/Sider"
  import Logo from '../tools/Logo'
  import SMenu from './index'
  import { mixin, mixinDevice } from '@/utils/mixin.js'

  export default {
    name: "SideMenu",
    components: { ALayoutSider, Logo, SMenu },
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
    computed:{
      smenuStyle() {
        let style = { 'padding': '0' }
        if (this.fixSiderbar) {
          style['height'] = 'calc(100% - 45px)'
          style['overflow'] = 'auto'
          style['overflow-x'] = 'hidden'
        }
        return style
      }
    },
    methods: {
      onSelect (obj) {
        this.$emit('menuSelect', obj)
      }
    }
  }
</script>
<style scoped>

  /* update_begin author:sunjianlei date:20190509 for: 修改侧边导航栏滚动条的样式 */
  .sider ul.ant-menu {
    /* 定义滚动条高宽及背景 高宽分别对应横竖滚动条的尺寸*/
    -ms-overflow-style: none;
    -ms-scroll-chaining: chained;
    -ms-content-zooming: zoom;
    -ms-scroll-rails: none;
    -ms-content-zoom-limit-min: 100%;
    -ms-content-zoom-limit-max: 500%;
    -ms-scroll-snap-type: proximity;
    -ms-scroll-snap-points-x: snapList(100%, 200%, 300%, 400%, 500%);
  }

  .sider ul.ant-menu::-webkit-scrollbar {
    width: 10px;
    height: 10px;
    background-color: transparent;
    display: none;
  }

  .sider ul.ant-menu .-o-scrollbar {
    display: none;
  }

  /* 定义滚动条轨道 */
  .sider ul.ant-menu::-webkit-scrollbar-track {
    background-color: transparent;
  }

  /* 定义滑块 */
  .sider ul.ant-menu::-webkit-scrollbar-thumb {
    border-radius: 10px;
    background-color: #eee;
    box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.1);
  }

  .sider ul.ant-menu::-webkit-scrollbar-thumb:hover {
    background-color: #dddddd;
  }

  .sider ul.ant-menu::-webkit-scrollbar-thumb:active {
    background-color: #bbbbbb;
  }

  /** 暗色系滚动条样式 */
  .sider.dark ul.ant-menu {
    background-color: rgb(48, 65, 86);
  }

  .sider.dark ul.ant-menu::-webkit-scrollbar-thumb {
    background-color: #666666;
  }

  .sider.dark ul.ant-menu::-webkit-scrollbar-thumb:hover {
    background-color: #808080;
  }

  .sider.dark ul.ant-menu::-webkit-scrollbar-thumb:active {
    background-color: #999999;
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-submenu-title:hover) {
    background-color: #263445;
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-item:hover) {
    background-color: #263445;
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-item-selected) {
    background-color: #263445;
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-item-selected i) {
    color: rgb(24, 144, 255);
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-item-selected span) {
    color: rgb(24, 144, 255);
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-inline.ant-menu-sub) {
    background-color: #1f2d3d;
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-inline.ant-menu-sub li:hover) {
    background-color: #1f2d3d;
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-inline.ant-menu-sub .ant-menu-submenu-title:hover) {
    background-color: #1f2d3d;
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-inline.ant-menu-sub .ant-menu-item-selected) {
    background-color: #1f2d3d;
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-inline.ant-menu-sub .ant-menu-item-selected span) {
    color: rgb(24, 144, 255);
  }

  .sider.dark ul.ant-menu:deep(.ant-menu-inline.ant-menu-sub .ant-menu-item-selected i) {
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
    color: #1890ff;
  }

  .ant-menu.ant-menu-root.ant-menu-dark > .ant-menu-item:first-child > a,
  .ant-menu.ant-menu-root.ant-menu-dark > .ant-menu-item:first-child > a:hover {
    color: rgba(255, 255, 255, 0.65);
  }

  .ant-menu.ant-menu-root.ant-menu-dark > .ant-menu-item:first-child.ant-menu-item-selected > a,
  .ant-menu.ant-menu-root.ant-menu-dark > .ant-menu-item:first-child.ant-menu-item-selected > a:hover {
    color: rgba(255, 255, 255, 1);
  }
</style>
<!-- update_end author:sunjianlei date:20190530 for: 选中首页的时候不显示背景颜色 -->

