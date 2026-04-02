<template>
    <view class="content">
		<!-- <titheader :titContent="titContent" style="border-bottom: none;">
			<view @click="isSupport" class="" slot="elseR" style="font-size: 28rpx;text-align: right;">选择设备</view>
		</titheader> -->
		<view class="list">
			<view class="item" v-for="(v,i) in dataList" :key='i'>
				<view class="">
					件号：<text style="font-weight: 600;color: #000;">{{v.materialCode}}</text>
				</view>
				<view class="">
					名称：<text style="color: #717171;">{{v.materialName}}</text>
				</view>
				<view class="">
					盛具：<text style="font-weight: 600;color: #FA8A62;">{{v.containerType}}</text>
				</view>
			</view>
		</view>
       <uni-popup type='center' animation maskClick ref="popup">
       		<view class="popup" style="background-color: #fff;width: 600rpx;padding: 20rpx;border-radius: 20rpx;">
				<view class="title">蓝牙设备</view>
       		    已配对设备
       		    <scroll-view :scroll-y="true" style="height: 400rpx;" show-scrollbar="true">
       		        <radio-group>
       		            <view v-for="(item, index) in binddevice" :key="index" v-if="item.btName" style="margin: 0px 40px;">
       		                <view style="font-size: 32rpx; color: #333; margin-top: 5px;">
       		                    <radio :value="item.btName" :checked="item.flag" @tap="bluetoothConnect(item.btAddress,item.btName)" />
       		                    {{ item.btName }}
       		                </view>
       		                <view style="font-size: 24rpx;margin-top: 3px;">设备地址: {{ item.btAddress }}</view>
       		            </view>
       		        </radio-group>
       		    </scroll-view>
				所有设备
       		    <scroll-view :scroll-y="true" style="height: 400rpx;" show-scrollbar="true">
       		        <radio-group>
       		            <view v-for="(item, index) in notbinddevice" :key="index" v-if="item.btName" style="margin: 0px 40px;">
       		                <view style="font-size: 32rpx; color: #333; margin-top: 5px;">
       		                    <radio :value="item.btName" @tap="bluetoothConnect(item.btAddress,item.btName)" />
       		                    {{ item.btName }}
       		                </view>
       		                <view style="font-size: 24rpx;margin-top: 3px;">设备地址: {{ item.btAddress }}</view>
       		            </view>
       		        </radio-group>
       		    </scroll-view>
				<button class="btn"  @tap="breakConnect()">断开连接</button>
       		</view>
       </uni-popup>
		<view class="button_to">
			<button class="btn"  @tap="printText()">打印</button>
		</view>
		<model ref='uniModel'></model>
    <Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
    //引用插件
	import titheader from '@/components/titheader.vue';
	// #ifdef APP-PLUS
   const print = uni.requireNativePlugin('Common-Print');
	// #endif
   // import { saveDemolition } from '@/api/index.js'
    export default {
        data() {
            return {
                title: 'Hello',
                binddevice:[],
                notbinddevice:[],
				titContent: {
					isShow: false,
					title: '打印'
				},
				base64: '',
				dataId:'',
				dataType:'',
				dataList:[{taskNo:'FB-1212222222222222222',materialCode:'1231231',materialName:'巴斯而',containerType:'盛具1'}],
				returnPage:'index'
            }
        },
		components: { titheader},
        onLoad(option) {
			if(option.printStr){
				let item = JSON.parse(option.printStr)
				console.log(item,'进入打印页面参数')
				this.dataId = item.dataId
				this.dataType = item.dataType
				this.returnPage = item.returnPage
				this.dataList = []
				this.dataList.push(item)
			}
		},
		onNavigationBarButtonTap(){
			this.isSupport()
		},
		
        methods: {
			isSupport() {
				console.log(print)
				let that = this
				that.$refs.popup.open()
				print.isSupport(result => {
					console.log('设备是否支持蓝牙：'+result.status)
					if(result.status){
						this.isOpen() // 判断蓝牙是否打开
					 }else{
						uni.showToast({ title: '当前设备暂不支持蓝牙', icon: "none", duration: 1000 })
					 }
				});
			},
			isOpen() {
				let that = this
			    print.isOpen(result => {
					console.log('是否打开蓝牙：'+result.status)
			        if(result.status){
						that.listBondedBT() // 搜索已经配对的列表
			         }else{
						 that.$refs.uniModel.open({
						 	title:'提示',
						 	content:'当前蓝牙暂未打开,是否打开蓝牙',
						 	success(res) {
						 		if(res.confirm){
									that.openBT() // 开启蓝牙
						 		}
						 	}
						 })
			         }
			    });
			},
			openBT() {
			    print.openBT(result => {
					console.log('开启蓝牙：'+result.status)
			        if(result.status){
						that.listBondedBT() // 搜索已经配对的列表
			         }else{
						uni.showToast({ title: '开启蓝牙失败，请手动开启', icon: "none", duration: 1000 })
			         }
			    });
			},
			closeBT() {
			    print.closeBT(result => {
					if(result.status){
						uni.showToast({ title: '蓝牙断开成功', icon: "none", duration: 1000 })
					}else{
						uni.showToast({ title: '蓝牙断开失败', icon: "none", duration: 1000 })
					}
			    });
			},
			//搜索蓝牙设备列表
			bluetoothList() {
				print.bluetoothList({}, result => {
					this.notbinddevice = result.list
				});	
			},
			stopSearch(e) { //停止搜索蓝牙
			    print.stopSearch(result => {
					if(!e){
						uni.showToast({ title:result.msg, icon: "none", duration: 1000 })
					}
			    });
			},
			listBondedBT() { // 已配对列表
				let that = this 
			    print.listBondedBT(result => {
					that.bluetoothConnectState1(JSON.parse(result.list))
			    });
			},
			//连接蓝牙
			bluetoothConnect(a,n) {
				let that = this
				this.stopSearch(1)
				uni.showLoading({title: '正在连接蓝牙', mask: true})
			    print.bluetoothConnect({
			        btAddress: a,
			        btName: n
			    }, result => {
					console.log(result)
					if(result.code && result.msg == '连接成功'){
						that.$refs.popup.close()
						uni.showToast({ title: result.msg, icon: "none", duration: 1000 })
					}
			    });
			},
			//判断蓝牙是否连接
			bluetoothConnectState(a,n) {
			    print.bluetoothConnectState({
			        btAddress: 'FC:58:FA:A1:DD:93'
			    }, result => {
					if(result.state){
						this.bluetoothConnect(a,n)
					}else{
						uni.showToast({ title: '当前设备已连接蓝牙，请断开连接后更换', icon: "none", duration: 1000 })
					}
			    });
			},
			bluetoothConnectState1(list) {
				this.binddevice = []
				list.forEach(item => {
					print.bluetoothConnectState({
					    btAddress: item.btAddress
					}, result => {
						item.flag = result.state
						this.binddevice.push(item)
					});
				})
				this.bluetoothList() // 搜索蓝牙设备
			},
			//打印数据
			printText(e) {
				let that = this
				uni.showToast({ title: '开始打印数据，请勿重复点击', icon: "none", duration: 1000 })
				// if(this.dataId){
				// 	this.$http.get('/base/print/getPrintData', {
				// 	  params:{
				// 		  printType: this.dataType,
				// 		  dataId:this.dataId
				// 	  }
				// 	 }).then(res => {
				// 		if (res.data.success) {
				// 			// #ifdef APP-PLUS
				// 			print.bluetoothPrint({
				// 				content: res.data.result
				// 			}, result => {
				// 				if(result.code == '-200'){
				// 					tip.error(result.msg)
				// 				}else{
				// 					if(this.returnPage == 'index'){
				// 						console.log(this.returnPage,'返回首页')
				// 						this.$Router.replaceAll({name:'index'})
				// 					}else{
				// 						console.log(this.returnPage,'返回上一页')
				// 						uni.navigateBack(1)
				// 					}
				// 				}
				// 			});
				// 			// #endif
				// 		} else {
				// 			tip.error(res.data.message)
				// 		}
				// 	 })
				// }else{
					// this.$http.get('/base/print/getPrintData', {
					//   params:{
					// 	  printType: 'fanbao',
					// 	  dataId:'1582684970566201345'
					//   }
					//  }).then(res => {
						// if (res.data.success) {
							// console.log(res.data.result,"打印命令1")
							// #ifdef APP-PLUS
							for(let i = 0; i < e.length; i++){
								print.bluetoothPrint({
									content: e[i]
								}, result => {
									if(result.code == '-200'){
										tip.error(result.msg)
									}else{
										// uni.navigateBack(2)
									}
								});
							}
							// #endif
						// } else {
						// 	tip.alert('操作失败', 'error')
						// }
					//  })
				// }
			},
			dispose(item){ // 打印代码
				var path =  
				
					"! 15 200 200 506 1\n" +
				    // 二维码
				    "BARCODE QR 370 20 M 1 U 5\n" +
				    "MA,1576905574637682689\n" +
				    "ENDQR\n" +
					
				    "SETMAG 0 2\n" +
					"SETBOLD 2\n" +
				    "TEXT 8 0 10 30 件号：112116762R\n" +
				    "TEXT 8 0 10 90 需求数量：50\n" +
				    "TEXT 8 0 10 150 名称：右隔震总成\n" +
					"SETBOLD 2\n" +
					"SETMAG 0 2\n" +
				
				    "SETMAG 0 1\n" +
					"SETBOLD 2\n" +
				    "TEXT 8 0 10 205 供应商：E0001\n" +
				    "TEXT 8 0 260 205 盛具：\n" +
				    "TEXT 8 0 10 240 计划要求：\n" +
				    "TEXT 8 0 10 280 拆包地址：LX001\n" +
				    "TEXT 8 0 260 280 集配地址：\n" +
				    "TEXT 8 0 10 320 线边工位：GA-B-26\n" +
				    "TEXT 8 0 260 320 备货员：\n" +
				    "TEXT 8 0 10 360 车型：1001,F1,D3,A4,K2,K1,B3\n" +
						"SETBOLD 2\n" +
						"SETMAG 0 1\n" +
				    // "TEXT 8 0 50 30 " + item.taskNo + "\r\n" +
				    "PRINT\n"; 
				
				
				
				
				// 	"! 15 200 200 506 1\r\n" +
				//     // 二维码
				//     "BARCODE QR 370 20 M 1 U 5\r\n" +
				//     "MA," + item.qrcodeId + "\r\n" +
				//     "ENDQR\r\n" +
					
				//     "SETMAG 0 2\r\n" +
				// 	"SETBOLD 2\r\n" +
				//     "TEXT 8 0 10 30 件号：" + item.materialCode + "\r\n" +
				//     "TEXT 8 0 10 90 需求数量：" + item.needNum + "\r\n" +
				//     "TEXT 8 0 10 150 名称：" + item.materialName + "\r\n" +
				// 	"SETBOLD 2\r\n" +
				// 	"SETMAG 0 2\r\n" +
				
				//     "SETMAG 0 1\r\n" +
				// 	"SETBOLD 2\r\n" +
				//     "TEXT 8 0 10 205 供应商：" + item.supplierCode + "\r\n" +
				//     "TEXT 8 0 260 205 盛具：" + item.containerType + "\r\n" +
				//     "TEXT 8 0 10 240 计划要求：" + item.planNeed + "\r\n" +
				//     "TEXT 8 0 10 280 拆包地址：" + item.fbAddr + "\r\n" +
				//     "TEXT 8 0 260 280 集配地址：" + item.jpAddr + "\r\n" +
				//     "TEXT 8 0 10 320 线边工位：" + item.xbAddr + "\r\n" +
				//     "TEXT 8 0 10 360 备货员：" + item.bhUser + "\r\n" +
				// 		"SETBOLD 2\r\n" +
				// 		"SETMAG 0 1\r\n" +
				//     // "TEXT 8 0 50 30 " + item.taskNo + "\r\n" +
				//     "PRINT\r\n";
					return path 
			},
			breakConnect() {
			    print.breakConnect(result => {
			        if(result.status){
			        	uni.showToast({ title: '蓝牙断开成功', icon: "none", duration: 1000 })
			        }else{
			        	uni.showToast({ title: '蓝牙断开失败', icon: "none", duration: 1000 })
			        }
			    });
			}
        }
    }
</script>
<style scoped lang="less">
    .content {
		width: 100%;
		height: 100%;
        display: none;
        flex-direction: column;
		background-color: #F5F7F9;
    }
	.button_to{
		width: 100%;
		height: 150rpx;
		display: flex;
		align-items: center;
		bottom: 0;
		left: 0;
		background: #fff;
		padding: 30rpx;
		box-shadow: 0 0 3px #eee;
	}
	.btn {
		height: 70rpx;
		width: 100%;
		line-height: 70rpx;
		color: #FFF;
		border-radius: 40rpx;
		background: #FA8A62;
	}
    .text-area{
		margin-top: 80rpx;
		display: flex;
		justify-content: space-between;
		padding: 0 10%;
		.btn{
			text-align: center;
			height: 50rpx;
			font-size: 25rpx;
			width: 100%;
			line-height: 50rpx;
			color: #FFF;
			border-radius: 40rpx  0 0 40rpx;
			background: #FA8A62;
			margin-top: 40rpx;
			&:last-child{
				background-color: #54BFDF;
				border-left: 1px solid #eee;
				border-radius: 0  40rpx  40rpx 0;
			}
		}
	}
		
	.popup{
		font-size: 28rpx;
		.title{
			height: 70rpx;
			line-height: 70rpx;
			text-align: center;
			font-size: 30rpx;
		}
	}
	.list{
		// margin-top: 80rpx;
		flex: 1;
		display: flex;
		// padding: 40rpx;
		flex-wrap: wrap;
		justify-content: space-between;
		overflow: auto;
		.item{
			width: 46%;
			height: 200rpx;
			border-radius: 10rpx;
			background: #fff;
			margin-top: 20rpx;
			margin-left: 20rpx;
			margin-bottom: 20rpx;
			font-size: 14px;
			display: flex;
			justify-content: center;
			flex-direction: column;
			position: relative;
			view{	
				margin-left: 20rpx;
				line-height: 40rpx;
				color: #888888;
		}}
		.printItem{
			width: 100%;
			height: 350rpx;
			background-color: #fff;
			margin-bottom: 20rpx;
			border-radius: 20rpx;
			display: flex;
			align-items: center;
			justify-content: space-around;
			.qrcode{
				text-align: center;
				font-size: 12px;
				.qrcodeId{
					transform: scale(.9, .9);
				}
			}
			.cen{
				width: 55%;
				line-height: 55rpx;
			}
		}
	}
</style>