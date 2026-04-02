<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				检验单号：<text>{{taskItem.imNo}}</text>
			</view>
			<view class="info-detail">
				检验区：<text>{{taskItem.imSite}}</text>
			</view>
			<view class="info-detail">
				批次：<text>{{taskItem.batchNo}}</text>
			</view>
			<view class="info-detail">
				物料：<text>{{taskItem.name}}</text>
			</view>
			<view class="info-detail">
				检验数量：<text>{{taskItem.attr1 }}</text>
			</view>
		</view>
		<view class="border-goods-type">
				<goodstype :disabled="disabledFlag" @goCheck="goCheck(item)" v-for="(item,index) in numArray" :key="index" v-bind="item"></goodstype>
		</view>
		<view class="info-detail">
			不合格总数<text>{{ngNumAll}}</text>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<button class="confirm-btn" @tap="gosendsec" :disabled="butDisabled">
			确定
		</button>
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
		data() {
			return {
				// 任务单号
				taskItem: {},
				// 物料名称，数量和单位 数组
				numArray: [],
				RFID: '',
				flowList: [],
				type: '',
				imNo: '',
				shNum: '',
				ngNumAll: 0 ,
				butDisabled:false,
				disabledFlag:false,
				objectNo:{},
				checkItem:{},
				printStr:'',
				isPrint:'0',
			}
		},
		onLoad(option) {
			this.listType = option.listType
			this.taskItem = JSON.parse(option.taskItem);
			this.flowList = JSON.parse(option.flowList)
			this.initCheckItem()
			console.log(this.taskItem, 'qqqqqq')
		},
		onNavigationBarButtonTap(){
			this.objectNo.linkNo = this.taskItem.imNo
			this.objectNo.linkType = this.taskItem.linkType
			this.objectNo.lineItemNo = this.taskItem.lineItemNo
			this.objectNo.taskType = this.taskItem.listType
			console.log(this.objectNo,"我被点击了")
			this.goAbnormal()
		},
		onShow(){
			this.getMaterialList() 
		},
		methods: {
			goAbnormal(){
				let item1 = JSON.stringify(this.objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			
			initCheckItem() {
				this.checkItem.materialCode = this.taskItem.materialCode
				this.checkItem.materialName = this.taskItem.name
				this.checkItem.checkType = this.taskItem.checkType
				this.checkItem.checkNum = this.taskItem.taskNum
				// this.checkItem.checkCode = this.taskItem.checkCode
				// this.checkItem.checkItem = this.taskItem.checkItem
				this.checkItem.linkNo = this.taskItem.imNo
				this.checkItem.linkType = this.taskItem.linkType
				this.checkItem.linkLineItemNo = this.taskItem.lineItemNo
				console.log(this.checkItem, '123')
				
				// this.butSubmit = true
				this.checkItem.busiCheckInfoList = this.ngItems
				this.$http.post('/busi/busiCheckLog/addOrGet', this.checkItem).then(res => {
					if (res.data.success) {
						this.checkItem = res.data.result
						console.log(this.checkItem, '完整参数')
					} else {
						this.butSubmit = false
						tip.alert('操作失败', 'error')
					}
				})
			},
			gosendsec(){
				this.butDisabled = true
				let param = {
						listType: this.taskItem.listType + '_one',
						query01: this.taskItem.taskNo,
						query02: this.ngNumAll
					}
					api.postAction(param).then(res => {
						if(res.data.success){
							if(res.data.result.isPrint == '1'){
								this.printStr = JSON.stringify(res.data.result)
								this.isPrint = res.data.result.isPrint
								uni.navigateTo({
									url:'/pages/print/myprint1?printStr='+this.printStr+'&returnPage=1'
								})
							}else{
								let pages = getCurrentPages();
								let prevPage = pages[pages.length - 2]; //上一个页面
								prevPage.$vm.materialCode = '',
								prevPage.$vm.stackNo = '',
								uni.navigateBack(1)
								tip.success("操作成功")
							}
						}else{
							this.butDisabled = false
							tip.error(res.data.message)
						}
					})
				
				// uni.navigateTo({
				// 	url:'/pages/taskgroup/checktask/sendchecksec'
				// })
			},
			getMaterialList() {
				let param = {
					params: {
						listType: this.taskItem.listType + '_ngItemList',
						query02: this.taskItem.imNo,
						query03: this.taskItem.materialCode,
						query04: this.taskItem.lineItemNo
					},
				}
				this.$http.get('/busi/busiCheckLog/getCheckItem',param).then( res => {
					if (res.data.success) {
						this.ngNumAll = 0
						this.numArray = []
						// console.log(res,'我是参数')
						let array = res.data.result
						for (let i = 0; i < array.length; i++) {
							let info = array[i]
							let item = {
								name: info.query01,
								checkType: info.query02,
								checkCode: info.query03,
								num: info.query04,
								state: info.query05,
								checkItem: info.query06,
								listType: this.taskItem.listType,
								unit: ''
							}
							this.numArray.push(item)
							this.ngNumAll += new Number(info.query04)
						}
						console.log(this.numArray, '123')
					}
				})
				
				// api.getAction( param ).then(res => {
					
				// })
			},
			goCheck(item) {
				this.taskItem.checkCode = item.checkCode
				this.taskItem.checkType = item.checkType
				this.taskItem.checkItem = item.checkItem
				let item1 = JSON.stringify(this.taskItem)
				let flowList1 = JSON.stringify(this.flowList)
				uni.navigateTo({
					url: '/pages/taskgroup/checktask/sendchecksec?taskItem=' + item1 + '&listType=' +
						this.taskItem.listType + '&flowList=' + flowList1 +'&checkItem=' + JSON.stringify(this.checkItem)
				})
			},
		}
	}
</script>

<style lang="less" scoped>
	.unqualified-check {
			margin: 30rpx 0;
			border: 1px solid rgba(187, 187, 187, 100);
			width: 695rpx;
	
		}
	.unqualified-con {
		margin-top: 20rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
	
		input {
			font-size: 28rpx;
			width: 326rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			margin-right: 20rpx;
		}
	}
	.check-appearance,
	.unqualified-no{
		margin: 20rpx 30rpx;
	}
	.no-border{
		margin: 20rpx 0;
	}
	// 物料类型样式（带边框）
	.border-goods-type1{
		width: 695rpx;
		display: flex;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
		flex-wrap: wrap;
		justify-content: space-between;
	}
</style>
