<template>
	<view class="content" :style="$store.state.skin">
		<titleBar v-if="type == 'TY'" :title="$t('我的')" bgColor="#fff" fontColor="#000" :showRight="false" ></titleBar>
		<view class="unerName">
			<image v-if="userList.avatar" :src="itemImg(userList.avatar)" mode=""></image>
			<image v-else src="../../../static/home/128/duanxin.png" mode=""></image>
			<view class="uner">
				<view class="title">
					{{userList.realname}}
				</view>
				<view class="account">
					{{$t('账号')}}：{{userList.username}}
				</view>
			</view>
		</view>
		<view class="unerlist" @click="operate('SZ')">
			<view class="left">
				<text :class="['iconfont','icon-shezhitianchong']"/>
				<view class="">{{$t('设置')}}</view>
			</view>
			<text :class="['iconfont','icon-xiangyoujiantou','jiantou']"/>
		</view>
		<view class="unerlist2" @click="operate('TC')">
			{{$t('退出登录')}}
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import api from '@/api/api.js'
	import tip from '@/common/util/tip.js'
	import { USER_INFO } from "@/common/util/constants"
	export default {
		data() {
			return {
				userList:{},
				type:'',
			}
		},
		onLoad(e) {
			this.type = e.type
		},
		mounted() {
			this.userList = uni.getStorageSync(USER_INFO)
		},
		computed:{
			itemImg(){
				let url = (a) => {
					return api.getFileAccessHttpUrl(a)
				}
				return url
			},
		},
		methods: {
			operate(type){
				let that = this
				if(type == 'SZ'){
					uni.navigateTo({
						url:'/pages/newPro/mine/setting'
					})
				}else if(type == 'TC'){
					uni.showModal({
						title: this.$t('提示'),
						content: this.$t('确定退出登录吗?'),
						cancelText: this.$t('取消'), // 取消按钮的文字  
						confirmText: this.$t('确认'),
						success: function (res) {
							if (res.confirm) {
								that.backToLogin()
							} 
						},
					})
				}
			},
			backToLogin(){
				api.logout().then(res => {
					tip.alert(this.$t('成功登出'),'success')
					uni.redirectTo({
						url: '/pages/login/login'
					})
				});
			},
		}
	}
</script>

<style  lang="less" scoped>
.content{
	width: 100%;
	height: 100%;
	background-color: rgba(247, 247, 247, 100);
	.unerName{
		padding-top: 100rpx;
		width: 100%;
		height: 250rpx;
		box-sizing: content-box;
		display: flex;
		background-color: #fff;
		align-items: center;
		.uner{
			.title{
				font-weight: 600;
				font-size: 38rpx;
				margin-bottom: 20rpx;
			}
			.account{
				font-size: 24rpx;
				color: #333;
			}
		}
		image{
			width: 150rpx;
			height: 150rpx;
			margin: 0 40rpx;
			border-radius: 10rpx;
			border:2rpx solid #e3e3e3;
		}
	}
	.unerlist{
		width: 100%;
		height: 90rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
		background-color: #fff;
		margin-top: 20rpx;
		padding: 30rpx;
		font-size: 28rpx;
		.left{
			display: flex;
			justify-content: center;
			align-items: center;
			.iconfont{
				font-size: 30rpx;
				margin-right: 20rpx;
				color: var(--primary-color);
			}
		}
		.jiantou{
			font-size: 30rpx;
		}
	}
	.unerlist2{
		width: 100%;
		height: 90rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		background-color: #fff;
		margin-top: 20rpx;
		padding: 30rpx;
		font-size: 30rpx;
		font-weight: 500;
	}
}
</style>
