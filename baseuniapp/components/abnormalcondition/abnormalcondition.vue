<template>
	<view class="task-wrapper">
		<view class="abnor-con">
				异常原因
		</view>
		<view class="abnor-type">
			<button @tap="addAbnormalcondition()" class="abnor-item1">
				数量不符
			</button>
			<button class="abnor-item2">
				开箱短少
			</button>
			<button class="abnor-item3">
				物料破损
			</button>
			<button class="abnor-item4">
				设备异常
			</button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				
			}
		},
		props:{
			objectNo:{
				type: Object,
				required: true,
				default: () => {}
			},
		},
		methods: {
			addAbnormalcondition(){
				console.log(this.objectNo,'我是单号')
			}
		}
	}
</script>

<style lang="less" scoped>
	.abnor-con{
		font-size: 32rpx;
		color: rgba(16, 16, 16, 100);
		margin-top: 30rpx;
	}
	.abnor-type{
		margin-top: 30rpx;
		width: 690rpx;
		height: 374rpx;
		display: flex;
		flex-wrap: wrap;
		align-items: center;
		button {
			width: 318rpx;
			height: 104rpx;
			border-radius: 20rpx;
			color: rgba(255, 255, 255, 100);
			margin: 10rpx 13rpx;
			line-height: 104rpx;
		}
	}
	.abnor-item1,.abnor-item3,.abnor-item4{
		background-color: rgba(0, 93, 195, 100);
	}
	.abnor-item2,{
		background-color: rgba(240, 128, 75, 100);
	}
</style>
