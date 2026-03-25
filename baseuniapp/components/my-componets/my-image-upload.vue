<template>
	<view class="margin-top">
		<view class="cu-bar bg-white ">
			<view class="action">
				{{label}}
			</view>
			<view class="action">
				{{imgList.length}}/{{maxImg}}
			</view>
		</view>
		<view class="cu-form-group">
			<view class="grid col-4 grid-square flex-sub">
				<view class="bg-img" v-for="(item,index) in imgList" :key="index" @tap="ViewImage" :data-url="imgList[index]">
					<image :src="imgList[index]" mode="aspectFill"></image>
					<view class="cu-tag bg-red" @tap.stop="DelImg" :data-index="index">
						<text class='cuIcon-close'></text>
					</view>
				</view>
				<view class="solids" @tap="ChooseImage" v-if="imgList.length<maxImg">
					<text class='cuIcon-cameraadd'></text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { defineComponent, ref, watch, onMounted, getCurrentInstance } from 'vue'
		export default defineComponent({
		name: 'MyImageUpoad',
		props: {
			value: {type:String,default:''},
			label:{type:String,default:'图片上传'},
			maxImg: {
				type: Number,
				default: 3
			},
		},
		emits: ['input'],
		setup(props, { emit }) {
			const instance = getCurrentInstance()
			const globalProperties = instance.appContext.config.globalProperties
			
			// 响应式数据
			const imgList = ref([])
			const pathlist = ref([])
			
			// 监听value变化
			watch(() => props.value, (newVal) => {
				if (newVal) {
					const urls = newVal.split(',')
					if (urls.length > 0 && urls[0] !== '') {
						imgList.value = urls
					}
				}
			})
			
			// 生命周期钩子
			onMounted(() => {
				if (props.value) {
					const urls = props.value.split(',')
					if (urls.length > 0 && urls[0] !== '') {
						imgList.value = urls
					}
				}
			})
			
			// 方法
			const ChooseImage = () => {
				let baseUrl = uni.getStorageSync('baseIp')
				uni.chooseImage({
					count: props.maxImg, //默认9
					sizeType: ['original', 'compressed'], //可以指定是原图还是压缩图，默认二者都有
					sourceType: ['album','camera'], //从相册选择
					success: (res) => {
						uni.showLoading({
							title: "上传中...",
							mask: true
						})
						uni.uploadFile({
							url: baseUrl + '/sys/common/upload',
							filePath: res.tempFilePaths[0],
							name: 'file',
							success: (uploadFileRes) => {
								uni.hideLoading();
								let temp = JSON.parse(uploadFileRes.data)
								if (temp.success) {
									uni.showToast({
										title: '上传成功~',
										icon: 'none'
									})
									imgList.value.push(temp.message);
									emit('input', imgList.value)
								} else {
									uni.showToast({
										title: '上传失败~',
										icon: 'none'
									})
								}
							}
						})
					}
				});
			}
			
			const ViewImage = (e) => {
				uni.previewImage({
					urls: imgList.value,
					current: e.currentTarget.dataset.url
				});
			}
			
			const DelImg = (e) => {
				uni.showModal({
					title: '提示',
					content: '确认要删除吗',
					cancelText: '取消',
					confirmText: '确认',
					success: res => {
						if (res.confirm) {
							imgList.value.splice(e.currentTarget.dataset.index, 1)
							emit('input', imgList.value)
						}
					}
				})
			}
			
			return {
				imgList,
				pathlist,
				ChooseImage,
				ViewImage,
				DelImg
			}
		}
	})
</script>

<style>

</style>
