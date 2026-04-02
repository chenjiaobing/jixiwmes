<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				翻包单号：<text>{{this.taskIm.omNo}}</text>
			</view>
			<view class="info-detail">
				托盘区域：<text>{{this.taskIm.tpwz}}</text>
			</view>
			<view class="info-detail">
				搜索
				<text >
					<input type="text" placeholder="扫描/商品码" style="text-align: center; " v-model="queryGoodsNo" />
				</text>
			</view>
		</view>
		<view class="border-goods-type1">
			<goodstype v-if="taskList && taskList.length > 0" 
			@goCheck="goCheck(item)" v-for="(item,index) in taskList"
			:key="index" v-bind="item"></goodstype>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<view class="input-RFID">
			<!-- <input type="text" placeholder="扫描/盛具码" style="text-align: center; " v-model="containerNo" /> -->
			<button type="default" @tap="resultFB()">取盛具</button>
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
				goodsArray: [{
					name: "",
					num: '',
					unit: '',
				}],
				// turnSix: [],
				turnFir: [],
				scanProcess: [],
				taskIm: {},
				flowList: [],
				stackNo: '',
				containerNo: '',
				containerNo1: '',
				materialCode: '',
				binNo: '',
				rssi: '',
				taskInfo: {},
				taskList: [],
				showTaskList: [],
				itemArray: [],
				flag: false,
				binRFID: '',
				status: 0,
				queryGoodsNo:'',
				taskList1:[],
				con:{}
			}
		},
		watch: {
			queryGoodsNo: {
				handler(val) {
					this.queryByGoodsNo(val,1)
				},
			},
			containerNo: {
				handler(val) {
					this.getContainerType(val)
				},
			}
		},
		onLoad(option) {
			this.taskIm = JSON.parse(option.task)
			// console.log(this.taskIm,'lalala')
			this.taskIm.listType = uni.getStorageSync(TASK_TYPE)
			this.stackNo = option.stackNo
			this.getFlowList()
		},
		onHide() {
			// 页面隐藏销毁监听
			uni.$off('scan')
		},
		onShow() {
			// 注册监听前先销毁监听
			// uni.$off('scan')
			// let that = this
			// uni.$on('scan', function(data) {
			// 	that.getScanId2(data.code)
			// })
			console.log(this.materialCode,"传递")
			console.log(this.containerNo1,"传递1")
			this.getTaskList()
		},
		methods: {
			getTaskList() {
				let param = {
					params: {
						listType: this.taskIm.listType + '_list',
						query02: this.taskIm.omNo,
						query03: this.stackNo,
						query04: this.materialCode
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						this.taskList = []
						this.taskList1 = []
						console.log(res.data.result.records,'我是获取的数据')
						if (res.data.result.records && res.data.result.records.length > 0) {
							res.data.result.records.forEach(item => {
								// let item1 = {
								// 	// name: item.query09,
								// 	name: item.query08,
								// 	num: '',
								// 	unit: '',
								// }
								// item.name = item.query09
								item.name = item.query08
								item.num = item.query06
								item.unit = ''
								item.type = item.query18
								item.stackType = item.query15
								this.taskList.push(item)
								this.taskList1.push(item)
							})
							console.log(this.taskList,'我是添加的数组')
						} else {
							if(this.materialCode){
								this.materialCode = ''
								let pages = getCurrentPages(); //获取所有页面栈实例列表
								let prevPage = pages[pages.length - 2]; //上页页面实例
								prevPage.$vm.stackNo1 = this.containerNo1
								//uni.navigateTo跳转的返回，默认1为返回上一级
								tip.success('重新推荐仓位')
								setTimeout(function() {
									uni.navigateBack(1)
								}, 2000)
							}else{
								this.getTaskList1()
							}
						}
					}
					this.materialCode = ''
					console.log(this.materialCode,'物料编码')
				})
			},
			queryByGoodsNo(val,type){
				if(type == 1){
					if(!val){
						this.taskList = this.taskList1
					}else{
						this.taskList = this.taskList1.filter(item => {
							if(item.query08.indexOf(val) != -1){
								return true
							}
						})
					}
				}else{
					if(!val){
						this.taskList = this.taskList1
					}else{
						this.taskList = this.taskList1.filter(item => {
							if(item.query15.indexOf(val) != -1){
								return true
							}
						})
					}
				}
				
				// console.log(this.taskList,'筛选')
			},
			getContainerType:debounce(function(val){
				if(val){
					this.getContainerType1(val)
				}else{
					this.getTaskList()
				}
				
			},1000),
			getContainerType1(val){
				this.$http.get('/base/pdaPapi/getContainerType',{
					params:{
						stackNo:this.containerNo,
						linkNo:this.taskIm.omNo
					}
				}).then(res => {
					if(res.data.success){
						this.con = res.data.result
						this.queryByGoodsNo(this.con.containerType,2)
					}else{
						this.containerNo = ''
						tip.error(res.data.message)
					}
				})
				
			},
			getTaskList1() {
				let that = this
				let param = {
					params: {
						listType: this.taskIm.listType + '_list',
						query02: this.taskIm.omNo
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						let list = res.data.result.records
						if (!list || list.length == 0) {
							tip.success('当前任务已完成')
							setTimeout(function() {
								that.$Router.replaceAll({
									name: 'index'
								})
							}, 1500)
						} else {
							tip.success('当前托盘任务已完成')
							setTimeout(function() {
								uni.navigateBack(1)
							}, 2000)
						}
					}
				})
			},
			getFlowList() {
				let param = {
					listType: this.taskIm.listType + '_flowList'
				}
				api.getFlowList(param).then(res => {
					this.flowList = res
				})
			},
			goCheck(item) {
				// if (!this.containerNo) {
				// 	tip.error('请先绑定盛具码')
				// 	return
				// }
				uni.navigateTo({
					url: '/pages/taskgroup/turnpacktask/turnpackseven?task=' + JSON.stringify(item) +
						'&containerNo=' + this.containerNo
				})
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
			
			pickRfid(id){
				let preAll = this.$store.getters.rfidPre
				let flag = true
				outer:for(let name in preAll){
					let arr = name.split(',')
					for(let i = 0; i < arr.length; i++){
						let item = arr[i]
							let pre = id.substring(0,item.length)
							if(item.indexOf(pre) != -1){
								flag = false
								console.log(pre,'pre')
								if(preAll[name] == 'TP'){
									this.containerNo = id
									break outer
								}else if(preAll[name] == 'SJ'){
									this.containerNo = id
									break outer
								}else if(preAll[name] == 'KW'){
									break outer
								}
							}else{
								console.log(name,item,'前缀')
							}
					}
				} 
				if(flag){
					this.queryGoodsNo = id
					console.log(id,'商品码')
				}
			},
			resultFB() {
				uni.navigateTo({
					url: '/pages/taskgroup/turnpacktask/turnpackfir?task=' + JSON.stringify(this.taskIm)
				})
			},
			goAbnormal() {
				uni.navigateTo({
					url: '/pages/taskgroup/turnpacktask/turnabnormal'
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

	// 物料类型样式（带边框）
	.border-goods-type1 {
		width: 695rpx;
		height: 358rpx;
		display: flex;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
		flex-wrap: wrap;
		justify-content: space-between;
		overflow: auto;
	}
</style>
