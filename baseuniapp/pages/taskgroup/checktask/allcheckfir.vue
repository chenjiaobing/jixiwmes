<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				检验单号：<text>123456</text>
			</view>
			<view class="info-detail">
				检验区：<text>待检区01</text>
			</view>
			<view class="info-detail">
				批次：<text>12345678</text>
			</view>
			<view class="info-detail">
				物料：<text> 圆柱销</text>
			</view>
			<view class="info-detail">
				送检数量<text>10</text>
			</view>
		</view>
		<view class="unqualified-check">
			<view class="check-appearance">
				查看外观
			</view>
			<view class="unqualified-con">
				<view class="unqualified-no">
					不合格数量
				</view>
				<input type="number" pattern="\d*" placeholder="请输入不合格数量" placeholder-class="phc" value="" />
			</view>
			<view class="no-border">
				<goodstype v-for="(item,index) in unquResult" :key="index" v-bind="item"></goodstype>
			</view>
		</view>	
		<view class="border-process">
			<taskmodule :scanProcess="checkOneProcess"></taskmodule>
		</view>
		<view class="confirm-btn" @click="gosec">
			确定
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				unquResult: [{
						name: "不合格原因1",
						num: '',
						unit: '',
					},
					{
						name: "不合格原因2",
						num: '',
						unit: '',
					},
					{
						name: "不合格原因3",
						num: '',
						unit: '',
					},
					{
						name: "不合格原因4",
						num: '',
						unit: '',
					},
				],
				checkOneProcess:[
					{
						status: 1,
						title: '请前往指定的待检区检验，若有不合格，RFID感应托盘',
					},
					{
						status: 2,
						title: '选择不合格项目',
					},
					{
						status: 3,
						title: '输入不合格数量，选不合格原因并拍照',
					}
				],
			}
		},
		methods: {
				gosec(){
					uni.navigateTo({
						url:'/pages/taskgroup/checktask/allchecksec'
					})
				}
		}
	}
</script>

<style lang="less" scoped>
  .unqualified-check {
		margin: 30rpx 0;
		border: 1px solid rgba(187, 187, 187, 100);
		width: 695rpx;

	}

	.unqualified-con {
		margin-top: 20rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;

		input {
			font-size: 28rpx;
			width: 326rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			margin-right: 20rpx;
		}
	}
	.check-appearance,
	.unqualified-no{
		margin: 20rpx 30rpx;
	}
</style>
