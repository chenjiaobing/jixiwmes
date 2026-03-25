<template>
	<view class="task-wrapper">
		<view class="task-location">
			<view class="sp-text">
				请扫描托盘/库位
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="transferSca"></taskmodule>
		</view>
		<view class="confirm-btn" @click="selfMove()">
			扫描后
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				transferSca: [{
						status: 2,
						title: '请扫描托盘/库位',
					},
					{
						status: 3,
						title: '输入移库数量，选择移库原因，拍照',
					},
					{
						status: 3,
						title: '扫描目标托盘',
					},
					{
						status: 3,
						title: '扫描目标库位',
					}
				],
			}
		},
		methods: {
				selfMove(){
					uni.navigateTo({
						url:'/pages/taskgroup/autotransfertask/transfernumsca'
					})
				}
		}
	}
</script>

<style lang="less" scoped>
</style>
