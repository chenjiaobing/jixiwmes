<template>
	<view class="task-wrapper">
		<view>
			<view class="text-input-box">
				<view>
					未清数量：
				</view>
				<input :disabled="true" type="number" pattern="\d*" placeholder="请输入未清数量" v-model="wqPlanNum" />
			</view>
			<view class="text-input-box">
				<view>
					盛具可装数量
				</view>
				<input :disabled="true" type="number" pattern="\d*" v-model="work.attr5"/>
			</view>
			<view class="text-input-box">
				<view>
					下线仓位
				</view>
				<input @focus="registerBroa1"  @blur="destroyBroa1" type="text" v-model="offlineScanList.macId"/>
			</view>
			<view class="text-input-box">
				<view>
					下线盛具编码
				</view>
				<input  @focus="registerBroa2"  @blur="destroyBroa2"  type="text" v-model="offlineScanList.markType"/>
			</view>
			<view class="text-input-box">
				<view>
					下线数量
				</view>
				<input type="number" pattern="\d*" value="1" v-model="offlineScanList.operResult"/>
			</view>
			<view class="text-input-box">
				<view>
					总成件号
				</view>
				<input type="text" placeholder="请输入总成件号" v-model="offlineScanList.markNo"/>
			</view>
			<view class="aaaa">
				<button :disabled="buttonFlag" class="cu-btn bg-green shadow" @tap="doSearch">
					确认下线
				</button>
			</view>
			<view class="mid-line"></view>
			
				<view class="footer">
					<view class="footer-t3">
						物料件号
					</view>
					<view class="footer-t3">
						单个需求
					</view>
					<view class="footer-t3">
						本次需使用
					</view>
					<view class="footer-t3">
						可用
					</view>
				</view>
				<view :class="item.attr7 ? 'footer1' : 'footer2'" v-for="(item,index) in workSonList" :key="item.materialCode">
					<view class="footer-b8">
						{{item.materialCode}}
					</view>
					<view class="footer-b8">
						{{item.attr1}}
					</view>
					<view class="footer-b8">
						{{new Number(item.attr1) * new Number(offlineScanList.operResult) }}
					</view>
					<view class="footer-b8">
						{{item.attr2}}
					</view>
				</view>
			<view class="mid-line"></view>
			<view class="footer">
				<view class="footer-t1">
					时间
				</view>
				<view class="footer-t2">
					总成件号
				</view>
				<view class="footer-t3">
					数量
				</view>
			</view>
			<view class="footer" v-for="(item,index) in showList" :key="index">
				<view class="footer-b1">
					{{item.createTime}}
				</view>
				<view class="footer-b2">
					{{item.vin}}
				</view>
				<view class="footer-b3">
					{{item.num}}
				</view>
			</view>
		</view>
		<scan></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import {dateFormat} from '@/common/util/tools.js'
	import {
		debounce
	} from '@/common/util/tools.js';
	export default {
		components: {
			scan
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
				offlineScanList:{
					macId:'',
					operResult:'0',
					markNo:'',
					markType:'',
					createTime:''
				},
				showList:[
					{
					 createTime:'',
					 vin:'',
					 num:'',
					}
				],
				index:1,
				workInput: true,
				stackNo:'',
				isActFlag: false
			}
		},
		onLoad(option){
			this.workNo = option.workNo
			this.getXXScanList()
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
			},
			'offlineScanList.operResult':{
				handler(val) {
					if(val){
						this.checkSonGoodsNum()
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
			checkSonGoodsNum(){
				let flag = true
				for(let i = 0; i < this.workSonList.length;i++ ){
					let needNum = new Number(this.workSonList[i].attr1) * new Number(this.offlineScanList.operResult)
					if(needNum > this.workSonList[i].attr2){
						flag = false
						this.workSonList[i].attr7 = ''
					}else{
						this.workSonList[i].attr7 = 'true'
					}
				}
				if(flag){
					this.isActFlag = true
					console.log('数量已满足')
				}
			},
			doSearch(){
				if(!this.offlineScanList.operResult || this.offlineScanList.operResult <= 0){
					tip.error('下线数量不能为0')
					return
				}
				if(!this.offlineScanList.operResult > this.wqPlanNum){
					tip.error('下线数量不能大于未清数量')
					return
				}
				if (!this.offlineScanList.markType) {
					tip.error('请扫码盛具')
					return
				}
				if (!this.offlineScanList.macId) {
					tip.error('请输入仓位')
					return
				}
				if (!this.isActFlag) {
					tip.error('子件数量不足')
					return
				}
				this.buttonFlag = true
				this.$http.post('/busi/busiXxScanLog/add',{
							scanType:'xiaxiansaomiao',
							binNo:this.offlineScanList.macId,
							num:this.offlineScanList.operResult,
							vin:this.offlineScanList.markNo,
							stackNo:this.offlineScanList.markType,
							workNo:this.work.workNo,
							attr1: this.work.workNo
					}).then(res =>{
						if (res.data.success) {
							this.refresh()
							this.getWorkList()
							this.getXXScanList()
						}else{
							tip.error(res.data.message)
						}
						this.offlineScanList.markType = ''
						this.buttonFlag = false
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
					let xxNum = ''
					for(let i = 0; i < this.workSonList.length; i++){
						let j = new Number(this.workSonList[i].attr2)
						if(!xxNum){
							xxNum = j
						}else if(xxNum > j){
							xxNum = j
						}
					}
					if(xxNum > this.wqPlanNum){
						this.offlineScanList.operResult = Math.min(this.wqPlanNum,this.work.attr5)
					}else{
						this.offlineScanList.operResult = Math.min(xxNum,this.work.attr5)
					}
					this.offlineScanList.markNo = this.work.workGoodsNo
					console.log(this.wqPlanNum,'未清数量')
					this.checkSonGoodsNum()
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
				tip.success('数量已满足')
				this.stackNo = ''
				return
			}
			
			this.$http.get('/busi/busiWork/getSonGoodsNoNum',{
				params:{
					workNo: this.workNo,
					stackNo: this.stackNo
				}
			}).then(res => {
				if(res.data.success){
					let stocks = res.data.result
					let flag = true
					for(let i = 0; i < this.workSonList.length;i++ ){
						for(let j = 0; j < stocks.length; j++){
							if(this.workSonList[i].materialCode === stocks[j].materialCode){
								if(this.stackNoList.indexOf(stocks[j].stackNo) === -1){
									this.workSonList[i].attr3 = (this.workSonList[i].attr3 || 0) + (stocks[j].stockNum || 0)
									this.workSonList[i].attr6 = (this.workSonList[i].attr6 || 0) + (stocks[j].useableNum || 0)
								}
							}
						}
						let needNum = new Number(this.workSonList[i].attr1) * new Number(this.offlineScanList.operResult)
						if(needNum > this.workSonList[i].attr3){
							flag = false
						}else{
							this.workSonList[i].attr7 = 'true'
						}
					}
					this.stackNoList.push(this.stackNo)
					this.stackNo = ''
					if(flag){
						this.isActFlag = true
						console.log('数量已满足')
					}
					console.log(this.stackNoList,'保存的托盘')
				}else{
					this.stackNo = ''
					tip.error(res.data.message)
				}
			})
		},1000),
		getXXScanList(){
			this.$http.get('/busi/busiXxScanLog/list',{
				params:{
					pageNo: '1',
					pageSize: '10',
					column: 'createTime',
					order: 'desc',
					workNo: this.workNo,
					scanType: 'xiaxiansaomiao'
				}
			}).then(res => {
				if(res.data.success){
					this.showList = res.data.result.records
				}else{
					tip.error(res.data.message)
				}
			})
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
		flex-grow:1
	}
	.footer-b8:nth-child(2){
		flex-grow:1
	}
	.footer-b8:nth-child(3){
		flex-grow:1
	}
	.footer-b8:nth-child(4){
		flex-grow:0.5
	}
	.footer-b8:nth-child(5){
		flex-grow:1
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
</style>
