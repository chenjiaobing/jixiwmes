<template>
	<view class="container">
	  <view class="card-box">
		  <view class="retu-icon" @click="goBack()" data-tip="返回上一页">
		  	<image src="../../../static/left-arrow.png" mode=""></image>  
			<view class="tip-icon-small">?</view>
		  </view>
			  <image src="../../../static/indexImage/backgroundBlue.png" mode=""></image>
			  <view class="task-center">
			  	加工任务
			  </view>
			  <view class="top-input1" data-tip="请输入或扫描盛具码进行任务查询">
			    <input type="text" placeholder="请输入或扫描盛具码" 
			  	class="in-pd"
				v-model='condition'
			  	placeholder-class="phcl" @focus="registerBroa" @blur="destroyBroa"/>
				<view class="tip-icon-small input-tip">?</view>
			  </view>
			  
			<view class="task-box1">
				 <view class="task-type" data-tip="查看未完成的加工任务">
				  	<view class="task-text" @tap="notget('未完成')" :class="workStatus == '未完成,部分取消' ? 'blue-color' : 'black-color'">
				  		未完成
				  	</view>
				  	<view class="al-line" v-if="workStatus == '未完成,部分取消'""></view>
				</view>
				<view class="task-type" data-tip="查看已完成的加工任务">
					<view class="task-text" @tap="notget('已完成')" :class="workStatus == '已完成' ? 'blue-color' : 'black-color'" >
						已完成
					</view>
					<view class="al-line" v-if="workStatus == '已完成'""></view>
				</view>
			</view>
	   </view>
			
		<view v-if="workStatus !== '已完成'">
			<view class="details1" v-for="(item,index) in workList" :key="index" data-tip="加工任务详情">
				<view class="top-detail">
					<view class="task-types1">
						{{item.planNum - item.conpleteNum}}
					</view>
					<view >
						未清数量
					</view>
				</view>
				<view class="mid-info">
					<view class="info-detail">
						加工单号：<text>{{item.workNo}}</text>
					</view>
					<view class="info-detail">
						总成件号：<text>{{item.workGoodsNo}}</text>
					</view>
					<view class="info-detail">
						总成名称：<text>{{item.materialName}}</text>
					</view>
					<view class="info-detail">
						需求日期:<text>{{item.planTime}}</text>
					</view>
					<button  v-if="taskType.indexOf('fenzhuang') > -1" class="confirm-button confirm-button-colo" @tap="goToXiaxian('0',item)" data-tip="点击开始该加工任务">
						开始加工
					</button>
					<button v-if="taskType.indexOf('fenzhuangxiaxian') > -1" class="confirm-button confirm-button-colo1" @tap="goToXiaxian('1',item)" data-tip="点击进行加工下线操作">
						加工下线
					</button>    
				</view>
			</view>
		</view>
		<view v-else>
			<view class="details1" v-for="(item,index) in workList" :key="index" data-tip="已完成加工任务详情">
				<view class="top-detail">
					<view class="task-types1">
						{{item.conpleteNum}}
					</view>
					<view >
						已完成数量
					</view>
				</view>
				<view class="mid-info">
					<view class="info-detail">
						加工单号：<text>{{item.workNo}}</text>
					</view>
					<view class="info-detail">
						总成件号：<text>{{item.workGoodsNo}}</text>
					</view>
					<view class="info-detail">
						总成名称：<text>{{item.materialName}}</text>
					</view>
					<view class="info-detail">
						需求日期:<text>{{item.planTime}}</text>
					</view>
				</view>
			</view>
		</view>
	 <Ywatermark></Ywatermark> </view>
</template>

<script setup>
	import { ref, watch, onLoad, onShow, onHide, onPullDownRefresh, onReachBottom } from 'vue';
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import { TASK_TYPE, TASK_TYPES } from '@/common/util/constants';
	import {
		debounce
	} from '@/common/util/tools.js';
	
	// 组件注册
	const components = {
		scan
	};
	
	// 响应式数据
	const pageNo = ref(1);
	const pageSize = ref(10);
	const total = ref(0);
	const condition = ref('');
	const workList = ref([]);
	const taskType = ref(uni.getStorageSync(TASK_TYPES));
	const workStatus = ref('未完成,部分取消');
	
	// 监听condition变化
	watch(condition, (val) => {
		confirmContainer();
	});
	
	// 生命周期钩子
	onLoad(() => {
		refreshList();
		getWorkList();
	});
	
	onShow(() => {
		uni.hideLoading();
	});
	
	onHide(() => {
		uni.$off('scan'); // 页面隐藏时销毁
	});
	
	onPullDownRefresh(() => {
		refreshList();
		getWorkList();
	});
	
	onReachBottom(() => {
		if (workList.value.length < total.value) {
			pageNo.value++;
			getWorkList();
		}
	});
	
	// 方法
	const registerBroa = () => {
		console.log("获取焦点");
	};
	
	const destroyBroa = () => {
		console.log("失去焦点");
	};
	
	const notget = (status) => {
		if (status == '未完成') {
			workStatus.value = '未完成,部分取消';
		} else {
			workStatus.value = status;
		}
		refreshList();
		getWorkList();
	};
	
	const refreshList = () => {
		pageNo.value = 1;
		total.value = 0;
		workList.value = [];
	};
	
	const getWorkList = () => {
		uni.showLoading({
			title: '加载中....'
		});
	    uni.$http.get('/busi/busiWork/list1', {
	   	params: {
				condition: condition.value,
				workStatus: workStatus.value,
				pageSize: pageSize.value,
				pageNo: pageNo.value
		   }
		  }).then(res => {
			  uni.hideLoading();
		   	if (res.data.success) {
					uni.stopPullDownRefresh();
					total.value = res.data.result.total;
					let arr = res.data.result.records;
					workList.value = workList.value.concat(arr);
			   } else {
			   		tip.alert('操作失败', 'error');
			   }
		   });
	};
	
	const confirmContainer = debounce(() => {
		if (!condition.value) {
			return;
		}
		refreshList();
		getWorkList();
	}, 1000);
	
	const goToXiaxian = (type, work) => {
		if (type === '0') {
			uni.navigateTo({
				url: '/pages/taskgroup/my/offlinescan3?workNo=' + work.workNo
			});
		} else if (type === '1') {
			uni.navigateTo({
				url: '/pages/taskgroup/my/offlinescan1?workNo=' + work.workNo
			});
		}
	};
	
	const goBack = () => {
		uni.navigateBack(1);
	};
</script>

<style lang="less" scoped>
page{
		background-color: rgba(247, 247, 247, 100);
	}
.container {
	position: relative;
	}
	.retu-icon{
		position: absolute;
		top: 50rpx;
		left: 10rpx;
		z-index: 10;
		width: 50rpx;
		height: 40rpx;
		image{
			width: 100%;
			height: 100%;
		}
	}
	.card-box {
		width: 100%;
		height: 460rpx;
		margin-top: -10rpx;
		padding-bottom: calc(10px + 40rpx);
		position: relative;
		image{
			width: 100%;
			height: 100%;
		}
		}
		.task-center{
			position: absolute;
			top: 50rpx;
			left: 306rpx;
			font-size: 32rpx;
			color: #FFFFFF;
		}
	.top-input1 {
		position: relative;
		top: -290rpx;
		left: 20rpx;
		input {
			background-color: #FFFFFF;
			width: 695rpx;
			height: 80rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			padding: 10rpx 0;
			margin-top: 30rpx;
			border-radius: 15rpx;
		}
	}
	.in-pd{
		text-indent: 20rpx;
	}
	.phcl {
		padding-left: 30rpx;
		font-size: 28rpx;
		color: #dddddd;
		
	}
	.task-box1 {
		display: flex;
		justify-content: space-around;
		font-size: 40rpx;
		background-color: #FFFFFF;
		position: relative;
		top: -250rpx;
		height: 140rpx;
		padding-top: 50rpx;
		border-top-right-radius: 50rpx;
		border-top-left-radius: 50rpx;
	}
	.blue-color{
		 color: rgba(40, 138, 247, 100);
	}
	.black-color{
		 color: rgba(16, 16, 16, 100);
	}
	
	.al-line {
		width: 58rpx;
		height: 12rpx;
		border-radius: 20rpx;
		background-color: rgba(40, 138, 247, 100);
		margin-left: 60rpx;
		margin-top: 10rpx;
	}
		.details1{
			background-color: #f0f0f0;
			width: 710rpx;
			height: 630rpx;
			margin-top: -10rpx;
			padding-top: 40rpx;
			padding-left: 20rpx;
			margin-left: 20rpx;
			border-radius: 20rpx;
			margin-bottom: 40rpx;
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
		.top-detail{
			display: flex;
			padding-left: 9rpx;
			font-size: 38rpx;
			font-weight: bold;
			position: relative;
		}
		.task-types1{
			width: 128rpx;
			height: 47rpx;
			border-style: solid;
			border-width: 1px;
			text-align: center;
			border-radius: 10rpx;
			color: #FFFFFF;
			margin-right: 10rpx;
			background-color: #00A7F6;
		}
		.abno-reportr{
			padding-top: 2px;
			color: #FF0000;
			font-weight: bold;
			position: absolute;
			right: 30rpx;
		}
		.confirm-button{
			margin-top: 30rpx;
			width: 650rpx;
			height: 94rpx;
			margin-left: 10rpx;
			color: rgba(255, 255, 255, 100);
			border-radius: 20rpx;
			display: flex;
			justify-content: center;
			align-items: center;
			font-size: 40rpx;
			position: relative;
			
			&::after {
				content: attr(data-tip);
				position: absolute;
				left: 50%;
				top: -40rpx;
				transform: translateX(-50%);
				background-color: #f5f5f5;
				color: #666;
				padding: 8rpx 12rpx;
				border-radius: 4rpx;
				font-size: 24rpx;
				white-space: nowrap;
				opacity: 0;
				transition: opacity 0.3s;
				z-index: 10;
				box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
			}
			
			&:hover::after {
				opacity: 1;
			}
		}
		.confirm-button-colo{
			background-color: #54cc13;
		}
		.confirm-button-colo1{
			background-color: #5500ff;
		}
		
	/* 操作提示样式 */
	.tip-icon-small {
		display: inline-block;
		width: 24rpx;
		height: 24rpx;
		background-color: #007aff;
		color: white;
		border-radius: 50%;
		font-size: 18rpx;
		text-align: center;
		line-height: 24rpx;
		position: absolute;
		z-index: 5;
	}
	
	.retu-icon .tip-icon-small {
		top: -8rpx;
		right: -8rpx;
	}
	
	.top-input1 .tip-icon-small {
		top: 45rpx;
		right: 30rpx;
	}
	
	.task-type {
		position: relative;
		
		&::after {
			content: attr(data-tip);
			position: absolute;
			bottom: -40rpx;
			left: 50%;
			transform: translateX(-50%);
			background-color: #f5f5f5;
			color: #666;
			padding: 8rpx 12rpx;
			border-radius: 4rpx;
			font-size: 24rpx;
			white-space: nowrap;
			opacity: 0;
			transition: opacity 0.3s;
			z-index: 10;
			box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
		}
		
		&:hover::after {
			opacity: 1;
		}
	}
</style>
