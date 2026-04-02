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
		<search v-model="query02" :placeholder="searchUrl[0]" :isFocus="focus1" @confirm="loadData(1,1)" @close="clear(1)" v-if="searchUrl.length>=1"></search>
		<search v-model="query03" :placeholder="searchUrl[1]" :isFocus="focus2" @confirm="loadData(1,2)" @close="clear(2)" v-if="searchUrl.length>=2"></search>
		<search v-model="query04" :placeholder="searchUrl[2]" :isFocus="focus3" @confirm="loadData(1,3)" @close="clear(3)" v-if="searchUrl.length>=3"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard :data="item" v-for="(item,index) in data" :key="index" >
				<template slot="content">
					<ArrangeText v-for="(v,i) in contentUrl" @confirm="inputIndex++" :key="v.key" :type="v.type" :title="v.text" :item='v'
						v-model="item[v.key]" fontSize='14'  :color='v.color' :isInteger='v.isInteger'  :inputIndex="inputIndex" :inputKey="v.index" :aa="index">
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
						<view class="" @click="LHclick(item,items)" v-for="(items,i) in buttonUrl">{{items}}</view>
					</view>
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>

		<!-- <view class="submitForm">
			<view class="btn">
				<myButton :title="$t('完成理货')" width="100%" @click="save"></myButton>
			</view>
		</view> -->


		<!-- <uni-popup type='center' animation maskClick ref="popup">
			<view class="show-box-bg wx-login-box">
				<view class="conten2">
					<view class="titl">
						{{$t('完成理货')}}
					</view>
						<view class="table tableTitle">
							<view class="">{{$t('条码')}}</view>
							<view class="">{{$t('计划数')}}</view>
							<view class="">{{$t('良品')}}</view>
							<view class="">{{$t('不良品')}}</view>
						</view>
						<scroll-view :scroll-y="true" class="pageList" lower-threshold="30">
							<view class="table"  v-for="(item,index) in goodsLsit" :key="index">
								<view class="">{{item.barCode}}</view>
								<view class="">{{item.completeNum || 0}}</view>
								<view class="">{{item.taskNum || 0}}</view>
								<view class="">{{item.ngNum || 0}}</view>
							</view>
						</scroll-view>
					<view style="width: 90%;margin: 20rpx auto;">
						<ArrangeText type="textArea" :title="$t('理货备注')" v-model="attr1" titleSize='14'/>
					</view>
					<view class="btn-box">
						<view class="cancel" @tap="cancel()">
							{{ textmsg.cancelText }}
						</view>
						<view class="confirm" @tap="success()">
							{{ textmsg.confirmText }}
						</view>
					</view>
				</view>
			</view>
		</uni-popup> -->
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
import { log } from '../../../plugin/uni-simple-router/helpers/warn';


	export default {
		components: { print2,scan},
		data() {
			return {
				inputIndex:-1,
				urlParam:{},
				searchUrl:[],
				buttonUrl:[],
				contentUrl:[],
				inputUrl:[],
				title:'',
				query01:'',
				query02:'',
				query03:'',
				params: {
					pageNo:1,
					pageSize:10
				},
				allNum:1, // 总页数
				status: 'more',
				data:[],
				focus1:true,
				focus2:false,
				focus3:false,
				selectUrl:[],
				selectList:[]
			};

		},
		onLoad: function(options) {
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
			this.urlParam = {}
			this.urlParam = options
			this.loadDictList()
			this.loadData(1)
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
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
				}
			},
			installCont(arr){
				console.log(arr,'installCont22222-------');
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
				if(this.urlParam.select){
					this.selectUrl = this.urlParam.select.split(',')
				}
				let initContent = this.urlParam.content.split(',')
				if (initContent.length>0) {
					this.contentUrl = []
					initContent.map((v,i)=>{
						if (i<9) {
							this.contentUrl.push({
								text:v,
								key:'query0'+Number(i+1),
								type:'text',
								index:'',
							})
						}else{
							this.contentUrl.push({
								text:v,
								key:'query'+Number(i+1),
								type:'text',
								index:'',
							})
						}

					})
					let key = 0;
					for(let i = 0; i < this.contentUrl.length; i++){
						if (this.inputUrl.indexOf(this.contentUrl[i].text) != -1) {
							this.contentUrl[i].type = 'input'
						}
						if (this.selectUrl.indexOf(this.contentUrl[i].text) != -1) {
							this.contentUrl[i].type = 'downSearchInput'
							console.log(arr,'----contentUrl');
							this.contentUrl[i].list = arr
						}
						this.contentUrl[i].index = key;
						key++;
					}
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
				let path = this.$router.history.current.path +'/'+ this.urlParam.listType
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
				if (e == '1') {
					this.query02 = ''

				}else if (e == '2') {
					// this.query03 = ''
				}else if(e == '3'){
					// this.query04 = ''
				}
				this[`focus${e}`] = false;

				this.$nextTick(function(){
					this[`focus${e}`] = true;

				})
				// this.loadData(1)
			},
			// 获取列表数据
			loadDictList(){
				let data = {
					params:{
						listType:this.urlParam.listType + '_' + this.urlParam.listType,
						query02:'有值就行'
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(res.data.success) {
							let arr = res.data.result.records
							for(let i = 0; i < arr.length; i++){
								this.selectList.push(arr[i].query01)
							}
							console.log(arr,'loadDictList');
							this.installCont(this.selectList)
						}
					})
			},
			loadData(e,v) {
				this.installCont(this.selectList)
				if(e == 1){this.params.pageNo=1; this.data = [] }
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
						this.allNum = res.data.result.pages
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"
						if(v){
							this.music.success()
						}
						//光标再第一个框并且没有返回值时
						if ( v == '1') {
							if (res.data.result.records.length == 0) {
								this.focus1 = false
								this.query02 = ''
								this.$nextTick(function(){
									this.focus1 = true
								})
							}else if(res.data.result.records.length && this.searchUrl.length>1){
								this.$nextTick(function(){
									this.focus2 = true
								})
							}else if(res.data.result.records.length && this.inputUrl.length>=1 &&  this.searchUrl.length == 1){//光标再第一个框并且有返回值且有input且搜索框为1时
								this.inputIndex = 0
								console.log(this.inputIndex,'-=-=-=');
							}
						}
						//光标再第二个框并且没有返回值时
						if ( v == '2') {
							if (res.data.result.records.length == 0) {
								this.focus2 = false
								this.$nextTick(function(){
									this.focus2 = true
								})
								this.query03 = ''
								this.$nextTick(function(){
									this.focus2 = true
								})
							}else if(res.data.result.records.length && this.searchUrl.length>2){
								this.$nextTick(function(){
									this.focus3 = true
								})
							}
							else if(res.data.result.records.length && this.inputUrl.length>=1 &&  this.searchUrl.length == 2){//光标再第一个框并且有返回值且有input且搜索框为1时
								this.inputIndex = 0
								console.log(this.inputIndex,'-=-=-=');
							}
						}

						if (v == '9') {
							this.inputIndex = -1
							this.focus1 = false
							this.focus2 = false
							this.focus3 = false
							if (this.searchUrl.length==1) {
								this.$nextTick(function(){
									this.focus1 = true
								})
							}else if (this.searchUrl.length==2) {
								this.$nextTick(function(){
									this.focus2 = true
								})
							}else if (this.searchUrl.length==3) {
								this.$nextTick(function(){
									this.focus3 = true
								})
							}

							// this.$nextTick(function(){
							// 	this.focus2 = true
							// })
						}
						// if(res.data.result.records.length > 0 && this.storageCodevalue && this.stackNoValue){
						// 	this.storageCodevalue = ''
						// 	this.stackNoValue = ''
						// 	this.myclick(res.data.result.records[0])
						// }
					}else{
						if(v){
							this.music.error()
						}
						uni.showToast({ title: res.data.message, icon: 'none'})
					}
				})
			},
			LHclick2(e,i){
				let that = this
				if(that.urlParam.isQR == '是'){
					that.$refs.uniModel.open({
						title: that.$t('提示'),
						content: that.$t('是否提交'),
						success(ev) {
							that.LHclick(e,i)
						}
					})
				}else{
					that.LHclick(e,i)
				}
			},
			LHclick(e,i) {
				console.log(e,'eeee');
				// if (!e.query16 || e.query16 <= 0) return uni.showToast({
				// 	title: this.$t('请确认理货数量'),
				// 	icon: 'none'
				// })
				// let data = {
				let params= {
					...e,
					query30:i,
					listType:this.urlParam.listType,
				}
				// }
				uni.showLoading({ title: '加载中',mask:true})
				this.$http.post(`/base/lwpdaPapi/postdata`, params).then(res => {
					uni.hideLoading()
					uni.showToast({title: res.data.message,icon: 'none'})
					if (res.data.message == 'print') {
            // this.$refs.prints2.printText(res.data.result)
            // this.loadData(1,'9')
            // uni.navigateTo({
            // 	url:'/pages/print/myprint1?printStr='+res.data.result
            // })
                uni.navigateTo({
                  url:'/pages/print/myprint3?printStr='+JSON.stringify(res.data.result)
                })
              console.log(res)
            // })
						// this.$refs.prints2.printText(res.data.result)
						this.loadData(1,'9')
						// uni.navigateTo({
						// 	url:'/pages/print/myprint1?printStr='+res.data.result
						// })
					}else if (res.data.message == 'OK') {
						// this.$refs.prints2.printText(res.data.result)
						// this.query02 = ''
						// 设置搜索框为空
						if (this.searchUrl.length==1) {
							     this.query02 = ''
								 this.query03 = ''
								 this.focus1 = false
								 this.focus2 = false
								 this.focus3 = false
								 this.$nextTick(()=>{
									 this.focus1 = true
								 })
						}else if (this.searchUrl.length==2) {
							 this.query03 = ''
							 this.focus1 = false
							 this.focus2 = false
							 this.focus3 = false
							 this.$nextTick(()=>{
								 this.focus2 = true
							 })
						}else {
							 this.query03 = ''
							 this.query04 = ''
							 this.focus1 = false
							 this.focus2 = false
							 this.focus3 = false
							 this.$nextTick(()=>{
							 	this.focus3 = true
							 })
						}
						this.data = []
						//this.loadData(1,'9')
					}
					// if (res.data.success) {
					// 	this.loadData(1)
					// }
				})
				// this.$http.get('/busi/busiAttch/list', data).then(res => {
					// if(res.data.result.records.length != 0){
					// 	this.myclick(e)
					// }else{
					// 	uni.showToast({ title: this.$t('请先上传凭证'), icon: 'none'})
					// }
				// })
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
			view{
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
