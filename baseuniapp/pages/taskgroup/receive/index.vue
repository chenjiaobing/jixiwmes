<template>
	<view class="container">
		<view :class="true ? 'card-box' : 'card-box1'">
			<!-- <image src="../../../static/indexImage/backgroundBlue.png" mode=""></image> -->
			<view class="task-center">
				{{topTitle}}未完成任务条数：{{unm}}
			</view>
			<view class="taskno-input">
				<!--  -->
				<input type="text" placeholder="如需检索,请输入或扫描任务单号查询" class="in-pd" v-model="ytaskNo"
					placeholder-class="phcl" :focus="registerBroaFocus" @focus="registerBroa" @blur="destroyBroa"
					@confirm="searchEnter" />
				<view class="tips-zy">
					<view v-if="isOk">
						请点选以下需要操作的任务类型
					</view>
				</view>
			</view>

			<scan></scan>
			<view :class="true ? 'card' : 'card1' ">
				<view class="detail-info" :class="flag == index ?'detail-info':'detail-info1'"
					v-for="(item,index) in allTaskList" :key="index" @click="goToTask(item,index)"
					v-if="listTypes.indexOf(item.query01) != -1 || listTypes.length == 0">
					<view class="title">
						{{item.query02}}
					</view>
					<view class="bottom-line" v-if="flag == index"></view>
				</view>
			</view>
		</view>
		<view class="task-info">
			<scroll-view scroll-y="true" class="scroll-y" lower-threshole="30" @scrolltolower="refreshBtottom"
				refresher-background="none" :refresher-triggered="triggered" refresher-enabled="true"
				:refresher-threshold="50" @refresherrefresh="onRefresh" @refresherrestore="onRestore">
				<JobItem @goComplete="goComplete(item)" v-for="item in taskList" v-bind="item"></JobItem>
			</scroll-view>
		</view>
		<Ywatermark></Ywatermark>
	</view>
</template>

<script>
	import { defineComponent, ref, reactive, onLoad, onShow, onMounted, onHide, onPullDownRefresh, watch, nextTick } from 'vue';
	import JobItem from './components/jobItem.vue';
	import api from '@/api/api.js';
	import tip from '@/common/util/tip.js';
	import { TASK_TYPE, TASK_TYPES } from "@/common/util/constants";
	import scan from '@/components/scan.vue';
	import { RFID_TYPE } from "@/common/util/constants";
	import { debounce } from '@/common/util/tools.js';
	export default defineComponent({
		components: {
			JobItem,
			scan
		},
		setup() {
			// 响应式数据
			const taskList = ref([]);
			const taskCountYwc = ref({});
			const taskCountWwc = ref({});
			const listType = ref('');
			const listTypes = ref([]);
			const listTypes_index = ref(0);
			const allTaskList = ref([]);
			const topTitle = ref('');
			const flag = ref(0);
			const ytaskNo = ref('');
			const pageNo = ref(1);
			const pageSize = ref(10);
			const total = ref(0);
			const triggered = ref(false);
			const registerBroaFocus = ref(false);
			const _freshing = ref(false);
			const unm = ref(''); // 记录任务未完成的数量
			const isOk = ref(true);

			// 方法定义
			const onshowIndex = () => {
				uni.$off('scan');
				uni.$on('scan', function(data) {
					getScanId(data.code);
				});
				ytaskNo.value = '';
				taskList.value = [];
				getCountTask();
				uni.$store.commit("SET_RFID_TYPE", '');
			};

			const focusChange = (type) => {
				if (type == 1) {
					nextTick(() => {
						registerBroaFocus.value = true;
					});
				}
			};

			const onRefresh = () => {
				if (_freshing.value) return;
				triggered.value = true;
				_freshing.value = true;

				refresh();
				getCountTask();
				setTimeout(() => {
					triggered.value = false;
					_freshing.value = false;
				}, 2000);
			};

			const onRestore = () => {
				triggered.value = 'restore'; // 需要重置
				console.log("onRestore");
			};

			const refreshPullDown = () => {};

			const refreshBtottom = () => {
				if (taskList.value.length < total.value) {
					console.log('我是触底刷新');
					pageNo.value++;
					getTaskList();
				}
			};

			const getListByLinkNo = debounce((val) => {
				searchEnter(val);
			}, 1000);

			const registerBroa = () => {
				console.log("获取焦点");
			};

			const refresh = () => {
				taskList.value = [];
				pageNo.value = 1;
				total.value = 0;
			};

			const destroyBroa = () => {
				console.log("失去焦点");
				registerBroaFocus.value = false;
			};

			const goComplete = (item) => {
				if (listType.value == 'naru') {
					uni.navigateTo({
						url: '/pages/taskgroup/receive/firstep?imNo=' + item.imNo + '&imSite=' + item.imSite +
							'&listType=' + listType.value
					});
				} else if (listType.value == 'peisong') {
					let task = JSON.stringify(item);
					uni.navigateTo({
						url: '/pages/taskgroup/receivetwo/deliveryfir?task=' + task + '&listType=' + listType.value
					});
				} else if (listType.value == 'shangjia') {
					let task = JSON.stringify(item);
					uni.navigateTo({
						url: '/pages/taskgroup/receivetwo/deliveryfir?task=' + task + '&listType=' + listType.value
					});
				} else if (listType.value == 'jianyan') {
					let task = JSON.stringify(item);
					uni.navigateTo({
						url: '/pages/taskgroup/checktask/fullcheck?task=' + task + '&listType=' + listType.value
					});
				} else if (listType.value == 'faliao') {
					let task = JSON.stringify(item);
					uni.navigateTo({
						url: '/pages/taskgroup/issuetask/issuetaskfir?task=' + task + '&listType=' + listType.value
					});
				} else if (listType.value == 'fanbao') {
					let task = JSON.stringify(item);
					uni.navigateTo({
						url: '/pages/taskgroup/turnpacktask/turnpackfir?task=' + task + '&listType=' + listType.value
					});
				} else if (listType.value == 'jipei') {
					let task = JSON.stringify(item);
					uni.navigateTo({
						url: '/pages/taskgroup/settask/settaskfir?task=' + task
					});
				} else if (listType.value == 'shangxian') {
					let task = JSON.stringify(item);
					uni.navigateTo({
						url: '/pages/taskgroup/onlinetask/onlinetaskfir?task=' + task
					});
				} else if (listType.value == 'spstl') {
					let task = JSON.stringify(item);
					uni.navigateTo({
						url: '/pages/taskgroup/onlinetask/onlinetasktl?task=' + task
					});
				}
			};

			const getCountTask = (val) => {
				if (listTypes.value.length == 0) {
					listTypes.value = uni.getStorageSync(TASK_TYPES);
				}
				let param = {
					params: {
						listType: ''
					},
				};
				param.params.listType = 'rwqd';

				api.getAction(param).then(res => {
					if (res.data.success) {
						allTaskList.value = [];
						allTaskList.value = res.data.result.records;

						if (!listType.value) {
							listType.value = allTaskList.value[0].query01;
							topTitle.value = allTaskList.value[0].query02;
							unm.value = allTaskList.value[0].query03;
						}
						getTaskList(listType.value, val);
						focusChange(1);
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			const searchEnter = () => {
				refresh();
				getTaskList();
			};

			const getTaskList = (type, val) => {
				uni.showLoading({
					title: '加载中....'
				});
				if (type) {
					listType.value = type;
				}
				if (listType.value) {
					uni.setStorageSync(TASK_TYPE, listType.value);
				}

				if (listTypes.value.indexOf(listType.value) == -1 && listTypes.value.length > 0) {
					uni.hideLoading();
					uni.stopPullDownRefresh();
					triggered.value = false;
					console.log('1111');
					return;
				}

				api.getAction({
					params: {
						listType: listType.value,
						query02: ytaskNo.value,
						pageSize: pageSize.value,
						pageNo: pageNo.value
					},
				}).then(res => {
					console.log(res, '963258741');
					if (pageNo.value == 1) {
						refresh();
					}
					uni.hideLoading();
					if (res.data.success) {
						total.value = res.data.result.total;
						uni.stopPullDownRefresh();
						triggered.value = false;
						if (listType.value == 'naru') {
							showListType(res.data.result.records);
						} else if (listType.value == 'peisong') {
							showListType1(res.data.result.records);
						} else if (listType.value == 'shangjia') {
							showListType2(res.data.result.records);
						} else if (listType.value == 'jianyan') {
							showListType3(res.data.result.records);
						} else if (listType.value == 'faliao') {
							showListType4(res.data.result.records);
						} else if (listType.value == 'fanbao') {
							showListType5(res.data.result.records);
						} else if (listType.value == 'jipei') {
							showListType6(res.data.result.records);
						} else if (listType.value == 'shangxian') {
							showListType7(res.data.result.records);
						} else if (listType.value == 'spstl') {
							showListType8(res.data.result.records);
						} else if (listType.value == 'yueku') {
							showListType9(res.data.result.records);
						}
					}
				});
			};

			const goToTask = (item, index) => {
				console.log(item);
				unm.value = item.query03;
				refresh();
				getTaskList(item.query01);
				topTitle.value = item.query02;
				flag.value = index;
			};

			const getScanId = (id, newRssi) => {
				if (id) {
					console.log(id, '监听事件');
					if (listType.value == 'peisong' || listType.value == 'shangjia' || listType.value == 'jipei' || listType.value == 'shangxian' || listType.value == 'jianyan') {
						ytaskNo.value = id;
					}
				}
			};

			// 收货任务
			const showListType = (taskListData) => {
				let array = taskListData;
				for (let i = 0; i < array.length; i++) {
					let info = array[i];
					let item = {
						id: info.id,
						level: info.query01,
						endTime: info.query07,
						imNo: info.query02,
						imSite: info.query05,
						process: 0,
						array: [],
					};

					let query06 = new Number(info.query06);
					let query07 = new Number(info.query07);
					// 剩余时间
					let time = query06 < 0 ? 0 : query06 >= query07 ? query07 : query06;
					let time1 = time / query07 * 100;
					item.surplusTime = time;
					time1 = Math.floor(time1);
					item.process = time1;
					let itemArray = [
						{
							title: this.$t('index.No'),
							leab: info.query02
						},
						{
							title: '供应商编码',
							leab: info.query08
						},
						{
							title: '车辆进场时间',
							leab: info.query03
						},
						{
							title: this.$t('index.receive-site'),
							leab: info.query05
						}
					];
					item.array = itemArray;
					taskList.value.push(item);
				}
			};

			// 归位任务
			const showListType1 = (taskListData) => {
				let array = taskListData;
				for (let i = 0; i < array.length; i++) {
					let info = array[i];
					let item = {
						id: info.id,
						name: this.$t('index.guiwei-task'),
						level: info.query01,
						endTime: info.query07,
						imNo: info.query02,
						imSite: info.query05,
						array: [],
						process: ''
					};

					let query06 = new Number(info.query06);
					let query07 = new Number(info.query07);
					// 剩余时间
					let time = query06 <= 0 ? 0 : query06 >= query07 ? query07 : query06;
					let time1 = time / info.query07;
					item.surplusTime = time;
					time1 = time1.toFixed(2) * 100;
					item.process = time1;
					let itemArray = [
						{
							title: this.$t('index.No'),
							leab: info.query02
						},
						{
							title: this.$t('index.plan-time'),
							leab: info.query03
						},
						{
							title: this.$t('index.receive-site'),
							leab: info.query05
						}
					];
					item.array = itemArray;
					item.source = info.query05;
					item.tar = info.query08;
					item.taskNo = info.query09;
					item.stackNo = info.query10;
					taskList.value.push(item);
				}

				if (ytaskNo.value && taskList.value.length == 1) {
					let taskInfo = taskList.value[0];
					taskInfo.stackNo = ytaskNo.value;
					goComplete(taskInfo);
				}
			};

			// 上架任务
			const showListType2 = (taskListData) => {
				let array = taskListData;
				for (let i = 0; i < array.length; i++) {
					let info = array[i];
					let item = {
						id: info.id,
						name: this.$t('index.shangjia-task'),
						level: info.query01,
						endTime: info.query07,
						imNo: info.query02,
						imSite: info.query05,
						array: [],
						process: ''
					};

					let query06 = new Number(info.query06);
					let query07 = new Number(info.query07);
					// 剩余时间
					let time = query06 <= 0 ? 0 : query06 >= query07 ? query07 : query06;
					let time1 = time / info.query07;
					item.surplusTime = time;
					time1 = time1.toFixed(2) * 100;
					item.process = time1;
					let itemArray = [
						{
							title: this.$t('index.No'),
							leab: info.query02
						},
						{
							title: this.$t('index.plan-time'),
							leab: info.query03
						},
						{
							title: this.$t('index.pallet-location'),
							leab: info.query05
						}
					];
					item.array = itemArray;
					item.source = info.query05;
					item.tar = info.query08;
					item.materialCode = info.query09;
					item.materialName = info.query10;
					taskList.value.push(item);
				}

				if (ytaskNo.value && taskList.value.length == 1) {
					let taskInfo = taskList.value[0];
					taskInfo.stackNo = ytaskNo.value;
					goComplete(taskInfo);
				}
			};

			// 检验任务
			const showListType3 = (taskListData) => {
				let array = taskListData;
				for (let i = 0; i < array.length; i++) {
					let info = array[i];
					let item = {
						id: info.id,
						name: this.$t('index.jianyan-task'),
						level: info.query01,
						endTime: info.query07,
						imNo: info.query02,
						imSite: info.query05,
						pc: info.query11,
						allNum: info.query12,
						orderType: info.query13,
						array: [],
						process: '',
					};

					let query06 = new Number(info.query06);
					let query07 = new Number(info.query07);
					// 剩余时间
					let time = query06 <= 0 ? 0 : query06 >= query07 ? query07 : query06;
					let time1 = time / info.query07;
					item.surplusTime = time;
					time1 = time1.toFixed(2) * 100;
					item.process = time1;
					let itemArray = [
						{
							title: this.$t('index.No'),
							leab: info.query02
						},
						{
							title: this.$t('index.plan-time'),
							leab: info.query03
						},
						{
							title: this.$t('index.jianyan-area'),
							leab: info.query05
						}
					];
					item.array = itemArray;
					item.source = info.query05;
					item.tar = info.query08;
					item.materialCode = info.query09;
					item.materialName = info.query10;
					taskList.value.push(item);
				}
			};

			// 发料任务
			const showListType4 = (taskListData) => {
				let array = taskListData;
				for (let i = 0; i < array.length; i++) {
					let info = array[i];
					let item = {
						name: this.$t('index.faliao-task'),
						level: info.query01,
						endTime: info.query07,
						omNo: info.query02,
						omSite: info.query05,
						tpwz: info.query08,
						process: '',
						array: [],
					};

					let query06 = new Number(info.query06);
					let query07 = new Number(info.query07);
					// 剩余时间
					let time = query06 <= 0 ? 0 : query06 >= query07 ? query07 : query06;
					let time1 = time / info.query07;
					item.surplusTime = 0;
					time1 = time1.toFixed(2) * 100;
					item.process = time1;
					let itemArray = [
						{
							title: this.$t('index.No'),
							leab: info.query02
						},
						{
							title: this.$t('上线时间'),
							leab: info.query03
						},
						{
							title: this.$t('index.need-pallet'),
							leab: info.query04
						},
						{
							title: this.$t('index.pallet-location'),
							leab: info.query08
						},
						{
							title: this.$t('计划类型'),
							leab: info.query22
						}
					];
					item.array = itemArray;
					taskList.value.push(item);
				}
			};

			// 翻包任务
			const showListType5 = (taskListData) => {
				let array = taskListData;
				for (let i = 0; i < array.length; i++) {
					let info = array[i];
					let item = {
						name: this.$t('index.fanbao-task'),
						level: info.query01,
						omNo: info.query02,
						omSite: info.query05,
						endTime: info.query07,
						tpwz: info.query08,
						process: '',
						array: [],
					};

					let query06 = new Number(info.query06);
					let query07 = new Number(info.query07);
					// 剩余时间
					let time = query06 <= 0 ? 0 : query06 >= query07 ? query07 : query06;
					let time1 = time / info.query07;
					item.surplusTime = time;
					time1 = time1.toFixed(2) * 100;
					item.process = time1;
					let itemArray = [
						{
							title: this.$t('index.No'),
							leab: info.query02
						},
						{
							title: this.$t('上线时间'),
							leab: info.query03
						},
						{
							title: this.$t('需求盛具'),
							leab: info.query04
						},
						{
							title: this.$t('盛具位置'),
							leab: info.query08
						},
						{
							title: this.$t('计划类型'),
							leab: info.query22
						}
					];
					item.array = itemArray;
					taskList.value.push(item);
				}
			};

			// 集配任务
			const showListType6 = (taskListData) => {
				let array = taskListData;
				for (let i = 0; i < array.length; i++) {
					let info = array[i];
					let item = {
						name: this.$t('index.jipei-task'),
						level: info.query01,
						endTime: info.query07,
						omNo: info.query02,
						omSite: info.query05,
						tpwz: info.query08,
						process: 0,
						array: [],
					};

					let query06 = new Number(info.query06);
					let query07 = new Number(info.query07);
					// 剩余时间
					let time = query06 <= 0 ? 0 : query06 >= query07 ? query07 : query06;
					let time1 = time / info.query07;
					item.surplusTime = time;
					time1 = time1.toFixed(2) * 100;
					item.process = time1;
					let itemArray = [
						{
							title: this.$t('index.No'),
							leab: info.query02
						},
						{
							title: this.$t('上线时间'),
							leab: info.query03
						},
						{
							title: this.$t('index.storage-location'),
							leab: info.query05
						},
						{
							title: this.$t('计划类型'),
							leab: info.query22
						}
					];
					item.array = itemArray;
					taskList.value.push(item);
				}
			};

			// 上线任务
			const showListType7 = (taskListData) => {
				let array = taskListData;
				for (let i = 0; i < array.length; i++) {
					let info = array[i];
					let item = {
						name: this.$t('index.online-task'),
						level: info.query01,
						endTime: info.query07,
						omNo: info.query02,
						omSite: info.query05,
						tpwz: info.query08,
						process: 0,
						array: [],
					};

					let query06 = new Number(info.query06);
					let query07 = new Number(info.query07);
					// 剩余时间
					let time = query06 <= 0 ? 0 : query06 >= query07 ? query07 : query06;
					let time1 = time / info.query07;
					item.surplusTime = time;
					time1 = time1.toFixed(2) * 100;
					item.process = time1;
					let itemArray = [
						{
							title: this.$t('index.No'),
							leab: info.query02
						},
						{
							title: this.$t('上线时间'),
							leab: info.query03
						},
						{
							title: this.$t('index.storage-location'),
							leab: info.query05
						}
					];
					item.array = itemArray;
					taskList.value.push(item);
				}
			};

			// sps投料
			const showListType8 = (taskListData) => {
				let array = taskListData;
				for (let i = 0; i < array.length; i++) {
					let info = array[i];
					let item = {
						name: 'SPS投料',
						level: info.query01,
						endTime: info.query07,
						omNo: info.query02,
						sourceBin: info.query05,
						tarBin: info.query10,
						tpwz: info.query08,
						process: 0,
						dayId: info.query09,
						materialCode: info.query12,
						materialName: info.query13,
						taskNum: info.query11,
						stackNo: info.query15,
						array: [],
					};

					let query06 = new Number(info.query06);
					let query07 = new Number(info.query07);
					// 剩余时间
					let time = query06 <= 0 ? 0 : query06 >= query07 ? query07 : query06;
					let time1 = time / info.query07;
					item.surplusTime = time;
					time1 = time1.toFixed(2) * 100;
					item.process = time1;
					let itemArray = [
						{
							title: '物料件号',
							leab: info.query12
						},
						{
							title: '投递数量',
							leab: info.query11
						},
						{
							title: '原仓位',
							leab: info.query05
						},
						{
							title: '目标仓位',
							leab: info.query10
						}
					];
					item.array = itemArray;
					taskList.value.push(item);
				}
			};

			// 越库
			const showListType9 = (taskListData) => {
				let array = taskListData;
				for (let i = 0; i < array.length; i++) {
					let info = array[i];
					let item = {
						name: '欠料',
						level: info.query06,
						omNo: info.query01,
						process: 0,
						materialCode: info.query04,
						materialName: info.query05,
						taskNum: info.query02,
						array: [],
					};

					let query06 = new Number(info.query06);
					let query07 = new Number(info.query07);
					// 剩余时间
					let time = query06 <= 0 ? 0 : query06 >= query07 ? query07 : query06;
					let time1 = time / info.query07;
					item.surplusTime = time;
					time1 = time1.toFixed(2) * 100;
					item.process = time1;
					let itemArray = [
						{
							title: '物料件号',
							leab: info.query04
						},
						{
							title: '欠料数量',
							leab: info.query02
						},
						{
							title: '物料名称',
							leab: info.query05
						}
					];
					item.array = itemArray;
					taskList.value.push(item);
				}
			};

			// 生命周期
			onLoad(() => {
				_freshing.value = false;
				setTimeout(() => {
					triggered.value = true;
				}, 1000);
			});

			onShow(() => {});

			onMounted(() => {
				uni.$off('scan');
				uni.$on('scan', function(data) {
					getScanId(data.code);
				});
				taskList.value = [];
				getCountTask();
			});

			onHide(() => {
				uni.$off('scan'); // 页面隐藏时销毁
			});

			onPullDownRefresh(() => {
				refresh();
				getCountTask();
				setTimeout(function() {
					uni.stopPullDownRefresh();
				}, 2000);
			});

			// 监听
			watch(ytaskNo, (val) => {
				getListByLinkNo(val);
			});

			watch(allTaskList, (newVal, oldVal) => {
				if (newVal.length <= 1) {
					isOk.value = false;
				} else {
					isOk.value = true;
				}
			}, { deep: true });

			return {
				taskList,
				taskCountYwc,
				taskCountWwc,
				listType,
				listTypes,
				listTypes_index,
				allTaskList,
				topTitle,
				flag,
				ytaskNo,
				pageNo,
				pageSize,
				total,
				triggered,
				registerBroaFocus,
				_freshing,
				unm,
				isOk,
				registerBroa,
				destroyBroa,
				onRefresh,
				onRestore,
				refreshBtottom,
				searchEnter,
				goComplete,
				getCountTask,
				getTaskList,
				goToTask,
				getScanId,
				onshowIndex
			};
		}
	});
</script>

<style lang="less" scoped>
	page {
		background-color: rgba(247, 247, 247, 100);
	}

	.container {
		position: relative;
	}

	.card-box {
		width: 100%;
		height: 380rpx;
		background: linear-gradient(to bottom left, #60B9F5, #758EFD);
		border-bottom-left-radius:125rpx;
		border-bottom-right-radius:125rpx
	}

	.card-box1 {
		width: 100%;
		height: 500rpx;
		margin-top: -10rpx;
		padding-bottom: calc(10px + 40rpx);
		position: relative;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.task-center {
		height: 100rpx;
		font-size: 48rpx;
		color: #FFFFFF;
		text-align: center;
		line-height: 100rpx;
		margin-bottom: 20rpx;
	}

	.taskno-input {
		margin-left: 20rpx;

		input {
			background-color: #FFFFFF;
			width: 700rpx;
			height: 80rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			padding: 10rpx 0;
			border-radius: 15rpx;
		}

		.tips-zy {
			padding: 10rpx 0 10rpx 0;
			width: 100%;
			height: 60rpx;
			color: red;
			font-size: 30rpx ;
			text-align: center;
		}
	}

	.in-pd {
		text-indent: 20rpx;

	}

	.phcl {
		padding-left: 30rpx;
		font-size: 28rpx;
		color: #dddddd;
	}

	.card {
		width: 100%;
		display: flex;
		overflow: auto;
		justify-content: space-evenly;
	}

	.card1 {
		width: 100%;
		position: absolute;
		top: 140rpx;
		display: flex;
		padding-left: 100rpx;
		overflow: auto;
		justify-content: space-around;
	}

	.detail-info {
		font-size: 28rpx;
		color: #FFFFFF;
		white-space: nowrap;
		margin-right: 20rpx;
		margin-top:30rpx ;
		text-align: center;

	}

	.detail-num {
		font-size: 50rpx;
		padding-bottom: 5rpx;
	}

	.title {
		margin-top: 2rpx;
		font-size: 30rpx;
	}

	.bottom-line {
		width: 80rpx;
		height: 10rpx;
		margin-top: 10rpx;
		background-color: #FFFFFF;
		border-radius: 10rpx;
	}

	.detail-info1 {
		font-size: 28rpx;
		color: #D8D8D8;
		font-weight: bold;
		white-space: nowrap;
		margin-right: 20rpx;
		text-align: center;
	}

	.task-info {
		height: 650rpx;
	}

	.scroll-y {
		height: 980rpx;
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