<template>
	<view class="subabnor-box">
		<view class="abnor-reason">
			异常原因
		</view>
		<view class="right-des">
			<view class="reason-des">
				账实不符
			</view>
			<image src="../../../static/littlearrowdown.png" mode=""></image>
		</view>
		<view class="abnor-report">
			异常上报
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				
			}
		},
		methods: {
			
		}
	}
</script>

<style lang="less" scoped>
	.subabnor-box{
		padding: 0 28rpx;
		display: flex;
		flex-direction: column;
		position: relative;
		
	}
	.abnor-reason{
		height: 60rpx;
		position: absolute;
		top: 20rpx;
		line-height: 60rpx;
		font-size: 32rpx;
	}
  .right-des{
	  width: 458rpx;
	  height: 60rpx;
	  border: 1px solid rgba(187, 187, 187, 100);
	  position: absolute;
	  top: 20rpx;
	  left: 270rpx;
	  line-height: 60rpx;
	  border-radius: 12rpx;
	  font-size: 28rpx;
	  image{
		  position: absolute;
		  width: 38rpx;
		  height: 38rpx;
		  margin-left: 400rpx;
		  top: 17rpx;
		  
	  }
  }
  .reason-des{
	  position: absolute;
	  left: 270rpx;
  }
  .abnor-report{
	  width: 672rpx;
	  height: 88rpx;
	  position: relative;
	  top: 160rpx;
	  background-color: rgba(255, 0, 0, 100);
	  color: rgba(255, 255, 255, 100);
	  border-radius: 12rpx;
	  line-height: 88rpx;
	  text-align: center;
  }
</style>
