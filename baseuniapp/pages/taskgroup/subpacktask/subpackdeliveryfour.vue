<template>
	<view  class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				分装单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储位：<text>集配区1</text>
			</view>
		</view>
		<view class="task-location">
			<view class="sp-text">
				配送至：线边区4
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="subpackDefir"></taskmodule>	
		</view>
		<view class="pop-box">
			<view class="confirm-btn" @click="hasAbnormal()">
				投放错误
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
							请投放到<text>线边2</text>
						</view>
					</view>
				</view>
			</unipoPup>
		</view>
		<view class="confirm-btn" @click="ifAb()">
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
				subpackDefir:[
					{
						status:"1",
						title:"RFID感应储位是否正确",
					},
					{
						status:"2",
						title:"配送到指定的线边区",
					},
					{
						status:"3",
						title:"RFID感应配送区域是否正确",
					},
					{
						status:"3",
						title:"复核数量",
					},
					
				]
			}
		},
		methods: {
			hasAbnormal() {
				this.$refs.popup.open();
			},
			ifAb(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpackabnormal'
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
</style>
