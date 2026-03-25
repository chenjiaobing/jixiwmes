<template>
	<view class="task-wrapper">
		<view class="info-detail">
			发料单号：<text>{{taskIm.omNo}}</text>
		</view>
		<view v-if="!flag">
			<view v-if="status == 0 && !isTzzt" class="task-location1">
				<view v-if="this.taskInfo.query13 == '整托拣货'">
					<view class="text-top">请到:{{taskInfo.query04}}扫描托盘码</view>
					<view class="text-top">{{taskInfo.query09}}</view>
				</view>
				<view v-else>
					<view class="text-top">请到空盛具存放区<view class="cangwei">{{taskInfo.query20}}</view>取<view
							class="shengju">{{taskInfo.query19}}</view>
					</view>
				</view>
			</view>
			<view v-else-if="status == 1 && !isTzzt" class="task-location1">
				<view class="text-top" v-if="this.taskInfo.query13 == '整托拣货'">请到仓位:{{taskInfo.query04}}扫描托盘拣货</view>
				<view class="text-top" v-else>请到仓位:{{taskInfo.query04}}扫描托盘拣货</view>
				<view class="text-top">{{taskInfo.query09}}</view>
				<view class="text-top">{{taskInfo.query08}}</view>
				<!-- <view class="text-top">组托完毕后配送到:{{taskInfo.query05}}</view> -->
			</view>
			<view v-else class="task-location1">
				<view class="text-top">请配送到:{{taskInfo.query05}}</view>
				<view class="goods-num">
					{{taskInfo.query09}}：<text>{{taskInfo.query06}}</text>{{taskInfo.query07}}
				</view>
				<view class="goods-num">
					计划类型：<text>{{taskInfo.query22}}</text>
				</view>
			</view>
		</view>
		<view v-if="flag" class="issue-deta">
			<view class="data-no">
				生产日期：{{taskInfo.query10}}
			</view>
			<view class="goods-num">
				{{taskInfo.query09}}：<text>{{taskInfo.query06}}</text>{{taskInfo.query07}}
			</view>
			<view class="goods-num">
				要求上线时间：<text>{{taskInfo.query18}}</text>
			</view>
			<view class="goods-num">
				需求部门：<text>{{taskInfo.query14}}</text>
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<view v-if="flag" class="footer-btn">
			<button type="default" class="stop" @click="goStopTask(0)">停止组托</button>
			<button type="default" class="continue" @click="goStopTask(1)">继续组托</button>
		</view>
		<view class="input-RFID">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描托盘码" :focus="focusStackNo"
				:disabled="disabledStackNo" style="text-align: center; " v-model="stackNo"
				:class="disabledStackNo ? 'disabledColor' : ''" />
			<input type="text" @focus="registerBroa1" @blur="destroyBroa1" placeholder="扫描托盘码" :focus="focusSBinNo"
				:disabled="disabledSBinNo" style="text-align: center;margin-left: 30rpx; " v-model="sBinNo"
				:class="disabledSBinNo ? 'disabledColor' : ''" />
			<input :focus="isFocus" type="text" v-if="taskInfo.query13 != '整托拣货'" placeholder="源仓位"
				style="text-align: center;margin-left: 30rpx; " v-model="sBinNo1" @blur="destroyBroa3" />
			<input :focus="focusBinNo" type="text" @focus="registerBroa2" @blur="destroyBroa2" placeholder="翻包仓位"
				style="text-align: center;margin-left: 30rpx; " v-model="binNo" />
		</view>
		<scan :rfidType="rfidType"></scan>


		<unipoPup ref="popup" type="center">
			<view class="check-tip-box">
				<view class="image-container">
					<image src="../../../static/popimages/warning.png"></image>
				</view>
				<view class="check-text">
					配送区域错误！是否覆盖？
				</view>
				<view class="btn-container">
					<button type="default" class="no" @click="goCollect(0)">否</button>
					<button type="default" class="yes" @click="goCollect(1)">是</button>
				</view>
			</view>
		</unipoPup>

		<unipoPup ref="popup1" type="center" :mask-click="false">
			<view @click="hqjd">
				<view class="check-tip-box1">
					<view class="image-container1">
						<image src="../../../static/popimages/warning.png"></image>
					</view>
					<view class="check-text1">
						该储位有剩余库存，请立即归回原位{{taskInfo.query04}}
					</view>
				</view>
				<view class="bottom-text1">
					归位后才可以继续组托或停止组托
					（归位后自动跳回上一页）
				</view>
			</view>>
		</unipoPup>
		<Ywatermark></Ywatermark>
	</view>
</template>

<script>
	import unipoPup from '../../../components/uni-popup/uni-popup.vue'
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import {
		RFID_TYPE
	} from "@/common/util/constants"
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
				scanProcess: [],
				taskIm: {},
				flowList: [],
				stackNo: '', // 新托盘
				sBinNo: '', // 源托盘
				binNo: '', // 目标仓位
				rssi: '',
				taskInfo: {},
				itemArray: [],
				flag: false,
				isFocus: false,
				binRFID: '',
				status: 0,
				objectNo: {},
				statusGuiwei: 0,
				ztType: 0,
				sBinNo1: '', // 源仓位
				statusZt: false,
				ywcFlag: true,
				printStr: '',
				isPrint: '0',
				rfidType: 'TP',
				flowIndex: '0',
				isTzzt: false,
				isYc: false,
				focusStackNo: false,
				disabledStackNo: false,
				focusSBinNo: false,
				disabledSBinNo: false,
				focusBinNo: false,
			}
		},
		watch: {
			stackNo: { // 新托盘
				handler(val) {
					this.checkByStackNo()
				},
			},
			binNo: { // 目标仓位
				handler(val) {
					this.checkBinNo()
				},
			},
			sBinNo: { // 源托盘
				handler(val) {
					this.checkSBinNo()
				},
			},
			sBinNo1: { // 源仓位
				handler(val) {
					if (val) {
						this.checkSBinNo1()
					}
				},
			}
		},
		onLoad(option) {
			this.taskIm = JSON.parse(option.task)
			// console.log(this.taskIm,'lalala')
			this.taskIm.listType = uni.getStorageSync(TASK_TYPE)
			this.getFlowList()
			// this.getTaskInfo()
			this.status = 0
			this.stackNo = ''
			this.getFlowList()
			this.infoYwc1()
		},
		onHide() {
			// 页面隐藏销毁监听
			uni.$off('scan')
			this.$store.commit("SET_RFID_TYPE", '')
		},
		onShow() {
			// 注册监听前先销毁监听
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId2(data.code)
			})
			if (this.isYc) {
				this.isYc = false
				this.infoYwc1()
			}
			// this.getTaskInfo()
			// this.infoYwc1()
			this.$store.commit("SET_RFID_TYPE", this.rfidType)
		},
		onPullDownRefresh() {
			if (!this.isTzzt) {
				this.getTaskInfo()
			}
			this.infoYwc1()
		},
		onNavigationBarButtonTap() {
			this.objectNo.linkNo = this.taskInfo.query01
			this.objectNo.linkType = this.taskInfo.query02
			this.objectNo.lineItemNo = this.taskInfo.query15
			this.objectNo.taskType = this.taskInfo.query16

			this.isYc = true
			console.log(this.objectNo, "我被点击了")
			this.goAbnormal()
		},
		methods: {
			// newDateString(DateString) {
			// 	const originalDate = new Date('2024-06-03 10:30:18.0000000');
			// 	return originalDate.getFullYear() + "-" +
			// 		((originalDate.getMonth() + 1) < 10 ? '0' : '') + (originalDate.getMonth() + 1) + "-" +
			// 		(originalDate.getDate() < 10 ? '0' : '') + originalDate.getDate() + " " +
			// 		(originalDate.getHours() < 10 ? '0' : '') + originalDate.getHours() + ":" +
			// 		(originalDate.getMinutes() < 10 ? '0' : '') + originalDate.getMinutes();
			// },
			goAbnormal() {
				let item1 = JSON.stringify(this.objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			// 输入框获取焦点时注册监听广播事件
			registerBroa() {
				uni.$off('scan')
				console.log("获取焦点")
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId(data.code)
				})
			},
			registerBroa1() {
				uni.$off('scan')
				console.log("获取焦点")
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId1(data.code)
				})
			},
			registerBroa2() {
				uni.$off('scan')
				console.log("获取焦点")
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId3(data.code)
				})
			},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa() {
				this.focusStackNo = false
				console.log("失去焦点")
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId2(data.code)
				})
				this.rssi = ''
			},
			destroyBroa1() {
				this.focusSBinNo = false
				console.log("失去焦点")
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId2(data.code)
				})
				this.rssi = ''
			},
			destroyBroa2() {
				this.focusBinNo = false
				console.log("失去焦点")
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId2(data.code)
				})
				this.rssi = ''
			},
			destroyBroa3() {
				this.isFocus = false
			},
			hqjd() {
				this.isFocus = true
			},
			getScanId1(id, newRssi) {
				if (id) {
					if (!this.stackNo) {
						tip.alert('请先扫描托盘码！', 'error')
						return
					}

					console.log(id, '监听事件')
					this.sBinNo = id
					// if (!this.rssi || newRssi < this.rssi) {
					// 	this.rssi = newRssi
					// }
				}
			},
			getScanId3(id, newRssi) {
				if (id) {
					if (!this.stackNo) {
						tip.alert('请先扫描托盘码！', 'error')
						return
					}

					if (!this.rssi || newRssi < this.rssi) {
						this.rssi = newRssi
						console.log(id, '监听事件')
						this.binNo = id
					}
				}
			},
			getScanId(id, newRssi) {
				if (id) {
					if (!this.rssi || newRssi < this.rssi) {
						this.rssi = newRssi
						console.log(id, '监听事件')
						this.stackNo = id
					}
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
			checkSBinNo: debounce(function(index) {
				if (!this.sBinNo) {
					return
				}
				if (!this.stackNo) {
					tip.alert('请先绑定托盘码！', 'error')
					this.sBinNo = ''
					return
				}

				this.$http.get('/base/pdaGapi/checkByStackNoAndTask', {
					params: {
						taskNo: this.taskInfo.query03,
						stackNo: this.sBinNo
					}
				}).then(res => {
					if (res.data.success) {
						if (res.data.result) {
							this.disabledStackNo = true
							this.disabledSBinNo = true
							this.flag = true
							this.changeAct('KW', '2')
							this.$http.get('/base/pdaGapi/updateReqTime', {
								params: {
									taskNo: this.taskInfo.query03
								}
							}).then(res => {

							})
						} else {
							tip.alert('源托盘错误！', 'error')
							this.sBinNo = ''
							if (this.ywcFlag && this.taskInfo.query13 == '整托拣货') {
								this.stackNo = ''
								this.infoYwc1()
							}
						}
					} else {
						this.sBinNo = ''
						if (this.ywcFlag && this.taskInfo.query13 == '整托拣货') {
							this.stackNo = ''
							this.infoYwc1()
						}
						tip.error(res.data.message)
					}
				})

			}, 1000),
			checkSBinNo1: debounce(function(index) {
				if (!this.sBinNo1) {
					return
				}
				if (!this.statusZt) {

					tip.error('请先停止组托！')
					this.sBinNo1 = ''
					return
				}
				if (!this.stackNo || !this.sBinNo) {
					tip.alert('请先绑定托盘码！', 'error')
					this.sBinNo1 = ''
					return
				}

				this.isFocus = false
				let param = {
					params: {
						binNo: this.sBinNo1
					}
				}
				api.checkByBinNo(param).then(res => {
					if (res.data.success) {
						let binNo1 = res.data.result
						if (binNo1 != this.taskInfo.query04 && binNo1 != this.taskInfo.query11) {
							tip.alert('源仓位错误！', 'error')
							this.sBinNo1 = ''
							this.isFocus = true
						} else {
							this.isFocus = false
							this.statusZt = false
							this.statusGuiwei = 0
							this.closePopup1()
							this.sBinNo1 = ''
						}

					} else {
						this.sBinNo1 = ''
						this.isFocus = true
						tip.error(res.data.message)
					}
				})
			}, 1000),
			checkIsKyzt() {
				this.$http.get('/base/pdaGapi/checkIsKyzt', {
					params: {
						taskNo: this.taskInfo.query03,
						stackNo: this.stackNo
					}
				}).then(res => {
					if (res.data.success) {
						this.status = 1
						this.changeAct('TP', '1')
					} else {
						// tip.error(res.data.message)
						this.infoYwc()
					}
				})
			},
			checkBinNo: debounce(function() {
				if (!this.binNo || this.flag) {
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
							this.fulfilTask()
						} else {
							this.openError()
							this.isTzzt = true
						}
					} else {
						this.binNo = ''
						this.isTzzt = true
						tip.error(res.data.message)
					}
				})
			}, 1000),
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
								if (this.stackNo && this.status == 1) {
									// 源托盘
									this.sBinNo = id
								} else {
									this.stackNo = id
								}
								console.log(item, '托盘码')
								break outer
							} else if (preAll[name] == 'SJ') {
								break outer
							} else if (preAll[name] == 'KW') {
								if (this.status == 1) {
									this.sBinNo1 = id
								} else if (this.status == 2) {
									this.binNo = id
								}
								break outer
							}
						} else {
							console.log(name, item, '前缀')
						}
					}
				}
				if (flag) {
					tip.error('编码错误！');
					console.log(id, '商品码')
				}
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
			checkByStackNo: debounce(function() {
				if (!this.stackNo) {
					return
				}
				if (this.ywcFlag && this.taskInfo.query13 == '整托拣货') {
					this.sBinNo = this.stackNo
				} else {
					let param = {
						params: {
							stackNo: this.stackNo
						}
					}
					api.checkByStackNoOrSave(param).then(res => {
						if (res.data.success) {
							this.disabledStackNo = true
							this.cheangeFocur(1)
							if (!this.isTzzt) {
								this.getTaskInfo()
							}
						} else {
							this.stackNo = ''
							tip.error(res.data.message)
						}
					})
				}
			}, 1000),
			cheangeFocur(type) {
				if (type == 1) {
					this.$nextTick(() => {
						this.focusSBinNo = true
					})
				} else if (type == 2) {
					this.$nextTick(() => {
						this.focusStackNo = true
					})
				} else if (type == 3) {
					this.$nextTick(() => {
						this.focusBinNo = true
					})
				}
			},
			changeAct(type, index) {
				this.rfidType = type
				this.$store.commit("SET_RFID_TYPE", this.rfidType)
				this.flowIndex = index
			},
			getTaskInfo() {
				// if (!this.stackNo) {
				// 	tip.alert('托盘码不能为空', 'error')
				// 	return
				// }
				let param = {
					params: {
						listType: this.taskIm.listType + '_infoList',
						query02: this.taskIm.omNo,
						query03: this.taskIm.orderType
					}
				}
				api.getAction(param).then(res => {
					uni.stopPullDownRefresh()
					if (res.data.success) {
						let arr = res.data.result.records
						if (arr && arr.length > 0) {
							this.taskInfo = arr[0]
							console.log(this.taskInfo, '我是拿到的对象')
							this.flag = false
							if (this.stackNo) {
								this.checkIsKyzt()
							}
						} else {
							this.sBinNo = ''
							this.infoYwc()
						}
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			},
			infoYwc() {
				let that = this
				let param = {
					params: {
						listType: this.taskIm.listType + '_infoYwcs',
						query02: this.taskIm.omNo,
						query03: this.taskIm.orderType
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						let arr = res.data.result.records
						if (arr && arr.length > 0) {
							this.status = 2
							this.changeAct('KW', '0')
							this.taskInfo = arr[0]
							this.stackNo = this.taskInfo.query17
						} else {
							console.log('123qq')
							this.sBinNo = ''
							tip.alert('未找到或对应任务已完成', 'error')
							setTimeout(function() {
								uni.navigateBack(1)
							}, 1500)
						}
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			},
			infoYwc1() {
				let that = this
				let param = {
					params: {
						listType: this.taskIm.listType + '_infoYwcs',
						query02: this.taskIm.omNo,
						query03: this.taskIm.orderType
					}
				}
				this.isTzzt = false
				api.getAction(param).then(res => {
					uni.stopPullDownRefresh()
					if (res.data.success) {
						let arr = res.data.result.records
						if (arr && arr.length > 0) {
							this.isTzzt = true
							this.ywcFlag = false
							this.stackNo = arr[0].query17
							this.taskInfo = arr[0]
						} else {
							this.getTaskInfo()
						}
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			},
			goConTask(type) {
				if (!this.stackNo) {
					this.sBinNo = ''
					tip.error('请先扫描托盘码')
				}
				let param = {
					listType: this.taskIm.listType + '_one',
					query02: this.taskIm.omNo,
					query03: this.taskIm.orderType,
					query04: this.taskInfo.query03,
					query05: this.stackNo
				}
				api.postAction(param).then(res => {
					if (res.data.success) {
						this.flag = false
						if (type == 1) {
							this.disabledSBinNo = false
							this.cheangeFocur(1)
							this.sBinNo = ''
							this.status = 1
							this.isTzzt = false
							this.changeAct('TP', '0')
							this.getTaskInfo()
						} else {
							this.cheangeFocur(3)
							this.isTzzt = true
							this.ywcFlag = true
							this.status = 2
							this.changeAct('KW', '0')
						}
						if (res.data.result.isPrint == '1') {
							res.data.result.returnPage = ''
							this.printStr = JSON.stringify(res.data.result)
							this.isPrint = res.data.result.isPrint
							setTimeout(() => {
								uni.navigateTo({
									url: '/pages/print/myprint1?printStr=' + this.printStr
								})
							}, 500)
						} else {
							tip.success('操作成功')
						}
					} else {
						if (res.data.message.indexOf('不能组托') != -1) {
							// tip.error(res.data.message)
							// this.isTzzt = true
							// this.status = 2
							// this.flag = false
							// this.changeAct('KW','0')
							tip.error(res.data.message)
							this.infoYwc1()
						} else {
							tip.error(res.data.message)
						}
					}
				})
			},
			openError() {
				// if (this.flag) {
				// 	tip.error('请先停止组托')
				// 	return
				// }
				this.$refs.popup.open();
			},
			goStopTask(type) {
				if (!this.stackNo) {
					tip.error('请扫描托盘码')
					return
				}
				this.statusZt = true
				this.isTzzt = false
				let that = this;
				this.ztType = type
				if (this.taskInfo.query13 != '整托拣货') {
					this.$refs.popup1.open()
					this.isFocus = true
					this.statusGuiwei = 1
					this.changeAct('KW', '0')
				} else {
					that.goConTask(type)
				}
			},
			closePopup1() {
				this.$refs.popup1.close()
				this.goConTask(this.ztType)
			},
			fulfilTask(type = 0) {
				if (!this.stackNo) {
					this.binNo = ''
					tip.error('请先扫描托盘码')
					return
				}
				if (this.flag) {
					tip.error('请先停止组托')
					return
				}
				let param = {
					listType: this.taskIm.listType + '_fulfil',
					query02: this.taskIm.omNo,
					query03: this.taskIm.orderType,
					query04: this.stackNo,
					query05: type,
					query06: this.binNo
				}
				api.postAction(param).then(res => {
					if (res.data.success) {
						this.disabledStackNo = false
						this.disabledSBinNo = false
						this.cheangeFocur(2)
						this.isTzzt = false
						this.ywcFlag = true
						if (res.data.result.isPrint == '1') {
							res.data.result.returnPage = ''
							this.printStr = JSON.stringify(res.data.result)
							this.isPrint = res.data.result.isPrint
							uni.navigateTo({
								url: '/pages/print/myprint1?printStr=' + this.printStr
							})
						} else {
							tip.success('操作成功')
							this.getTaskInfo()
						}
						this.refresh()
					} else {
						tip.error(res.data.message)
					}
				})
			},
			refresh() {
				this.stackNo = ''
				this.sBinNo = ''
				this.binNo = ''
				this.sBinNo1 = ''
				this.flag = false
				this.status = 0
				this.statusGuiwei = 0
				this.ztType = 0
				this.changeAct('TP', '0')
			},
			goCollect(type) {
				if (type == 0) {
					this.$refs.popup.close()
				} else {
					this.$refs.popup.close()
					this.fulfilTask(type)
				}
			}
		}
	}
</script>

<style lang="less" scoped>
	.task-location1 {
		width: 695rpx;
		height: 500rpx;
		border: 5px solid rgba(187, 187, 187, 100);
		line-height: 100rpx;
		justify-content: center;
		text-align: center;
		font-size: 40rpx;
		margin-top: 20rpx;
	}

	.input-RFID {
		margin-top: 30rpx;
		display: flex;

		input {
			font-size: 28rpx;
			width: 230rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}

		button {
			width: 240rpx;
			line-height: 74rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			margin-left: 30rpx;
		}
	}

	.issue-deta {
		margin-top: 30rpx;
		width: 695rpx;
		height: 408rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		display: flex;
		flex-direction: column;
		justify-content: space-around;
		font-size: 40rpx;

		view {
			padding-left: 20rpx;
		}

	}

	.footer-btn {
		margin-top: 30rpx;
		display: flex;
		align-items: center;

		button {
			width: 322rpx;
			line-height: 102rpx;
			color: rgba(255, 255, 255, 100);
			border-radius: 20rpx;
		}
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
			color: #FFFFFF;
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

	.stop {
		background-color: rgba(247, 0, 0, 100);
	}

	.continue {
		background-color: rgba(40, 138, 247, 100);
	}


	.check-tip-box1 {
		margin-top: 80rpx;
		margin-left: 40rpx;
		width: 574rpx;
		height: 448rpx;
		background-color: #FFFFFF;
		padding-top: 20rpx;
	}

	.image-container1 {
		width: 198rpx;
		height: 198rpx;
		margin-left: 180rpx;
		margin-bottom: 50rpx;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.check-text1 {
		font-size: 36rpx;
		text-align: center;
		margin-bottom: 30rpx;
	}

	.disabledColor {
		background-color: #efefef
	}

	.bottom-text1 {
		margin-top: 50rpx;
		margin-left: 40rpx;
		width: 600rpx;
		height: 126rpx;
		font-size: 40rpx;
		color: rgba(255, 255, 255, 100);
	}

	.cangwei {
		color: red;
	}

	.shengju {
		color: slateblue;
	}
</style>