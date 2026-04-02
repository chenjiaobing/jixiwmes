<template>
	<view class="task-wrapper">
		<view>
			<view class="text-input-box">
				<view>
					请扫描子件盛具：
				</view>
				<input type="text" placeholder="请输入加工单号" v-model="stackNo" 
				@focus="registerBroa"  @blur="destroyBroa"  confirm-type="search"/>
			</view>
			<view class="text-input-box">
				<view>
					未清数量：
				</view>
				<input :disabled="true" type="number" pattern="\d*" placeholder="请输入未清数量" v-model="wqPlanNum" />
			</view>
			<view class="text-input-box">
				<view>
					总成件号
				</view>
				<input :disabled="true" type="text" placeholder="请输入总成件号" v-model="offlineScanList.markNo"/>
			</view>
			<view class="mid-line"></view>
			
				<view class="footer">
					<view class="footer-t3">
						物料件号
					</view>
					<view class="footer-t3">
						单个需求数量
					</view>
					<view class="footer-t3">
						未清数量
					</view>
					<view class="footer-t3">
						已上线数
					</view>
				</view>
				<view :class="item.attr7 ? 'footer1' : 'footer2'" v-for="(item,index) in workSonList" :key="item.materialCode">
					<view class="footer-b9">
						{{item.materialCode}}
					</view>
					<view class="footer-b9">
						{{item.attr1}}
					</view>
					<view class="footer-b9">
						{{(new Number(item.attr1) * new Number(work.planNum)) - item.completeNum}}
					</view>
					<view class="footer-b9">
						{{item.completeNum}}
					</view>
				</view>
			<view class="mid-line"></view>
			<view class="footer">
				<view class="footer-t3">
					物料件号
				</view>
				<view class="footer-t3">
					托盘编码
				</view>
				<view class="footer-t3">
					占用数
				</view>
				<view class="footer-t3">
					良品数
				</view>
				<view class="footer-t3">
					剩余数
				</view>
			</view>
			<view class="footer" v-for="(item,index) in showList" :key="index">
				<view class="footer-b8">
					{{item.materialCode}}
				</view>
				<view class="footer-b8">
					{{item.stackNo.substring((item.stackNo.length >= 6 ? item.stackNo.length-6 : 0))}}
				</view>
				<view class="footer-b8">
					{{item.stockNum}}
				</view>
				<view class="footer-b8">
					{{item.useableNum}}
				</view>
				<view class="footer-b8">
					{{item.zeroBoxNum}}
				</view>
			</view>
		</view>
		
		<unipoPup ref="popup" type="center">
			<view class="check-tip-box">
				<view class="image-container">
					<image src="../../../static/popimages/warning.png"></image>
				</view>
				<view class="check-text">
					当前托盘有良品库存请勿使用！
					<view  v-for="(item,index) in lpStockList" :key="index">
						{{item.materialCode}}:{{item.useableNum}}({{item.unit}})
					</view>
				</view>
				<view class="btn-container">
					<button type="default" class="no" @click="goCollect(0)">确认</button>
				</view>
			</view>
		</unipoPup>
		<scan></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import unipoPup from '../../../components/uni-popup/uni-popup.vue'
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import {dateFormat} from '@/common/util/tools.js'
	import {
		debounce
	} from '@/common/util/tools.js';
	export default {
		components: {
			scan,
			unipoPup
		},
		data() {
			return {
				flowList:[
					{
						status:"2",
						title:"请扫描子件号确认！"
					}
				],
				workNo:'',
				buttonFlag:false,
				workSonList:[],
				work:{},
				wqPlanNum:0,
				stackNoList:[],
				lpStockList:[],
				offlineScanList:{
					macId:'',
					operResult:'0',
					markNo:'',
					markType:'',
					createTime:''
				},
				showList:[],
				index:1,
				workInput: true,
				stackNo:'',
				isActFlag: false
			}
		},
		onLoad(option){
			this.workNo = option.workNo
			this.getWorkList()
		},
		onShow(){
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		watch: {
			stackNo: {
				handler(val) {
					if(val){
						this.getSonGoodsNoNum()
					}
				},
			}
		},
		methods: {
			destroyBroa() {
			},
			destroyBroa1() {
			},
			destroyBroa2() {
			},
			registerBroa() { // 仓位
				console.log("获取焦点")
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId(data.code)
				})
			},
			registerBroa1() { // 仓位
				console.log("获取焦点")
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId1(data.code)
				})
			},
			registerBroa2() { // 仓位
				console.log("获取焦点")
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId2(data.code)
				})
			},
		refresh(){
			this.workSonList = []
			this.isActFlag = false
			this.stackNoList = []
		},
		getScanId(id, newRssi) {
			if (id) {
				this.stackNo = id
			}
		},
		getScanId1(id, newRssi) {
			if (id) {
				this.offlineScanList.macId = id
			}
		},
		getScanId2(id, newRssi) {
			if (id) {
				this.offlineScanList.markType = id
			}
		},
		getWorkList() {
			this.$http.get('/busi/busiWork/queryByWorkNo',{
				params:{
					workNo: this.workNo
				}
			}).then(res => {
				if(res.data.success){
					this.workInput = false
					this.work = res.data.result
					this.workSonList = res.data.result.busiWorkInfoList
					this.wqPlanNum = new Number(this.work.planNum) - new Number(this.work.conpleteNum) 
					this.offlineScanList.operResult = Math.min(this.wqPlanNum,this.work.attr5)
					this.offlineScanList.markNo = this.work.workGoodsNo
					let flag = true
					for(let i = 0; i < this.workSonList.length; i++){
						let workInfo = this.workSonList[i]
						if(workInfo.planNum <= workInfo.completeNum){
							workInfo.attr7 = 'true'
						}else{
							flag = false
						}
					}
					if(flag){
						this.isActFlag = true
						console.log('数量已满足')
					}
					this.stackNo = ''
				}else{
					tip.error(res.data.message)
				}
			})
		},
		getSonGoodsNoNum: debounce(function() {
			if(this.wqPlanNum == 0){
				tip.success('分装任务已完成')
				this.stackNo = ''
				return
			}
			if(this.isActFlag){
				// tip.success('数量已满足')
				// this.stackNo = ''
				// return
			}
			
			this.$http.get('/busi/busiWork/getSonGoodsNoNum',{
				params:{
					workNo: this.workNo,
					stackNo: this.stackNo
				}
			}).then(res => {
				if(res.data.success){
					this.lpStockList = []
					this.getWorkList()
					let arr = res.data.result
					let flag = false
					for(let i = 0; i < arr.length; i++){
						let item = arr[i]
						if('lp' == item.storageType){
							flag = true
							this.lpStockList.push(item)
						}
					}
					if(flag){
						this.openError()
					}
					this.showList = arr
				}else{
					this.getWorkList()
					this.stackNo = ''
					tip.error(res.data.message)
				}
			})
		},1000),
		openError() {
			this.$refs.popup.open();
		},
		openColse() {
			this.$refs.popup.close()
		},
		goCollect(){
			this.openColse()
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
								this.offlineScanList.markType = id
								console.log(item,'托盘码')
								break outer
							}else if(preAll[name] == 'SJ'){
								this.offlineScanList.markType = id
								break outer
							}else if(preAll[name] == 'KW'){
								this.offlineScanList.macId = id
								break outer
							}
						}else{
							console.log(name,item,'前缀')
						}
				}
			} 
			if(flag){
				this.offlineScanList.markNo = id
				console.log(id,'商品码')
			}
		},
	     }
	  }
</script>

<style lang="less" scoped>
	.mid-line{
		width: 700rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
	}
	.footer{
		display: flex;
		justify-content: space-between;
		font-size: 28rpx;
	}
	.footer2{
		display: flex;
		justify-content: flex-start;
		font-size: 28rpx;
	}
	.footer1{
		display: flex;
		justify-content: space-between;
		font-size: 28rpx;
		color: #00aa00;
	}
	.footer-t1,
	.footer-t2,
	.footer-t3{
		margin-top: 20rpx;
	}
	.footer-b1,
	.footer-b2,
	.footer-b3{
		padding-top: 15rpx;
	}
	.footer-b8{
		padding-top: 15rpx;
	}
	.footer-b8:nth-child(1){
		flex-grow:0.2
	}
	.footer-b8:nth-child(2){
		flex-grow:0.3
	}
	.footer-b8:nth-child(3){
		flex-grow:0.5
	}
	.footer-b8:nth-child(4){
		flex-grow:0.5
	}
	.footer-b8:nth-child(5){
		flex-grow:0.5
	}
	
	.footer-b9{
		padding-top: 15rpx;
	}
	.footer-b9:nth-child(1){
		flex-grow:1
	}
	.footer-b9:nth-child(2){
		flex-grow:1
	}
	.footer-b9:nth-child(3){
		flex-grow:1
	}
	.footer-b9:nth-child(4){
		flex-grow:1
	}
	.footer-b9:nth-child(5){
		flex-grow:0
	}
	.footer-b4{
		color: green;
		padding-top: 15rpx;
	}
	.footer-b5{
		color: red;
		padding-top: 15rpx;
	}
	.footer-t1{
		margin-left: 50rpx;
		width: 100rpx;
		text-align: center;
	}
	.footer-b1{
		width: 260rpx;
		text-align: center;
	}
	.footer-t2{
		margin-left: 20rpx;
	}
	.footer-b2{
		margin-right: 153rpx;
		margin-left: 40rpx;
		width: 80rpx;
		text-align: center;
	}
	.footer-t3{
		padding-right: 30rpx;
	}
	 .footer-b3{
		 padding-left: 10rpx;
		 padding-right: 40rpx;
	 }
	 .aaaa{
		 position: relative;
	.total-num{
		position: relative;
		top: -40rpx;
		left: 500rpx;
	}
	 }
	.check-tip-box {
		width: 574rpx;
		// height: 448rpx;
		background-color: #FFFFFF;
		padding-top: 20rpx;
		border-radius: 25px;
	}
	.image-container {
		width: 198rpx;
		height: 198rpx;
		margin-left: 180rpx;
		margin-bottom: 30rpx;

		image {
			width: 100%;
			height: 100%;
		}
	}
	.btn-container {
		display: flex;

		button {
			width: 202rpx;
			height: 94rpx;
			color: #FFFFFF;
			font-size: 40rpx;
		}
	}

	.no {
		background-color: rgba(255, 0, 0, 100);

	}

	.yes {
		background-color: rgba(40, 138, 247, 100);
	}
	.check-text {
		font-size: 36rpx;
		text-align: center;
		margin-bottom: 40rpx;
	}
</style>
