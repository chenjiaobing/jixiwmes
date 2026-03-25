<template>
	<view class="task-wrapper">
		<view class="info-detail">
			发料单号：<text>123456</text>
		</view>
		<view class="issue-deta">
			<view class="data-no">
			  批次：12345678
			</view>
			<view class="goods-num">
				物料1：<text>5</text>箱（总数<text>5</text>箱)
			</view>
			<view class="pack-ty">
				包装类型1
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="issueThir"></taskmodule>
		</view>
		  <view class="confirm-btn" @click="open()">
			有剩余
		  </view>
		  <view class="pop-box">
		 <unipoPup ref="popup" type="center">
				<view class="check-tip-box">
					<view class="image-container">
						<image src="../../../static/popimages/warning.png" mode=""></image>
					</view>
				<view class="check-text">
					有剩余，请立即归回原位
				</view>
			</view>
			<view class="bottom-text">
				归位后才可以继续组托或停止组托
				（归位后自动跳回上一页）
			</view>
			</unipoPup>
		</view>
		<view class="footer-btn">
			<button type="default" class="stop" @click="deliverTwo()">停止组托</button>
			<button type="default" class="continue">继续组托</button>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import unipoPup from '../../../components/uni-popup/uni-popup.vue'
	export default {
		components:{
			unipoPup
		},
		data() {
			return {
				issueThir:[
					{
						status: 1,
						title: '请到库位02 RFID感应取托盘',
					},
					{
						status: 2,
						title: '请到指定区域RFID感应捡货',
					},
					{
						status: 3,
						title: '将货品送到指定区域，RFID感应位置',
					},
					{
						status: 3,
						title: '发料完成，通知下个作业任务相关人员',
					}
				]
			}
		},
		methods: {
			open(){
				this.$refs.popup.open();
			},
			deliverTwo(){
				uni.navigateTo({
					url:'/pages/taskgroup/issuetask/issuetaskseven'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
 .issue-deta{
	 margin-top: 30rpx;
	 width: 695rpx;
	 height: 308rpx;
	 border: 1px solid rgba(187, 187, 187, 100);
	 display: flex;
	 flex-direction: column;
	 justify-content: space-around;
	 font-size: 40rpx;
	 view{
		 padding-left: 20rpx;
	 }
	 
 }
 .goods-num{
	 text{
		color: rgba(40, 138, 247, 100);
	 }
	 .uncom{
		 color:rgba(247, 0, 0, 100) ;
	 }
 }
 .footer-btn{
	 margin-top: 30rpx;
	 display: flex;
	 align-items: center;
	 button{
		 width: 322rpx;
		 line-height: 102rpx;
		 color: rgba(255, 255, 255, 100);
		 border-radius: 20rpx;
	 }
 }
 .stop{
	 background-color: rgba(247, 0, 0, 100);
 }
 .continue{
	 background-color: rgba(40, 138, 247, 100);
 }
 .check-tip-box{
	 margin-top: 80rpx;
	 margin-left: 40rpx;
 	 width: 574rpx;
 	 height: 448rpx;
 	 background-color: #FFFFFF;
 	 padding-top: 20rpx;
 }
 .image-container{
 	 width: 198rpx;
 	 height: 198rpx;
 	 margin-left: 180rpx;
 	 margin-bottom: 50rpx;
 	   image{
 		   width: 100%;
 		   height: 100%;
 	   }
 }
 .check-text{
 	 font-size: 36rpx;
 	 text-align: center;
 	 margin-bottom: 30rpx;
 }
 .bottom-text{
 	 margin-top: 50rpx;
	 margin-left: 40rpx;
 	 width: 600rpx;
 	 height: 126rpx;
 	 font-size: 40rpx;
 	 color: rgba(255, 255, 255, 100);
 }
 
</style>
