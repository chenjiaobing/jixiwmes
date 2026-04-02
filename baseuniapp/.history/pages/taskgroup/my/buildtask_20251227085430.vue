<template>
	<view class="task-wrapper">
		<view class="goodsCard">
			<view class="info-detail">供应商编码：{{buildColTask.supplierCode}}</view>
			<view class="info-detail">供应商名称：{{buildColTask.supplierName}}</view>
			<view class="info-detail">物料件号：{{buildColTask.materialCode}}</view>
			<view class="info-detail">物料名称：{{buildColTask.materialName}}</view>
			<view class="info-detail">每箱数量：{{buildColTask.eachDBoxNum}}</view>
			<view class="goodsCardBut" @tap="chooseMat()">选择物料</view>
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				领料单：
			</view>
			<view class="choose-material1" @tap="paizhao1()">{{buildColTask.linkNo ? '已上传': '拍照'}}</view>
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				来料类型：
			</view>
			<view>
				<picker mode="selector" @change="changeImGoodsType($event)" :range-key="'text'" :range="range">
					<input type="text" placeholder="请选择"
						style="text-align: center;" v-model="imGoodstType"/>
				</picker>
			</view>
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				不合格数量：
			</view>
			<input type="number" pattern="\d*"
			:focus="handleFocus" 
			@focus="registerBroa" 
			@blur="destroyBroa(0)" 
			@confirm="doSearch(0)"
			v-model="buildColTask.ngNum"/>
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				需回收数量：
			</view>
			<input type="number" pattern="\d*"
			:focus="handleFocus1" 
			@focus="registerBroa" 
			@blur="destroyBroa(1)"  
			@confirm="doSearch(1)"
			v-model="buildColTask.returnSum" />
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				回收仓位：
			</view>
			<input type="text" 
			:focus="handleFocus2" 
			@focus="registerBroa" 
			@blur="destroyBroa(2)"  
			@confirm="doSearch(2)"
			v-model="buildColTask.returnBinNo" />
		</view>
		<view class="border-goods-type">
			<view v-if="!materialType || materialType.length == 0">
				<view class="con-title info-detail">
					不合格描述:
				</view>
				<input class="con-text" v-model="buildColTask.ngOperDesc">
				</input>
			</view>
			<goodstype  v-for="(item,index) in materialType" :key="index" v-bind="item" @goCheck='goCheck(item,flag)'>
			</goodstype>
		</view>
		<button class="confirm-btn" :disabled="butFlag" @tap="Complete" v-if="!materialType || materialType.length == 0 || lyType" >
			完成
		</button> 
		<view class="border-process">
			<taskmodule :scanProcess="flowListCollect"></taskmodule>
		</view>
		<scan @getScanId='getScanId'></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import {
		SYS_ALL_DICT_ITEMS,
		UPLOADPATH,
	} from "@/common/util/constants";
	import { defineComponent, ref, reactive, onLoad, onShow, onHide } from 'vue';
	export default defineComponent({
		components: {
			scan
		},
		data() {
			return {
				buildColTask: {
					materialCode: '',
					materialName: '',
					ngOperDesc:'',
					supplierCode:'',
					supplierName:'',
					eachDBoxNum: 0, // 每箱数量
					ngNum: 0,
					attr1: '',
					warehouseCode:'100',
					unit: '个',
					lyType: '领料',
					returnSum: '',
				},
				handleFocus:false,
				handleFocus1:false,
				handleFocus2:false,
				range: uni.getStorageSync(SYS_ALL_DICT_ITEMS).im_Goods_Type,
				lyType: false,
				value: 0,
				status:'1',
				index:0,
				butFlag:false,
				materialType: [{
						name: "工废",
						num: '',
						unit: '',
					},
					{
						name: "料废",
						num: '',
						unit: '',
					},
				],
				flowListCollect: [{
						status: 2,
						title: '点击选择物料，带出物料名称、批次等信息，输入不合格数量，并判定是工废还是料废',
					},
					{
						status: 3,
						title: '选择责任单位',
					},
					{
						status: 3,
						title: '选择不良原因',
					},
					{
						status: 3,
						title: '选择处理建议',
					},
					{
						status: 3,
						title: '输入不合格描述，并选择处理建议，完成后提交并拍照',
					}
				],
				imGoodstType:'',
				flag: 0
			}
		},
		onLoad(){
			this.getScrapList()
		},
		onShow(){
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		methods: {
			changeImGoodsType(e) {
				this.imGoodstType = this.range[e.detail.value].text;
				this.buildColTask.attr1 = this.range[e.detail.value].value;
			},
			registerBroa(index) { // 仓位
				console.log("获取焦点")
			},
			destroyBroa(index) {
				console.log("失去焦点")
				if(index == 0){
					this.handleFocus = false
				}else if(index == 1){
					this.handleFocus1 = false
				}else if(index == 2){
					this.handleFocus2 = false
				}
			},
			doSearch(index){
				console.log("回车事件")
				if(index == 0){
					this.handleFocus1 = true
				}else if(index == 1){
					this.handleFocus2 = true
				}
			},
			lyTypeChange(e) {
				this.buildColTask.lyType = this.range[e.detail.value].value;
			  if(this.buildColTask.lyType == '领料'){
				  this.lyType = true
			  }else{
				  this.lyType = false
			  }
			},
			getScrapList(){
				this.$http.get('/ot/otLyScrap/list',{}).then( res => {
					if(res.data.success){
						console.log(res.data.result.records,'我是数据')
						this.materialType = []
						let arr = res.data.result.records
						for (let i = 0; i < arr.length; i++) {
							let item = {
								num: '',
								unit: '',
								name: arr[i].scrapName,
								str: arr[i]
							}
							this.materialType.push(item)
						}
					}
				})
			},
			registerBroa() { // 仓位
				console.log("获取焦点")
				this.index = 1
			},
			// destroyBroa() {
			// 	console.log("失去焦点")
			// 	this.$http.get('/base/baseGoods/list',{
			// 		params:{
			// 			materialCode:this.buildColTask.materialCode
			// 		}
			// 	}).then(res=>{
			// 		if (res.data.success){
			// 			console.log(res, 'builtask数据')
			// 			this.buildColTask.materialName = ''
			// 			let arr = res.data.result.records
			// 			for(let i = 0; i < arr.length; i++){
			// 				this.buildColTask.materialName = arr[i].materialName
			// 				// console.log(this.buildColTask.materialName)
			// 			}
						
			// 		}
			// 	})
			// },
			getScanId(id, newRssi) {
				if (id) {
					this.rfidList.push(id);
				}
			},
			chooseMat(){
				console.log('我是选择物料')
				uni.navigateTo({
					url:'/pages/taskgroup/my/materialInfo1?lyType='+ this.buildColTask.lyType
				})
			},
			goCheck(item,flag) {
				console.log('我被点击了')
				if(flag == 0){
					let bflx = item.str
					this.buildColTask.scrapStatus = bflx.scrapName
					this.buildColTask.scrapNo = bflx.scrapNo
					this.$http.get('/ot/otLyReldep/list',{
						params:{
							scrapNo:bflx.scrapNo
						}
					}).then(res => {
						if (res.data.success) {
							this.flag++
							// tip.alert('操作成功','success')
							console.log(res, 'builtask数据')
							this.materialType = []
							let arr = res.data.result.records
							for (let i = 0; i < arr.length; i++) {
								let item = {
									num: '',
									unit: '',
									name: arr[i].relDepName,
									str: arr[i]
								}
								this.materialType.push(item)
							}
						} else {
							tip.alert('操作失败', 'error')
						}
					})
				}else if(flag == 1){
					let zrdw = item.str
					this.buildColTask.relDepName = zrdw.relDepName
					this.buildColTask.relDepNo = zrdw.relDepNo
					console.log(this.buildColTask,'责任单位添加')
					this.$http.get('/ot/otLyNgreason/list',{
						params:{
							attr5: this.buildColTask.lyType
						}
					}).then(res => {
						if (res.data.success) {
							this.flag++
							// tip.alert('操作成功','success')
							// console.log(res, '数据')
							this.materialType = []
							let arr = res.data.result.records
							for (let i = 0; i < arr.length; i++) {
								let item = {
									num: '',
									unit: '',
									name: arr[i].ngDesc
								}
								item.str = arr[i]
								this.materialType.push(item)
							}
						} else {
							tip.alert('操作失败', 'error')
						}
					})
				}else if(flag == 2){
					let blyy = item.str
					this.buildColTask.ngDesc = blyy.ngDesc
					this.buildColTask.ngNo = blyy.ngNo
					console.log(this.buildColTask,'不良原因添加')
					this.$http.get('/ot/otLyOper/list').then(res => {
						if (res.data.success) {
							this.flag++
							// console.log(res, '数据')
							this.materialType = []
							let arr = res.data.result.records
							for (let i = 0; i < arr.length; i++) {
								let item = {
									num: '',
									unit: '',
									name: arr[i].operDesc
								}
								item.str = arr[i]
								this.materialType.push(item)
							}
						} else {
							tip.alert('操作失败', 'error')
						}
					})
				}else if(flag == 3){
					// console.log('我再次被点击了')
					let HandleAdvice = item.str
					this.buildColTask.operDesc = HandleAdvice.operDesc
					this.buildColTask.operNo = HandleAdvice.operNo
					console.log(this.buildColTask,'处理建议添加')
					this.materialType = []
					
				}
			},
			Complete(){
				if(!this.buildColTask.ngNum){
					tip.error('请填写数量！')
					return
				}
				if(!this.buildColTask.materialCode){
					tip.error('请选择物料！')
					return
				}
				this.butFlag = true
				this.$http.post('/ot/otLyTask/add',this.buildColTask).then(res => {
					if(res.data.success){
						// this.paizhao(res.data.result)
						uni.showToast({
							title: '操作成功',
							icon: 'none'
						})
						setTimeout(function(){
							uni.navigateBack(1)
						},1500)
					}else{
						this.butFlag = false
						tip.alert(res.data.message,'error')
					}
				})
			},
			paizhao1(){
				let that = this
				let imgUrl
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
								formData: {
									linkLineItemNo: '10',
									biz: UPLOADPATH
								},
							  	success: (uploadFileRes) => {
							  		uni.hideLoading();
							  		let temp = JSON.parse(uploadFileRes.data)
							  		if (temp.success) {
							  			uni.showToast({
							  				title: '上传成功~',
							  				icon: 'none'
							  			})
										console.log("图片上传成功",temp)
										this.buildColTask.linkNo = temp.message
										this.handleFocus = true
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
					return imgUrl;
			},
			paizhao(item){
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
								formData: {
									linkNo: item.taskNo,
									linkType: item.taskType,
									linkLineItemNo: '10',
									biz: UPLOADPATH
								},
							  	success: (uploadFileRes) => {
							  		uni.hideLoading();
									that.butFlag = false
							  		let temp = JSON.parse(uploadFileRes.data)
							  		if (temp.success) {
							  			uni.showToast({
							  				title: '上传成功~',
							  				icon: 'none'
							  			})
										setTimeout(function(){
											uni.navigateBack(1)
										},1500)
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
		},
	}
</script>

<style lang="less" scoped>
    .choose-material{
		width: 144rpx;
		margin-top: 10rpx;
		line-height: 64rpx;
		margin-left: 540rpx;
		font-size:28rpx;
		background-color: rgba(40, 138, 247, 100);
		color: rgba(255, 255, 255, 100);
		border-radius: 20px;
		text-align: center;
	}
    .choose-material1{
		width: 144rpx;
		// margin-top: 10rpx;
		line-height: 64rpx;
		// margin-left: 550rpx;
		font-size:28rpx;
		background-color: rgba(40, 138, 247, 100);
		color: rgba(255, 255, 255, 100);
		border-radius: 20px;
		text-align: center;
	}
	.con-title{
		font-size: 28rpx;
		margin-left: 20rpx;
		margin-top: 15rpx;
	}
	.con-text{
		border: 1px solid rgba(187, 187, 187, 100);
		height: 210rpx;
		width: 634rpx;
		margin: 15rpx 15rpx 20rpx 26rpx;
		padding-left: 2rpx;
	}	
	.text-input-box1{
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-top: 20rpx;
		text-align: end;
		font-size: 28rpx;
		padding: 0 12rpx;
		font-family: PingFangSC-regular;
	}
	.goodsCard{
		position: relative;
		margin: 10rpx 10rpx;
		padding: 10rpx 10rpx;
		line-height: 50rpx;
		border: 1px solid #c3c6c7;
	}
	.goodsCardBut{
		position:absolute;
		right:20rpx;
		bottom: 10rpx;
		width: 144rpx;
		// margin-top: 10rpx;
		line-height: 64rpx;
		// margin-left: 550rpx;
		font-size:28rpx;
		background-color: rgba(40, 138, 247, 100);
		color: rgba(255, 255, 255, 100);
		border-radius: 20px;
		text-align: center;
	}
	.goodsCardNum{
		position:absolute;
		right:20rpx;
		top: 10rpx;
		width: 144rpx;
		// margin-top: 10rpx;
		line-height: 64rpx;
		// margin-left: 550rpx;
		font-size:48rpx;
		// background-color: rgba(40, 138, 247, 100);
		color: #771cff;
		border-radius: 20px;
		text-align: center;
	}
</style>
