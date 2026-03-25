<template>
	<view class="task-wrapper">
		<view class="info-detail">
			翻包单号：<text>123456</text>
		</view>
		<view class="table-details">
			<view class="table-first-box">
				<view class="table-title">
					区域
				</view>
				<view class="table-title">
					盛具型号
				</view>
				<view class="table-title">
					数量
				</view>
			</view>
			<view class="table-box">
				<view class="table-info">
					盛具区01
				</view>
				<view class="table-info">
					盛具1
				</view>
				<view class="table-info">
					3
				</view>
			</view>
		<view class="table-box">
				<view class="table-info">
					盛具区01
				</view>
				<view class="table-info">
					盛具2
				</view>
				<view class="table-info">
					3
				</view>
		</view>
		<view class="table-box">
				<view class="table-info">
					盛具区01
				</view>
				<view class="table-info">
					盛具3
				</view>
				<view class="table-info">
					3
				</view>
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="turnFour"></taskmodule>
		</view>	
		<view class="confirm-btn" @click="goPick1()">
			去拣货
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				turnFour: [
					{
						status: 2,
						title: '请到库位03 RFID手环校验盛具是否正确',
					},
					{
						status: 3,
						title: '到指定翻包区域捡货',
					},
					{
						status: 3,
						title: '扫描商品码/点击物料',
					},
					{
						status: 3,
						title: '按照指定规则翻包，输入本次翻包数量，点击确定打印标签',
					},
					{
						status: 3,
						title: '翻包完成，请通知下个作业任务人员',
					}
				]
			}
		},
		methods: {
			goPick1(){
				uni.navigateTo({
					url:'/pages/taskgroup/turnpacktask/turnpackfif'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
	.table-details{
		border: 1px solid rgba(187, 187, 187, 100);
		width: 695rpx;
		height: 398rpx;
		display: flex;
		flex-direction: column;
		justify-content: space-around;
		padding-left: 20rpx;
		margin-top: 30rpx;
		
	}
	.table-first-box{
		display: flex;
		justify-content: space-between;
		padding: 0 30rpx;
		font-size: 40rpx;
		
	}
	.table-box{
		display: flex;
		justify-content: space-between;
		padding-left: 20rpx;
		padding-right: 50rpx;
		font-size: 28rpx;
	}
</style>
