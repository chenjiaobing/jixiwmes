<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				移库单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储区域：<text>良品库A-61</text>
			</view>
		</view>
		<view class="task-location">
			<view class="sp-text">
				移库至：高架库G-61
			</view>	
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="moveFif"></taskmodule>
		</view>
	<view class="pop-box">
		<view class="confirm-btn" @click="faultError()">
			配送错误
		</view>
			<unipoPup ref="popup" type="center">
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
		<view class="confirm-btn" @click="abnor()">
			若异常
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
				moveFif:[
					{
						status:"1",
						title:"RFID扫描校验旧托盘是否正确",
					},
					{
						status:"2",
						title:"配送到指定的移库区位号",
					},
					{
						status:"3",
						title:"RFID感应移库位置是否正确",
					},]
			}
		},
		methods: {
			faultError(){
				this.$refs.popup.open();
			},
			abnor(){
				uni.navigateTo({
					url:'/pages/taskgroup/movetask/moveabnormal'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
	.check-tip-box{
		 width: 574rpx;
		 height: 448rpx;
		 background-color: #FFFFFF;
		 padding-top: 20rpx;
	}
	.image-container{
		 width: 198rpx;
		 height: 198rpx;
		 margin-left: 180rpx;
		 margin-bottom: 30rpx;
		   image{
			   width: 100%;
			   height: 100%;
		   }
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
