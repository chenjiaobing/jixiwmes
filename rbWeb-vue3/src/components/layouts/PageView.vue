<template>
  <page-layout :desc="description" :title="getTitle" :link-list="linkList" :search="search" :tabs="tabs">
    <template v-slot:extra>
<div  class="extra-img">
      <img :src="extraImage"/>
    </div>
</template>
    <!-- keep-alive  -->
    <route-view ref="content"></route-view>
  </page-layout>
</template>

<script setup>
  import { ref, reactive, computed, onMounted, onUpdated, watch } from 'vue'
  import { useRoute } from 'vue-router'
  import PageLayout from '../page/PageLayout'
  import RouteView from './RouteView'

  const route = useRoute()
  const content = ref(null)
  const title = ref('')
  const description = ref('')
  const linkList = ref([])
  const extraImage = ref('')
  const search = ref(false)
  const tabs = ref({})

  const getTitle = computed(() => route.meta.title)

  const getPageHeaderInfo = () => {
    title.value = route.meta.title
    // 因为套用了一层 route-view 所以要取 ref 对象下的子节点的第一个对象
    const contentRef = content.value && content.value.$children[0]

    if (contentRef) {
      description.value = contentRef.description
      linkList.value = contentRef.linkList
      extraImage.value = contentRef.extraImage
      search.value = contentRef.search == true ? true : false
      tabs.value = contentRef.tabs
    }
  }

  onMounted(() => {
    getPageHeaderInfo()
  })

  onUpdated(() => {
    getPageHeaderInfo()
  })
</script>

<style scoped>
  .extra-img {
    margin-top: -60px;
    text-align: center;
    width: 195px;
  }

  .extra-img img {
    width: 100%;
  }

  .mobile .extra-img {
    margin-top: 0;
    text-align: center;
    width: 96px;
  }

  .mobile .extra-img img {
    width: 100%;
  }
</style>
