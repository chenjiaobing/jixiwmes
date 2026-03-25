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
				配送至：线边区3
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="subpackDefir"></taskmodule>	
		</view>
		<view class="confirm-btn" @click="nextLine()">
			配送至下一线边
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				subpackDefir:[
					{
						status:"1",
						title:"RFID感应储位是否正确",
					},
					{
						status:"2",
						title:"配送到指定的线边区",
					},
					{
						status:"3",
						title:"RFID感应配送区域是否正确",
					},
					{
						status:"3",
						title:"复核数量",
					},
					
				]
			}
		},
		methods: {
			nextLine(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpackdeliveryfour'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
