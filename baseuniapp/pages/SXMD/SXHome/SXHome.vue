<template>
	<view :style="$store.state.skin">
		<titleBar :title="'WMS' + '-' + warehouseCode_dictText" :showRight="false" :backIcon="false"></titleBar>
		<view class="content" v-for="(item,index) in swiperList" :key="index" @click="goPage(item)">
			<view class="left">
				<view class="bgc">
					<image :src="itemImg(item.picture)" mode=""></image>
				</view>
			</view>
			<view class="right">
				<view class="title">{{item.appmodelName}}</view>
				<!-- <view class="leave" v-if="item.num">{{$t('剩余')}}{{item.num}}{{$t('个任务未处理')}}</view>
				<view class="leave" v-else>{{$t('暂未有任务')}}</view> -->
				<view class="line"></view>
			</view>
		</view>
		
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref, computed, onLoad, onShow, onMounted, getCurrentInstance } from 'vue'
	import api from '@/api/api.js'
	export default defineComponent({ 
		name: 'SXHome',
		setup() {
			const instance = getCurrentInstance()
			const appContext = instance.appContext
			const globalProperties = appContext.config.globalProperties
			
			// 响应式数据
			const warehouseCode_dictText = ref("")
			const warehouseCode = ref("")
			const swiperList = ref([])
			const swiperList2 = ref([])
			
			// 计算属性
			const itemImg = computed(() => {
				return (a) => {
					return api.getFileAccessHttpUrl(a)
				}
			})
			
			// 生命周期钩子
			onLoad(() => {
				// onLoad 逻辑
			})
			
			onShow(() => {
				warehouseCode_dictText.value = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode_dictText
				warehouseCode.value = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
				getDetails()
			})
			
			onMounted(() => {
				warehouseCode_dictText.value = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode_dictText
				warehouseCode.value = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
				getDetails()
				uInputClick2()
			})
			
			// 方法定义
			const uInputClick2 = (e) => {
				globalProperties.$http.get('/sys/dict/getDictItems/BRCQRJIEXI').then(res => {
					if (res.data.result.length > 0) {
						uni.setStorageSync('BRCQRJIEXI', JSON.stringify(res.data.result));
					}
				})
				
				let data = {
					params:{listType:'sx_chaxunwuliao_chanye',query02:'PMZ'}
				}
				globalProperties.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						let a = []
						res.data.result.records.map(item=>{
							a.push(item.query01)
						})
						uni.setStorageSync('sx_chaxunwuliao_chanye', JSON.stringify(a));
					}
				})
				
				let data2 = {
					params:{listType:'sx_chaxunwuliao_chanye',query02:'PMC'}
				}
				globalProperties.$http.get('/base/lwpdaGapi/getList',data2).then(res => {
					if(res.data.success){
						let a = []
						res.data.result.records.map(item=>{
							a.push(item.query01)
						})
						uni.setStorageSync('sx_chaxunwuliao_PMC', JSON.stringify(a));
					}
				})
				
				let data3 = {
					params:{
						listType:'sx_PMZ_wu_liao_guan_xi',
						query02:'PMC',
					}
				}
				globalProperties.$http.get('/base/lwpdaGapi/getList',data3).then(res => {
					if(res.data.success){
						let a = []
						res.data.result.records.map(item=>{
							a.push({query01:item.query01,query02:item.query02})
						})
						uni.setStorageSync('sx_PMZ_wu_liao_guan_xi', JSON.stringify(a));
					}
				})
			}
			
			const getTaskNum = () => {
				globalProperties.$http.get('/base/pdaGapi/theremainingtasks').then(res => {
					let data = res.data.result
					let newSwiperList = JSON.parse(JSON.stringify(swiperList.value))
					newSwiperList.map((item,index) => {
						for(let key in data) {
							if(item.appmodelCode == key) {
								item['num'] = data[key]
							} 
						}
					})
					swiperList.value = newSwiperList
				})
			}
			
			const goPage = (e) => {
				uni.navigateTo({
					url:e.route
				})
			}
			
			const getDetails = () => {
				let data = {
					params:{type:'SXMD'},
				}
				globalProperties.$http.get('/wmsapi/wmsapp/appfunctionList',data).then(res => {
					if (res.data.success) {
						res.data.result.sort((a,b)=>{ return a.appmodelSort-b.appmodelSort})
						swiperList.value = res.data.result
						getTaskNum()
					}
				})
			}
			
			return {
				// 响应式数据
				warehouseCode_dictText,
				warehouseCode,
				swiperList,
				swiperList2,
				
				// 计算属性
				itemImg,
				
				// 方法
				uInputClick2,
				getTaskNum,
				goPage,
				getDetails
			}
		}
	})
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