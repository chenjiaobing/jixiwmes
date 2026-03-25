<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				翻包单号：<text>123456</text>
			</view>
			<view class="info-detail">
				托盘区域：<text>翻包区01</text>
			</view>
			<view class="info-detail">
				数量<text>10</text>
			</view>
		</view>
		<view class="goods-order">
			<view class="goods-info">
				<view >
					物料：<text>物料1</text>
				</view>
				<view>
					盛具:<text>1号</text>
				</view>
				<view>
					红色
				</view>
			</view>
			<view class="goods-info">
				<view >
					物料：<text>物料1</text>
				</view>
				<view >
					盛具:<text>1号</text>
				</view>
				<view >
					蓝色
				</view>
			</view>
			<view class="goods-info">
				<view >
					物料：<text>物料1</text>
				</view>
				<view>
					盛具:<text>2号</text>
				</view>
				<view >
					红色
				</view>
			</view>
			<view class="goods-info">
				<view >
					物料：<text>物料2</text>
				</view>
				<view >
					盛具:<text>3号</text>
				</view>
				<view>
					黄色
				</view>
			</view>
			<view class="goods-info">
				<view>
					物料：<text>物料2</text>
				</view>
				<view>
					盛具:<text>4号</text>
				</view>
				<view>
					蓝色
				</view>
			</view>
			<view class="goods-info">
				<view>
					物料：<text>物料3</text>
				</view>
				<view>
					盛具:<text>5号</text>
				</view>
				<view>
					蓝色
				</view>
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="turnThir"></taskmodule>
		</view>
		<view class="print-tag">
			盛具没使用完当前托盘任务未完成
		</view>
		<view class="print-tag">
			盛具没使用完当前托盘任务已完成
		</view>
		<view class="print-tag">
			盛具使用完了,当条托盘任务已完成
		</view>
		<view class="print-tag">
			盛具使用完了,当条托盘任务未完成
		</view>
		<view class="confirm-btn" @click="goNotOrder()">
			去不排序界面
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				turnThir: [
					{
						status: 1,
						title: '请到库位02 RFID手环校验盛具是否正确',
					},
					{
						status: 1,
						title: '到指定翻包区域',
					},
					{
						status: 2,
						title: '捡货，打印标签',
					},
					{
						status: 3,
						title: '翻包完成，请通知下个作业任务人员',
					}
				]
			}
		},
		methods: {
			goNotOrder(){
				uni.navigateTo({
					url:'/pages/taskgroup/turnpacktask/turnpackfour'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
	.goods-order{
		width: 695rpx;
		height: 414rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		display: flex;
		flex-direction: column;
		margin-top: 20rpx;
		font-size: 30rpx;
	}
 .goods-info{
	 display: flex;
	 justify-content: space-between;
	 margin: 10rpx 20rpx 20rpx 20rpx;
 }
 .print-tag{
	 font-size: 30rpx;
	 margin-top: 30rpx;
	 margin-left: 120rpx;
 }
 
</style>
