<template>
	<view  class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				稽核单号：<text>123456</text>
			</view>
			<view class="info-detail">
				源储位：<text>良品库01</text>
			</view>
		</view>
		<view class="audit-content">
			稽核内容：判断帐实不符是否正确
		</view>
		<view class="two-btns">
			<button type="default" class="err">错误</button>
			<button type="default" class="rig" @click="falutSubmit()">确定</button>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="audiOvertime"></taskmodule>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref, onLoad } from 'vue';
	import taskmodule from '../../../components/taskmodule/taskmodule.vue';
	import tip from '@/common/util/tip.js';
	export default defineComponent({
		components: {
			taskmodule
		},
		setup() {
			const audiOvertime = ref([
				{
					status: "2",
					title: "请到指定库位区域稽核"
				}
			]);

			const getAditList = () => {
				uni.$http.get('/ot/otRecheckTask/list', {
					params: {
						status: '未完成'
					}
				}).then(res => {
					if (res.data.success) {
						console.log(res.data.result.records, '数据')
						// this.macRepairList = []
						// let arr = res.data.result.records
						// for (let i = 0; i < arr.length; i++) {
						// 	let item = {
						// 		taskNo:arr[i].taskNo,
						// 		macName: arr[i].macName,
						// 		macNo:arr[i].macNo,
						// 		macNgNo:arr[i].macNgNo,
						// 		macNgDesc:arr[i].macNgDesc,
						// 		taskType:arr[i].taskType,
						// 		itemTaskNo:arr[i].itemTaskNo,
						// 		itemTaskType:arr[i].itemTaskType
						// 	}
						// 	this.macRepairList.push(item)
						// }
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			};

			const falutSubmit = () => {
				uni.navigateTo({
					url: '/pages/taskgroup/audittask/auditremark'
				})
			};

			onLoad(() => {
				getAditList();
			});

			return {
				audiOvertime,
				falutSubmit
			};
		}
	})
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
 }
 .err{
	  background-color: rgba(255, 37, 37, 100);
 }
 .rig{
	 background-color: rgba(40, 138, 247, 100);
 }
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
