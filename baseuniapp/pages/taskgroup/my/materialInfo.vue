<template>
	<view class="task-wrapper	">
		<view class="top-input">
			<input type="text"  placeholder="输入或扫描物料件号查询" placeholder-class="phcl" 
			   v-model="goodsNum" focus="true"/>
		</view>
		<view class="top-input">
			<input type="text"  placeholder="输入物料名称查询" placeholder-class="phcl" 
			   v-model="goodsNa"/>
		</view>
		<view class="top-input">
			<input type="text"  placeholder="输入或扫描仓位/托盘查询" placeholder-class="phcl" 
			  @focus="registerBroa"
			  @blur="destroyBroa" v-model="storageCode"/>
		</view>
			<view class="materialInfo-box" v-for="(item,index) in materialList" :key="index" @tap="backFirst(item)">
				<view class="material-detail">
					物料件号：<text>{{item.materialCode}}</text>
				</view>
				<view class="material-detail">
					物料名称：<text>{{item.materialName}}</text>
				</view>
				<view v-if="isShow" class="material-detail">
					托盘码：<text>{{item.stackNo}}</text>
				</view>
				<view v-if="isShow" class="material-detail">
					仓位：<text>{{item.storageCode}}</text>
				</view>
				<view class="material-detail">
					库存类型：<text>{{item.storageType_dictText}}</text>
				</view>
				<view class="material-detail">
					单位：<text>{{item.unit}}</text>
				</view>
				<view class="material-detail">
					数量：<text>{{item.stockNum}}</text>
				</view>
				<view v-if="!isShow" class="material-detail">
					每箱数量：<text>{{item.useableNum}}</text>
				</view>
				<view class="material-detail">
					生产日期：<text>{{item.imBatchNo}}</text>
				</view>
				<view v-if="isShow" class="material-detail">
					批次：<text>{{item.produceBatchNo}}</text>
				</view>
			</view>
		<scan :rfidType="rfidType"></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import {
		debounce
	} from '@/common/util/tools.js';
	import scan from '@/components/scan.vue';
	import unipoPup from '../../../components/uni-popup/uni-popup.vue'
	export default {
		components:{
			unipoPup,
			scan
		},
		data() {
			return {
				goodsNum:'',
				goodsNa:'',
				materialList:[],
				pageNo:1,
			    pageSize:10,
			    total: 0,
				type:'',
				storageType:'',
				storageCode:'',
				rfidType:'',
				isShow: true
			}
		},
		watch: {
			goodsNum: {
				handler(val) {
					this.refresh()
					this.getOrginList()
				}
			},
			goodsNa: {
				handler(val) {
					this.refresh()
					this.getOrginList()
				}
			},
			storageCode: {
				handler(val) {
					this.refresh()
					this.getOrginList()
				}
			}
		},
		onLoad(option){
			console.log(option,'我是option')
			this.type = option.lyType || option.type
			console.log(this.type,'我是类型')
			// if(option){
				// this.type == option.type
			// 	uni.setNavigationBarTitle({
			// 						title:'新建领料1111任务'
			// 					})
			// }else
			// {
			// 	// this.storageType = 'lp'
			// 	uni.setNavigationBarTitle({
			// 						title:'新建领用任务'
			// 					})
			// }
			if(this.type =='领料'){
				uni.setNavigationBarTitle({
										title:'新建领料任务'
									})
			}
			if(this.type =='领用'){
				uni.setNavigationBarTitle({
										title:'新建领用任务'
									})
			}
			if(this.type == 'yiku'){
				uni.setNavigationBarTitle({
										title:'新建移库任务'
							   })
			   }
			this.getOrginList1()
		},
		onShow(){
			this.$store.commit("SET_RFID_TYPE",'')
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
			this.$forceUpdate()
		},
		onPullDownRefresh(){
			console.log('refresh');
			this.refresh()
			this.getOrginList1();
		},
		onReachBottom(){
			console.log('我是触底刷新')
			if(this.materialList.length < this.total){
				this.pageNo++
				this.getOrginList1();
			}
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		methods:{
			refresh(){
				this.pageNo = 1
				this.total = 0
				this.materialList = []
			},
			registerBroa() { // 仓位
				console.log("获取焦点")
				},
			destroyBroa(){
				console.log("失去焦点")
			},
			// getScanId(id, newRssi) {
			// 	if (id) {
			// 		this.storageCode = id;
			// 	}
			// },
			getScanId(id, newRssi) {
				if (id) {
					console.log(id, '监听事件')
					this.storageCode = id
					// this.pickRfid(id)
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
									console.log(item,'托盘码')
										this.storageCode = id
									break outer
								}else if(preAll[name] == 'SJ'){
									this.storageCode = id
									break outer
								}else if(preAll[name] == 'KW'){
									this.storageCode = id
									break outer
								}
							}else{
								console.log(name,item,'前缀')
							}
					}
				} 
				if(flag){
					this.goodsNum = id
					console.log(id,'商品码')
				}
			},
			getOrginList: debounce(function() {
				this.getOrginList1()
			},1000),
			getOrginList1() {
				uni.showLoading({
					title:'加载中....'
				})
				
				let url = '/busi/busiStock/getViewPage'
				if(this.type =='领用' || this.type =='领料'){
					url = '/busi/busiStock/getStockTotal'
					this.isShow = false
				}
				
				this.$http.get(url,{
					params:{
						materialCode:this.goodsNum,
						materialName:this.goodsNa,
						storageType:this.storageType,
						storageCode:this.storageCode,
						pageSize:this.pageSize,
						pageNo:this.pageNo
					}
				}).then(res => {
					uni.hideLoading()
					if (res.data.success) {
						uni.stopPullDownRefresh()
						// console.log(res, '我是领用任务的数据')
						this.total = res.data.result.total
						this.materialList = this.materialList.concat(res.data.result.records)
						// this.materialList = res.data.result.records
					}
					
				})
			},
			// checkByNum: debounce(function() {
			// 	this.$http.get('/busi/busiStock/getViewPage',{
			// 		params: {
			// 			materialCode:this.goodsNum,
			// 			materialName:this.goodsNa,
			// 			storageType:this.storageType,
			// 			storageCode:this.storageCode,
			// 			pageSize:this.pageSize,
			// 			pageNo:this.pageNo
			// 		}
			// 	}).then(res => {
			// 		uni.hideLoading()
			// 		if (res.data.success) {
			// 			// console.log(res, '我是领用任务的数据')
			// 			this.materialList = [],
			// 			this.materialList = res.data.result.records
			// 			// console.log(this.materialList,'我是查询物料的数据')
			// 		}
			// 	})
			// }, 1000),
			backFirst(item){
				let that = this
				// if(!this.type){
				if(this.type != 'yiku'){
					let pages = getCurrentPages();
					let prevPage = pages[pages.length - 2]; //上一个页面
					console.log(prevPage.$vm.buildColTask,'执行了')
					prevPage.$vm.buildColTask.materialCode = item.materialCode
					prevPage.$vm.buildColTask.materialCode = item.materialCode
					prevPage.$vm.buildColTask.materialName = item.materialName
					prevPage.$vm.buildColTask.imBatchNo = item.imBatchNo
					prevPage.$vm.buildColTask.supplierCode = item.supplierCode
					prevPage.$vm.buildColTask.supplierName = item.supplierName
					prevPage.$vm.buildColTask.stockNum = item.stockNum
					prevPage.$vm.buildColTask.useableNum = item.useableNum
					prevPage.$vm.buildColTask.unit = item.unit
					prevPage.$vm.buildColTask.attr1 = item.useType
					// prevPage.$vm.handleFocus = true
					uni.navigateBack(1)
				}else{
					uni.showModal({
					    title: '确认信息',
					    content: '确定新建移库任务',
					    success: function (res) {
					        if (res.confirm) {
								that.addYikuTask(item)
					        } else if (res.cancel) {
					            console.log('用户点击取消');
					        }
					    }
					});
				}
			},
			addYikuTask(item){
				console.log(item,'osososo')
				this.$http.post('/busi/busiTaskYiku/addYikuTask',item).then(res => {
					if(res.data.success){
						tip.success('保存成功')
						setTimeout(function(){
							uni.navigateBack(1)
						},1500)
					}else{
						tip.error(res.data.message)
					}
				})
			}
		}
	}
</script>

<style lang="less" scoped>
	.top-input{
		width: 695rpx;
		height: 76rpx;
		margin-top: 30rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		input{
			margin-top: 18rpx;
			margin-left: 10rpx;
		}
	}
   .footer-container{
	  margin-top: 30rpx;
	  border: 1px solid rgba(187, 187, 187, 100);
	  padding: 0 10rpx;
   }
    .deta-info{
		padding: 15rpx;
	}
   .detail{
	   color: rgba(40, 138, 247, 100);
	   float: right;
	   margin-top: -50rpx;
   }
   .materialInfo-box{
	  border: 1px solid rgba(187, 187, 187, 100);
	  margin-top: 20rpx;
   }
   .material-detail{
       padding: 20rpx;
	   font-size: 30rpx;
	   text {
	   		float: right;
	   	}
   }
</style>
