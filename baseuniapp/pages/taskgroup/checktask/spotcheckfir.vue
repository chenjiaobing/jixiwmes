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
			<view class="text-input-box">
				<view>
					抽检总数
				</view>
				<input type="text" placeholder="请输入抽检数量" placeholder-class="phc" value="" />
			</view>
		</view>
		<view class="border-goods-type">
			<goodstype v-for="(item,index) in checkItem" :key="index" v-bind="item"></goodstype>
		</view>
         <view class="info-detail">
         	不合格总数<text>0</text>
         </view>
		 <view class="border-process">
		 	 <taskmodule :scanProcess="spotFirProcess"></taskmodule>
		 </view>
		 <view class="confirm-btn" @click="gospotsec">
		 	确定
		 </view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				checkItem: [{
						name: "外观",
						num: '1',
						unit: '',
					},
					{
						name: "重量",
						num: '2',
						unit: '',
					},
					{
						name: "检验项目3",
						num: '',
						unit: '',
					},
					{
						name: "检验项目4",
						num: '',
						unit: '',
						
					},
					{
						name: "检验项目5",
						num: '',
						unit: '',
					},
					{
						name: "检验项目6",
						num: '',
						unit: '',
					},
				],
                spotFirProcess:
				[
				{
					status: 1,
					title: '请前往指定的待检区检验，若有不合格，RFID感应托盘',
				},
				{
					status: 2,
					title: ' 选择不合格项目',
				},
				{
					status: 3,
					title: '输入不合格数量，选不合格原因并拍照',
				}
			],
			}
		},
		methods: {
				gospotsec(){
					uni.navigateTo({
						url:'/pages/taskgroup/checktask/spotchecksec'
					})
				}
		}
	}
</script>

<style lang="less" scoped>
</style>
