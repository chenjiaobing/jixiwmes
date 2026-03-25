<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				逆向单号：<text>123456</text>
			</view>
			<view class="info-detail">
				逆向区域：<text>线边01</text>
			</view>
			<view class="info-detail">
				物料：<text>物料1</text>
			</view>
		</view>
		<view class="task-min-location">
			<view class="sp-min">
				移至：某某区01
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="reverseThir"></taskmodule>	
		</view>
		<view class="confirm-btn" @click="moveNother()">
			移送
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				reverseThir:[
					{
						status:"1",
						title:"RFID扫描校验盛具是否正确",
					},
					{
						status:"1",
						title:"输入逆向数量",
					},
					{
						status:"2",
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
			moveNother(){
				uni.navigateTo({
					url:'/pages/taskgroup/reversetask/reversetasksix'
				})
			}
		}
	}
</script>

<style lang="less" scoped>

</style>
