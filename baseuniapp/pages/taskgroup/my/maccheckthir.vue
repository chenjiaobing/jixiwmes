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
			<view class="common-box">
				<view class="remark-text">
					描述：
				</view>
				<view class="spcific-text">
					请输入描述
				</view>
			</view>
			<view class="border-process">
				<taskmodule :scanProcess="inputRemark"></taskmodule>
			</view>
			<view class="confirm-btn">
				完成并拍照
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				inputRemark: [
					{
						status: 1,
						title: '点击点检项目',
					  },
					{
						status: 1,
						title: '选择正常/不正常',
					},
					{
						status: 2,
						title: '输入备注并拍照（无备注可以不输入）',
					},
				],
			}
		},
		methods: {
			
		}
	}
</script>

<style lang="less" scoped>
	.common-box{
		height: 394rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
	}
	.remark-text{
		padding: 10rpx 20rpx;
	}
	.spcific-text{
		border: 1px solid rgba(187, 187, 187, 100);
		width: 628rpx;
		height: 262rpx;
		margin-left: 30rpx;
		margin-top: 20rpx;
		padding: 20rpx;
	}
</style>
