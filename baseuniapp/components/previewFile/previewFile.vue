<template>
	<view class="content">
		<view class="fileBox" v-for="(item,index) in previewData" >
			<image v-if="item.type == 'png'" :src="item.url" mode="" @click="preview(item, 'image')"></image> 
			<video v-if="item.type == 'mp4'" :src="item.url" @click="preview(item, 'video')"></video>
			<a v-if="item.type == 'com' || item.type == ''" class="goURL" :href="item.url" @click="preview(item, 'url')">
				<image src="../../static/toURL.png" mode=""></image>	
			</a>
		</view>
		
		<uni-popup type='center' animation :mask-click="false" ref="popup">
			<view class="popup">
				<view class="title">预览</view>
				<image v-if="showType == 'png'" :src="showURL" mode=""></image>
				<video v-if="showType == 'mp4'" :src="showURL"></video>
				<view class="cancel">
					<image src="../../static/cancel.png" mode="" @click="isClose()"></image>
				</view>
			</view>
		</uni-popup>
			
	</view>
</template>

<script>
	export default {
		name:"previewFile",
		data() {
			return {
				showURL: '',
				showType: ''
				
			};
		},
		props:{
			previewData: {
				type:Array,
				required: true
			}
		},
		methods:{
			preview(e, type) {
				if(type == 'image' || type == 'video') {
					this.showURL = e.url
					this.showType = e.type
					this.$refs.popup.open() 
					
				}
			},
			
			isClose() {
				this.$refs.popup.close()
				this.showURL =''
				this.showType = ''
			}
		}
	}
</script>

<style lang="less" scoped>
	.content {
		display: flex;
		.fileBox {
			width: 150rpx;
			height: 150rpx;
			margin-right: 20rpx;
			// background-color: #C8C7CC;
			border: 1px solid #ccc;
			margin-top: 20rpx;
			border-radius: 10rpx;
			image {
				width: 100%;
				height: 100%;
			}
			video {
				width: 100%;
				height: 100%;
			}
			.goURL {
				display: block;
				width: 100%;
				height: 100%;
				// background-color: pink;
				text-align: center;
				image {
					position: relative;
					top: 10rpx;
					left: 0;
					width: 100rpx;
					height: 100rpx;
				}
			}
		}
		
		.popup {
			background-color: #fff;
			width: 600rpx;
			padding: 20rpx;
			border-radius: 20rpx;
			font-size: 28rpx;
			.title {
				height: 70rpx;
				line-height: 70rpx;
				text-align: center;
				font-size: 36rpx;
			}
			.cancel {
				width: 560rpx;
				height: 70rpx;
				text-align: center;
				margin-top: 30rpx;
				image {
					height: 50rpx;
					width: 50rpx;
				}
			}
		}
		
	}
</style>
