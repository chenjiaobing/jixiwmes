<template>
	<view class="task-wrapper">
		<view class="task-top-info">
				<view class="info-detail">
					物料名称：<text>物料1</text>
				</view>
				<view class="info-detail">
					批次:<text>12345678</text>
				</view>
				<view class="info-detail">
					供应商名称：<text>供应商1</text>
				</view>
				<view class="info-detail">
					托盘码：<text>TP-006</text>
				</view>
				<view class="info-detail">
					库位：<text>A01-01-01</text>
				</view>
				<view class="info-detail">
					单位：<text>件</text>
				</view>
				<view class="info-detail">
					包装类型：<text>类型1</text>
				</view>
				<view class="info-detail">
					库存：<text class="color-blue">166</text>
				</view>
			</view>
			<view class="task-min-location">
				扫描目标托盘
			</view>
			<view class="confirm-btn" @tap="goLocation()">
				确定
			</view>
			<view class="border-process">
				<taskmodule :scanProcess="scanPalletSca"></taskmodule>
			</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				scanPalletSca: [{
						status: 1,
						title: ' 请扫描托盘/库位',
					},
					{
						status: 1,
						title: '输入移库数量，选择移库原因，拍照',
					},
					{
						status: 2,
						title: '扫描目标托盘',
					},
					{
						status: 3,
						title: '扫描目标库位',
					}
				],
			}
		},
		methods: {
			goLocation(){
				uni.navigateTo({
					url:'/pages/taskgroup/autotransfertask/scanlocationsca'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
 .color-blue{
 	color: #007AFF
 }
</style>
