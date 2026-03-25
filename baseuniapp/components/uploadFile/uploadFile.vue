<template>
	<view class="box2">
		<view class="fileTitle2">
			{{$t('上传文件')}}
		</view>
		<htz-image-upload
			:max="6" 
			mediaType='all'
			v-model="ceshiData" 
			@uploadSuccess="ceshiUploadSuccess" 
			:action="baseUrl">
		</htz-image-upload>
	</view>
</template>

<script>
	import htzImageUpload from '@/components/htz-image-upload/htz-image-upload.vue'
	import api from '@/api/api.js'
	export default {
		data() {
			return {
				baseUrl:uni.getStorageSync('baseIp') + '/sys/common/upload',
				ceshiData:this.FileUrl,
			};
		},
		components: {
			htzImageUpload,
		},
		props:{
			FileUrl:{
				default:()=>{return []}
			}
		},
		watch:{
		// 	ceshiData: {
		// 　　　　handler(newValue, oldValue) {
		// 　　　　　　this.$emit('change',newValue)
		// 　　　　},
		// 　　　　deep: true
		// 　　},
		// 	FileUrl: {
		// 　　　　handler(newValue, oldValue) {
		// 			this.ceshiData = JSON.parse( JSON.stringify(newValue) )
		// 　　　　},
		// 　　　　deep: true
		// 　　}
		},
		computed:{
			itemImg(){
				let url = (a) => {
					return api.getFileAccessHttpUrl(a)
				}
				return url
			},
		},
		mounted() {
			// console.log(123123,'mounted',this.FileUrl)
		},
		
		onShow(){
			console.log(123123);
		},
		onLoad(option) {
			this.params=option.id;
			this.optionName=option.name;
		},
		methods:{
			ceshiUploadSuccess(res) { //上传成功
				var _res = JSON.parse(res.data)
				if(_res.success){
					console.log(this)
					 this.ceshiData = [...this.ceshiData,this.itemImg(_res.message)]
					 this.$emit('change',this.ceshiData)
				}
			},
		}
	}
</script>

<style lang="less" scoped>
	.box2{
		font-size: 28rpx;
		.fileTitle2{
			text-align:justify;
			text-justify:distribute-all-lines;
			text-align-last:justify;
			width:170rpx;
		}
	}
</style>

