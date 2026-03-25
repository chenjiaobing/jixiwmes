<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view v-for="(item,index) in itemArray" :key="index" class="info-detail">
				{{item.title}}：<text>{{item.leab}}</text>
			</view>
		</view>
		<view v-if="status" class="task-location1">
			<view>请到:{{this.taskIm.source}}号口取货</view>
		</view>
		<view v-else class="task-location1">
			<view>{{this.titles}}到:仓位{{this.taskInfo.query04}}</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>

		<view class="input-RFID">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" :focus="stackNoFocus" placeholder="扫描/输入托盘码"
				style="text-align: center; " v-model="stackNo" />
			<input type="text" @focus="registerBroa1" @blur="destroyBroa1" :focus="binNoFocus" placeholder="扫描/输入仓位码"
				style="text-align: center;margin-left: 30rpx; " v-model="binNo" />
		</view>

		<unipoPup ref="popup" type="center">
			<view class="check-tip-box">
				<view class="image-container">
					<image src="../../../static/popimages/warning.png"></image>
				</view>
				<view class="check-text">
					{{this.titles}}区域错误！是否覆盖？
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
	import {
		refreshIndex
	} from '@/common/util/tools.js';
	import {
		RFID_TYPE
	} from "@/common/util/constants"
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
				stackNo: '',
				status: true,
				binNo: '',
				rssi: '',
				taskInfo: {},
				itemArray: [],
				objectNo: {},
				printStr: '',
				isPrint: '0',
				rfidType: 'TP,SJ',
				binNoFocus: false,
				stackNoFocus: false,
				flowIndex: '0',
				titles:'' // 判断是否是归位还是上架
			}
		},
		watch: {
			stackNo: {
				handler(val) {
					if (val) {
						this.getTaskInfo()
					}
				},
			},
			binNo: {
				handler(val) {
					this.checkBinNo()
				},
			}
		},
		onLoad(option) {
			// 注册监听前先销毁监听
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId2(data.code)
			})
			this.taskIm = JSON.parse(option.task)
			console.log(this.taskIm, '987456')
			if (this.taskIm.stackNo) {
				this.stackNo = this.taskIm.stackNo
			}
			// console.log(this.taskIm,'lalala')
			this.taskIm.listType = uni.getStorageSync(TASK_TYPE)
			this.getFlowList()
			this.getTaskInfoList()

			let title1 = this.taskIm.listType
			if (this.taskIm.listType == 'peisong') {
				title1 = '归位任务'
				this.titles= '归位'
			} else {
				title1 = '上架任务'
				this.titles = '上架'
			}
			// console.log(title1,'999')
			// 设置顶部导航栏内容
			uni.setNavigationBarTitle({
				title: title1
			})

		},
		onNavigationBarButtonTap() {
			if (!this.stackNo || Object.keys(this.taskInfo).length == 0) {
				this.objectNo.linkNo = this.taskIm.imNo
				this.objectNo.linkType = 'naru'
				this.objectNo.lineItemNo = ''
				this.objectNo.taskType = 'peisong'
			} else {
				this.objectNo.linkNo = this.taskInfo.query01
				this.objectNo.linkType = this.taskInfo.query16
				this.objectNo.lineItemNo = this.taskInfo.query15
				this.objectNo.taskType = this.taskInfo.query14
			}
			console.log(this.objectNoz, "我被点击了")
			this.goAbnormal()
		},
		onHide() {
			// 页面隐藏销毁监听
			uni.$off('scan')
			// this.changeAct('','0')
		},
		onShow() {
			this.changeAct(this.rfidType, '0')
		},
		methods: {
			goAbnormal() {
				let item1 = JSON.stringify(this.objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			// 输入框获取焦点时注册监听广播事件
			registerBroa() {},
			registerBroa1() {},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa() {
				this.stackNoFocus = false
			},
			destroyBroa1() {
				this.binNoFocus = false
			},
			getScanId1(id, newRssi) {
				if (id) {
					if (!this.stackNo) {
						tip.alert('请先扫描托盘码！', 'error')
						return
					}

					if (!this.rssi || newRssi < this.rssi) {
						this.rssi = newRssi
						console.log(id, '监听事件')
						this.binNo = id
						this.completeTask()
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
								this.stackNo = id
								console.log(pre, '盛具码')
								break outer
							} else if (preAll[name] == 'KW') {
								console.log(pre, '库位码')
								this.binNo = id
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
			getTaskInfoList() {
				let param = {
					params: {
						listType: this.taskIm.listType + '_infoList',
						query02: this.taskIm.imNo
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						let arr = res.data.result.records
						if (arr && arr.length > 0) {
							this.initTaskType(arr[0])
						} else {
							tip.success('任务已完成')
							setTimeout(function() {
								uni.navigateBack(1)
							}, 1500)
						}
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			},
			goCollect(type) {
				if (type == 0) {
					this.binNo = ''
					this.$refs.popup.close()
				} else {
					this.$refs.popup.close()
					this.changeFlowStatus(1)
					this.completeTask(type)
				}
			},
			checkBinNo: debounce(function(index) {
				if (!this.binNo) {
					return
				}
				if (!this.stackNo) {
					tip.alert('请先扫描托盘码！', 'error')
					this.binNo = ''
					return
				}

				let param = {
					params: {
						binNo: this.binNo,
						taskNo: this.taskInfo.query02
					}
				}

				api.checkByTarbinNo(param).then(res => {
					if (res.data.success) {
						if (!res.data.result) {
							this.$refs.popup.open();
							return
						} else {
							this.changeFlowStatus(1)
							this.completeTask()
						}
					} else {
						this.binNo = ''
						tip.error(res.data.message)
					}
				})
			}, 1000),
			stackNoChange(id) {
				if (!this.stackNo) {
					this.stackNo = id
				} else {
					this.binNo = id
				}
			},
			changeFlowStatus(index) {
				console.log('改变')
				this.flowList[index].status = 1
				this.flowList[index + 1].status = 2

				this.flowList[index].desc = index == 0 ? this.stackNo : index == 1 ? this.binNo : this.flowList[index].desc
			},
			completeTask(type) {
				console.log('任务完成', this.taskInfo)
				api.postAction({
					listType: this.taskIm.listType,
					query01: this.taskInfo.query01,
					query02: this.binNo,
					query03: this.taskInfo.query02,
					query04: type,
					// query31: this.taskInfo.query31,

				}).then(res => {
					if (res.data.success) {
						if (res.data.result.isPrint == '1') {
							res.data.result.returnPage = 'index'
							this.printStr = JSON.stringify(res.data.result)
							this.isPrint = res.data.result.isPrint
							uni.navigateTo({
								url: '/pages/print/myprint1?printStr=' + this.printStr
							})
						} else {
							this.$refs.popup.close()
							tip.alert('已通知下一操作人员', 'success')
							this.getFlowList()
							this.status = true
							this.stackNo = ''
							this.binNo = ''
							setTimeout(() => {
								uni.navigateBack(1)
							}, 1000)
						}
					} else {
						this.binNo = ''
						tip.alert(res.data.message, 'error')
					}
				})

			},
			getFlowList() {
				let param = {
					params: {
						listType: this.taskIm.listType + '_flowList',
						query02: this.taskIm.imNo
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						this.flowList = []
						let arr = res.data.result.records
						for (let i = 0; i < arr.length; i++) {
							let flow = {}
							flow.status = i == 0 ? 2 : arr[i].query04
							flow.title = arr[i].query02
							flow.desc = arr[i].query03
							this.flowList.push(flow)
						}
					}
				})
			},
			getTaskInfo: debounce(function() {
				if (!this.stackNo) {
					tip.alert('托盘码不能为空', 'error')
					return
				}
				let param = {
					params: {
						listType: this.taskIm.listType + '_info',
						query02: this.taskIm.imNo,
						query03: this.stackNo
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						let arr = res.data.result.records
						if (arr && arr.length > 0) {
							this.taskInfo = arr[0]
							this.focusChang(1)
							this.initTaskType(this.taskInfo)
							this.checkIsKyzt()
						} else {
							console.log('123qq')
							this.stackNo = ''
							tip.alert('未找到或对应任务已完成', 'error')
							this.status = true
						}
					} else {
						tip.alert('操作失败', 'error')
						this.status = true
					}
				})
			}, 1000),
			focusChang(type) {
				if (type == 1) {
					this.$nextTick(() => {
						this.binNoFocus = true
					})
				} else if (type == 2) {
					this.$nextTick(() => {
						this.stackNoFocus = true
					})
				}
			},
			changeAct(type, index) {
				this.rfidType = type
				this.$store.commit("SET_RFID_TYPE", this.rfidType)
				this.flowIndex = index
			},
			checkIsKyzt() {
				this.$http.get('/base/pdaGapi/checkIsjywc', {
					params: {
						taskNo: this.taskInfo.query02,
						stackNo: this.stackNo
					}
				}).then(res => {
					if (res.data.success) {
						this.status = false
						this.changeAct('KW', '1')
						this.changeFlowStatus(0)
					} else {
						tip.error(res.data.message)
						this.stackNo = ''
					}
				})
			},
			initTaskType(item) {
				this.taskIm.source = item.query03
				if (this.taskIm.listType == 'peisong') {
					this.itemArray = [{
							title: '单号',
							leab: this.taskIm.imNo
						},
						{
							title: '收货口',
							leab: this.taskIm.source
						},
						{
							title: '物料件号',
							leab: this.taskInfo.query06
						},
						{
							title: '名称',
							leab: this.taskInfo.query07
						},
						{
							title: '批次',
							leab: this.taskInfo.query08
						},
						{
							title: '数量',
							leab: this.taskInfo.query09
						}
					];
				} else if (this.taskIm.listType == 'shangjia') {
					this.itemArray = [{
							title: '单号',
							leab: this.taskIm.imNo
						},
						{
							title: '物料名称',
							leab: this.taskIm.goodsName
						},
						{
							title: '当前存放地址',
							leab: this.taskIm.source
						},
						{
							title: '物料件号',
							leab: this.taskInfo.query06
						},
						{
							title: '批次',
							leab: this.taskInfo.query08
						},
						{
							title: '数量',
							leab: this.taskInfo.query09
						}
					];
				}
			}
		}
	}
</script>

<style lang="less" scoped>
	.task-location1 {
		width: 695rpx;
		height: 338rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		line-height: 338rpx;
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
</style>
