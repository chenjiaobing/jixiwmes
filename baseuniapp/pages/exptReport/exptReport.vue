<template>
	<view>
		<titleBar title="异常上报" :showRight="false"></titleBar>
		
		<view class="main">
			<view class="title">异常原因:</view>
			<view class="content">
				<view class="btnItem" v-for="i in 8" :key="i">
					<myButton title="数量不符"></myButton>
				</view>
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				
			};
		},
	}
</script>

<style lang="less" scoped>
	.main {
		width: 100%;
		padding: 0 40rpx;
		.title {
			font-size: 14px;
			padding: 30rpx 40rpx;
		}
		.content {
			width: 100%;
			padding: 0 20rpx;
			display: flex;
			justify-content: space-between;
			flex-wrap: wrap;
			.btnItem {
				width: 50%;
				padding-bottom: 30rpx;
			}
		}
		
	}
</style>
