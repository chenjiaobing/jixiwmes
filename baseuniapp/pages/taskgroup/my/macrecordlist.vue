<template>
	<view class="container">
		<view class="card-box">
			<view class="retu-icon" @click="goBack()">
				<image src="../../../static/left-arrow.png" mode=""></image>  
			</view>
			<image src="../../../static/indexImage/backgroundBlue.png" mode=""></image>
			<view class="task-center1">
				未完成点检任务
			</view>
			<view class="top-input1">
			<input type="text" placeholder="请输入或扫描单号查询" 
			 class="in-pd"
			 v-model="djNo"
			 placeholder-class="phcl" @focus="registerBroa" @blur="destroyBroa"
			 focus="true"/>
			</view>
		<scan></scan>
		 </view>
		<view class="details-repair" v-for="(item,index) in noCompleteInspList" :key="index" v-if="status == 0" >
			<view class="top-detail">
				<view class="task-types1">
					点检任务
				</view>
				<view class="dj-report" @tap="abnormalReport(item)">
					异常上报
				</view>
			</view>
			<view class="mid-info">
				<view class="info-detail">
					点检单号：<text>{{item.checkNo}}</text>
				</view>
				<view class="info-detail">
					点检设备：<text>{{item.macName}}</text>
				</view>
				<view class="info-detail">
					设备编码：<text>{{item.macNo}}</text>
				</view>
				<view class="info-detail">
					点检时间：<text>{{item.createTime}}</text>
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
	export default {
		components: {
			scan
		},
		data() {
			return {
				flag: -1,
				noCompleteInspList: [],
				status: 0,
				djNo:'',
				pageNo:1,
				pageSize:10,
				total: 0,
				objectNo:{},
			}
		},
		watch: {
			djNo: {
				handler(val) {
					this.getMacRecordListBydjNo()
				}
			},
		},
		onShow(){
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId(data.code)
				})
				this.djNo = ''
				this.getMacRecordList()
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		onPullDownRefresh(){
			this.pageNo = 1
			this.total = 0
			this.noCompleteInspList = []
			this.getMacRecordList();
		},
		onReachBottom(){
			// console.log('我是触底刷新')
			if(this.noCompleteInspList.length < this.total){
				this.pageNo++
				this.getMacRecordList();
			}
		},
		methods: {
			registerBroa() { 
				console.log("获取焦点")
			},
			destroyBroa() {
				console.log("失去焦点")
			},
			getMacRecordListBydjNo:debounce(function(){
				this.noCompleteInspList = []
				this.getMacRecordList()
			},1000),
			getMacRecordList(){
				uni.showLoading({
					title:'加载中....'
				})
				this.$http.get('/ot/otInspRecord/list', {
					params: {
						checkStatus: '未点检',
						checkNo:this.djNo,
						pageSize:this.pageSize,
						pageNo:this.pageNo
					}
				}).then(res => {
					uni.hideLoading()
					if (res.data.success) {
						uni.stopPullDownRefresh()
						this.noCompleteInspList = this.noCompleteInspList.concat(res.data.result.records)
						this.total = res.data.result.total
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			},
			abnormalReport(item){
				this.objectNo.linkNo = item.checkNo
				this.objectNo.linkType = 'dianjian'
				this.objectNo.taskType = 'dianjian'
				this.goAbnormal()
			},
			goAbnormal(){
				let item1 = JSON.stringify(this.objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			// getScanId(id, newRssi) {
			// 	if (id) {
			// 		this.rfidList.push(id);
			// 	}
			// },
			getScanId(id, newRssi) {
				if (id) {
					console.log(id, '监听事件')
					// this.pickRfid(id)
					this.djNo = id
				}
			},
			goNext(item, index) {
				console.log(item, index)
				uni.navigateTo({
					url: '/pages/taskgroup/my/maccheckfir?item=' + JSON.stringify(item)
				})
			},
			goBack(){
				uni.navigateBack(1)
			}
		}
	}
</script>

<style lang="less" scoped>
page{
 		background-color: rgba(247, 247, 247, 100);
 	}
 .container {
 	position: relative;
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
 	
 		.task-center1{
 			position: absolute;
 			top: 50rpx;
 			left: 287rpx;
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
 		.repair-task{
 			padding-top: 2px;
 			margin-right: 100rpx;
 		}
 		.dj-report{
 			padding-top: 2px;
 			color: #FF0000;
 			font-weight: bold;
 			margin-left: 420rpx;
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
</style>
