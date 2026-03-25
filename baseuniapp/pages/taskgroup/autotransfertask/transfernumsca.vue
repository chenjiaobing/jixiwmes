<template>
	<view class="task-wrapper">
		<view class="task-top-info">
				<view class="info-detail">
					物料名称：<text>物料1</text>
				</view>
				<view class="info-detail">
					批次:<text>12345678</text>
				</view>
				<view class="info-detail">
					供应商名称：<text>供应商1</text>
				</view>
				<view class="info-detail">
					托盘码：<text>TP-006</text>
				</view>
				<view class="info-detail">
					库位：<text>A01-01-01</text>
				</view>
				<view class="info-detail">
					单位：<text>件</text>
				</view>
				<view class="info-detail">
					包装类型：<text>类型1</text>
				</view>
				<view class="info-detail">
					库存：<text class="color-blue">166</text>
				</view>
			</view>
			<view class="border-goods-type">
				<view class="transfer-detail">
						<view class="transfer-num">
							移库数量：
						</view>
						<input type="number" pattern="\d*" value="" placeholder="请输入移库数量" placeholder-class="phc"/>
				</view>
				<goodstype v-for="(item,index) in transferReason" :key="index" v-bind="item"></goodstype>
			</view>
			<view class="confirm-btn" @tap="goScanPallet()">
				确定
			</view>
			<view class="border-process">
				<taskmodule :scanProcess="transNumSca"></taskmodule>
			</view>
		<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				transferReason:[{
						name: "移库原因1",
						num: '',
						unit: '',
					},
					{
						name: "移库原因2",
						num: '',
						unit: '',
					},
					{
						name: "移库原因3",
						num: '',
						unit: '',
					},
					{
						name: "移库原因4",
						num: '',
						unit: '',
					},
				],
				transNumSca: [{
						status: "1",
						title: ' 请扫描托盘/库位',
					},
					{
						status: "2",
						title: '输入移库数量，选择移库原因，拍照',
					},
					{
						status: "3",
						title: '扫描目标托盘',
					},
					{
						status: "3",
						title: '扫描目标库位',
					}
				],
			}
		},
		methods: {
			goScanPallet(){
				uni.navigateTo({
					url:'/pages/taskgroup/autotransfertask/scanpalletsca'
				})
			}
		}
	}
</script>

<style lang="less" scoped>

	.color-blue{
		color: #007AFF;
		}
	.transfer-detail{
		display: flex;
		justify-content: space-around;
		margin-top: 30rpx;
		margin-left: 20rpx;
		margin-bottom: 30rpx;
		font-size: 52rpx;
		input{
			width: 340rpx;
			height: 76rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}
	}
	.process-four{
			width: 672rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			margin-top: 20rpx;	
		}
</style>
