<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				收货单号：<text>{{qwThir}}</text>
			</view>
			<view class="info-detail">
				收货口：<text>{{qeThir}}</text>
			</view>
		</view>
		<view class="border-goods-type">
			<goodstype :numArray="numArray" v-for="(item,index) in numArray" :key="index" v-bind="item"></goodstype>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="scanProcess"></taskmodule>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref, onLoad } from 'vue';
	export default defineComponent({
		setup() {
			const qwThir = ref('');
			const qeThir = ref('');
			const numArray = ref([]);
			const RFID = ref('');
			const scanProcess = ref([
				{
					status: 1,
					title: '扫描托盘码',
					desc: '(带码的点完数量要贴标签)'
				},
				{
					status: 2,
					title: '扫描托盘码',
					desc: '(带码的点完数量要贴标签)'
				},
				{
					status: 3,
					title: '扫描托盘码',
					desc: ''
				},
				{
					status: 4,
					title: '通知下个作业相关人员',
					desc: ''
				}
			]);

			const sendRF = (RFID) => {
				// 收集输入框的RFID
				console.log(RFID);
			};

			const getThirList = () => {
				uni.$http.post("/base/pdaPapi/postdata", {
					listType: 'pppp'
				}).then(res => {
					if (res.data.success) {
						// 处理成功响应
					}
				});
			};

			onLoad((option) => {
				const item = JSON.parse(option.item);
				qwThir.value = option.qw;
				qeThir.value = option.qe;
				numArray.value = JSON.parse(option.numArray);
				getThirList();
			});

			return {
				qwThir,
				qeThir,
				numArray,
				RFID,
				scanProcess,
				sendRF
			};
		}
	});
</script>

<style lang="less" scoped>
	.input-RFID{
		margin-top: 30rpx;
		display: flex;
		input {
			font-size: 28rpx;
			width: 230rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}
		button{
			width: 240rpx;
			line-height: 74rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			margin-left: 30rpx;
		}
	}
	
	// 为每个字段添加操作提示样式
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