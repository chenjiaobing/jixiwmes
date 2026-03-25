<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				点检单号：<text>123456</text>
			</view>
			<view class="info-detail">
				点检时间：<text>2022-4-20  10:00</text>
			</view>
			<view class="info-detail">
				点检设备：<text>设备1</text>
			</view>
			<view class="isnormal-btn-box">
				<button type="default" class="normal" @tap="goThir()">正常</button>
				<button type="default" class="abnormal">不正常</button>
			</view>
			<view class="border-process">
				<taskmodule :scanProcess="checkIsNormal"></taskmodule>
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				checkIsNormal: [
					{
						status: 1,
						title: '点击点检项目',
					  },
					{
						status: 2,
						title: '选择正常/不正常',
					},
					{
						status: 3,
						title: '输入备注并拍照（无备注可以不输入）',
					},
				],
			}
		},
		methods: {
			goThir(){
				uni.navigateTo({
					url:'/pages/taskgroup/my/maccheckthir'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
	.isnormal-btn-box{
		border: 1px solid rgba(187, 187, 187, 100);
		height: 394rpx;
		margin-top: 30rpx;
	}
	.normal,
	.abnormal{
		width: 640rpx;
		line-height: 124rpx;
		color: rgba(255, 255, 255, 100);
		margin-top: 50rpx;
		border-radius: 24rpx;
		font-size: 40rpx;
		
	}
	.normal{
		background-color: rgba(40, 138, 247, 100);
	}
	.abnormal{
		background-color: rgba(213, 0, 0, 100);
	}
</style>
