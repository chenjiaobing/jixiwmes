<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				<!-- 上线单号：<text>{{taskInfo.query01}}</text> -->
			</view>
			<view class="info-detail">
				存储区：<text>翻包区</text>
			</view>
			<view class="text-input-box">
				<view>
					搜索件号：
				</view>
				<view>
					<picker mode="selector" @change="changeOperUser($event)" :range-key="'text'" :range="range">
						<input type="text" placeholder="请选择" style="text-align: center;" v-model="materialCode" />
					</picker>
				</view>
			</view>
		</view>
		<view class="table-details">
			<view v-for="(item,index) in taskList" class="table-box">
				<view class="table-info-box">
					<view>
						{{item.query04}}
					</view>
					<view>
						{{item.query08}}:{{item.query09}}
					</view>
					<view>
						{{item.query11}}
					</view>
					<view class="right-triangle">
						<image src="../../../static/fanbaoNum.png" mode=""></image>
						<view class="triangle-num">{{item.query06}}</view>
					</view>
				</view>
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<view class="set-detail">
			<view class="detail-one">
				本次剩余<text class="fir-num">{{taskAllNum}}</text>架载具未取
			</view>
		</view>

		<view class="input-RFID1">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/载具码" :focus="true"
				style="text-align: center; " v-model="stackNo" />
			<button type="default" @tap="nextStep()">开始配送</button>
			<!-- <button type="default" @tap="nextBZ()">开始翻包</button> -->
		</view>
		<scan></scan>
		<Ywatermark></Ywatermark>
	</view>
</template>

<script>
	import unipoPup from '../../../components/uni-popup/uni-popup.vue'
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import {
		TASK_TYPE,
		TASK_TYPES
	} from "@/common/util/constants";
	import {
		debounce
	} from '@/common/util/tools.js';
	import scan from '@/components/scan.vue';
	export default {
		components: {
			scan
		},
		data() {
			return {
				turnFir: [],
				scanProcess: [],
				taskIm: {},
				flowList: [],
				stackNo: '',
				sBinNo: '',
				binNo: '',
				rssi: '',
				taskInfo: {},
				taskList: [],
				showTaskList: [],
				itemArray: [],
				flag: false,
				binRFID: '',
				range: [],
				materialCode: '',
				taskAllNum: 0,
				objectNo: {},
				rfidType: 'TP,SJ',
				flowIndex: '0'
			}
		},
		watch: {
			stackNo: {
				handler(val) {
					this.nextBZ()
				},
			}
		},
		onLoad(option) {
			this.taskIm = JSON.parse(option.task)
			// console.log(this.taskIm,'lalala')
			this.taskIm.listType = uni.getStorageSync(TASK_TYPE)
			this.getFlowList()
			this.getInfoList()
			this.getGroupBy()
			this.stackNo = ''
		},
		onHide() {
			// 页面隐藏销毁监听
			uni.$off('scan')
			// this.changeAct('','0')
		},
		onPullDownRefresh() {
			this.getGroupBy()
			this.getInfoList()
		},
		onShow() {
			// 注册监听前先销毁监听
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId2(data.code)
			})
			this.changeAct(this.rfidType, '0')
		},
		onNavigationBarButtonTap() {
			this.objectNo.linkNo = this.taskInfo.query01
			this.objectNo.linkType = this.taskInfo.query02
			this.objectNo.lineItemNo = this.taskInfo.query14
			this.objectNo.taskType = this.taskInfo.query15
			// console.log(this.objectNo,"我被点击了")
			if (!this.objectNo.lineItemNo) {
				return
			}
			this.goAbnormal()
		},
		methods: {
			goAbnormal() {
				let item1 = JSON.stringify(this.objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			registerBroa() {
				console.log("获取焦点")
			},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa() {
				console.log("失去焦点")
				this.rssi = ''
			},
			getScanId2(id, newRssi) {
				if (id) {
					if (!this.rssi || newRssi < this.rssi) {
						this.rssi = newRssi
						console.log(id, '监听事件')
						this.stackNo = id
					}
				}
			},
			clickTask(task) {
				this.taskInfo = task
			},
			getFlowList() {
				let param = {
					listType: this.taskIm.listType + '_flowList',
					query02: this.taskIm.imNo
				}
				api.getFlowList(param).then(res => {
					this.flowList = res
				})
			},
			changeOperUser(e) {
				this.materialCode = this.range[e.detail.value].value;
				this.getInfoList()
			},
			changeAct(type, index) {
				console.log(type, "我执行了")
				this.rfidType = type
				this.$store.commit("SET_RFID_TYPE", this.rfidType)
				this.flowIndex = index
			},
			nextBZ: debounce(function() {
				if (!this.stackNo) {
					return
				}
				let that = this
				// 扫描盛具码完成对应任务
				let param = {
					listType: this.taskIm.listType + '_one',
					query01: this.taskIm.omNo,
					query02: this.stackNo
				}
				api.postAction(param).then(res => {
					if (res.data.success) {
						this.stackNo = ''
						tip.success('操作成功')
						setTimeout(function() {
							that.getInfoList();
						}, 1500)
					} else {
						if (res.data.message.indexOf('请先拆托') != -1) {
							tip.error(res.data.message)
							setTimeout(function() {
								uni.navigateTo({
									url: '/pages/taskgroup/my/yikuList'
								})
							}, 1500)
						} else {
							tip.error(res.data.message)
						}
						this.stackNo = ''
					}
				})
			}, 1000),
			getInfoList() {
				// 通过托盘码查询对应的集配任务
				let param = {
					params: {
						listType: this.taskIm.listType + '_infoList',
						// query02: this.taskIm.omNo,
						query03: this.materialCode
					}
				}
				api.getAction(param).then(res => {
					uni.stopPullDownRefresh()
					if (res.data.success) {
						let list = res.data.result.records
						if (list && list.length > 0) {
							this.taskList = list
							this.taskInfo = list[0]
							this.taskAllNum = list.length
						} else {
							this.taskList = []
							this.taskAllNum = list.length
							this.infoYwc1()
						}

					}
				})
			},
			getGroupBy() {
				// 通过托盘码查询对应的集配任务
				let param = {
					params: {
						listType: this.taskIm.listType + '_groupBy',
						query02: this.taskIm.omNo
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						let list = res.data.result.records
						let item2 = {
							text: '清空',
							title: '清空',
							value: ''
						}
						this.range = []
						this.range.push(item2)
						list.forEach(item => {
							let item1 = {
								text: item.query01,
								title: item.query01,
								value: item.query01
							}
							this.range.push(item1)
						})
					}
				})
			},
			infoYwc1() {
				let that = this
				let param = {
					params: {
						listType: this.taskIm.listType + '_infoYwcs',
						query02: this.taskIm.omNo,
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						let arr = res.data.result.records
						if (arr && arr.length > 0) {
							uni.navigateTo({
								url: '/pages/taskgroup/settask/settaskthir?task=' + JSON.stringify(this
									.taskIm)
							})
						} else {
							tip.success("任务已完成！")
							setTimeout(function() {
								uni.navigateBack(1)
								// that.$Router.replaceAll({
								// 	name: 'index'
								// })
							}, 1500)
						}
					}
				})
			},
			nextStep() {
				console.log(this.taskIm)
				console.log(this.taskList)
				uni.navigateTo({
					url: '/pages/taskgroup/settask/settaskthir?task=' + JSON.stringify(this.taskIm)
				})
			}
		}
	}
</script>

<style lang="less" scoped>
	.task-location1 {
		width: 695rpx;
		height: 338rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		line-height: 98rpx;
		justify-content: center;
		text-align: center;
		font-size: 40rpx;
		margin-top: 20rpx;
	}

	.set-detail {
		margin-top: 20rpx;
		font-size: 32rpx;
	}

	.detail-one {
		margin: 30rpx 0;
	}

	.fir-num,
	.sec-num,
	.thir-num,
	.four-num {
		font-size: 40rpx;
	}

	.fir-num {
		color: rgba(40, 138, 247, 100);
	}

	.sec-num {
		color: rgba(247, 113, 40, 100);
	}

	.thir-num {
		color: rgba(2, 210, 70, 100);
	}

	.four-num {
		color: rgba(255, 0, 0, 100);
	}

	.input-RFID1 {
		margin-top: 30rpx;
		display: flex;
		justify-content: space-between;

		input {
			font-size: 28rpx;
			width: 230rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}

		button {
			width: 240rpx;
			// line-height: 32rpx;
			line-height: 74rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			margin-left: 30rpx;
			margin-top: 0rpx;
			font-size: 28rpx;
		}
	}

	.table-details {
		border: 1px solid rgba(187, 187, 187, 100);
		width: 695rpx;
		height: 458rpx;
		// display: flex;
		// flex-direction: column;
		// justify-content: space-around;
		padding-left: 20rpx;
		margin-top: 30rpx;
		overflow: auto;

	}

	.table-box {
		display: flex;
		justify-content: space-between;
		padding-left: 20rpx;
		padding-right: 50rpx;
		font-size: 36rpx;
	}

	.table-info-box {
		position: relative;
		width: 656rpx;
		height: 160rpx;
		line-height: 55rpx;
		text-align: center;
		margin-top: 20rpx;
		border-radius: 20rpx;
		color: #FFFFFF;
		background-color: rgba(40, 138, 247, 100);
	}

	.right-triangle {
		position: absolute;
		top: 0rpx;
		left: 504rpx;
		width: 100rpx;
		height: 100rpx;

		image {
			width: 100%;
			height: 100%;
		}

	}

	.left-triangle {
		position: absolute;
		top: 55rpx;
		left: 0rpx;
		width: 100%;
		height: 90rpx;

	}

	.triangle-num {
		color: #FFFFFF;
		font-weight: bold;
		position: absolute;
		top: 10rpx;
		left: 30rpx;
		font-size: 36rpx;
		height: 25px;
		line-height: 25px;
	}
</style>
