<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				移库单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储区域：<text>良品库A-61</text>
			</view>
			<view class="info-detail">
				移库数量：<text>5箱</text>
			</view>
		</view>
		<view class="task-min-location">
				请捡货进行换托
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="moveThir"></taskmodule>
		</view>
		<view class="confirm-btn" @click="goDe()">
			拣货完成
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				moveThir:[
					{
						status:"1",
						title:"请到托盘区取新的托盘（若没有RFID标签请粘贴RFID标签）",
					},
					{
						status:"1",
						title:"RFID扫描校验旧托盘是否正确",
					},
					{
						status:"2",
						title:"捡货进行换托",
					},
					{
						status:"3",
						title:"配送到指定的移库区位号",
					},
					{
						status:"3",
						title:"RFID感应移库位置是否正确",
					},
					
				]
			}
		},
		methods: {
			goDe(){
				uni.navigateTo({
					url:'/pages/taskgroup/movetask/movetaskfour'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
