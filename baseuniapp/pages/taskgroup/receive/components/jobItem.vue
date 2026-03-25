<template>
	<view class="job-item"  @click="goSecPage()">
		<view class="imageStyle">
			<image src="../../../../static/34.png" mode="" ></image>
		</view>
		<view class="right">
			<view class="info">
                 <view class="left">
                 	<view :class="state == '普通'?'icon':'tag'">
                 		{{state}}
                 	</view>
					<view class="name-size">
						{{name}}
					</view>
                 </view>
				<view v-for="(item,index) in array" :key="index" class="info-size">
					{{item.title}}：{{item.leab}}
				</view>
            </view>
			<view class="task-process">
				<view class="process-info"  :style="'width:'+process+'%'">
				</view>
			</view>
			<view class="time-box">
				<view class="left-time">
					{{$t('jobItem.estimated-completion-time')}}：{{endTime}}
				</view>
				<view class="right-time">
					{{$t('jobItem.remaining-time')}}：{{surplusTime}}
				</view>
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		props: {
			name: String,
			level: String,
			process: Number,
			endTime: String,
			surplusTime: Number,
			array:Array, 
		},
		computed:{
			state(){
				let level1
				level1 = this.level || 0
				return level1 > 0 ? '紧急' : '普通' 
				
			},
			// state1(){
			// 	let level1
			// 	level1 = this.level || 0
			// 	return level1 > 0  ? true : false
			// }
		},
		data (){
			return {
				
			}
		},
		methods:{
			goSecPage(){
				// console.log('我被点击了88888')
				this.$emit('goComplete')
			}
		},
		
	}
</script>

<style lang="less" scoped>
	.job-item {
		position: relative;
		width: 710rpx;
		// height: 531rpx;
		margin-top: 20rpx;
		padding-left: 20rpx;
		margin-left: 20rpx;
		border-radius: 20rpx;
		font-size: 30rpx;
		font-family: PingFang SC;
		display: flex;
		background-color: #FFFFFF;
		border-bottom-width: 1px;
		border-bottom-style: solid;
		border-bottom-color: rgba(187, 187, 187, .3);
		padding-bottom: 25rpx;
		image{
			width: 30rpx;
			height: 30rpx;
			position: absolute;
			right: 20rpx;
			top: 210rpx;
			z-index: 10;
		}
		}
		.left {
			display: flex;
			margin-bottom: 20rpx;
			}
			.icon{
				width: 135rpx;
				line-height: 40rpx;
				border-style: solid;
				border-width: 1px;
				text-align: center;
				border-radius: 10rpx;
				color: #FFFFFF;
				margin-right: 10rpx;
				background-color: #00A7F6;
			}
			.tag {
				width: 135rpx;
				line-height: 40rpx;
				border-style: solid;
				border-width: 1px;
				text-align: center;
				border-radius: 10rpx;
				color: #FFFFFF;
				margin-right: 10rpx;
				background-color: #FF0C00;
			}
			.name-size{
				margin-top: 100rpx;
			}
			.info-size{
				margin-bottom: 30rpx;
			}

		.right {
			flex: 1;
			position: relative;

			.info {
				padding-left: 8rpx;

				view {
					margin-top: 16rpx;
				}
			}
			}

			.task-process {
				margin-top: 24rpx;
				background-color: #ececec;
				height: 22rpx;
				border-radius: 20rpx;
				margin-right: 10rpx;
			}
			.process-info {
			  height: 22rpx;
		      border-radius: 20rpx;
		      background: #afdf7a;
		      text-align: center;
		      color: #FFFFFF;
	       }

			.time-box {
				margin-top: 24rpx;
				color: #2a2a2a;
				display: flex;
				.left-time {
					margin-right: 30rpx;
				}
			}
</style>
