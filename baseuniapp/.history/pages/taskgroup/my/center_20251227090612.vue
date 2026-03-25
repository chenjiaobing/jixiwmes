<template>
	<view class="my-box">
		<view class="top-box">
			<image :src='stackImg' mode="" data-tip="用户头像"></image>
			<view class="">
				<view class="title">{{userList.realname}}</view>
				<view class="top_bot">
					<view class="" data-tip="用户职位信息">
						<text :class="['iconfont','icon-bumenguanli']" />
						<text class="text">职位：</text> 
						{{userList.post}}
					</view>
					<view class="" data-tip="用户所属部门">
						<text :class="['iconfont','icon-type_master']" />
						<text class="text">{{$t('center.profession')}}：</text>
						{{userList.departids}}
					</view>
				</view>
			</view>
			<text class="btn_out" @tap="backToLogin()" :class="['iconfont','icon-tuichu']" data-tip="退出登录" />
		</view>

		<view class="unerlist" @click="operate('SZ')" data-tip="进入设置页面">
			<view class="left">
				<text :class="['iconfont','icon-shezhitianchong']"/>
				<view class="">{{$t('设置')}}</view>
			</view>
			<text :class="['iconfont','icon-xiangyoujiantou','jiantou']"/>
		</view>

		<view class="board-info">
			<view class="detail-info" style="color: #f00;" data-tip="当前未完成任务数量">
				<view class="detail-num">
					{{taskCountWwc.query01 || 0}}
				</view>
				<view class="title">
					{{$t('index.Unfinished-task')}}
				</view>
			</view>
			<view class="detail-info" data-tip="当前需要托盘的任务数量">
				<view class="detail-num">
					{{taskCountWwc.query02 || 0}}
				</view>
				<view class="title">
					{{$t('index.need-pallet')}}
				</view>
			</view>
			<view class="detail-info" style="color: #1890ff;" data-tip="当前已完成任务数量">
				<view class="detail-num">
					{{taskCountYwc.query01 || 0}}
				</view>
				<view class="title">
					{{$t('index.finished-task')}}
				</view>
			</view>
		</view>

		<view class="screen-swiper" data-tip="功能模块列表">
			<swiper class="square-dot" style="width: 100% ;height: 100%;" indicator-color='#999999'
				indicator-active-color='#58C8B9' :indicator-dots="true" :circular="true"
				:style="[{animation: 'show 0.2s 1'}]">
				<swiper-item v-for="(item,index) in swiperList" :key="index">
					<view class="screen-swiper_view">
						<view class="item" v-for="(v,i) in item" :key="i" @click="goPage(v,i)" :data-tip="`点击进入${v.appmodelName}功能`">
							<image :src="itemImg(v.picture)" mode=""></image>
							<text>{{v.appmodelName}}</text>
						</view>
					</view>
			</swiper-item>
			</swiper>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
import { defineComponent, ref, reactive, onLoad, onMounted, onShow, computed } from 'vue'
import api from '@/api/api.js'
import {
	TASK_TYPE,
	TASK_TYPES
} from "@/common/util/constants"
import tip from '@/common/util/tip.js'
import {
	USER_INFO
} from "@/common/util/constants"
import myBluetoothPrint from "@/components/myBluetoothPrint/myBluetoothPrint.vue"
	export default defineComponent({
		components: {
			myBluetoothPrint
		},
		setup() {
			const userList = reactive({})
			const swiperList = ref([])
			const taskCountYwc = reactive({})
			const taskCountWwc = reactive({})
			const stackImg = ref('')
			const listType = ref('')
			const listTypes = ref([])
			const taskInfo = reactive({})
			const process = ref(0)
			const status = ref(0)
			const myBluetoothPrintRef = ref(null)
			
			// Computed properties
			const itemImg = computed(() => {
				return (a) => {
					return api.getFileAccessHttpUrl(a)
				}
			})
			
			// Methods
			const operate = (type) => {
				if(type == 'SZ'){
					uni.navigateTo({
						url:'/pages/newPro/mine/setting'
					})
				}else if(type == 'TC'){
					uni.showModal({
						title: '提示',
						content: '确定退出登录吗?',
						cancelText: '取消',
						confirmText: '确认',
						success: function (res) {
							if (res.confirm) {
								backToLogin()
							}
						},
					})
				}
			}
			
			const getCountTask = () => {
				let param = {
					params: {
						listType: listType.value
					}
				}
				api.getCountAction(param).then(res => {
					if (res.data.success) {
						let item = res.data.result.taskCount
						if (item.wwc) {
							if (item.wwc.query01 == '' || item.ywc.query01 == '') {
								Object.assign(taskCountWwc, item.wwc)
								Object.assign(taskCountYwc, item.ywc)
								taskCountWwc.query01 = ''
								taskCountYwc.query01 = ''
							} else {
								Object.assign(taskCountWwc, item.wwc)
								Object.assign(taskCountYwc, item.ywc)
							}
						}
					}
				})
			}
			
			const backToLogin = () => {
				uni.redirectTo({
					url: '/pages/login/login'
				})
				api.logout().then(res => {
					tip.alert('成功退出','success')
				});
			}
			
			const dailyList = () => {
				getDailyList()
				status.value = 0
			}
			
			const getDailyList = () => {
				uni.$http.get('/base/report/query', {
					params: {
						reportType: 'WDRJX',
					}
				}).then(res => {
					if (res.data.success) {
						let arr = res.data.result
						Object.assign(taskInfo, arr[0])
						status.value = 0
						let alreadyComplete = new Number(taskInfo.data04Show)
						let preTask = new Number(taskInfo.data03Show)
						let process1 = alreadyComplete / preTask ? alreadyComplete / preTask : ''
						if (preTask == 0) {
							process1 = 0
						}
						process.value = process1 * 100
						if (process.value) {
							process.value = process.value.toFixed(1)
						}
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			}
			
			const weeklyList = () => {
				status.value = 1;
				uni.$http.get('/base/report/query', {
					params: {
						reportType: 'WDZJX',
					}
				}).then(res => {
					if (res.data.success) {
						let arr = res.data.result
						Object.assign(taskInfo, arr[0])
						let alreadyComplete = new Number(taskInfo.data04Show)
						let preTask = new Number(taskInfo.data03Show)
						let process1 = alreadyComplete / preTask ? alreadyComplete / preTask : ''
						if (preTask == 0) {
							process1 = 0
						}
						process.value = process1 * 100
						if (process.value) {
							process.value = process.value.toFixed(1)
						}
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			}
			
			const monthlyList = () => {
				status.value = 2;
				uni.$http.get('/base/report/query', {
					params: {
						reportType: 'WDYJX',
					}
				}).then(res => {
					if (res.data.success) {
						let arr = res.data.result
						Object.assign(taskInfo, arr[0])
						let alreadyComplete = new Number(taskInfo.data04Show)
						let preTask = new Number(taskInfo.data03Show)
						let process1 = alreadyComplete / preTask ? alreadyComplete / preTask : ''
						if (preTask == 0) {
							process1 = 0
						}
						process.value = process1 * 100
						if (process.value) {
							process.value = process.value.toFixed(1)
						}
					} else {
						tip.alert('操作失败', 'error')
					}
				})
			}
			
			const getDetails = () => {
				uni.$http.get('/wmsapi/wmsapp/appfunctionList', {
					params: {
						pageNo: 1,
						pageSize: 100
					},
				}).then(res => {
					if (res.data.success) {
						let obj = {
							"id": "a2effc6b9dacfefdcb21750e8aa45df9",
							"createBy": "admin",
							"createTime": "2022-05-09 19:20:46",
							"updateBy": "admin",
							"updateTime": "2022-05-09 19:32:26",
							"sysOrgCode": "A01",
							"isDel": 0,
							"tenantId": null,
							"appmodelCode": "bluetoothPrint",
							"appmodelName": "蓝牙打印",
							"appmodelSort": "10",
							"type": null,
							"route": "/pages/print/bluetoothPrint",
							"picture": "temp/DY_1652095363264.png",
							"ifBind": "0",
							"query1": null,
							"query2": null,
							"query3": null,
							"query4": null,
							"query5": null,
							"query6": null
						}
						res.data.result.push(obj)
						swiperList.value = group(res.data.result, 9)
					}
				})
			}
			
			const group = (array, subGroupLength) => {
				let index = 0;
				let newArray = [];
				while (index < array.length) {
					newArray.push(array.slice(index, index += subGroupLength));
				}
				return newArray;
			}
			
			const goPage = (page, index) => {
				if (page.appmodelCode == 'bluetoothPrint') {
					// 蓝牙打印功能逻辑已注释
				}
				uni.navigateTo({
					url: page.route
				})
			}
			
			// Lifecycle hooks
			onLoad(() => {
				listTypes.value = uni.getStorageSync(TASK_TYPES)
				listType.value = uni.getStorageSync(TASK_TYPE)
				const userInfo = uni.getStorageSync(USER_INFO)
				Object.assign(userList, userInfo)
				stackImg.value = api.getFileAccessHttpUrl(userList.avatar)
				getDetails()
				getDailyList()
			})
			
		onMounted(() => {
				listTypes.value = uni.getStorageSync(TASK_TYPES)
				listType.value = uni.getStorageSync(TASK_TYPE)
				const userInfo = uni.getStorageSync(USER_INFO)
				Object.assign(userList, userInfo)
				stackImg.value = api.getFileAccessHttpUrl(userList.avatar)
				getDetails()
				getDailyList()
				getCountTask()
			})
			
		onShow(() => {
				getCountTask()
			})
			
			return {
				userList,
				swiperList,
				taskCountYwc,
				taskCountWwc,
				stackImg,
				listType,
				listTypes,
				taskInfo,
				process,
				status,
				itemImg,
				operate,
				getCountTask,
				backToLogin,
				dailyList,
				weeklyList,
				monthlyList,
				getDetails,
				goPage
			}
		}
	})
</script>

<style lang="less" scoped>
	.my-box {
		background-color: rgba(247, 247, 247, 100);
		width: 100%;
		height: 100%;
		display: flex;
		flex-direction: column;
		align-items: center;

		.top-box {
			width: 100%;
			height: 300rpx;
			background: #fff;
			border-radius: 10rpx;
			display: flex;
			align-items: center;
			padding-top: 40rpx;
			box-sizing: content-box;
			position: relative;
			image {
				width: 120rpx;
				height: 120rpx;
				border-radius: 50%;
				box-shadow: 0 0 0 3rpx #e3e3e3;
				margin: 0 30rpx;
			}

			.btn_out {
				color: #333;
				font-size: 42rpx;
				position: absolute;
				right: 100rpx;
				top: 150rpx;
			}

			.title {
				font-size: 40rpx;
				font-weight: 600;
				margin-bottom: 40rpx;
			}

			.top_bot {
				display: flex;
				color: #777;
				font-size: 24rpx;

				view {
					&:first-child {
						margin-right: 50rpx;
					}

					text {
						font-weight: 550;
						font-size: 24rpx;
					}
				}

				.iconfont {
					color: #56CCF2;
					font-weight: 400;
					font-size: 28rpx;
					margin-right: 10rpx;
				}
			}
		}

		.board-info {
			width: 100%;
			margin-top: 20rpx;
			height: 200rpx;
			border-radius: 15rpx;
			background: #fff;
			display: flex;
			align-items: center;
			justify-content: space-around;

			.detail-info {
				display: flex;
				align-items: center;
				justify-content: center;
				flex-direction: column;
				width: 33%;
				position: relative;

				.detail-num {
					font-size: 38rpx;
					margin-bottom: 20rpx;
					font-weight: 600;
				}

				.title {
					font-size: 28rpx;
				}

				&:before {
					width: 1px;
					height: 40rpx;
					background-color: #e1e1e1;
					content: '';
					position: absolute;
					right: 0;
				}

				&:last-child {
					&:before {
						width: 0;
						height: 0;
					}
				}
			}
		}

		.screen-swiper {
			width: 100%;
			height: 650rpx;
			margin-top: 20rpx;
			border-radius: 15rpx;
			background: #fff;
			margin-bottom: 50rpx;

			.screen-swiper_view {
				width: 100%;
				height: 100%;

				.item {
					width: 33.3%;
					height: 170rpx;
					float: left;
					display: flex;
					align-items: center;
					justify-content: center;
					flex-direction: column;
					margin-top: 25rpx;

					image {
						width: 80rpx;
						height: 80rpx;
					}
				}
			}
		}

		.unerlist{
			width: 100%;
			height: 90rpx;
			display: flex;
			justify-content: space-between;
			align-items: center;
			background-color: #fff;
			margin-top: 20rpx;
			padding: 30rpx;
			font-size: 28rpx;
			.left{
				display: flex;
				justify-content: center;
				align-items: center;
				.iconfont{
					font-size: 30rpx;
					margin-right: 20rpx;
					color: var(--primary-color);
				}
			}
			.jiantou{
				font-size: 30rpx;
			}
		}
		.unerlist2{
			width: 100%;
			height: 90rpx;
			display: flex;
			justify-content: center;
			align-items: center;
			background-color: #fff;
			margin-top: 20rpx;
			padding: 30rpx;
			font-size: 30rpx;
			font-weight: 500;
		}
		
		/* 操作提示样式 */
		[class*="top-box"], [class*="unerlist"], [class*="board-info"], [class*="screen-swiper"], .detail-info, .item {
			position: relative;
			
			&::after {
				content: attr(data-tip);
				position: absolute;
				background-color: #f5f5f5;
				color: #666;
				padding: 8rpx 12rpx;
				border-radius: 4rpx;
				font-size: 24rpx;
				white-space: nowrap;
				opacity: 0;
				transition: opacity 0.3s;
				z-index: 10;
				box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
			}
			
			&:hover::after {
				opacity: 1;
			}
		}
		
		.top-box image::after {
			top: -40rpx;
			left: 50%;
			transform: translateX(-50%);
		}
		
		.top-box .btn_out::after {
			top: -40rpx;
			right: 0;
			transform: translateX(50%);
		}
		
		.top_bot view::after {
			top: 100%;
			left: 0;
			margin-top: 5rpx;
		}
		
		.unerlist::after {
			right: 20rpx;
			top: 50%;
			transform: translateY(-50%);
		}
		
		.detail-info::after {
			top: -40rpx;
			left: 50%;
			transform: translateX(-50%);
		}
		
		.item::after {
			top: -40rpx;
			left: 50%;
			transform: translateX(-50%);
		}
	}
</style>