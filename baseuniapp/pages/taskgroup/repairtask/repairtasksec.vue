<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				单号：<text>123456</text>
			</view>
			<view class="info-detail">
				维修设备：<text>叉车</text>
			</view>
			<view class="info-detail">
				设备数量：<text>某某区</text>
			</view>
			<view class="info-detail">
				设备编号：<text>123456</text>
			</view>
		</view>
		<view class="repair-box">
			<input type="text" value="" placeholder="请输入设备故障原因" />
		</view>
		<view class="confirm-btn" @click="reasonSum()">
			确定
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
			reasonSum(){
				uni.navigateTo({
					url:'/pages/taskgroup/repairtask/repairtaskthir'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
	.repair-box{
		width: 695rpx;
		height: 270rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
		input{
			font-size: 40rpx;
			margin-left: 20rpx;
			margin-top: 20rpx;
		}
	}
</style>
