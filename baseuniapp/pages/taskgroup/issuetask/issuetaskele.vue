<template>
	<view class="task-wrapper">
		<view class="info-detail">
			发料单号：<text>123456</text>
		</view>
		<view class="task-location">
			配送至：集配区A2-1-07
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="issueSix"></taskmodule>
		</view>
		<view class="pop-box">
			<view class="confirm-btn" @click="open()">
				配送错误
			</view>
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
				<button type="default" class="yes" @click="goCollect()">是</button>
			</view>
		</view>
		</unipoPup>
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
			issueSix:[
				{
					status: 1,
					title: '请到库位02 RFID感应取托盘',
				},
				{
					status: 1,
					title: '请到指定区域RFID感应捡货',
				},
				{
					status: 2,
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
			goCollect(){
				uni.navigateTo({
					url:'/pages/taskgroup/issuetask/collecttask'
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
