<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				检验单号：<text>123456</text>
			</view>
			<view class="info-detail">
				批次：<text>12345678</text>
			</view>
			<view class="info-detail">
				总数<text>200</text>
			</view>
		</view>
		<view class="table-details">
			<view class="table-first-box">
				<view class="table-title">
					检验区域
				</view>
				<view class="table-title">
					物料
				</view>
				<view class="table-title">
					数量
				</view>
			</view>
			<view class="table-box">
				<view class="table-info">
					待检区01
				</view>
				<view class="table-info">
					物料1
				</view>
				<view class="table-info">
					10
				</view>
			</view>
			<view class="table-box">
				<view class="table-info">
					待检区02
				</view>
				<view class="table-info">
					物料2
				</view>
				<view class="table-info">
					20
				</view>
			</view>
			<view class="table-box">
				<view class="table-info">
					待检区03
				</view>
				<view class="table-info">
					物料3
				</view>
				<view class="table-info">
					30
				</view>
			</view>
			<view class="table-box">
				<view class="table-info">
					待检区04
				</view>
				<view class="table-info">
					物料4
				</view>
				<view class="table-info">
					40
				</view>
			</view>
			<view class="table-box">
				<view class="table-info">
					待检区05
				</view>
				<view class="table-info">
					物料5
				</view>
				<view class="table-info">
					50
				</view>
			</view>
		</view>
			<view class="border-process">
				<taskmodule :scanProcess="checkProcess"></taskmodule>
			</view>
			<view class="confirm-btn" @click="gotosend">
				检验完成
			</view>
	  <Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				checkProcess:
					[
					{
						status: 2,
						title: '请前往指定的待检区检验，若有不合格，RFID感应托盘',
					},
					{
						status: 3,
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
			gotosend(){
				uni.navigateTo({
					url:'/pages/taskgroup/checktask/spotcheckfir'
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
	padding-left: 10rpx;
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
	padding-left: 50rpx;
	padding-right: 50rpx;
	font-size: 28rpx;
}
</style>
