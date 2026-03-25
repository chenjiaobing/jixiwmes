<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				检验单号：<text>123456</text>
			</view>
			<view class="info-detail">
				检验区：<text>待检区01</text>
			</view>
			<view class="info-detail">
				批次：<text>12345678</text>
			</view>
			<view class="info-detail">
				物料：<text> 圆柱销</text>
			</view>
			<view class="info-detail">
				数量<text>10</text>
			</view>
		</view>
		<view class="border-goods-type">
			<goodstype v-for="(item,index) in itemArray" :key="index" v-bind="item"></goodstype>
		</view>
		<view class="info-detail">
			不合格总数<text>6</text>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="checkOneProcess"></taskmodule>
		</view>
		<view class="confirm-btn" >
			确定
		</view>
		<view class="confirm-btn" @click="goSpotCheck()">
			去抽检页面
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
			itemArray: [{
					name: "外观",
					num: '1',
					unit: '',
					state:'2',
					right:'已检'
				},
				{
					name: "重量",
					num: "5",
					unit: '',
					state:'2',
					right:'已检'
				},
				{
					name: "检验项目3",
					num: "",
					unit: '',
					state:'1',
					right:'',
				},
				{
					name: "检验项目4",
					num: "",
					unit: '',
					state:'1',
					right:'',
				},
				{
					name: "检验项目5",
					num: "",
					unit: '',
					state:'1',
					right:'',
				},
				{
					name: "检验项目6",
					num: "",
					unit: '',
					state:'1',
					right:'',
				},
			],
			checkOneProcess:[
				{
					status: 1,
					title: '请前往指定的待检区检验，若有不合格，RFID感应托盘',
				},
				{
					status: 2,
					title: '选择不合格项目',
				},
				{
					status: 3,
					title: '输入不合格数量，选不合格原因并拍照',
				}
			],
			}
		},
		methods: {
			goSpotCheck(){
				uni.navigateTo({
					url:'/pages/taskgroup/checktask/spotcheck'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
