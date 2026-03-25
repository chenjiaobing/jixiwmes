<template>
	<view class="container">
		<view class="card-box">
			<view class="retu-icon" @click="goBack()">
				<image src="../../../static/left-arrow.png" mode=""></image>  
			</view>
			<image src="../../../static/indexImage/backgroundBlue.png" mode=""></image>
				  <view class="task-center1">
				  	领用任务记录
				  </view>
				  <view class="top-input1">
				    <input type="text" placeholder="请输入或扫描单号查询" 
				  	class="in-pd"
					v-model="lyNo"
				  	placeholder-class="phcl" @focus="registerBroa" @blur="destroyBroa"
				  	:focus="true"/>
				  </view>
			<scan></scan>
		 </view>
		<view class="details-repair" v-for="(ta,index) in taskDetail" :key='index' >
			<view class="mid-info">
				<view class="info-detail">
					领用单号：<text>{{ta.data01Show}}</text>
				</view>
				<view class="info-detail">
					物料件号：<text>{{ta.data02Show}}</text>
				</view>
				<view class="info-detail">
					物料名称：<text>{{ta.data03Show}}</text>
				</view>
				<view class="info-detail">
					领用数量：<text>{{ta.data04Show}}</text>
				</view>
			</view>
			<view class="more-info" v-if="flag ==  index">
				<view class="info-detail">
					原厂批次：<text>{{ta.data01Expand}}</text>
				</view>
				<view class="info-detail">
					操作人：<text>{{ta.data02Expand}}</text>
				</view>
				<view class="info-detail">
					操作时间：<text>{{ta.data03Expand}}</text>
				</view>
				<view class="info-detail">
					领用原因：<text>{{ta.data04Expand}}</text>
				</view>
				<view class="info-detail">
					工废/料废：<text>{{ta.data05Expand}}</text>
				</view>
				<view class="info-detail">
					责任人：<text>{{ta.data06Expand}}</text>
				</view>
				<view class="info-detail">
					处理建议：<text>{{ta.data07Expand}}</text>
				</view>
				<view class="info-detail">
					不合格描述：<text>{{ta.data08Expand}}</text>
				</view>
				<view class="example-body">
					<uni-file-picker class="example-body" limit="5" title="上传照片"></uni-file-picker>
				</view>
			</view>
			<view class="info-blue" @tap="openMore(index)">
				{{flag ==  index ? "收起" : "展开"}}
			</view>
			
		</view>
	</view>
	</view>

</template>

<script>
	import { defineComponent, ref, onLoad, onShow, onHide, watch } from 'vue';
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import { TASK_TYPE, TASK_TYPES } from "@/common/util/constants";
	import scan from '@/components/scan.vue';
	import { debounce } from '@/common/util/tools.js';
	export default defineComponent({
		components: {
			scan
		},
		setup() {
			const open = ref(true);
			const isFold = ref(true);
			const taskDetail = ref([]);
			const flag = ref(-1);
			const lyNo = ref('');

			const registerBroa = () => {
				console.log("获取焦点");
			};

			const destroyBroa = () => {
				console.log("失去焦点");
			};

			const getReportList = debounce(() => {
				uni.$http.get('/base/report/query', {
					params: {
						reportType: 'LY',
						query01: lyNo.value
					}
				}).then(res => {
					if (res.data.success) {
						taskDetail.value = res.data.result;
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			}, 1000);

			const openMore = (index) => {
				if (flag.value == index) {
					flag.value = -1;
				} else {
					flag.value = index;
				}
			};

			const success = (e) => {
				console.log('上传成功');
			};

			const fail = (e) => {
				console.log('上传失败：', e);
			};

			const getScanId = (id, newRssi) => {
				if (id) {
					console.log(id, '监听事件');
					lyNo.value = id;
				}
			};

			const goBack = () => {
				uni.navigateBack(1);
			};

			onLoad(() => {
				getReportList();
			});

			onShow(() => {
				uni.$off('scan');
				uni.$on('scan', function(data) {
					getScanId(data.code);
				});
			});

			onHide(() => {
				uni.$off('scan'); // 页面隐藏时销毁
			});

			watch(lyNo, (val) => {
				getReportList(val);
			});

			return {
				open,
				isFold,
				taskDetail,
				flag,
				lyNo,
				registerBroa,
				destroyBroa,
				getReportList,
				openMore,
				success,
				fail,
				getScanId,
				goBack
			};
		}
	});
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
			top: 30rpx;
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
     	position: relative;
     	top: -180rpx;
     	padding-top: 40rpx;
     	padding-left: 20rpx;
     	margin-left: 20rpx;
     	border-radius: 20rpx;
     	margin-bottom: 40rpx;
     }
	 .info-blue {
	 		color: rgba(40, 138, 247, 100);
	 		margin-top: 20rpx;
	 		text-align: center;

	 	}
	.example-body{
			margin-top: 30rpx;
			border-radius: 10rpx;
			margin-bottom: 20rpx;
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