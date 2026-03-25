<template>
	<view  class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				分装单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储位：<text>集配区01</text>
			</view>
		</view>
		<view class="task-min-location">
			<view class="sp-min">
				请到集配区01取盛具
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="subpackFir"></taskmodule>	
		</view>
		<view class="confirm-btn" @click="goNext()">
			下一步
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
			goNext(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpacktasksec'
				})
			}
		}
	}
</script>

<style lang="less" scoped>

</style>
