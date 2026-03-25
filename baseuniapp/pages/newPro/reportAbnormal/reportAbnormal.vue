<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('异常上报')" :showRight="false"></titleBar>
		<view class="btnBox">
			<view class="btnItem" @click="SBclick(item)" v-for="(item,index) in abnormalconditionList" :key="index" :style="{background: setColor()}">
				{{item.unnormalName}}
			</view>
		</view>
		<uni-popup type='center' animation maskClick ref="popup">
			<view class="show-box-bg wx-login-box">
				<view class="conten2">
					<view class="titl">
						{{ textmsg.title }}
					</view>
					<view class="text">
						<view class="">
							<uploadFile @change='uploadFileChange' />
							<ArrangeText type="textArea" :title="$t('上报原因')" v-model="unnarmalDesc" titleSize='14' />
						</view>
					</view>
					<view class="text" style="margin-bottom: 50rpx;">
						{{ textmsg.contentTwo || '' }}
					</view>
					<view class="btn-box">
						<view class="cancel" @tap="cancel()">
							{{ textmsg.cancelText }}
						</view>
						<view class="confirm" @tap="success()">
							{{ textmsg.confirmText }}
						</view>
					</view>
				</view>
			</view>
		</uni-popup>
		
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import api from '@/api/api.js';
	export default {
		data() {
			return {
				ceshiData: '',
				unnarmalDesc: '',
				textmsg: {
					title: this.$t('上报信息'),
					content: '',
					cancelText:  this.$t('取消'),
					confirmText: this.$t('确定'),
					success: (res) => {},
					cancel: (res) => {},
				},
				objectNo:{},
				abnormalconditionList: [],
				objListL:[],
				imageList:[],
				unnormal:{},
				binNo:'',
				baseIp:uni.getStorageSync('baseIp'),
				disabledFlag: false,
				path:'',
				query:'',
				YCitem:{},
			};
		},
		computed:{
		},
		onLoad(option){
			this.path = option.path
			this.query = option.query
			this.linkType = option.linkType
			this.getAbnormalcondition()
		},
		methods:{
			success(){
				// 保存异常信息
				this.addAbnormalcondition()
			},
			SBclick(item) {
				this.YCitem = item
				this.$refs.popup.open()
			},
			cancel() { // 取消
				this.$refs.popup.close()
			},
			uploadFileChange(e) {
				this.ceshiData = e
			},
			setColor(){
				var r = Math.floor(Math.random()*150);
				var g = Math.floor(Math.random()*150);
				var b = Math.floor(Math.random()*150);
				var color = `rgba(${r},${g},${b},1)`
				return color;
			},
			getAbnormalcondition(){
				let param = {
					params: {
						attr1: this.path,
						pageSize:999
					},
				}
				this.$http.get('/base/baseUnnormal/list1', param).then(res=>{
					if(res.data.success){
						this.abnormalconditionList = res.data.result.records
					}
				})
			},
			addAbnormalcondition(){
				let fileurl = this.ceshiData.join(',')
				if(!fileurl) return  uni.showToast({title: this.$t('请先上传凭证'), icon: "none" })
				if(!this.unnarmalDesc) return  uni.showToast({title: this.$t('请输入上报原因'), icon: "none" })
				let data2 = {
					attr1: this.path,
					attr2: this.query,
					unnarmalDesc:this.YCitem.unnormalName,
					attr3:fileurl,
				}
				let data = {
					fileAddr: fileurl,
					linkNo: JSON.parse(this.query)['orderId'],
					attr1: this.unnarmalDesc,
					linkType: this.linkType?this.linkType:'理货',
				}
				uni.showLoading({title: this.$t('请稍后'),mask: true});
				this.$http.post(`/busi/busiAttch/add`, data).then(res => {
					this.$http.post('/busi/busiUnnormal/addall',data2).then(res=>{
						uni.showToast({ title: res.data.message, icon: 'none'})
						if(res.data.success){
							this.cancel()
							uni.navigateBack({ delta: 1 })
						}
					})
				})
			},
		}
	}
</script>

<style lang="less" scoped>
	.box {
		width: 100%;
		height:100vh;
		display: flex;
		flex-direction: column;
		.btnBox {
			padding:0 50rpx;
			display: flex;
			justify-content: space-between;
			flex-wrap: wrap;
			margin-top: -40rpx;	
		}
		.btnItem{
			width: 40%;
			text-align: center;
			line-height: 100rpx;
			border-radius: 10rpx;
			color: aliceblue;
			font-size: 35rpx;
			margin-bottom: 20rpx;
		}
		.pageList {
			overflow: hidden;
			flex: 1;
		}
		.wx-login-box {
			width: 100%;
			position: fixed;
			top: 0;
			left: 0;
			height: 100%;
			background-color: rgba(0, 0, 0, 0.6);
		 z-index: 1000;
		
			.conten2 {
				width: 78%;
				// height: 400upx;
				background-color: #fff;
				z-index: 1;
				position: absolute;
				top: 50%;
				left: 50%;
				transform: translate(-50%, -50%);
				border-radius: 14upx;
				overflow: hidden;
		
				.titl {
					width: 100%;
					height: 110rpx;
					font-size: 35rpx;
					padding: 0 5%;
					color: black;
					text-align: center;
					line-height: 110rpx;
				}
		
				.text {
					width: 100%;
					font-size: 32rpx;
					color: black;
					padding: 0 5%;
				}
		
				.btn-box {
					width: 100%;
					height: 90rpx;
					display: flex;
					border-top: 2rpx solid #d5d5d6;
		
					.cancel {
						width: 50%;
						height: 100%;
						font-size: 40rpx;
						color: #999;
						text-align: center;
						line-height: 89rpx;
						border-right: 2rpx solid #d5d5d6;
		 		}
		
					.confirm {
						width: 50%;
						height: 100%;
						font-size: 40rpx;
						color: var(--primary-color);
						text-align: center;
						line-height: 99rpx;
					}
				}
			}
		}
    }
</style>
