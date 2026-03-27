<template>
  <div class="logo">
    <router-link :to="{name:'dashboard'}">

      <!-- update-begin- author:sunjianlei --- date:20190814 --- for: logo颜色根据主题颜色变化 -->
<!--      <img v-if="navTheme === 'dark'" src="~@/assets/logo-white.png" alt="logo">-->
<!--      <img v-else src="~@/assets/ruibo.png" alt="logo">-->
      <!-- update-begin- author:sunjianlei --- date:20190814 --- for: logo颜色根据主题颜色变化 -->

      <!-- <h1 v-if="showTitle">{{ title }}</h1> -->
      <h1 v-if="showTitle">{{ $store.getters.logoName }}</h1>
      <!-- <h1><img :src="$store.getters.logoImg" alt=""></h1> -->
    </router-link>
  </div>
</template>

<script>
  import { mixin } from '@/utils/mixin.js'

  export default {
    name: 'Logo',
    mixins: [mixin],
    props: {
      title: {
        type: String,
        default: '',
        required: false
      },
      showTitle: {
        type: Boolean,
        default: true,
        required: false
      }
    }
  }
</script>
<style lang="less" scoped>
  /*缩小首页布 局顶部的高度*/
  @height: 45px;

  .sider {
    box-shadow: none !important;
    .logo {
      height: @height !important;
      line-height: @height !important;
      box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08) !important;
      transition: background 300ms;
      a {
        color: white;
        line-height: @height;
        &:hover {
          color: rgba(255, 255, 255, 0.8);
        }
      }
      img {
        width: 60px;
      }
      h1{
        height: 100%;
        font-size: 20px;
        line-height: @height;
      }
    }

    &.light .logo {
      background-color: @primary-color;
      h1 {
        width: 70%;
        height: 50px;
        margin-left: 50%;
        transform: translateX(-50%);
        position: relative;
        img {
          width: 100%;
          height: 100%;
          position: absolute;
          bottom: 4px;
          left: 0;
        }
      }
    }
  }
</style>