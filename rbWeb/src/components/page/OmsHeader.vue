<template>
  <!-- , width: fixedHeader ? `calc(100% - ${sidebarOpened ? 256 : 80}px)` : '100%'  -->
  <div class="header">
    <div class="header_left">
      <a-select
        class="search-input"
        showSearch
        :showArrow="false"
        :placeholder="$t('搜索菜单')"
        optionFilterProp="children"
        :filterOption="filterOption"
        :getPopupContainer="(node) => node.parentNode"
        @change="searchMethods"
      >
        <a-select-option
          v-for="(site,index) in searchMenuOptions"
          :key="index"
          :value="site.id"
        >{{ site.meta.title }}</a-select-option>
      </a-select>
    </div>
    <div class="header_right">
      <div class="dowImgBoy2">
        <div class="language-box1" @mouseenter="mouseenteDow" @mouseleave="mouseleaveDow" v-if="!BDTurl">
          <img src="@/assets/PDAdowImg.png" alt="">
        </div>
        <div class="dowImg2" v-show="dowFlag">
          <!-- <img src="@/assets/101.png" /> -->
          <vue-qr
            :text="dowFlagImg"
            style="height: 200px; width: 200px"
            :margin="0"
            ondragstart="return false;"
          ></vue-qr>
        </div>
      </div>
      <header-notice class="action" />
      <a-dropdown>
        <span class="action action-full ant-dropdown-link user-dropdown-menu">
          <a-avatar class="avatar" :size="34" :src="getAvatar()" />
          <span class="nickname">{{ nickname() }}</span>
        </span>
        <a-menu slot="overlay" class="user-dropdown-menu-wrapper">
          <!-- <a-menu-item key="0">
            <router-link :to="{ name: 'account-center' }">
              <a-icon type="user" />
              <span>个人中心</span>
            </router-link>
          </a-menu-item>

          <a-menu-item key="1">
            <router-link :to="{ name: 'account-settings-base' }">
              <a-icon type="setting" />
              <span>账户设置</span>
            </router-link>
          </a-menu-item> -->
          <a-menu-item key="3" @click="systemSetting">
            <a-icon type="tool" />
            <!-- <span>系统设置</span> -->
            <span>{{ $t('setting') }}</span>
          </a-menu-item>
          <a-menu-item key="4" @click="updatePassword">
            <a-icon type="setting" />
            <!-- <span>密码修改</span> -->
            <span>{{ $t('changePassword') }}</span>
          </a-menu-item>
          <a-menu-item key="5" @click="updateCurrentDepart">
            <a-icon type="cluster" />
            <!-- <span>切换部门</span> -->
            <span>{{ $t('switchDepart') }}</span>
          </a-menu-item>
          <a-menu-item key="6" @click="clearCache">
            <a-icon type="sync" />
            <!-- <span>清理缓存</span> -->
            <span>{{ $t('clean') }}</span>
          </a-menu-item>
          <a-menu-item key="7">
            <a href="javascript:;" @click="handleLogout">
              <a-icon type="logout" />
              <!-- <span>退出登录</span> -->
              <span>{{ $t('login-out') }}</span>
            </a>
          </a-menu-item>
        </a-menu>
      </a-dropdown>
    </div>
    <user-password ref="userPassword"></user-password>
    <depart-select ref="departSelect" :closable="true" :title="$t('switchDepart')"></depart-select>
    <setting-drawer ref="settingDrawer" :closable="true" :title="$t('setting')"></setting-drawer>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeMount, computed } from 'vue'
import { useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import UserPassword from '../tools/UserPassword.vue'
import HeaderNotice from '../tools/HeaderNotice.vue'
import UserMenu from '../tools/UserMenu.vue'
import SettingDrawer from '@/components/setting/SettingDrawer.vue'
import SMenu from '../menu/index.js'
import Logo from '../tools/Logo.vue'
import DepartSelect from '../tools/DepartSelect.vue'
import { getFileAccessHttpUrl, getAction } from '@/api/manage'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'

// 获取store实例
const userStore = useUserStore()
const permissionStore = usePermissionStore()

// 获取路由实例
const router = useRouter()

// 定义组件引用
const userPassword = ref(null)
const departSelect = ref(null)
const settingDrawer = ref(null)

// 定义属性
const props = defineProps({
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

// 定义响应式变量
const searchMenuOptions = ref([])
const BDTurl = ref('')
const dowFlag = ref(false)
const dowFlagImg = ref('')

// 计算属性
const permissionMenuList = computed(() => userStore.permissionList)

// 方法定义
const init = () => {
  getAction(`/sys/dict/getDictText/${'version_info'}/${'path'}`).then(res => {
    console.log(res.result, '----')
    dowFlagImg.value = res.result
  })
}

const mouseenteDow = () => {
  dowFlag.value = true
}

const mouseleaveDow = () => {
  dowFlag.value = false
}

const getAvatar = () => {
  return getFileAccessHttpUrl(userStore.avatar)
}

const filterOption = (input, option) => {
  return option.label.toLowerCase().indexOf(input.toLowerCase()) >= 0
}

const searchMethods = (value) => {
  const route = searchMenuOptions.value.filter(item => item.id === value)[0]
  if (route && (route.meta.internalOrExternal === true || route.component.includes('layouts/IframePageView'))) {
    window.open(route.meta.url, '_blank')
  } else if (route) {
    router.push({ path: route.path })
  }
}

const searchMenus = (arr, menus) => {
  for (const i of menus) {
    if (!i.hidden && i.component !== 'layouts/RouteView') {
      arr.push(i)
    }
    if (i.children && i.children.length > 0) {
      searchMenus(arr, i.children)
    }
  }
}

const handleLogout = () => {
  Modal.confirm({
    title: '退出登录',
    content: '真的要注销登录吗？',
    onOk() {
      return userStore.Logout({})
        .then(() => {
          router.push({ path: '/user/login' })
        })
        .catch(err => {
          message.error({
            title: '错误',
            description: err.message
          })
        })
    },
    onCancel() {}
  })
}

const clearCache = () => {
  // 简化实现，移除Vuex相关的缓存处理
  getAction('sys/dict/refleshCache')
    .then(res => {
      if (res.success) {
        message.success('刷新缓存完成！')
      }
    })
    .catch(e => {
      message.warn('刷新缓存失败！')
      console.log('刷新失败', e)
    })
}

const updatePassword = () => {
  const username = userStore.info.username
  if (userPassword.value) {
    userPassword.value.show(username)
  }
}

const updateCurrentDepart = () => {
  if (departSelect.value) {
    departSelect.value.show()
  }
}

const systemSetting = () => {
  if (settingDrawer.value) {
    settingDrawer.value.showDrawer()
  }
}

// 生命周期钩子
onBeforeMount(() => {
  const lists = []
  searchMenus(lists, permissionMenuList.value)
  searchMenuOptions.value = [...lists]
})

onMounted(() => {
  init()
  console.log(1232222222222222222222222222222)
  if (import.meta.env.VITE_SSO == 'true') {
    const depart = userStore.info.orgCode
    if (!depart) {
      updateCurrentDepart()
    }
  }
})
</script>

<style lang="less">
.header {
  width: 100%;
  height: 100%;
  padding-left: 10px;
  margin-top:10px;
  background-color: #F2F5F8;
  .search-input {
    width: 200px;
    ::v-deep .ant-select-selection--single{
      border-radius: 20px;
    }
  }
  .header_left {
    width: 200px;
    display: inline-block;
    margin-left: 10px;
    position: relative;
  }
  .header_right {
    float: right;
    margin-right: 20px;
    .action{
      width: 35px;
      height: 35px;
      cursor: pointer;
    }
    .avatar{
      margin: 0px 10px;
    }
    .nickname{
      font-size:20px;
      font-weight: 700;
    }
  }
  .dowImgBoy2{
    text-align: center;
    border-radius: 10px;
    font-size: 12px;
    padding:3px 5px;
    box-sizing: border-box;
    position: absolute;
    right: 160px;
    top: 7px;
    .language-box1{
      width: 30px;
      height: 30px;
      img{
        width: 70%;
        height: 70%;
      }
    }
    .dowImg2{
      position: absolute;
      top: 50px;
      right: 10px;
    }
  }

}
.user-dropdown-menu-wrapper.ant-dropdown-menu{
    border-radius:15px !important;
  }
  .ant-dropdown-menu-item > .anticon:first-child{
    font-size: 14px;
    margin-right: 15px !important
  }
  ::v-deep .ant-dropdown-menu-item{
    text-align:center;
    width: 140px;
  }
</style>
<style scoped>

</style>
