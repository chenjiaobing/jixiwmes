<template>
  <div class="main">
    <keep-alive :include="includedComponents">
      <router-view v-if="keepAlive" />
    </keep-alive>
    <router-view v-if="!keepAlive" />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { CACHE_INCLUDED_ROUTES } from '@/store/mutation-types'

const route = useRoute()

// 计算属性
const includedComponents = computed(() => {
  const getCacheRoutes = () => {
    const cached = localStorage.getItem(CACHE_INCLUDED_ROUTES)
    return cached ? JSON.parse(cached) : []
  }

  const setCacheRoutes = (routes) => {
    localStorage.setItem(CACHE_INCLUDED_ROUTES, JSON.stringify(routes))
  }

  const includedRouters = getCacheRoutes()
  
  // 如果是缓存路由，则加入到 cache_included_routes
  if (route.meta.keepAlive && route.meta.componentName) {
    const cacheRouterArray = getCacheRoutes()
    if (!cacheRouterArray.includes(route.meta.componentName)) {
      cacheRouterArray.push(route.meta.componentName)
      setCacheRoutes(cacheRouterArray)
      return cacheRouterArray
    }
  }
  return includedRouters
})

const keepAlive = computed(() => {
  return route.meta.keepAlive
})
</script>
