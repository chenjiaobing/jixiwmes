<template>
	<view class="container">
	  <view class="card-box">
		  <view class="retu-icon" @click="goBack()">
		  	<image src="../../../static/left-arrow.png" mode=""></image>  
		  </view>
			  <image src="../../../static/indexImage/backgroundBlue.png" mode=""></image>
			  <view class="task-center">
			  	盘点任务
			  </view>
			  <view class="top-input1">
			    <input type="text" placeholder="请输入/扫描仓位编码或托盘号查询" 
			  	 class="in-pd"
			  	 v-model='pdNo'
			  	 placeholder-class="phcl" @focus="registerBroa" @blur="destroyBroa"
			  	 focus="true"/>
			  </view>
			  <scan></scan>
			  <view class="task-con">
			  	 <view class="task-type">
			  	 	<view class="task-text" @tap="notFinsh()" :class="status == 0 ? 'blue-color' : 'black-color'">
			  	 		未完成任务({{wwcNum}})
			  	 	</view>
			  	 	<view class="al-line" v-if="status == 0"></view>
			  	 </view>
			  	<view class="task-type">
			  		<view class="task-text" @tap="alreadyFinish()" :class="status == 1 ? 'blue-color' : 'black-color'" >
			  			已完成任务({{ywcNum}})
			  		</view>
			  		<view class="al-line" v-if="status == 1"></view>
			  	</view>
			  </view>
		</view>
			<view class="detail-info-boxs" v-for="(item,index) in pdTaskList" :key="index">
				<view class="top-detail">
					<view class="task-types">
						{{item.taskType == 'anpan' ? '暗盘' : item.taskType == 'mingpan' ? '明盘' :'自主盘'}} <span style="color: red;">{{item.attr1 == 'fprw' ? '复盘' : '首盘'}}</span>
					</view>
					<view class="pandian-task">
						盘点任务(高架库)
					</view>
					<view class="right-reporto1" @tap="abnormalReport(item)" v-if="taskStatus == 'wwc'">
						异常上报
					</view>
				</view>
				<view class="mid-info">
					<view class="info-detail">
						仓位编码：<text>{{item.sourceStorage}}</text>
					</view>
					<view class="info-detail">
						托盘号：<text>{{item.stackNo}}</text>
					</view>
					<view class="info-detail">
						物料件号:<text>{{item.materialCode}}</text>
					</view>
					<view class="info-detail">
						物料名称：<text>{{item.materialName}}</text>
					</view>
					<view class="info-detail">
						批次：<text>{{item.produceBatchNo}}</text>
					</view>
					<view class="info-detail" v-if="item.taskType == 'mingpan'">
						仓位库存：<text>{{item.taskNum}}</text>
					</view>
					<view  v-if="taskStatus == 'wwc'">
						<view class="text-input-box">
							盘点库存：
							<input type="number" pattern="\d*" value="" v-model="item.completeNum" disabled="true" 
							style="background-color: #D8D8D8;"/>
						</view>
						<view class="text-input-box">
							每箱数量：
							<input type="number" pattern="\d*" value=""  
							@focus="registerBroa" @blur="destroyBroa(item)"
							v-model="item.everyBoxNum"/>
						</view>
						<view class="text-input-box">
							盘点箱数：
							<input type="number" pattern="\d*" value="" 
							@focus="registerBroa1" @blur="destroyBroa1(item)"
							v-model="item.chkBoxNum" />
						</view>
						<view class="text-input-box">
							零箱数：
							<input type="number" pattern="\d*" value=""  
							@focus="registerBroa2" @blur="destroyBroa2(item)"
							v-model="item.zeroBoxNum"/>
						</view>
						<button :disabled="butFlag" class="confirm-button" @tap="goComplete(item,index)" >
							确定
						</button>
					</view>
					<view  v-if="taskStatus == 'ywc'">
						<view class="info-detail">
							盘点库存：<text>{{item.completeNum}}</text>
						</view>
						<view class="info-detail">
							每箱数量：<text>{{item.everyBoxNum}}</text>
						</view>
						<view class="info-detail">
							盘点箱数：<text>{{item.chkBoxNum}}</text>
						</view>
						<view class="info-detail">
							零箱数：<text>{{item.zeroBoxNum}}</text>
						</view>
					</view>
				</view>
			</view>
	     <Ywatermark></Ywatermark> </view>
</template>

<script>
	import { ACCESS_TOKEN,USER_NAME,USER_INFO } from "@/common/util/constants"
	import { mapActions } from "vuex"
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import {
		debounce
	} from '@/common/util/tools.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				pdTaskList:[],
				pageNo:1,
				pageSize:10,
				total: 0,
				pdNo:'',
				title:'',
				objectNo:{},
				status:0,
				taskStatus:'wwc',
				wwcNum:0,
				ywcNum:0,
				countNum:'',
				butFlag: false
			}
		},
		watch: {
			pdNo: {
				handler(val) {
					this.getPdListBypdNo()
				}
			},
		},
		onLoad(){
			this.getPdList()
		},
		onPullDownRefresh(){
			this.pageNo = 1
			this.total = 0
			this.pdTaskList = []
			this.getPdList()
		},
		onReachBottom(){
			if(this.pdTaskList.length < this.total){
				this.pageNo++
				this.getPdList()
			}
		},
		onShow(){
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId(data.code)
				})
				uni.hideLoading()
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		methods: {
			registerBroa() { // 仓位
				console.log("获取焦点")
			},
			destroyBroa(item1) {
				if(item1.chkBoxNum){
					item1.completeNum = item1.chkBoxNum  * item1.everyBoxNum
					this.countNum = item1.completeNum
				}
			},
			registerBroa1() { // 仓位
				console.log("获取焦点")
			},
			destroyBroa1(item1) {
				if(item1.everyBoxNum){
					item1.completeNum = item1.chkBoxNum * item1.everyBoxNum
					this.countNum = item1.completeNum
				}
			},
			registerBroa2() { // 仓位
				console.log("获取焦点")
			},
			destroyBroa2(item1) {
				if(item1.zeroBoxNum){
					item1.completeNum = item1.chkBoxNum * item1.everyBoxNum + item1.zeroBoxNum * 1
					this.countNum = item1.completeNum
				}
			},
			notFinsh(){
				this.status = 0
				this.taskStatus = 'wwc'
				this.pdTaskList = []
				this.getPdList()
			},
			alreadyFinish(){
				this.status = 1
				this.taskStatus = 'ywc'
				this.pdTaskList = []
				this.getPdList()
			},
			getPdListBypdNo:debounce(function(){
				this.pdTaskList = []
				this.getPdList()
			},1000),
			// 获取列表
			getPdList(){
				uni.showLoading({
					title:'加载中....'
				})
			    this.$http.get('/base/webGapi/scanPdQrcode',{
					params:{
						qrcode:this.pdNo,
						query01:this.taskStatus,
						pageSize:this.pageSize,
						pageNo:this.pageNo
					}
				}).then(res => {
					uni.hideLoading()
					if (res.data.success) {
							uni.stopPullDownRefresh()
							this.pdTaskList = this.pdTaskList.concat(res.data.result.records)
							this.total = res.data.result.total
							if(this.taskStatus == 'wwc'){
								this.wwcNum = this.total
							}else if(this.taskStatus == 'ywc'){
								this.ywcNum = this.total
							}
							this.butFlag = false
						} else {
							tip.longError(res.data.message)
						}
					})
			},
			abnormalReport(item){
				console.log('异常上报')
				this.objectNo.linkNo = item.taskNo
				this.objectNo.linkType = item.taskType
				this.objectNo.lineItemNo = item.lineItemNo
				this.objectNo.taskType = item.taskType
				// console.log(this.objectNo,"我被点击了")
				// if(!this.objectNo.lineItemNo){
				// 	return
				// }
				this.goAbnormal()
			},	
			goAbnormal(){
				let item1 = JSON.stringify(this.objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			goComplete(item,index){
				item.completeNum = this.countNum.toString()
				if(!item.completeNum){
					tip.error('盘点数不能为空')
					return
				}
				this.butFlag = true
				this.$http.post('/base/webPapi/pdFinish',item).then(res => {
					if (res.data.success) {
						this.pdTaskList = []
						this.getPdList()
						tip.success("操作成功",1500)
						} else {
							tip.longError(res.data.message)
						}
					})
			},
			goBack(){
				uni.navigateBack(1)
			},
			getScanId(id, newRssi) {
				if (id) {
					this.pdNo = id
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
									this.pdNo = id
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
					this.pdNo = id
					console.log(id,'托盘码')
				}
			},
			
		}
	}
</script>

<style lang="less" scoped>
page{
		background-color: rgba(247, 247, 247, 100);
	}
.container {
	position: relative;
	}
	.retu-icon{
		position: absolute;
		top: 50rpx;
		left: 10rpx;
		z-index: 10;
		width: 50rpx;
		height: 40rpx;
		image{
			width: 100%;
			height: 100%;
		}
	}
	.card-box {
		width: 100%;
		height: 460rpx;
		margin-top: -10rpx;
		padding-bottom: calc(10px + 40rpx);
		position: relative;
		image{
			width: 100%;
			height: 100%;
		}
		}
		.task-center{
			position: absolute;
			top: 50rpx;
			left: 306rpx;
			font-size: 32rpx;
			color: #FFFFFF;
		}
		.top-input1 {
			position: relative;
			top: -290rpx;
			left: 20rpx;
			input {
				background-color: #FFFFFF;
				width: 695rpx;
				height: 80rpx;
				border: 1px solid rgba(187, 187, 187, 100);
				padding: 10rpx 0;
				margin-top: 30rpx;
				border-radius: 15rpx;
			}
		}
		.in-pd{
			text-indent: 20rpx;
		}
		.phcl {
			padding-left: 30rpx;
			font-size: 28rpx;
			color: #dddddd;
			
		}
		.task-details{
			display: flex;
			justify-content: space-around;
			font-size: 30rpx;
			background-color: #FFFFFF;
			position: relative;
			top: -246rpx;
			line-height: 120rpx;
			border-top-right-radius: 50rpx;
			border-top-left-radius: 50rpx;
			
		}
		.task-con {
			display: flex;
			justify-content: space-around;
			font-size: 30rpx;
			background-color: #FFFFFF;
			position: relative;
			top: -236rpx;
			height: 110rpx;
			padding-top: 40rpx;
			border-top-right-radius: 50rpx;
			border-top-left-radius: 50rpx;
		}
		.blue-color{
			 color: rgba(40, 138, 247, 100);
		}
		.black-color{
			 color: rgba(16, 16, 16, 100);
		}
		
		.al-line {
			width: 58rpx;
			height: 12rpx;
			border-radius: 20rpx;
			background-color: rgba(40, 138, 247, 100);
			margin-left: 60rpx;
			margin-top: 10rpx;
		}
		.detail-info-boxs{
			background-color: #FFFFFF;
			position: relative;
			top: -40rpx;
			width: 710rpx;
			padding-top: 20rpx;
			padding-left: 20rpx;
			padding-bottom: 20rpx;
			margin-left: 20rpx;
			border-radius: 20rpx;
			margin-bottom: 20rpx;
		}
		.top-detail{
			display: flex;
			padding-left: 9rpx;
			font-size: 28rpx;
			font-weight: bold;
			position: relative;
		}
		.task-types{
			width: 205rpx;
			height: 47rpx;
			border-style: solid;
			border-width: 1px;
			text-align: center;
			border-radius: 10rpx;
			color: #FFFFFF;
			margin-right: 10rpx;
			background-color: #00A7F6;
		}
		.pandian-task{
			padding-top: 2px;
			margin-right: 200rpx;
		}
		.right-reporto1{
			padding-top: 2px;
			color: #FF0000;
			position: absolute;
			right: 15rpx;
			font-weight: bold;
		}
		.text-input-box{
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-top: 20rpx;
			text-align: end;
			font-size: 28rpx;
			padding: 0 12rpx;
			font-family: PingFangSC-regular;
		
			input {
				font-size: 30rpx;
				width: 300rpx;
				height: 74rpx;
				border: 1px solid rgba(187, 187, 187, 100);
			}
		}
		.phc {
			text-align: center;
		}
		.confirm-button{
			margin-top: 30rpx;
			width: 650rpx;
			height: 94rpx;
			margin-left: 10rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			border-radius: 20rpx;
			display: flex;
			justify-content: center;
			align-items: center;
			font-size: 40rpx;
		}
</style>
