<template>
	<view class="task-wrapper">
		<view class="info-detail">
			翻包单号：<text>{{this.taskIm.omNo}}</text>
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
		<view class="text-input-box">
			<view>
				搜索盛具：
			</view>
			<view>
				<input type="text" placeholder="请扫描" @confirm="getListByStackNo1" @focus="registerBroa1"
					@blur="destroyBroa1" style="text-align: center;" v-model="stackNo1" />
			</view>
		</view>
		<view class="task-location">
			<view class="sp-text1" v-if="taskInfo.query08">
				请到翻包区{{taskInfo.query05}}感应托盘
				物料件号:{{taskInfo.query08}}
			</view>
			<view class="sp-text1" v-else>
				未找到任务
			</view>
			<view class="sp-text2" v-if="taskInfo.query08">
				{{taskInfo.query05}}需求盛具:{{binNeedNum}}
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<!-- <view class="confirm-btn" @click="goScan()">
			去扫描商品码
		</view> -->

		<view class="input-RFID">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/托盘码"
				style="text-align: center; " v-model="stackNo" />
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
				stackNo1: '',
				sBinNo: '',
				binNo: '',
				rssi: '',
				taskInfo: {},
				taskList: [],
				showTaskList: [],
				itemArray: [],
				flag: false,
				binRFID: '',
				status: 0,
				rfidType: 'TP',
				range: [],
				materialCode: '',
				binNeedNum: 0,
				proBathNo: '',
				imBathNo: '',
				proBathNo1: '',
				imBathNo1: '',
				tiems: '',
			}
		},
		watch: {
			stackNo: {
				handler(val) {
					this.nextBZ()
				},
			},
			stackNo1: {
				handler(val) {
					this.getListByStackNo1()
				},
			},
			'taskInfo': {
				handler(val) {
					this.getBinNeedNum()
				},
			}
		},
		onLoad(option) {
			this.taskIm = JSON.parse(option.task)
			console.log(this.taskIm, 'lalala')
			this.taskIm.listType = uni.getStorageSync(TASK_TYPE)
			this.getFlowList()
		},
		onHide() {
			// 页面隐藏销毁监听
			uni.$off('scan')
		},
		onShow() {
			// 注册监听前先销毁监听
			this.$store.commit("SET_RFID_TYPE", this.rfidType)
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId2(data.code)
			})

			if (this.$store.getters.onShowFlag) {
				console.log(this.stackNo1,"传递2")
				this.getGroupBy()
				this.getListByStackNo1()
				this.stackNo = ''
			}
		},
		methods: {
			registerBroa() {
				console.log("获取焦点")
			},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa() {
				console.log("失去焦点")
				this.rssi = ''
			},
			registerBroa1() {
				this.rfidType = 'SJ'
				this.$store.commit("SET_RFID_TYPE", this.rfidType)
				console.log(this.rfidType, "失去焦点")
			},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa1() {
				this.rfidType = 'TP'
				this.$store.commit("SET_RFID_TYPE", this.rfidType)
				console.log(this.rfidType, "失去焦点")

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
			changeOperUser(e) {
				this.materialCode = this.range[e.detail.value].value;
				this.getTaskList()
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
								this.stackNo = id
								console.log(pre, '托盘码')
								break outer
							} else if (preAll[name] == 'SJ') {
								this.stackNo1 = id
								console.log(pre, '盛具码')
								break outer
							} else if (preAll[name] == 'KW') {
								console.log(pre, '库位码')
								break outer
							}
						} else {
							console.log(item, pre, '前缀')
						}
					}
				}
				if (flag) {
					tip.error('编码不正确！')
					console.log(id, '商品码')
				}
			},
			nextBZ: debounce(function() {
				if (!this.stackNo) {
					return
				}
				// 通过托盘码查询对应的翻包任务
				let param = {
					params: {
						listType: this.taskIm.listType + '_list',
						query02: this.taskIm.omNo,
						query04: this.materialCode,
						query03: this.stackNo
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						this.taskList = res.data.result.records
						if (!this.taskList || this.taskList.length == 0) {
							this.stackNo = ''
							tip.error('未找到任务')
						} else {
							if(this.proBathNo1 && this.imBathNo1){
								if((this.taskList[0].query10 == this.proBathNo1) && (this.taskList[0].query11 == this.imBathNo1)){
									this.proBathNo1 = ''
									this.imBathNo1 = ''
									this.materialCode = ''
									uni.navigateTo({
										url: '/pages/taskgroup/turnpacktask/turnpacksix?task=' + JSON
											.stringify(this.taskIm) + '&stackNo=' + this.stackNo
									})
								}else{
									this.stackNo = ''
									tip.error('此盛具批次与任务批次不同！')
								}
							}else{
								this.materialCode = ''
								uni.navigateTo({
									url: '/pages/taskgroup/turnpacktask/turnpacksix?task=' + JSON
										.stringify(this.taskIm) + '&stackNo=' + this.stackNo
								})
							}
						}
					}
				})
			}, 1000),
			getListByStackNo1: debounce(function() {
				let that = this
				let param = {
					params: {
						listType: this.taskIm.listType + '_getBathNo',
						query02: this.stackNo1,
					}
				}
				if (!param.params.query02) {
					param.params.query02 = '-111'
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						this.taskList = res.data.result.records
						if (this.taskList && this.taskList.length > 0) {
							this.proBathNo = this.taskList[0].query01
							this.imBathNo = this.taskList[0].query02
							this.proBathNo1 = this.taskList[0].query01
							this.imBathNo1 = this.taskList[0].query02
							this.materialCode = this.taskList[0].query03
						}
					}
					that.getTaskList(1)
				})
			}, 1000),
			getTaskList(e) {
				let that = this
				let param = {
					params: {
						listType: this.taskIm.listType + '_list',
						query02: this.taskIm.omNo,
						query04: this.materialCode,
						query05: this.stackNo1,
					}
				}
				param.params.query06 = this.proBathNo
				param.params.query07 = this.imBathNo
				this.proBathNo = ''
				this.imBathNo = ''
				api.getAction(param).then(res => {
					if (res.data.success) {
						this.taskList = res.data.result.records
						if (!this.taskList || this.taskList.length == 0) {
							tip.success('未找到任务')
							this.taskInfo = {}
							if (e != 1) {
								setTimeout(function() {
									that.$Router.replaceAll({
										name: 'index'
									})
								}, 1500)
							}
						} else {
							this.$nextTick(() => { // 确保在DOM更新后在执行此方法
								if (this.tiems) {
									this.taskInfo = this.taskList.filter((item) => item.query11 === this.tiems)[0]
									return
								}
								this.taskInfo = this.taskList[0]
							})

						}
					}
				})
			},
			getBinNeedNum(e) {
				let that = this
				let param = {
					params: {
						listType: this.taskIm.listType + '_binNeedNum',
						query02: this.taskIm.omNo,
						query03: this.taskInfo.query08,
						query04: this.taskInfo.query05
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						this.taskList = res.data.result.records
						if (!this.taskList || this.taskList.length == 0) {
							this.binNeedNum = 0
						} else {
							this.binNeedNum = this.taskList[0].query01
						}
					}
				})
			},
			showMessage(msg) {
				tip.error(msg)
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
			goScan() {
				uni.navigateTo({
					url: '/pages/taskgroup/turnpacktask/turnpacksix'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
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

	.sp-text1 {
		margin-top: 50rpx;
		font-size: 50rpx;
	}

	.sp-text2 {
		margin-top: 20rpx;
		font-size: 50rpx;
	}
</style>