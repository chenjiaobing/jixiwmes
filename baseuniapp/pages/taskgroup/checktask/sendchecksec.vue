<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				检验单号：<text>{{this.taskItem.imNo}}</text>
			</view>
			<view class="info-detail">
				检验区：<text>{{this.taskItem.imSite}}</text>
			</view>
			<view class="info-detail">
				批次：<text>{{this.taskItem.batchNo}}</text>
			</view>
			<view class="info-detail">
				物料：<text>{{this.taskItem.name}}</text>
			</view>
			<view class="info-detail">
				检验数量：<text>{{this.taskItem.taskNum}}</text>
			</view>
		</view>
		<view class="unqualified-check">
			<view class="check-appearance">
				查看外观
			</view>
			<view class="unqualified-con">
				<view class="unqualified-no">
					不合格数量
				</view>
				<input type="number" pattern="\d*" placeholder="请输入不合格数量" placeholder-class="phc" v-model="ngNum" />
			</view>
			<view class="no-border">
				<goodstype :disabled="disabledFlag" @goCheck="goCheck(item,index)" v-for="(item,index) in numArray" :key="index" v-bind="item">
				</goodstype>
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<button class="confirm-btn" @click="gosendthir" :disabled="butSubmit">
			确定
		</button>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import {
		debounce
	} from '@/common/util/tools.js';
	import scan from '@/components/scan.vue';
	import api from '@/api/api.js';
	import {
		TASK_TYPE,
		TASK_TYPES,
		UPLOADPATH,
		ACCESS_TOKEN
	} from "@/common/util/constants"
	export default {
		data() {
			return {
				checkOneProcess: [],
				// 任务单号
				taskItem: {},
				// 物料名称，数量和单位 数组
				numArray: [],
				RFID: '',
				flowList: [],
				type: '',
				imNo: '',
				shNum: '',
				checkItem: {},
				ngItems: [],
				ngNum: '',
				ngNumAll: 0,
				butSubmit: false,
				disabledFlag: false,
				baseIp:uni.getStorageSync('baseIp'),
				imageList:[],
				flag:1
			}
		},
		onLoad(option) {
			this.listType = option.listType
			this.taskItem = JSON.parse(option.taskItem);
			this.flowList = JSON.parse(option.flowList)
			this.checkItem = JSON.parse(option.checkItem)
			this.getCheckDescList()
			console.log(this.taskItem, 'qqqqqq')
			// this.initCheckItem()
		},
		methods: {
			gosendthir() {
				uni.navigateBack(1)
				// if (!this.ngItems || this.ngItems.length == 0) {
				// 	tip.alert('请选择不良原因', 'error')
				// 	return
				// }
			},
			// initCheckItem() {
			// 	this.checkItem.materialCode = this.taskItem.materialCode
			// 	this.checkItem.materialName = this.taskItem.name
			// 	this.checkItem.checkType = this.taskItem.checkType
			// 	this.checkItem.checkNum = this.taskItem.taskNum
			// 	this.checkItem.checkCode = this.taskItem.checkCode
			// 	this.checkItem.checkItem = this.taskItem.checkItem
			// 	this.checkItem.linkNo = this.taskItem.imNo
			// 	this.checkItem.linkType = this.taskItem.linkType
			// 	this.checkItem.linkLineItemNo = this.taskItem.lineItemNo
			// 	console.log(this.checkItem, '123')
				
			// 	// this.butSubmit = true
			// 	this.checkItem.busiCheckInfoList = this.ngItems
			// 	this.$http.post('/busi/busiCheckLog/add', this.checkItem).then(res => {
			// 		if (res.data.success) {
			// 			this.checkItem = res.data.result
			// 			console.log(this.checkItem, '完整参数')
			// 		} else {
			// 			this.butSubmit = false
			// 			tip.alert('操作失败', 'error')
			// 		}
			// 	})
			// },
			getCheckDescList() {
				let param = {
					params: {
						listType: this.taskItem.listType + '_ngDescList',
						// 任务单号
						query02: this.taskItem.checkCode
					}
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						this.numArray = []
						// console.log(res,'我是参数')
						let array = res.data.result.records
						for (let i = 0; i < array.length; i++) {
							let info = array[i]
							let item = {
								name: info.query01,
								checkType: info.query02,
								checkCode: info.query03,
								listType: this.taskItem.listType,
								num: '0',
								unit: ''
							}
							this.numArray.push(item)
						}
						console.log(this.numArray,'我是新生成的数组')
					}
				})
			},
			goCheck(item,index) {
				console.log(item,index,'99999000')
				item.rightNum = this.ngNum
				item.flag = 1
				console.log(item,'8888')
				if (!this.ngNum) {
					tip.error('请输入不合格数量')
					return
				}
				this.disabledFlag = true
				let ngItem = {
					ngDesc: item.name,
					ngNum: this.ngNum,
					checkItem: item.checkType, // 检验项目
					checkNo: this.checkItem.checkNo,
					linkNo: this.taskItem.imNo,
					linkType: this.taskItem.linkType,
					linkLineItemNo: this.taskItem.lineItemNo
				}
				
				this.$http.post('/busi/busiCheckLog/addCheckInfo',ngItem).then(res => {
					if(res.data.success){
						let checkInfo = res.data.result
						this.ngNum = ''
						this.onGetImgClick(checkInfo)
						console.log(checkInfo,'检验原因')
						this.disabledFlag = false
						
					}else{
						this.disabledFlag = false
						tip.error(res.data.message)
					}
				})
			},
			showMessage: debounce(function(){
				tip.success('上传成功')
			},1000),
			onGetImgClick: function(item) {
				uni.chooseImage({
					sizeType: ['original'], //original 原图，compressed 压缩图，默认二者都有
					sourceType: ['camera','album'], //album 从相册选图，camera 使用相机，默认二者都有。如需直接开相机或直接选相册，请只使用一个选项
					success: res => {
						this.imageList = res.tempFilePaths
						console.log('res', res)
						for(let i = 0; i < this.imageList.length; i++){
							uni.uploadFile({
								url: `${this.baseIp}/sys/common/upload`, //接口
							
								filePath: res.tempFilePaths[i],
								formData: {
								linkNo: this.checkItem.linkNo,
								linkType: this.checkItem.linkType,
								linkLineItemNo: item.lineItemNo,
								biz: UPLOADPATH
								},
								name: 'file',
								file:res.tempFiles[i],
								header: {
									'X-Access-Token': uni.getStorageSync(ACCESS_TOKEN)
								},
								success: res => {
									this.showMessage()
								},
								fail: err => {
									tip.error('上传失败')
								}
							})
						}
						
					}
				})
			},
		}
	}
</script>

<style lang="less" scoped>
	.unqualified-check {
		margin: 30rpx 0;
		border: 1px solid rgba(187, 187, 187, 100);
		width: 695rpx;

	}

	.unqualified-con {
		margin-top: 20rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;

		input {
			font-size: 28rpx;
			width: 326rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			margin-right: 20rpx;
			padding-left: 10rpx;
		}
	}

	.check-appearance,
	.unqualified-no {
		margin: 20rpx 30rpx;
	}
</style>
