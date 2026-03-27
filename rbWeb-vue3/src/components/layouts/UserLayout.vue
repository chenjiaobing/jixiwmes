<template>
  <div class="back" v-if="PROJECT_TYPE == 'BDT' || PROJECT_TYPE == 'MG'">
    <route-view></route-view>
  </div>
  <div id="userLayout" :class="['user-layout-wrapper', device]" v-else>
    <div class="container" :style="setBgColor()">
      <route-view></route-view>
    </div>
  </div>
</template>

<script>
  import RouteView from "@/components/layouts/RouteView"
  import { mixinDevice } from '@/utils/mixin.js'

  export default {
    name: "UserLayout",
    components: { RouteView },
    mixins: [mixinDevice],
    data () {
      return {}
    },
    mounted () {
      document.body.classList.add('userLayout')
    },
    beforeUnmount () {
      document.body.classList.remove('userLayout')
    },
    methods: {
        setBgColor () {
          // return {background:"#f0f2f5 url('../../') no-repeat 50%"}
          return {background:'#f0f2f5 url('+this.$store.getters.loginLogoImg+') no-repeat 50%'}
        },
      }
    }
</script>

<style scoped>
.back {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(270deg, #1AE4CC 0%, #5D5FEF 100%);
}

.back .main {
  background: #FFFFFF;
  box-shadow: 4px 4px 40px rgba(0, 0, 0, 0.3);
  border-radius: 40px;
  overflow: hidden;
}

#userLayout.user-layout-wrapper {
  height: 100%;
}

#userLayout.user-layout-wrapper.mobile .container .main {
  max-width: 368px;
  width: 98%;
}

#userLayout.user-layout-wrapper .container {
  width: 100%;
  min-height: 100%;
  background: #f0f2f5 no-repeat 50%;
  background-size: 100%;
  padding: 110px 0 144px;
  position: relative;
}

#userLayout.user-layout-wrapper .container a {
  text-decoration: none;
}

#userLayout.user-layout-wrapper .container .top {
  text-align: center;
}

#userLayout.user-layout-wrapper .container .top .header {
  height: 44px;
  line-height: 44px;
}

#userLayout.user-layout-wrapper .container .top .header .badge {
  position: absolute;
  display: inline-block;
  line-height: 1;
  vertical-align: middle;
  margin-left: -12px;
  margin-top: -10px;
  opacity: 0.8;
}

#userLayout.user-layout-wrapper .container .top .header .logo {
  height: 44px;
  vertical-align: top;
  margin-right: 16px;
  border-style: none;
}

#userLayout.user-layout-wrapper .container .top .header .title {
  font-size: 33px;
  color: rgba(0, 0, 0, .85);
  font-family: "Chinese Quote", -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Helvetica Neue", Helvetica, Arial, sans-serif, "Apple Color Emoji", "Segoe UI Emoji", "Segoe UI Symbol";
  font-weight: 600;
  position: relative;
  top: 2px;
}

#userLayout.user-layout-wrapper .container .top .desc {
  font-size: 14px;
  color: rgba(0, 0, 0, 0.45);
  margin-top: 12px;
  margin-bottom: 40px;
}

#userLayout.user-layout-wrapper .container .main {
  min-width: 260px;
  width: 368px;
  position: fixed;
  right: 15%;
  top: 30%;
}

#userLayout.user-layout-wrapper .container .footer {
  position: absolute;
  width: 100%;
  bottom: 0;
  padding: 0 16px;
  margin: 48px 0 24px;
  text-align: center;
}

#userLayout.user-layout-wrapper .container .footer .links {
  margin-bottom: 8px;
  font-size: 14px;
}

#userLayout.user-layout-wrapper .container .footer .links a {
  color: rgba(0, 0, 0, 0.45);
  transition: all 0.3s;
}

#userLayout.user-layout-wrapper .container .footer .links a:not(:last-child) {
  margin-right: 40px;
}

#userLayout.user-layout-wrapper .container .footer .copyright {
  color: rgba(0, 0, 0, 0.45);
  font-size: 14px;
}
</style>
