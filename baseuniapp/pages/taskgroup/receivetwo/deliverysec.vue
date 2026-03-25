<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				收货单号：<text>123456</text>
			</view>
			<view class="info-detail">
				收货口：<text>1号口</text>
			</view>
		</view>
		<view class="task-location">
				配送至：待归位区01
		</view>
		<view class="border-process">
			<taskmodule :carProcess="carProcess"></taskmodule>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				carProcess:[
					{
						status: 2,
						title: '叉车配送，进门RFID自动感应获取配送区',
						desc: '',
					},
					{
						status: 3,
						title: 'RFID自动感应，当条托盘任务完成',
						desc: '',
					},
					{
						status: 3,
						title: '通知下个作业相关人员',
						desc: ''
					}
				],
			}
		},
		methods: {
			
		}
	}
</script>

<style lang="less" scoped>

</style>
