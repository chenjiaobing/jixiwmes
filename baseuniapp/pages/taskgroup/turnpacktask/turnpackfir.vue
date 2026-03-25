<template>
	<view class="task-wrapper">
		<view class="info-detail">
			翻包单号：<text>{{this.taskIm.omNo}}</text>
		</view>
		<view class="table-details">
			<view v-for="(item,index) in taskList" class="table-box">
				<view class="table-info-box">
					<view class="left-triangle">
						空盛具数量:{{item.attr3}}
					</view>
					{{item.attr1}}:{{item.resourceType}}
					<view class="right-triangle">
						<image src="../../../static/fanbaoNum.png" mode=""></image>
						<view class="triangle-num" >{{item.planNum}}</view>
					</view>
				</view>
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<!-- <button class="print-button" type="default" @tap="printInfo()">打印</button> -->
		<view class="fanbao-RFID">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/输入托盘码"
				style="text-align: center; " v-model="stackNo" />
				<button type="default" @tap="checkResourseUse()">开始翻包</button>
		</view>
		
		
		<view class="table-details" v-if="showTaskList && showTaskList.length > 0">
			<view v-for="(item,index) in showTaskList" class="table-box">
				<view class="table-info-box">
					{{item.query01}}:{{item.query02}}
					<view class="right-triangle">
						<image src="../../../static/fanbaoNum.png" mode=""></image>
						<view class="triangle-num" >{{item.query03}}</view>
					</view>
				</view>
			</view>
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
				stackNo: '',
				sBinNo: '',
				binNo: '',
				rssi: '',
				taskInfo: {},
				taskList:[],
				showTaskList:[],
				itemArray: [],
				flag: false,
				binRFID: '',
				status: 0,
				rfidType:'TP,SJ',
				objectNo:{}
			}
		},
		watch: {
			stackNo: {
				handler(val) {
					this.stackAdd()
				},
			}
		},
		onLoad(option) {
			this.taskIm = JSON.parse(option.task)
			// console.log(this.taskIm,'lalala')
			this.taskIm.listType = uni.getStorageSync(TASK_TYPE)
			this.getFlowList()
		},
		onNavigationBarButtonTap(e) {
			this.objectNo.linkNo = this.taskIm.omNo
			this.objectNo.linkType = 'fanbao'
			this.objectNo.taskType = 'fanbao'
			this.goAbnormal()
		},
		onHide() {
			// 页面隐藏销毁监听
			uni.$off('scan')
		},
		onShow() {
			// 注册监听前先销毁监听
			this.$store.commit("SET_RFID_TYPE",this.rfidType)
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId2(data.code)
			})
			// 注册监听前先销毁监听
			console.log(this.$store.getters.onShowFlag,'主页onshow')
			if(this.$store.getters.onShowFlag){
				this.getTaskList()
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
			goAbnormal(){
				let item1 = JSON.stringify(this.objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			getScanId2(id, newRssi) {
				if (id) {
					if (!this.rssi || newRssi < this.rssi) {
						this.rssi = newRssi
						console.log(id, '监听事件')
						this.stackNo = id
						// this.pickRfid(id)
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
									this.stackNo = id
									console.log(pre,'托盘码')
									break outer
								}else if(preAll[name] == 'SJ'){
									this.stackNo = id
									console.log(pre,'盛具码')
									break outer
								}else if(preAll[name] == 'KW'){
									console.log(pre,'库位码')
									break outer
								}
							}else{
								console.log(item,pre,'前缀')
							}
					}
				} 
				if(flag){
					tip.error('编码不正确！')
					console.log(id,'商品码')
				}
			},
			// 扫盛具码添加 盛具使用表
			stackAdd: debounce(function() {
				if (!this.stackNo) {
					return
				}
				let param = {
					listType: this.taskIm.listType + '_stackAdd',
					query02: this.taskIm.omNo,
					query03: this.taskIm.orderType,
					query04: this.stackNo
				}
				api.postAction(param).then(res => {
					if (res.data.success) {
						this.stackNo = ''
						this.getTaskList()
						tip.success("操作成功")
						let arr = res.data.result
						this.showTaskList.push(arr)
					} else {
						this.stackNo = ''
						tip.alert(res.data.message, 'error')
					}
				})
			}, 1000),
			getTaskList(){
				let param = {
					params:{
					linkNo: this.taskIm.omNo,
					linkType: this.taskIm.orderType
				}
				}
				this.$http.get('/base/pdaGapi/getFanbaoResPlan',param).then(res => {
					if(res.data.success){
						this.taskList = res.data.result
					}
				})
			},
			checkResourseUse(){
				let param = {
					params:{
					linkNo: this.taskIm.omNo
				}
				}
				this.$http.get('/busi/busiResourseUse/checkResourseUse',param).then(res => {
					if(res.data.success){
						this.nextBZ()
					}else{
						tip.error(res.data.message)
					}
				})
			},
			nextBZ(){
				uni.navigateTo({
					url:'/pages/taskgroup/turnpacktask/turnpackfif?task='+ JSON.stringify(this.taskIm)
				})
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
			goInduction() {
				uni.navigateTo({
					url: '/pages/taskgroup/turnpacktask/turnpacksec'
				})
			},
			printInfo() {
				this.$http.get('/base/print/sendprintcommand', {
					params: {
						query01: this.taskIm.omNo
					}
				}).then(res => {
					if (res.data.success) {
						console.log(res, '数据')
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			}
		}
	}
</script>

<style lang="less" scoped>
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

	// .table-first-box {
	// 	display: flex;
	// 	justify-content: space-between;
	// 	padding: 0 30rpx;
	// 	font-size: 40rpx;

	// }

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
	.triangle-num1 {
		color: #FFFFFF;
		font-weight: bold;
		position: absolute;
		top: 20rpx;
		left: 50rpx;
		font-size: 36rpx;
		height: 25px;
		line-height: 25px;
	}
	.fanbao-RFID {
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
			line-height: 74rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			margin-left: 30rpx;
			margin-top: 0rpx;
		    font-size: 28rpx;
		}
	}
	// .print-button{
	// 	margin-top: 30rpx;
	// 	width: 200rpx;
	// 	margin-left: 20rpx;
	// }
	
</style>
