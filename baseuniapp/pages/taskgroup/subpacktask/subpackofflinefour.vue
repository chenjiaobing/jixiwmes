<template>
	<view  class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				分装单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储位：<text>集配区1</text>
			</view>
		</view>
		<view class="task-location">
			<view class="sp-text">
				请到分装区02取盛具
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="subOffFir"></taskmodule>	
		</view>
		<view class="confirm-btn" @click="toCheckNum()">
			去复核数量
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				subOffFir:[
					{
						status:"2",
						title:"RFID感应储位是否正确",
					},
					{
						status:"3",
						title:"复核数量",
					},
					{
						status:"3",
						title:"配送到指定的区域",
					},
					{
						status:"3",
						title:"RFID感应配送线边是否正确",
					},
					
				]
			}
		},
		methods: {
			toCheckNum(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpackofflinesec'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
