<template>
  <a-config-provider :locale="locale">
    <div id="app">
      <router-view v-if="isRouterAlive" />
    </div>
  </a-config-provider>
</template>
<script>
import zhCN from 'ant-design-vue/lib/locale-provider/zh_CN'
import enUS from 'ant-design-vue/lib/locale-provider/en_US'
import jaJP from 'ant-design-vue/lib/locale-provider/ja_JP'
import enquireScreen from '@/utils/device'
import { setup } from '@/components/lang/locale'
import test from '@/components/lang/test'
import { getAction } from '@/api/manage'

export default {
  data() {
    return {
      locale: zhCN,
      isRouterAlive: true,
      dictItem: []
    }
  },
  watch: {
    '$store.state.app.lang': {
      handler: function(newVal, oldVal) {
        this.setLanguage(newVal)
      }
    }
  },
  provide() {
    return {
      reload: this.reload
    }
  },
  created() {
    let that = this
    enquireScreen(deviceType => {
      // tablet
      if (deviceType === 0) {
        that.$store.commit('TOGGLE_DEVICE', 'mobile')
        that.$store.dispatch('setSidebar', false)
      }
      // mobile
      else if (deviceType === 1) {
        that.$store.commit('TOGGLE_DEVICE', 'mobile')
        that.$store.dispatch('setSidebar', false)
      } else {
        that.$store.commit('TOGGLE_DEVICE', 'desktop')
        that.$store.dispatch('setSidebar', true)
      }
    })

    that.getLanguageDict()
    let Language = window.localStorage.getItem('Language')

    if (Language) {
      that.$store.dispatch('setLanguage', Language)
    } else {
      that.$store.dispatch('setLanguage', 'zh')
    }

    let SystemPattern = window.localStorage.getItem('SystemPattern')
    if (SystemPattern) {
      that.$store.dispatch('setSystemPattern', SystemPattern)
    }
    this.initLogo()

    var link = document.querySelector("link[rel*='icon']") || document.createElement("link");
    link.type = "image/x-icon";
    link.rel = "shortcut icon";
    link.href = this.$store.getters.logoIco;  //icon图标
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
    that.initUnit()
    that.getUnit()
  },
  methods: {
    getUnit() { // 获取单位换算字典
      getAction(`/sys/dict/getDictItems/alternate_unit`).then(res=>{
        if (res.success && res.result) {
          this.dictItem = res.result
          this.$store.dispatch('UnitItem', this.dictItem)
        }
      })
    },
    initUnit() { // 获取系统单位
       let lengthUnit = window.localStorage.getItem('lengthUnit')
       let weightUnit = window.localStorage.getItem('weightUnit')
       if(lengthUnit) {
        this.$store.dispatch('ToggleLengthUnit', lengthUnit)
       } else {
        this.$store.dispatch('ToggleLengthUnit', 'CM')
       }

       if(weightUnit) {
        this.$store.dispatch('ToggleWeightUnit', weightUnit)
       } else {
        this.$store.dispatch('ToggleWeightUnit', 'KG')
       }
       
      //  console.log(this.$store.state.app.lengthUnit,this.$store.state.app.weightUnit,8798)
    },
    getLanguageDict() {
      // 获取后台字典
      let url = '/base/baseMultilingual/listAll'
      getAction(url).then((res)=>{
        let dictList = res.result
        let zh = dictList.zh
        let en = dictList.en
        this.$i18n.mergeLocaleMessage('zh', zh)
        this.$i18n.mergeLocaleMessage('en', en)
      })
        // mergeLocaleMessage( locale, message )将语言环境信息 locale 合并到已注册的语言环境信息中
        // let en = zhCN
        // this.$i18n.mergeLocaleMessage('en', en)
        // let zh = test.zh
        // this.$i18n.mergeLocaleMessage('zh', zh)
        // console.log(888888888888,en)
    },

    initLogo(){
      if(!this.$store.getters.logoName){
        getAction('/sys/common/loginLogo').then((res)=>{
          if(res.success){
            this.$store.commit('SET_LOGIN_LOGO_IMG', res.result?res.result.loginLogoImg:null)
            window.localStorage.setItem('loginLogoImg', res.result?res.result.loginLogoImg:null)
            this.$store.commit('SET_LOGO_NAME', res.result?res.result.logoName:null)
            window.localStorage.setItem('logoName', res.result?res.result.logoName:null)
            this.$store.commit('SET_LOGO_ICO', res.result?res.result.logoIco:null)
            window.localStorage.setItem('logoIco', res.result?res.result.logoIco:null)
          }
        })
      }
    },
    reload() {
      this.isRouterAlive = false
      this.$nextTick(function() {
        this.isRouterAlive = true
      })
    },
    //设置多语言
    setLanguage(lang) {
      switch (lang) {
        case 'zh':
          this.locale = zhCN
          break
        case 'en':
        default:
          this.locale = enUS
          break
      }
    }
  }
}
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