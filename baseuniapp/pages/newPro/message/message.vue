<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('消息')" :showRight="false" :backIcon="type == 'TY'">
			<view class="allread" slot="right" @click="allread">
				{{$t('全部已读')}}
			</view>
		</titleBar>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<view class="item" v-for="(item,index) in mesList" :key="item.id" @click="goEmailDetailPage(item)">
				<view class="left">
					<view class="">
						{{item.titile}}
					</view>
					{{item.sendTime}}
				</view>
				<view class="right" :style="{color:item.readFlag == 0?'#f00':'#0793ff'}">
					{{item.readFlag == 0?$t('未读'):$t('已读')}} </view>
			</view>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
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
				mesList: [],
				params: {
					pageNo: 1,
					pageSize: 20
				},
				allNum:1,
				status: 'more',
				type:'',
			}
		},
		onLoad(e) {
			this.type = e.type
		},
		mounted() {
			this.getLsit(1)
		},
		methods: {
			goEmailDetailPage(item){
				 if(item.readFlag == '0'){
					let readUrl = '/sys/sysAnnouncementSend/editByAnntIdAndUserId';
					this.$http.put(readUrl,{anntId:item.anntId}).then((res)=>{
						this.mesList = []
						this.params.pageNo = 1
						this.getLsit(1)
					})					
				}
				uni.navigateTo({
					url: '/pages/newPro/message/mesDet?item=' + JSON.stringify(item) 
				});
			},
			allread(){
				let that = this
				uni.showModal({
					title: this.$t('提示'),
					content: this.$t('是否确认全部已读?'),
					success: function (res) {
						if (res.confirm) {
							http.put('/sys/sysAnnouncementSend/readAll').then((res)=>{
								if (res.data.success) {
									tip.toast(this.$t('全部已读成功'))
									that.mesList = []
									that.params.pageNo = 1
									that.getLsit(1)
								}else{
									tip.toast(this.$t('操作失败'))
								}
							})
						} 
					},
				})
			},
			scrollLower() {
				console.log(333)
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				this.params.pageNo++
				this.getLsit()
			},
			getLsit(e) {
				if(e == 1){
					this.params.pageNo = 1
					this.mesList = []
				}
				let params = {
					params: this.params
				}
				http.get('/sys/sysAnnouncementSend/getMyAnnouncementSend', params).then(res => {
					if (res.data.success) {
						this.allNum = res.data.result.total
						this.status = "noMore"
						this.mesList = [...this.mesList,...res.data.result.records]
					}
				})
			}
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
		.allread{
			width: 100%;
			height: 100%;
			display: flex;
			justify-content: flex-end;
			align-items: center;
			font-size: 28rpx;
		}
		.pageList {
			overflow: hidden;
			flex: 1;

			.item {
				background-color: #fff;
				width: 100%;
				min-height: 100rpx;
				display: flex;
				align-items: center;
				justify-content: space-between;
				padding: 10rpx 20rpx;
				border-bottom: 2rpx solid #e3e3e3;

				&:last-child {
					border-bottom: 0
				}

				.left {
					min-height: 90rpx;
					display: flex;
					flex-direction: column;
					justify-content: space-between;
					color: #a3a3a3;

					view {
						font-size: 30rpx;
						font-weight: 500;
						color: #000;
					}
				}

				// .right{
				// 	color:#a3a3a3;
				// }
			}

		}
	}
</style>
