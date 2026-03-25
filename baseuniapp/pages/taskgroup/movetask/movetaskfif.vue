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
		<view class="material-box">
			<view class="material-name">
				<view class="name-title">
				  物料
				</view>
				<view class="specific-name">
				  物料1
				</view>
				<view class="specific-name">
				  物料2
				</view>    
				<view class="specific-name">
				  物料3
				</view>    
			</view>
			<view class="material-num">
				<view class="num-title">
					数量
				</view>
				<view class="specific-num">
					10
				</view >
				<view class="specific-num">
					20
				</view>
				<view class="specific-num">
					30
				</view>
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="moveFour"></taskmodule>
		</view>
		<view class="confirm-btn" @click="toMove()">
			配送
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref } from 'vue';
	import taskmodule from '../../../components/taskmodule/taskmodule.vue';
	export default defineComponent({
		components: {
			taskmodule
		},
		setup() {
			const moveFour = ref([	
				{
					status: "2",
					title: "RFID扫描校验旧托盘是否正确",
				},
				{
					status: "3",
					title: "配送到指定的移库区位号",
				},
				{
					status: "3",
					title: "RFID感应移库位置是否正确",
				},
			]);

			const toMove = () => {
				uni.navigateTo({
					url: '/pages/taskgroup/movetask/movetasksix'
				});
			};

			return {
				moveFour,
				toMove
			};
		}
	})
</script>

<style lang="less" scoped>
  .material-box{
	  border: 1px solid rgba(187, 187, 187, 100);
	  margin-top: 30rpx;
	  display: flex;
	  padding: 10rpx 30rpx;
	  
  }
  .name-title,
  .num-title{
	 font-size: 40rpx;
	 padding-bottom: 20rpx;
  }
  .material-name{
	  margin-right: 460rpx;
  }
  .specific-name,
  .specific-num{
	  padding-bottom: 20rpx;
  }
  .specific-num{
	  padding-left: 20rpx;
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
