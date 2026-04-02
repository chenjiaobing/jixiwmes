<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				检验单号：<text>{{this.taskIm.imNo}}</text>
			</view>
			<view class="info-detail">
				批次：<text>{{this.taskIm.pc}}</text>
			</view>
			<view class="info-detail">
				总数<text>{{this.taskIm.allNum}}</text>
			</view>
		</view>
		<!-- @click="clickChangeStackNo(item)"  -->
		<view class="table-box1">
			<view v-for="(item,index) in numArray" class="table-info-box1">
				<scroll-view scroll-x="true" >
				 	<view class="material-info">
				 		{{item.tar}}:{{item.materialCode}}({{item.mianjianType}})
				 	</view>
				</scroll-view>
				<view class="right-triangle1">
						<image src="../../../static/fanbaoNum.png" mode=""></image>
						<view class="triangle-tasknum" >{{item.taskNum}}</view>
				</view>
			</view>
		</view>
			
		<view class="input1-RFID">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/输入托盘码"
				style="text-align: center; " v-model="stackNo" />
			<input type="text" @focus="registerBroa1" @blur="destroyBroa1" placeholder="扫描/输入商品码"
				style="text-align: center;margin-left: 30rpx; " v-model="materialCode" />
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<view class="confirm-btn" @click="gotosend">
			检验完成
		</view>
		<scan></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import {
		debounce
	} from '@/common/util/tools.js';
	import scan from '@/components/scan.vue';
	import api from '@/api/api.js';
	import {
		TASK_TYPE,
		TASK_TYPES
	} from "@/common/util/constants"
	export default {
		components: {
			scan
		},
		data() {
			return {
				checkProcess: [],
				scanProcess: [],
				taskIm: {},
				taskItem: {},
				flowList: [],
				stackNo: '',
				// materialCode:'',
				status: true,
				binNo: '',
				rssi: '',
				taskInfo: {},
				numArray: [],
				index: 0,
				materialCode: ''
			}
		},
		onLoad(option) {
			this.taskIm = JSON.parse(option.task)
			console.log(this.taskIm,'我是收到的任务对象')
			this.taskIm.listType = uni.getStorageSync(TASK_TYPE)
		},
		onShow(option) {
			this.getFlowList()
			this.getMaterialList()
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		watch: {
			index: {
				// immediate: true,
				handler(val) {
					this.changeFlowStatus(val)
				},
			},
			stackNo: {
				handler(val) {
					!val || this.changeFlowStatus(0)
				},

			},
			materialCode: {
				handler(val) {
					!val || this.changeFlowStatus(0)
				},

			}
		},
		methods: {
			// 输入框获取焦点时注册监听广播事件
			registerBroa() {
				console.log("获取焦点")
			},
			registerBroa1() {
				console.log("获取焦点")
			},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa() {
				console.log("失去焦点")
			},
			destroyBroa1() {
				console.log("失去焦点")
			},
			getScanId(id, newRssi) {
				if (id) {
					console.log(id, '监听事件')
					this.pickRfid(id)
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
									this.index = 0
									this.stackNo = id
									console.log(item,'托盘码')
									break outer
								}else if(preAll[name] == 'SJ'){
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
					this.materialCode = id
					console.log(id,'商品码')
				}
			},
			changeFlowStatus: debounce(function(index) {
				console.log('改变')
				this.flowList[index].status = 1
				this.flowList[index + 1].status = 2
				this.flowList[index].desc = index == 0 ? this.stackNo : index == 1 ? this.materialCode : this.flowList[
					index].desc
				this.goCheck()
			}, 1000),
			gotosend() {
				let param = {
					listType: this.taskIm.listType + '_fulfil',
					query01: this.taskIm.imNo,
					query02: this.taskIm.orderType
				}
				api.postAction(param).then(res => {
					if (res.data.success) {
						tip.success("任务已完成")
						uni.navigateBack(1)
					}else{
						tip.error(res.data.message)
					}
				})

				// uni.navigateTo({
				// 	url: '/pages/taskgroup/checktask/allcheck'
				// })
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
			getMaterialList() {
				let param = {
					params: {
						listType: this.taskIm.listType + '_list',
						query02: this.taskIm.imNo
					},
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						this.numArray = []
						console.log(res.data,'我是数据')
						let array = res.data.result.records
						for (let i = 0; i < array.length; i++) {
							let info = array[i]
							let item = {
								taskNo: info.query01,
								imNo: this.taskIm.imNo,
								imSite: this.taskIm.imSite,
								listType: this.taskIm.listType,
								taskNum: info.query02,
								num: info.query03,
								unit: info.query04,
								materialName: info.query05,
								batchNo: info.query06,
								materialCode: info.query07,
								isSongjian: info.query08,
								songjianNum: info.query09,
								songjianBl: info.query10,
								mianjianType: info.query11,
								tar: info.query12,
								stackNo: info.query13,
								attr1: info.query14
							}
							this.numArray.push(item)
						}
						console.log(this.numArray, '123')
					}
				})
			},
			clickChangeStackNo(item) {
				if (this.stackNo == item.stackNo) {
					this.goCheck()
				} else {
					this.stackNo = item.stackNo
				}
			},
			goCheck(type, item) {
				if (!this.stackNo && !type) {
					tip.alert('请先扫描托盘码！', 'error')
					return
				}
				let param;
				if (type == 'click') {
					param = {
						listType: this.taskIm.listType + '_info',
						// 任务单号
						query02: item.stack
					}
					// this.clickChangeFlowStatus(1)
				} else {
					if (!this.stackNo) {
						console.log("点击事件")
						tip.alert('物料号不能为空', 'error')
						return
					}
					param = {
						listType: this.taskIm.listType + '_infoBygoods',
						// 任务单号
						query02: this.taskIm.imNo,
						query03: this.stackNo,
						query04: this.materialCode
					}
				}
				this.getNumCheck(param);
			},
			getNumCheck(param) {
				this.$http.get('/base/pdaGapi/checkTaskList',{
					params: param
				}, ).then(res => {
					if (res.data.success) {
						let array = res.data.result.records
						if (array && array.length == 1) {
							this.taskItem.taskNo = array[0].query01
							this.taskItem.imNo = array[0].query02
							this.taskItem.imSite = array[0].query03
							this.taskItem.listType = array[0].query04
							this.taskItem.taskNum = array[0].query05
							this.taskItem.batchNo = array[0].query06
							this.taskItem.name = array[0].query07
							this.taskItem.materialCode = array[0].query08
							this.taskItem.num = array[0].query09
							this.taskItem.shNum = array[0].query10
							this.taskItem.isSongjian = array[0].query11
							this.taskItem.songjianNum = array[0].query12
							this.taskItem.songjianBl = array[0].query13
							this.taskItem.mianjianType = array[0].query14
							this.taskItem.linkType = array[0].query15
							this.taskItem.lineItemNo = array[0].query16
							this.taskItem.attr1 = array[0].query17
							this.taskItem.stackNo = this.stackNo
							let item = JSON.stringify(this.taskItem)
							uni.$off('scan') // 离开页面前清除监听器
							let flowList1 = JSON.stringify(this.flowList)
							uni.navigateTo({
								url: '/pages/taskgroup/checktask/sendcheckfir?taskItem=' + item +
									'&listType=' +
									this.taskIm.listType + '&flowList=' + flowList1
							})
						} else if (array && array.length > 1) {

							tip.alert("请扫描商品码", 'error');

						} else if (!array || array.length == 0) {
							tip.alert("未找到该物料", 'error');
						}
					} else {
						tip.alert('操作失败', 'error');
					}

				})
			},
		}
	}
</script>

<style lang="less" scoped>
	.table-box1 {
		width: 695rpx;
		height: 358rpx;
		padding: 0 15rpx;
		margin-top: 30rpx;
		font-size: 30rpx;
		overflow: auto;
		border: 1px solid rgba(187, 187, 187, 100);
	}
	.table-info-box1{
		width: 656rpx;
		height: 80rpx;
		padding-left: 18rpx;
		line-height: 80rpx;
		margin-top: 20rpx;
		border-radius: 20rpx;
		color: #FFFFFF;
		border: 1px solid rgba(187, 187, 187, 100);
		white-space: nowrap;
		background-color: rgba(40, 138, 247, 100);
		position: relative;
	}
	.right-triangle1{
		position: absolute;
		left: 475rpx;
		top: -3rpx;
		z-index: 10;
		width: 180rpx;
		height: 81rpx;
		image{
			width: 100%;
			height: 100%;
		}
	
	}
	.triangle-tasknum {
		padding: 5rpx 6rpx;
		color: #FFFFFF;
		position: absolute;
		top: 1rpx;
		left: 80rpx;
		font-size: 30rpx;
		height: 25px;
		line-height: 25px;
	}

	.input1-RFID {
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
