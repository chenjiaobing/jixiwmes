<template>
	<view class="task-wrapper">
		<view class="top-input">
			<input type="text" placeholder="请输入或扫描托盘码/仓位码" class="in-pd" placeholder-class="phcl"
			    @focus="registerBroa"
				@blur="destroyBroa"  v-model="stackNo" focus="true" />
		</view>
		<scan></scan>
		<view class="info-item-DJ" v-for="(item,index) in noCompleteInspList" :key="index" v-if="status == 0 && noCompleteInspList && noCompleteInspList.length > 0">
			<!-- <button @tap="goNext(item,index)">
				去完成
			</button> -->
			<view class="info-box1">
				物料件号：{{item.materialCode}}
			</view>
			<view class="info-box1">
				物料名称：{{item.materialName}}
			</view>
			<view class="info-box1">
				源库位：{{item.sourceStorage}}
			</view>
			<view class="info-box1">
				单位：{{item.taskUnit}}
			</view>
			<view class="info-box1">
				托盘码：{{item.stackNo}}
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import {
		debounce
	} from '@/common/util/tools.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				flag: -1,
				noCompleteInspList: [],
				status: 0,
				stackNo:'',
			}
		},
		watch: {
			stackNo: {
				handler(val) {
					this.getYikuTaskList(val)
				}
			},
		},
		onShow(){
			this.destroyBroa()
					uni.$off('scan')
					let that = this
					uni.$on('scan', function(data) {
						that.getScanId(data.code)
					})
			this.stackNo = ''
			this.getYikuTaskList1()
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		onLoad(){
		},
		onNavigationBarButtonTap(){
			this.goStockPageList()
		},
		methods: {
			registerBroa() { // 仓位
				console.log("获取焦点")
				this.flag = 1
			},
			destroyBroa() {},
			getYikuTaskList:debounce(function(){
			  this.goNext()
			},1000),
			getYikuTaskList1(){
			  this.$http.get('/busi/busiTaskYiku/list', {
				  params:{
					  taskType: 'ztyiku',
					  taskStatus: 'wwc',
					  operUser: this.$store.getters.username,
				  }
			 }).then(res => {
			 	if (res.data.success) {
			 		console.log(res.data.result, '数据')
			 		this.noCompleteInspList = []
			 		this.noCompleteInspList = res.data.result.records
			 	} else {
			 		tip.alert('操作失败', 'error')
			 	}
			 })
			},
			getScanId(id, newRssi) {
				if (id) {
					console.log(id, '监听事件')
					// this.pickRfid(id)
					this.stackNo = id
				}
			},
			goStockPageList(){
				uni.navigateTo({
					url:'/pages/taskgroup/my/materialInfo?type=yiku'
				})
			},
			goNext() {
				if(this.stackNo){
					console.log('1l1l1l11l1l')
					uni.navigateTo({
						url: '/pages/taskgroup/autotransfertask/autotransferwho1?stackNo=' + this.stackNo
					})
				}else{
					this.getYikuTaskList1()
				}
			},
		}
	}
</script>

<style lang="less" scoped>
	page {
		background-color: #FFFFFF;
	}

	.top-input {
		input {
			width: 695rpx;
			height: 76rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			padding: 10rpx 0;
			margin-top: 30rpx;
			border-radius: 12rpx;
		}
	}

	.in-pd {
		text-indent: 20rpx;
	}

	.phcl {
		padding-left: 30rpx;
		font-size: 28rpx;

	}

 .info-item-DJ {
 	display: flex;
 	flex-direction: column;
 	height: 220rpx;
 	justify-content: space-around;
 	margin-top: 20rpx;
 	padding-bottom: 20rpx;
 	border-bottom-width: 1px;
 	border-bottom-style: solid;
 	border-bottom-color: rgba(187, 187, 187, .3);
 	font-size: 28rpx;
 	font-family: PingFangSC-regular;
 	position: relative;
	.info-box1{
		color: #000000;
		font-family: PingFangSC-regular;
		font-weight: 400;
	}
 	button {
 		width: 132rpx;
 		height: 68rpx;
 		font-size: 20rpx;
 		line-height: 68rpx;
 		text-align: center;
 		position: absolute;
 		right: 20rpx;
 		top: 60rpx;
 		background-color: #60a5f2;
 		border-radius: 40rpx;
 		color: #fff;
 		z-index: 1;
 	}
 	}
</style>
