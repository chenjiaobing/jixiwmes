<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				收货单号：<text>{{qwThir}}</text>
			</view>
			<view class="info-detail">
				收货口：<text>{{qwThir}}</text>
			</view>
		</view>
		<view class="border-goods-type">
			<goodstype :numFour="numFour"></goodstype>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="scanProcess"></taskmodule>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref } from 'vue';
	export default defineComponent({
		setup() {
			const qwThir = ref('');
			const numFour = ref([{
					name: "物料1",
					num: '0',
					unit: '',
				},
				{
					name: "物料2",
					num: "0",
					unit: ''
				},
				{
					name: "物料3",
					num: "0",
					unit: ''
				},
				{
					name: "物料4",
					num: "0",
					unit: ''
				},
				{
					name: "物料5",
					num: "0",
					unit: ''
				},
				{
					name: "物料6",
					num: "0",
					unit: ''
				},
			]);
			const scanProcess = ref([
				{
					status: 1,
					title: 'RFID扫描托盘码',
					desc: '(带码的点完数量要贴标签)'
				},
				{
					status: 2,
					title: 'RFID扫描托盘码',
					desc: '(带码的点完数量要贴标签)'
				},
				{
					status: 3,
					title: 'RFID扫描托盘码',
					desc: ''
				},
				{
					status: 3,
					title: '通知下个作业相关人员',
					desc: ''
				}
			]);

			return {
				qwThir,
				numFour,
				scanProcess
			};
		}
	});
</script>

<style lang="less" scoped>


</style>