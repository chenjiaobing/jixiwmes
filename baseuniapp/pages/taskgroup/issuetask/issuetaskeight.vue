<template>
	<view class="task-wrapper">
		<view class="info-detail">
			发料单号：<text>123456</text>
		</view>
		<view class="task-location">
			请到库位03取托盘
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="issueEight"></taskmodule>
		</view>
		<view class="confirm-btn" @click="goPick()">
			去拣货
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
		       issueEight: [
				{
					status: 2,
					title: '请到库位03 RFID感应取托盘',
				},
				{
					status: 3,
					title: '请到指定区域RFID感应捡货',
				},
				{
					status: 3,
					title: '将货品送到指定区域，RFID感应位置',
				},
				{
					status: 3,
					title: '发料完成，通知下个作业任务相关人员',
				}
			]
			}
		},
		methods: {
		  goPick(){
			  uni.navigateTo({
			  	url:'/pages/taskgroup/issuetask/issuetasknin'
			  })
		  }
	
}
	}
</script>

<style lang="less" scoped>
</style>
