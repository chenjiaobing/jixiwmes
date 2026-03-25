<template>
  <div class="user-wrapper" :class="theme">
    <!-- update_begin author:zhaoxin date:20191129 for: 做头部菜单栏导航 -->
    <!-- update-begin author:sunjianlei date:20191@20 for: 解决全局样式冲突的问题 -->
    <span class="action" @click="showClick">
      <a-icon type="search"></a-icon>
    </span>
    <!-- update-begin author:sunjianlei date:20200219 for: 菜单搜索改为动态组件，在手机端呈现出弹出框 -->
    <component
      :is="searchMenuComp"
      v-show="searchMenuVisible || isMobile()"
      class="borders"
      :visible="searchMenuVisible"
      :title="$t('搜索菜单')"
      :footer="null"
      @cancel="searchMenuVisible=false">
      <a-select
        class="search-input"
        showSearch
        :showArrow="false"
        :placeholder="$t('搜索菜单')"
        optionFilterProp="children"
        :filterOption="filterOption"
        :open="isMobile()?true:null"
        :getPopupContainer="(node) => node.parentNode"
        :style="isMobile()?{width: '100%',marginBottom:'50px'}:{}"
        @change="searchMethods"
        @blur="hiddenClick"
      >
        <a-select-option v-for="(site,index) in searchMenuOptions" :key="index" :value="site.id">{{ site.meta.title }}</a-select-option>
      </a-select>
    </component>
    <!-- update-end author:sunjianlei date:20200219 for: 菜单搜索改为动态组件，在手机端呈现出弹出框 -->
    <!-- update-end author:sunjianlei date:20191220 for: 解决全局样式冲突的问题 -->
    <!-- update_end  author:zhaoxin date:20191129 for: 做头部菜单栏导航 -->
    <!--<span class="action">-->
    <!--<a class="logout_title" target="_blank" href="http://doc.jeecg.com">-->
    <!--<a-icon type="question-circle-o"></a-icon>-->
    <!--</a>-->
    <!--</span>-->
    <header-notice class="action"/>
    <a-dropdown>
      <span class="action action-full ant-dropdown-link user-dropdown-menu">
        <a-avatar class="avatar" size="small" :src="getAvatar()"/>
        <!-- <span v-if="isDesktop()">欢迎您，{{ nickname() }}</span> -->
        <span v-if="isDesktop()">{{ $t('welcome') }}，{{ nickname() }}</span>
      </span>
      <a-menu slot="overlay" class="user-dropdown-menu-wrapper">
        <!--        <a-menu-item key="0">-->
        <!--          <router-link :to="{ name: 'account-center' }">-->
        <!--            <a-icon type="user"/>-->
        <!--            <span>个人中心</span>-->
        <!--          </router-link>-->
        <!--        </a-menu-item>-->
        <!--        <a-menu-item key="1">-->
        <!--          <router-link :to="{ name: 'account-settings-base' }">-->
        <!--            <a-icon type="setting"/>-->
        <!--            <span>账户设置</span>-->
        <!--          </router-link>-->
        <!--        </a-menu-item>-->
        <a-menu-item key="3" @click="systemSetting">
          <a-icon type="tool"/>
          <!-- <span>系统设置</span> -->
          <span>{{ $t('setting') }}</span>
        </a-menu-item>
        <a-menu-item key="4" @click="updatePassword">
          <a-icon type="setting"/>
          <!-- <span>密码修改</span> -->
          <span>{{ $t('changePassword') }}</span>
        </a-menu-item>
        <a-menu-item key="5" @click="updateCurrentDepart">
          <a-icon type="cluster"/>
          <!-- <span>切换部门</span> -->
          <span>{{ $t('switchDepart') }}</span>
        </a-menu-item>
        <a-menu-item key="6" @click="clearCache">
          <a-icon type="sync"/>
          <!-- <span>清理缓存</span> -->
          <span>{{ $t('clean') }}</span>
        </a-menu-item>
        <!-- <a-menu-item key="2" disabled>
          <a-icon type="setting"/>
          <span>测试</span>
        </a-menu-item>
        <a-menu-divider/>-->
        <a-menu-item key="3">
          <a href="javascript:;" @click="handleLogout">
            <a-icon type="logout"/>
            <!-- <span>退出登录</span> -->
            <span>{{ $t('login-out') }}</span>
          </a>
        </a-menu-item>
      </a-menu>
    </a-dropdown>
    <span class="action">
      <a class="logout_title" href="javascript:;" @click="handleLogout">
        <a-icon type="logout"/>
        <!-- <span v-if="isDesktop()">&nbsp;退出登录</span> -->
        <span v-if="isDesktop()">&nbsp;{{ $t('login-out') }}</span>
      </a>
    </span>
    <user-password ref="userPassword"></user-password>
    <!-- <depart-select ref="departSelect" :closable="true" title="部门切换"></depart-select> -->
    <depart-select ref="departSelect" :closable="true" :title="$t('switchDepart')"></depart-select>
    <!-- <setting-drawer ref="settingDrawer" :closable="true" title="系统设置"></setting-drawer> -->
    <setting-drawer ref="settingDrawer" :closable="true" :title="$t('setting')"></setting-drawer>
  </div>
</template>

<script setup>
  import { ref, computed, onMounted, watch } from 'vue'
  import { useRouter } from 'vue-router'
  import { message, Modal } from 'ant-design-vue'
  import HeaderNotice from './HeaderNotice.vue'
  import UserPassword from './UserPassword.vue'
  import SettingDrawer from '@/components/setting/SettingDrawer.vue'
  import DepartSelect from './DepartSelect.vue'
  import { mixinDevice } from '@/utils/mixin.js'
  import { getFileAccessHttpUrl, getAction } from '@/api/manage'
  import { useUserStore } from '@/stores/user'
  import useAppStore from '@/stores/app'
  import { UI_CACHE_DB_DICT_DATA } from '@/store/mutation-types'

  // 获取store实例
  const userStore = useUserStore()
  const appStore = useAppStore()
  const router = useRouter()

  // 定义属性
  const props = defineProps({
    theme: {
      type: String,
      required: false,
      default: 'dark'
    }
  })

  // 使用ref创建响应式数据
  const searchMenuOptions = ref([])
  const searchMenuComp = ref('span')
  const searchMenuVisible = ref(false)
  const shows = ref(false)
  
  // 组件引用
  const userPassword = ref(null)
  const departSelect = ref(null)
  const settingDrawer = ref(null)

  // 混入的方法和属性
  const { isDesktop, isMobile, device } = mixinDevice

  // 计算属性
  const permissionMenuList = computed(() => userStore.permissionList)
  const nickname = computed(() => userStore.nickname)
  const avatar = computed(() => userStore.avatar)
  const userInfo = computed(() => userStore.userInfo)

  // 生命周期钩子
  onMounted(() => {
    // 如果是单点登录模式
    if (process.env.VUE_APP_SSO == 'true') {
      const depart = userInfo.value.orgCode
      if (!depart) {
        updateCurrentDepart()
      }
    }

    // 初始化搜索菜单选项
    const lists = []
    searchMenus(lists, permissionMenuList.value)
    searchMenuOptions.value = [...lists]
  })

  // 监听device变化
  watch(() => device.value, () => {
    searchMenuVisible.value = false
    searchMenuComp.value = isMobile() ? 'a-modal' : 'span'
  }, { immediate: true })

  /* update_begin author:zhaoxin date:20191129 for: 做头部菜单栏导航 */
  const showClick = () => {
    searchMenuVisible.value = true
  }

  const hiddenClick = () => {
    shows.value = false
  }
  /* update_end author:zhaoxin date:20191129 for: 做头部菜单栏导航 */

  const getAvatar = () => {
    return getFileAccessHttpUrl(avatar.value)
  }

  const handleLogout = () => {
    Modal.confirm({
      title: 'login-out-title',
      content: 'login-out-message' + '?',
      onOk() {
        return userStore.Logout({}).then(() => {
          router.push({ path: '/user/login' })
        }).catch(err => {
          message.error({
            title: '错误',
            description: err.message
          })
        })
      },
      onCancel() {
      }
    })
  }

  const updatePassword = () => {
    const username = userInfo.value.username
    userPassword.value.show(username)
  }

  const updateCurrentDepart = () => {
    departSelect.value.show()
  }

  const systemSetting = () => {
    settingDrawer.value.showDrawer()
  }

  /* update_begin author:zhaoxin date:20191129 for: 做头部菜单栏导航 */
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

  const filterOption = (input, option) => {
    return option.children[0].text.toLowerCase().indexOf(input.toLowerCase()) >= 0
  }

  // update_begin author:sunjianlei date:20191230 for: 解决外部链接打开失败的问题
  const searchMethods = (value) => {
    const route = searchMenuOptions.value.filter(item => item.id === value)[0]
    if (route.meta.internalOrExternal === true || route.component.includes('layouts/IframePageView')) {
      window.open(route.meta.url, '_blank')
    } else {
      router.push({ path: route.path })
    }
    searchMenuVisible.value = false
  }
  // update_end author:sunjianlei date:20191230 for: 解决外部链接打开失败的问题

  /* update_begin author:liushaoqian date:20200507 for: 刷新缓存 */
  const clearCache = () => {
    getAction('sys/dict/refleshCache').then((res) => {
      if (res.success) {
        // 重新加载缓存
        getAction('sys/dict/queryAllDictItems').then((res) => {
          if (res.success) {
            localStorage.removeItem(UI_CACHE_DB_DICT_DATA)
            localStorage.setItem(UI_CACHE_DB_DICT_DATA, JSON.stringify(res.result))
          }
        })
        message.success('cache-success' + '!')
      }
    }).catch(e => {
      message.warn('cache-fail' + '!')
      console.log('刷新失败', e)
    })
  }
  /* update_end author:liushaoqian date:20200507 for: 刷新缓存 */
</script>

<style lang="less">
  /* update_begin author:zhaoxin date:20191129 for: 让搜索框颜色能随主题颜色变换*/
  /* update-begin author:sunjianlei date:20191220 for: 解决全局样式冲突问题 */
  .user-wrapper .search-input {
    width: 180px;
    color: inherit;

    :deep(.ant-select-selection) {
      background-color: inherit;
      border: 0;
      border-bottom: 1px solid white;
      &__placeholder, &__field__placeholder {
        color: inherit;
      }
    }
  }
  /* update-end author:sunjianlei date:20191220 for: 解决全局样式冲突问题 */
  /* update_end author:zhaoxin date:20191129 for: 让搜索框颜色能随主题颜色变换*/
</style>

<style scoped>
  .logout_title {
    color: inherit;
    text-decoration: none;
  }
</style>
