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
        >{{site.meta.title}}</a-select-option>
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
        <template v-slot:overlay>
<a-menu  class="user-dropdown-menu-wrapper">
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
            <span>{{$t('setting')}}</span>
          </a-menu-item>
          <a-menu-item key="4" @click="updatePassword">
            <a-icon type="setting" />
            <!-- <span>密码修改</span> -->
            <span>{{$t('changePassword')}}</span>
          </a-menu-item>
          <a-menu-item key="5" @click="updateCurrentDepart">
            <a-icon type="cluster" />
            <!-- <span>切换部门</span> -->
            <span>{{$t('switchDepart')}}</span>
          </a-menu-item>
          <a-menu-item key="6" @click="clearCache">
            <a-icon type="sync" />
            <!-- <span>清理缓存</span> -->
            <span>{{$t('clean')}}</span>
          </a-menu-item>
          <a-menu-item key="7">
            <a href="javascript:" @click="handleLogout">
              <a-icon type="logout" />
              <!-- <span>退出登录</span> -->
              <span>{{$t('login-out')}}</span>
            </a>
          </a-menu-item>
        </a-menu>
</template>
      </a-dropdown>
    </div>
    <user-password ref="userPassword"></user-password>
    <depart-select ref="departSelect" :closable="true" :title="$t('switchDepart')"></depart-select>
    <setting-drawer ref="settingDrawer" :closable="true" :title="$t('setting')"></setting-drawer>
  </div>
</template>

<script>
import UserMenu from '../tools/UserMenu'
import HeaderNotice from '../tools/HeaderNotice'
import UserPassword from '../tools/UserPassword'
import SettingDrawer from "@/components/setting/SettingDrawer";
import SMenu from '../menu/'
import Logo from '../tools/Logo'
import { mapActions, mapGetters, mapState } from 'vuex'
import DepartSelect from '../tools/DepartSelect'
import { getFileAccessHttpUrl, getAction } from '@/api/manage'
import { mixin } from '@/utils/mixin.js'
import { initDictOptions } from '@comp/dict/JDictSelectUtil'

export default {
  name: 'GlobalHeader',
  components: {
    DepartSelect,
    HeaderNotice,
    UserPassword,
    SettingDrawer,
    UserMenu,
    SMenu,
    Logo
  },
  mixins: [mixin],
  props: {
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
  },
  data() {
    return {
      searchMenuOptions: [],
      searchMenuComp: 'span',
      searchMenuVisible: false,
      BDTurl: '',
      dowFlag: false,
      dowFlagImg:"",
    }
  },
  watch: {},
  computed: {
    ...mapState({
      // 后台菜单
      permissionMenuList: state => state.user.permissionList
    })
  },
  created() {
    let lists = []
    this.searchMenus(lists, this.permissionMenuList)
    this.searchMenuOptions = [...lists]
  },
  mounted() {
    this.init()
    console.log(1232222222222222222222222222222)
    if (import.meta.env.VITE_APP_SSO == 'true') {
      let depart = this.userInfo().orgCode
      if (!depart) {
        this.updateCurrentDepart()
      }
    }
  },
  methods: {
    ...mapActions(['Logout']),
    ...mapGetters(['nickname', 'avatar', 'userInfo']),
    init() {
      getAction(`/sys/dict/getDictText/${'version_info'}/${'path'}`).then(res=>{
        console.log(res.result,'----');
        this.dowFlagImg = res.result
      })
    },
    mouseenteDow() {
      // console.log('鼠标移入了')
      this.dowFlag = true
    },
    mouseleaveDow() {
      // console.log('鼠标移出了')
      this.dowFlag = false
    },
    getAvatar() {
      return getFileAccessHttpUrl(this.avatar())
    },
    filterOption(input, option) {
      return option.componentOptions.children[0].text.toLowerCase().indexOf(input.toLowerCase()) >= 0
    },
    searchMethods(value) {
      let route = this.searchMenuOptions.filter(item => item.id === value)[0]
      if (route.meta.internalOrExternal === true || route.component.includes('layouts/IframePageView')) {
        window.open(route.meta.url, '_blank')
      } else {
        this.$router.push({ path: route.path })
      }
    },
    searchMenus(arr, menus) {
      for (let i of menus) {
        if (!i.hidden && 'layouts/RouteView' !== i.component) {
          arr.push(i)
        }
        if (i.children && i.children.length > 0) {
          this.searchMenus(arr, i.children)
        }
      }
    },
    handleLogout() {
      const that = this
      this.$confirm({
        // title: '提示',
        title: this.$t('login-out-title'),
        // content: '真的要注销登录吗 ?',
        content: this.$t('login-out-message') + '?',
        onOk() {
          return that
            .Logout({})
            .then(() => {
              // update-begin author:wangshuai date:20200601 for: 退出登录跳转登录页面
              that.$router.push({ path: '/user/login' })
              // update-end author:wangshuai date:20200601 for: 退出登录跳转登录页面
              //window.location.reload()
            })
            .catch(err => {
              that.$message.error({
                title: '错误',
                description: err.message
              })
            })
        },
        onCancel() {}
      })
    },
    clearCache() {
      getAction('sys/dict/refleshCache')
        .then(res => {
          if (res.success) {
            //重新加载缓存
            getAction('sys/dict/queryAllDictItems').then(res => {
              if (res.success) {
                Vue.ls.remove(UI_CACHE_DB_DICT_DATA)
                Vue.ls.set(UI_CACHE_DB_DICT_DATA, res.result, 7 * 24 * 60 * 60 * 1000)
              }
            })
            // this.$message.success("刷新缓存完成！");
            this.$message.success(this.$t('cache-success') + '!')
          }
        })
        .catch(e => {
          // this.$message.warn("刷新缓存失败！");
          this.$message.warn(this.$t('cache-fail') + '!')
          console.log('刷新失败', e)
        })
    },
    updatePassword() {
        let username = this.userInfo().username
        this.$refs.userPassword.show(username)
    },
    updateCurrentDepart() {
      this.$refs.departSelect.show()
    },
    systemSetting() {
      this.$refs.settingDrawer.showDrawer()
    },
  }
}
</script>

<style scoped>
.header {
  width: 100%;
  height: 100%;
  padding-left: 10px;
  margin-top:10px;
  background-color: #F2F5F8;
}

.header .search-input {
  width: 200px;
}

.header .search-input :deep(.ant-select-selection--single) {
  border-radius: 20px;
}

.header .header_left {
  width: 200px;
  display: inline-block;
  margin-left: 10px;
  position: relative;
}

.header .header_right {
  float: right;
  margin-right: 20px;
}

.header .header_right .action {
  width: 35px;
  height: 35px;
  cursor: pointer;
}

.header .header_right .avatar {
  margin: 0px 10px;
}

.header .header_right .nickname {
  font-size:20px;
  font-weight: 700;
}

.header .dowImgBoy2 {
  text-align: center;
  border-radius: 10px;
  font-size: 12px;
  padding:3px 5px;
  box-sizing: border-box;
  position: absolute;
  right: 160px;
  top: 7px;
}

.header .dowImgBoy2 .language-box1 {
  width: 30px;
  height: 30px;
}

.header .dowImgBoy2 .language-box1 img {
  width: 70%;
  height: 70%;
}

.header .dowImgBoy2 .dowImg2 {
  position: absolute;
  top: 50px;
  right: 10px;
}

.user-dropdown-menu-wrapper.ant-dropdown-menu {
  border-radius:15px !important;
}

.ant-dropdown-menu-item > .anticon:first-child {
  font-size: 14px;
  margin-right: 15px !important;
}

:deep(.ant-dropdown-menu-item) {
  text-align:center;
  width: 140px;
}
</style>
<style scoped>

</style>
