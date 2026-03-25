<template>
	<view class="task-wrapper">
	  <view class="task-top-info">
		 <view class="info-detail">
			单号：<text>{{item.taskNo}}</text>
		</view>
		<view class="info-detail">
			<view class="title">
				维修设备：
			</view>
			<view class="macBox">
				<button class="btn" @click="goChoose(item.id)" v-show="!item.macName">选择设备</button>
				<text v-show="item.macName">{{item.macName}}</text>
			</view>
			
		</view>
		<view class="info-detail">
			设备编码：<text>{{item.macNo}}</text>
		</view>
	</view>
		<view class="btn-box" v-if="status == 0" >
			<button type="default" @tap="goNgRea(item1,index)" 
			v-for="(item1,index) in ngReasonNo" :key="index">
			{{item1}}
			</button>
		</view>
		<view class="repair-box" v-if="status == 1">
           <view class="ng-des">
           	{{ngDes}}
           </view>
		</view>
		<view class="repair-content" v-if="status == 2">
			<view class="repair-amount">
				<view class="repair-con">
					请输入维修费用
				</view>
				<input type="text"v-model="repairPay" />
			</view>
			<view class="repair-amount">
				<view class="repair-con">
					请输入维修内容
				</view>
				<textarea type="text" v-model="repairContent" class="sec-input"/>
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="macRepairFlow"></taskmodule>
		</view>
		<view class="confirm-btn" v-if="status == 1" @tap="getRepairItem()">
			确定
		</view>
		<view class="confirm-btn" v-if="status == 2" @tap="addRepairInfo()">
			完成并拍照
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import {
		UPLOADPATH,ACCESS_TOKEN
	} from "@/common/util/constants"
	import {debounce} from '@/common/util/tools.js';
	export default {
		data() {
			return {
				macName: '',
				macNo: '',
				item:{},
				status:0,
				flag:0,
				ngReasonNo:[],
				ngReasonDes:[],
				ngDes:'',
				repairPay:'',
				repairContent:'',
				linkNo:'',
				macRepairFlow: [
					   {
						status: 2,
						title: '点击故障原因编码，带出故障原因描述',
					   },
					   {
						status: 3,
						title: '点击确定后输入维修费用及维修内容，完成后提交并拍照',
					   }
				],
				index:0
			}
		},
		onLoad(option){
			this.item = JSON.parse(option.item)
			this.ngReasonNo = this.item.macNgNo.split(",")
			this.ngReasonDes = this.item.macNgDesc.split(",")
		},
		methods: {
			goChoose(id) {
				uni.navigateTo({
					url: '/pages/taskgroup/repairtask/chooseRepair'
				})
				
			},
			getChoose(e) {
				if(e) {
					this.item.macName = e.macName
					this.item.macNo = e.macNo
					console.log(e,128)
				}
			},
			getFirstCheckProcess(){
				this.macRepairFlow =  [
					{
						status: 2,
						title: '点击故障原因编码，带出故障原因描述',
					},
					{
						status: 3,
						title: '点击确定后输入维修费用及维修内容，完成后提交并拍照',
					}
				]
			},
			changeFlowStatus: debounce(function(index){
				this.macRepairFlow[index].status = 1
				this.macRepairFlow[index+1].status = 2
			    },1000),
			goNgRea(item1,index){
				// console.log(index,'我是索引')
				this.flag = index
				this.status = 1
				this.ngDes = this.ngReasonDes[index]
				this.linkNo = item1
			},
			getRepairItem(){
				this.status = 2
				this.changeFlowStatus(0)
			},
			addRepairInfo(){
				let baseUrl = uni.getStorageSync('baseIp')
				uni.chooseImage({
					  count: 5,
					  sizeType: ['original', 'compressed'],
					  sourceType: ['camera','album'], //这要注意，camera打开拍照，album是打开手机相册
					  success: (res)=> {
						  uni.showLoading({
						  	title: "上传中...",
						  	mask: true
						  })
						  uni.uploadFile({
						  	url: baseUrl + '/sys/common/upload',
						  	filePath: res.tempFilePaths[0],
							formData: {
									// linkNo:this.item.linkNo,
									linkNo:this.linkNo,
									linkType:this.item.linkType,
									linkLineItemNo:this.item.linkLineItemNo,
								    biz: UPLOADPATH
							},
						  	name: 'file',
						  	success: (uploadFileRes) => {
						  		uni.hideLoading();
						  		let temp = JSON.parse(uploadFileRes.data)
						  		if (temp.success) {
						  			uni.showToast({
						  				title: '上传成功~',
						  				icon: 'none'
						  			})
									this.$http.post('/ot/otMacTaskOper/complete',
									{       taskNo:this.item.taskNo,
									        taskType:this.item.taskType,
											itemTaskNo:this.item.itemTaskNo,
											itemTaskType:this.item.itemTaskType,
											itemTypeCost:this.repairPay,
											remark:this.repairContent,
											attr1:temp.message,
									        attr2:this.item.macNo,
											attr3:this.item.macName,
									}).then(res => {
										if(res.data.success){
											this.repairPay = ''
											this.repairContent = ''
											this.status = 0
											this.ngReasonNo.splice(this.flag,1)
											this.ngReasonDes.splice(this.flag,1)
											if(!this.ngReasonNo || this.ngReasonNo.length == 0){
												// setTimeout(function(){
													// uni.switchTab({
													// 	url:'/pages/taskgroup/my/center'
													// })
													this.$Router.replaceAll({name:'center'})
													
												// },1500)
											}
										}
									})
						  		} else {
						  			uni.showToast({
						  				title: '上传失败~',
						  				icon: 'none'
						  			})
						  		}
						  	}
						  })
						  
					  }
				});
			}
		}
	}
</script>

<style lang="less" scoped>
	.task-top-info {
		.info-detail:nth-child(2) {
			display: flex;
			justify-content: space-between;
			.btn {
				height: 55rpx;
				text-align: center;
				line-height: 55rpx;
				font-size: 26rpx;
				background-color: #288af7;
				color: #fff;
				border: none;
			}
		}
	}
	.btn-box{
		border: 1px solid rgba(187, 187, 187, 100);
		width: 695rpx;
		height: 300rpx;
		overflow-y: auto;
		margin-top: 30rpx;
		display: flex;
		justify-content: space-between;
		flex-shrink: 0;
		flex-wrap: wrap;
		button{
			width: 200rpx;
			height: 90rpx;
			text-align: center;
			margin-top: 20rpx;
			color: rgba(255, 255, 255, 100);
			background-color: #FF9700
		}
	}
	.repair-box{
		width: 695rpx;
		height: 300rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
	}
	.ng-des{
		margin-top: 20rpx;
		margin-left: 20rpx;
	}
	.repair-content{
		 width: 695rpx;
		 height: 270rpx;
		 border: 1px solid rgba(187, 187, 187, 100);
		 margin-top: 30rpx;
	}
	.repair-amount{
		 display: flex;
		 justify-content: space-around;
		 margin-top: 10rpx;
	
	input{
		 width: 340rpx;
		 height: 76rpx;
		 border: 1px solid rgba(187, 187, 187, 100);
	}
	.sec-input{
		 height: 142rpx;
		 width: 340rpx;
		 font-size: 28rpx;
		 border: 1px solid rgba(187, 187, 187, 100);
	}
	}
	
	.repair-con{
		 margin-top: 20rpx;
	}
</style>
