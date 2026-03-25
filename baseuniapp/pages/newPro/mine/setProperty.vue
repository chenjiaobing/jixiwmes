<template>
	<view  class="content" :style="$store.state.skin">
		<titleBar :title="item.title" :showRight="false">
			<view v-if="item.key == 'avatar'" class="allread" slot="right" @click="allread">
				修改
			</view>
		</titleBar>
		<view class="body_t" v-if="item.key == 'avatar'">
			<image  :src="itemImg(userList[item.key])" mode=""></image>
		</view>
		<view class="body_t2" v-if="item.key == 'realname'">
			<ArrangeText type="input" title="姓名" v-model="userList[item.key]"  fontSize='14' color='#000'/>
			<view class="body_t2_but" @click="save(item.key)">
				保存
			</view>
		</view>
		<view class="body_t2" v-if="item.key == 'birthday'">
			<ArrangeText type="DatePicker" title="生日" v-model="userList[item.key]"  fontSize='14' color='#000'/>
			<view class="body_t2_but" @click="save(item.key)">
				保存
			</view>
		</view>
		<view class="body_t2" v-if="item.key == 'sex'">
			<ArrangeText type="DatePicker" title="性别" v-model="userList[item.key]"  fontSize='14' color='#000'/>
			<view class="body_t2_but" @click="save(item.key)">
				保存
			</view>
		</view>
		<view class="body_t2" v-if="item.key == 'email'">
			<ArrangeText type="input" title="邮箱" v-model="userList[item.key]"  fontSize='14' color='#000'/>
			<view class="body_t2_but" @click="save(item.key)">
				保存
			</view>
		</view>
		<view class="body_t2" v-if="item.key == 'phone'">
			<ArrangeText type="input" title="手机号" v-model="userList[item.key]"  fontSize='14' color='#000'/>
			<view class="body_t2_but" @click="save(item.key)">
				保存
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import {USER_INFO} from "@/common/util/constants"
	import api from '@/api/api.js'
	export default {
		data() {
			return {
				user:{},
				item:{},
				realname:'',
				baseUrl:uni.getStorageSync('baseIp') + '/sys/common/upload',
			}
		},
		computed:{
			itemImg(){
				let url = (a) => {
					return api.getFileAccessHttpUrl(a)
				}
				return url
			},
		},
		onLoad({item}) {
			this.item = JSON.parse(item) 
			this.userList = uni.getStorageSync(USER_INFO)
			console.log(this.userList)
		},
		methods: {
			allread(){
				// 上传头像
				uni.showActionSheet({
					itemList: ['拍摄', '从手机相册选择'],
					success: (res) => {
						if (res.tapIndex == 1) {
							this.appGallery(1);
						} else if (res.tapIndex == 0) {
							this.appCamera();
						}
					},
					fail: (res) => {
						console.log(res.errMsg);
					}
				});
			},
			appCamera() {
				var cmr = plus.camera.getCamera();
				var res = cmr.supportedImageResolutions[0];
				var fmt = cmr.supportedImageFormats[0];
				cmr.captureImage((path) => {
						this.imgUpload([path], type);
					},
					(error) => {
						console.log("Capture image failed: " + error.message)
					}, {
						resolution: res,
						format: fmt
					}
				);
			},
			appGallery(maxNum) {
				plus.gallery.pick((res) => {
					this.imgUpload(filePaths, type);
				}, function(e) {
					//console.log("取消选择图片");
				}, {
					filter: "image",
					multiple: true,
					maximum: maxNum
				});
			},
			imgUpload(tempFilePaths, type) { //type 0 为图片 1为视频
				uni.showLoading({ title: '上传中' });
				let uploadImgs = [];
				tempFilePaths.forEach((item, index) => {
					uploadImgs.push(new Promise((resolve, reject) => {
						uni.uploadFile({
							url: this.baseUrl, 
							filePath: item,
							fileType: 'image',
							success: (uploadFileRes) => {
								console.log(res)
							},
							fail: (err) => {
								reject(err);
							},
							complete: () => {
							}
						});
					}))
				})
			},
			save(e){
				uni.showLoading({title: '请稍后',mask: true});
				let obj = {id: this.userList.id}
				console.log(this.userList)
				obj[e] = this.userList[e]
				this.$http.put('/sys/user/edit',obj).then(res=>{
					uni.showToast({ title: res.data.message, icon: 'none'})
					if(res.data.success){
						uni.setStorageSync(USER_INFO,this.userList)
						uni.navigateBack({ delta: 1 })
					}
				})
			}
		}
	}
</script>

<style  lang="less" scoped>
.content {
	width: 100%;
	height: 100vh;
	background-color: rgba(247, 247, 247, 100);
	display: flex;
	flex-direction: column;
	.allread{
		font-size: 26rpx;
	}
	.body_t{
		width: 100%;
		flex: 1;
		background-color: #000;
		display: flex;
		align-items: center;
		justify-content: center;
		image{
			width: 300px;
			height: 300px;
		}
	}
	.body_t2{
		padding: 20rpx;
		width: 100%;
		flex: 1;
	}
	.body_t2_but{
		width: 80%;
		height: 60rpx;
		text-align: center;
		background: var(--primary-color);
		line-height: 60rpx;
		color: #fff;
		border-radius: 20rpx;
		margin: 200rpx auto;
	}
}
</style>