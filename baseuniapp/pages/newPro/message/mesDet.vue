<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('消息详情')" :showRight="false" ></titleBar>
		<view class="content_t">
			<view class="title">
				{{details.titile}}
			</view>
			<view class="">
				{{$t('发布人')}}：{{details.sender}}
			</view>
			<view class="" style="border-bottom: 2rpx #e3e3e3 solid;">
				{{$t('发布时间')}}： {{details.sendTime}}
			</view>
			<view class="content_body" v-html="details.msgContent">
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
				id:'',
				details:{}
			}
		},
		onLoad({item}) {
			console.log(item)
			this.details = JSON.parse(item) 
			// this.getLsit()
		},
		methods: {
			// getLsit() {
			// 	let params = {
			// 		params:{id: this.id}
			// 	}
			// 	http.get('/sys/sysAnnouncementSend/getMyAnnouncementSend', params).then(res => {
			// 		if (res.data.success) {

			// 		}
			// 	})
			// }
		}
	}
</script>

<style lang="less" scoped>
	.content {
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;
		.content_t{
			width: 100%;
			padding: 20rpx;
			color:  #a3a3a3;
			font-weight: 400;
			font-size: 24rpx;
			view{
				line-height: 40rpx;
			}
			.title{
				font-size: 32rpx;
				padding-left: 0;
				font-weight: 500;
				color: #000;
			}
			.content_body{
				padding: 30rpx;
				font-size: 32rpx;
				padding-left: 0;
				font-weight: 500;
				color: #000;
			}
		}
	}
</style>
