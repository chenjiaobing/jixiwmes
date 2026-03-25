<template>
	<view class="task-wrapper">
		<view class="task-top-info">
				<view class="info-detail">
					上线单号：<text>123456</text>
				</view>
				<view class="info-detail">
					存储区：<text>集配区02</text>
				</view>
		</view>
		<view class="task-location">
			<view class="sp-text">
				请到集配区02取盛具
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="onlineFir"></taskmodule>
		</view>
		<view class="confirm-btn" @click="toPeisong()">
			去配送
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref } from 'vue';
	export default defineComponent({
		setup() {
			const onlineFir = ref([
				{
					status: 2,
					title: 'RFID感应储位是否正确',
				},
				{
					status: 3,
					title: '配送到指定的上线区域',
				},
				{
					status: 3,
					title: 'RFID感应配送线边是否正确',
				},
			]);

			const toPeisong = () => {
				uni.navigateTo({
					url: '/pages/taskgroup/onlinetask/onlinetaskthir'
				});
			};

			return {
				onlineFir,
				toPeisong
			};
		}
	});
</script>

<style lang="less" scoped>
	// 为每个字段添加操作提示样式
	.info-detail {
		position: relative;
		margin: 10rpx 0;
		padding-right: 30rpx;
		
		&::after {
			content: "i";
			position: absolute;
			right: 0;
			top: 50%;
			transform: translateY(-50%);
			width: 24rpx;
			height: 24rpx;
			background-color: #409EFF;
			color: white;
			border-radius: 50%;
			font-size: 16rpx;
			text-align: center;
			line-height: 24rpx;
			cursor: help;
		}
	}
</style>