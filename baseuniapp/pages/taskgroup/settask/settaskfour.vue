<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				上线单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储区：<text>翻包区</text>
			</view>
		</view>
		<view class="task-location">
			<view class="sp-text">
				请配送到集配区02
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="setThir"></taskmodule>
		</view>
		<view class="set-detail">
			<view class="detail-one">
				本次需配送<text class="fir-num">5</text>架盛具，<text class="sec-num">20</text>箱，<text class="thir-num">5</text>个工位
			</view>
			<view class="detail-two">
				需回空<text class="four-num">3</text>架
			</view>
		</view>
        <view class="pop-num-box">
			<view class="confirm-btn" @click="open()">
				复核数量
			</view>
        	<unipoPup ref="popup" type="center">
        		<view class="recheck-box">
        			<view class="input-num">
        				<view class="recheck-num">
        					请输入复核数量
        				</view>
        				<input type="number" pattern="\d*" value="" />
        			</view>
        			<button class="recheck-btn">
        				确定
        			</button>
        		</view>
        	</unipoPup>
        </view>
		<view class="pop-box">
			<view class="confirm-btn" @click="deliverError()">
				配送区域错误
			</view>
			<unipoPup ref="popup2" type="center">
				<view class="check-tip-box">
					<view class="image-container">
						<image src="../../../static/popimages/warning.png" mode=""></image>
					</view>
				<view class="check-text">
					配送区域错误！是否覆盖？
				</view>
				<view class="btn-container">
					<button type="default" class="no">否</button>
					<button type="default" class="yes">是</button>
				</view>
			</view>
			</unipoPup>
		</view>
		<view class="confirm-btn" @click="ifAbnormal()">
			若异常
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import unipoPup from '../../../components/uni-popup/uni-popup.vue'
	export default {
		components: {
			unipoPup
		},
		data() {
			return {
			setThir: [
				{
					status: 1,
					title: 'RFID感应储位是否正确',
				},
				{
					status: 2,
					title: '配送到指定的上线区域',
				},
				{
					status: 3,
					title: 'RFID感应配送线边是否正确',
				},
			]
			}
		},
		methods: {
				open() {
					this.$refs.popup.open();
				},
				errorArea(){
					this.$refs.popup1.open();
				},
				deliverError(){
					this.$refs.popup2.open();
				},
				ifAbnormal(){
					uni.navigateTo({
						url:'/pages/taskgroup/settask/setabnormal'
					})
				}
		}
	}
</script>

<style lang="less" scoped>
 .set-detail{
	 margin-top: 20rpx;
	 font-size: 32rpx;
 }
 .detail-one{
	 margin: 30rpx 0 ;
 }
 .fir-num,
 .sec-num,
 .thir-num,
 .four-num{
	 font-size: 40rpx;
 }
 .fir-num{
	 color:rgba(40, 138, 247, 100);
 }
 .sec-num{
	color: rgba(247, 113, 40, 100); 
 }
 .thir-num{
	 color: rgba(2, 210, 70, 100);
 }
 .four-num{
	 color: rgba(255, 0, 0, 100);
 }
 .recheck-box {
 	width: 574rpx;
 	height: 372rpx;
 	background-color: #FFFFFF;
 	padding-top: 20rpx;
 	font-size: 40rpx;
 }
 
 .input-num {
 	padding-top: 30rpx;
 	margin-bottom: 50rpx;
 	display: flex;
 	justify-content: space-around;
 
 	input {
 		width: 200rpx;
 		height: 104rpx;
 		border: 1px solid rgba(187, 187, 187, 100);
 	}
 
 }
 .recheck-num{
 	margin-top: 30rpx;
 }
 .recheck-btn{
 	background-color: rgba(40, 138, 247, 100);
 	width: 498rpx;
 	line-height: 116rpx;
 	color: rgba(255, 255, 255, 100);
 	text-align: center;
 	border-radius: 32px;
 }
 .check-tip-box {
 	width: 574rpx;
 	height: 448rpx;
 	background-color: #FFFFFF;
 	padding-top: 20rpx;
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
 
 .put-error-box {
 	width: 384rpx;
 	height: 102rpx;
 	font-size: 32rpx;
 	margin-left: 110rpx;
 
 	text {
 		color: #FF0000;
 	}
 }
 .tip-box{
 	margin-bottom: 20rpx;
 }
 .check-text{
 	 font-size: 36rpx;
 	 text-align: center;
 	 margin-bottom: 40rpx;
 }
 .btn-container{
 	 display: flex;	 	 
 	 button{
 		 width: 202rpx;
 		 height: 94rpx;
 		 color: #FFFFFF;
 		 font-size: 40rpx;
 	 }
 }
 .no{
 	background-color: rgba(255, 0, 0, 100);
 	
 }
 .yes{
 	 background-color: rgba(40, 138, 247, 100);
 }
</style>
