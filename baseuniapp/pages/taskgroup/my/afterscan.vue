<template>
	<view class="task-wrapper">
		<view class="top-input">
			<view class="info-detail">
				<input type="text" class="in-pd" v-model="condition" placeholder="根据商品件号/商品名称查询库存"
					placeholder-class="phcl"  focus="true"/>
			</view>
			<view class="info-detail">
				<input type="text" class="in-pd" placeholder="请扫描库位编码查询" 
				     placeholder-class="phcl" @focus="registerBroa"
					@blur="destroyBroa" v-model="locationCode" />
			</view>
		</view>
		<scan></scan>
		<view class="stack-container" v-for="(item,index) in stackCheck" :key="index">
			<view class="info-detail">
				物料名称：<text>{{item.data01Show}}</text>
			</view>
			<view class="info-detail">
				物料件号：<text>{{item.data07Show}}</text>
			</view>
			<view class="info-detail">
				批次:<text>{{item.data02Show}}</text>
			</view>
			<view class="info-detail">
				供应商名称：<text>{{item.data03Show}}</text>
			</view>
			<view class="info-detail">
				托盘码：<text>{{item.data04Show}}</text>
			</view>
			<view class="info-detail">
				库位码：<text>{{item.data05Show}}</text>
			</view>
			<view class="info-detail">
				单位：<text>{{item.data06Show}}</text>
			</view>
			<view class="info-detail">
				库存类型：<text>{{item.data09Show}}</text>
			</view>
			<view class="info-detail">
				库存：<text class="color-blue">{{item.data08Show}}</text>
			</view>
			<view @click="checkHis(item,index)" class="check-his">
				查看更多历史记录
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import {
		debounce
	} from '@/common/util/tools.js';
	import scan from '@/components/scan.vue';
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import { defineComponent, ref, onLoad, onShow, onHide, onPullDownRefresh, onReachBottom, watch } from 'vue';
	export default defineComponent({
		components: {
			scan
		},
		setup() {
			// 响应式数据
			const condition = ref('');
			const locationCode = ref('');
			const stackCheck = ref([]);
			const checkList = ref([]);
			const rfidList = ref([]);
			const loca = ref(0);
			const pageNo = ref(1);
			const total = ref(0);

			// 方法定义
			const registerBroa = () => {
				console.log("获取焦点");
				loca.value = 1;
			};

			const destroyBroa = () => {
				console.log("失去焦点");
			};

			const getScanId = (id, newRssi) => {
				if (id) {
					console.log(id, '监听事件');
					locationCode.value = id;
				}
			};

			const refresh = () => {
				stackCheck.value = [];
				pageNo.value = 1;
				total.value = 0;
			};

			const pickRfid = (id) => {
				let preAll = uni.$store.getters.rfidPre;
				let flag = true;
				outer: for (let name in preAll) {
					let arr = name.split(',');
					for (let i = 0; i < arr.length; i++) {
						let item = arr[i];
						let pre = id.substring(0, item.length);
						if (item.indexOf(pre) != -1) {
							flag = false;
							console.log(pre, 'pre');
							if (preAll[name] == 'TP') {
								locationCode.value = id;
								console.log(item, '托盘码');
								break outer;
							} else if (preAll[name] == 'SJ') {
								break outer;
							} else if (preAll[name] == 'KW') {
								locationCode.value = id;
								break outer;
							}
						} else {
							console.log(name, item, '前缀');
						}
					}
				}
				if (flag) {
					condition.value = id;
					console.log(id, '商品码');
				}
			};

			const checkChange1 = () => {
				uni.showLoading({
					title: '加载中....'
				});
				uni.$http.get('/base/report/query', {
					params: {
						reportType: 'KCCX',
						query01: locationCode.value,
						query02: condition.value,
						pageNo: pageNo.value
					}
				}).then(res => {
					if (res.data.success) {
						uni.stopPullDownRefresh();
						console.log(res.data.result, '我是收到的数据');
						uni.hideLoading();
						stackCheck.value = stackCheck.value.concat(res.data.result);
					}
				});
			};

			const checkChange = debounce(() => {
				refresh();
				checkChange1();
			}, 1000);

			const checkHis = (item, index) => {
				checkList.value = item.detail01;
				uni.navigateTo({
					url: '/pages/taskgroup/my/sevenrecords?checkList=' + JSON.stringify(checkList.value)
				});
			};

			// 生命周期钩子
			onLoad(() => {
				checkChange1();
			});

			onShow(() => {
				uni.$off('scan');
				uni.$on('scan', function(data) {
					getScanId(data.code);
				});
			});

			onHide(() => {
				uni.$off('scan'); // 页面隐藏时销毁
			});

			onPullDownRefresh(() => {
				console.log('我是下拉刷新');
				refresh();
				setTimeout(function() {
					uni.stopPullDownRefresh();
				}, 2000);
				checkChange1();
			});

			onReachBottom(() => {
				console.log('我是触底刷新');
				pageNo.value++;
				checkChange1();
			});

			// 监听
			watch(condition, (val) => {
				checkChange(val);
			});

			watch(locationCode, (val) => {
				checkChange(val);
			});

			return {
				condition,
				locationCode,
				stackCheck,
				checkList,
				rfidList,
				loca,
				pageNo,
				total,
				registerBroa,
				destroyBroa,
				getScanId,
				refresh,
				pickRfid,
				checkChange1,
				checkChange,
				checkHis
			};
		}
	})
</script>

<style lang="less" scoped>
	.top-input {
		input {
			width: 695rpx;
			height: 76rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			padding: 10rpx 0;
			margin-top: 20rpx;
			border-radius: 12rpx;
		}
	}

	.in-pd {
		text-indent: 20rpx;
	}

	.phcl {
		padding-left: 30rpx;
		font-size: 28rpx;
	}

	.stack-container {
		margin-top: 30rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		padding: 0 10rpx;
		border-radius: 12rpx;
	}

	.color-blue {
		color: #007AFF
	}

	.check-his {
		width: 650rpx;
		height: 80rpx;
		margin-top: 30rpx;
		margin-bottom: 20rpx;
		margin-left: 10rpx;
		color: rgba(255, 255, 255, 100);
		background-color: rgba(40, 138, 247, 100);
		border-radius: 20rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		font-size: 36rpx;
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
