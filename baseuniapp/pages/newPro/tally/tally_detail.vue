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
		<search v-model="value" :placeholder="$t('请扫描箱码/托码')" :isFocus="focus" @confirm="loadData(1,1)" @close="clear">
		</search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard :data="item" v-for="(item,index) in data" :key="item.query10" >
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" :item='v'
						v-model="item[v.key]" fontSize='14' :color='v.color' :isInteger='v.isInteger'>
					</ArrangeText>
					<view class="input row">
						<view class="title">{{$t('产品耗材')}}</view>
						<view class="inputBox" @click="bindPicker(item)">
							<picker @change="(e)=>bindPickerChange(e,index)" :value="index2" :range="array" class="picker">
								<view class="uni-input">{{item['query29']}}</view>
							</picker>
						</view>
					</view>
				</template>
				<template slot="btn">
					<view class="btnCon">
						<view class="" @click="uploadFileItem(item)">{{$t('上传凭证')}}</view>
						<view class="" @click="LHclick(item)">{{$t('完成')}}</view>
					</view>
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>

		<view class="submitForm">
			<view class="btn">
				<myButton :title="$t('完成理货')" width="100%" @click="save"></myButton>
			</view>
		</view>
		
		<uni-popup type='center' animation maskClick ref="popup2">
			<view class="show-box-bg2 wx-login-box">
				<view class="conten3 ">
					<view class="titl">
						{{$t('上传凭证')}}（{{FileItemObj.query04}}）
					</view>
					<uploadFile @change="uploadFileChange" :FileUrl="FileUrl" />
					<view class="btn-box2">
						<view class="cancel"  style="color: blue;">
							<text @tap="cancel2()">{{$t('关闭')}}</text>
						</view>
					</view>
				</view>
			</view>
		</uni-popup>
		
		<uni-popup type='center' animation maskClick ref="popup">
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
		</uni-popup>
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
				array: ['中国', '美国', '巴西', '日本'],
				index2:0,
				tallyNum: '',
				tallyNum1: '',
				tallyNum2: '',
				ceshiData: [],
				attr1: '',
				textmsg: {
					title: this.$t('理货信息'),
					content: '',
					cancelText: this.$t('取消'),
					confirmText: this.$t('确定'),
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
				Domlist: [{
					text: this.$t('理货维度'),
					key: 'query09',
					type: 'text',
					color: '#0793ff'
				}, {
					text: this.$t('货品名称'),
					key: 'query04',
					type: 'text'
				}, {
					text: this.$t('货品编码'),
					key: 'query14',
					type: 'text'
				}, {
					text: this.$t('批次'),
					key: 'query02',
					type: 'text'
				}, {
					text: this.$t('失效期'),
					key: 'query05',
					type: 'text'
				}, {
					text: this.$t('仓库失效期'),
					key: 'query40',
					type: 'DatePicker'
				}, {
					text: this.$t('计划数量'),
					key: 'query13',
					type: 'text',
				}, {
					text: this.$t('未完成数量'),
					key: 'query21',
					type: 'text',
					color: '#f00',
				}
				, {
					text: this.$t('货品类型'),
					key: 'query27',
					type: 'radio',
					list: [{
							value: 'lp',
							text: this.$t('良品')
						},
						{
							value: 'blp',
							text: this.$t('不良品')
						},
					],
					defaultValue: 'lp'
				}
				, {
					text: this.$t('理货数量'),
					key: 'query16',
					type: 'inputNumber',
					isInteger:true
				}, {
					text: this.$t('托码'),
					key: 'query17',
					type: 'input'
				}, {
					text: this.$t('长(mm)'),
					key: 'query23',
					type: 'inputNumber'
				}, {
					text: this.$t('宽(mm)'),
					key: 'query24',
					type: 'inputNumber'
				}, {
					text: this.$t('高(mm)'),
					key: 'query25',
					type: 'inputNumber'
				}, {
					text: this.$t('重量(G)'),
					key: 'query26',
					type: 'inputNumber'
				}],
				FileItemObj:{},
				FileUrl:[],
			}
		},
		onLoad: function(options) {
			this.title = this.$t(`理货详情`)
			this.goodsId = options.goodsId
			this.orderId = options.orderId
			this.loadData(1)
			this.allNum = this.data.length
			this.userList = uni.getStorageSync(USER_INFO)
		},
		methods: {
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
			uploadFileItem(e){
				this.FileItemObj = e
				let data = {
					params: {
						linkNo:this.orderId,
						linkLineItemNo:this.FileItemObj.query14+this.FileItemObj.query40+this.FileItemObj.query02,
						attr1:this.FileItemObj.query17,
						linkType:"理货",
						attr5:'未上传'
					}
				}
				if(!this.FileItemObj.query17) return uni.showToast({ title: this.$t('托盘码不能为空'), icon: 'none' })
				if(!this.FileItemObj.query40) return uni.showToast({ title: this.$t('失效期不能为空'), icon: 'none' })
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
			uploadFileChange(e,index) {
				if(!this.FileItemObj.query17) return uni.showToast({ title: this.$t('托盘码不能为空'), icon: 'none' })
				if(!this.FileItemObj.query40) return uni.showToast({ title: this.$t('失效期不能为空'), icon: 'none' })
				let data = {
					params: {
						linkNo:this.orderId,
						linkLineItemNo:this.FileItemObj.query14 + this.FileItemObj.query40 + this.FileItemObj.query02,
						attr1:this.FileItemObj.query17,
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
						listType: 'lhxq',
						query04: this.goodsId,
						query02: this.value,
						query03: this.orderId,
						...this.params
					}
				}
				this.$http.get('/base/pdaGapi/getList', data).then(res => {
					if (res.data.success) {
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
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
				if (!e.query16 || e.query16 <= 0) return uni.showToast({
					title: this.$t('请确认理货数量'),
					icon: 'none'
				})
				if (!e.query17) return uni.showToast({
					title: this.$t('请输入托码'),
					icon: 'none'
				})
				if (e.query09 == '件' && Number(e.query16) > Number(e.query21)) {
					return uni.showToast({
						title: this.$t('理货数量不能大于未完成数量'),
						icon: 'none'
					})
				}
				if (!e.query23) return uni.showToast({
					title: this.$t('请输入长'),
					icon: 'none'
				})
				if (!e.query24) return uni.showToast({
					title: this.$t('请输入宽'),
					icon: 'none'
				})
				if (!e.query25) return uni.showToast({
					title: this.$t('请输入高'),
					icon: 'none'
				})
				if (!e.query26) return uni.showToast({
					title: this.$t('请输入重量'),
					icon: 'none'
				})
				if (!e.query40) return uni.showToast({
					title: this.$t('请选择失效期'),
					icon: 'none'
				})
				let data = {
					params: {
						linkNo:this.orderId,
						linkLineItemNo:e.query14+e.query40+e.query02,
						attr1:e.query17,
						linkType:"理货",
						attr5:'未上传'
					}
				}
				this.$http.get('/busi/busiAttch/list', data).then(res => {
					if(res.data.result.records.length != 0){
						this.myclick(e)
					}else{
						uni.showToast({ title: this.$t('请先上传凭证'), icon: 'none'})
					}
				})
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
