<template>
	<view class="container">
		  <view class="card-box">
			<view class="retu-icon" @click="goBack()">
				<image src="../../../static/left-arrow.png" mode=""></image>
			</view>
			<image src="../../../static/indexImage/backgroundBlue.png" mode=""></image>
			<view class="task-center">
				移库任务(散托)
			</view>
			<view class="right-but" @click="goStockPageList" v-if="newBut">
				新建移库
			</view>
			<view class="top-input1">
				<input type="text" placeholder="请输入/扫描仓位编码或托盘号查询" class="in-pd" v-model='stackNo'
					placeholder-class="phcl" @focus="registerBroa" @blur="destroyBroa" focus="true" />
			</view>
			<scan></scan>
		  </view>
		<view class="task-info">

			<view class="job-item" @click="goNext(item,index)" v-for="(item,index) in noCompleteInspList" :key="index">
				<view class="imageStyle">
					<image src="../.././../static/34.png" mode=""></image>
				</view>
				<view class="right">
					<view class="info">
						<view class="left">
							<view :class="'icon'">
								{{(item.taskNum || 0) +item.taskUnit}}
							</view>
							<view class="name-size">
								<!-- {{item.attr1}} -->
							</view>
						</view>
						<view class="info-size">
							物料件号：{{item.materialCode}}
						</view><view class="info-size">
							物料名称：{{item.materialName}}
						</view>
						<view class="info-size">
							源库位：{{item.sourceStorage}}
						</view>
						<view class="info-size">
							源托盘码：{{item.stackNo}}
						</view>
					</view>
					<!-- <view class="task-process">
						<view class="process-info" :style="'width:'+20+'%'">
						</view>
					</view> -->
					<!-- <view class="time-box">
						<view class="left-time">
							{{$t('jobItem.estimated-completion-time')}}：{{item.materialCode}}
						</view>
						<view class="right-time">
							{{$t('jobItem.remaining-time')}}：{{item.materialCode}}
						</view>
					</view> -->
				</view>
			</view>
		</view>
	</view>
	<!-- <view class="task-wrapper">
		<view class="top-input">
			<input type="text" placeholder="请输入或扫描托盘码" class="in-pd" placeholder-class="phcl" @focus="registerBroa"
				@blur="destroyBroa" v-model="stackNo" focus="true" />
		</view>
		<scan></scan>

		

		<view class="info-item-DJ" v-for="(item,index) in noCompleteInspList" :key="index" v-if="status == 0">
			<button @tap="goNext(item,index)">
				去完成
			</button>
			<view class="info-box1">
				物料件号：{{item.materialCode}}
			</view>
			<view class="info-box1">
				物料名称：{{item.materialName}}
			</view>
			<view class="info-box1">
				源库位：{{item.sourceStorage}}
			</view>
			<view class="info-box1">
				单位：{{item.taskUnit}}
			</view>
			<view class="info-box1">
				托盘码：{{item.stackNo}}
			</view>
		</view>
	</view> -->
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
				stackNo: '',
				newBut:false
			}
		},
		watch: {
			stackNo: {
				handler(val) {
					this.getYikuTaskList(val)
				}
			},
		},
		onShow() {
			if(this.$store.getters.onShowFlag){
				this.destroyBroa()
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId(data.code)
				})
				this.stackNo = ''
				this.getYikuTaskList1()
				this.getUserOper()
			}
		},
		onPullDownRefresh(){
			this.getYikuTaskList1()
			setTimeout(function(){
				uni.stopPullDownRefresh()
			},2000)
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		onLoad() {},
		onNavigationBarButtonTap() {
			this.goStockPageList()
		},
		methods: {
			registerBroa() { // 仓位
				console.log("获取焦点")
				this.flag = 1
			},
			destroyBroa() {},
			getYikuTaskList: debounce(function() {
				this.getYikuTaskList1()
			}, 1000),
			getYikuTaskList1() {
				this.$http.get('/busi/busiTaskYiku/getWwcList2', {
					params: {
						stackNo: this.stackNo,
						taskType: 'styiku',
						taskStatus: 'wwc',
						operUser: this.$store.getters.username
					}
				}).then(res => {
					uni.stopPullDownRefresh()
					if (res.data.success) {
						console.log(res.data.result, '数据')
						this.noCompleteInspList = []
						this.noCompleteInspList = res.data.result
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			},
			getUserOper() {
				this.$http.get('/base/baseUser/userconflist', {
					params: {
						userNo: this.$store.getters.username,
						confItemType: 'operType',
						confItem: 'yiku'
					}
				}).then(res => {
					if (res.data.success) {
						if(res.data.result.records && res.data.result.records.length > 0){
							this.newBut = true
						}
					}
				})
			},
			goBack() {
				uni.navigateBack(1)
			},
			getScanId(id, newRssi) {
				if (id) {
					console.log(id, '监听事件')
					// this.pickRfid(id)
					this.stackNo = id
				}
			},
			goStockPageList() {
				uni.navigateTo({
					url: '/pages/taskgroup/my/materialInfo?type=yiku'
				})
			},
			goNext(item) {
				console.log(item, "任务数据")
				uni.navigateTo({
					url: '/pages/taskgroup/autotransfertask/autotransferwho?item=' + JSON.stringify(item)
				})
			},
		}
	}
</script>

<style lang="less" scoped>
	page {
		background-color: #FFFFFF;
	}

	.top-input {
		input {
			width: 695rpx;
			height: 76rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			padding: 10rpx 0;
			margin-top: 30rpx;
			border-radius: 12rpx;
		}
	}

	.in-pd {
		text-indent: 20rpx;
	}

	.phcl {
		padding-left: 30rpx;
		font-size: 28rpx;

	}

	.info-item-DJ {
		display: flex;
		flex-direction: column;
		height: 220rpx;
		justify-content: space-around;
		margin-top: 20rpx;
		padding-bottom: 20rpx;
		border-bottom-width: 1px;
		border-bottom-style: solid;
		border-bottom-color: rgba(187, 187, 187, .3);
		font-size: 28rpx;
		font-family: PingFangSC-regular;
		position: relative;

		.info-box1 {
			color: #000000;
			font-family: PingFangSC-regular;
			font-weight: 400;
		}

		button {
			width: 132rpx;
			height: 68rpx;
			font-size: 20rpx;
			line-height: 68rpx;
			text-align: center;
			position: absolute;
			right: 20rpx;
			top: 60rpx;
			background-color: #60a5f2;
			border-radius: 40rpx;
			color: #fff;
			z-index: 1;
		}
	}

	//  ---------------------------------------

	.job-item {
		position: relative;
		width: 710rpx;
		// height: 531rpx;
		margin-top: 20rpx;
		padding-left: 20rpx;
		margin-left: 20rpx;
		border-radius: 20rpx;
		font-size: 30rpx;
		font-family: PingFang SC;
		display: flex;
		background-color: #FFFFFF;
		border-bottom-width: 1px;
		border-bottom-style: solid;
		border-bottom-color: rgba(187, 187, 187, .3);
		padding-bottom: 25rpx;

		image {
			width: 30rpx;
			height: 30rpx;
			position: absolute;
			right: 20rpx;
			top: 210rpx;
			z-index: 10;
		}
	}

	.left {
		display: flex;
		margin-bottom: 20rpx;
	}

	.icon {
		width: 135rpx;
		line-height: 40rpx;
		border-style: solid;
		border-width: 1px;
		text-align: center;
		border-radius: 10rpx;
		color: #FFFFFF;
		margin-right: 10rpx;
		background-color: #00A7F6;
	}

	.tag {
		width: 135rpx;
		line-height: 40rpx;
		border-style: solid;
		border-width: 1px;
		text-align: center;
		border-radius: 10rpx;
		color: #FFFFFF;
		margin-right: 10rpx;
		background-color: #FF0C00;
	}

	.name-size {
		margin-top: 100rpx;
	}

	.info-size {
		margin-bottom: 30rpx;
	}

	.right {
		flex: 1;
		position: relative;

		.info {
			padding-left: 8rpx;

			view {
				margin-top: 16rpx;
			}
		}
	}

	.task-process {
		margin-top: 24rpx;
		background-color: #567FB4;
		height: 22rpx;
		border-radius: 20rpx;
		margin-right: 10rpx;
	}

	.process-info {
		border-radius: 20rpx;
		background: #7FD6FF;
		text-align: center;
		color: #FFFFFF;
	}

	.time-box {
		margin-top: 24rpx;
		color: #2a2a2a;
		display: flex;

		.left-time {
			margin-right: 30rpx;
		}
	}

	.container {
		position: relative;
			background-color: #eeeeee;
	}

	.card-box {
		width: 100%;
		height: 560rpx;
		margin-top: -10rpx;
		padding-bottom: calc(10px + 40rpx);
		position: relative;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.card-box1 {
		width: 100%;
		height: 500rpx;
		margin-top: -10rpx;
		padding-bottom: calc(10px + 40rpx);
		position: relative;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.task-center {
		position: absolute;
		top: 50rpx;
		left: 268rpx;
		font-size: 32rpx;
		color: #FFFFFF;
	}

	.taskno-input {
		position: relative;
		top: -420rpx;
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

	.in-pd {
		text-indent: 20rpx;

	}

	.phcl {
		padding-left: 30rpx;
		font-size: 28rpx;
		color: #ffffff;
	}

	.card {
		width: 750rpx;
		position: absolute;
		top: 220rpx;
		display: flex;
		left: 6rpx;
		overflow: auto;
		justify-content: space-around;
	}

	.card1 {
		width: 750rpx;
		position: absolute;
		top: 140rpx;
		display: flex;
		left: 6rpx;
		overflow: auto;
		justify-content: space-around;
	}

	.detail-info {
		font-size: 28rpx;
		color: #ffffff;
		white-space: nowrap;
		margin-right: 20rpx;
		text-align: center;
	}

	.detail-num {
		font-size: 50rpx;
		padding-bottom: 5rpx;
	}

	.title {
		margin-top: 2rpx;
		font-size: 30rpx;
	}

	.bottom-line {
		width: 80rpx;
		height: 10rpx;
		margin-top: 10rpx;
		background-color: #ffffff;
		border-radius: 10rpx;
	}

	.detail-info1 {
		font-size: 28rpx;
		color: #ffffff;
		font-weight: bold;
		white-space: nowrap;
		margin-right: 20rpx;
		text-align: center;
	}

	.task-info {
		position: relative;
		top: -300rpx;
		// height: 850rpx;
		// overflow: auto;
	}
	.retu-icon {
		position: absolute;
		top: 50rpx;
		left: 10rpx;
		z-index: 10;
		width: 50rpx;
		height: 40rpx;

		image {
			width: 100%;
			height: 100%;
		}
	}
	.right-but {
		position: absolute;
		top: 50rpx;
		right: 20rpx;
		z-index: 10;
		height: 40rpx;
		color: #FFFFFF;
	}
	.top-input1 {
		position: relative;
		top: -390rpx;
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
</style>
