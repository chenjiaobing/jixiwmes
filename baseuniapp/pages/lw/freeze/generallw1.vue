<template>
	<view class="box" :style="$store.state.skin">
		<!--  @click="clickOthers" -->
		<titleBar :title="title">
			<template slot="right">
				<view class="" style="font-size: 12px;" @click="Reporting">
					{{$t('异常上报')}}
				</view>
			</template>
		</titleBar>
		<search v-model="query02" :placeholder="searchUrl[0]" :isFocus="focus" @confirm="loadData(1,2)" @close="clear" v-if="searchUrl.length>=1"></search>
		<search v-model="query03" :placeholder="searchUrl[1]" :isFocus="focus" @confirm="loadData(1,1)" @close="clear" v-if="searchUrl.length>=2"></search>
		<search v-model="query04" :placeholder="searchUrl[2]" :isFocus="focus" @confirm="loadData(1,1)" @close="clear" v-if="searchUrl.length>=3"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard :data="item" v-for="(item,index) in data" :key="item.query01+index" >
				<template slot="content">
					<ArrangeText v-for="(v,i) in contentUrl" :key="v.key" :type="v.type" :title="v.text" :item='v'
						v-model="item[v.key]" fontSize='14' :color='v.color' :isInteger='v.isInteger'>
					</ArrangeText>
					<!-- <view class="input row">
						<view class="title">{{$t('产品耗材')}}</view>
						<view class="inputBox" @click="bindPicker(item)">
							<picker @change="(e)=>bindPickerChange(e,index)" :value="index2" :range="array" class="picker">
								<view class="uni-input">{{item['query29']}}</view>
							</picker>
						</view>
					</view> -->
				</template>
				<template slot="btn">
					<view class="btnCon">
						<button :disabled="buttonFlag" class="" @click="LHclick(item,items)" v-for="(items,i) in buttonUrl">{{items}}</button>
					</view>
				</template>
			</detailCard>
		</scroll-view>
		<scroll-view scroll-y="true" class="pageList1" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard :data="item" v-for="(item,index) in data1" :key="item.id+index" >
				<template slot="content">
					<ArrangeText v-for="(v,i) in contentUrl1" :key="v.key" :type="v.type" :title="v.text" :item='v'
						v-model="item[v.key]" fontSize='14' :color='v.color' :isInteger='v.isInteger'>
					</ArrangeText>
				</template>
			<uni-load-more :status="status"></uni-load-more>
			</detailCard>
		</scroll-view>
		<model ref='uniModel'></model>
		<print2 ref='prints2'></print2>
		<scan></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import scan from '@/components/scan.vue';
	import {
		USER_INFO
	} from "@/common/util/constants"
	import print2 from '@/pages/print/myprint2.vue';

	
	export default {
		components: { print2,scan},
		data() {
			return {
				urlParam:{},
				searchUrl:[],
				buttonUrl:[],
				contentUrl:[],
				contentUrl1:[{key:'query02',text:'物料件号',type:'text'}
				,{key:'query03',text:'物料名称',type:'text'}
				,{key:'query04',text:'供应商编码',type:'text'}
				,{key:'query05',text:'供应商名称',type:'text'}
				,{key:'query06',text:'每箱数量',type:'text'}
				,{key:'query07',text:'箱号',type:'text'}],
				inputUrl:[],
				saveBoxNums:[],
				title:'',
				query02:'',
				query03:'',
				query04:'',
				tarStorage:'',
				focus:true,
				buttonFlag:false,
				params: {
					pageNo:1,
					pageSize:10
				},
				allNum:1, // 总页数
				status: 'more',
				data:[{query01:0,query02:'',query03:'',query04:0}],
				data1:[],
				binNoKey:'',
			};

		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		onLoad: function(options) {
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
			this.urlParam = {}
			this.urlParam = options
			this.title = this.urlParam.title
			if(this.urlParam.search){
				this.searchUrl = this.urlParam.search.split(',')
			}
			if(this.urlParam.button){
				this.buttonUrl = this.urlParam.button.split(',')
			}
			if(this.urlParam.input){
				this.inputUrl = this.urlParam.input.split(',')
			}
			let initContent = this.urlParam.content.split(',')
			if (initContent.length>0) {
				initContent.map((v,i)=>{
					let key = 'query0'+Number(i+1);
					this.contentUrl.push({
						text:v,
						key: key,
						type:'text'
					})
					if(v.indexOf('扫描库位') != -1 || v.indexOf('扫描仓位') != -1){
						this.binNoKey = key
					}
				})
			this.contentUrl.map(e => {
				this.inputUrl.map(v=>{
					if (v == e.text) {
						e.type = 'input'
					}
				})
			});
			}
			console.log(this.contentUrl,'contentUrl');
			console.log(this.urlParam,this.searchUrl.length);
		},
		methods: {
			getScanId(id, newRssi) {
				if (id) {
					if(this.searchUrl.length > 0 && this.searchUrl[0].indexOf('仓位') != -1){
						this.query02 = id
						this.loadData(1,1)
					}
					if(this.searchUrl.length > 1 && this.searchUrl[1].indexOf('仓位') != -1){
						this.query03 = id
						this.loadData(1,2)
					}
					if(this.searchUrl.length > 2 && this.searchUrl[2].indexOf('仓位') != -1){
						this.query04 = id
						this.loadData(1,3)
					}
					this.data[0][this.binNoKey] = id
				}
			},
			bindPicker(e){
				let data = {
					params: {
						longs:e.query23,
						widths:e.query24,
						heighs:e.query25,
					}
				}
				this.$http.get('/busi/busiTaskIm/getTaskConsumable', data).then(res => {
						console.log(res.data.result);
						let arr = []
					res.data.result.map((item,index)=>{
						arr.push(item.containerType)
					})
					this.array = arr
				})
			},
			bindPickerChange: function(e,index) {
				this.index2 = e.detail.value
				this.$set(this.data[index],'query29',this.array[this.index2])
			},
			clickInput(e){
				console.log(e)
				this.$refs.popup3.open()
			},

			cancel2(){
				this.FileItemObj = {}
				this.FileUrl = []
				this.$refs.popup2.close()
			},
			save() {
				let that = this
				if (this.data.length > 0) {
					this.$refs.uniModel.open({
						title: this.$t('提示'),
						content: this.$t('任务还未全部完成，是否上传理货信息'),
						success(e) {
							let data = {
								params: {
									imNo: that.orderId,
									type: 'zclh'
								}
							}
							that.$http.get('/busi/busiTaskIm/getImNoLihuo', data).then(res => {
								if(res.data.success){
									that.goodsLsit = res.data.result
									that.$refs.popup.open()
								}else{
									uni.showToast({ title: that.$t('任务未全部完成，请稍后重试'), icon: 'none' })
								}
							})
						}
					})
				} else {
					let data = {
						params: {
							imNo: that.orderId,
							type: 'zclh'
						}
					}
					that.$http.get('/busi/busiTaskIm/getImNoLihuo', data).then(res => {
						if(res.data.success){
							that.goodsLsit = res.data.result
							that.$refs.popup.open()
						}else{
							uni.showToast({ title: this.$t('任务未全部完成，请稍后重试'), icon: 'none' })
						}
					})
				}
			},
			// 异常上报
			Reporting() {
				let path = this.$router.history.current.path
				let query = this.$router.history.current.query
				if (query) {
					query = JSON.stringify(query)
				}
				uni.navigateTo({
					url: `/pages/newPro/reportAbnormal/reportAbnormal?path=${path}&query=${query}`
				});
			},
			// 文件回传

			// 清空输入框
			clear(e) {
				this.query02 = ''
			},
			// 获取列表数据
			loadData(e,v) {
				if(!this.query02){
					return;
				}
				// if(e == 1){this.params.pageNo=1; this.data = [] }
				let data = {
					params:{
						listType:this.urlParam.listType,
						query02:this.query02,
						query03:this.query03,
						query04:this.query04,
						...this.params
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						// this.allNum = res.data.result.pages
						// this.data = [...this.data, ...res.data.result.records]
						let arr = res.data.result.records;
						if(arr != null && arr.length > 0){
							for(let i = 0; i < arr.length; i++){
								if(this.saveBoxNums.indexOf(arr[i].query07) == -1){
									this.saveBoxNums.push(arr[i].query07)
									if(!this.tarStorage){
										this.tarStorage = arr[i].query01
									}
									this.data[0].query01 = ++this.data[0].query01
									this.data[0].query04 = this.data[0].query04 + new Number(arr[i].query06)
									this.data[0].query02 = this.tarStorage
									this.data[0].query27 = this.saveBoxNums.join(",")
									if(v == 1){
										this.music.success()
									}
									this.data1.push(arr[i])
								}
							}
						}else{
							if(v == 1){
								this.music.error()
							}
							uni.showToast({title: '箱号不存在!',icon: 'none'})
						}
						this.status = "noMore"
						if (v == '2') {
						this.query02 = ''
						this.focus = false
						this.$nextTick(function(){
						this.focus = true
						})
				}
						// if(res.data.result.records.length > 0 && this.storageCodevalue && this.stackNoValue){
						// 	this.storageCodevalue = ''
						// 	this.stackNoValue = ''
						// 	this.myclick(res.data.result.records[0])
						// }
					}else{
						if(v == 1){
							this.music.error()
						}
					}
				})
			},
			LHclick(e,i) {
				if(this.saveBoxNums == null || this.saveBoxNums.length == 0){
					uni.showToast({title: '请扫描箱号!',icon: 'none'})
					return
				}
				
				this.buttonFlag = true
				let params= {
					...e,
					query30:i,
					listType:this.urlParam.listType,
				}
				uni.showLoading({ title: '加载中',mask:true})
				this.$http.post(`/base/lwpdaPapi/postdata`, params).then(res => {
					uni.hideLoading()
					uni.showToast({title: res.data.message,icon: 'none'})
					this.refreshData()
					
					if (res.data.success) {
						if (res.data.message == 'print') {
							this.$refs.prints2.printText(res.data.result)
						}
					}
					this.buttonFlag = false
				})
			},
			refreshData(){
				this.data = [{query01:0,query02:'',query03:'',query04:0}]
				this.saveBoxNums = []
				this.tarStorage = ''
				this.query02 = ''
				this.data1 = []
			},
			cancel() {
				this.$refs.popup.close()
			},
			success() { // 确定
				let that = this;
				this.getimnoupdate()
			},
			getimnoupdate() {
				let busiImInfoList = []
				this.goodsLsit.map((item,index)=>{
					busiImInfoList.push({
						quantity:item.taskNum + item.ngNum, // 理货数量
						quantityGood:item.taskNum, // 良品数量
						quantityDefective:item.ngNum, // 不良品数量
						materialName:item.materialName, // 商品名称
						productionTime:item.imBatchNo,
						batchNo:item.produceBatchNo,
						materialCode:item.materialCode, // 物料件号
					})
				})
				let data2 = {
					imNO: this.orderId,
					tallyWayQf: "正常理货",
					baseGoods:busiImInfoList,
					taskType: 'naru',	
					remark:this.attr1,
				}
				
				uni.showLoading({title:"加载中"})
				this.$http.post(`/busi/busiTaskIm/getimnoupdate`, data2).then(res => {
					uni.showToast({title: res.data.message,icon: 'none'})
					if (res.data.success) {
						this.cancel()
						this.loadData(1)
						uni.redirectTo({
							//关闭当前页面，跳转到应用内的某个页面。
							url: '/pages/newPro/tally/tally'
						});
						// this.music.success()
						// uni.showModal({
						// 	title: '上架提示',
						// 	content: `${this.orderId}`,
						// 	// 确认按钮的文字自定义
						// 	confirmText: "确定",
						// 	confirmColor:'blue',
						// 	showCancel:false,
						// 	success: function(res) {
						// 	if (res.confirm) {
						// 			uni.redirectTo({
						// 				//关闭当前页面，跳转到应用内的某个页面。
						// 				url: '/pages/newPro/tally/tally'
						// 			});
						// 		// 执行确认后的操作
						// 		}
						// 	}
						// })
					}
				})
			},
			// 保存
			myclick(e, fileurl) {
				let data = {
					params: {
						imNo: e.query12,
						stackNo: e.query17,
					}
				}
				e = {
					...e,
					query05:e.query40,
					listType: 'lihuo',
					userNo: this.userList.username
				}
				uni.showLoading({title: this.$t('请稍后'),mask: true});
				this.$http.get('/base/pdaGapi/checkByStackNoOrSave', data).then(res => {
					if (res.data.success) {
						this.$http.post('/base/pdaPapi/postdata2', e).then(v => {
							uni.showToast({
								title: v.data.message,
								icon: 'none'
							})
							if (v.data.success) {
								if (!fileurl) {
									this.cancel()
									this.loadData(1)
								} else {
									// this.getimnoupdate(e, fileurl)
								}
							}
						})
					} else {
						uni.showToast({
							title: res.data.message + this.$t('/以AA开头'),
							icon: 'none'
						})
					}
				})
			},
			// 分页
			scrollLower() {
				console.log(123123)
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				this.params.pageNo++
				this.loadData(2)
			},

		}

	}
</script>

<style lang="less" scoped>
	.box {
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;
		padding-bottom: 10rpx;

		.detailCard {
			height: 220rpx;
			overflow: hidden;
			transition: all ease-in-out 0.5s;
		}

		.iconfont {
			font-size: 50rpx;
		}

		.pageList {
			overflow: hidden;
			flex: 0.5;
			.btn {
				// margin-top: 400rpx;
				position: fixed;
				bottom: 15rpx;
				left: 50%;
				transform: translateX(-50%);
				width: 80%;
				margin: 0 auto;
			}
		}
		.pageList1 {
			overflow: hidden;
			flex: 1;
			.btn {
				// margin-top: 400rpx;
				position: fixed;
				bottom: 15rpx;
				left: 50%;
				transform: translateX(-50%);
				width: 80%;
				margin: 0 auto;
			}
		}

		.wx-login-box {
			width: 100%;
			position: fixed;
			top: 0;
			left: 0;
			height: 100%;
			background-color: rgba(0, 0, 0, 0.6);
			z-index: 1000;
			
			.conten2 {
				width: 90%;
				background-color: #fff;
				z-index: 1;
				display: flex;
				flex-direction: column;
				position: absolute;
				top: 50%;
				left: 50%;
				transf orm: translate(-50%, -50%);
				border-radius: 14upx;
				height: 900rpx;
				
				.titl {
					width: 100%;
					height: 110rpx;
					font-size: 35rpx;
					padding: 0 5%;
					color: black;
					text-align: center;
					line-height: 110rpx;
				}

				.text {
					width: 100%;
					font-size: 32rpx;
					color: black;
					padding: 0 5%;
				}

				.btn-box {
					width: 100%;
					height: 90rpx;
					display: flex;
					border-top: 2rpx solid #d5d5d6;
					.cancel {
						width: 50%;
						height: 100%;
						font-size: 40rpx;
						color: #999;
						text-align: center;
						line-height: 89rpx;
						border-right: 2rpx solid #d5d5d6;
					}
					.confirm {
						width: 50%;
						height: 100%;
						font-size: 40rpx;
						color: var(--primary-color);
						text-align: center;
						line-height: 99rpx;
					}
				}
			}
			.conten3{
				width: 90%;
				background-color: #fff;
				z-index: 1;
				display: flex;
				flex-direction: column;
				position: absolute;
				top: 50%;
				left: 50%;
				transf orm: translate(-50%, -50%);
				border-radius: 14upx;
				min-height: 400rpx;
				
				.titl {
					width: 100%;
					height: 110rpx;
					font-size: 35rpx;
					padding: 0 5%;
					color: black;
					text-align: center;
					line-height: 110rpx;
				}
				
				.text {
					width: 100%;
					font-size: 32rpx;
					color: black;
					padding: 0 5%;
				}
				
				.btn-box {
					width: 100%;
					height: 90rpx;
					display: flex;
					border-top: 2rpx solid #d5d5d6;
					.cancel {
						width: 50%;
						height: 100%;
						font-size: 40rpx;
						color: #999;
						text-align: center;
						line-height: 89rpx;
						border-right: 2rpx solid #d5d5d6;
					}
					.confirm {
						width: 50%;
						height: 100%;
						font-size: 40rpx;
						color: var(--primary-color);
						text-align: center;
						line-height: 99rpx;
					}
				}
			}
			table{
				width: 100%;
				tr{
					height: 50rpx;
				}
			}
		}
		.show-box-bg2{
			.conten2 {
				padding: 10rpx;
				padding-bottom: 100rpx;
			}
		}
		.swiper{
			height: 75%;
		}
		.btnCon{
			width: 100%;
			display: flex;
			align-items: center;
			justify-content: space-around;
			button{
				width: 45%;
				height: 70rpx;
				background-color: var(--primary-color);
				font-size: 32rpx;
				text-align: center;
				line-height: 70rpx;
				color: #fff;
				border-radius: 20rpx;
				&:first-child{
					background-color: #3e5f7d;
				}
			}
		}
		

	}
	.submitForm{
		.btn{
			width: 90%;
			margin: 0 auto;
		}
	}
	.btn-box2{
		position: absolute;
		bottom: 0;
		width: 100%;
		height: 50rpx;
		text-align: center;
	}
	.table{
		width: 100%;
		display: flex;
		align-content: center;
		view{
			text-align: center;
			font-size: 32rpx;
			height: 50rpx;
			width: 30%;
			&:first-child{
				width: 40%;
			}
		}
	}
	.popupcen{
		width: 100%;
		min-height: 500rpx;
		max-height: 1000rpx;
		border-radius: 40rpx 40rpx 0 0;
		background-color: #fff;
	}
	
	.row {
		width: 100%;
		font-size: 28rpx;
		display: flex;
		align-items: center;
		color: #000;
		justify-content: space-between;
		margin:15rpx 0 ;
		.title {
			text-align:justify;
			text-justify:distribute-all-lines;
			text-align-last:justify;
			width:170rpx;
		}
		.inputBox {
			flex: 1;
			position: relative;
			text-align: right;
			height: 60rpx;
			display: flex;
			align-items: center;
			justify-content: flex-end;
			.picker {
				height: 100%;
				border: 1px solid #ccc;
				width: 60%;
				padding-right: 10px;
				caret-color:#000;
			}
		}
	}
</style>
