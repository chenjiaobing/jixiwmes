<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				逆向单号：<text>123456</text>
			</view>
			<view class="info-detail">
				逆向区域：<text>线边02</text>
			</view>
			<view class="info-detail">
				物料：<text>物料1</text>
			</view>
		</view>
		<view class="inbox-text-input">
			<view>
				逆向数量
			</view>
			<input type="text" value="" placeholder="请输入数量" placeholder-class="phc" />	
		</view>
		<view class="confirm-btn" @click="moveLocation()">
			确定
		</view>
		<view class="border-process">
				<taskmodule :scanProcess="reverseSec"></taskmodule>	
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				reverseSec:[
					{
						status:"1",
						title:"RFID扫描校验盛具是否正确",
					},
					{
						status:"2",
						title:"输入逆向数量",
					},
					{
						status:"3",
						title:"配送到指定的储位",
					},
					{
						status:"3",
						title:"RFID感应储位是否正确",
					},
					
				]
			}
		},
		methods: {
			moveLocation(){
				uni.navigateTo({
					url:'/pages/taskgroup/reversetask/reversetaskfif'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
