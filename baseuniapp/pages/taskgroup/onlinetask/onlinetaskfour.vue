<template>
	<view class="task-wrapper">
		<view class="task-top-info">
				<view class="info-detail">
					上线单号：<text>123456</text>
				</view>
				<view class="info-detail">
					存储区：<text>集配区02</text>
				</view>
		</view>
		<view class="task-location">
			<view class="sp-text">
				请配送到线边02
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="onlineThir"></taskmodule>
		</view>
		<view class="pop-box">
			<view class="confirm-btn" @click="putError()">
				投放区域错误提示
			</view>
			<unipoPup ref="popup" type="center">
				<view class="check-tip-box">
					<view class="image-container">
						<image src="../../../static/popimages/warning.png" mode=""></image>
					</view>
					<view class="put-error-box">
						<view class="tip-box">
							注意！您当前投放区域错误
						</view>
						<view class="put-right-error">
							请投放到<text>线边01</text>
						</view>
					</view>
				</view>
			</unipoPup>
		</view>
		<view class="pop-box">
			<view class="confirm-btn" @click="needPic()">
				需拍照
			</view>
			<unipoPup ref="popup1" type="center">
				<view class="check-tip-box">
					<view class="image-container">
						<image src="../../../static/popimages/warning.png" mode=""></image>
					</view>
						<view class="take-box">
							投放的物料1需要拍照
						</view>
						<button type="default" class="take-pic">拍照</button>
				</view>
			</unipoPup>
		</view>
		<view class="confirm-btn" @click="ifAbnormal1()">
			若有异常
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
				onlineThir: [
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
			putError(){
				this.$refs.popup.open();
			},
			needPic(){
				this.$refs.popup1.open();
			},
			ifAbnormal1(){
				uni.navigateTo({
					url:'/pages/taskgroup/onlinetask/onlineabnormal'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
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
	.take-box{
		  font-size: 36rpx;
		  margin-left: 120rpx;
		  margin-bottom: 30rpx;
	}
	.take-pic{
		  width: 400rpx;
	    line-height: 114rpx;
		  background-color: rgba(40, 138, 247, 100);
		  color: rgba(255, 255, 255, 100);
		  font-size: 40rpx;
	}
</style>
