<template>
	<!-- ref="popup" -->
	<uni-popup type='center' animation :mask-click="false" ref="popup">
		<view class="popup">
			<view class="title">蓝牙设备</view>
			<scroll-view :scroll-y="true" show-scrollbar="true" style="min-height: 400rpx;">
				<view class="btDevice" v-for="(device,index) in deviceList" :key="index">
					<view class="left">{{device.name}}</view>
					<button type="primary" plain size="mini" @click="goPrint(device)">打印</button>
				</view>
			</scroll-view>
			<view class="cancel">
				<image src="../../static/cancel.png" mode="" @click="isClose()"></image>
			</view>
		</view>
	</uni-popup>
</template>

<script>
	import Print from './index.js'
	export default {
		name: "myBluetoothPrint",
		data() {
			return {
				show: {
					setting: false
				},
				deviceList: [],
				// arr: [
					// {
					// 	text: "! 0 250 530 505 1\r\n" +
					// 		// 二维码
					// 		"BARCODE QR 10 90 M 2 U 9\r\n" +
					// 		"MA," + "item.qrcodeId" + "\r\n" +
					// 		"ENDQR\r\n" +
					// 		"SETMAG 1 2\r\n" +
					// 		"TEXT 8 0 260 55 品名:" + "sampleNumber" + "\r\n" +
					// 		"TEXT 8 0 260 105 颜色:" + "sampleColor" + "\r\n" +
					// 		"TEXT 8 0 260 155 批号:" + "batchNumber" + "\r\n" +
					// 		// "TEXT 8 0 260 205 备注:" + item.colorRemark + "\r\n" +
					// 		"TEXT 8 0 260 205 厂家色号:" + "supplierColorNumber" + "\r\n" +
					// 		"TEXT 8 0 260 255 备注:" + "remark" + "\r\n" +
					// 		"TEXT 8 0 260 305 数量:" + "orderWeight" + "\r\n" +
					// 		"SETMAG 1 1\r\n" +
					// 		"TEXT 8 0 65 320 " + "qrcodeId" + "\r\n" +
					// 		"PRINT\r\n"
					// },
					
					// {
					// 	text: "! 0 250 530 505 1\r\n" +
					// 		// 二维码
					// 		"BARCODE QR 10 90 M 2 U 9\r\n" +
					// 		"MA," + "qrcodeId" + "\r\n" +
					// 		"ENDQR\r\n" +
					// 		"SETMAG 1 2\r\n" +
					// 		"TEXT 8 0 260 55 品名:" + "sampleNumber" + "\r\n" +
					// 		"TEXT 8 0 260 105 颜色:" + "sampleColor" + "\r\n" +
					// 		"TEXT 8 0 260 155 批号:" + "batchNumber" + "\r\n" +
					// 		// "TEXT 8 0 260 205 备注:" + item.colorRemark + "\r\n" +
					// 		"TEXT 8 0 260 205 厂家色号:" + "supplierColorNumber" + "\r\n" +
					// 		"TEXT 8 0 260 255 备注:" + "remark" + "\r\n" +
					// 		"TEXT 8 0 260 305 数量:" + "orderWeight" + "\r\n" +
					// 		"SETMAG 1 1\r\n" +
					// 		"TEXT 8 0 65 320 " + "qrcodeId" + "\r\n" +
					// 		"PRINT\r\n"
					// }
				// ],
					
				arr: []
			};
		},

		components: {},
		onLoad() {},
		methods: {
			getDeviceList() {
				this.deviceList = Print.initPrinter()
			},
			goPrint(item) {
				let that = this
				console.log(that.arr)
				Print.printSomething(item, that.arr)
			},
			isShow(e) {
				let arr1 = []
				let arr2 = []
				e.map(item =>{
					arr1.push(item.split("\\r\\n"))
				})
				arr1.map((item,index)=>{
					let str = ''
					item.map((v,i)=>{
						str += (v + "\r\n")
				    })
					arr2.push(str)
				})
				this.arr = arr2
				this.$refs.popup.open() 
				this.getDeviceList() 
			},
			isClose() {
				this.$refs.popup.close()
			}
		}
	}
</script>

<style scoped lang="less">
	.popup {
		background-color: #fff;
		width: 600rpx;
		padding: 20rpx;
		border-radius: 20rpx;
		font-size: 28rpx;
		.title {
			height: 70rpx;
			line-height: 70rpx;
			text-align: center;
			font-size: 36rpx;
		}

		.btDevice {
			display: flex;
			justify-content: space-between;
			align-items: center;
			width: 560rpx;
			text-align: center;
			padding: 10rpx 0;
			.left{
				display: flex;
				align-items: center;
				font-size: 32rpx;
				flex: 1;
			}
		}
		
		.cancel {
			width: 560rpx;
			height: 70rpx;
			text-align: center;
			margin-top: 30rpx;
			image {
				height: 50rpx;
				width: 50rpx;
			}
		}
	}
</style>
