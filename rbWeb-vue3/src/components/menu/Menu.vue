<template>
  <a-menu
    :mode="mode"
    :theme="theme"
    :openKeys="openKeys"
    :selectedKeys="selectedKeys"
    @select="onSelect"
    @openChange="onOpenChange"
  >
    <template v-for="item in menu" :key="item.path">
      <template v-if="!item.hidden">
        <a-menu-item v-if="!item.children || item.alwaysShow" :key="item.path">
          <router-link v-if="!item.meta.target" :to="menuRoute(item)" class="menu-link">
            <a-icon :type="item.meta.icon" v-if="item.meta.icon && item.meta.icon !== 'none'" />
            <span>{{ $t(item.meta.title) }}</span>
          </router-link>
          <a v-else :href="item.path" :target="item.meta.target" class="menu-link">
            <a-icon :type="item.meta.icon" v-if="item.meta.icon && item.meta.icon !== 'none'" />
            <span>{{ $t(item.meta.title) }}</span>
          </a>
        </a-menu-item>
        
        <a-sub-menu v-else :key="item.path">
          <template #title>
            <a-icon :type="item.meta.icon" v-if="item.meta.icon && item.meta.icon !== 'none'" />
            <span>{{ $t(item.meta.title) }}</span>
          </template>
          <template v-for="child in item.children" :key="child.path">
            <template v-if="!child.hidden">
              <a-menu-item v-if="!child.children || child.alwaysShow" :key="child.path">
                <router-link v-if="!child.meta.target" :to="menuRoute(child)" class="menu-link">
                  <a-icon :type="child.meta.icon" v-if="child.meta.icon && child.meta.icon !== 'none'" />
                  <span>{{ $t(child.meta.title) }}</span>
                </router-link>
                <a v-else :href="child.path" :target="child.meta.target" class="menu-link">
                  <a-icon :type="child.meta.icon" v-if="child.meta.icon && child.meta.icon !== 'none'" />
                  <span>{{ $t(child.meta.title) }}</span>
                </a>
              </a-menu-item>
              
              <a-sub-menu v-else :key="child.path">
                <template #title>
                  <a-icon :type="child.meta.icon" v-if="child.meta.icon && child.meta.icon !== 'none'" />
                  <span>{{ $t(child.meta.title) }}</span>
                </template>
                <template v-for="grandchild in child.children" :key="grandchild.path">
                  <a-menu-item v-if="!grandchild.hidden" :key="grandchild.path">
                    <router-link v-if="!grandchild.meta.target" :to="menuRoute(grandchild)" class="menu-link">
                      <a-icon :type="grandchild.meta.icon" v-if="grandchild.meta.icon && grandchild.meta.icon !== 'none'" />
                      <span>{{ $t(grandchild.meta.title) }}</span>
                    </router-link>
                    <a v-else :href="grandchild.path" :target="grandchild.meta.target" class="menu-link">
                      <a-icon :type="grandchild.meta.icon" v-if="grandchild.meta.icon && grandchild.meta.icon !== 'none'" />
                      <span>{{ $t(grandchild.meta.title) }}</span>
                    </a>
                  </a-menu-item>
                </template>
              </a-sub-menu>
            </template>
          </template>
        </a-sub-menu>
      </template>
    </template>
  </a-menu>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Menu as AMenu, MenuItem, SubMenu } from 'ant-design-vue'

// 定义属性
const props = defineProps({
  menu: {
    type: Array,
    required: true
  },
  theme: {
    type: String,
    required: false,
    default: 'dark'
  },
  mode: {
    type: String,
    required: false,
    default: 'inline'
  },
  collapsed: {
    type: Boolean,
    required: false,
    default: false
  }
})

// 定义事件
const emit = defineEmits(['select'])

// 使用ref创建响应式数据
const openKeys = ref([])
const selectedKeys = ref([])
const cachedOpenKeys = ref([])

// 获取route和router实例
const route = useRoute()
const router = useRouter()

// 计算属性
const rootSubmenuKeys = computed(() => {
  const keys = []
  props.menu.forEach(item => keys.push(item.path))
  return keys
})

// 生命周期钩子
onMounted(() => {
  updateMenu()
})

// 监听collapsed变化
watch(() => props.collapsed, (val) => {
  if (val) {
    cachedOpenKeys.value = openKeys.value.concat()
    openKeys.value = []
  } else {
    openKeys.value = cachedOpenKeys.value
  }
})

// 监听route变化
watch(() => route.path, () => {
  updateMenu()
})

// 方法定义
const onSelect = (obj) => {
  selectedKeys.value = obj.selectedKeys
  emit('select', obj)
}

const onOpenChange = (newOpenKeys) => {
  // 在水平模式下时执行，并且不再执行后续
  if (props.mode === 'horizontal') {
    openKeys.value = newOpenKeys
    return
  }
  
  // 非水平模式时
  const latestOpenKey = newOpenKeys.find(key => !openKeys.value.includes(key))
  if (!rootSubmenuKeys.value.includes(latestOpenKey)) {
    openKeys.value = newOpenKeys
  } else {
    openKeys.value = latestOpenKey ? [latestOpenKey] : []
  }
}

const updateMenu = () => {
  const routes = route.matched.concat()
  const { hidden } = route.meta
  
  if (routes.length >= 3 && hidden) {
    routes.pop()
    selectedKeys.value = [routes[routes.length - 1].path]
  } else {
    selectedKeys.value = [routes.pop().path]
  }
  
  const newOpenKeys = []
  if (props.mode === 'inline') {
    routes.forEach(item => {
      newOpenKeys.push(item.path)
    })
  }
  
  // update-begin-author:taoyan date:20190510 for:online表单菜单点击展开的一级目录不对
  if (!selectedKeys.value || selectedKeys.value[0].indexOf(':') < 0) {
    props.collapsed ? (cachedOpenKeys.value = newOpenKeys) : (openKeys.value = newOpenKeys)
  }
  // update-end-author:taoyan date:20190510 for:online表单菜单点击展开的一级目录不对
}

const menuRoute = (menu) => {
  if (menu.route && menu.route === '0') {
    return { path: menu.path }
  }
  return { name: menu.name }
}
</script>

<style scoped>
.menu-link {
  display: flex;
  align-items: center;
  width: 100%;
}
</style>
