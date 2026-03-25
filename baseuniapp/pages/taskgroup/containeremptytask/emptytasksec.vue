<template>
	<view class="task-wrapper">
			<view class="info-detail">
				单号：<text>123456</text>
			</view>
		<view class="task-location">
			<view class="sp-text">
				线边04 ：盛具1个  
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="emptyFir"></taskmodule>	
		</view>
		<view class="confirm-btn" @click="delivery()">
			配送
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				emptyFir:[
					{
						status:"2",
						title:"RFID感应盛具是否正确",
					},
					{
						status:"3",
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
			delivery(){
				uni.navigateTo({
					url:'/pages/taskgroup/containeremptytask/emptytaskthir'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
