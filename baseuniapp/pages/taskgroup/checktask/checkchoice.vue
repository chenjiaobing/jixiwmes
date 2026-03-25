<template>
	<view class="pop-box">
		<button type="default" @click="open">打开弹窗</button>
		<unipoPup ref="popup" type="center">
			<view class="check-tip-box">
				<view class="image-container">
					<image src="../../../static/popimages/warning.png" mode=""></image>
				</view>
			<view class="check-text">
				是否继续检验？
			</view>
			<view class="btn-container">
				<button type="default" class="no">否</button>
				<button type="default" class="yes">是</button>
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
				
			}
		},
		methods: {
			open(){
				this.$refs.popup.open();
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
