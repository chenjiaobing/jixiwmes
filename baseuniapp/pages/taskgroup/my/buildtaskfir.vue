<template>
	<view class="task-wrapper">
		<view class="text-input-box">
			<view class="info-detail">
				物料件号：
			</view>
			<input type="text" value="1234567" />
		</view>
		<view class="info-detail">
			物料名称：<text> 物料1</text>
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				批次：
			</view>
			<input type="text" value="1234567" />
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				不合格数量：
			</view>
			<input type="number" pattern="\d*" value="10" />
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				需回收数量：
			</view>
			<input type="number" pattern="\d*" value="" />
		</view>
		<view class="border-goods-type" @click="goCheck()">
			<goodstype v-for="(item,index) in assembleType" :key="index" v-bind="item"></goodstype>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowListCollect"></taskmodule>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref } from 'vue';
	export default defineComponent({
		setup() {
			// 响应式数据
			const assembleType = ref([{
					name: "东风小康总装",
					num: '',
					unit: '',
				},
				{
					name: "东风小康分装",
					num: '',
					unit: '',
				},
				{
					name: "睿博物流",
					num: '',
					unit: '',
				},
			]);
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
					status: 3,
					title: '选择处理建议',
				},
				{
					status: 3,
					title: '输入不合格描述，并选择处理建议，完成后提交并拍照',
				}
			]);

			// 方法定义
			const goCheck = () => {
				uni.navigateTo({
					url:'/pages/taskgroup/my/buildtasksec'
				});
			};

			return {
				assembleType,
				flowListCollect,
				goCheck
			};
		}
	})
</script>

<style lang="less" scoped>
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