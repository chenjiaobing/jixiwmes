<template>
  <a-layout-sider
    :class="['sider', isDesktop() ? null : 'shadow', theme, fixSiderbar ? 'ant-fixed-sidemenu' : null ]"
    width="210px"
    :collapsible="collapsible"
    :collapsed="localCollapsed"
    @update:collapsed="handleCollapsedChange"
    :trigger="null">
    <logo />
    <s-menu
      :collapsed="localCollapsed"
      :menu="menus"
      :theme="theme"
      @select="onSelect"
      :mode="mode"
      :style="smenuStyle">
    </s-menu>
  </a-layout-sider>

</template>

<script setup>
  import { ref, computed, watch } from 'vue'
  import ALayoutSider from 'ant-design-vue/es/layout/Sider'
  import Logo from '../tools/Logo.vue'
  import SMenu from './index.js'
  import { mixin, mixinDevice } from '@/utils/mixin.js'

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
  const emit = defineEmits(['menuSelect', 'update:collapsed'])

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

  // 处理菜单选择事件
  const onSelect = (obj) => {
    emit('menuSelect', obj)
  }

  // 计算属性
  const smenuStyle = computed(() => {
    const style = { padding: '0' }
    if (props.fixSiderbar) {
      style.height = 'calc(100% - 45px)'
      style.overflow = 'auto'
      style['overflow-x'] = 'hidden'
    }
    return style
  })
</script>
<style lang="less">

  /* update_begin author:sunjianlei date:20190509 for: 修改侧边导航栏滚动条的样式 */
  .sider {
    @scrollBarSize: 10px;

    ul.ant-menu {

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
      ::v-deep .ant-menu-submenu-title:hover{
        background-color: #263445;
      }
      ::v-deep .ant-menu-item:hover{
        background-color: #263445;
      }
      ::v-deep .ant-menu-item-selected {
        background-color: #263445;
      }
      ::v-deep .ant-menu-item-selected i{
        color: rgb(24, 144, 255);
      }
      ::v-deep .ant-menu-item-selected span{
        color: rgb(24, 144, 255);
      }
      ::v-deep .ant-menu-inline.ant-menu-sub{
        background-color: #1f2d3d;
      }
      ::v-deep .ant-menu-inline.ant-menu-sub li:hover{
        background-color: #1f2d3d;
      }
      ::v-deep .ant-menu-inline.ant-menu-sub .ant-menu-submenu-title:hover{
        background-color: #1f2d3d;
      }
      ::v-deep .ant-menu-inline.ant-menu-sub .ant-menu-item-selected{
        background-color: #1f2d3d;
      }
      ::v-deep .ant-menu-inline.ant-menu-sub .ant-menu-item-selected span{
        color: rgb(24, 144, 255);
      }
      ::v-deep .ant-menu-inline.ant-menu-sub .ant-menu-item-selected i{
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

      & > a, & > a:hover {
        color: rgba(0, 0, 0, 0.65);
      }

      &.ant-menu-item-selected {
        & > a, & > a:hover {
          color: #1890ff;
        }
      }
    }

    &.ant-menu-dark > .ant-menu-item:first-child {
      & > a, & > a:hover {
        color: rgba(255, 255, 255, 0.65);
      }

      &.ant-menu-item-selected {
        & > a, & > a:hover {
          color: rgba(255, 255, 255, 1);
        }
      }
    }
  }
</style>
<!-- update_end author:sunjianlei date:20190530 for: 选中首页的时候不显示背景颜色 -->
