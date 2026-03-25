<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				上架单号：<text>123456</text>
			</view>
			<view class="info-detail">
				包装类型：<text>包装类型1</text>
			</view>
			<view class="info-detail">
				物料：<text>物料1</text>
			</view>
			<view class="info-detail">
				托盘位置：<text> 待归位区01</text>
			</view>
		</view>
		<view class="task-min-location">
			配送到良品库A2-1-07
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="sendToGoodWarehouse"></taskmodule>
		</view>
		<view class="confirm-btn" @click="open()">
			是否覆盖区域
		</view>
		<view class="pop-box">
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
					<button type="default" class="yes" @click="keep">是</button>
				</view>
			</view>
			</unipoPup>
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
				sendToGoodWarehouse:
					[
					{
						status: 1,
						title: '待归位区RFID自动感应，开启任务',
					},
					{
						status: 2,
						title: '将货品送到指定区域',
					},
					{
						status: 3,
						title: 'RFID二次感应，确定良品库位置是否正确',
					}
				],
			}
		},
		methods: {
			open(){
				this.$refs.popup.open();
			},
			keep(){
				uni.navigateTo({
					url:'/pages/taskgroup/shelftask/shelftaskthir'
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
