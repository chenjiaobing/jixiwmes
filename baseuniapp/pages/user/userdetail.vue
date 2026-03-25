<template>
  <view>
    <scroll-view scroll-y class="page">
      <!-- <cu-custom bgColor="bg-gradual-pink" :isBack="true">
        <block slot="backText">返回</block>
        <block slot="content">系统设置</block>
      </cu-custom> -->
      <!-- list列表 -->
      <view class="cu-list menu">
        <view class="cu-item animation-slide-bottom" :style="[{animationDelay: '0.2s'}]">
          <view class="content">
            <text class="text-grey">当前版本号</text>
          </view>
          <view class="action">
            <text class="text-grey">{{version}}</text>
          </view>
        </view>
        <view class="cu-item animation-slide-bottom" :style="[{animationDelay: '0.3s'}]">
          <view class="content">
            <text class="text-grey">最新版本号</text>
          </view>
          <view class="action">
            <text class="text-grey">{{newVersion}}</text>
          </view>
        </view>
        <view class="cu-item animation-slide-bottom" :style="[{animationDelay: '0.4s'}]">
          <view class="content">
            <text class="text-grey">检查更新</text>
          </view>
          <view class="action">
            <button class="cu-btn round bg-green" @click="update">检查更新</button>
          </view>
        </view>
        <view class="cu-item animation-slide-bottom" :style="[{animationDelay: '0.5s'}]">
          <view class="content">
            <text class="text-grey">当前访问IP地址</text>
          </view>
          <view class="action">
            <text class="text-grey">{{ip}}</text>
          </view>
        </view>
        <view class="cu-item animation-slide-bottom" :style="[{animationDelay: '0.6s'}]">
          <view class="content">
            <text class="text-grey">设置IP</text>
          </view>
          <view class="action" style="padding: 0 10upx;">
            <input placeholder="请输入" v-model="newIp" name="input"></input>
          </view>
          <button class="cu-btn round bg-green" @click="setIp">确认</button>
        </view>
        <view class="cu-item animation-slide-bottom" :style="[{animationDelay: '0.7s'}]">
          <view class="content">
            <text class="text-grey">访问IP地址示例</text>
          </view>
          <view class="action">
            <text class="text-grey">{{sample}}</text>
          </view>
        </view>
      </view>
    </scroll-view>
  <Ywatermark></Ywatermark> </view>
</template>

<script>
import api from '@/api/api.js'
import tip from '@/common/util/tip.js';
export default {
  data() {
    return {
      version: '', // 当前版本
      newVersion: '', // 最新版本
      url: '', // 最新版本下载地址
      ip: '',
      newIp: '',
      sample: 'http://61.184.93.69:9999', // ip示例
    };
  },
  onLoad() {
    let that = this
    that.ip = uni.getStorageSync('baseIp')
    if (!that.ip) {
      that.newIp = that.sample
      uni.showToast({
        icon: 'none',
        title: '请设置当前访问IP地址！',
      });
    } else {
      that.newIp = that.ip
      // #ifdef APP-PLUS
      that.$http.get('/sys/dict/getDictItems/version_info').then(res => {
        if (res.data.success) {
          plus.runtime.getProperty(plus.runtime.appid, function(wgtinfo) {
            that.version = wgtinfo.version
            let version = ''
            let url = ''
            res.data.result.forEach(item => {
              if (item.value === 'version') {
                version = item.title
              }
              if (item.value === 'path') {
                url = item.title
              }
            })
            that.newVersion = version
            that.url = url
          });
        } else {
          uni.showToast({
            icon: 'none',
            title: '信息获取失败，请重新进入！',
          });
        }
      })
      // #endif
    }
  },
  methods: {
    setIp() {
		console.log(this.newIp,"我是newIP")
      uni.setStorageSync('baseIp', this.newIp);
      this.ip = uni.getStorageSync('baseIp')
      uni.showToast({
        icon: 'none',
        title: '访问IP地址设置成功!',
      });
      let pages = getCurrentPages(); //获取所有页面栈实例列表
      let nowPage = pages[pages.length - 1]; //当前页页面实例
      let prevPage = pages[pages.length - 2]; //上一页页面实例
      prevPage.$vm.refresh()
      //uni.navigateTo跳转的返回，默认1为返回上一级
      uni.navigateBack({
        delta: 1
      });
    },
    update() {
      let that = this
      /** 检查更新 **/
      // #ifdef APP-PLUS
      if (that.newVersion != that.version) {
        uni.showModal({
          title: '版本更新',
          content: '检测到更新，是否立即更新?' + '\n' + that.version +
              '->' + that.newVersion,
          success: function(res) {
            if (res.confirm) {
              plus.runtime.openURL(that.url);
            } else if (res.cancel) {
              console.log('用户点击取消');
            }
          }
        });
      } else {
        uni.showToast({
          icon: 'none',
          title: '当前已经是最新版本！',
        });
      }
      // #endif
    },
	
	//实施更新
	doUpData() {
      let that = this
		this.upDateShow = false
		uni.showLoading({
			title: '更新中……'
		})
		uni.downloadFile({//执行下载
			url:that.url, //下载地址
			success: downloadResult => {//下载成功
				uni.hideLoading();
				if (downloadResult.statusCode == 200) {
					uni.showModal({
						title: '',
						content: '更新成功，确定现在重启吗？',
						confirmText: '重启',
						confirmColor: '#EE8F57',
						success: function(res) {
							if (res.confirm == true) {
								plus.runtime.install(//安装
									downloadResult.tempFilePath, {
										force: true
									},
									function(res) {
										tip.success('更新成功，重启中');
										plus.runtime.restart();
									}
								);
							}
						}
					});
				}
			}
		});
	}	
	
	
  }
}
</script>

<style>
.page {
  height: 100Vh;
  width: 100vw;
}

.page.show {
  overflow: hidden;
}

.switch-sex::after {
  content: "\e716";
}

.switch-sex::before {
  content: "\e7a9";
}

.switch-music::after {
  content: "\e66a";
}

.switch-music::before {
  content: "\e6db";
}
</style>
