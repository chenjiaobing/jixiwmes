<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				上线单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储区：<text>翻包区</text>
			</view>
		</view>
		<view class="task-location">
			<view class="sp-text">
				请到翻包区02取盛具
			</view>
		</view>
		<view class="border-process">
		<taskmodule :scanProcess="setFir"></taskmodule>	
		</view>
		<view class="set-detail">
			<view class="detail-one">
				本次需配送<text class="fir-num">5</text>架盛具，<text class="sec-num">20</text>箱，<text class="thir-num">5</text>个工位
			</view>
			<view class="detail-two">
				需回空<text class="four-num">3</text>架
			</view>
		</view>
		<view class="confirm-btn" @click="toDelivery()">
			去配送
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
			setFir: [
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
			]
			}
		},
		methods: {
			toDelivery(){
				uni.navigateTo({
					url:'/pages/taskgroup/settask/settaskthir'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
 .set-detail{
	 margin-top: 20rpx;
	 font-size: 32rpx;
 }
 .detail-one{
	 margin: 30rpx 0 ;
 }
 .fir-num,
 .sec-num,
 .thir-num,
 .four-num{
	 font-size: 40rpx;
 }
 .fir-num{
	 color:rgba(40, 138, 247, 100);
 }
 .sec-num{
	color: rgba(247, 113, 40, 100); 
 }
 .thir-num{
	 color: rgba(2, 210, 70, 100);
 }
 .four-num{
	 color: rgba(255, 0, 0, 100);
 }
</style>
