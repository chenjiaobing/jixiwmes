<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				上线单号：<text>{{taskIm.omNo}}</text>
			</view>
			<view class="info-detail">
				请到存储区：<text>集配区</text>
			</view>
		</view>
		<view class="table-details">
			<view @click="clickTask(item)" v-for="(item,index) in taskList" class="table-box">
				<view class="table-info-box">
					<view class="left-triangle">
					 {{item.query11}}
					</view>
					{{item.query04}}:{{item.query09}}
					<view class="right-triangle">
						<image src="../../../static/fanbaoNum.png" mode=""></image>
						<view class="triangle-num" >{{item.query06}}</view>
					</view>
				</view>
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<view class="set-detail">
			<view class="detail-one">
				剩余未取<text class="fir-num">{{taskAllNum}}</text>架盛具
			</view>
		</view>
		
		<view class="input-RFID">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/托盘码"
				style="text-align: center; " v-model="stackNo" />
			<button type="default" @tap="nextStep()">开始配送</button>
		</view>
		<scan></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
import { defineComponent, ref, reactive, onLoad, onHide, onPullDownRefresh, onShow, watch, getCurrentInstance } from 'vue'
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
	export default defineComponent({
		components: {
			scan
		},
		setup() {
			const { proxy } = getCurrentInstance()
			
			// Reactive data
			const turnFir = ref([])
			const taskIm = reactive({})
			const flowList = ref([])
			const stackNo = ref('')
			const sBinNo = ref('')
			const binNo = ref('')
			const rssi = ref('')
			const taskInfo = reactive({})
			const taskList = ref([])
			const showTaskList = ref([])
			const itemArray = ref([])
			const flag = ref(false)
			const binRFID = ref('')
			const taskAllNum = ref(0)
			const objectNo = reactive({
				linkNo: '',
				linkType: '',
				lineItemNo: '',
				taskType: ''
			})
			const rfidType = ref('SJ,TP')
			const flowIndex = ref('0')
			
			// Watchers
			watch(stackNo, (val) => {
				nextBZ()
			})
			
			// Methods
			const goAbnormal = () => {
				let item1 = JSON.stringify(objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			}
			
			const registerBroa = () => {
				console.log("获取焦点")
			}
			
			// 输入框失去焦点时注册监听广播事件
			const destroyBroa = () => {
				console.log("失去焦点")
				rssi.value = ''
			}
			
			const getScanId2 = (id, newRssi) => {
				if (id) {
					if (!rssi.value || newRssi < rssi.value) {
						rssi.value = newRssi
						console.log(id, '监听事件')
						stackNo.value = id
					}
				}
			}
			
			const getFlowList = () => {
				let param = {
					listType: taskIm.listType + '_flowList',
					query02: taskIm.imNo
				}
				api.getFlowList(param).then(res => {
					flowList.value = res
				})
			}
			
			const nextBZ = debounce(function() {
				if(!stackNo.value) {
					return
				}
				// 扫描盛具码完成对应任务
				let param = {
						listType: taskIm.listType + '_one',
						query01: taskIm.omNo,
						query02: stackNo.value
					}
				api.postAction(param).then(res => {
					if (res.data.success) {
						stackNo.value = ''
						tip.success('操作成功')
						getInfoList();
					} else {
						stackNo.value = ''
						tip.error(res.data.message)
					}
				})
			}, 1000)
			
			const changeAct = (type, index) => {
				rfidType.value = type
				proxy.$store.commit("SET_RFID_TYPE", rfidType.value)
				flowIndex.value = index
			}
			
			const getInfoList = () => {
				// 通过托盘码查询对应的集配任务
				let param = {
					params: {
						listType: taskIm.listType + '_infoList',
						query02: taskIm.omNo
					}
				}
				api.getAction(param).then(res => {
					uni.stopPullDownRefresh()
					if (res.data.success) {
						let list = res.data.result.records
						if(list && list.length > 0) {
							taskList.value = list
							Object.assign(taskInfo, list[0])
							taskAllNum.value = list.length
						} else {
							taskList.value = []
							taskAllNum.value = 0
							infoYwc1()
						}
					}
				})
			}
			
			const infoYwc1 = () => {
				let param = {
					params: {
						listType: taskIm.listType + '_infoYwcs',
						query02: taskIm.omNo,
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						let arr = res.data.result.records
						if (arr && arr.length > 0) {
							uni.navigateTo({
								url:'/pages/taskgroup/onlinetask/onlinetaskfour1?task='+ JSON.stringify(taskIm)
							})
						} else {
							tip.success("任务完成")
							setTimeout(function() {
								uni.navigateTo({
									url: '/pages/index/index'
								})
							}, 1500)
						}
					}
				})
			}
			
			const nextStep = () => {
				uni.navigateTo({
					url:'/pages/taskgroup/onlinetask/onlinetaskfour1?task='+ JSON.stringify(taskIm)
				})
			}
			
			const clickTask = (item) => {
				console.log(item, '点击了任务项')
			}
			
			const onNavigationBarButtonTap = () => {
				objectNo.linkNo = taskInfo.query01
				objectNo.linkType = taskInfo.query02
				objectNo.lineItemNo = taskInfo.query15
				objectNo.taskType = taskInfo.query16
				console.log(objectNo, "我被点击了")
				if(!objectNo.lineItemNo){
					return
				}
				goAbnormal()
			}
			
			// Lifecycle hooks
			onLoad(option) {
				Object.assign(taskIm, JSON.parse(option.task))
				taskIm.listType = uni.getStorageSync(TASK_TYPE)
				getFlowList()
				getInfoList()
			}
			
			onHide() {
				// 页面隐藏销毁监听
				uni.$off('scan')
			}
			
			onPullDownRefresh() {
				getInfoList()
			}
			
			onShow() {
				// 注册监听前先销毁监听
				uni.$off('scan')
				uni.$on('scan', function(data) {
					getScanId2(data.code)
				})
				changeAct(rfidType.value, '0')
			}
			
			return {
				turnFir,
				taskIm,
				flowList,
				stackNo,
				sBinNo,
				binNo,
				rssi,
				taskInfo,
				taskList,
				showTaskList,
				itemArray,
				flag,
				binRFID,
				taskAllNum,
				objectNo,
				rfidType,
				flowIndex,
				goAbnormal,
				registerBroa,
				destroyBroa,
				getScanId2,
				getFlowList,
				nextBZ,
				changeAct,
				getInfoList,
				infoYwc1,
				nextStep,
				clickTask,
				onNavigationBarButtonTap
			}
		}
	})
</script>

<style lang="less" scoped>
	.task-location1{
		width: 695rpx;
		height: 338rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		line-height: 338rpx;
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
			height: 74rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			margin-left: 30rpx;
			margin-top: 0rpx;
			font-size: 28rpx;
		}
	}.table-details {
		border: 1px solid rgba(187, 187, 187, 100);
		width: 695rpx;
		height: 358rpx;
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
	.table-info-box{
		position: relative;
		width: 656rpx; 
		height: 140rpx;
		line-height: 90rpx;
		text-align: center;
		margin-top: 20rpx;
		border-radius: 20rpx;
		color: #FFFFFF;
		background-color: rgba(40, 138, 247, 100);
	}
	.right-triangle{
		position: absolute;
		top: 0rpx;
		left: 514rpx;
		width: 90rpx;
		height: 90rpx;
		image{
			width: 100%;
			height: 100%;
		}

	}
	.left-triangle{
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
		left: 50rpx;
		font-size: 36rpx;
		height: 25px;
		line-height: 25px;
	}
</style>