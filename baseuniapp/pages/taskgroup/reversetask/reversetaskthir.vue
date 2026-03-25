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
				物料：<text>物料2</text>
			</view>
		</view>
		<view class="task-location">
			<view class="sp-text">
				请到线边02
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="reverseFir"></taskmodule>	
		</view>
		<view class="confirm-btn" @click="goNeStep()">
			下一步
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				reverseFir:[
					{
						status:"2",
						title:"RFID扫描校验盛具是否正确",
					},
					{
						status:"3",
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
			goNeStep(){
				uni.navigateTo({
					url:'/pages/taskgroup/reversetask/reversetaskfour'
				})
			}
		}
	}
</script>

<style lang="less" scoped>

</style>
