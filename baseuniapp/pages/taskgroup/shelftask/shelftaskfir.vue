<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				上架单号：<text>{{this.taskIm.imNo}}</text>
			</view>
			<view class="info-detail">
				包装类型：<text></text>
			</view>
			<view class="info-detail">
				物料：<text>物料1</text>
			</view>
			<view class="info-detail">
				托盘位置：<text> 待归位区01</text>
			</view>
		</view>
		<view class="task-min-location">
			请到待归位01区取货上架
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="shelfProcess"></taskmodule>
		</view>
		<!-- 实际未用 -->
		<view class="confirm-btn" @click="godelivery">
			下一步
		</view>

		<view class="input-RFID">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/输入托盘码"
				style="text-align: center; " v-model="stackNo" />
			<input type="text" @focus="registerBroa1" @blur="destroyBroa1" placeholder="扫描/输入仓位码"
				style="text-align: center;margin-left: 30rpx; " v-model="binNo" />
		</view>
		<scan @getScanId='getScanId'></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import {
		TASK_TYPE,
		TASK_TYPES
	} from "@/common/util/constants";
	import {debounce} from '@/common/util/tools.js';
	import scan from '@/components/scan.vue';
	export default {
		components: {
			scan
		},
		data() {
			return {
				taskIm:{},
				flowList:[],
				stackNo:'',
				status: true,
				binNo:'',
				rssi:'',
				taskInfo:{}
			}
		},
		onLoad(option){
			this.taskIm = JSON.parse(option.task)
			// console.log(this.taskIm,'lalala')
			this.taskIm.listType = uni.getStorageSync(TASK_TYPE)
			this.getFlowList()
		},
		watch:{
			stackNo:{
			  handler(val) {
				  if(val){
					  this.getTaskInfo()
				  }
			  },
			},
			binNo:{
			  handler(val) {
				this.checkBinNo()
			  },
			}
		},
		methods: {
			// 输入框获取焦点时注册监听广播事件
			registerBroa() {
				console.log("获取焦点")
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId(data.code)
				})
			},
			registerBroa1() {
				console.log("获取焦点")
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId1(data.code)
				})
			},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa() {
				console.log("失去焦点")
				uni.$off('scan')
				this.rssi = ''
			},
			destroyBroa1() {
				console.log("失去焦点")
				uni.$off('scan')
				this.rssi = ''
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
			getFlowList(){
				let param = {
					params:{
						listType: this.taskIm.listType + '_flowList',
						query02: this.taskIm.imNo
					}
				}
				api.getAction(param).then(res => {
					if(res.data.success){
						this.flowList = []
						let arr = res.data.result.records
						for(let i = 0; i < arr.length; i++){
							let flow = {}
							flow.status = i == 0 ? 2 : arr[i].query04
							flow.title = arr[i].query02
							flow.desc = arr[i].query03
							this.flowList.push(flow)
						}
					}
				})
			},
		}
	}
</script>

<style lang="less" scoped>

	.text-top{
		margin-top: 10%;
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
</style>
