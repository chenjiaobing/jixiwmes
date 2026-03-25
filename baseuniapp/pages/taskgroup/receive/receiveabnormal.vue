<template>
	<view class="abnor-box">
		<view class="abnor-con">
				异常原因
		</view>
		<view class="abnor-type">
			<button class="abnor-item1">
				数量不符
			</button>
			<button class="abnor-item2">
				开箱短少
			</button>
			<button class="abnor-item3">
				物料破损
			</button>
			<button class="abnor-item4">
				设备异常
			</button>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent } from 'vue';
	export default defineComponent({
		setup() {
			// 组件逻辑可以在这里添加
			return {
				// 返回需要在模板中使用的响应式数据和方法
			};
		}
	})
</script>

<style lang="less" scoped>
    .abnor-box{
		padding: 0 28rpx;
	}
	.abnor-con{
		font-size: 32rpx;
		color: rgba(16, 16, 16, 100);
		margin-top: 30rpx;
	}
	.abnor-type{
		margin-top: 30rpx;
		width: 690rpx;
		height: 374rpx;
		display: flex;
		flex-wrap: wrap;
		justify-content: space-around;
		align-items: center;
		button {
			width: 318rpx;
			height: 104rpx;
			border-radius: 20rpx;
			color: rgba(255, 255, 255, 100);
			margin: 10rpx 0;
		}
	}
	.abnor-item1{
		background-color: rgba(0, 93, 195, 100);
	}
	.abnor-item2,.abnor-item3{
		background-color: rgba(255, 68, 68, 100);
	}
	.abnor-item4{
		background-color: rgba(21, 155, 0, 100);
	}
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
