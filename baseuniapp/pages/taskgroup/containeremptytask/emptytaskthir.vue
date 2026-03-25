<template>
	<view class="task-wrapper">
			<view class="info-detail">
				单号：<text>123456</text>
			</view>
		<view class="task-location">
			<view class="sp-text">
				配送至盛具区域1  
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="emptyThir"></taskmodule>	
		</view>
		<view class="confirm-btn" @click="deliNext()">
			配送
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				emptyThir:[
					{
						status:"1",
						title:"RFID感应盛具是否正确",
					},
					{
						status:"2",
						title:"配送到指定的区域",
					},
					{
						status:"3",
						title:"RFID感应区域是否正确",
					},
				]
			}
		},
		methods: {
			deliNext(){
				uni.navigateTo({
					url:'/pages/taskgroup/containeremptytask/emptytaskfour'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
