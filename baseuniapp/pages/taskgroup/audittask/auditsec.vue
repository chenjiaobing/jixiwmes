<template>
	<view class="task-wrapper">
		<view class="JH-container">
			<view class="JH-text">
				稽核数量
			</view>
			<input type="text" v-model="checkNum" class="small-input"/>
		</view>
		<view class="JH-container">
			<view class="JH-des">
				稽核描述
			</view>
			<textarea type="textarea" v-model="checkDes"  class="big-input" style="word-break:break-all"/>
		</view>
		<view class="deal-box">
			<view class="deal-way" :class="showStatus == 1 && flag == index ? 'color-yellow' : 'color-blue'"
			 v-for="(deal,index) in dealWays" :key="index" @tap="getDesInfo(dealWays,deal,index,showStatus)">
				{{deal.recheckDesc}}
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="auditFlow"></taskmodule>
		</view>
		<button class="confirm-btn" @tap="submit" :disabled="butTj">
			提交
		</button>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				item:{},
				checkNum:'',
				checkDes:'',
				dealWays:[],
				desInfo:'',
				showStatus:0,
				butTj: false,
				flag:-1,
				auditFlow: [
					{
						status: 2,
						title: '核对稽核内容',
					  },
					{
						status: 3,
						title: '选择错误/正确',
					},
					{
						status: 3,
						title: '选择正确直接提交并上传图片，选择错误时请输入稽核数量，稽核描述及稽核编码，点击提交后上传图片完成任务',
					},
				],
			}
		},
		onLoad(option){
			this.item = JSON.parse(option.item)
			console.log(this.item,'我是sec拿到的数组')
			this.getDealWays()
		},
		methods: {
			getDealWays(){
				this.$http.get('/ot/otRecheckItem/list',{
					params:{
						taskType:this.item.taskType
					}
				}).then(res => {
						if (res.data.success) {
							console.log(res.data.result.records, '数据')
							this.dealWays = []
							let arr = res.data.result.records
							for (let i = 0; i < arr.length; i++) {
								let item = {
									recheckDesc:arr[i].recheckDesc,
								}
								this.dealWays.push(item)
							}
						} else {
							tip.alert('操作失败', 'error')
						}
					})
			},
			getDesInfo(dealWays,deal,index){
				console.log(deal.recheckDesc,index,'我被点击了')
				this.desInfo = deal.recheckDesc
				this.showStatus = 1
				this.flag = index
			},
			submit(){
				this.butTj = true
				let that = this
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
						  	name: 'file',
						  	success: (uploadFileRes) => {
						  		uni.hideLoading();
						  		let temp = JSON.parse(uploadFileRes.data)
						  		if (temp.success) {
						  			uni.showToast({
						  				title: '上传成功~',
						  				icon: 'none'
						  			})
									this.$http.put('/ot/otRecheckTask/edit',
									{     attr1:temp.message,
									      recheckNo:this.desInfo,
										  recheckSum:this.checkNum,
										  recheckDesc:this.checkDes,
										  id:this.item.id,
										  status:'已完成'
									}).then(res => {
										if(res.data.success){
											this.recheckNo = ''
											this.recheckNo = ''
											setTimeout(function(){
												this.butTj = false
												uni.navigateTo({
													url:'/pages/taskgroup/audittask/auditlist'
												})
											},1500)
										}else{
											this.butTj = false
											uni.showToast({
												title: res.data.message,
												icon: 'none'
											})
										}
									})
						  		} else {
									this.butTj = false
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
  .JH-container{
	  margin-top: 30rpx;
	  display: flex;
	  justify-content: space-between;
  }
  .small-input{
	  height: 60rpx;
	  width: 446rpx;
	  border: 1px solid rgba(187, 187, 187, 100);
  }
  .JH-des{
	  padding-top: 100rpx;
  }
  .big-input{
	  height: 280rpx;
	  width: 446rpx;
	  border: 1px solid rgba(187, 187, 187, 100);
  }
 .remark{
	 font-size: 28rpx;
	 margin-top: 30rpx;
 }
 .deal-box{
	 width: 695rpx;
	 margin-top: 30rpx;
	 font-size: 28rpx;
	 display: flex;
	 justify-content: space-around;
 }
 .deal-way{
	 width: 200rpx;
	 height: 88rpx;
	 line-height: 88rpx;
	 text-align: center;
	 background-color: rgba(40, 138, 247, 100);
	 color: rgba(255, 255, 255, 100);
	 border-radius: 28rpx;
 }
 .color-blue{
 	background-color: rgba(40, 138, 247, 100);
 }
 .color-yellow{
 	background-color: #F37B1D;
 }
</style>
