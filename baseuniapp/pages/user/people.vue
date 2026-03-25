<template>
  <view>
    <scroll-view scroll-y class="page">
      <!-- 头部logo-->
      <view class="UCenter-bg">
        <image :src="personalList.avatar" class="png round animation-slide-right margin-bottom-sm"
               mode="scaleToFill" :style="[{animationDelay: '0.1s'}]"></image>
        <image src="https://static.jeecg.com/upload/test/wave_1595818053612.gif" mode="scaleToFill"
               class="gif-wave"></image>
      </view>
      <view class="padding flex text-center text-grey bg-white shadow-warp">
        <!-- <view class="flex flex-sub flex-direction solid-right animation-slide-top"
          :style="[{animationDelay: '0.2s'}]">
          <view class="text-xl text-orange">{{personalList.username}}</view>
          <view class="margin-top-sm"><text class="cuIcon-people"></text> 用户</view>
        </view>

        <view class="flex flex-sub flex-direction animation-slide-top" :style="[{animationDelay: '0.2s'}]">
          <view class="text-xl text-green">{{personalList.post?personalList.post:'员工'}}</view>
          <view class="margin-top-sm"><text class="cuIcon-news"></text> 职务</view>
        </view> -->
      </view>
      <!-- 列表list-->
      <view class="cu-list menu card-menu margin-top-xl margin-bottom-xl shadow-lg radius">
        <navigator class="cu-item arrow animation-slide-bottom" url="/pages/rebo/task?type=10"
                   :style="[{animationDelay: '0.3s'}]">
          <view class="content">
            <image src="../../static/wait.png"
                   style="margin-left:10upx;margin-right:18upx;width:28upx;height:28upx"></image>
            <text class="text-grey">未开工任务</text>
          </view>
        </navigator>
        <navigator class="cu-item arrow animation-slide-bottom" url="/pages/rebo/task?type=20"
                   :style="[{animationDelay: '0.4s'}]">
          <view class="content">
            <image src="../../static/doing.png"
                   style="margin-left:10upx;margin-right:18upx;width:28upx;height:28upx"></image>
            <text class="text-grey">进行中任务</text>
          </view>
        </navigator>
        <navigator class="cu-item arrow animation-slide-bottom" url="/pages/rebo/task?type=40"
                   :style="[{animationDelay: '0.5s'}]">
          <view class="content">
            <image src="../../static/complete.png"
                   style="margin-left:10upx;margin-right:18upx;width:28upx;height:28upx"></image>
            <text class="text-grey">已完工任务</text>
          </view>
        </navigator>
        <navigator class="cu-item arrow animation-slide-bottom" url="/pages/user/userdetail"
                   :style="[{animationDelay: '0.6s'}]">
          <view class="content">
            <text class="cuIcon-settingsfill text-cyan"></text>
            <text class="text-grey">设置</text>
          </view>
        </navigator>

        <!-- <navigator class="cu-item arrow animation-slide-bottom" :style="[{animationDelay: '0.7s'}]"
          url="/pages/user/userexit" hover-class="none">
          <view class="content">
            <text class="cuIcon-exit text-cyan"></text>
            <text class="text-grey">退出</text>
          </view>
        </navigator> -->
      </view>
      <view class="cu-tabbar-height"></view>
    </scroll-view>
  <Ywatermark></Ywatermark> </view>
</template>

<script>
import { defineComponent, ref, watch, onMounted, onLoad, getCurrentInstance } from 'vue'
import api from '@/api/api'

export default defineComponent({
  name: "people",
  props: {
    cur: {
      type: [String, Number],
      default: ''
    }
  },
  setup(props) {
    const instance = getCurrentInstance()
    const globalProperties = instance.appContext.config.globalProperties
    
    // 响应式数据
    const personalList = ref({
      avatar: '',
      realname: '',
      username: '',
      post: ''
    })
    
    const positionUrl = ref('/sys/position/list')
    const departUrl = ref('/sys/user/userDepartList')
    const userUrl = ref('/sys/user/queryById')
    const postUrl = ref('/sys/position/queryByCode')
    const userId = ref('')
    const id = ref('')
    
    // 监听 cur 属性变化
    watch(() => props.cur, (newVal) => {
      console.log('watch', newVal)
      // userId.value = store.getters.userid;
      // load()
    }, {
      immediate: true
    })
    
    // 方法
    const getpost = (code) => {
      if (!code || code.length == 0) {
        personalList.value.post = '员工'
        return false;
      }
      globalProperties.$http.get(postUrl.value, {
        params: {
          code: code
        }
      }).then(res => {
        console.log("postUrl", res)
        if (res.data.success) {
          personalList.value.post = res.data.result.name
        }
      }).catch(err => {
        console.log(err);
      });
    }
    
    // 生命周期钩子
    onMounted(() => {
      // 挂载后的逻辑
    })
    
    onLoad(() => {
      // 加载时的逻辑
    })
    
    return {
      personalList,
      positionUrl,
      departUrl,
      userUrl,
      postUrl,
      userId,
      id,
      getpost
    }
  }
})
</script>

<style>
.UCenter-bg {
  /* #ifdef MP-WEIXIN */
  background-image: url('https://static.jeecg.com/upload/test/blue_1595818030310.png');
  /* #endif */
  /* #ifndef MP-WEIXIN */
  background-image: url('/static/blue.png');
  /* #endif */
  background-size: cover;
  height: 400rpx;
  display: flex;
  justify-content: center;
  padding-top: 40rpx;
  overflow: hidden;
  position: relative;
  flex-direction: column;
  align-items: center;
  color: #fff;
  font-weight: 300;
  text-shadow: 0 0 3px rgba(0, 0, 0, 0.3);
}

.UCenter-bg text {
  opacity: 0.8;
}

.UCenter-bg image {
  width: 200rpx;
  height: 200rpx;
}

.UCenter-bg .gif-wave {
  position: absolute;
  width: 100%;
  bottom: 0;
  left: 0;
  z-index: 99;
  mix-blend-mode: screen;
  height: 100rpx;
}

map,
.mapBox {
  left: 0;
  z-index: 99;
  mix-blend-mode: screen;
  height: 100rpx;
}

map,
.mapBox {
  width: 750rpx;
  height: 300rpx;
}
</style>
