<template>
	 <view class="abnormal-box">
	 	<abnormalcondition :objectNo="getAbnormal"></abnormalcondition>
		<view class="abno-tip">
			盘点异常时会自动冻结盘点区域
		</view>
	 </view>
	 
</template>

<script>
	export default {
		data() {
			return {
				getAbnormal:{}
			}
		},
		methods: {
			
		}
	}
</script>

<style lang="less" scoped>
	.abnormal-box{
		
	}
    .abno-tip{
		margin-left: 140rpx;
		margin-top: 30rpx;
		color: rgba(16, 16, 16, 100);
		font-size: 32rpx;
	}
</style>
