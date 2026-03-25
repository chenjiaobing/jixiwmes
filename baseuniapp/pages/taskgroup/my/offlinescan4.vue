<template>
	<view class="task-wrapper">
		<view>
			<view class="text-input-box">
				<view>
					AGV编号：
				</view>
				<input type="text" placeholder="请输入上线排序计划号" v-model="agvCode" />
			</view>
			<view class="text-input-box">
				<view>
					料车RFID:
				</view>
				<input type="text" placeholder="请输入或扫描RFID" v-model="rfid"/>
			</view>
			<view class="text-input-box">
				<view>
					选择线路：
				</view>
				<view>
					<picker mode="selector" @change="changeImGoodsType($event)" :range-key="'text'" :range="range">
						<input type="text" placeholder="请选择线路"
							style="text-align: center;" v-model="belongLineText"/>
					</picker>
				</view>
			</view>
			<view class="aaaa">
				<button :disabled="buttonFlag" class="cu-btn bg-green shadow" @tap="doSearch">
					确认绑定
				</button>
			</view>
			<view class="mid-line"></view>
				<view class="footer">
					<view class="footer-t2" style="color: red;font-size: 25px;">
						{{epcItem.attr5 || epcItem}}
					</view>
				</view>
				<view class="footer">
					<view class="footer-t2" style="color: red;font-size: 15px;">
						订单号:{{epcItem.mesNo || ''}}
					</view>
				</view>
				<view class="footer">
					<view class="footer-t2" style="color: red;font-size: 15px;">
						VSN:{{epcItem.attr1 || ''}}
					</view>
				</view>
				<view class="footer">
					<view class="footer-t2">
						已扫描RFID
					</view>
				</view>
				<view class="footer" v-for="(item,index) in showList" :key="index">
					<view class="footer-b2">
						{{item}}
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
				buttonFlag:false,
				agvCode: '',
				vin:'',
				rfid:'',
				showList:[],
				stackNo:'',
				epcItem:{
					attr5: "本次可分拣0台！"
				},
				range: [
					{
						text:"内饰1线",
						title:"内饰1线",
						value :"1"
					},
					{
						text:"内饰2线",
						title:"内饰2线",
						value :"2"
					}
				],
				belongLineText:"",
				belongLine:"",
				msg:"本次可分拣0台！",
			}
		},
		onShow(){
			console.log(uni.getStorageSync("sysAllDictItems").im_Goods_Type)
			this.$store.commit("SET_RFID_TYPE",'')
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		watch: {
			agvCode: {
				handler(val) {
					if(val){
						this.checkAgvBind()
					}
				},
			},
			rfid: {
				handler(val) {
					if(val){
						this.checkLcBind()
					}
				},
			}
		},
		methods: {
			changeImGoodsType(e) {
				this.belongLineText = this.range[e.detail.value].text;
				this.belongLine = this.range[e.detail.value].value;
				this.getFjts()
			},
			getFjts(){
				if(!this.belongLine){
					return
				}
				this.$http.get('/sps/busi/getFjts',{
					params:{
						belongLine:this.belongLine
					}
					}).then(res =>{
						if (res.data.success) {
							this.epcItem = res.data.result;
						}
					})
			},
			registerBroa() { // 仓位
				console.log("获取焦点")
			},
			doSearch(){
				console.log('我按下enter了')
				if (!this.agvCode) {
					tip.error('请扫描AGV编号')
					return
				}
				if (!this.showList && this.showList.length == 0) {
					tip.error('请扫描SPS料车')
					return
				}
				if (!this.belongLine) {
					tip.error('请选择所属线路')
					return
				}
				this.buttonFlag = true
				this.$http.get('/sps/busi/bindingLcNo',{
					params:{
						agvCode: this.agvCode,
						epc: this.showList.join(","),
						belongLine:this.belongLine
					}
					}).then(res =>{
						if (res.data.success) {
							this.showList = []
							this.agvCode = ''
								res.data.result.returnPage = ''
								this.printStr = JSON.stringify(res.data.result)
								this.isPrint = res.data.result.isPrint
								uni.navigateTo({
									url:'/pages/print/myprint4?printStr='+this.printStr
								})
						}else{
							tip.error(res.data.message)
						}
						this.buttonFlag = false
					})
				
			},
		getScanId(id, newRssi) {
			if (id) {
				console.log(id, '监听事件')
				this.rfid = id
			}
		},
		checkAgvBind: debounce(function() {
			if(!this.agvCode){
				return
			}
			this.$http.get('/sps/busi/checkAgvBind',{
				params:{
					agvCode: this.agvCode
				}
			}).then(res => {
					if(res.data.success){
						this.getFjts()
					}else{
						this.agvCode = ''
						tip.error(res.data.message)
					}
				})
		},1000),
		checkLcBind: debounce(function() {
			if(!this.rfid){
				return
			}
			this.$http.get('/sps/busi/checkLcBind',{
				params:{
					epc: this.rfid
				}
			}).then(res => {
					if(res.data.success){
						if(this.showList.indexOf(this.rfid) == -1){
							this.showList.push(this.rfid)
						}
						this.rfid = ''
					}else{
						this.rfid = ''
						tip.error(res.data.message)
					}
				})
		},1000),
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
