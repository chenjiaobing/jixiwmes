<template>
  <global-layout @dynamicRouterShow="dynamicRouterShow">
    <!-- update-begin- author:sunjianlei --- date:20191009 --- for: 提升右键菜单的层级 -->
    <contextmenu
      :itemList="menuItemList"
      v-model:visible="menuVisible"
      style="z-index: 9999;"
      @select="onMenuSelect"
    />
    <!-- update-end- author:sunjianlei --- date:20191009 --- for: 提升右键菜单的层级 -->
    <!--  -->
    <!--   -->
    <a-breadcrumb :routes="pageList" @contextmenu.native="e => onContextmenu(e)" class="breadcrumb">
      <template #itemRender="{ route, params, routes, paths}" >
        <span
          :pagekey="route.fullPath"
          style="cursor: pointer;"
          :class="route.fullPath == activePage?'selectedColor':''"
          @click="fullPathClick(route.fullPath,paths)">
          {{ t(route.meta.title) }}
        </span>
      </template>
    </a-breadcrumb>

    <div style="margin: 12px 12px 0;">
      <transition name="page-toggle">
        <keep-alive v-if="multipage">
          <router-view v-if="reloadFlag" />
        </keep-alive>
        <template v-else>
          <router-view v-if="reloadFlag" />
        </template>
      </transition>
    </div>
  </global-layout>
</template>

<script setup>
import { ref, computed, onMounted, watch, provide, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import GlobalLayout from '@/components/page/GlobalLayout.vue'
import Contextmenu from '@/components/menu/Contextmenu.vue'
import { triggerWindowResizeEvent } from '@/utils/util'
import useAppStore from '@/stores/app'
import { CACHE_INCLUDED_ROUTES } from '@/store/mutation-types'

const indexKey = '/dashboard/analysis'

// 状态管理
const appStore = useAppStore()
const router = useRouter()
const route = useRoute()

// 响应式数据
const pageList = ref([])
const linkList = ref([])
const activePage = ref('')
const menuVisible = ref(false)
const menuItemList = ref([
  { key: '4', icon: 'reload', text: 'refresh' },
  { key: '1', icon: 'arrow-left', text: 'close-left' },
  { key: '2', icon: 'arrow-right', text: 'close-right' },
  { key: '3', icon: 'close', text: 'close-other' },
  { key: '5', icon: 'close', text: '关闭' }
])
const reloadFlag = ref(true)

// 提供closeCurrent方法
const closeCurrent = () => {
  remove(activePage.value)
}
provide('closeCurrent', closeCurrent)

// 计算属性
const multipage = computed(() => {
  // 判断如果是手机模式，自动切换为单页面模式
  // 简化处理，使用window.innerWidth判断
  const isMobile = window.innerWidth < 768
  if (isMobile) {
    return false
  } else {
    return appStore.multipage
  }
})

// 方法定义
const fullPathClick = (e) => {
  if (e != route.fullPath) {
    activePage.value = e
  }
}

// 将首页添加到第一位
const addIndexToFirst = () => {
  pageList.value.splice(0, 0, {
    name: 'dashboard-analysis',
    path: indexKey,
    fullPath: indexKey,
    meta: {
      icon: 'dashboard',
      title: '首页'
    }
  })
  linkList.value.splice(0, 0, indexKey)
}

const changePage = (key) => {
  activePage.value = key
}

const tabCallBack = () => {
  nextTick(() => {
    setTimeout(() => {
      triggerWindowResizeEvent()
    }, 20)
  })
}

const editPage = (key, action) => {
  // 简化处理，不实现复杂的编辑功能
}

const remove = (key) => {
  if (key == indexKey) {
    message.warning('首页不能关闭!')
    return
  }
  if (pageList.value.length === 1) {
    message.warning('这是最后一页，不能再关闭了啦')
    return
  }
  
  const removeRoute = pageList.value.filter(item => item.fullPath == key)
  pageList.value = pageList.value.filter(item => item.fullPath !== key)
  let index = linkList.value.indexOf(key)
  linkList.value = linkList.value.filter(item => item !== key)
  index = index >= linkList.value.length ? linkList.value.length - 1 : index
  activePage.value = linkList.value[index]

  // 关闭页面则从缓存cache_included_routes中删除路由，下次点击菜单会重新加载页面
  const cacheRouterArray = JSON.parse(localStorage.getItem(CACHE_INCLUDED_ROUTES) || '[]')
  if (removeRoute && removeRoute[0]) {
    const componentName = removeRoute[0].meta.componentName
    if (cacheRouterArray.includes(componentName)) {
      cacheRouterArray.splice(
        cacheRouterArray.findIndex(item => item === componentName),
        1
      )
      localStorage.setItem(CACHE_INCLUDED_ROUTES, JSON.stringify(cacheRouterArray))
    }
  }
}

const onContextmenu = (e) => {
  const pagekey = getPageKey(e.target)
  if (pagekey !== null) {
    e.preventDefault()
    menuVisible.value = true
  }
}

const getPageKey = (target, depth = 0) => {
  if (depth > 2) {
    return null
  }
  let pageKey = target.getAttribute('pagekey')
  pageKey = pageKey || (target.previousElementSibling ? target.previousElementSibling.getAttribute('pagekey') : null)
  return pageKey || (target.firstElementChild ? getPageKey(target.firstElementChild, ++depth) : null)
}

const onMenuSelect = (key, target) => {
  const pageKey = getPageKey(target)
  switch (key) {
    case '1':
      closeLeft(pageKey)
      break
    case '2':
      closeRight(pageKey)
      break
    case '3':
      closeOthers(pageKey)
      break
    case '4':
      routeReload()
      break
    case '5':
      remove(pageKey)
      break
    default:
      break
  }
}

const closeOthers = (pageKey) => {
  const index = linkList.value.indexOf(pageKey)
  if (pageKey == indexKey || pageKey.indexOf('?ticke=') >= 0) {
    linkList.value = linkList.value.slice(index, index + 1)
    pageList.value = pageList.value.slice(index, index + 1)
    activePage.value = linkList.value[0]
  } else {
    const indexContent = pageList.value.slice(0, 1)[0]
    linkList.value = linkList.value.slice(index, index + 1)
    pageList.value = pageList.value.slice(index, index + 1)
    linkList.value.unshift(indexContent.fullPath)
    pageList.value.unshift(indexContent)
    activePage.value = linkList.value[1]
  }
}

const closeLeft = (pageKey) => {
  if (pageKey == indexKey) {
    return
  }
  const tempList = [...pageList.value]
  const indexContent = tempList.slice(0, 1)[0]
  const index = linkList.value.indexOf(pageKey)
  linkList.value = linkList.value.slice(index)
  pageList.value = pageList.value.slice(index)
  linkList.value.unshift(indexContent.fullPath)
  pageList.value.unshift(indexContent)
  if (linkList.value.indexOf(activePage.value) < 0) {
    activePage.value = linkList.value[0]
  }
}

const closeRight = (pageKey) => {
  const index = linkList.value.indexOf(pageKey)
  linkList.value = linkList.value.slice(0, index + 1)
  pageList.value = pageList.value.slice(0, index + 1)
  if (linkList.value.indexOf(activePage.value < 0)) {
    activePage.value = linkList.value[linkList.value.length - 1]
  }
}

const dynamicRouterShow = (key, title) => {
  const keyIndex = linkList.value.indexOf(key)
  if (keyIndex >= 0) {
    const currRouter = pageList.value[keyIndex]
    const meta = Object.assign({}, currRouter.meta, { title })
    pageList.value.splice(keyIndex, 1, Object.assign({}, currRouter, { meta }))
  }
}

const routeReload = () => {
  reloadFlag.value = false
  appStore.setMultipage(false)
  nextTick(() => {
    appStore.setMultipage(true)
    reloadFlag.value = true
  })
}

const excuteCallback = (callback) => {
  callback()
}

// 生命周期
onMounted(() => {
  if (route.path != indexKey) {
    addIndexToFirst()
  }
  // 复制一个route对象出来，不能影响原route
  const currentRoute = Object.assign({}, route)
  currentRoute.meta = Object.assign({}, route.meta)
  
  // 修复刷新后菜单Tab名字显示异常
  const storeKey = 'route:title:' + currentRoute.fullPath
  const routeTitle = localStorage.getItem(storeKey)
  if (routeTitle) {
    currentRoute.meta.title = routeTitle
  }
  
  pageList.value.push(currentRoute)
  linkList.value.push(currentRoute.fullPath)
  activePage.value = currentRoute.fullPath
})

// 监听路由变化
watch(
  () => route,
  (newRoute) => {
    activePage.value = newRoute.fullPath
    if (!multipage.value) {
      linkList.value = [newRoute.fullPath]
      pageList.value = [Object.assign({}, newRoute)]
    } else if (indexKey == newRoute.fullPath) {
      // 首页时 判断是否缓存 没有缓存 刷新之
      if (newRoute.meta.keepAlive === false) {
        routeReload()
      }
    } else if (linkList.value.indexOf(newRoute.fullPath) < 0) {
      linkList.value.push(newRoute.fullPath)
      pageList.value.push(Object.assign({}, newRoute))
    } else if (linkList.value.indexOf(newRoute.fullPath) >= 0) {
      const oldIndex = linkList.value.indexOf(newRoute.fullPath)
      const oldPositionRoute = pageList.value[oldIndex]
      pageList.value.splice(oldIndex, 1, Object.assign({}, newRoute, { meta: oldPositionRoute.meta }))
    }
  },
  { deep: true }
)

// 监听activePage变化
watch(
  () => activePage.value,
  (key) => {
    const index = linkList.value.lastIndexOf(key)
    const waitRouter = pageList.value[index]
    // 【TESTA-523】修复：不允许重复跳转路由异常
    if (waitRouter.fullPath !== route.fullPath) {
      router.push(Object.assign({}, waitRouter))
    }
  }
)

// 监听multipage变化
watch(
  () => multipage.value,
  (newVal) => {
    if (reloadFlag.value) {
      if (!newVal) {
        linkList.value = [route.fullPath]
        pageList.value = [Object.assign({}, route)]
      }
    }
  }
)
</script>

<style lang="less">
/*
 * The following styles are auto-applied to elements with
 * transition="page-transition" when their visibility is toggled
 * by Vue.js.
 *
 * You can easily play with the page transition by editing
 * these styles.
 */

.page-transition-enter {
  opacity: 0;
}

.page-transition-leave-active {
  opacity: 0;
}

.page-transition-enter .page-transition-container,
.page-transition-leave-active .page-transition-container {
  -webkit-transform: scale(1.1);
  transform: scale(1.1);
}

/*美化弹出Tab样式*/
.ant-tabs-nav-container {
  margin-top: 4px;

}

/* 修改 ant-tabs 样式 */
.tab-layout-tabs.ant-tabs {
  border-bottom: 1px solid #ccc;
  border-left: 1px solid #ccc;
  background-color: white;
  padding: 0 20px;

  .ant-tabs-bar {
    margin: 4px 0 0;
    border: none;
  }
}

.tab-layout-tabs.ant-tabs {
  &.ant-tabs-card .ant-tabs-tab {
    padding: 0 24px !important;
    background-color: white !important;
    margin-right: 10px !important;

    .ant-tabs-close-x {
      width: 12px !important;
      height: 12px !important;
      opacity: 0 !important;
      cursor: pointer !important;
      font-size: 12px !important;
      margin: 0 !important;
      position: absolute;
      top: 36%;
      right: 6px;
    }

    &:hover .ant-tabs-close-x {
      opacity: 1 !important;
    }
  }
}

.tab-layout-tabs.ant-tabs.ant-tabs-card > .ant-tabs-bar {
  .ant-tabs-tab {
    border: none !important;
    border-bottom: 1px solid transparent !important;
  }
  .ant-tabs-tab-active {
    border-color: #1890ff!important;
  }
}
.breadcrumb{
  margin: 20px !important;
}
.selectedColor{
  cursor: pointer;
  color: #5D5FEF !important;
}
.defaultColor{
  cursor: pointer;
  color: rgba(0, 0, 0, 0.85) !important;
}
</style>
