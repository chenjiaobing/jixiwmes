<template>
	<view class="task-wrapper">
		<view class="cu-form-group margin-top">
			<view class="title">扫描类型</view>
			<picker @change="PickerChange" :value="index" :range="picker">
				<view class="picker">
					{{index>-1?picker[index]:'禁止换行，超出容器部分会以 ... 方式截断'}}
				</view>
			</picker>
		</view>
		<view class="text-input-box">
			<view>
				盛具名称
			</view>
			<input type="text" v-model="offlineScanList.markType"/>
		</view>
		<view class="text-input-box">
			<view>
				盛具扫码
			</view>
			<input type="text" v-model="offlineScanList.macId"/>
		</view>
		<view class="text-input-box">
			<view>
				盛具rfid
			</view>
			<input type="text" placeholder="请扫描盛具编码" v-model="offlineScanList.markNo"  :focus="firstFocus"
			@focus="registerBroa" @blur="destroyBroa" confirm-type="search" @confirm="doSearch"/>
		</view>
		<view class="total-num">
				合计:<text>{{count}}</text>
			</view>
		<view class="mid-line"></view>
			<view class="footer">
				<view class="footer-t2">
					RFID
				</view>
				<view class="footer-t3">
					数量
				</view>
			</view>
			<view class="footer" v-for=" (val, key , i) in showObj" :key="i"> 
				<view class="footer-b2">
					{{key}} 
				</view>
				<view class="footer-b3">
					{{val}}
				</view>
			</view>
		<scan></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import {debounce} from '@/common/util/tools.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				picker: ['盘点扫描', '盛具绑定'],
				offlineScanList:{
					scanType:'盘点扫描',
					markNo:'',
					macId:''
				},
				firstFocus:true,
				showObj:{},
				index:0,
				count:0
			}
		},
		watch:{
			'offlineScanList.markNo': {
				handler (newVal, oldVal) {
					if(newVal){
						this.delayMethod(newVal)
					}
				},
				immediate: false  //设置为 true 时，第一次进入页面时即监听；false时刚进入页面不监听，仅在值发生变化时监听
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
			PickerChange(e) {
				this.index = e.detail.value
				this.offlineScanList.scanType = this.picker[this.index]
			},
			registerBroa() { // 仓位
				console.log("获取焦点")
			},
			destroyBroa() {
				console.log("失去焦点")
				this.firstFocus = false
			},
			delayMethod(id) {
				if(this.showObj[id]){
					let num = this.showObj[id]
					this.showObj[id] = ++num
				}else{
					this.showObj[id] = 1
				}
				this.doSearch()
				this.offlineScanList.markNo = ''
				this.count = ++this.count
			},
			doSearch(){
				if (!this.offlineScanList.markNo) {
					tip.error('请扫描rfid')
					return
				}
				this.$http.post('/busi/busiScanLog/addScanComm',this.offlineScanList).then(res =>{
						if (res.data.success) {
						}else{
							tip.error(res.data.message)
						}
					})
				
			},
		getScanId(id, newRssi) {
			if (id) {
				console.log(id, '监听事件')
				this.pickRfid(id)
			}
		},
		pickRfid(id){
			
			this.offlineScanList.markNo = ''
			this.offlineScanList.markNo = id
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
