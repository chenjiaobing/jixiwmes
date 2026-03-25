<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				分装单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储位：<text>集配区1</text>
			</view>
		</view>
			<view class="inbox-text-input">
				<view>
					物料1数量
				</view>
				<input type="text" value="" placeholder="请输入圆柱销数量" placeholder-class="phc" />
			</view>
			<view class="confirm-btn" @click="goChechAgain()">
				确定
			</view>
		<view class="border-process">
			<taskmodule :scanProcess="subOffThir"></taskmodule>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				subOffThir: [{
						status: "1",
						title: "RFID感应储位是否正确",
					},
					{
						status: "2",
						title: "复核数量",
					},
					{
						status: "3",
						title: "配送到指定的区域",
					},
					{
						status: "3",
						title: "RFID感应配送线边是否正确",
					},

				]
			}
		},
		methods: {
			goChechAgain(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpackofflinesec'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
