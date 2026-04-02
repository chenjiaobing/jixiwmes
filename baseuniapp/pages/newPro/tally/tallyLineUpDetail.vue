<template>
	<view class="box" :style="$store.state.skin">
		<titleBar title="到货确认详情">
			<template slot="right">
				<view class="" style="font-size: 12px;" @click="Reporting">
					异常上报
				</view>
			</template>
		</titleBar>
		<view class="mine2">
			<ArrangeText v-for="(v,i) in Domlist" :type="v.type" :title="v.text" v-model="obj[v.key]" fontSize='14'
				:color="v.color" :previewData="v.key"></ArrangeText>
		</view>
		
		<view class="son">
			<view class="title1">
				货品详情(货品种类：{{item_list.length}}/总数:{{count}})
			</view>
			<view class="item">
				<view class="mine" v-for="(item,index) in item_list" :key="index">
					<ArrangeText type="text" title="货品名称" v-model="item.materialName"></ArrangeText>
					<ArrangeText type="text" title="货品编码" v-model="item.materialCode"></ArrangeText>
					<ArrangeText type="text" title="数量" v-model="item.planNum"></ArrangeText>
				</view>
			</view>
		</view>
		

		<view class="submitForm">
			<view class="btn">
				<myButton title="确认" width="100%" @click="LHclick"></myButton>
			</view>
		</view>
		<uni-popup type='center' animation maskClick ref="popup">
			<view class="show-box-bg wx-login-box">
				<view class="conten2">
				<view class="titl">
					{{ textmsg.title }}
					</view>
					<!-- <view class="text" style="margin-bottom: 50rpx;">
						<ArrangeText type="text" title="理货维度" v-model="obj.tallyType"  fontSize='14' color="#0793ff"></ArrangeText>
					</view>
					<view class="text" style="margin-bottom: 50rpx;">
						<ArrangeText type="text" title="计划数" v-model="obj.tallyNumber"  fontSize='14'></ArrangeText>
					</view>
					<view class="text" style="margin-bottom: 50rpx;">
						<ArrangeText type="inputNumber" title="确认数" v-model="tallyNum"  fontSize='14'></ArrangeText>
					</view> -->
					<view class="text">
						<view class="">
							<uploadFile @change='uploadFileChange' />
							<ArrangeText type="textArea" title="备注" v-model="attr1" titleSize='14' />
						</view>
					</view>
					<view class="text" style="margin-bottom: 50rpx;">
						{{ textmsg.contentTwo || '' }}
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
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				baseBinItem:{},
				count:0,
				ceshiData: '',
				attr1: '',
				tallyNum: '',
				textmsg: {
					title: '确认信息',
					content: '',
					cancelText: '取消',
					confirmText: '确定',
					success: (res) => {},
					cancel: (res) => {},
				},
				value: '',
				item_list: [],
				obj: {},
				orderId: '',
				submitFrom: {},
				Domlist: [{
					text: '单号',
					key: 'imNo',
					type: 'text',
					color: '#0793ff'
				}, {
					text: '货主编码',
					key: 'supplierCode',
					type: 'text'
				}, {
					text: '货主名称',
					key: 'supplierName',
					type: 'text'
				}],
			}
		},

		onLoad: function(options) {
			this.orderId = options.orderId
			this.id = options.id
			this.loadData()
			
		},
		methods: {
			getbin(){
				let data2 = {
					params: {
						goodsStorTypeNo:200,
						warehouseCode:this.obj.warehouseCode
					}
				}
				this.$http.get('/base/baseBin/list', data2).then(res => {
					this.baseBinItem = res.data.result.records[0]
				})
			},
			Reporting(){
				let path = this.$router.history.current.path
				let query = this.$router.history.current.query
				if(query){
					query = JSON.stringify(query)
				}
				uni.navigateTo({
					url: `/pages/newPro/reportAbnormal/reportAbnormal?path=${path}&query=${query}&linkType=到货确认-异常`  
				});
			},
			uploadFileChange(e) {
				this.ceshiData = e
			},
			cancel() { // 取消
				this.$refs.popup.close()
			},
			success() { // 确定
				let that = this
				let fileurl = ''
				if (this.ceshiData.length == 0) return uni.showToast({
					title: '请上传凭证文件',
					icon: 'none'
				})
				let img = ''
				let vdo = ''
				var imgArr = new Array("bmp","jpg","png","tif","gif","pcx","tga","exif","fpx","svg","psd","cdr","pcd","dxf","ufo","eps","ai","raw","WMF","webp",'avif','jpeg')
				var vdoArr = new Array('avi','wmv','mpeg','mp4','m4v','mov','asf','flv','f4v','rmvb','rm','3gp','vob')    
				this.ceshiData.map((item,index)=>{
					let arrL = item.split('.')
					let srt = arrL[arrL.length-1]
					if(imgArr.indexOf(srt) != -1){
						img = srt
					}
					if(vdoArr.indexOf(srt) != -1){
						vdo = srt
					}
				})
				if(!img) return uni.showToast({ title: '请上传图片文件', icon: 'none' })
				// if(!vdo) return uni.showToast({ title: '请上传视频文件', icon: 'none' })
				fileurl = this.ceshiData.join(',')
				let data = {
					fileAddr: fileurl,
					linkNo: this.orderId,
					linkType: '到货确认',
				}
				uni.showLoading({
					title: '请稍后',
					mask: true
				});
				let data2 = {
					params: {
						id: this.id,
						status: '已入厂',
						binNo:this.baseBinItem.binNo,
					}
				}
				this.$http.get('/busi/busiCarSeq/changeStatusById', data2).then(v => {
					if (v.data.success) {
						this.$http.post(`/busi/busiAttch/add`, data).then(res => {
							if (res.data.success) {
								uni.showToast({ title: res.data.message, icon: 'none' })
								// if (res.data.success) {
								// 	uni.navigateBack({ delta: 1 })
								// }
								this.$http.get(`/busi/busiTaskIm/arrivalConfirmation?imNo=${this.orderId}`).then(
									res => {
										uni.showToast({
											title: res.data.message,
											icon: 'none'
										})
										if (res.data.success) {
											uni.navigateBack({
												delta: 1
											})
										} else {}
									})
							} else {
								uni.showToast({
									title: '附件上传失败',
									icon: 'none'
								})
							}
						})
					} else {
						uni.showToast({
							title: v.data.message,
							icon: 'none'
						})
					}
				})
			},
			LHclick() {
				this.$refs.popup.open()
			},
			loadData() {
				this.count = 0
				let data = {
					params: {
						status: '未完成',
						imNo:this.orderId,
						pageNo: 1,
						pageSize:  10,
					}
				}
				this.$http.get('/busi/busiIm/list', data).then(res => {
					if (res.data.success && res.data.result.records.length > 0) {
						this.obj = res.data.result.records[0]
						this.getbin()
					}
				})
				let data2 = {
					params: {
						id: this.orderId
					}
				}
				this.$http.get('/busi/busiIm/queryBusiImInfoByMainId', data2).then(res => {
					if (res.data.success) {
						this.item_list = res.data.result.records
						this.item_list.map(item=>{
							this.count += item.planNum
						})
					}
				})
			},
		}
	}
</script>

<style lang="less">
	.box {
		width: 100%;
		height: 100vh;

		.son {
			// background-color: pink;
			height: 1100rpx;
			margin-bottom: 50rpx;
			.title1{
				width: 90%;
				height: 70rpx;
				line-height: 70rpx;
				margin: 0 auto;
				// background-color: skyblue;
				// margin-bottom: 20rpx;
				font-size: 30rpx;
				font-weight: 700;
				padding-left: 20rpx;
			}
			.item {
				height: 1040rpx;
				overflow-y: scroll;
				.mine{
					width: 90%;
					padding: 40rpx 20rpx 20rpx;
					margin: 20rpx auto;
					border: 1px solid #ccc;
					border-radius: 10px;
					// overflow-y: scroll;
				}
			}
		}
		
		.mine2{
			width: 90%;
			padding: 20rpx;
			margin: 0 auto;
			margin-top: 20rpx;
			border-radius: 10px;
		}

		.submitForm {
			padding: 0 50rpx;
			padding-bottom: 50rpx;

			.btn {
				margin: 0 auto;
				// margin-top: 100rpx;
			}

		}

		.NG {
			view {
				width: 30%;
				height: 50rpx;
				border-radius: 20rpx;
				background-color: #fff;
				border: 2rpx solid #e3e3e3;
				text-align: center;
			}
		}

		.item_list {
			width: 90%;
			margin: 0 auto;
			padding: 20rpx;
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
				width: 78%;
				// height: 400upx;
				background-color: #fff;
				z-index: 1;
				position: absolute;
				top: 50%;
				left: 50%;
				transform: translate(-50%, -50%);
				border-radius: 14upx;
				overflow: hidden;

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
		}
	}
</style>
