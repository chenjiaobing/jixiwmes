<template>
	<view class="task-wrapper">
		<view v-if="isShow">
			<view class="task-top-info">
				<view class="info-detail">
					收货单号：<text>{{taskItem.imNo}}</text>
				</view>
				<view class="info-detail1">
					物料件号：<text>{{taskItem.goodsNo}}</text>
				</view>
				<view class="info-detail1">
					物料名称：<text>{{taskItem.name}}</text>
				</view>
			</view>
			<view class="text-input-box">
				<view>
					生产日期
				</view>
				<view>
					<picker mode="date" @change="bindDateChange" :id="0" ref="datePicker">
						<input type="text" placeholder="请点击输入框选择生产日期" style="text-align: center;" 
							v-model="taskItem.imBatchNo" :focus="showDatePicker" @blur="setFlowList(0)" />
					</picker>
				</view>
			</view>
			<view class="text-input-box">
				<view>
					生产批次
				</view>
				<input type="text" placeholder="请输入生产批次" style="text-align: center;" v-model="taskItem.batchNo" 
					:focus="batchNo" @blur="setFlowList(1,false)" confirm-type="search" 
					@confirm="handleConfirm('batchNo')" />
			</view>
			<view class="text-input-box">
				<view class="">
					<button type="default" @tap="confirmNum(boxNumber)" v-if="inputStatus">确定装箱标准</button>
					<view v-if="!inputStatus">
						最小包装单元SNP标准:
					</view>
				</view>
				<input type="number" pattern="\d*" placeholder="请输入SNP值" style="text-align: center;" 
					@focus="registerBroa1" @blur="destroyBroa1" v-model="boxNumber" :focus="boxNumberFocus" 
					:disabled="!inputStatus" :class="!inputStatus ? 'gray-background' : 'none-background'" ref="isOK" />
			</view>
			<view class="text-input-box">
				<view>
					本次最小收货包装单元数量：
				</view>
				<input type="number" pattern="\d*" placeholder="请输入数量" style="text-align: center;" 
					@focus="registerBroa2" :focus="SNPFocus" @blur="destroyBroa2" v-model="boxs" 
					:disabled="!LessThanSNP" :class="!LessThanSNP ? 'gray-background' : 'none-background'" />
			</view>
			<view class="text-input-box">
				<view>
					包装尾数：
				</view>
				<input type="number" pattern="\d*" placeholder="请输入包装尾数" style="text-align: center;" 
					@focus="registerBroa2" :focus="registerFocus" @blur="destroyBroa4" v-model="boxsz" />
			</view>
			<view class="text-input-box">
				<view>
					本次实收数量:
				</view>
				<input disabled="true" class="gray-background" type="number" pattern="\d*" placeholder="请输入" 
					style="text-align: center;" @focus="registerBroa3" @blur="destroyBroa3" v-model="shishou" />
			</view>
			<view class="text-input-box" v-if="isShows">
				<view>
					本次应收数量：<text class="tips" @click="tips">？</text>
				</view>
				<input disabled="true" class="gray-background" type="number" pattern="\d*" placeholder="请输入" 
					style="text-align: center;" @focus="registerBroa3" @blur="destroyBroa3" v-model="shNum" />
			</view>
			<view :class="taskItem.isSongjian == 1 ?'should-rec1' :'should-rec'">
				<table>
					<tr>
						<th>应收</th>
						<th>已收</th>
						<th>待收</th>
						<th v-if="taskItem.isSongjian == 1">应送检</th>
					</tr>
					<tr>
						<td>{{taskItem.taskNum||0}}</td>
						<td>{{taskItem.num||0}}</td>
						<td>{{~~qsNum}}</td>
						<td v-if="taskItem.isSongjian == 1">{{taskItem.sjNum}}/{{taskItem.ysjNum}}</td>
					</tr>
				</table>
			</view>
			<view class="text-input-box">
				<button class="confirm-btn1" @tap="goback()" :disabled="butDisabled">
					完成收货
				</button>
			</view>
			<view class="detail-box">
				<view class="rulty">
					<img :src="stackImg" @click="getImgIndex(stackImg)"></img>
				</view>
			</view>
		</view>
		<Ywatermark></Ywatermark>
	</view>
</template>

<script>
	import { defineComponent, ref, reactive, computed, onLoad, watch, nextTick } from 'vue';
	import music from '../../../utils/music.js';
	import unipoPup from '../../../components/uni-popup/uni-popup.vue';
	import { debounce, getRoute } from '@/common/util/tools.js';
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import { SYS_ALL_DICT_ITEMS, UPLOADPATH, USER_INFO } from "@/common/util/constants";
	import { generatePalletLabelPrintCommand } from '@/utils/printUtils.js';
	// #ifdef APP-PLUS
	const print = uni.requireNativePlugin('Common-Print');
	// #endif
	export default defineComponent({
		components: {
			unipoPup
		},
		setup() {
			// 响应式数据
			const taskItem = reactive({
				imNo: '',
				goodsNo: '',
				name: '',
				imBatchNo: '',
				batchNo: '',
				isSongjian: 0,
				taskNum: 0,
				num: 0,
				sjNum: 0,
				ysjNum: 0,
				stackNo: '',
				listType: '',
				linkType: '',
				lineItemNo: '',
				unit: ''
			});

			const numArray = ref([]);
			const RFID = ref('');
			const flowList = ref([]);
			const type = ref('');
			const imNo = ref('');
			const shNum = ref('');
			const boxNumber = ref('');
			const inputStatus = ref(true);
			const objectNo = reactive({
				linkNo: '',
				linkType: '',
				lineItemNo: '',
				taskType: ''
			});
			const butDisabled = ref(false);
			const isShow = ref(true);
			const stackImg = ref('');
			const prodDate = ref('');
			const checkNum = ref('');
			const boxs = ref('');
			const operUser = ref('');
			const operUserNo = ref('');
			const yuekuId = ref('');
			const imType = ref('');
			const range = ref(uni.getStorageSync('users'));
			const loginUser = ref(uni.getStorageSync(USER_INFO));
			const imInfo = ref({});
			const printStr = ref('');
			const isPrint = ref('0');
			const boxsz = ref('');
			const shNum1 = ref('');
			const isOk = ref(true);
			const shishou = ref(0);
			const isShows = ref(false);
			const LessThanSNP = ref(true);
			const batchNo = ref(false);
			const boxNumberFocus = ref(false);
			const imBatchNo = ref(false);
			const registerBroa2s = ref(false);
			const SNPFocus = ref(false);
			const registerFocus = ref(false);
			const showDatePicker = ref(false);
			const succ = ref(false);
			const listType = ref('');

			// 计算属性
			const qsNum = computed(() => {
				return (taskItem.taskNum * 1 - taskItem.num * 1).toFixed(2);
			});

			// 方法定义
			const tips = () => {
				tip.confirm(`本次应收数量是${imType.value}`);
			};

			const setFlowList = (index, isok = true) => {
				if (isok) {
					flowList.value[index].status = 1;
					if (flowList.value[index + 1]) {
						flowList.value[index + 1].status = 2;
					}
				} else {
					if (inputStatus.value) {
						boxNumberFocus.value = false;
						nextTick(() => {
							boxNumberFocus.value = true;
						});
						return;
					}
					if (!LessThanSNP.value) {
						registerFocus.value = false;
						nextTick(() => {
							registerFocus.value = true;
						});
						return;
					}
				}
			};

			const changeOperUser = (e) => {
				operUser.value = range.value[e.detail.value].text;
				operUserNo.value = range.value[e.detail.value].value;
			};

			const getImgIndex = (url) => {
				let imgArr = [url];
				uni.previewImage({
					urls: imgArr,
					current: url
				});
			};

			const registerBroa = () => {
				console.log("获取焦点");
			};

			const destroyBroa = () => {
				console.log("原厂批次失去焦点");
				api.checkByStackNoRepetition({
					params: {
						stackNo: taskItem.stackNo,
						produceBatchNo: taskItem.batchNo
					}
				}).then(res => {
					if (res.data.success) {
						butDisabled.value = false;
					} else {
						butDisabled.value = true;
						tip.error(res.data.message);
					}
				});
			};

			const registerBroa1 = () => {
				console.log("获取焦点");
			};

			const destroyBroa1 = () => {
				tip.success('请点击确认装箱标准');
			};

			const registerBroa2 = () => {
				console.log("获取焦点");
			};

			const destroyBroa2 = () => {
				if (!boxNumber.value) {
					tip.error('请先确认每箱数量！');
					boxNumberFocus.value = true;
					return;
				}
				shNum1.value = boxNumber.value * boxs.value + new Number(boxsz.value);
				if (checkNum.value < shNum1.value) {
					tip.error(`收货数量不能大于:${checkNum.value}`);
					return;
				}
				if (!taskItem.batchNo) {
					tip.error('请输入原厂批次！');
					batchNo.value = true;
					return;
				}
				if (!taskItem.imBatchNo) {
					tip.error('请选择生产日期！');
					imBatchNo.value = true;
					return;
				}
				setFlowList(3);
				shishou.value = shNum1.value;
			};

			const destroyBroa4 = () => {
				batchNo.value = false;
				if (!boxNumber.value) {
					tip.error('请先确认每箱数量！');
					boxNumberFocus.value = true;
					return;
				}
				shNum1.value = boxNumber.value * boxs.value + new Number(boxsz.value);
				if (checkNum.value < shNum1.value) {
					tip.error(`收货数量不能大于:${checkNum.value}`);
					return;
				}
				if (!taskItem.batchNo) {
					tip.error('请输入原厂批次！');
					batchNo.value = true;
					return;
				}
				if (!taskItem.imBatchNo) {
					tip.success('请选择生产日期！');
					return;
				}
				if (Number(boxsz.value) >= Number(boxNumber.value)) {
					registerFocus.value = false;
					tip.success('包装尾数数量不能大于等于SNP数', 2000);
					boxsz.value = '';
					registerFocus.value = true;
					return;
				}
				setFlowList(3);
				shishou.value = shNum1.value;
			};

			const registerBroa3 = () => {
				console.log("获取焦点");
			};

			const destroyBroa3 = () => {
				if (boxNumber.value) {
					boxs.value = Math.ceil(shNum.value / boxNumber.value);
				}
			};

			const getScanId = (id) => {
				console.log(id, '监听广播的事件');
				if (id) {
					console.log(id, '扫描获得的参数');
					taskItem.batchNo = id;
				}
			};

			const gobackScan = () => {
				uni.navigateTo({
					url: '/pages/scan/scanGoodsComm?goodsNo=' + imInfo.value.goodsNo + '&goodsName=' + imInfo.value.goodsName + '&path=' + getRoute() + '&maxNum=' + shNum.value + '&obj=' + JSON.stringify(imInfo.value)
				});
			};

			const changeImNum = () => {
				isShow.value = true;
			};

			const goback = async () => {
				try {
					if (!taskItem.batchNo) {
						tip.error('请输入原厂批次');
						return;
					}
					if (inputStatus.value) {
						tip.error('请确认SNP数');
						return;
					}
					if (shishou.value == 0) {
						tip.error('请输入收货数量！');
						return;
					}
					if (shNum1.value > checkNum.value) {
						tip.error(`收货数量不能大于:${checkNum.value}`);
						return;
					}
					
					butDisabled.value = true;
					const param = {
						listType: taskItem.listType,
						query01: taskItem.taskNo,
						query02: taskItem.batchNo,
						query03: shishou.value,
						query04: taskItem.stackNo,
						query05: taskItem.imBatchNo,
						query06: operUserNo.value,
						query07: yuekuId.value
					};

					console.log('开始提交收货数据:', param);
					
					const res = await api.postAction(param);
					
					if (!res.data.success) {
						throw new Error(res.data.message || '收货失败');
					}

					console.log('收货成功，开始打印标签');
					tip.success('收货成功');
					
					await printPalletLabel();
					
					if (res.data.result.isPrint == '1') {
						printStr.value = JSON.stringify(res.data.result);
						isPrint.value = res.data.result.isPrint;
						uni.navigateTo({
							url: '/pages/print/myprint1?printStr=' + printStr.value
						});
					} else {
						let pages = getCurrentPages();
						let prevPage = pages[pages.length - 2];
						if (prevPage && prevPage.$vm) {
							prevPage.$vm.goodsNo = '';
							prevPage.$vm.stackNo = '';
							prevPage.$vm.confirmStatus = false;
							prevPage.$vm.getFlowList();
						}
						uni.$store.commit('SET_SHFLAG', true);
						uni.navigateBack(1);
					}
				} catch (error) {
					butDisabled.value = false;
					console.error('收货失败:', error);
					const errorMessage = error.message || error.data?.message || '收货失败，请重试';
					tip.error(errorMessage);
				}
			};

			const goCollect = (type) => {
				if (type == 0) {
					// this.binNo = '';
					// this.$refs.popup.close();
				} else {
					// this.$refs.popup.close();
					// this.changeFlowStatus(1);
					// this.completeTask(type);
				}
			};

			const goAbnormal = () => {
				let item1 = JSON.stringify(objectNo);
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				});
			};

			const getImNum = () => {
				let param = {
					params: {
						taskNo: taskItem.taskNo,
						queryType: 'imNum'
					}
				};
				uni.$http.get('/base/pdaGapi/getImType', param).then(res => {
					if (res.data.success) {
						let item = res.data.result;
						shNum.value = item.imNum;
						checkNum.value = item.imNum;
						yuekuId.value = item.yuekuId;
					} else {
						tip.alert('操作失败', 'error');
					}
				});

				uni.$http.get('/base/pdaGapi/getImType', {
					params: {
						taskNo: taskItem.taskNo,
						queryType: 'imType'
					}
				}).then(res => {
					if (res.data.success) {
						imType.value = res.data.result;
						if (imType.value === '越库' || imType.value === '送检') {
							isShows.value = true;
						}
					} else {}
				});
			};

			const getStackImg = () => {
				let param = {
					params: {
						taskNo: taskItem.taskNo,
						queryType: 'imgPath'
					}
				};
				uni.$http.get('/base/pdaGapi/getImType', param).then(res => {
					if (res.data.success) {
						stackImg.value = api.getFileAccessHttpUrl(res.data.result);
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			const confirmNum = (boxNumber) => {
				uni.$http.post('/base/pdaPapi/postdataUpdateDoc', {
					query01: taskItem.taskNo,
					query02: boxNumber
				}).then(res => {
					if (res.data.success) {
						getBoxNum();
						getImNum();
						succ.value = true;
						setTimeout(() => {
							if (succ.value) {
								if (!LessThanSNP.value) {
									registerFocus.value = false;
									nextTick(() => {
										registerFocus.value = true;
									});
									return;
								} else {
									SNPFocus.value = false;
									nextTick(() => {
										SNPFocus.value = true;
									});
									return;
								}
							}
						}, 0);
					} else {
						if (res.data.code === 200) {
							tip.confirm('每箱数量与系统定义不符，请重新输入！');
							boxNumber.value = '';
							music.error();
							return;
						}
						if (res.data.code === 500) {
							tip.confirm('每箱数量不符，请联系当班管理人员！');
							music.error();
							return;
						}
					}
				});
			};

			const bindDateChange = (e) => {
				taskItem.imBatchNo = e.target.value;
			};

			const getBoxNum = () => {
				uni.$http.get('/base/pdaGapi/getBuSiImByTaskNo', {
					params: {
						taskNo: taskItem.taskNo,
					}
				}).then(res => {
					if (res.data.success) {
						let obj = res.data.result;
						imInfo.value = obj;
						if (obj.boxNumUnit > obj.planNum) {
							uni.$http.post('/base/pdaPapi/postdataUpdateDoc', {
								query01: taskItem.taskNo,
								query02: obj.specs
							}).then(res => {
								if (res.data.success) {
									getImNum();
									boxNumber.value = taskItem.unit;
									inputStatus.value = false;
									tip.success('该物料数量小于最小包装单元SNP标准', 1500);
								} else {
									tip.alert(res.data.message, 'error');
								}
							}).catch(error => {
								console.error(error);
								tip.alert('请求失败，请检查网络连接', 'error');
							});
						}
						setTimeout(() => {
							if (!obj.boxNum) {
								if (obj.boxNumUnit > shNum.value) {
									LessThanSNP.value = false;
								}
							} else if (obj.boxNum > shNum.value) {
								LessThanSNP.value = false;
							}
						}, 500);
						if (obj.boxNum) {
							boxNumber.value = obj.boxNum;
							inputStatus.value = false;
						} else {
							inputStatus.value = true;
						}
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			const determineValue = () => {
				if (taskItem.batchNo != '' && taskItem.imBatchNo != '' && !inputStatus.value) {
					setFlowList(0);
					setFlowList(1);
					setFlowList(2);
					if (!LessThanSNP.value) {
						registerFocus.value = false;
						nextTick(() => {
							registerFocus.value = true;
						});
						return;
					} else {
						SNPFocus.value = false;
						nextTick(() => {
							SNPFocus.value = true;
						});
						return;
					}
				} else {
					if (taskItem.imBatchNo == '') {
						setFlowList(0);
						showDatePicker.value = false;
						nextTick(() => {
							showDatePicker.value = true;
						});
						return;
					}
					if (taskItem.batchNo == '') {
						setFlowList(0);
						setFlowList(1);
						batchNo.value = false;
						nextTick(() => {
							batchNo.value = true;
						});
						return;
					}
				}
			};

			const handleConfirm = (field) => {
				console.log('Confirm handle for', field);
			};

			const printPalletLabel = async () => {
				try {
					console.log('开始获取标签数据，托盘码:', taskItem.stackNo);
					
					const labelData = await api.getLabelData({
						stackNo: taskItem.stackNo
					});

					if (!labelData.data.success || !labelData.data.result) {
						console.warn('获取标签数据失败:', labelData.data.message || '未知错误');
						tip.warn('获取标签数据失败，跳过打印');
						return false;
					}

					const data = labelData.data.result;
					
					const currentDate = new Date();
					const year = currentDate.getFullYear();
					const month = String(currentDate.getMonth() + 1).padStart(2, '0');
					const day = String(currentDate.getDate()).padStart(2, '0');
					const formattedDate = `${year}-${month}-${day}`;

					const printParams = {
						stackNo: taskItem.stackNo,
						supplierCode: data.supplierCode || data.query03 || '',
						supplierName: data.supplierName || data.query04 || '',
						goodsNo: data.query01 || taskItem.goodsNo,
						goodsName: data.query02 || taskItem.name,
						batchNo: taskItem.batchNo || '',
						imBatchNo: taskItem.imBatchNo || '',
						quantity: shishou.value || 0,
						currentDate: formattedDate,
						operator: operUser.value || loginUser.value?.realname || ''
					};

					if (!printParams.stackNo || !printParams.goodsNo || !printParams.goodsName) {
						console.warn('打印参数不完整，跳过打印:', printParams);
						tip.warn('打印参数不完整，跳过打印');
						return false;
					}

					const printCommand = generatePalletLabelPrintCommand(printParams);

					console.log('打印参数:', printParams);
					console.log('打印命令:', printCommand);

					// #ifdef APP-PLUS
					return new Promise((resolve) => {
						print.bluetoothPrint({
							content: printCommand
						}, (result) => {
							if (result.code == '-200') {
								console.error('打印失败:', result.msg);
								tip.error(`标签打印失败: ${result.msg || '未知错误'}`);
								resolve(false);
							} else {
								console.log('打印成功');
								tip.success('托盘码标签打印成功');
								resolve(true);
							}
						});
					});
					// #endif
					// #ifndef APP-PLUS
					console.log('非APP环境，跳过打印');
					return false;
					// #endif
				} catch (error) {
					console.error('打印标签异常:', error);
					const errorMessage = error.message || error.data?.message || '未知错误';
					tip.error(`打印标签失败: ${errorMessage}，但不影响收货`);
					return false;
				}
			};

			// 生命周期
			onLoad((option) => {
				if (!taskItem.imBatchNo) {
					showDatePicker.value = false;
					nextTick(() => {
						showDatePicker.value = true;
					});
				}

				listType.value = option.listType;
				Object.assign(taskItem, JSON.parse(option.taskItem));

				flowList.value = [{
						title: '请选择生产日期',
						status: 2
					},
					{
						title: '请输入生产批次',
						status: 3
					},
					{
						title: '请输入最小包装单元SNP，并点击确认装箱标准按钮',
						status: 3
					},
					{
						title: '请输入收货最小包装单元数量或者包装尾数',
						status: 3,
						desc: ''
					},
					{
						title: '请输点击"完成收货"确定收货',
						status: 3
					}
				];

				objectNo.linkNo = taskItem.imNo;
				objectNo.linkType = taskItem.linkType;
				objectNo.lineItemNo = taskItem.lineItemNo;
				objectNo.taskType = taskItem.listType;
				operUser.value = loginUser.value.realname;
				operUserNo.value = loginUser.value.workNo;

				getImNum();
				getBoxNum();
				getStackImg();

				setTimeout(() => {
					determineValue();
				}, 500);

				uni.setNavigationBarTitle({
					title: '收货任务'
				});
			});

			// 监听事件
			watch(() => taskItem.imBatchNo, (val) => {
				batchNo.value = false;
				nextTick(() => {
					batchNo.value = true;
				});
			});

			// 返回暴露的变量和方法
			return {
				taskItem,
				numArray,
				RFID,
				flowList,
				type,
				imNo,
				shNum,
				boxNumber,
				inputStatus,
				objectNo,
				butDisabled,
				isShow,
				stackImg,
				prodDate,
				checkNum,
				boxs,
				operUser,
				operUserNo,
				yuekuId,
				imType,
				range,
				loginUser,
				imInfo,
				printStr,
				isPrint,
				boxsz,
				shNum1,
				isOk,
				shishou,
				isShows,
				LessThanSNP,
				batchNo,
				boxNumberFocus,
				imBatchNo,
				registerBroa2s,
				SNPFocus,
				registerFocus,
				showDatePicker,
				succ,
				listType,
				qsNum,
				tips,
				setFlowList,
				changeOperUser,
				getImgIndex,
				registerBroa,
				destroyBroa,
				registerBroa1,
				destroyBroa1,
				registerBroa2,
				destroyBroa2,
				destroyBroa4,
				registerBroa3,
				destroyBroa3,
				getScanId,
				gobackScan,
				changeImNum,
				goback,
				goCollect,
				goAbnormal,
				getImNum,
				getStackImg,
				confirmNum,
				bindDateChange,
				getBoxNum,
				determineValue,
				handleConfirm,
				printPalletLabel
			};
		}
	});
</script>

<style lang="less" scoped>
	.info-detail1 {
		margin-top: 30rpx;
		padding-left: 10rpx;
		font-size: 28rpx;
		font-family: PingFangSC-regular;

		text {
			float: right;
			margin-left: 60rpx;
		}

	}

	.text-input-box {
		button {
			background-color: #007AFF;
			margin-left: 8rpx;
			line-height: 80rpx;
			font-size: 28rpx;
			color: #FFFFFF;

		}
	}

	.gray-background {
		background-color: #F0F0F0;
	}

	.none-background {
		background-color: none;
	}

	.detail-box {
		width: 695rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 20rpx;
	}

	.should-rec {
		margin-top: 20rpx;
		height: 140rpx;
	}

	.should-rec1 {
		margin-top: 20rpx;
		height: 140rpx;
	}

	.recty {
		margin: 10rpx;
	}

	.rulty {
		margin-top: 10rpx;

		img {
			width: 240rpx;
			height: 110rpx;
		}
	}

	.songjianNum {
		padding-top: 3rpx;
		padding-bottom: 3rpx;
	}

	.orange {
		color: rgba(255, 154, 59, 100);
	}

	// 底部确定按钮
	.confirm-btn1 {
		margin-top: 30rpx;
		width: 40%;
		height: 94rpx;
		color: rgba(255, 255, 255, 100);
		background-color: rgba(40, 138, 247, 100);
		border-radius: 20rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		font-size: 40rpx;
	}

	.right_link {
		width: 20rpx;
		height: 30rpx;
		margin-left: 10rpx;
		margin-top: 5rpx;
	}

	// 弹窗样式
	.check-tip-box {
		width: 574rpx;
		height: 448rpx;
		background-color: #FFFFFF;
		padding-top: 20rpx;
	}

	.image-container {
		width: 198rpx;
		height: 198rpx;
		margin-left: 180rpx;
		margin-bottom: 30rpx;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.check-text {
		font-size: 36rpx;
		text-align: center;
		margin-bottom: 40rpx;
	}

	.btn-container {
		display: flex;

		button {
			width: 202rpx;
			height: 94rpx;
			color: #FFFFFF;
			font-size: 40rpx;
		}
	}

	.no {
		background-color: rgba(255, 0, 0, 100);

	}

	.yes {
		background-color: rgba(40, 138, 247, 100);
	}

	table {
		width: 100%;
		border-collapse: collapse;
	}

	th,
	td {
		border: 1px solid #dddddd;
		text-align: center;
		padding: 8px;
	}

	th {
		background-color: #f2f2f2;
	}

	.tips {
		font-weight: bold;
		color: red;
	}
	
	// 为每个字段添加操作提示样式
	.text-input-box {
		position: relative;
		margin: 20rpx 0;
		
		view:first-child {
			position: relative;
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
	}
</style>