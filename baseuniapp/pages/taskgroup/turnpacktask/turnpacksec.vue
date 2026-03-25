<template>
	<view class="task-wrapper">
		<view class="info-detail">
			翻包单号：<text>123456</text>
		</view>
		<view class="task-location">
			<view class="sp-text">
				请到翻包区1感应托盘/区域
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="turnSec"></taskmodule>
		</view>
		<view class="confirm-btn" @click="goOrder()">
			开启排序
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				turnSec: [
					{
						status: 1,
						title: '请到库位02 RFID手环校验盛具是否正确',
					},
					{
						status: 2,
						title: '到指定区域，RFID感应托盘/区域开启任务',
					},
					{
						status: 3,
						title: '捡货，打印标签',
					},
					{
						status: 3,
						title: '翻包完成，请通知下个作业任务人员',
					}
				]
			}
		},
		methods: {
			goOrder(){
				uni.navigateTo({
					url:'/pages/taskgroup/turnpacktask/turnpackthir'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
	

</style>
