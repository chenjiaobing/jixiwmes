<template>
	<view class="container">
	  <view class="card-box">
		  <view class="retu-icon" @click="goBack()">
		  	<image src="../../../static/left-arrow.png" mode=""></image>  
		  </view>
			  <image src="../../../static/indexImage/backgroundBlue.png" mode=""></image>
			  <view class="task-center">
			  	历史任务
			  </view>
			  <view class="top-input1">
			    <input type="text" placeholder="请输入或扫描盛具码" 
			  	 class="in-pd"
				 v-model='containerNo'
			  	 placeholder-class="phcl" @focus="registerBroa" @blur="destroyBroa"
			  	 focus="true"/>
			  </view>
			  <scan :rfidType="rfidType"></scan>
       </view>
			
			<view class="details1" v-for="(item,index) in containerList" :key="index">
				<view class="top-detail">
					<view class="task-types1">
						{{item.query03}}
					</view>
				</view>
				<view class="mid-info">
					<view class="info-detail">
						物料件号：<text>{{item.query01}}</text>
					</view>
					<view class="info-detail">
						物料名称：<text>{{item.query02}}</text>
					</view>
					<view class="info-detail">
						完成数量:<text>{{item.query04}}</text>
					</view>
					<view class="info-detail">
						目标仓位:<text>{{item.query05}}</text>
					</view>
					<view class="info-detail">
						盛具码:<text>{{item.query06}}</text>
					</view>
					<view class="confirm-button" @click="goDelivery(item,index)" v-if="item.query07 != 'faliao' || (item.query08 && item.query07 == 'faliao')">
						打印
					</view>
				</view>
			</view>
	     <Ywatermark></Ywatermark> </view>
</template>

<script>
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
				status:0,
				pageNo:1,
				pageSize:10,
				total: 0,
				containerNo:'',
				containerList:[],
				listType:'taskImHis',
				rfidType:'TP,SJ'
			}
		},
		
		watch: {
			containerNo: {
				handler(val) {
					this.refreshList()
					this.getContainerList();
				}
			},
		},
		onLoad(){
			this.refreshList()
			this.getContainerList();
		},
		onShow(){
				this.$store.commit("SET_RFID_TYPE",this.rfidType)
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
		onPullDownRefresh(){
			this.pageNo = 1
			this.total = 0
			this.containerList = []
			this.getContainerList();
		},
		onReachBottom(){
			if(this.containerList.length < this.total){
				this.pageNo++
				this.getContainerList();
			}
		},
		methods: {
			registerBroa() { // 仓位
				console.log("获取焦点")
			},
			destroyBroa() {
				console.log("失去焦点")
			},
			getContainerList(){
				uni.showLoading({
					title:'加载中....'
				})
			    this.$http.get('/base/pdaGapi/getList',{
			  	params:{
			  		listType:this.listType,
					query02:this.containerNo,
					pageSize:this.pageSize,
					pageNo:this.pageNo
			  	}
			  }).then(res => {
				  uni.hideLoading()
			  		if (res.data.success) {
						uni.stopPullDownRefresh()
						this.total = res.data.result.total
						let arr = res.data.result.records
						this.containerList = this.containerList.concat(arr)
			  		} else {
			  			tip.alert('操作失败', 'error')
			  		}
			  	})
			},
			refreshList(){
				this.pageNo = 1
				this.total = 0
				this.containerList = []
			},
			confirmContainer:debounce(function(){
			},1000),
			goDelivery(item,index){
				let dataId = item.id
				if(item.query07 == 'faliao'){
					dataId = item.query08
				}
				let obj = {
					dataType: 'print_'+ item.query07,
					dataId: dataId,
					materialCode: item.query01,
					materialName: item.query02,
					containerType: '',
					returnPage:'',
				}
				this.printStr = JSON.stringify(obj)
				console.log(obj.dataType,'alalal')
				uni.navigateTo({
					url:'/pages/print/myprint1?printStr='+this.printStr
				})
			},
			getScanId(id, newRssi) {
				if (id) {
					this.containerNo = id;
				}
			},
			goBack(){
				uni.navigateBack(1)
			}
			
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
	.task-box1 {
		display: flex;
		justify-content: space-around;
		font-size: 40rpx;
		background-color: #FFFFFF;
		position: relative;
		top: -250rpx;
		height: 140rpx;
		padding-top: 50rpx;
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
		.details1{
			background-color: #eaeaea;
			width: 710rpx;
			margin-top: -10rpx;
			padding-top: 40rpx;
			padding-left: 20rpx;
			margin-left: 20rpx;
			border-radius: 20rpx;
			margin-bottom: 40rpx;
		}
		.top-detail{
			display: flex;
			padding-left: 9rpx;
			font-size: 28rpx;
			font-weight: bold;
			position: relative;
		}
		.task-types1{
			width: 128rpx;
			height: 47rpx;
			border-style: solid;
			border-width: 1px;
			text-align: center;
			border-radius: 10rpx;
			color: #FFFFFF;
			margin-right: 10rpx;
			background-color: #00A7F6;
		}
		.abno-reportr{
			padding-top: 2px;
			color: #FF0000;
			font-weight: bold;
			position: absolute;
			right: 30rpx;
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
