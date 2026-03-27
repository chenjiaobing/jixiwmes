<template>
  <a-config-provider :locale="locale">
    <div id="app">
      <router-view v-if="isRouterAlive" />
    </div>
  </a-config-provider>
</template>
<script setup>
import { ref, watch, onMounted, provide } from 'vue'
import { useStore } from 'vuex'
import zhCN from 'ant-design-vue/es/locale/zh_CN'
import enUS from 'ant-design-vue/es/locale/en_US'
import jaJP from 'ant-design-vue/es/locale/ja_JP'
import enquireScreen from '@/utils/device'
import { setup } from '@/components/lang/locale'
import test from '@/components/lang/test'
import { getAction } from '@/api/manage'

const store = useStore()
const locale = ref(zhCN)
const isRouterAlive = ref(true)
const dictItem = ref([])

const reload = () => {
  isRouterAlive.value = false
  setTimeout(() => {
    isRouterAlive.value = true
  }, 0)
}

provide('reload', reload)

const getUnit = () => { // 获取单位换算字典
  getAction(`/sys/dict/getDictItems/alternate_unit`).then(res=>{
    if (res.success && res.result) {
      dictItem.value = res.result
      store.dispatch('UnitItem', dictItem.value)
    }
  })
}

const initUnit = () => { // 获取系统单位
  let lengthUnit = window.localStorage.getItem('lengthUnit')
  let weightUnit = window.localStorage.getItem('weightUnit')
  if(lengthUnit) {
    store.dispatch('ToggleLengthUnit', lengthUnit)
  } else {
    store.dispatch('ToggleLengthUnit', 'CM')
  }

  if(weightUnit) {
    store.dispatch('ToggleWeightUnit', weightUnit)
  } else {
    store.dispatch('ToggleWeightUnit', 'KG')
  }
  
  //  console.log(this.$store.state.app.lengthUnit,this.$store.state.app.weightUnit,8798)
}

const getLanguageDict = () => {
  // 获取后台字典
  let url = '/base/baseMultilingual/listAll'
  getAction(url).then((res)=>{
    let dictList = res.result
    let zh = dictList.zh
    let en = dictList.en
    store.dispatch('mergeLocaleMessage', { locale: 'zh', message: zh })
    store.dispatch('mergeLocaleMessage', { locale: 'en', message: en })
  })
  // mergeLocaleMessage( locale, message )将语言环境信息 locale 合并到已注册的语言环境信息中
  // let en = zhCN
  // this.$i18n.mergeLocaleMessage('en', en)
  // let zh = test.zh
  // this.$i18n.mergeLocaleMessage('zh', zh)
  // console.log(888888888888,en)
}

const initLogo = () => {
  if(!store.getters.logoName) {
    getAction('/sys/common/loginLogo').then((res)=>{
      if(res.success) {
        store.commit('SET_LOGIN_LOGO_IMG', res.result?res.result.loginLogoImg:null)
        window.localStorage.setItem('loginLogoImg', res.result?res.result.loginLogoImg:null)
        store.commit('SET_LOGO_NAME', res.result?res.result.logoName:null)
        window.localStorage.setItem('logoName', res.result?res.result.logoName:null)
        store.commit('SET_LOGO_ICO', res.result?res.result.logoIco:null)
        window.localStorage.setItem('logoIco', res.result?res.result.logoIco:null)
      }
    })
  }
}

const setLanguage = (lang) => {
  switch (lang) {
    case 'zh':
      locale.value = zhCN
      break
    case 'en':
    default:
      locale.value = enUS
      break
  }
}

watch(
  () => store.state.app.lang,
  (newVal, oldVal) => {
    setLanguage(newVal)
  }
)

onMounted(() => {
  enquireScreen(deviceType => {
    // tablet
    if (deviceType === 0) {
      store.commit('TOGGLE_DEVICE', 'mobile')
      store.dispatch('setSidebar', false)
    }
    // mobile
    else if (deviceType === 1) {
      store.commit('TOGGLE_DEVICE', 'mobile')
      store.dispatch('setSidebar', false)
    } else {
      store.commit('TOGGLE_DEVICE', 'desktop')
      store.dispatch('setSidebar', true)
    }
  })

  getLanguageDict()
  let Language = window.localStorage.getItem('Language')

  if (Language) {
    store.dispatch('setLanguage', Language)
  } else {
    store.dispatch('setLanguage', 'zh')
  }

  let SystemPattern = window.localStorage.getItem('SystemPattern')
  if (SystemPattern) {
    store.dispatch('setSystemPattern', SystemPattern)
  }
  initLogo()

  var link = document.querySelector("link[rel*='icon']") || document.createElement("link");
  link.type = "image/x-icon";
  link.rel = "shortcut icon";
  link.href = store.getters.logoIco;  //icon图标
  document.getElementsByTagName("head")[0].appendChild(link);
  
  //获取本地缓存中的语言配置，并切换
  // let language = this.$ls.get("language");
  // let language = window.localStorage.getItem('Language')
  // if (language == 'zh') {
  //   this.locale = zhCN
  // } else if (language == 'en') {
  //   this.locale = enUS
  // } else if (language == 'ja') {
  //   this.locale = jaJP
  // }
  initUnit()
  getUnit()
})
</script>
<style>
#app {
  height: 100%;
}
body{
    font-family: SFPro !important;
}
/*操作按钮分割线和字体hover颜色*/
.action-hide span:last-of-type .ant-divider-vertical {
  display: none;
}
.action-hide a:hover {
  color: #ff6666;
}
</style>
