<template>
	<view class="videoPlay"  :style="$store.state.skin">
		<titleBar :title="$t('操作视频')" :showRight="false" ></titleBar>
		<view v-html="videoHtm(item)"></view>
	</view>
</template>

<script>
	import api from '@/api/api.js'
	export default {
		name: "videoPlay",
		data() {
			return{
				Url:''
			}
		},
		computed: {
			itemImg() {
				let url = (a) => {
					return api.getFileAccessHttpUrl(a)
				}
				return url
			},
		},
		onLoad(e) {
			let item = JSON.parse(e.item)
			this.Url = this.itemImg(item.wfUrl)
		},
		methods:{
			videoHtm(){
				return `<video controls="controls" autoplay controlslist="nodownload" width="100%" height="calc((100Vw - 80upx) / 3)"><source src="${this.Url}" type="video/mp4"></video>`
			}
		}
	}
</script>

<style  scoped lang="less">
	.videoPlay{
			width: 100%;
			height: 100vh;
			// padding-top: var(--status-bar-height);
	}
</style>