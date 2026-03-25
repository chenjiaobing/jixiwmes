<template>
	<view  class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				分装单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储位：<text>集配区02</text>
			</view>
		</view>
		<view class="task-min-location">
			<view class="sp-min">
				请到集配区02取盛具
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="subpackFir"></taskmodule>	
		</view>
		<view class="confirm-btn" @click="goDeli()">
			配送
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				subpackFir:[
					{
						status:"2",
						title:"RFID感应储位是否正确",
					},
					{
						status:"3",
						title:"配送到指定的分装区域",
					},
					{
						status:"3",
						title:"RFID感应配送线边是否正确",
					},
					{
						status:"3",
						title:"复核数量",
					},
					
				]
			}
		},
		methods: {
			goDeli(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpacktaskthir'
				})
			}
		}
	}
</script>

<style lang="less" scoped>

</style>
