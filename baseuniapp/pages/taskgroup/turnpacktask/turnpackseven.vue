<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail1">
				商品名称：<text>{{this.taskIm.query09}}</text>
			</view>
			<view class="info-detail">
				翻包单号：<text>{{this.taskIm.query01}}</text>
			</view>
			<view class="info-detail">
				盛具类型：<text>{{this.taskIm.query15}}</text>
			</view>
			<view class="info-detail">
				盛具码：<text>
			<input type="text" placeholder="扫描/盛具码" style="text-align: center; " v-model="containerNo" /></text>
			</view>
		</view>
		<view class="goods-location">
			<view class="goods-deta">
				<view class="goodsone">
					数量：<text>{{this.taskIm.query06}}</text>
				</view>
				<!-- <view class="con1">
					适用盛具：<text>{{this.taskIm.query15}}</text>
				</view> -->
			</view>
			<view class="put-box">
				<view class="put-ru">
					<image style="width:390rpx; height: 200rpx; background-color: #eeeeee;" :src="stackImg" @click="getImgIndex(stackImg)"></image>
				</view>
				<view class="turn-con">
					<view class="tu-num">
						本次翻包数量
					</view>
					<input type="number" pattern="\d*" placeholder="翻包数量" style="text-align: center; " v-model="fbNum" :disabled="true"/>
				</view>
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<button v-if="buttonFlag" class="confirm-btn" @click="fulfillFanbao()" :disabled="butDisabled">
			确定
		</button>
		<button v-else class="confirm-btn" @click="returnPerPage()">
			返回
		</button>
		<view class="button_to" v-if="isPrint == '1'">
			<button class="btn" @tap="goPrint()">
				再次打印
			</button>
		</view>
		<unipoPup ref="popup" type="center" :maskClick="false">
			<view class="check-tip-box">
				<view class="image-container">
					<image src="../../../static/popimages/warning.png" mode=""></image>
				</view>
			<view class="check-text">
				盛具未装满！是否继续装载？
			</view>
			<view class="btn-container">
				<button type="default" class="no" @click="goCollect(0)">否</button>
				<button type="default" class="yes" @click="goCollect(1)">是</button>
			</view>
		</view>
		</unipoPup>
		<scan :rfidType="rfidType"></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import unipoPup from '../../../components/uni-popup/uni-popup.vue'
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import {
		TASK_TYPE,
		TASK_TYPES
	} from "@/common/util/constants";
	import {
		debounce
	} from '@/common/util/tools.js';
	import scan from '@/components/scan.vue';
	export default {
		components: {
			scan,unipoPup
		},
		data() {
			return {
					// turnSix: [],
					turnFir: [],
					scanProcess: [],
					taskIm: {},
					flowList: [],
					stackNo: '',
					binNo: '',
					rssi: '',
					taskInfo: {},
					taskList: [],
					showTaskList: [],
					itemArray: [],
					flag: false,
					binRFID: '',
					status: 0,
					objectNo:{},
					butDisabled:false,
					fbNum:'',
					stackImg:'',
					itemObj:'',
					containerNo: '',
					containerNo1: '',
					rfidType:'SJ',
					isPrint:'0',
					hisId:'',
					buttonFlag:true
			}
		},
		watch: {
			containerNo: {
				handler(val) {
					if(val){
						this.containerNo1 = this.containerNo
						this.getContainerType(val)
					}
				},
			}
		},
		onLoad(option) {
			this.taskIm = JSON.parse(option.task)
			// console.log(this.taskIm,'lalala')
			this.taskIm.listType = uni.getStorageSync(TASK_TYPE)
			this.getFlowList()
			this.getStackImg()
			let title1 = this.taskIm.query08
			// 设置顶部导航栏内容
			uni.setNavigationBarTitle({
								title:'翻包任务'+' ('+ title1 +')'
							})
		},
		onHide() {
			// 页面隐藏销毁监听
			uni.$off('scan')
		},
		onShow() {
			// 注册监听前先销毁监听
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId2(data.code)
			})
			this.$store.commit("SET_RFID_TYPE",this.rfidType)
		},
		onNavigationBarButtonTap(){
			this.objectNo.linkNo = this.taskIm.query01
			this.objectNo.linkType = this.taskIm.query02
			this.objectNo.lineItemNo = this.taskIm.query17
			this.objectNo.taskType = this.taskIm.query18
			console.log(this.objectNo,"我被点击了")
			this.goAbnormal()
		},
		methods: {
			getImgIndex(url){
				let imgArr = [url]
				console.log(url,'qweqwe')
				uni.previewImage({
					urls:imgArr,
					current:url
				})
			},
			getStackImg(){
				let that = this
				let param = {
					params:{
						taskNo:this.taskIm.query03,
						queryType:'imgPath'
					}
				}
				this.$http.get('/base/pdaGapi/getImType',param).then(res => {
					if(res.data.success){
						that.stackImg = api.getFileAccessHttpUrl(res.data.result)
						console.log(that.stackImg,'仓储附件')
					}else{
						tip.alert('操作失败','error')
					}
				})
			},
			goAbnormal(){
				let item1 = JSON.stringify(this.objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			getContainerType:debounce(function(val){
				this.$http.get('/base/pdaPapi/getContainerType',{
					params:{
						stackNo:this.containerNo,
						linkNo:this.taskIm.query01
						,taskNo:this.taskIm.query03
					}
				}).then(res => {
					if(res.data.success){
						this.fbNum = res.data.result
					}else{
						this.containerNo = ''
						this.fbNum = ''
						tip.error(res.data.message)
					}
				})


			},1000),
			getFlowList() {
				let param = {
					listType: this.taskIm.listType + '_flowList',
					query02: this.taskIm.imNo
				}
				api.getFlowList(param).then(res => {
					this.flowList = res
				})
			},
			returnPerPage(){
				uni.navigateBack(1)
			},
			getFbNumByTaskNo(){
				let item = {
					taskNo: this.taskIm.query03
				}
				api.getFbNumByTaskNo(item).then(res => {
					if(res.data.success){
						this.fbNum = res.data.result
					}
				})
			},
			// 点击确定的时候 完成当前翻包任务，同时进行打印
			fulfillFanbao(){
				if(!this.containerNo){
					tip.error('未扫描盛具码')
					return
				}
				if(!this.fbNum || this.fbNum <= 0){
					tip.error('翻包数量错误')
					return
				}
				this.hisId = ''
				this.butDisabled = true
				let param = {
					listType: this.taskIm.listType + '_fulfil',
					query01: this.taskIm.query01,
					query02: this.taskIm.query02,
					query03: this.taskIm.query03,
					query04: this.containerNo,
					query05: this.fbNum
				}
				api.postAction(param).then( res => {
					if(res.data.success){
						this.containerNo = ''
						this.fbNum = '0'
						// 同时进行打印
						// let pages = getCurrentPages();
						// let prevPage = pages[pages.length - 2]; //上一个页面
						// prevPage.taskList = []
						this.butDisabled = false
						this.buttonFlag = false
						if(res.data.result.isPrint == '1'){
							let fbItem = JSON.stringify(res.data.result)
							this.isPrint = res.data.result.isPrint
							this.itemObj = fbItem
							uni.navigateTo({
								url:'/pages/print/myprint1?printStr='+fbItem+'&returnPage=1'
							})
						}else{
							this.hisId = res.data.result.dataId
							tip.success('操作成功')
							this.$refs.popup.open();
						}
					}else{
						this.butDisabled = false
						tip.error(res.data.message)
						setTimeout(function(){
							uni.navigateBack(1)
						},1500)
					}
				})
			},
			// 生成下一任务
			generateTaskNext(){
				let param = {
					listType: 'generate_task',
					query01: this.taskIm.query01,
					query02: this.hisId,
				}
				api.postAction(param).then( res => {
					if(res.data.success){
						this.$refs.popup.close()
						this.hisId = ''
						// 同时进行打印
						if(res.data.result.isPrint == '1'){
							let fbItem = JSON.stringify(res.data.result)
							this.isPrint = res.data.result.isPrint
							this.itemObj = fbItem
							uni.navigateTo({
								url:'/pages/print/myprint1?printStr='+fbItem+'&returnPage=1'
							})
						}else{
							tip.success('操作成功')
						}
					}else{
						tip.error(res.data.message)
					}
				})
			},
			goPrint(){
				uni.navigateTo({
					url:'/pages/print/myprint1?printStr='+ this.itemObj+'&returnPage=1'
				})
			},

			getScanId2(id, newRssi) {
				if (id) {
					if (!this.rssi || newRssi < this.rssi) {
						this.rssi = newRssi
						console.log(id, '监听事件')
						this.pickRfid(id)
					}
				}
			},
			goCollect(e){
				if(e == 0){
					// 调用生成任务接口
					this.generateTaskNext()
				}else if(e == 1){
					this.$refs.popup.close()

					let pages = getCurrentPages(); //获取所有页面栈实例列表
					let nowPage = pages[pages.length - 1]; //当前页页面实例
					let prevPage = pages[pages.length - 2]; //上页页面实例
					prevPage.$vm.containerNo1 = this.containerNo1
					prevPage.$vm.materialCode = this.taskIm.query08
					// prevPage.$vm.tiems = this.taskIm.query11 // add wu jun yang 如果需要继续装载，则往回传一个批次字段
					//uni.navigateTo跳转的返回，默认1为返回上一级
					uni.navigateBack({
					  delta: 1
					});
				}
			},
			pickRfid(id){
				let preAll = this.$store.getters.rfidPre
				outer:for(let name in preAll){
					let arr = name.split(',')
					for(let i = 0; i < arr.length; i++){
						let item = arr[i]
							let pre = id.substring(0,item.length)
							if(item.indexOf(pre) != -1){
								if(preAll[name] == 'TP'){
									this.containerNo = id
									break outer
								}else if(preAll[name] == 'SJ'){
									this.containerNo = id
									break outer
								}else if(preAll[name] == 'KW'){
									this.containerNo = id
									break outer
								}
							}else{
								console.log(name,item,'前缀')
							}
					}
				}
			},
		}
	}
</script>

<style lang="less" scoped>
	.info-detail1{
		margin-top: 30rpx;
		padding-left: 10rpx;
		font-size: 28rpx;
		font-family: PingFangSC-regular;
		text {
				float: right;
				margin-left: 60rpx;
			}

	}
 .goods-location{
	 width: 690rpx;
	 height: 390rpx;
	 border: 1px solid rgba(187, 187, 187, 100);
	 margin-top: 20rpx;
 }
 .goods-deta{
	 height: 67rpx;
	 border-bottom: 1px solid rgba(187, 187, 187, 100);
	 display: flex;
	 justify-content: space-between;
	 font-size: 30rpx;

 }
 .goodsone,.con1{
	 margin: 10rpx 20rpx 20rpx 30rpx;
 }
 .put-box{
	 display: flex;
	 flex-direction: column;
 }
 .put-ru{
	 // margin-left: 30rpx;
		margin-left: 300rpx;
	 // margin-top: 20rpx;
	 font-size: 28rpx;
		img{
			width: 690rpx;
			height: 310rpx;
		}
 }
 .turn-con{
	 // margin-top: 150rpx;
	 display: flex;
	 align-items: center;
	 justify-content: space-around;
	 font-size: 40rpx;
	 input{
		 width: 336rpx;
		 height: 88rpx;
		 border: 1px solid rgba(187, 187, 187, 100);
	 }
 }

 .act-situation{
	 margin-top: 30rpx;
	 display: flex;
	 justify-content: space-between;
 }
  .act-first-line{
	  padding-bottom: 20rpx;
  }
  .footer-tips{
	  margin-top: 20rpx;
	  margin-left: 50rpx;
  }
  .tips-info{
	  padding-top: 20rpx;
  }
  .button_to{
  	width: 100%;
  	height: 150rpx;
  	display: flex;
  	align-items: center;
  	bottom: 0;
  	left: 0;
  	background: #fff;
  	padding: 30rpx;
  	box-shadow: 0 0 3px #eee;
  }
  .btn {
  	height: 70rpx;
  	width: 100%;
  	line-height: 70rpx;
  	color: #FFF;
  	border-radius: 40rpx;
  	background: #FA8A62;
  }
	.check-tip-box{
		 width: 574rpx;
		 height: 448rpx;
		 background-color: #FFFFFF;
		 padding-top: 20rpx;
	}
	.image-container{
		 width: 198rpx;
		 height: 198rpx;
		 margin-left: 180rpx;
		 margin-bottom: 30rpx;
		   image{
			   width: 100%;
			   height: 100%;
		   }
	}
	.check-text{
		 font-size: 36rpx;
		 text-align: center;
		 margin-bottom: 40rpx;
	}
	.btn-container{
		 display: flex;
		 button{
			 width: 202rpx;
			 height: 94rpx;
			 color: #FFFFFF;
			 font-size: 40rpx;
		 }
	}
	.no{
		background-color: rgba(255, 0, 0, 100);

	}
	.yes{
		 background-color: rgba(40, 138, 247, 100);
	}
</style>
