<template>
	<view class="box" :style="$store.state.skin">
		<title-bar :title="$t('移库')">
			<template slot="right">
				<view class="" style="font-size: 12px;" @click="YKclick">
					{{$t('新建任务')}}
					<!-- <moreFunction ref="moreFunction" :option="option" @click="goPage" :showList="showList"/> -->
				</view>
			</template>
		</title-bar>
		<view class="searcher">
			<search v-model="value" :placeholder="$t('请输入或扫描托码')" @confirm="getDetails(1)" :isFocus="focus" @close="clear" ></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :data="item" :key="index" :title="item.query08" :hasBtn="true" :btnTitle="$t('完成')" @click="checkByStackNo(item)" >
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' :isInteger='v.isInteger'/>
				</template>
			</detailCard>
			
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
		
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		
		data() {
			return {
				focus: true,
				title: '',
				queryCondition: {},
				value: '',
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:1, // 总页数
				status: 'more',
				taskYiku:{},
				tarStackNo: '',
				binNo:'',
				mbnum: 0,
				data:[],
				Domlist:[{
					text:this.$t('货品编码'),
					key:'goodsNo',
					type:'text'
				},{
					text:this.$t('货品名称'),
					key:'goodsName',
					type:'text'
				},{
					text:this.$t('源库位'),
					key:'sourceStorage',
					type:'text'
				},{
					text:this.$t('源数量'),
					key:'taskNum',
					type:'text'
				},{
					text:this.$t('单位'),
					key:'taskUnit',
					type:'text'
				},{
					text:this.$t('托码'),
					key:'stackNo',
					type:'text'
				},{
					text:this.$t('移动数量'),
					key:'completeNum',
					type:'inputNumber',
					isInteger:true
				}
				,{
					text:this.$t('盛具'),
					key:'tarStackNo',
					type:'input'
				},{
					text:this.$t('目标储位'),
					key:'tarStorage',
					type:'input'
				},
				]
			}
		},
		
		onShow() {
			this.getDetails(1)
			console.log(this.queryCondition,86)
		},
		methods:{
			checkByStackNo(item) {
				this.taskYiku = item
				// if(!this.taskYiku.tarStackNo) return uni.showToast({title:this.$t('请扫描/输入盛具'), icon:'none'})
				if(!this.taskYiku.tarStorage) return uni.showToast({title:this.$t('请扫描/输入目标储位'), icon:'none'})
				let param = {
					params: {
						stackNo: this.taskYiku.tarStackNo
					}
				}
				uni.showLoading({title:this.$t('请稍后'),mask: true});
				this.$http.get('/base/pdaGapi/checkByStackNo',param).then(res => {
					if(res.data.success){
						this.updateTaskYiku()
					}else{
						this.taskYiku.tarStackNo = ''
						uni.showToast({title:res.data.message, icon:'none'})
					}
				})
			},
			updateTaskYiku(){
				let that = this
				this.$http.post('/busi/busiTaskYiku/updateTaskYiku',this.taskYiku).then(res => {
				if(res.data.success){
					that.fulfilYiku()
				}else{
					uni.showToast({title: res.data.message, icon:'none'})
				}
				})
			},
			
			fulfilYiku() {
				let that = this
				if(this.taskYiku.tarStorage) {
					this.$http.post('/busi/busiTaskYiku/fulfilYiku',this.taskYiku).then(res => {
						if(res.data.success){
							uni.showToast({title:this.$t('保存成功'), icon:'none'})
							this.queryCondition = {}
							this.value = ''
							that.getDetails(1)
						}else{
							that.taskYiku.tarStorage = ''
							uni.showToast({title:res.data.message, icon:'none'})
						}
					})	
				}
			},	
			// getTaskYikuList() {
			//   this.$http.get('/busi/busiTaskYiku/getWwcList', {
			// 	  params:{
			// 		  taskNo:this.taskYiku.taskNo
			// 	  }
			//  }).then(res => {
			//  	if (res.data.success) {
			//  		console.log(res.data.result, '数据')
			//  		let arr = res.data.result
			// 		if(arr && arr.length > 0){
			// 			this.taskYiku = arr[0]
			// 			this.data = arr
			// 			// this.checkByStackNo()
			// 		}else{
			// 			this.getTaskYikuList1()
			// 		}
			//  	} else {
			// 		uni.showToast({title: '操作失败', icon: 'none'})
			//  	}
			//  })
			// },
			
			
			// getTaskYikuList1() {
			//   this.$http.get('/busi/busiTaskYiku/getWwcList1', {
			//  }).then(res => {
			//  	if (res.data.success) {
			//  		console.log(res.data.result, '数据')
			//  		let arr = res.data.result
			// 		if(arr && arr.length > 0){
			// 			uni.showToast({title: '移库任务已收取完', icon: 'none'})
			// 		}else{
			// 			uni.showToast({title: '移库任务已完成', icon: 'none'})
			// 		}
			//  	} else {
			// 		uni.showToast({title: '操作失败', icon: 'none'})
			//  	}
			//  })
			// },
			
			YKclick() {
				uni.navigateTo({
					url:'/pages/newPro/moving/addMovingTask'
				})
			},
			
			// checkStoreIsExist(item) {
			// 	let param = {
			// 		params: {
			// 			taskId:item.id,
			// 			stackNo: item.stackNo
			// 		}
			// 	}
			// 	this.$http.get('/base/pdaGapi/checkStoreIsExist',param).then(res => {
			// 		if(res.data.success){
			// 			this.taskYiku = res.data.result
			// 			// this.getTaskYikuList()
			// 			// uni.navigateTo({
			// 			// 	url: '/pages/newPro/moving/movingDetail?taskYiku=' + JSON.stringify(this.taskYiku)
			// 			// })
			// 		}else{
			// 			uni.showToast({title: res.data.message, icon: 'none' })
			// 		}
			// 	})
			// },
			
			
			
			
			getDetails(){
			  this.$http.get('/busi/busiTaskYiku/getWwcList2', {
				  params:{
					  stackNo: this.value,
					  taskType: 'styiku',
					  taskStatus: 'wwc',
					  ...this.queryCondition
				  }
			 }).then(res => {
			 	if (res.data.success) {
			 		this.data = []
					// let data = res.data.result
					// data.map((item,index) => {
					// 	item.mbnum = this.mbnum
					// })
			 	// 	this.data = data
					this.data = res.data.result
					console.log(this.data,224)
	                
			 	} else {
					uni.showToast({ title: this.$t('操作失败'), icon: 'none' })
			 	}
			 })
			},
			clear(e) {
				this.data = []
				this.value = e
				this.queryCondition = {}
				this.getDetails(1)
			},
			scrollLower() {
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
			},
			
		}

	}
</script>

<style lang="less" scoped>
	.box {
		width: 100%;
		height:100vh;
		display: flex;
		flex-direction: column;
		.title {
			width: 50%;
			height: 50rpx;
			font-size: 35rpx;
			text-align: center;
			margin-bottom: 20rpx;
			// background-color: pink;
		}
		.pageList {
			overflow: hidden;
			flex: 1;
		}
		
	}
</style>
