<template>
	<view :style="$store.state.skin">
		<title-bar title="WMS" :showRight="false" :backIcon="false"></title-bar>
		<view class="content" v-for="(item,index) in swiperList" :key="index" @click="goPage(item)">
			<view class="left">
				<view class="bgc">
					<image :src="itemImg(item.picture)" mode=""></image>
				</view>
			</view>
			<view class="right">
				<view class="title">{{item.appmodelName}}</view>
				<view class="leave" v-if="item.num">{{$t('剩余')}}{{item.num}}{{$t('个任务未处理')}}</view>
				<view class="leave" v-else>{{$t('暂未有任务')}}</view>
				<view class="line"></view>
			</view>
		</view>
		
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref, computed, onLoad, onShow, onMounted, getCurrentInstance } from 'vue'
	import api from '@/api/api.js'
	export default defineComponent({ 
		name: 'newProHome',
		setup() {
			const instance = getCurrentInstance()
			const appContext = instance.appContext
			const globalProperties = appContext.config.globalProperties
			
			// 响应式数据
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