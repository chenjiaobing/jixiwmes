<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('通讯录')" :showRight="false" :backIcon="false"></titleBar>
		<view class="search2">
			<view class="">
				<text :class="['iconfont','icon-sousuo']" />
				<input type="text" v-model="searchStr" @input="searchInput">
			</view>
		</view>
		<scroll-view scroll-y="true" class="pageList">
			<view class="item_list" v-for="item in mesListT" :key="item.id">
				<view class="title">{{item.title}}</view>
				<view class="item" v-for="v in item.list" @click="memberDet(v)">
					<image v-if="v.avatar" :src="itemImg(v.avatar)" mode=""></image>
					<image v-else src="../../../static/home/128/duanxin.png" mode=""></image>
					<view class="">{{v.realname}}</view>
				</view>
			</view>
		</scroll-view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import {
		http
	} from '@/common/service/service.js'
	import tip from '@/common/util/tip.js'
	import PinyinUtils from '@/utils/utils.js'
	import api from '@/api/api.js'
	export default {
		data() {
			return {
				searchStr: ''
			}
		},
		props:{
			mesList: {
				type: Array,
				default: []
			},
			mesListT: {
				type: Array,
				default: []
			},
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
			memberDet(item){
				uni.navigateTo({
					url: '/pages/newPro/linkman/memberDet?item=' + JSON.stringify(item) 
				});
			},
			searchInput(){
				if(this.searchStr){
					let arr5 = []
					this.mesList.map((item,index)=>{
						if(item.realname.indexOf(this.searchStr) != -1){
							arr5.push(item)
						}
					})
					this.$emit('dispose',arr5)
				}else{
					this.$emit('dispose',this.mesList)
				}
			},
		}
	}
</script>

<style lang="less" scoped>
	.content {
		width: 100%;
		height: 100%;
		display: flex;
		justify-content: center;
		flex-direction: column;
		align-items: center;
		background-color: #efefef;

		.search2 {
			width: 100%;
			height: 90rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			background-color: #fff;

			view {
				width: 90%;
				height: 70rpx;
				display: flex;
				border-radius: 10rpx;
				border: 2rpx solid #e3e3e3;
				align-items: center;
				justify-content: center;
				padding: 20rpx;
				background-color: #fff;
			}

			input {
				height: 100%;
				padding: 0 10rpx;
				flex: 1;
			}
		}

		.pageList {
			overflow: hidden;
			flex: 1;

			.item_list {
				width: 100%;
				color: #000;

				.title {
					height: 50rpx;
					line-height: 50rpx;
					background-color: #efefef;
					padding: 0 30rpx;
				}

				.item {
					height: 95rpx;
					padding-left: 30rpx;
					display: flex;
					align-items: center;
					background-color: #FFF;
					box-shadow: 0 0 1px 1px #efefef;
				}

				image {
					width: 75rpx;
					height: 75rpx;
					border-radius: 10rpx;
					margin-right: 30rpx;
				}
			}
		}
	}
</style>
