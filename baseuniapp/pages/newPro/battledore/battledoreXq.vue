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
		<search v-model="value" :placeholder="$t('请扫描商品编码')" :isFocus="focus" @confirm="loadData(1,1)" @close="clear">
		</search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard :data="item" v-for="(item,index) in data" :key="item.query10" >
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" :item='v'
						v-model="item[v.key]" fontSize='14' :color='v.color' :isInteger='v.isInteger'>
					</ArrangeText>
				</template>
				<template slot="btn">
					<view class="btnCon">
						<!-- <view class="" @click="uploadFileItem(item)">上传凭证</view> -->
						<view class="" @click="LHclick(item)">{{$t('完成')}}</view>
					</view>
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>

		<!-- <view class="submitForm">
			<view class="btn">
				<myButton title="完成理货" width="100%" @click="save"></myButton>
			</view>
		</view> -->
		
		<!-- <uni-popup type='center' animation maskClick ref="popup2">
			<view class="show-box-bg2 wx-login-box">
				<view class="conten3 ">
					<view class="titl">
						上传凭证（{{FileItemObj.query04}}）
					</view>
					<uploadFile @change="uploadFileChange" :FileUrl="FileUrl" />
					<view class="btn-box2">
						<view class="cancel"  style="color: blue;">
							<text @tap="cancel2()">关闭</text>
						</view>
					</view>
				</view>
			</view>
		</uni-popup>
		
		<uni-popup type='center' animation maskClick ref="popup">
			<view class="show-box-bg wx-login-box">
				<view class="conten2">
					<view class="titl">
						完成理货
					</view>
						<view class="table tableTitle">
							<view class="">条码</view>
							<view class="">计划数</view>
							<view class="">良品</view>
							<view class="">不良品</view>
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
						<ArrangeText type="textArea" title="理货备注" v-model="attr1" titleSize='14'/>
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
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import {
		USER_INFO
	} from "@/common/util/constants"
	export default {
		
		data() {
			return {
				tallyNum: '',
				tallyNum1: '',
				tallyNum2: '',
				ceshiData: [],
				attr1: '',
				textmsg: {
					title: '理货信息',
					content: '',
					cancelText: '取消',
					confirmText: '确定',
					success: (res) => {},
					cancel: (res) => {},
				},
				userList: {},
				focus: true,
				orderId: '',
				goodsId: '',
				title: '',
				value: '',
				option: [],
				showList: false,
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum: 0, // 总页数
				status: 'more',
				data: [],
				saveObj: {},
				goodsLsit: {},
				Domlist: [
					{
						text: this.$t('客户编码'),
						key: 'query04',
						type: 'text',
					}, 
					{
						text: this.$t('客户名称'),
						key: 'query05',
						type: 'text',
					}, 
					{
						text: this.$t('商品条码'),
						key: 'query07',
						type: 'text',
					}, 
					{
						text: this.$t('商品名称'),
						key: 'query08',
						type: 'text',
					}, 
					{
						text: this.$t('批次'),
						key: 'query09',
						type: 'text',
					}, 
					{
						text: this.$t('失效期'),
						key: 'query10',
						type: 'text',
					}, 
					{
						text: this.$t('数量'),
						key: 'query06',
						type: 'text',
					}, 
					{
						text: this.$t('未完成数量'),
						key: 'query11',
						type: 'text',
						color:'#f00'
					}, {
						text: this.$t('打板数量'),
						key: 'query21',
						type: 'inputNumber',
						isInteger:true
					}, {
						text: this.$t('托码'),
						key: 'query20',
						type: 'input'
					},
				],
				FileItemObj:{},
				FileUrl:[],
			}
		},
		onLoad: function(options) {
			this.title = this.$t(`打板详情`)
			this.goodsId = options.goodsId
			this.orderId = options.orderId
			this.loadData(1)
			this.allNum = this.data.length
			this.userList = uni.getStorageSync(USER_INFO)
		},
		methods: {
			uploadFileItem(e){
				this.FileItemObj = e
				let data = {
					params: {
						linkNo:this.orderId,
						linkLineItemNo:this.FileItemObj.query14+this.FileItemObj.query05+this.FileItemObj.query02,
						linkType:"理货",
						attr5:'未上传'
					}
				}
				this.$http.get('/busi/busiAttch/list', data).then(res => {
					if(res.data.result.records.length != 0){
						this.FileUrl = res.data.result.records[0].fileAddr.split(',')
					}
					this.$refs.popup2.open()
				})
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
						title: '提示',
						content: '任务还未全部完成，是否上传理货信息',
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
									uni.showToast({ title: "任务未全部完成，请稍后重试", icon: 'none' })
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
							uni.showToast({ title: "任务未全部完成，请稍后重试", icon: 'none' })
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
			uploadFileChange(e,index) {
				console.log(123)
				let data = {
					params: {
						linkNo:this.orderId,
						linkLineItemNo:this.FileItemObj.query14 + this.FileItemObj.query05 + this.FileItemObj.query02,
						linkType:"理货",
						attr5:'未上传'
					}
				}
				this.data.map((item,index)=>{
					if(item.query14 == this.FileItemObj.query14 && item.query05 == this.FileItemObj.query05 && item.query02 == this.FileItemObj.query02){
						item.fileaddr = e
					}
				})
				this.$http.get('/busi/busiAttch/list', data).then(res => {
					if(res.data.result.records.length == 0){
						data.params.fileAddr = e.join(',')
						this.$http.post(`/busi/busiAttch/add`, data.params).then(res => {})
					}else{
						data.params = res.data.result.records[0]
						data.params.fileAddr = e.join(',')
						this.$http.put(`/busi/busiAttch/edit`, data.params).then(res => {})
					}
				})
				// this.goodsLsit.busiImInfoList[index]['img'] = img.join(',')
				// this.goodsLsit.busiImInfoList[index]['vdo'] = vdo.join(',')
			},
			// 清空输入框
			clear(e) {
				this.value = e
			},
			// 获取列表数据
			loadData(e,v) {
				if (e == 1) {
					this.params.pageNo = 1;
					this.data = []
				}
				let data = {
					params: {
						listType: '2bckdbxq',
						query02: this.orderId,
						query03: this.value,
						...this.params
					}
				}
				this.$http.get('/base/pdaGapi/getList', data).then(res => {
					if (res.data.success) {
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.data.map(item => {
							if (item.query03 == 'naru') {
								item.query27 = 'lp'
							} else {
								item.query27 = 'blp'
							}
						})
						if(v == 1){
							this.music.success()
						}
						if (res.data.result.records.length == 0) {
							return this.status = "noMore"
						}
					}else{
						if(v == 1){
							this.music.error()
						}
					}
				})
			},
			LHclick(e) {
				if (!e.query20) return uni.showToast({
					title: this.$t('请输入托盘'),
					icon: 'none'
				})
				if (!e.query21) return uni.showToast({
					title: this.$t('请选择打板数量'),
					icon: 'none'
				})
				if (e.query11<e.query21) return uni.showToast({
					title: this.$t('打板数量不能超过未完成数量'),
					icon: 'none'
				})
				e = {
					...e,
					query05:e.query40,
					listType: 'daban',
					// userNo: this.userList.username
				}
				uni.showLoading({title:this.$t('加载中')})
				this.$http.post('/base/pdaPapi/postdata2', e).then(v => {
					uni.showToast({ title: v.data.message, icon: 'none' })
					if (v.data.success) {
						this.loadData(1)
					}
				})
			},
			cancel() {
				this.$refs.popup.close()
			},
			success() { // 确定
				let that = this;
				// let str = -1;
				// let vdo = -1;
				// let img = -1;
				// let tallyNum2 = -1;
				// let tallyNum1 = -1;
				// let tallyNum = -1;
				// this.goodsLsit.busiImInfoList.map((item,index)=>{
				// 	if(!item.vdo){
				// 		vdo = index
				// 		str = item.materialName + "，请上传视频"
				// 	}
				// 	if(!item.img){
				// 		img = index
				// 		str = item.materialName + "，请上传照片"
				// 	}
				// 	if(!item.tallyNum2){
				// 		tallyNum2 = index
				// 		str = item.materialName + "，不良品数量不能为空"
				// 	}
				// 	if(!item.tallyNum1){
				// 		tallyNum1 = index
				// 		str = item.materialName + "，良品数量不能为空"
				// 	}
				// 	if(!item.tallyNum){
				// 		tallyNum = index
				// 		str = item.materialName + "，确认数量不能为空"
				// 	}
				// })
				// if(tallyNum != -1){return uni.showToast({title: str,icon: 'none'})}
				// if(this.goodsLsit.tallyType == '件') {
				// 	if(tallyNum1 != -1){return uni.showToast({title: str,icon: 'none'})} 
				// 	if(tallyNum2 != -1){return uni.showToast({title: str,icon: 'none'})}
				// }
				// if(img != -1){return uni.showToast({title: str,icon: 'none'})} 
				// if(vdo != -1){return uni.showToast({title: str,icon: 'none'})} 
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
							title: res.data.message + '/以AA开头',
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
				width: 90%;
				height: 70rpx;
				background-color: var(--primary-color);
				font-size: 32rpx;
				text-align: center;
				line-height: 70rpx;
				color: #fff;
				border-radius: 20rpx;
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
</style>
