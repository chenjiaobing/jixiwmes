<template>
	<view  class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				分装单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储位：<text>集配区1</text>
			</view>
		</view>
         <view class="border-goods-type" @click="goNext()">
         	<goodstype v-for="(item,index) in subNumFour" :key="index" v-bind="item"></goodstype>
         </view>
		<view class="border-process">
			<taskmodule :scanProcess="subOffSec"></taskmodule>	
		</view>
		<view class="confirm-btn"  @click="goFourStep()">
			完成复核
		</view>
		<view class="confirm-btn" @click="deliveLine()">
			配送到线边
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				subNumFour: [{
						name: "物料1",
						num: '20',
						unit: '个',
					},
					{
						name: "物料2",
						num: "10",
						unit: '箱'
					},
					{
						name: "物料3",
						num: "20",
						unit: '箱'
					},
					{
						name: "物料4",
						num: "10",
						unit: '箱'
					},
					{
						name: "物料5",
						num: "20",
						unit: '箱'
					},
					{
						name: "物料6",
						num: "10",
						unit: '箱'
					},
				],
				subOffSec:[
					{
						status:"1",
						title:"RFID感应储位是否正确",
					},
					{
						status:"2",
						title:"复核数量",
					},
					{
						status:"3",
						title:"配送到指定的区域",
					},
					{
						status:"3",
						title:"RFID感应配送线边是否正确",
					},
					
				]
			}
		},
		methods: {
			goNext(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpackofflinethir'
				})
			},
			goFourStep(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpackofflinefour'
				})
			},
			deliveLine(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpackdeliveryfir'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
</style>
