<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				点检单号：<text>{{item.checkNo}}</text>
			</view>
			<view class="info-detail">
				点检时间：<text>{{item.createTime}}</text>
			</view>
			<view class="info-detail">
				点检设备：<text>{{item.macNo}}</text>
			</view>
			<view class="border-goods-type" v-if="status == 0">
				<goodstype v-for="(item1,index) in pointCheckItem" :key="index" v-bind="item1"
				 @goCheck='goCheck(item1)'></goodstype>
			</view>
			<view class="isnormal-btn-box" v-if="status == 1">
				<button type="default" class="normal" @tap="normalBtn()">正常</button>
				<button type="default" class="abnormal" @tap="abnormalBtn()">不正常</button>
			</view>
			<view class="common-box" v-if="status == 2">
				<view class="remark-text">
					描述：
				</view>
				<textarea class="spcific-text" v-model="addDes"></textarea>
			</view>
			<view class="border-process">
				<taskmodule :scanProcess="pointCheckProcess"></taskmodule>
			</view>
		</view>
		<view class="confirm-btn" v-if="status == 2" @tap="completeCheck()">
			完成并拍照
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import {debounce} from '@/common/util/tools.js';
	import {
		UPLOADPATH,ACCESS_TOKEN
	} from "@/common/util/constants"
	export default {
		data() {
			return {
				item:{},
				pointCheckItem:[],
				status:0,
                normalOr:'',
				addDes:'',
				id:'',
				pointCheckProcess: [
					{
						status: 2,
						title: '点击点检项目',
					  },
					{
						status: 3,
						title: '选择正常/不正常',
					},
					{
						status: 3,
						title: '输入备注并拍照（无备注可以不输入）',
					},
				],
				index:0
			}
		},
		onLoad(option){
			this.item= JSON.parse(option.item)
			this.getCheckItem()
		},
		methods: {
			getFirstCheckProcess(){
				this.pointCheckProcess =  [
					{
						status: 2,
						title: '点击点检项目',
					  },
					{
						status: 3,
						title: '选择正常/不正常',
					},
					{
						status: 3,
						title: '输入备注并拍照（无备注可以不输入）',
					},
				]
			},
			changeFlowStatus: debounce(function(index){
				// console.log('改变')
				this.pointCheckProcess[index].status = 1
				this.pointCheckProcess[index+1].status = 2
                },1000),
			getCheckItem(){
					this.$http.get('/ot/otInspRecord/queryOtInspRecordSonByMainId',{
						params:{
							id:this.item.id
						}
					}).then(res => {
						if (res.data.success) {
							// console.log(res,'record数据1111')
							this.pointCheckItem = []
							let arr = res.data.result
							for (let i = 0; i < arr.length; i++) {
								let item1 = {
									num: '',
									unit: '',
									name: arr[i].checkItem,
									id: arr[i].id
								}
								this.status = 0
								if(!arr[i].isNormal){
									this.pointCheckItem.push(item1)
								}
							}
							
							if(!this.pointCheckItem || this.pointCheckItem.length == 0){
								console.log('我在这里')
								this.$http.put('/ot/otInspRecord/edit1',{
										id:this.item.id,
										checkStatus:'已点检',
								}).then(res=>{
									if (res.data.success){
										// uni.navigateBack(2)
										// uni.navigateTo({
										// 	url:'/pages/taskgroup/my/center'
										// })
										this.$Router.replaceAll({name:'center'})
									}
								})
							}
						} else {
							tip.alert('操作失败', 'error')
						}
					})
				},
			goCheck(item1){
				this.status++
				console.log(this.status)
				this.id = item1.id
				this.changeFlowStatus(0)
					
			},
			normalBtn(){
				this.normalOr = '正常'
				this.status++
				this.changeFlowStatus(1)
			},
			abnormalBtn(){
				this.normalOr = '不正常'
				this.status++
				this.changeFlowStatus(0)
			},
			completeCheck(){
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
									linkNo:this.id,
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
									this.$http.put('/ot/otInspRecord/editson',
									{
											id:this.id,
											isNormal:this.normalOr,
											descrip:this.addDes,
											checkId:temp.message
									}).then(res => {
										if(res.data.success){
											this.addDes = []
											this.getCheckItem()
											this.getFirstCheckProcess()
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
             },
		}
	}
</script>

<style lang="less" scoped>
	.isnormal-btn-box{
		border: 1px solid rgba(187, 187, 187, 100);
		height: 394rpx;
		margin-top: 30rpx;
	}
	.normal,
	.abnormal{
		width: 640rpx;
		line-height: 124rpx;
		color: rgba(255, 255, 255, 100);
		margin-top: 50rpx;
		border-radius: 24rpx;
		font-size: 40rpx;
		
	}
	.normal{
		background-color: rgba(40, 138, 247, 100);
	}
	.abnormal{
		background-color: rgba(213, 0, 0, 100);
	}
	.common-box{
		height: 394rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
	}
	.remark-text{
		padding: 10rpx 20rpx;
	}
	.spcific-text{
		border: 1px solid rgba(187, 187, 187, 100);
		width: 628rpx;
		height: 262rpx;
		margin-left: 30rpx;
		margin-top: 20rpx;
	}
</style>
