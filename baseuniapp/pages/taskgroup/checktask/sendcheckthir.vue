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
				数量：<text> 100</text>
			</view>
		</view>
		<view class="border-goods-type">
				<goodstype v-for="(item,index) in itemArray" :key="index" v-bind="item"></goodstype>
		</view>
		<view class="info-detail">
			不合格总数<text>6</text>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="checkOneProcess"></taskmodule>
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
				itemArray: [{
						name: "外观",
						num: '1',
						unit: '',
						state:'2',
						right:'已检'
					},
					{
						name: "重量",
						num: "5",
						unit: '',
						state:'2',
						right:'已检'
					},
					{
						name: "检验项目3",
						num: "",
						unit: '',
						state:'1',
						right:'',
					},
					{
						name: "检验项目4",
						num: "",
						unit: '',
						state:'1',
						right:'',
					},
					{
						name: "检验项目5",
						num: "",
						unit: '',
						state:'1',
						right:'',
					},
					{
						name: "检验项目6",
						num: "",
						unit: '',
						state:'1',
						right:'',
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
	.no-border{
		margin: 20rpx 0;
	}
</style>
