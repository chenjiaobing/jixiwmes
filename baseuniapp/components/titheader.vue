<template>
	<uni-nav-bar :backgroundColor="titContent.background?titContent.background:'#ffffff'" :color="titContent.TextColor?titContent.TextColor:'#54ADBC'" style="z-index: 100;box-shadow: 0 0 3px rgba(0,0,0,.1);width: 100%;;background-color: #FFFFFF;">
	    <view slot="left"  @click="back" style="width: 150rpx;">
			<Icon v-if="titContent.isShow" type="icon-fanhui" :styles="{size: '20px',color: titContent.IconColor?titContent.IconColor:'#FA8A62'}" />
		</view>
		<view style="flex: 1;text-align: center;font-size:32rpx;">{{titContent.title}}</view>
	    <view slot="right" style="width:150rpx;height: 100%;">
			<slot name='elseR'></slot>
		</view>
	</uni-nav-bar>
</template>

<script>
	import uniNavBar from '@/components/uni-nav-bar/uni-nav-bar.vue'
	// import Icon from '@/components/Icon.vue'
	export default {
		data() {
			return {
				
			}
		},
		components: {uniNavBar},
		props:{
			titContent:{
				type:Object,
			},
		},
		onLoad() {
			console.log(this.titContent)
			// 刘海屏
			// plus.navigator.hasNotchInScreen()
		},
		methods: {
			back(){
				uni.navigateBack({
				    delta: 1
				});
			}
		}
	}

</script>
