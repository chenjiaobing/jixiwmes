<template>
	<view class="task-wrapper">
		<view class="text-input-box">
			<view>
				仓位
			</view>
			<input type="text" v-model="offlineScanList.macId"/>
		</view>
<!-- 		<view class="text-input-box">
			<view>
				盛具编码
			</view>
			<input type="text" v-model="offlineScanList.markType"/>
		</view> -->
		<view class="text-input-box">
			<view>
				数量
			</view>
			<input type="text" value="1" v-model="offlineScanList.operResult"/>
		</view>
		<view class="text-input-box">
			<view>
				VIN
			</view>
			<input type="text" placeholder="请输入VIN码" v-model="markNo" 
			@focus="registerBroa" :focus="firstFocus" confirm-type="search" @confirm="doSearch"/>
		</view>
		<view class="total-num">
				合计:<text>{{showList.length -1}}</text>
			</view>
		<view class="mid-line"></view>
			<view class="footer">
				<view class="footer-t1">
					时间
				</view>
				<view class="footer-t2">
					VIN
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
					{{item.markNo}}
				</view>
				<view class="footer-b3">
					{{item.operResult}}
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
	import {debounce} from '@/common/util/tools.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				offlineScanList:{
					macId:'',
					operResult:'1',
					markNo:'',
					markType:'',
					createTime:'2022-4-11 18:00'
				},
				markNo:'',
				firstFocus:false,
				showList:[
					{
					 createTime:'',
					 markNo:'',
					 operResult:'',
					}
				],
				index:1,
			}
		},
		watch:{
			markNo:{
			  handler(val) {
				this.delayMethod(val)
			  },
				
			}
		},
		onShow(){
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
				this.index = 1
			},
			delayMethod: debounce(function(val) {
				if(val && this.offlineScanList.macId){
					this.offlineScanList.markNo = val
					this.doSearch()
				}
			},500),
			doSearch(){
				console.log('我按下enter了')
				if (!this.offlineScanList.markNo) {
					tip.error('请输入VIN码')
					return
				}
				this.$http.post('/busi/busiXxScanLog/add',{
							scanType:'xiaxiansaomiao',
							binNo:this.offlineScanList.macId,
							num:this.offlineScanList.operResult,
							vin:this.offlineScanList.markNo,
							stackNo:this.offlineScanList.markType
					}).then(res =>{
						if (res.data.success) {
							console.log(res, '添加数据')
							let item = {
								macId:this.offlineScanList.macId,
								operResult:this.offlineScanList.operResult,
								markNo:this.offlineScanList.markNo,
								createTime: dateFormat(new Date())
							}
							this.showList.push(item)
							this.offlineScanList.markNo = ''
							this.firstFocus = true
						}else{
							tip.error(res.data.message)
						}
					})
				
			},
   //         destroyBroa(){
   //         	// console.log('我被打印了1111')
			// if (!this.offlineScanList.markNo) {
			// 	tip.error('请输入VIN码')
			// 	return
			// }
   //         	this.$http.post('/busi/busiScanLog/add',{
			// 			scanType:'xiaxiansaomiao',
			// 			macId:this.offlineScanList.macId,
			// 			operResult:this.offlineScanList.operResult,
			// 			markNo:this.offlineScanList.markNo,
			// 	}).then(res =>{
			// 		if (res.data.success) {
			// 			console.log(res, '添加数据')
			// 			let item = {
			// 				macId:this.offlineScanList.macId,
			// 				operResult:this.offlineScanList.operResult,
			// 				markNo:this.offlineScanList.markNo,
			// 				createTime: dateFormat(new Date())
			// 			}
			// 			this.showList.push(item)
			// 			this.offlineScanList.macId = '',
			// 			this.offlineScanList.markNo = ''
			// 		}
			// 	})
   //         },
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
				this.markNo = id
				console.log(id,'商品码')
			}
		},
	     }
	  }
</script>

<style lang="less" scoped>
	.total-num{
		margin-top: 20rpx;
		margin-left: 550rpx;
		right: 20rpx;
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
</style>
