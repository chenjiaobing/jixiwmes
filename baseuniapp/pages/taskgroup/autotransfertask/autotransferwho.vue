<template>
	<view class="task-wrapper">
		<view class="task-location1">
			请扫描源盛具
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="transferWho"></taskmodule>
		</view>
		<view class="input-RFID">
			<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/输入托盘码"
				style="text-align: center; " v-model="stackNo" />
				<button type="default" @tap="startYiku()">开始转移</button>
		</view>
		<scan :rfidType="rfidType"></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import scan from '@/components/scan.vue';
	import tip from '@/common/util/tip.js';
	import {
		debounce
	} from '@/common/util/tools.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				transferWho: [{
						status: 2,
						title: '请扫描托盘/库位',
					},	
					{
						status: 3,
						title: '输入移库数量，选择移库原因，拍照',
					},
					{
						status: 3,
						title: '扫描目标库位',
					}
				],
				stackNo:'',
				tarStackNo:'',
				rssi:'',
				taskYiku:{},
				showFlag:true,
				rfidType:'TP,SJ',
				objectNo:{}
			}
		},
		onLoad(option) {
			this.taskYiku = JSON.parse(option.item)
			console.log(this.taskYiku,'详情')
		},
		onShow() {
			this.$store.commit("SET_RFID_TYPE",this.rfidType)
			uni.$off('scan')
			console.log("获取焦点")
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
			this.getTaskYikuList()
		},
		watch: {
			stackNo: {
				handler(val) {
					this.checkByStackNo()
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
				uni.$off('scan')
				console.log("获取焦点")
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId(data.code)
				})
			},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa() {
				console.log("失去焦点")
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId(data.code)
				})
				this.rssi = ''
			},
			getScanId(id, newRssi) {
				if (id) {
					if (!this.rssi || newRssi < this.rssi) {
						this.rssi = newRssi
						console.log(id, '监听事件')
						if(!this.stackNo){
							this.stackNo = id
						}else{
							this.tarStackNo = id
						}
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
				if(!this.stackNo){
					return
				}
				let param = {
					params: {
						taskId:this.taskYiku.id,
						stackNo: this.stackNo
					}
				}
				this.$http.get('/base/pdaGapi/checkStoreIsExist',param).then(res => {
					if(res.data.success){
						this.showFlag = false
						this.taskYiku = res.data.result
						this.goWhoNum()
					}else{
						this.stackNo = ''
						tip.error(res.data.message)
					}
				})
			},1000),
			getTaskYikuList() {
			  this.$http.get('/busi/busiTaskYiku/getWwcList', {
				  params:{
					  taskNo:this.taskYiku.taskNo,
					  operUser: this.$store.getters.username
				  }
			 }).then(res => {
			 	if (res.data.success) {
			 		console.log(res.data.result, '数据')
			 		let arr = res.data.result
					if(arr && arr.length > 0){
						this.taskYiku = arr[0]
						if(this.taskYiku.stackNo){
							this.stackNo = this.taskYiku.stackNo
						}
					}else{
						this.getTaskYikuList1()
					}
			 	} else {
			 		tip.alert('操作失败', 'error')
			 	}
			 })
			},
			
			getTaskYikuList1() {
			  this.$http.get('/busi/busiTaskYiku/getWwcList1', {
			 }).then(res => {
			 	if (res.data.success) {
			 		console.log(res.data.result, '数据')
			 		let arr = res.data.result
					if(arr && arr.length > 0){
						tip.success('移库任务已收取完')
						setTimeout(function(){
							uni.navigateTo({
								url:'/pages/taskgroup/autotransfertask/scanlocationwho'
							})
							// uni.navigateTo({
							// 	url:'/pages/taskgroup/my/center'
							// })
						},1500)
					}else{
						tip.error('移库任务已完成')
						setTimeout(function(){
							uni.navigateBack(1)
						},1500)
					}
			 	} else {
			 		tip.alert('操作失败', 'error')
			 	}
			 })
			},
			startYiku(){
				uni.navigateTo({
					url:'/pages/taskgroup/autotransfertask/scanlocationwho'
				})
			},
			goWhoNum(){
				let item = JSON.stringify(this.taskYiku)
				uni.navigateTo({
					url:'/pages/taskgroup/autotransfertask/transfernumwho?taskYiku='+item
				})
			}
		}
	}
</script>

<style lang="less" scoped>
	.task-location1{
		width: 695rpx;
		height: 338rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		line-height: 338rpx;
		justify-content: center;
		text-align: center;
		font-size: 40rpx;
		margin-top: 20rpx;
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
</style>
