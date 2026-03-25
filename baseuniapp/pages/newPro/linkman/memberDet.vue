<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title=" " :showRight="false" bgColor="#fff" fontColor='#000'></titleBar>
		<view class="unerName">
			<image v-if="details.avatar" :src="details.avatar" mode=""></image>
			<image v-else src="../../../static/home/128/duanxin.png" mode=""></image>
			<view class="uner">
				<view class="title">
					{{details.realname}}
				</view>
				<view class="account">
					{{$t('账号')}}：{{details.username}}
				</view>
			</view>
		</view>
		<view class="unerlist_s">
			<view class="unerlist">
				<view class="left">
					<view class="">{{$t('生日')}}</view>
				</view>
				<view class="right">
					<view class="">{{details.birthday}}</view>
				</view>
			</view>
			<view class="unerlist">
				<view class="left">
					<view class="">{{$t('性别')}}</view>
				</view>
				<view class="right">
					<view class="">{{details.sex == 1?$t('男'):$t('女')}}</view>
				</view>
			</view>
			<view class="unerlist">
				<view class="left">
					<view class="">{{$t('邮箱')}}</view>
				</view>
				<view class="right">
					<view class="">{{details.email}}</view>
				</view>
			</view>
			<view class="unerlist">
				<view class="left">
					<view class="">{{$t('手机号码')}}</view>
				</view>
				<view class="right">
					<view class="">{{details.phone}}</view>
				</view>
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import {
		http
	} from '@/common/service/service.js'
	import tip from '@/common/util/tip.js'
	export default {
		data() {
			return {
				id: '',
				details: {}
			}
		},
		onLoad({
			item
		}) {
			console.log(JSON.parse(item))
			this.details = JSON.parse(item)
		},
		methods: {}
	}
</script>

<style lang="less" scoped>
	.content {
		width: 100%;
		height: 100vh;
		background-color: rgba(247, 247, 247, 100);
		overflow: hidden;
		.jiantou{
			width: 100%;
			background-color: #fff;
			height: 50rpx;
		}
		.unerName {
			padding-top: 50rpx;
			width: 100%;
			height: 250rpx;
			box-sizing: content-box;
			display: flex;
			background-color: #fff;
			align-items: center;

			.uner {
				.title {
					font-weight: 600;
					font-size: 38rpx;
					margin-bottom: 20rpx;
				}

				.account {
					font-size: 24rpx;
					color: #333;
				}
			}

			image {
				width: 150rpx;
				height: 150rpx;
				margin: 0 40rpx;
				border-radius: 10rpx;
				border: 2rpx solid #e3e3e3;
			}
		}

		.unerlist_s {
			background-color: #fff;
			padding-left: 30rpx;
		}

		.unerlist {
			width: 100%;
			display: flex;
			min-height: 80rpx;
			justify-content: space-between;
			align-items: center;
			background-color: #fff;
			font-size: 28rpx;
			padding: 10rpx 30rpx 10rpx 0rpx;
			border-bottom: 2rpx solid #e3e3e3;

			&:last-child {
				border-bottom: 0
			}

			.left {
				display: flex;
				justify-content: center;
				align-items: center;
				font-size: 28rpx;
			}

			.right {
				display: flex;
				align-items: center;
				justify-content: center;
				color: #333;

				view {
					margin-right: 20rpx;
				}

				.unerIMG {
					width: 80rpx;
					height: 80rpx;
					margin: 0 20rpx;
					border-radius: 10rpx;
					border: 2rpx solid #e3e3e3;
				}

				.jiantou {
					width: 20rpx;
					height: 30rpx;
				}
			}
		}
	}
</style>
