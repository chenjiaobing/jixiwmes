<template>
	<view class="record-box">
		<view class="record-top">
			<view class="record-info">
				<view class="record-left" @tap="getDayInfo()" :class="status == 0 ? 'chosecolor' : 'nochosecolor'">
					日绩效
				</view>
				<view class="record-line" v-if="status == 0"></view>
			</view>
			<view class="record-info">
				<view class="record-left" @tap="getWeekInfo()" :class="status == 1 ? 'chosecolor' : 'nochosecolor'">
					周绩效
				</view>
				<view class="record-line" v-if="status == 1"></view>
			</view>
			<view class="record-info">
				<view class="record-left" @tap="getMonthInfo()" :class="status == 2 ? 'chosecolor' : 'nochosecolor'">
					月绩效
				</view>
				<view class="record-line" v-if="status == 2"></view>
			</view>
		</view>
		<view class="daily-box"  v-if="status == 0">
			<view class="specific-date">
				{{dailyItem.data01Show}}
			</view>
			<view class="info-box">
				<view class="daily-info">
					<view class="complete-detail">
						预计任务
					</view>
					<view class="pre-num">
						{{dailyItem.data03Show}}
					</view>
				</view>
				<view class="daily-info">
					<view class="complete-detail">
						已完成
					</view>
					<view class="already-num">
						{{dailyItem.data04Show}}
					</view>
				</view>
				<view class="colum-line">
				</view>
				<view class="daily-info">
					<view class="complete-detail">
						比前一天
					</view>
					<view class="compare-num-box">
						<view class="specific-num">
							{{dailyItem.data05Show}}
						</view>
						<view class="image-box">
							<image src="../../../static/red-arrow.png" mode="" v-if="dailyItem.data05Show < 0"></image>
							<image src="../../../static/greenarrow.png" mode="" v-if="dailyItem.data05Show > 0"></image>
						</view>
					</view>
				</view>
			</view>
		</view>
		<!-- 周绩效 -->
		<view class="daily-box" v-if="status == 1" >
			<view class="specific-date">
				{{weekItem.data01Show}}--{{weekItem.data02Show}}
			</view>
			<view class="info-box">
				<view class="daily-info">
					<view class="complete-detail">
						预计任务
					</view>
					<view class="pre-num">
						{{weekItem.data03Show}}
					</view>
				</view>
				<view class="daily-info">
					<view class="complete-detail">
						已完成
					</view>
					<view class="already-num">
						{{weekItem.data04Show}}
					</view>
				</view>
				<view class="colum-line">
				</view>
				<view class="daily-info">
					<view class="complete-detail">
						比前一周
					</view>
					<view class="compare-num-box">
						<view class="specific-num">
							{{weekItem.data05Show}}
						</view>
						<view class="image-box">
							<image src="../../../static/red-arrow.png" mode="" v-if="weekItem.data05Show < 0"></image>
							<image src="../../../static/greenarrow.png" mode="" v-if="weekItem.data05Show > 0"></image>
						</view>
					</view>
				</view>
			</view>
		</view>
		<!-- 月绩效 -->
		<view class="daily-box"  v-if="status == 2">
			<view class="specific-date">
				{{monthItem.data01Show}}--{{monthItem.data02Show}}
			</view>
			<view class="info-box">
				<view class="daily-info">
					<view class="complete-detail">
						预计任务
					</view>
					<view class="pre-num">
						{{monthItem.data03Show}}
					</view>
				</view>
				<view class="daily-info">
					<view class="complete-detail">
						已完成
					</view>
					<view class="already-num">
						{{monthItem.data04Show}}
					</view>
				</view>
				<view class="colum-line">

				</view>
				<view class="daily-info">
					<view class="complete-detail">
						比上个月
					</view>
					<view class="compare-num-box">
						<view class="add-num">
							{{monthItem.data05Show}}
						</view>
						<view class="image-box">
							<image src="../../../static/red-arrow.png" mode="" v-if="monthItem.data05Show < 0"></image>
							<image src="../../../static/greenarrow.png" mode="" v-if="monthItem.data05Show > 0"></image>
						</view>
					</view>
				</view>
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { defineComponent, ref, onLoad } from 'vue';
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	export default defineComponent({
		setup() {
			const status = ref(0);
			const dailyItem = ref({});
			const weekItem = ref({});
			const monthItem = ref({});

			const getDailyPerformance = () => {
				console.log('我是日绩效');
				uni.$http.get('/base/report/query', {
					params: {
						reportType: 'WDRJX',
					}
				}).then(res => {
					if (res.data.success) {
						console.log(res, '数据');
						let arr = res.data.result;
						dailyItem.value = arr[0];
						console.log(dailyItem.value);
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			const getDayInfo = () => {
				status.value = 0;
				getDailyPerformance();
			};

			const getWeekInfo = () => {
				console.log('我是周绩效');
				status.value = 1;
				uni.$http.get('/base/report/query', {
					params: {
						reportType: 'WDZJX',
					}
				}).then(res => {
					if (res.data.success) {
						let arr = res.data.result;
						weekItem.value = arr[0];
						console.log(weekItem.value);
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			const getMonthInfo = () => {
				console.log('我是月绩效');
				status.value = 2;
				uni.$http.get('/base/report/query', {
					params: {
						reportType: 'WDYJX',
					}
				}).then(res => {
					if (res.data.success) {
						console.log(res, '数据');
						let arr = res.data.result;
						monthItem.value = arr[0];
						console.log(monthItem.value);
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			onLoad(() => {
				getDailyPerformance();
				status.value = 0;
			});

			return {
				status,
				dailyItem,
				weekItem,
				monthItem,
				getDayInfo,
				getWeekInfo,
				getMonthInfo
			};
		}
	});
</script>

<style lang="less" scoped>
	page {
		background-color: #F0F0F0;
	}
	.record-top {
		display: flex;
		justify-content: space-around;
		font-size: 40rpx;
		background-color: #F5F5F5;
	}
	.chosecolor{
		color: rgba(40, 138, 247, 100);
	}
	.nochosecolor{
		color: rgba(16, 16, 16, 100);
	}
	.record-line {
		width: 58rpx;
		height: 12rpx;
		border-radius: 20rpx;
		background-color: rgba(40, 138, 247, 100);
		margin-left: 30rpx;
		margin-top: 10rpx;
	}

	.daily-box {
		background-color: #FFFFFF;
		overflow: hidden;
		margin-top: 30rpx;

	}

	.specific-date {
		background-color: rgba(244, 243, 245, 100);
		width: 370rpx;
		height: 62rpx;
		border-radius: 4rpx;
		margin: 28rpx;
		line-height: 62rpx;
		text-align: center;
		font-size: 28rpx;
	}
  
  .info-box{
		display: flex;
		padding: 0 40rpx 0 30rpx;
		justify-content: space-between;
	}
  .complete-detail{
		font-size: 28rpx;
	}

  .pre-num,
  .already-num{
		font-size: 40rpx;
		margin-top: 20rpx;
		width: 100rpx;
		text-align: center;
	}
  .already-num{
		color: rgba(253, 123, 0, 100);
	}
  .compare-num-box{
		width: 140rpx;
		position: relative;
	}
  .specific-num{
  	  color: rgba(255, 0, 0, 100);
		position: absolute;
		top: 15rpx;
		font-size: 40rpx;
		width: 130rpx;
		text-align: center;
	}
  .add-num{
  	color: rgba(41, 208, 0, 100);
	font-size: 40rpx;
	top: 15rpx;
	position: absolute;
	width: 130rpx;
	text-align: center;
  }
  .image-box {
  	width: 50rpx;
  	height: 60rpx;
	position: absolute;
	top: 10rpx;
	left: 120rpx;
		image {
  		width: 100%;
  		height: 100%;
  	}
  }

	.colum-line{
		height: 152rpx;
		width: 6rpx;
		background-color: #F1F1F1;
		margin: 10rpx;
	}
</style>