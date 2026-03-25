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
				请到良品库A-01感应旧托盘
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="moveSec"></taskmodule>
		</view>
		<view class="confirm-btn" @click="goPick()">
			去拣货
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref } from 'vue';
	import taskmodule from '../../../components/taskmodule/taskmodule.vue';
	export default defineComponent({
		components: {
			taskmodule
		},
		setup() {
			const moveSec = ref([
				{
					status: "1",
					title: "请到托盘区取新的托盘（若没有RFID标签请粘贴RFID标签）",
				},
				{
					status: "2",
					title: "RFID扫描校验旧托盘是否正确",
				},
				{
					status: "3",
					title: "捡货进行换托",
				},
				{
					status: "3",
					title: "配送到指定的移库区位号",
				},
				{
					status: "3",
					title: "RFID感应移库位置是否正确",
				}
			]);

			const goPick = () => {
				uni.navigateTo({
					url: '/pages/taskgroup/movetask/movetaskthir'
				});
			};

			return {
				moveSec,
				goPick
			};
		}
	})
</script>

<style lang="less" scoped>
	.info-detail {
		position: relative;
		margin: 10rpx 0;
		padding-right: 30rpx;
		
		&::after {
			content: "i";
			position: absolute;
			right: 0;
			top: 50%;
			transform: translateY(-50%);
			width: 24rpx;
			height: 24rpx;
			background-color: #409EFF;
			color: white;
			border-radius: 50%;
			font-size: 16rpx;
			text-align: center;
			line-height: 24rpx;
			cursor: help;
		}
	}
</style>
