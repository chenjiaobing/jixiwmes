<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				<!-- 集配单号：<text>{{taskIm.omNo}}</text> -->
			</view>
			<view class="info-detail">
				存储区：<text>集配区</text>
			</view>
		</view>
		<view class="table-details">
			<view v-for="(item,index) in taskList" class="table-box">
				<view class="table-info-box">
					<view>
						{{item.query05}}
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
		<view class="input-RFID">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/载具码"
				style="text-align: center; " v-model="stackNo" :focus="stackNoFocus" />
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/仓位码"
				style="text-align: center; " v-model="binNo" :focus="binNoFocus" />
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<view class="set-detail">
			<view class="detail-one">
				本次需配送<text class="fir-num">{{taskAllNum}}</text>架载具
			</view>
		</view>


		<unipoPup ref="popup1" type="center">
			<view class="recheck-box">
				<view class="input-num">
					<view class="recheck-num">
						{{taskInfo.query09}}:{{taskInfo.query08}}
					</view>
				</view>
				<view class="input-num">
					<view class="recheck-num">
						请输入复核数量
					</view>
					<input type="number" pattern="\d*" v-model="reviewNum1" style="padding-left: 10rpx;" />
				</view>
				<button @tap="reviewNum" class="recheck-btn">
					确定
				</button>
			</view>
		</unipoPup>
		<unipoPup ref="popup" type="center">
			<view class="check-tip-box">
				<view class="image-container">
					<image src="../../../static/popimages/warning.png"></image>
				</view>
				<view class="check-text">
					集配存储区域错误！是否覆盖？
				</view>
				<view class="btn-container">
					<button type="default" class="no" @click="goCollect(0)">否</button>
					<button type="default" class="yes" @click="goCollect(1)">是</button>
				</view>
			</view>
		</unipoPup>
		<scan></scan>
		<Ywatermark></Ywatermark>
	</view>
</template>

<script>
	import unipoPup from '@/components/uni-popup/uni-popup.vue'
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
			scan,
			unipoPup
		},
		data() {
			return {
				turnFir: [],
				scanProcess: [],
				taskIm: {},
				flowList: [],
				binNo: '',
				rssi: '',
				type1: '0',
				stackNo1: '',
				stackNo: '',
				taskInfo: {},
				taskList: [],
				showTaskList: [],
				itemArray: [],
				flag: false,
				binRFID: '',
				taskAllNum: 0,
				reviewNum1: 0,
				isComfirm: 0,
				objectNo: {},
				printStr: '',
				isPrint: '0',
				rfidType: 'SJ,TP',
				flowIndex: '0',
				stackNoFocus: false,
				binNoFocus: false
			}
		},
		watch: {
			stackNo: {
				handler(val) {
					this.stackNoChange1(val)
				},
			},
			binNo: {
				handler(val) {
					this.checkBinNo()
				},
			}
		},
		onLoad(option) {
			this.changeAct(this.rfidType, '0')
			this.taskIm = JSON.parse(option.task)
			this.stackNoFocus = true
			this.listType = uni.getStorageSync(TASK_TYPE)
			this.getFlowList()
			this.infoYwc1()
		},
		onHide() {
			// 页面隐藏销毁监听
			uni.$off('scan')
			// this.changeAct('','0')
		},
		onPullDownRefresh() {
			this.infoYwc1()
		},
		onShow() {
			this.changeAct(this.rfidType, '0')
			// 注册监听前先销毁监听
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId2(data.code)
			})
			// this.infoYwc1()
		},
		onNavigationBarButtonTap() {
			this.objectNo.linkNo = this.taskInfo.query01
			this.objectNo.linkType = this.taskInfo.query02
			this.objectNo.lineItemNo = this.taskInfo.query15
			this.objectNo.taskType = this.taskInfo.query16
			console.log(this.objectNo, "我被点击了")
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
			registerBroa1() {
				console.log("获取焦点")
			},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa1() {
				console.log("失去焦点")
				this.rssi = ''
			},
			pickRfid(id) {
				let preAll = this.$store.getters.rfidPre
				let flag = true
				outer: for (let name in preAll) {
					let arr = name.split(',')
					for (let i = 0; i < arr.length; i++) {
						let item = arr[i]
						let pre = id.substring(0, item.length)
						if (item.indexOf(pre) != -1) {
							flag = false
							console.log(pre, 'pre')
							if (preAll[name] == 'TP') {
								console.log(item, '托盘码')
								this.stackNo = id
								break outer
							} else if (preAll[name] == 'SJ') {
								this.stackNo = id
								break outer
							} else if (preAll[name] == 'KW') {
								this.binNo = id
								break outer
							}
						} else {
							console.log(name, item, '前缀')
						}
					}
				}
				if (flag) {
					console.log(id, '商品码')
				}
			},
			getScanId2(id, newRssi) {
				if (id) {
					if (!this.rssi || newRssi < this.rssi) {
						this.rssi = newRssi
						console.log(id, '监听事件')
						this.pickRfid(id)
					}
				}
			},
			changeAct(type, index) {
				console.log(type, "我执行了")
				this.rfidType = type
				this.$store.commit("SET_RFID_TYPE", this.rfidType)
				this.flowIndex = index
			},
			stackNoChange1: debounce(function(id) {
				if (!this.stackNo) return
				this.getInfo()
			}, 1000),
			getFlowList() {
				let param = {
					listType: this.taskIm.listType + '_flowList',
					query02: this.taskIm.imNo
				}
				api.getFlowList(param).then(res => {
					this.flowList = res
				})
			},
			getInfo() {
				// 通过托盘码查询对应的集配任务
				const _linkNo = this.taskList.filter(item => item.stackNo === this.stackNo)
				if (_linkNo.length < 1) {
					tip.success("该载具码没有做领料动作！", 2000)
					this.stackNo = ''
					this.stackNo1 = ''
					return
				}
				let param = {
					params: {
						stackNo: this.stackNo,
						linkNo: _linkNo[0].query01,
						taskType: 'jipei',
					}
				}
				api.getTaskByStackNo(param).then(res => {
					if (res.data.success) {
						this.stackNo1 = res.data.result
						tip.success('操作成功')
						this.infoYwc1()
						this.binNoFocus = true
						this.stackNoFocus = false
					} else {
						this.stackNo = ''
						this.stackNo1 = ''
						tip.error(res.data.message)
					}
				})
			},
			infoYwc1() {
				let that = this
				let param = {
					params: {
						listType: this.taskIm.listType + '_infoYwcs',
						// query02: this.taskIm.omNo,
					}
				}
				if (this.stackNo1) {
					param.params.query04 = this.stackNo1
				}
				api.getAction(param).then(res => {
					uni.stopPullDownRefresh()
					if (res.data.success) {
						let arr = res.data.result.records
						if (arr && arr.length > 0) {
							this.taskList = arr
							this.taskInfo = arr[0]
							if (!this.stackNo) {
								this.taskAllNum = arr.length
								this.changeAct("SJ,TP", '0')
							} else {
								this.changeAct("KW", '0')
							}
							this.flag = true
						} else {
							tip.success("任务已完成！")
							setTimeout(function() {
								// uni.navigateBack(1)
								that.$Router.replaceAll({
									name: 'index'
								})
							}, 1500)
						}
					}
				})
			},
			infoYwc2() {
				let param = {
					params: {
						listType: this.taskIm.listType + '_goodsInfo',
						query02: this.taskInfo.query08
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						let arr = res.data.result.records
						this.isComfirm = arr[0].query01
						console.log(this.isComfirm, '确认')
						if (this.isComfirm == 1) {
							this.$refs.popup1.open()
						} else {
							this.fulfilTask()
						}
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			},
			// infoYwc() {
			// 	let param = {
			// 		params: {
			// 			listType: this.taskIm.listType + '_infoYwcs',
			// 			query02: this.taskIm.omNo,
			// 		}
			// 	}
			// 	api.getAction(param).then(res => {
			// 		if (res.data.success) {
			// 			let arr = res.data.result.records
			// 			if (arr && arr.length > 0) {
			// 				tip.error("未找到对应任务")
			// 			} else {
			// 				tip.alert('当前任务已完成', 'error')
			// 			}
			// 		} else {
			// 			tip.alert('操作失败', 'error')
			// 		}
			// 	})
			// },
			goSecDe() {
				uni.navigateTo({
					url: '/pages/taskgroup/settask/settaskfour'
				})
			},
			reviewNum() {
				if (!this.reviewNum1) {
					tip.error('请输入复核数量')
					return
				}

				this.$refs.popup1.close()
				this.fulfilTask()

			},
			checkNum() {
				this.infoYwc2()
				// 判断是否需要复核数量
			},
			goCollect(type) {
				if (type == 0) {
					this.$refs.popup.close()
				} else {
					this.type1 = '1'
					this.$refs.popup.close()
					this.checkNum()
				}
			},
			checkBinNo: debounce(function() {
				if (!this.binNo) {
					return
				}
				if (!this.stackNo) {
					this.binNo = ''
					tip.error("先扫盛具")
					return
				}

				let param = {
					params: {
						binNo: this.binNo,
						taskNo: this.taskInfo.query03
					}
				}
				api.checkByTarbinNo(param).then(res => {
					if (res.data.success) {
						let binNo1 = res.data.result
						if (binNo1) {
							this.checkNum()
						} else {
							this.openError()
						}
						this.stackNoFocus = true
					} else {
						this.binNo = ''
						tip.error(res.data.message)
					}
				})
			}, 1000),
			openError() {
				// if (this.flag) {
				// 	tip.error('请先停止组托')
				// 	return
				// }
				this.$refs.popup.open();
			},
			fulfilTask() {
				// 扫描仓位码完成对应任务
				let param = {
					listType: this.taskIm.listType + '_fulfil',
					query02: this.taskIm.omNo,
					query03: this.binNo,
					query04: this.reviewNum1 ? this.reviewNum1 : 0,
					query05: this.type1,
					query06: this.stackNo,
					query07: this.taskInfo.query03
				}
				api.postAction(param).then(res => {
					if (res.data.success) {
						tip.success('操作成功')
						this.changeAct("SJ,TP", '0')
						this.flag = false
						this.stackNo = ''
						this.stackNo1 = ''
						this.binNo = ''
						this.reviewNum1 = 0
						if (res.data.result.isPrint == '1') {
							res.data.result.returnPage = ''
							this.printStr = JSON.stringify(res.data.result)
							this.isPrint = res.data.result.isPrint
							uni.navigateTo({
								url: '/pages/print/myprint1?printStr=' + this.printStr
							})
						} else {
							this.infoYwc1()
						}
						// uni.navigateBack(1)
					} else {
						tip.error(res.data.message)
					}
				})
			}
		}
	}
</script>

<style lang="less" scoped>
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

	.input-RFID {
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
			height: 74rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			margin-left: 30rpx;
			margin-top: 0rpx;
			font-size: 28rpx;
		}
	}

	.recheck-box {
		width: 574rpx;
		// height: 372rpx;
		background-color: #FFFFFF;
		padding-top: 20rpx;
		font-size: 40rpx;
		padding-bottom: 20rpx;
	}

	.input-num {
		padding-top: 30rpx;
		margin-bottom: 50rpx;
		display: flex;
		justify-content: space-around;

		input {
			width: 200rpx;
			height: 104rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}

	}

	.recheck-num {
		margin-top: 20rpx;
	}

	.recheck-btn {
		background-color: rgba(40, 138, 247, 100);
		width: 498rpx;
		line-height: 116rpx;
		color: rgba(255, 255, 255, 100);
		text-align: center;
		border-radius: 32px;
	}

	.check-tip-box {
		width: 574rpx;
		height: 448rpx;
		background-color: #FFFFFF;
		padding-top: 20rpx;
	}

	.image-container {
		width: 198rpx;
		height: 198rpx;
		margin-left: 180rpx;
		margin-bottom: 30rpx;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.btn-container {
		display: flex;

		button {
			width: 202rpx;
			height: 94rpx;
			color: #fffffc;
			font-size: 40rpx;
		}
	}

	.check-text {
		font-size: 36rpx;
		text-align: center;
		margin-bottom: 40rpx;
	}

	.no {
		background-color: rgba(255, 0, 0, 100);

	}

	.yes {
		background-color: rgba(40, 138, 247, 100);
	}

	.table-details {
		border: 1px solid rgba(187, 187, 187, 100);
		width: 695rpx;
		height: 358rpx;
		// display: flex;
		// flex-direction: column;
		// justify-content: space-around;
		padding-left: 20rpx;
		margin-top: 30rpx;
		overflow: auto;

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

	.table-box {
		display: flex;
		justify-content: space-between;
		padding-left: 20rpx;
		padding-right: 50rpx;
		font-size: 36rpx;
	}
</style>
