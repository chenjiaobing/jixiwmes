<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				移库单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储区域：<text>良品库A-61</text>
			</view>
			<view class="info-detail">
				移库数量：<text>5箱</text>
			</view>
		</view>
		<view class="task-min-location">
				配送至：某某区域01
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="moveThir"></taskmodule>
		</view>
		<view class="confirm-btn" @click="goDe()">
			拣货完成
		</view>
		<view class="pop-box">
			<view class="confirm-btn" @click="deError()">
				配送区域错误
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
		<view class="confirm-btn" @click="toWholePa()">
			若是整托
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import unipoPup from '../../../components/uni-popup/uni-popup.vue';
	import taskmodule from '../../../components/taskmodule/taskmodule.vue';
	import { defineComponent, ref } from 'vue';
	export default defineComponent({
		components: {
			unipoPup,
			taskmodule
		},
		setup() {
			const popup = ref(null);
			const moveThir = ref([
				{
					status: "1",
					title: "请到托盘区取新的托盘（若没有RFID标签请粘贴RFID标签）",
				},
				{
					status: "1",
					title: "RFID扫描校验旧托盘是否正确",
				},
				{
					status: "1",
					title: "捡货进行换托",
				},
				{
					status: "2",
					title: "配送到指定的移库区位号",
				},
				{
					status: "3",
					title: "RFID感应移库位置是否正确",
				}
			]);

			const goDe = () => {
				uni.navigateTo({
					url: '/pages/taskgroup/movetask/movetaskfour'
				});
			};

			const deError = () => {
				popup.value.open();
			};

			const toWholePa = () => {
				uni.navigateTo({
					url: '/pages/taskgroup/movetask/movetaskfif'
				});
			};

			return {
				popup,
				moveThir,
				goDe,
				deError,
				toWholePa
			};
		}
	})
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
	.info-detail {
		position: relative;
		margin: 10rpx 0;
		padding-right: 30rpx;
		
		&::after {
			content: "i";
			position: absolute;
			right: 0;
			top: 50%;
			transform: translateY(-50%);
			width: 24rpx;
			height: 24rpx;
			background-color: #409EFF;
			color: white;
			border-radius: 50%;
			font-size: 16rpx;
			text-align: center;
			line-height: 24rpx;
			cursor: help;
		}
	}
</style>
