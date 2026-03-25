<template>
  <a-config-provider :locale="locale">
    <div id="app">
      <!-- 页面切换过渡动画 -->
      <transition name="page-transition" mode="out-in">
        <router-view v-if="isRouterAlive" />
      </transition>
      <!-- 全局加载组件 -->
      <a-spin
        :spinning="appStore.loading"
        :tip="t('加载中...')"
        size="large"
        class="global-spin"
      >
      </a-spin>
    </div>
  </a-config-provider>
</template>

<script setup>
import { ref, onMounted, watch, provide } from 'vue'
import { useI18n } from 'vue-i18n'
import zhCN from 'ant-design-vue/es/locale/zh_CN'
import enUS from 'ant-design-vue/es/locale/en_US'
import jaJP from 'ant-design-vue/es/locale/ja_JP'
import { useRouter } from 'vue-router'
import useAppStore from '@/stores/app'
import { useUserStore } from '@/stores/user'
import enquireScreen from '@/utils/device'
import { getAction } from '@/api/manage'

// 获取i18n实例
const { t } = useI18n()

const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

// 响应式数据
const locale = ref(zhCN)
const isRouterAlive = ref(true)
const dictItem = ref([])

// 提供reload方法
const reload = () => {
  isRouterAlive.value = false
  setTimeout(() => {
    isRouterAlive.value = true
  }, 0)
}
provide('reload', reload)

// 监听语言变化
watch(
  () => appStore.lang,
  (newVal) => {
    setLanguage(newVal)
  }
)

// 设置语言
const setLanguage = (lang) => {
  switch (lang) {
    case 'zh':
      locale.value = zhCN
      break
    case 'en':
    default:
      locale.value = enUS
      break
    case 'ja':
      locale.value = jaJP
      break
  }
}

// 初始化单位
const initUnit = () => {
  const lengthUnit = window.localStorage.getItem('lengthUnit')
  const weightUnit = window.localStorage.getItem('weightUnit')

  if (lengthUnit) {
    appStore.ToggleLengthUnit(lengthUnit)
  } else {
    appStore.ToggleLengthUnit('CM')
  }

  if (weightUnit) {
    appStore.ToggleWeightUnit(weightUnit)
  } else {
    appStore.ToggleWeightUnit('KG')
  }
}

// 初始化Logo - 延迟加载，避免阻塞页面渲染
const initLogo = () => {
  // 先使用本地存储的缓存数据
  const cachedLogoImg = window.localStorage.getItem('loginLogoImg')
  const cachedLogoName = window.localStorage.getItem('logoName')
  const cachedLogoIco = window.localStorage.getItem('logoIco')
  
  if (cachedLogoName) {
    appStore.setLoginLogoImg(cachedLogoImg)
    appStore.setLogoName(cachedLogoName)
    appStore.setLogoIco(cachedLogoIco)
  } else if (!appStore.logoName) {
    // 设置默认值为 JixiWMS，避免等待后端响应
    appStore.setLogoName('JixiWMS')
  }
  
  // 延迟发起后端请求更新数据
  setTimeout(() => {
    getAction('/sys/common/loginLogo').then((res) => {
      if (res.success) {
        appStore.setLoginLogoImg(res.result ? res.result.loginLogoImg : null)
        window.localStorage.setItem('loginLogoImg', res.result ? res.result.loginLogoImg : null)
        appStore.setLogoName(res.result ? res.result.logoName : 'JixiWMS')
        window.localStorage.setItem('logoName', res.result ? res.result.logoName : 'JixiWMS')
        appStore.setLogoIco(res.result ? res.result.logoIco : null)
        window.localStorage.setItem('logoIco', res.result ? res.result.logoIco : null)
      }
    }).catch(error => {
      console.error('获取Logo失败:', error)
      // 使用默认值，避免应用崩溃
      if (!appStore.logoName) {
        appStore.setLoginLogoImg(null)
        appStore.setLogoName('JixiWMS')
        appStore.setLogoIco(null)
      }
    })
  }, 1000) // 延迟1秒后发起请求，避免阻塞页面加载
}

// 获取单位换算字典 - 延迟加载
const getUnit = () => {
  // 延迟发起请求，避免阻塞页面加载
  setTimeout(() => {
    getAction('/sys/dict/getDictItems/alternate_unit').then(res => {
      if (res.success && res.result) {
        dictItem.value = res.result
        appStore.unitItem = dictItem.value
      }
    }).catch(error => {
      console.error('获取单位换算字典失败:', error)
      // 使用空数组作为默认值，避免应用崩溃
      dictItem.value = []
      appStore.unitItem = []
    })
  }, 2000) // 延迟2秒后发起请求，优先级较低
}

// 隐藏 index.html 中的加载动画
const hideLoader = () => {
  const loaderWrapper = document.getElementById('loader-wrapper')
  if (loaderWrapper) {
    document.body.classList.add('loaded')
    // 确保动画完成后移除元素
    setTimeout(() => {
      loaderWrapper.style.display = 'none'
    }, 1500)
  }
}

// 初始化
onMounted(() => {
  // 监听设备类型
  enquireScreen(deviceType => {
    // tablet
    if (deviceType === 0) {
      appStore.toggleDevice('mobile')
      appStore.setSidebar(false)
    }
    // mobile
    else if (deviceType === 1) {
      appStore.toggleDevice('mobile')
      appStore.setSidebar(false)
    } else {
      appStore.toggleDevice('desktop')
      appStore.setSidebar(true)
    }
  })

  // 初始化语言
  const Language = window.localStorage.getItem('Language')

  if (Language) {
    appStore.setLanguage(Language)
  } else {
    appStore.setLanguage('zh')
  }

  // 初始化系统模式
  const SystemPattern = window.localStorage.getItem('SystemPattern')
  if (SystemPattern) {
    appStore.setSystemPattern(SystemPattern)
  }

  // 初始化Logo - 使用延迟加载
  initLogo()

  // 设置favicon
  const link = document.querySelector("link[rel*='icon']") || document.createElement('link')
  link.type = 'image/x-icon'
  link.rel = 'shortcut icon'
  link.href = appStore.logoIco || '/favicon.ico' // 使用默认favicon
  document.getElementsByTagName('head')[0].appendChild(link)

  // 初始化单位
  initUnit()
  
  // 获取单位换算字典 - 使用延迟加载
  getUnit()
  
  // 隐藏加载动画 - 在应用初始化完成后
  hideLoader()
})
</script>

<style>
#app {
  height: 100%;
}
body {
  font-family: SFPro !important;
}
/*操作按钮分割线和字体hover颜色*/
.action-hide span:last-of-type .ant-divider-vertical {
  display: none;
}
.action-hide a:hover {
  color: #ff6666;
}
/* 全局加载样式 */
.global-spin {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(255, 255, 255, 0.8);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
  backdrop-filter: blur(2px);
}
.global-spin .ant-spin-text {
  color: #1890ff;
  font-size: 16px;
  margin-top: 16px;
}

/* 页面切换过渡动画 */
.page-transition-enter-active,
.page-transition-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-transition-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.page-transition-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}
</style>
