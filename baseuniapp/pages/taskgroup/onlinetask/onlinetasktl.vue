<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				物料件号：<text>{{taskInfo.query12}}</text>
			</view>
			<view class="info-detail">
				物料名称：<text>{{taskInfo.query13}}</text>
			</view>
			<view class="info-detail">
				原仓位：<text>{{taskInfo.query05}}</text>
			</view>
		</view>
		<view class="task-location1">
				<view>请投料到SPS分拣区{{taskInfo.query10}}</view>
				<view>投递数量：<text style="color: red;">{{taskInfo.query11}}</text></view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<!-- <view class="set-detail">
			<view class="detail-one">
				剩余未取<text class="fir-num">{{taskAllNum}}</text>架盛具
			</view>
		</view> -->
		
		<view class="input-RFID">
			<input type="text" @blur="destroyBroa" placeholder="扫描/箱码" :focus="stackNoFocus"
				style="text-align: center; " v-model="stackNo" />
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/仓位码"
				style="text-align: center; " v-model="binNo" />
		</view>
		<scan></scan>
	<Ywatermark></Ywatermark> </view>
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
				stackNoFocus: false,
				sBinNo: '',
				binNo: '',
				rssi: '',
				taskInfo: {},
				taskList: [],
				showTaskList: [],
				itemArray: [],
				flag: false,
				binRFID: '',
				taskAllNum: 0,
				objectNo:{},
				rfidType:'KW',
				flowIndex:'0',
				dayId:'0',
				stackNo:''
			}
		},
		watch: {
			stackNo: {
				handler(val) {
					if(val){
						this.getInfoListDebounce()
					}
				},
			},
			binNo: {
				handler(val) {
					this.nextBZ()
				},
			}
		},
		onLoad(option) {
			this.taskIm = JSON.parse(option.task)
			this.dayId = this.taskIm.dayId
			this.stackNo = this.taskIm.stackNo
			this.taskIm.listType = uni.getStorageSync(TASK_TYPE)
			this.getFlowList()
		},
		onHide() {
			// 页面隐藏销毁监听
			uni.$off('scan')
			// this.changeAct('','0')
		},
		onShow() {
			if(this.$store.getters.onShowFlag){
				
			}
			// 注册监听前先销毁监听
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId2(data.code)
			})
			this.changeAct(this.rfidType,'0')
		},
		onNavigationBarButtonTap(){
			this.objectNo.linkNo = this.taskInfo.query01
			this.objectNo.linkType = this.taskInfo.query02
			this.objectNo.lineItemNo = this.taskInfo.query15
			this.objectNo.taskType = this.taskInfo.query16
			console.log(this.objectNo,"我被点击了")
			if(!this.objectNo.lineItemNo){
				return
			}
			this.goAbnormal()
		},
		methods: {
			goAbnormal(){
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
						this.binNo = id
					}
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
			getInfoListDebounce: debounce(function() {
				this.getInfoList()
			}, 1000),
			nextBZ: debounce(function() {
				if(!this.binNo){
					return
				}
				// 扫描盛具码完成对应任务
				let param = {
						listType: 'spstl',
						query02: this.taskInfo.query02,
						query03: this.taskInfo.query14,
						query04: this.binNo,
						query05: this.taskInfo.query09
					}
				api.postAction(param).then(res => {
					if (res.data.success) {
						tip.success('操作成功')
						this.dayId = ''
						this.binNo = ''
						this.stackNo = ''
						this.taskInfo = {}
						this.changeFocus()
					}else{
						tip.error(res.data.message)
						this.binNo = ''
					}
				})
			}, 1000),
			changeFocus(){
				this.stackNoFocus = false
				this.$nextTick(() => {
					this.stackNoFocus = true
				})
			},
			changeAct(type,index){
				this.rfidType = type
				this.$store.commit("SET_RFID_TYPE",this.rfidType)
				this.flowIndex = index
			},
			getInfoList(){
				let param = {
					params: {
						listType: this.taskIm.listType,
						query02: this.taskIm.omNo,
						query03: this.dayId,
						query04: this.stackNo
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						let list = res.data.result.records
						// debugger
						if(list && list.length > 0){
							this.taskInfo = list[0]
						}else{
							tip.success("任务完成")
							let that = this
							setTimeout(function() {
								that.$Router.replaceAll({
									name: 'index'
								})
							}, 1500)
						}
				
					}
				})
			},
		}
	}
</script>

<style lang="less" scoped>
	.task-location1{
		width: 695rpx;
		height: 338rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		line-height: 138rpx;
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
			// line-height: 32rpx;
			height: 74rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			margin-left: 30rpx;
			margin-top: 0rpx;
			font-size: 28rpx;
		}
	}
</style>
