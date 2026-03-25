<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				逆向单号：<text>123456</text>
			</view>
			<view class="info-detail">
				逆向区域：<text>线边01</text>
			</view>
			<view class="info-detail">
				物料：<text>物料1</text>
			</view>
		</view>
		<view class="task-min-location">
			<view class="sp-min">
				移至：待检区61
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="reverseThir"></taskmodule>	
		</view>
		<view class="pop-box">
			<view class="confirm-btn" @click="errorDe()">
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
		<view class="confirm-btn" @click="ifAbnormal()">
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
				reverseThir:[
					{
						status:"1",
						title:"RFID扫描校验盛具是否正确",
					},
					{
						status:"1",
						title:"输入逆向数量",
					},
					{
						status:"2",
						title:"配送到指定的储位",
					},
					{
						status:"3",
						title:"RFID感应储位是否正确",
					},
					
				]
			}
		},
		methods: {
			errorDe(){
				this.$refs.popup.open();
			},
			ifAbnormal(){
				uni.navigateTo({
					url:'/pages/taskgroup/reversetask/reverseabnormal'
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
