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
				物料1：<text>1</text>箱（总数<text>5</text>箱，未完<text class="uncom">4</text>箱）
			</view>
			<view class="pack-ty">
				包装类型1
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="issueThir"></taskmodule>
		</view>
		<view class="footer-btn">
			<button type="default" class="stop">停止组托</button>
			<button type="default" class="continue" @click="continuePa">继续组托</button>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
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
			continuePa(){
				uni.navigateTo({
					url:'/pages/taskgroup/issuetask/issuetaskfour'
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
</style>
