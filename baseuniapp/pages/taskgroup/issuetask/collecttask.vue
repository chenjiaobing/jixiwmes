<template>
	<view class="task-wrapper">
		<view class="info-detail">
			领用单号：<text>123456</text>
		</view>
		<view class="goods-box">
			<view class="thing-box">
				<view class="thing-num">
					物料1数量：
				</view>
				<input type="text" placeholder="请输入圆柱销数量" placeholder-class="phc" value="" />
			</view>
			<view class="conf-btn">
				确定
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="issueSix"></taskmodule>
		</view>	
		<view class="confirm-btn" @click="abnormalRe()">
			异常
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
			issueSix: [
				{
					status: 1,
					title: '请到库位02 RFID感应取托盘',
				},
				{
					status: 1,
					title: '请到指定区域RFID感应捡货',
				},
				{
					status: 1,
					title: '将货品送到指定区域，RFID感应位置',
				},
				{
					status: 2,
					title: '输入领用数量',
				},
				{
					status: 3,
					title: '领用完成，通知下个作业任务相关人员',
				}
			]
			}
		},
		methods: {
			abnormalRe(){
				uni.navigateTo({
					url:'/pages/taskgroup/issuetask/issueabnormal'
				})
			}
		}
	}
</script>

<style lang="less" scoped>

	.goods-box{
		width: 690rpx;
		height: 308rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 20rpx;
		
	}
	.thing-box{
		display: flex;
		justify-content: space-between;
		font-size: 36rpx;
		.thing-num{
			margin-top: 30rpx;
			margin-left: 30rpx;
		}
		
		input {
			margin-top: 20rpx;
			margin-right: 30rpx;
			font-size: 28rpx;
			width: 256rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}
	}

	.conf-btn{
		width: 602rpx;
		height: 92rpx;
		background-color: rgba(40, 138, 247, 100);
		border-radius: 20rpx;
		line-height: 92rpx;
		display: flex;
		justify-content: center;
		margin-top: 40rpx;
		margin-left: 40rpx;
		color: rgba(255, 255, 255, 100);
		font-size: 40rpx;
	}
</style>
