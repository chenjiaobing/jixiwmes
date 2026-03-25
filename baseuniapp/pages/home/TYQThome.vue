<template>
	<view :style="$store.state.skin">
		<titleBar :title="'WMS'" :showRight="false" :backIcon="false"></titleBar>
		<view class="" v-if="swiperList.length > 0">
			<view class="content" v-for="(item,index) in swiperList" :key="index" @click="goPage(item)" >
				<view class="left">
					<view class="bgc">
						<image :src="itemImg(item.picture)" mode=""></image>
					</view>
				</view>
				<view class="right">
					<view class="title">{{item.appmodelName}}</view>
					<view class="line"></view>
				</view>
			</view>
		</view>
		<view class="" v-else style="margin-top: 200rpx;">
			<u-empty text="所谓伊人，在水一方" mode="list"></u-empty>
		</view>
		<u-button style="width: 50%;margin-top: 50rpx;" type="info" v-show="indexKey != 0" @click="goBack">返回上级</u-button>
	</view>
</template>

<script>
	import api from '@/api/api.js'
	export default { 
		data() {   
			return {
				swiperList: [
				],
				swiperList2: [],
				indexKey:0,
			}
		},
		onLoad() {
		},
		onShow() {
			this.getDetails()
		},
		mounted() {
			this.getDetails()
		},
		computed:{
			itemImg(){
				let url = (a) => {
					return api.getFileAccessHttpUrl(a)
				}
				return url
			},
		},
		methods:{
			getTaskNum() {
				this.$http.get('/base/pdaGapi/theremainingtasks').then(res => {
					let data = res.data.result
					let newSwiperList = JSON.parse(JSON.stringify(this.swiperList))
					newSwiperList.map((item,index) => {
						for(let key in data) {
							if(item.appmodelCode == key) {
								item['num'] = data[key]
							} 
						}
						
					})
					this.swiperList = newSwiperList
				})
			},
			goPage(e) {
				if(e.route){
					uni.navigateTo({
						url:e.route
					})
				}else{
					this.indexKey = e.appmodelCode
					this.swiperList = this.buildNestedArray()
				}
			},
			goBack(){
				let arr = this.indexKey.split("-")
				let arr2 = [];
				if(arr.length == 1){
					arr2 =  this.swiperList2.filter(item => item.appmodelCode.split('-').length == 1);
					this.indexKey = "0"
				}else{
					arr.pop()
					this.indexKey = arr.join("-")
					arr2 =  this.buildNestedArray()
				}
				this.swiperList = arr2
			},
			getDetails(){
				let data = {
					params:{type:'TYQT'},
				}
				this.$http.get('/wmsapi/wmsapp/appfunctionList',data).then(res => {
					if (res.data.success) {
						res.data.result.sort((a,b)=>{ return a.appmodelSort-b.appmodelSort})
						this.swiperList2 = res.data.result
						let arr = res.data.result.filter(item => item.appmodelCode.split('-').length == 1);
						this.swiperList = arr
					}
				})
			},
			buildNestedArray() {
				let num = this.indexKey.split('-').length
				let arr = this.swiperList2.filter(item => item.appmodelCode.startsWith(this.indexKey + '-') && item.appmodelCode.split('-').length == (num + 1));
				return arr
			},
		}
	}
</script>

<style lang="less" scoped>
	.content {
		display: flex;
		width: 100%;
		height: 130rpx;
		background-color: #fff;
		/deep/ .u-form-item{
			padding: 2rpx 0;
		}	
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
		.left {
			display: flex;
			justify-content: center;
			padding:0 20rpx;
			align-items: center;
			.bgc {
				display: flex;
				justify-content: center;
				align-items: center;
				width: 100rpx;
				height: 100rpx;
				background-color: #F0F0F0;
				border-radius: 10rpx;
				image {
					width: 90rpx;
					height: 90rpx;
				}
			}
		}
		
		.right {
			flex: 1;
			display: flex;
			flex-direction: column;
			position: relative;
			padding-left: 10rpx;
			.title {
				margin-top: 30rpx;
				margin-bottom: 15rpx;
				font-size: 44rpx;
			}
			.leave {
				color:#ab9999;
				font-size: 25rpx;
			}
			.line {
				position: absolute;
				bottom: 0rpx;
				left: 0;
				width: 100%;
				height: 1px;
				background-color: #F0F0F0;
			}
		}
		
	}
</style>