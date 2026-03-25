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
				配送至：分装区2
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="subpackThir"></taskmodule>	
		</view>
		<view class="confirm-btn" @click="toOnline()">
			上线
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				subpackThir:[
					{
						status:"1",
						title:"RFID感应储位是否正确",
					},
					{
						status:"2",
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
			toOnline(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpacktaskfour'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
