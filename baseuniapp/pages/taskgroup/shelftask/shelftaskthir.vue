<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				上架单号：<text>123456</text>
			</view>
			<view class="info-detail">
				包装类型：<text>包装类型1</text>
			</view>
			<view class="info-detail">
				物料：<text>物料01</text>
			</view>
			<view class="info-detail">
				托盘位置：<text> 待归位区01</text>
			</view>
		</view>
		<view class="task-min-location">
			配送到良品库A2-1-07
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="sendToGoodWarehouse"></taskmodule>
		</view>
		<view class="confirm-btn" @click="goAbnormal">
			配送异常
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				sendToGoodWarehouse:
					[
					{
						status: 1,
						title: '待归位区RFID自动感应，开启任务',
					},
					{
						status: 2,
						title: '将货品送到指定位置',
					},
					{
						status: 3,
						title: 'RFID二次感应，确定良品库位置是否正确',
					}
				],
			}
		},
		methods: {
			goAbnormal(){
				uni.navigateTo({
					url:'/pages/taskgroup/shelftask/shelfabnormal'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
