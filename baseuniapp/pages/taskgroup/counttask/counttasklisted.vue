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
				盘点库位：<text>A-61</text>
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
			<taskmodule :scanProcess="countFir"></taskmodule>
		</view>
		<view class="confirm-btn" @click="goBlindDisk()">
			确定
		</view>
		<view class="footer-text">
			本次盘点任务还剩<text>100</text>条
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
			   countFir:[
				   {
					   status:"2",
					   title:'请到指定区域进行盘点',
				   }
			   ]
			}
		},
		methods: {
				goBlindDisk(){
					uni.navigateTo({
						url:'/pages/taskgroup/counttask/counttaskblinddisk'
					})
				}
		}
	}
</script>

<style lang="less" scoped>
</style>
