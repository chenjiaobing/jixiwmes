<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				移库单号：<text>123456</text>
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
		<view class="repair-content">
			<view class="repair-amount">
				<view class="repair-con">
					请输入维修费用
				</view>
				<input type="text" value="" />
			</view>
			<view class="repair-amount">
				<view class="repair-con">
					请输入维修内容
				</view>
				<input type="text" value="" class="sec-input"/>
			</view>
		</view>
		<view class="confirm-btn">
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
			
		}
	}
</script>

<style lang="less" scoped>

 .repair-content{
	 width: 695rpx;
	 height: 270rpx;
	 border: 1px solid rgba(187, 187, 187, 100);
	 margin-top: 30rpx;
 }
 .repair-amount{
	 display: flex;
	 justify-content: space-around;
	 margin-top: 10rpx;
 
 input{
	 width: 340rpx;
	 height: 76rpx;
	 border: 1px solid rgba(187, 187, 187, 100);
 }
 .sec-input{
 	 height: 142rpx;
 }
 }

 .repair-con{
	 margin-top: 20rpx;
 }
</style>
