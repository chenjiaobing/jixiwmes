<template>
	<view class="task-wrapper">
		<view class="text-input-box">
			<view class="info-detail">
				物料件号：
			</view>
			<input type="text" v-model="buildColTask.materialCode" />
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				物料名称：
			</view>
			<input type="text" v-model="buildColTask.materialName" />
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				批次：
			</view>
			<input type="text" v-model="buildColTask.imBatchNo" />
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				不合格数量：
			</view>
			<input type="number" pattern="\d*" v-model="buildColTask.ngNum" />
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				需回收数量：
			</view>
			<input type="number" pattern="\d*" v-model="buildColTask.returnSum" />
		</view>
		<view class="unqualified-container">
			<view class="con-title info-detail">
				不合格描述:
			</view>
			<view class="con-text" v-model="buildColTask">

			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowListCollect"></taskmodule>
		</view>
		<view class="confirm-btn" @tap="Complete">
			完成并拍照
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import { defineComponent, reactive, ref, onLoad } from 'vue';
	export default defineComponent({
		setup() {
			// 响应式数据
			const buildColTask = reactive({
				materialCode: '',
				materialName: '',
				imBatchNo: '',
				ngNum: '',
				returnSum: ''
			});
			const flowListCollect = ref([
				{
					status: 1,
					title: '输入物料编号，带出物料名称和批次，输入不合格数量，并判定是工废还是料废',
				},
				{
					status: 2,
					title: '选择责任单位',
				},
				{
					status: 3,
					title: '选择不良原因',
				},
				{
					status: 4,
					title: '选择处理建议',
				},
				{
					status: 5,
					title: '输入不合格描述，并选择处理建议，完成后提交并拍照',
				}
			]);

			// 方法定义
			const Complete = () => {
				// 这里可以添加完成逻辑
			};

			// 生命周期钩子
			onLoad((option) => {
				Object.assign(buildColTask, JSON.parse(option.buildColTask));
				// console.log(buildColTask)
			});

			return {
				buildColTask,
				flowListCollect,
				Complete
			};
		}
	})
</script>

<style lang="less" scoped>
	.unqualified-container{
		margin-top: 30rpx;
		width: 695rpx;
        border: 1px solid rgba(187, 187, 187, 100);
	}
	.con-title{
		font-size: 28rpx;
		margin-left: 20rpx;
		margin-top: 15rpx;
	}
	.con-text{
		border: 1px solid rgba(187, 187, 187, 100);
		height: 210rpx;
		width: 634rpx;
		margin: 15rpx 15rpx 20rpx 26rpx;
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