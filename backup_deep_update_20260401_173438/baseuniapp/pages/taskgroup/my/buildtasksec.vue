<template>
	<view class="task-wrapper">
		<view class="text-input-box" data-tip="请输入物料件号，系统将自动带出物料名称和批次">
			<view class="label-with-tip">
				物料件号：
				<view class="tip-icon">?</view>
			</view>
			<input type="text" v-model="materialCode" placeholder="请输入物料件号" />
		</view>
		<view class="info-detail" data-tip="系统根据物料件号自动带出的物料名称">
			<view class="label-with-tip">
				物料名称：
				<view class="tip-icon">?</view>
			</view>
			<text>{{ materialName }}</text>
		</view>
		<view class="text-input-box" data-tip="请输入物料批次信息">
			<view class="label-with-tip">
				批次：
				<view class="tip-icon">?</view>
			</view>
			<input type="text" v-model="batch" placeholder="请输入批次" />
		</view>
		<view class="text-input-box" data-tip="请输入不合格物料的数量">
			<view class="label-with-tip">
				不合格数量：
				<view class="tip-icon">?</view>
		</view>
			<input type="number" pattern="\d*" v-model="unqualifiedNum" placeholder="请输入不合格数量" />
		</view>
		<view class="text-input-box" data-tip="请输入需要回收的物料数量">
			<view class="label-with-tip">
				需回收数量：
				<view class="tip-icon">?</view>
		</view>
			<input type="number" pattern="\d*" v-model="recycleNum" placeholder="请输入需回收数量" />
		</view>
		<view class="border-goods-type" @click="goCheck()" data-tip="点击选择不良原因">
			<view class="section-title">
				不良原因选择：
				<view class="tip-icon">?</view>
			</view>
			<goodstype v-for="(item, index) in assembleType" :key="index" v-bind="item"></goodstype>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowListCollect"></taskmodule>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script setup>
	import { ref } from 'vue';
	
	// 响应式数据
	const materialCode = ref('1234567');
	const materialName = ref('物料1');
	const batch = ref('1234567');
	const unqualifiedNum = ref('10');
	const recycleNum = ref('');
	
	const assembleType = ref([{
			name: "不良原因1",
			num: '',
			unit: '',
		},
		{
			name: "不良原因2",
			num: '',
			unit: '',
		},
		{
			name: "不良原因3",
			num: '',
			unit: '',
		},
		{
			name: "不良原因4",
			num: '',
			unit: '',
		},
		{
			name: "不良原因5",
			num: '',
			unit: '',
		},
		{
			name: "不良原因6",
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
			status: 1,
			title: '选择责任单位',
		},
		{
			status: 2,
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
	
	// 方法
	const goCheck = () => {
		uni.navigateTo({
			url:'/pages/taskgroup/my/buildtaskthir'
		})
	}
</script>

<style lang="less" scoped>
	.task-wrapper {
		padding: 20rpx;
	}
	
	.text-input-box {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
		position: relative;
		
		&::after {
			content: attr(data-tip);
			position: absolute;
			left: 100%;
			top: 50%;
			transform: translateY(-50%);
			background-color: #f5f5f5;
			color: #666;
			padding: 8rpx 12rpx;
			border-radius: 4rpx;
			font-size: 24rpx;
			white-space: nowrap;
			opacity: 0;
			transition: opacity 0.3s;
			z-index: 10;
			margin-left: 10rpx;
			box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
		}
		
		&:hover::after {
			opacity: 1;
		}
	}
	
	.info-detail {
		display: flex;
		margin-bottom: 20rpx;
		position: relative;
		
		&::after {
			content: attr(data-tip);
			position: absolute;
			left: 100%;
			top: 50%;
			transform: translateY(-50%);
			background-color: #f5f5f5;
			color: #666;
			padding: 8rpx 12rpx;
			border-radius: 4rpx;
			font-size: 24rpx;
			white-space: nowrap;
			opacity: 0;
			transition: opacity 0.3s;
			z-index: 10;
			margin-left: 10rpx;
			box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
		}
		
		&:hover::after {
			opacity: 1;
		}
	}
	
	.label-with-tip {
		display: flex;
		align-items: center;
		
		.tip-icon {
			display: inline-block;
			width: 24rpx;
			height: 24rpx;
			background-color: #007aff;
			color: white;
			border-radius: 50%;
			font-size: 18rpx;
			text-align: center;
			line-height: 24rpx;
			margin-left: 8rpx;
		}
	}
	
	input {
		width: 60%;
		padding: 12rpx;
		border: 1rpx solid #ddd;
		border-radius: 4rpx;
	}
	
	.border-goods-type {
		margin: 20rpx 0;
		padding: 20rpx;
		border: 1rpx solid #ddd;
		border-radius: 8rpx;
		position: relative;
		
		&::after {
			content: attr(data-tip);
			position: absolute;
			left: 100%;
			top: 20rpx;
			background-color: #f5f5f5;
			color: #666;
			padding: 8rpx 12rpx;
			border-radius: 4rpx;
			font-size: 24rpx;
			white-space: nowrap;
			opacity: 0;
			transition: opacity 0.3s;
			z-index: 10;
			margin-left: 10rpx;
			box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
		}
		
		&:hover::after {
			opacity: 1;
		}
	}
	
	.section-title {
		margin-bottom: 16rpx;
		font-weight: bold;
		
		.tip-icon {
			display: inline-block;
			width: 24rpx;
			height: 24rpx;
			background-color: #007aff;
			color: white;
			border-radius: 50%;
			font-size: 18rpx;
			text-align: center;
			line-height: 24rpx;
			margin-left: 8rpx;
		}
	}
	
	.border-process {
		margin-top: 20rpx;
	}
</style>
