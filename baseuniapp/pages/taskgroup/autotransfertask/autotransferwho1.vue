<template>
	<view class="task-wrapper">
		<view v-if="showFlag" class="task-location1">
			请扫描源盛具
		</view>
		<view v-else class="task-location1">
			请扫目的地仓位
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="transferWho"></taskmodule>
		</view>
		<view class="input-RFID">
			<input type="text" placeholder="扫描/输入托盘码" :disabled="disabled"
				style="text-align: center;" v-model="stackNo"  :focus="stackNoFocus" @blur="destroyBroa2" />
			<input type="text" placeholder="扫描/目标仓位"
				style="text-align: center; margin-left: 10rpx; " v-model="binNo"  :focus="binNoFocus" @blur="destroyBroa1" />
				<button type="default" @tap="startYiku()" :disabled="butFlag">确认转移</button>
		</view>
		<scan></scan>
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
						status: 3,
						title: '扫描需要移库的托盘',
					},	
					{
						status: 3,
						title: '扫描目的地仓位',
					}
				],
				stackNo:'',
				rssi:'',
				butFlag:false,
				binNoFocus:false,
				stackNoFocus:false,
				taskYiku:{},
				showFlag:true,
				objectNo:{},
				binNo:'',
				status:'',
				disabled:false
			}
		},
		onLoad(option) {
			this.stackNo = option.stackNo
		},
		onShow() {
			uni.$off('scan')
			console.log("获取焦点")
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
		},
		watch: {
			stackNo: {
				handler(val) {
					this.checkByStackNo()
				},
			},
			binNo: {
				handler(val) {
					this.checkByBinNo()
				},
			},
		},
		onNavigationBarButtonTap(){
			this.objectNo.linkNo = this.stackNo
			this.objectNo.linkType = this.stackNo
			this.objectNo.taskType = this.stackNo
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
			destroyBroa1() {
				this.binNoFocus = false
			},
			destroyBroa2() {
				this.stackNoFocus = false
			},
			focusChang(type){
				if(type == 1){
					this.$nextTick(() => {
						this.binNoFocus = true
					})
				}else if(type == 2){
					this.$nextTick(() => {
						this.stackNoFocus = true
					})
				}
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
						this.pickRfid(id)
					}
				}
			},
			
			pickRfid(id){
				let preAll = this.$store.getters.rfidPre
				let flag = true
				outer:for(let name in preAll){
					let arr = name.split(',')
					for(let i = 0; i < arr.length; i++){
						let item = arr[i]
							let pre = id.substring(0,item.length)
							if(item.indexOf(pre) != -1){
								flag = false
								console.log(pre,'pre')
								if(preAll[name] == 'TP'){
									this.index = 0
									this.stackNo = id
									console.log(item,'托盘码')
									break outer
								}else if(preAll[name] == 'SJ'){
									this.stackNo = id
									break outer
								}else if(preAll[name] == 'KW'){
									this.binNo = id
									break outer
								}
							}else{
								console.log(name,item,'前缀')
							}
					}
				} 
				if(flag){
					tip.error('编码错误')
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
					this.showFlag = true
					return
				}
				let param = {
					params: {
						stackNo: this.stackNo
					}
				}
				this.$http.get('/base/pdaGapi/checkStockByStackNo',param).then(res => {
					if(res.data.success){
						this.showFlag = false
						// this.goWhoNum()
						this.focusChang(1)
						this.disabled=true
					}else{
						this.stackNo = ''
						tip.error(res.data.message)
						this.focusChang(2)
					}
				})
			},1000),
			checkByBinNo: debounce(function() {
				if(!this.binNo){
					return
				}
				if(!this.stackNo){
					tip.error('请先扫描盛具')
					return
				}
				let param = {
					params: {
						binNo: this.binNo
					}
				}
				this.$http.get('/base/pdaGapi/checkByBinNo',param).then(res => {
					if(res.data.success){
						
						// this.goWhoNum()
					}else{
						this.binNo = ''
						tip.error(res.data.message)
					}
				})
			},1000),
			
			startYiku(){
				if(!this.binNo || !this.stackNo){
					tip.error('盛具/托盘不能为空')
					return
				}
				let param = {
					params: {
						tarStorage: this.binNo,
						stackNo: this.stackNo
					}
				}
				this.butFlag = true
				this.$http.get('/busi/busiTaskYiku/addZTyiku',param).then(res => {
					if(res.data.success){
						tip.success('操作成功')
						setTimeout(function(){
							uni.navigateBack(1)
							this.butFlag = false
						},1500)
					}else{
						this.binNo = ''
						this.butFlag = false
						tip.error(res.data.message)
					}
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
