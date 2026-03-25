<template>
	<view class="container">
		<view class="card-box">
			<view class="retu-icon" @click="goBack()">
				<image src="../../../static/left-arrow.png" mode=""></image>  
			</view>
			<image src="../../../static/indexImage/backgroundBlue.png" mode=""></image>
			<view class="task-center1">
				稽核任务
			</view>
			<view class="top-input1">
				<view class="info-detail">
					<input type="text" placeholder="请输入或扫描单号查询" 
					 class="in-pd"
					 v-model="jHNo"
					 placeholder-class="phcl" @focus="registerBroa" @blur="destroyBroa"
					 focus="true"/>
				</view>
			</view>
		<scan scanType="稽核"></scan>
	 </view>
		<view class="details-repair" v-for="(item,index) in auditList" :key="index" >
			<view class="top-detail">
				<view class="task-types1">
					稽核任务
				</view>
				<view class="jh-location">
					区域：<text>{{item.sourceStorage}}</text>
				</view>
				<view  class='abno-report1' @tap="abnormalReport(item)">
					异常上报
				</view>
			</view>
			<view class="mid-info">
				<view class="info-detail">
					任务单号：<text>{{item.taskNo}}</text>
				</view>
				<view class="info-detail">
					关联单号：<text>{{item.linkNo}}</text>
				</view>
				<view class="info-detail">
					关联类型：<text>{{item.linkType}}</text>
				</view>
				<view class="info-detail">
					稽核时间：<text>{{item.createTime}}</text>
				</view>
				<view class="confirm-button" @tap="goNext(item,index)">
					去完成
				</view>
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import {
		debounce
	} from '@/common/util/tools.js';
	import { defineComponent, ref, onShow, onHide, onLoad, onPullDownRefresh, onReachBottom, watch } from 'vue';
	export default defineComponent({
		components: {
			scan
		},
		setup() {
			const status = ref(0);
			const auditList = ref([]);
			const pageNo = ref(1);
			const pageSize = ref(10);
			const total = ref(0);
			const jHNo = ref('');
			const objectNo = ref({});

			const registerBroa = () => {
				console.log("获取焦点");
			};

			const destroyBroa = () => {
				console.log("失去焦点");
			};

			const getAuditList = () => {
				uni.showLoading({
					title: '加载中....'
				});
				uni.$http.get('/ot/otRecheckTask/list', {
					params: {
						status: '未完成',
						linkNo: jHNo.value,
						pageSize: pageSize.value,
						pageNo: pageNo.value
					}
				}).then(res => {
					uni.hideLoading();
					if (res.data.success) {
						uni.stopPullDownRefresh();
						auditList.value = auditList.value.concat(res.data.result.records);
						total.value = res.data.result.total;
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			const getAuditListByjhNo = debounce(() => {
				auditList.value = [];
				getAuditList();
			}, 1000);

			const onRefresh = () => {
				pageNo.value = 1;
				total.value = 0;
				auditList.value = [];
				getAuditList();
			};

			const abnormalReport = (item) => {
				objectNo.value.linkNo = item.taskNo;
				objectNo.value.linkType = 'jihe';
				objectNo.value.taskType = 'jihe';
				goAbnormal();
			};

			const goAbnormal = () => {
				let item1 = JSON.stringify(objectNo.value);
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				});
			};

			const getScanId = (id, newRssi) => {
				if (id) {
					console.log(id, '监听事件');
					jHNo.value = id;
				}
			};

			const goNext = (item, index) => {
				console.log(item, index);
				uni.navigateTo({
					url: '/pages/taskgroup/audittask/auditfir?item=' + JSON.stringify(item)
				});
			};

			const goBack = () => {
				let pages = getCurrentPages(); //获取page
				let prevPage;
				for (let i = 0; i < pages.length; i++) {
					if (pages[i].route == 'pages/index/index') {
						prevPage = pages[i];
					}
				}
				uni.$Router.replaceAll({
					name: 'index',
					params: {
						tabbarIndex: 1
					}
				});
			};

			watch(jHNo, (val) => {
				getAuditListByjhNo();
			});

			onShow(() => {
				uni.$off('scan');
				uni.$on('scan', function(data) {
					getScanId(data.code);
				});
				uni.hideLoading();
			});

			onHide(() => {
				uni.$off('scan'); // 页面隐藏时销毁
			});

			onLoad(() => {
				getAuditList();
			});

			onPullDownRefresh(() => {
				onRefresh();
			});

			onReachBottom(() => {
				if (auditList.value.length < total.value) {
					pageNo.value++;
					getAuditList();
				}
			});

			return {
				status,
				auditList,
				pageNo,
				pageSize,
				total,
				jHNo,
				objectNo,
				registerBroa,
				destroyBroa,
				abnormalReport,
				goNext,
				goBack
			};
		}
	})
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
 		.task-center1{
 			position: absolute;
 			top: 50rpx;
 			left: 287rpx;
 			font-size: 32rpx;
 			color: #FFFFFF;
 		}
 		.details-repair{
 			background-color: #FFFFFF;
 			width: 710rpx;
 			height: 530rpx;
			position: relative;
			top: -180rpx;
 			padding-top: 40rpx;
 			padding-left: 20rpx;
 			margin-left: 20rpx;
 			border-radius: 20rpx;
 			margin-bottom: 40rpx;
 		}
 		.top-detail{
 			display: flex;
 			padding-left: 9rpx;
 			font-size: 28rpx;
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
 		.jh-location{
 			padding-top: 2px;
 		}
 		.abno-report1{
 			padding-top: 2px;
 			color: #FF0000;
 			font-weight: bold;
			position: absolute;
			right: 15rpx;
 		}
 		.confirm-button{
			margin-top: 30rpx;
			width: 650rpx;
			height: 94rpx;
			margin-left: 10rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			border-radius: 20rpx;
			display: flex;
			justify-content: center;
			align-items: center;
			font-size: 40rpx;
		}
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
