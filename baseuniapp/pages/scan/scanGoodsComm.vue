<template>
	<view class="task-wrapper">
		<view class="text-input-box">
			<view>
				物料名称
			</view>
			<view>{{materialName}}</view>
		</view>
		<view class="text-input-box">
			<view>
				物料编号
			</view>
			<view>{{materialCode}}</view>
		</view>
		<view v-show="false" class="text-input-box">
			<view>
				扫描内容
			</view>
			<input type="text" placeholder="请扫描" v-model="scanGoods.markNo"/>
		</view>
		<view class="text-input-box">
			<view>
				数量
			</view>
			<view>{{maxNum}}</view>
		</view>
		<view class="text-input-box">
			<view>
				扫描合计
			</view>
			<view>{{count}}</view>
		</view>
		<view class="mid-line"></view>
		
		<view class="footer">
			<view class="footer-t2">
				扫描内容
			</view>
			<view class="footer-t3">
				扫描数量
			</view>
		</view>
		<view class="footer-box">
			<view class="footer" v-for=" (val, key , i) in showObj" :key="i"> 
				<view class="footer-b2">
					{{key}} 
				</view>
				<view class="footer-b3">
					{{val}}
				</view>
			</view>
		</view>	
		<button class="confirm-btn1" @tap="goback()" :disabled="butDisabled">
			确定
		</button> 
		<scan></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import {dateFormat} from '@/common/util/tools.js'
	import {debounce} from '@/common/util/tools.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				scanGoods:{
					markNo:'',
					macId:'',
					path:'',
					markType:'rfid',
					jsonContent:''
				},
				firstFocus:true,
				showObj:{
				},
				materialCode: '',
				materialName: '',
				maxNum: '',
				obj:'',
				index:0,
				count:0,
				butDisabled:false,
				scanBatchNo:''
			}
		},
		watch:{
			'scanGoods.markNo': {
				handler (newVal, oldVal) {
					if(newVal){
						this.delayMethod(newVal)
					}
				},
				immediate: false  //设置为 true 时，第一次进入页面时即监听；false时刚进入页面不监听，仅在值发生变化时监听
			}
		},
		onLoad(option){
			this.scanGoods.jsonContent = option.obj
			this.maxNum = option.maxNum
			this.materialCode = option.materialCode
			this.materialName = option.materialName
			this.scanGoods.path = option.path
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		methods: {
			registerBroa() { // 仓位
				console.log("获取焦点")
			},
			destroyBroa() {
				console.log("失去焦点")
				this.firstFocus = false
			},
			delayMethod(id) {
				if(!this.maxNum || (new Number(this.maxNum) >= this.count)){
					if(this.showObj[id]){
						let num = this.showObj[id]
						this.showObj[id] = ++num
					}else{
						this.showObj[id] = 1
					}
					this.doSearch()
					this.scanGoods.markNo = ''
				}
			},
			doSearch(){
				
				this.$http.post('/busi/busiScanGoods/addCommon',this.scanGoods).then(res =>{
						if (res.data.success) {
							let item = res.data.result
							this.scanBatchNo = item.scanBatchNo
							this.count = item.count
						}else{
							tip.error(res.data.message)
						}
					})
				
			},
			goback(){
				if(!this.maxNum || ((new Number(this.maxNum) == this.count))){
					this.$http.get('/busi/busiScanGoods/getCountByScanBatchNo',this.scanBatchNo).then(res =>{
						if (res.data.success) {
							let pages = getCurrentPages();
							let prevPage = pages[pages.length - 2]; //上一个页面
							prevPage.$vm.scanNum = res.data.result
							uni.navigateBack(1)
						}else{
							tip.error(res.data.message)
						}
					})
				}else{
					tip.error("扫描数量不足")
				}
			},
		getScanId(id, newRssi) {
			if (id) {
				console.log(id, '监听事件')
				this.pickRfid(id)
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
								// break outer
							}else if(preAll[name] == 'SJ'){
								// break outer
							}else if(preAll[name] == 'KW'){
								// break outer
							}else if(preAll[name] == 'WL'){
								this.scanGoods.markNo = id
								break outer
							}
						}
				}
			} 
			if(flag){
				tip.error('编码错误')
			}
		},
	     }
	  }
</script>

<style lang="less" scoped>
	.total-num{
		margin-top: 20rpx;
		margin-left: 450rpx;
		right: 10rpx;
	}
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
	 .footer-box{
		 height: 800rpx;
		 overflow: auto;
	 }
	// 底部确定按钮
	.confirm-btn1 {
		margin-top: 30rpx;
		width: 665rpx;
		height: 94rpx;
		color: rgba(255, 255, 255, 100);
		background-color: rgba(40, 138, 247, 100);
		border-radius: 20rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		font-size: 40rpx;
	}
</style>
