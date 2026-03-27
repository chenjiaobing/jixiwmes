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
  import Storage from 'vue-ls'
  import { CACHE_INCLUDED_ROUTES } from "@/store/mutation-types"

  const route = useRoute()

  const includedComponents = computed(() => {
    const includedRouters = Storage.get(CACHE_INCLUDED_ROUTES)
    console.log("includedRouters：" + includedRouters)

    //如果是缓存路由，则加入到 cache_included_routes
    if (route.meta.keepAlive && route.meta.componentName) {
      let cacheRouterArray = Storage.get(CACHE_INCLUDED_ROUTES) || []
      if(!cacheRouterArray.includes(route.meta.componentName)) {
        cacheRouterArray.push(route.meta.componentName)
        // cacheRouterArray.push("OnlCgformHeadList")
        console.log("Vue ls set componentName ：" + route.meta.componentName)
        Storage.set(CACHE_INCLUDED_ROUTES, cacheRouterArray)
        console.log("Vue ls includedRouterArrays ：" + Storage.get(CACHE_INCLUDED_ROUTES))
        return cacheRouterArray;
      }
    }
    return includedRouters;
  })

  const keepAlive = computed(() => route.meta.keepAlive)
</script>
