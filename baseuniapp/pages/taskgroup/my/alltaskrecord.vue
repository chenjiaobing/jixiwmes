<template>
	<view class="complete-wrapper"> 
	 <view class="task-box">
		 <view class="task-type">
			<view class="task-text" @tap="noComplete()" :class="status == 0 ? 'blue-color' : 'black-color'">
				未完成任务
			</view>
			<view class="al-line" v-if="status == 0"></view>
		</view>
		<view class="task-type">
			<view class="task-text" @tap="alreadyComplete()" :class="status == 1 ? 'blue-color' : 'black-color'" >
				已完成任务
			</view>
			<view class="al-line" v-if="status == 1"></view>
		</view>
	</view>
	<view class="job-item" v-for="(item,index) in noCompleteTaskList" :key="index" v-if="status == 0">
		<view class="left">
			<view :class="item.priority == '0'?'bcolor':'rcolor'">
					{{item.priority == '0' ? '普通' : '紧急'}}
			</view>
		</view>
			<view class="info">
				<view class="info-detail">
					{{item.taskType}}
				</view>
				<view class="info-detail">
					单号：<text>{{item.taskNo}}</text>
				</view>
				<view class="info-detail">
					请求时间：<text>{{item.reqTime}}</text>
				</view>
				<view class="info-detail">
					物料：<text>{{item.material}}</text>
				</view>
				<view class="info-detail">
					数量：<text>{{item.materialNum}}</text>
				</view>
		</view>
	</view>
	<view class="job-item" v-for="(comItem,index) in completeTaskList" :key="index" v-if="status == 1">
		<view class="left">
		   <view :class="comItem.priority == '0'?'bcolor':'rcolor'">
			{{comItem.priority == '0' ? '普通' : '紧急'}}
		 </view>
		</view>
			<view class="info">
				<view class="info-detail">
					{{comItem.taskType}}
				</view>
				<view class="info-detail">
					单号：<text>{{comItem.taskNo}}</text>
				</view>
				<view class="info-detail">
					请求时间：<text>{{comItem.reqTime}}</text>
				</view>
				<view class="info-detail">
					物料：<text>{{comItem.material}}</text>
				</view>
				<view class="info-detail">
					数量：<text>{{comItem.materialNum}}</text>
				</view>
				<view class="info-detail">
				  完成时间：<text>{{comItem.completeTime}}</text>
				</view>
				<!-- <button class="print-button" type="default" @tap="printTask(index)">打印</button> -->
		    </view>
	</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import { defineComponent, ref, onLoad } from 'vue';
	export default defineComponent({
		setup() {
			// 响应式数据
			const flag = ref(-1);
			const noCompleteTaskList = ref([]);
			const status = ref(0);
			const pr = ref('');
			const completeTaskList = ref([]);

			// 方法定义
			const getTaskList = () => {
				uni.$http.get('/base/report/query', {
					params: {
						reportType: 'WDWWCRW'
					}
				}).then(res => {
					if (res.data.success) {
						console.log(res, '数据');
						let arr = res.data.result;
						noCompleteTaskList.value = [];
						for (let i = 0; i < arr.length; i++) {
							let item = {
								priority: arr[i].data01Show,
								taskType: arr[i].data02Show,
								taskNo: arr[i].data03Show,
								reqTime: arr[i].data04Show,
								material: arr[i].data05Show,
								materialNum: arr[i].data06Show,
							};
							noCompleteTaskList.value.push(item);
						}
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			const noComplete = () => {
				status.value = 0;
				getTaskList();
			};

			const alreadyComplete = () => {
				status.value = 1;
				uni.$http.get('/base/report/query', {
					params: {
						reportType: 'WDYWCRW'
					}
				}).then(res => {
					if (res.data.success) {
						console.log(res, '数据');
						let arr = res.data.result;
						completeTaskList.value = [];
						for (let i = 0; i < arr.length; i++) {
							let item = {
								priority: arr[i].data01Show,
								taskType: arr[i].data02Show,
								taskNo: arr[i].data03Show,
								reqTime: arr[i].data04Show,
								material: arr[i].data05Show,
								materialNum: arr[i].data06Show,
								completeTime: arr[i].data07Show,
							};
							completeTaskList.value.push(item);
						}
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			const printTask = (index) => {
				uni.$http.get('/base/print/sendprintcommand', {
					params: {
						printId: 'renwu'
					}
				}).then(res => {
					if (res.data.success) {
						console.log(res, '数据');
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			// 生命周期钩子
			onLoad(() => {
				getTaskList();
			});

			return {
				flag,
				noCompleteTaskList,
				status,
				pr,
				completeTaskList,
				getTaskList,
				noComplete,
				alreadyComplete,
				printTask
			};
		}
	})
</script>

<style lang="less" scoped>

 page {
 	background-color: #FFFFFF;
 }
 .task-box {
 	display: flex;
 	justify-content: space-around;
 	font-size: 40rpx;
 	background-color: #F5F5F5;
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
 .job-item {
 	position: relative;
 	padding-top: 32rpx;
 	padding-bottom: 22rpx;
 	display: flex;
 	border-bottom-width: 1px;
 	border-bottom-style: solid;
 	border-bottom-color: rgba(187, 187, 187, .3);
	}

	.left {
		display: flex;
		flex-direction: column;
		justify-content: center;
		align-items: center;
		margin-right: 15rpx;
		margin-left: 10rpx;
		text-align: center;
		line-height: 106rpx;
		font-size: 24rpx;
			
	     .rcolor{
				color: #FF0000;
				border-color: #FF0000;
				width: 106rpx;
				height: 106rpx;
				border-color: #FF0000;
				border-style: solid;
				border-radius: 50%;
				border-width: 1px;
			}
	    .bcolor{
				color: #007AFF;
				width: 106rpx;
				height: 106rpx;
				border-color: #007AFF;
				border-style: solid;
				border-radius: 50%;
				border-width: 1px;
			}
		}

		.info {
			padding-left: 8rpx;
			flex: 1;
			position: relative;

			view {
				margin-top: 16rpx;
			}
		}
	
  .print-button{
  	margin-top: 30rpx;
  	width: 200rpx;
  	margin-left: 20rpx;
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
