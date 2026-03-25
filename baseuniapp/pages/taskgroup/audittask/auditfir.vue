<template>
	<view  class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				任务单号：<text>{{item.taskNo}}</text>
			</view>
			<view class="info-detail">
				稽核区域：<text>{{item.sourceStorage}}</text>
			</view>
		</view>
		<view class="audit-content">
			稽核内容：{{item.recheckName}}
		</view>
		<view class="two-btns">
			<button type="default" class="err" @tap="goErrorPage()">错误</button>
			<button type="default" class="rig" @click="goConfirm()" :disabled="butZq">确定</button>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="auditFlow"></taskmodule>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref, reactive, onLoad } from 'vue';
	import { UPLOADPATH, ACCESS_TOKEN } from "@/common/util/constants";
	export default defineComponent({
		setup() {
			const item = reactive({});
			const butZq = ref(false);
			const auditFlow = ref([
				{
					status: 2,
					title: '核对稽核内容',
				},
				{
					status: 3,
					title: '选择错误/正确',
				},
				{
					status: 3,
					title: '选择正确直接提交并上传图片，选择错误时请输入稽核数量，稽核描述及稽核编码，点击提交后上传图片完成任务',
				},
			]);

			const goErrorPage = () => {
				uni.navigateTo({
					url: '/pages/taskgroup/audittask/auditsec?item=' + JSON.stringify(item)
				});
			};

			const goConfirm = () => {
				butZq.value = true;
				let baseUrl = uni.getStorageSync('baseIp');
				uni.chooseImage({
					count: 5,
					sizeType: ['original', 'compressed'],
					sourceType: ['camera', 'album'],
					success: (res) => {
						uni.showLoading({
							title: "上传中...",
							mask: true
						});
						uni.uploadFile({
							url: baseUrl + '/sys/common/upload',
							filePath: res.tempFilePaths[0],
							formData: {
								linkNo: item.linkNo,
								linkType: item.linkType,
								linkLineItemNo: item.linkLineItemNo,
								biz: UPLOADPATH
							},
							name: 'file',
							success: (uploadFileRes) => {
								uni.hideLoading();
								let temp = JSON.parse(uploadFileRes.data);
								if (temp.success) {
									uni.showToast({
										title: '上传成功~',
										icon: 'none'
									});
									uni.$http.put('/ot/otRecheckTask/edit', {
										attr1: temp.message,
										id: item.id,
										status: '已完成'
									}).then(res => {
										if (res.data.success) {
											setTimeout(function() {
												butZq.value = false;
												let pages = getCurrentPages();
												let prevPage = pages[pages.length - 2];
												prevPage.$vm.onRefresh();
												uni.navigateBack(1);
											}, 1500);
										} else {
											butZq.value = false;
											uni.showToast({
												title: res.data.message,
												icon: 'none'
											});
										}
									});
								} else {
									butZq.value = false;
									uni.showToast({
										title: '上传失败~',
										icon: 'none'
									});
								}
							}
						});
					}
				});
			};

			onLoad((option) => {
				Object.assign(item, JSON.parse(option.item));
			});

			return {
				item,
				butZq,
				auditFlow,
				goErrorPage,
				goConfirm
			};
		}
	});
</script>

<style lang="less" scoped>
	.audit-content{
		width: 695rpx;
		height: 274rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
		padding:30rpx 20rpx;
	}
 .two-btns{
	 display: flex;
	 margin-top: 30rpx;
 }
 .err,
 .rig{
	 width: 310rpx;
	 height: 88rpx;
	 border-radius: 20rpx;
	 color: #FFFFFF;
 }
 .err{
	  background-color: rgba(255, 37, 37, 100);
 }
 .rig{
	 background-color: rgba(40, 138, 247, 100);
 }
	
	// 为每个字段添加操作提示样式
	.info-detail {
		position: relative;
		margin: 10rpx 0;
		padding-right: 30rpx;
		
		&::after {
			content: "i";
			position: absolute;
			right: 0;
			top: 50%;
			transform: translateY(-50%);
			width: 24rpx;
			height: 24rpx;
			background-color: #409EFF;
			color: white;
			border-radius: 50%;
			font-size: 16rpx;
			text-align: center;
			line-height: 24rpx;
			cursor: help;
		}
	}
</style>