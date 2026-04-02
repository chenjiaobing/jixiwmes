<template>
	<view class="task-wrapper">
		<view class="task-top-info">
				<view class="info-detail">
					物料件号：<text>{{taskYiku.materialCode}}</text>
				</view>
				<view class="info-detail">
					物料名称：<text>{{taskYiku.materialName}}</text>
				</view>
				<view class="info-detail">
					生产日期:<text>{{taskYiku.imBatchNo}}</text>
				</view>
				<view class="info-detail">
					供应商编码：<text>{{taskYiku.supplierCode}}</text>
				</view>
				<view class="info-detail">
					供应商名称：<text>{{taskYiku.supplierName}}</text>
				</view>
				<view class="info-detail">
					托盘码：<text>{{taskYiku.stackNo}}</text>
				</view>
				<view class="info-detail">
					库位：<text>{{taskYiku.sourceStorage}}</text>
				</view>
				<view class="info-detail">
					数量：<text>{{taskYiku.taskNum}}{{taskYiku.taskUnit}}</text>
				</view>
			</view>
			<view v-if="showFlag" class="border-goods-type">
				<view class="transfer-detail">
						<view class="transfer-num">
							移库数量：
						</view>
						<input type="number" pattern="\d*"
						v-model="taskYiku.completeNum" placeholder="请输入移库数量" 
						placeholder-class="phc" style="padding-left: 10rpx;":disabled="inputFlag"/>
				</view>
				
				<view class="goods-type" v-for="(item,index) in yikuDesc" :key="index">
					<button  @tap="selectYikuDesc(item)" v-bind="item">{{item.value}}</button>
				</view>
			</view>
			<view  v-if="!showFlag" class="border-goods-type">
				<view class="task-min-location1">
					请扫描目标盛具
					<view v-if="tjsj.traName">建议使用{{ tjsj.traName ? tjsj.traName : "托盘" }}</view>
					<view v-if="tjsj.atra">
						位置{{ tjsj.atra ? tjsj.atra : "" }}
					</view>
				</view>
			</view>
			<view class="border-process">
				<taskmodule :scanProcess="transNumWho"></taskmodule>
			</view>
			<view class="input-RFID">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/输入盛具码"
				style="text-align: center;margin-left: 30rpx; "  v-model="tarStackNo" />
			</view>
			<scan :rfidType="rfidType"></scan>
		<Ywatermark></Ywatermark> </view>
</template>

<script>
	import scan from '@/components/scan.vue';
	import tip from '@/common/util/tip.js';
	import {
		SYS_ALL_DICT_ITEMS,
		UPLOADPATH,
		ACCESS_TOKEN
	} from "@/common/util/constants";
	import {
		debounce
	} from '@/common/util/tools.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				yikuDesc: uni.getStorageSync(SYS_ALL_DICT_ITEMS).yiku_desc,
				transferReason:[{
						name: "移库原因1",
						num: '',
						unit: '',
					},
					{
						name: "移库原因2",
						num: '',
						unit: '',
					},
					{
						name: "移库原因3",
						num: '',
						unit: '',
					},
					{
						name: "移库原因4",
						num: '',
						unit: '',
					},
				],
				showFlag:true,
				transNumWho: [{
						status: "1",
						title: ' 请扫描托盘/库位',
					},
					{
						status: "2",
						title: '输入移库数量，选择移库原因，拍照',
					},
					{
						status: "3",
						title: '扫描目标库位',
					}
				],
				taskId:'',
				taskYiku:{},
				materialCode:'',
				baseIp:uni.getStorageSync('baseIp'),
				tarStackNo:'',
				tjsj: {
					traName:'',
					atra:''
				},
				objectNo:{},
				rfidType:'TP,SJ',
				inputFlag:true
			}
		},
		onLoad(option) {
			this.taskYiku = JSON.parse(option.taskYiku)
			if(!this.taskYiku.completeNum){
				this.inputFlag = false
				this.taskYiku.completeNum = this.taskYiku.taskNum
			}
			console.log(this.taskYiku,'详情')
		},
		onHide(){
			uni.$off('scan')
		},
		onShow(){
			this.$store.commit("SET_RFID_TYPE",this.rfidType)
			uni.$off('scan')
			console.log("获取焦点")
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
		},
		watch: {
			tarStackNo: {
				handler(val) {
					this.updateStore()
				},
			},
		},
		onNavigationBarButtonTap(){
			this.objectNo.linkNo = this.taskYiku.taskNo
			this.objectNo.linkType = this.taskYiku.taskType
			this.objectNo.taskType = this.taskYiku.taskType
			console.log(this.objectNo,"我被点击了")
			this.goAbnormal()
		},
		methods: {
			// 输入框获取焦点时注册监听广播事件
			registerBroa() {
			},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa() {
				this.rssi = ''
			},
			getScanId(id, newRssi) {
				if (id) {
					if (!this.rssi || newRssi < this.rssi) {
						this.rssi = newRssi
						console.log(id, '监听事件')
						this.tarStackNo = id
					}
				}
			},
			goAbnormal(){
				let item1 = JSON.stringify(this.objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			checkByStackNo: debounce(function() {
				if(!this.tarStackNo){
					return
				}
				this.updateTaskYiku()
			},1000),
			selectYikuDesc(item){
				this.taskYiku.yikuDesc = item.value
				console.log(item,'我被点击了')
				this.getTjSj()
				this.onGetImgClick()
			},
			getTaskYikuById(){
				let param = {
					params: {
						id:this.taskId
					}
				}
				this.$http.get('/busi/busiTaskYiku/queryById',param).then(res => {
					if(res.data.success){
						this.taskYiku = res.data.result
					}else{
						this.tarStackNo = ''
						tip.error(res.data.message)
					}
				})
			},
			goScanWhoLocation(){
				
			},
			 onGetImgClick: function() {
				 let that = this
					uni.chooseImage({
					  sizeType: ['original'], //original 原图，compressed 压缩图，默认二者都有
					  sourceType: ['album','camera'], //album 从相册选图，camera 使用相机，默认二者都有。如需直接开相机或直接选相册，请只使用一个选项
					  success: res => {
						uni.uploadFile({
						  url: `${that.baseIp}/sys/common/upload`, //接口
						  filePath: res.tempFilePaths[0],
						  formData: {
							linkNo:that.taskYiku.taskNo,
							linkType:that.taskYiku.taskType,
							biz: UPLOADPATH
						  },
						  name: 'file',
						  header:{
							'X-Access-Token':uni.getStorageSync(ACCESS_TOKEN)
						  },
						  file:res.tempFiles[0],
						  success: res => {
							tip.success('上传成功')
							this.showFlag = false
						  },
						  fail: err => {
							tip.error('上传失败')
						  }
						})
					  }
					})
				  },
				updateStore: debounce(function() {
					if(!this.tarStackNo){
						return
					}
					let param = {
						params: {
							stackNo: this.tarStackNo
						}
					}
					
					this.$http.get('/base/pdaGapi/checkByStackNo',param).then(res => {
						if(res.data.success){
							this.taskYiku.tarStackNo = this.tarStackNo
							this.updateTaskYiku()
						}else{
							this.tarStackNo = ''
							tip.error(res.data.message)
						}
					})
				},1000),
			getTjSj(){
				let param = {
					params: {
						warehouseCode:this.taskYiku.warehouseCode,
						materialCode: this.taskYiku.materialCode,
						supplierCode: this.taskYiku.supplierCode, 
						storageType: this.taskYiku.attr1,
						stackNo: this.taskYiku.stackNo 
					}
				}
				this.$http.get('/busi/busiTaskYiku/getTjSj',param).then(res => {
					if(res.data.success){
						this.tjsj = res.data.result
					}
				})
			},
			getTaskYikuList() {
			  this.$http.get('/busi/busiTaskYiku/getWwcList', {
			 }).then(res => {
			 	if (res.data.success) {
			 		console.log(res.data.result, '数据')
			 		let arr = res.data.result
					if(arr && arr.length > 0){
						tip.success('保存成功')
						setTimeout(function(){
						this.showFlag = true
							uni.navigateBack(1)
						},1500)
					}else{
						tip.success('移库任务已收取完')
						setTimeout(function(){
						this.showFlag = true
							uni.navigateTo({
								url:'/pages/taskgroup/autotransfertask/scanlocationwho'
							})
						},1500)
					}
			 	} else {
			 		tip.alert('操作失败', 'error')
			 	}
			 })
			},
			  updateTaskYiku(){
				  let that = this
				  this.$http.post('/busi/busiTaskYiku/updateTaskYiku',this.taskYiku).then(res => {
					if(res.data.success){
						this.getTaskYikuList()
					}else{
						this.showFlag = true
						this.tarStackNo = ''
						tip.error(res.data.message)
					}
				  })
			  }
		}
	}
</script>

<style lang="less" scoped>

	.color-blue{
		color: #007AFF;
		}
	.transfer-detail{
		display: flex;
		justify-content: space-around;
		margin-top: 30rpx;
		margin-left: 20rpx;
		margin-bottom: 30rpx;
		font-size: 52rpx;
		input{
			width: 340rpx;
			height: 76rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}
	}
	.process-four{
			width: 672rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			margin-top: 20rpx;	
		}
	.task-min-location1{
		width: 695rpx;
		// height: 92rpx;
		// border: 1px solid rgba(187, 187, 187, 100);
		text-align: center;
		line-height: 52rpx;
		font-size: 42rpx;
		margin-top: 30rpx;
		margin-bottom: 40rpx;
	}
	.input-RFID {
		margin-top: 30rpx;
		display: flex;

		input {
			font-size: 28rpx;
			width: 230rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}

		button {
			width: 240rpx;
			line-height: 74rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			margin-left: 30rpx;
		}
	}
	.goods-type {
		display: flex;
		button {
			width: 304rpx;
			line-height: 100rpx;
			border-radius: 20rpx;
			background-color: rgba(40, 138, 247, 100);
			color: rgba(255, 255, 255, 100);
			margin: 20rpx;
		}

		.orangeButton {
			background-color: rgba(255, 154, 59, 100);
		}
		.redButton {
			background-color: #FF0000;
		}
	}
</style>
