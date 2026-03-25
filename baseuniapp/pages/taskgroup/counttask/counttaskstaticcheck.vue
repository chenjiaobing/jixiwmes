<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				盘点单号：<text>123456</text>
			</view>
			<view class="info-detail">
				盘点区域：<text>集配区1</text>
			</view>
			<view class="info-detail">
				盘点库位：<text>A-62</text>
			</view>
			<view class="info-detail">
				数量：<text> 200</text>
			</view>
			<view class="text-input-box">
				<view >
					盘点数量：
				</view>
				<input type="text" value=" " />
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="countSec"></taskmodule>
		</view>
		<view class="confirm-btn">
			确定
		</view>
		<view class="confirm-btn" @click="ifNoGood()">
			若异常
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
			   countSec:[
				   {
					   status:"2",
					   title:'请到指定区域进行盘点',
				   }
			   ]
			}
		},
		methods: {
			ifNoGood(){
				uni.navigateTo({
					url:'/pages/taskgroup/counttask/countabnormal'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
