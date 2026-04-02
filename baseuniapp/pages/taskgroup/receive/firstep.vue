<template>
	<view class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				{{$t('index.No')}}：<text>{{taskIm.imNo}}</text>
			</view>
			<view class="info-detail">
				{{$t('index.receive-site')}}：<text>{{taskIm.imSite}}</text>
			</view>
		</view>
		<view class="boders">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>

		<view v-if="activeShow">
			<view class="border-goods-type1" v-if="numArray && numArray.length > 0">
				<goodstype v-for="(item,index) in numArray" :key="index" v-bind="item"
					@goCheck="goCheck('click',item,index)" :disabled="disabledFlag">
				</goodstype>
			</view>
			<view class="task-location1" v-else>
				当前任务已完成
			</view>
		</view>

		<view class="border-process" v-if="activeShow">
			<view class="footer-box1">
				<view class="green">
					绿色:选中
				</view>
				<view class="orange">
					橙色:送检
				</view>
				<view class="red">
					红色:全检
				</view>
				<view class="blue">
					蓝色:免检
				</view>
			</view>
		</view>
		<view class="input-RFID">
			<view class="input-with-info">
				<input type="text" :focus='firstInput' @focus="registerBroa" @blur="destroyBroa('click')"
					:placeholder="placeholders" style="text-align: center;" v-model="stackNo" />
				<view class="info-tooltip" :class="['iconfont','icon-info-circle']" @click="showInputTip('请扫描载具码或电子标签')" title="请扫描载具码或电子标签"></view>
			</view>
		</view>
		<view class="">
			
		</view>
		<button v-if="confirmStatus" @tap="naruFulfil" class="confirm-btn" :disabled="confirmStatus1">
			完成组托
		</button>
		<uni-popup ref="popup" type="center" :maskClick="false">
			<view class="check-tip-box">
				<view class="image-container">
					<image src="../../../static/popimages/warning.png" mode=""></image>
				</view>
				<view class="check-text">
					该供应商无可用仓位
				</view>
				<view class="btn-container">
					<button type="default" class="yes" @click="goAbnormal()">异常上报</button>
				</view>
			</view>
		</uni-popup>
		<uni-popup ref="zaiju" type="center" :maskClick="true">
			<view class="tiptext-tip-box">
				<view class="tiptext">
					是否需要电子标签
				</view>
				<view class="footBtn">
					<button @click="isOk(false)">否</button>
					<button @click="isOk(true)">是</button>
				</view>
			</view>
		</uni-popup>

		<scan></scan>
		<Ywatermark></Ywatermark>
	</view>
</template>

<script>
import { defineComponent, ref, reactive, onLoad, onShow, onHide, watch, getCurrentInstance } from 'vue'
import uniPopup from '../../../components/uni-popup/uni-popup.vue'
import tip from '@/common/util/tip.js';
import {
	debounce,
	generatePalletCode
} from '@/common/util/tools.js';
import scan from '@/components/scan.vue';
import api from '@/api/api.js';
import {
	TASK_TYPE,
	TASK_TYPES
} from "@/common/util/constants"
	export default defineComponent({
		components: {
			scan,
			uniPopup
		},
		setup() {
			const { proxy } = getCurrentInstance()
			
			// Reactive data
			const disabledFlag = ref(false)
			const numArray = ref([])
			const materialCode = ref('')
			const stackNo = ref('')
			const item = reactive({})
			const taskIm = reactive({
				imNo: '',
				imSite: '',
				listType: ''
			})
			const taskItem = reactive({})
			const clearSetTimeOut = ref({})
			const flowList = ref([])
			const index = ref(-1)
			const confirmStatus = ref(false)
			const confirmStatus1 = ref(false)
			const status = ref(0)
			const objectNo = reactive({
				linkNo: '',
				linkType: '',
				lineItemNo: '',
				taskType: ''
			})
			const disableFlag = ref('')
			const wuliaoshuju = ref('') //获取点击按钮的物料信息
			const firstInput = ref(false)
			const materialCodeInput = ref(true)
			const activeShow = ref(true)
			const recordFlowList = ref([]) // 记录flowlist
			const placeholders = ref('')
			const palletCodeStatus = ref('initial')
			
			// Component refs
			const popup = ref(null)
			const zaiju = ref(null)
			
			// Watchers
			watch(index, (val) => {
				changeFlowStatus(val)
			})
			
			watch(stackNo, (val) => {
				checkByStackNo()
			})
			
			watch(numArray, (val) => {
				console.log(val)
			})
			
			// Methods
			const checkPalletCodeUniqueness = async (palletCode) => {
				try {
					const res = await api.checkByStackNoRepetition({
						params: {
							stackNo: palletCode,
							imSite: taskIm.imSite
						}
					})
					return res.data.success
				} catch (error) {
					console.error('检查托盘码唯一性失败:', error)
					throw error
				}
			}
			
			const generateUniquePalletCode = async (maxRetries = 10) => {
				let retryCount = 0
				let palletCode = ''
				
				while (retryCount < maxRetries) {
					try {
						palletCode = generatePalletCode()
						const isUnique = await checkPalletCodeUniqueness(palletCode)
						
						if (isUnique) {
							return palletCode
						}
						
						retryCount++
						console.log(`托盘码 ${palletCode} 已存在，第 ${retryCount} 次重试...`)
					} catch (error) {
						console.error('生成唯一托盘码失败:', error)
						retryCount++
					}
				}
				
				throw new Error(`已尝试 ${maxRetries} 次生成托盘码，均与现有托盘码重复，请手动输入`)
			}

			const isOk = (isOk) => {
				if (!isOk) {
					let param = {
						listType: taskIm.listType + '_flowList',
						query02: taskIm.imNo
					}
					api.getFlowList(param).then(res => {
						flowList.value = []
						flowList.value = [{
								title: '请扫描载具码',
								status: 3,
								desc: ''
							}]
						activeShow.value = false
						placeholders.value = '请扫描载具码或电子标签'
						palletCodeStatus.value = 'generating'
						
						generateUniquePalletCode(10).then(palletCode => {
						stackNo.value = palletCode
						palletCodeStatus.value = 'generated'
						placeholders.value = '已生成托盘码，可直接使用或重新扫描'
						tip.success('已自动生成托盘码：' + palletCode + '，可直接使用')
					}).catch(error => {
						console.error('生成托盘码失败:', error)
						palletCodeStatus.value = 'failed'
						placeholders.value = '生成失败，请手动输入载具码或电子标签'
						tip.error(error.message || '生成托盘码失败，请手动输入')
						stackNo.value = ''
					})
					})
				} else {
					flowList.value = []
					flowList.value = [{
								title: '请先取临时电子标签',
								status: 3,
								desc: ''
							},
							{
								title: '请粘贴电子标签',
								status: 3,
								descs: '电子标签粘贴标准'
							},
							{
								title: '请扫描临时电子标签',
								status: 3
							}
						]
					activeShow.value = false
					placeholders.value = '请扫描电子标签'
					palletCodeStatus.value = 'rfid'
				}
				
				setTimeout(() => {
					firstInput.value = true
				}, 300)
				zaiju.value.close()
			}
			
			const getByGoodsNo = () => {
				getMaterialList1()
			}
			
			const getBinIsFull = () => {
				proxy.$http.get('/base/pdaGapi/getBinIsFull', {
					params: {
						imNo: taskIm.imNo
					}
				}).then(res => {
					if (res.data.success) {
						
					} else {
						popup.value.open();
					}
				})
			}
			
			const getBinIsFull1 = () => {
				proxy.$http.get('/base/pdaGapi/getBinIsFull1', {
					params: {
						taskNo: taskIm.imNo
					}
				}).then(res => {
					if (res.data.success) {
						disabledFlag.value = false
					} else {
						disabledFlag.value = false
						popup.value.open();
					}
				})
			}
			
			const goAbnormal = () => {
				console.log(objectNo, "异常单号")
				let item1 = JSON.stringify(objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			}
			
			// 输入框获取焦点时注册监听广播事件
			const registerBroa = () => {
				if (!wuliaoshuju.value) {
					tip.success('请先选择物料件号！')
				}
			}
			
			const registerBroa1 = () => {
				// Empty function
			}
			
			// 输入框失去焦点时注册监听广播事件
			const destroyBroa = (type) => {
				if (!wuliaoshuju.value) {
					tip.success('请先选择物料件号！')
					materialCode.value = ''
					return
				}
				if (!stackNo.value) {
					tip.success('请扫描载具码！')
					materialCode.value = ''
					return
				}
				let param;
				if (type == 'click') {
					param = {
						listType: taskIm.listType + '_info',
						// 任务单号
						query02: wuliaoshuju.value.taskNo
					}
				} else {
					if (!materialCode.value) {
						console.log("点击事件")
						tip.alert('物料号不能为空', 'error')
						return
					}
					param = {
						listType: taskIm.listType + '_infoBygoods',
						// 任务单号
						query02: taskIm.imNo,
						query03: materialCode.value
					}
				}
				getNumCheck(param);
			}
			
			const destroyBroa1 = () => {
				console.log(numArray.value, 'numArray')
				console.log(materialCode.value, '---materialCode')
				if (materialCode.value == '') {
					tip.success('请输入物料件号！')
					return
				}
				let found = false
				let newArray = []
				const materialCodeLowerCase = materialCode.value.toLowerCase();
				numArray.value.forEach((item, index) => {
					const itemNameLowerCase = item.name.toLowerCase();
					if (itemNameLowerCase === materialCodeLowerCase) {
						newArray.push(item)
						numArray.value = newArray
						goCheck('click', item, 0)
						found = true;
					}
				})
				if (!found) {
					tip.success('此任务没有该物料件号！')
				}
				materialCode.value = ''
			}
			
			const getScanId = (id, newRssi) => {
				if (id) {
					console.log(id, '监听事件')
					pickRfid(id)
				}
			}
			
			const pickRfid = (id) => {
				let preAll = proxy.$store.getters.rfidPre
				let flag = true
				outer: for (let name in preAll) {
					let arr = name.split(',')
					for (let i = 0; i < arr.length; i++) {
						let item = arr[i]
						let pre = id.substring(0, item.length)
						if (item.indexOf(pre) != -1) {
							flag = false
							console.log(pre, 'pre')
							if (preAll[name] == 'TP') {
								index.value = 0
								stackNo.value = id
								console.log(item, '托盘码')
								break outer
							} else if (preAll[name] == 'SJ') {
								stackNo.value = id
								break outer
							} else if (preAll[name] == 'KW') {
								break outer
							}
						} else {
							console.log(name, item, '前缀')
						}
					}
				}
				if (flag) {
					materialCode.value = id
					console.log(id, '商品码')
				}
			}
			
			const changeFlowStatus = debounce(function(index) {
				flowList.value[index].status = 1
				flowList.value[index + 1].status = 2

				flowList.value[index].desc = index == 0 ? stackNo.value : index == 1 ? materialCode.value : flowList.value[index].desc
			}, 1000)
			
			const handlePalletCodeError = (errorMessage) => {
				stackNo.value = ''
				if (palletCodeStatus.value === 'generated') {
					palletCodeStatus.value = 'failed'
					placeholders.value = '生成失败，请手动输入载具码或电子标签'
				}
				tip.error(errorMessage)
			}

			const checkByStackNo = debounce(function() {
				if (!stackNo.value) {
					return
				}

				const param = {
					params: {
						stackNo: stackNo.value,
						imNo: taskIm.imNo
					}
				}

				const validatePalletCode = async () => {
					try {
						const basicCheckRes = await api.checkByStackNoOrSave(param)
						if (!basicCheckRes.data.success) {
							throw new Error(basicCheckRes.data.message || '无效的托盘码')
						}

						const uniquenessCheckRes = await api.checkByStackNoRepetition({
							params: {
								stackNo: stackNo.value,
								imSite: taskIm.imSite
							}
						})

						if (!uniquenessCheckRes.data.success) {
							throw new Error(uniquenessCheckRes.data.message || '该托盘码已存在或不可用')
						}

						console.log('托盘码验证通过:', stackNo.value)
						if (palletCodeStatus.value === 'generated') {
							tip.success('托盘码验证通过，可以使用')
						}
					} catch (error) {
						console.error('托盘码验证失败:', error)
						const errorMessage = error.message || '托盘码验证失败，请检查网络连接后重试'
						handlePalletCodeError(errorMessage)
					}
				}

				validatePalletCode()
			}, 2000)
			
			const clickChangeFlowStatus = (index) => {
				console.log('改变')
				flowList.value[index].status = 1
				flowList.value[index + 1].status = 2

				flowList.value[index].desc = index == 0 ? stackNo.value : index == 1 ? materialCode.value : flowList.value[index].desc
			}
			
			const getScanId1 = (id, newRssi) => {
				if (id) {
					if (!stackNo.value) {
						tip.alert('请先扫描托盘码！', 'error')
						return
					}
					console.log(id, '监听事件')
					materialCode.value = id
					clearTimeout(clearSetTimeOut.value);
					clearSetTimeOut.value = setTimeout(goCheck, 1000)
				}
			}
			
			const getScanId2 = (id, newRssi) => {
				if (id) {
					console.log(id, '监听事件')
					stackNo.value = id
				}
			}
			
			const getMaterialList = () => {
				let param = {
					params: {
						listType: taskIm.listType + '_list',
						query02: taskIm.imNo
					},
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						numArray.value = []
						let array = res.data.result.records
						if (array && array.length > 0) {
							for (let i = 0; i < array.length; i++) {
								let info = array[i]
								let item = {
									taskNo: info.query01,
									imNo: taskIm.imNo,
									imSite: taskIm.imSite,
									listType: taskIm.listType,
									taskNum: info.query02,
									// 此处数量为欠收数量
									num: (info.query02 * 1 - info.query03 * 1).toString(),
									// num: info.query03,
									unit: info.query04,
									isYueku: info.query12,
									materialName: info.query05,
									batchNo: info.query06,
									// materialCode: info.query07,
									name: info.query07,
									isSongjian: info.query08,
									songjianNum: info.query09,
									songjianBl: info.query10,
									mianjianType: info.query11
								}
							numArray.value.push(item)
							}
						} else {
							tip.success("任务完成")
							setTimeout(function() {
								uni.navigateTo({
									url: '/pages/index/index'
								})
							}, 1500)
						}
					}
				})
			}
			
			const getMaterialList1 = () => {
				let param = {
					params: {
						listType: taskIm.listType + '_list',
						query02: taskIm.imNo,
						query03: materialCode.value
					},
				}
				api.getAction(param).then(res => {
					if (res.data.success) {
						numArray.value = []
						let array = res.data.result.records
						if (array && array.length > 0) {
							for (let i = 0; i < array.length; i++) {
								let info = array[i]
								let item = {
									taskNo: info.query01,
									imNo: taskIm.imNo,
									imSite: taskIm.imSite,
									listType: taskIm.listType,
									taskNum: info.query02,
									// 此处数量为欠收数量
									num: (info.query02 * 1 - info.query03 * 1).toString(),
									// num: info.query03,
									unit: info.query04,
									isYueku: info.query12,
									materialName: info.query05,
									batchNo: info.query06,
									// materialCode: info.query07,
									name: info.query07,
									isSongjian: info.query08,
									songjianNum: info.query09,
									songjianBl: info.query10,
									mianjianType: info.query11
								}
							numArray.value.push(item)
							}
						}
					}
				})
			}

			const goCheck = (type, item, index) => {
				console.log(item)
				if (!materialCode.value && type != 'click') {
					return
				}
				
				wuliaoshuju.value = item
				
				let param = {
					params: {
						taskNo: item.taskNo,
						imNo: item.imNo,
						materialCode: item.name
					}
				}
				
				api.checkSupplierTrayCode(param).then(res => {
					if (res.data.success) {
						if (res.data.result && res.data.result.hasSupplierTrayCode) {
							uni.showModal({
								title: '提示',
								content: '该物料存在供应商托盘码，请扫描供应商托盘码',
								showCancel: false,
								success: function(modalRes) {
									if (modalRes.confirm) {
										flowList.value = []
										flowList.value = [{
											title: '请扫描供应商托盘码',
											status: 3,
											desc: ''
										}]
										activeShow.value = false
										placeholders.value = '请扫描供应商托盘码'
										palletCodeStatus.value = 'supplier'
										
										setTimeout(() => {
											firstInput.value = true
										}, 300)
										
										const borderGoodsType1 = document.querySelector('.border-goods-type1')
										const btnList = borderGoodsType1.querySelectorAll('.goods-type')
										btnList.forEach(btnItem => {
											btnItem.querySelectorAll('uni-button')[0].style.backgroundColor = ''
										})
										const activeBtn = btnList[index]
										activeBtn.querySelectorAll('uni-button')[0].style.backgroundColor = '#67C23A'
									}
								}
							})
						} else {
							zaiju.value.open()
							const borderGoodsType1 = document.querySelector('.border-goods-type1')
							const btnList = borderGoodsType1.querySelectorAll('.goods-type')
							btnList.forEach(btnItem => {
								btnItem.querySelectorAll('uni-button')[0].style.backgroundColor = ''
							})
							const activeBtn = btnList[index]
							activeBtn.querySelectorAll('uni-button')[0].style.backgroundColor = '#67C23A'
						}
					} else {
						tip.error(res.data.message || '检查供应商托盘码失败')
						zaiju.value.open()
						const borderGoodsType1 = document.querySelector('.border-goods-type1')
						const btnList = borderGoodsType1.querySelectorAll('.goods-type')
						btnList.forEach(btnItem => {
							btnItem.querySelectorAll('uni-button')[0].style.backgroundColor = ''
						})
						const activeBtn = btnList[index]
						activeBtn.querySelectorAll('uni-button')[0].style.backgroundColor = '#67C23A'
					}
				}).catch(err => {
					console.error('检查供应商托盘码失败:', err)
					tip.error('检查供应商托盘码失败，请重试')
					zaiju.value.open()
					const borderGoodsType1 = document.querySelector('.border-goods-type1')
					const btnList = borderGoodsType1.querySelectorAll('.goods-type')
					btnList.forEach(btnItem => {
						btnItem.querySelectorAll('uni-button')[0].style.backgroundColor = ''
					})
					const activeBtn = btnList[index]
					activeBtn.querySelectorAll('uni-button')[0].style.backgroundColor = '#67C23A'
				})
			}
			
			const goCheck1 = debounce(function(type, item, index) {
				goCheck(type, item, index)
			}, 500)
			
			const getNumCheck = (param) => {
				api.getAction({
					params: param
				}).then(res => {
					if (res.data.success) {
						let array = res.data.result.records
						if (array && array.length > 0) {
							taskItem.taskNo = array[0].query01
							taskItem.imNo = array[0].query02
							taskItem.imSite = array[0].query03
							taskItem.listType = array[0].query04
							taskItem.taskNum = array[0].query05
							taskItem.batchNo = array[0].query06
							taskItem.name = array[0].query07
							taskItem.materialCode = array[0].query08
							taskItem.num = array[0].query09
							taskItem.shNum = array[0].query10
							taskItem.isSongjian = array[0].query11
							taskItem.songjianNum = array[0].query12
							taskItem.songjianBl = array[0].query13
							taskItem.mianjianType = array[0].query14
							taskItem.lineItemNo = array[0].query15
							taskItem.linkType = array[0].query16
							taskItem.imBatchNo = array[0].query17
							taskItem.operUser = array[0].query18
							taskItem.unit = array[0].query19
							taskItem.stackNo = stackNo.value
							taskItem.ysjNum = taskItem.num

							if (taskItem.mianjianType != 'mianjian') {
								if (taskItem.mianjianType == 'quanjian') {
									taskItem.songjianNum = taskItem.taskNum
									taskItem.sjNum = taskItem.taskNum
								}
								if ((taskItem.songjianNum > 0) && (taskItem.songjianNum - taskItem.num) > 0) {
									taskItem.sjNum = taskItem.songjianNum
									taskItem.shNum = taskItem.songjianNum - taskItem.num
								} else if ((taskItem.songjianBl > 0) && (taskItem.songjianBl - taskItem.num) > 0) {
									taskItem.sjNum = taskItem.songjianBl
									taskItem.shNum = taskItem.songjianBl - taskItem.num
								} else {
									taskItem.sjNum = taskItem.songjianNum > 0 ? taskItem.songjianNum : taskItem.songjianBl
									taskItem.ysjNum = taskItem.songjianNum > 0 ? taskItem.songjianNum : taskItem.songjianBl
								}
							}
							taskItem.ysjNum = new Number(taskItem.ysjNum).toFixed(0)

							let item = JSON.stringify(taskItem)
							uni.$off('scan') // 离开页面前清除监听器
							let flowList1 = JSON.stringify(flowList.value)
							uni.navigateTo({
								url: '/pages/taskgroup/receive/secstep?taskItem=' + item + '&listType=' +
									taskIm.listType + '&flowList=' + flowList1
							})
						} else {
							disabledFlag.value = false
							tip.alert("未找到该物料", 'error');
						}
					} else {
						disabledFlag.value = false
						tip.alert(res.data.message, 'error');
					}

				})
			}
			
			const naruFulfil = () => {
				if (!stackNo.value) {
					tip.alert('请先扫描托盘码！', 'error')
					return
				}
				confirmStatus1.value = true
				let param = {
					listType: taskIm.listType + '_fulfil',
					query01: taskIm.imNo,
					query02: stackNo.value,
					query03: uni.getStorageSync('taskNo')
				};
				api.postAction(param).then(res => {
					if (res.data.success) {
						confirmStatus.value = false
						confirmStatus1.value = false
						stackNo.value = ''
						uni.showToast({
							title: '已通知下一操作人员',
							icon: 'none'
						})
						uni.removeStorageSync('taskNo')
						if (!numArray.value || numArray.value.length == 0) {
							uni.navigateBack(1)
						}
					} else {
						confirmStatus1.value = false
						uni.showToast({
							title: res.data.message,
							icon: 'none'
						})
					}
				})
			}
			
			// Show input tip
			const showInputTip = (tipText) => {
				tip.success(tipText)
			}
			
			// Lifecycle hooks
			onLoad(option) {
				taskIm.imNo = option.imNo
				taskIm.imSite = option.imSite
				taskIm.listType = uni.getStorageSync(TASK_TYPE)

				objectNo.linkNo = taskIm.imNo
				objectNo.linkType = taskIm.listType
				objectNo.lineItemNo = taskIm.lineItemNo
				objectNo.taskType = taskIm.listType
				console.log(taskIm.imNo, '99900')
			}
			
			onShow(option) {
				activeShow.value = true
				flowList.value = []
				flowList.value.push({
					title: '请在下方框内选择物料件号',
					status: 2
				})
				if (proxy.$store.getters.onShowFlag) {
					uni.$off('scan')
					uni.$off('materialChange')
					uni.$off('binChange')
					uni.$off('binIsFull')
					uni.$on('scan', function(data) {
						getScanId(data.code)
					})
					stackNo.value = ''
					getMaterialList()
					getBinIsFull1()
				}
			}
			
			onHide() {
				uni.$off('scan')
				uni.$off('materialChange')
				uni.$off('binChange')
				uni.$off('binIsFull')
				if (timer2) {
					clearTimeout(timer2)
					timer2 = null
				}
				wuliaoshuju.value = ''
				firstInput.value = false
			}
			
			const onNavigationBarButtonTap = () => {
				goAbnormal()
			}
			
			return {
				disabledFlag,
				numArray,
				materialCode,
				stackNo,
				item,
				taskIm,
				taskItem,
				clearSetTimeOut,
				flowList,
				index,
				confirmStatus,
				confirmStatus1,
				status,
				objectNo,
				disableFlag,
				wuliaoshuju,
				firstInput,
				materialCodeInput,
				activeShow,
				recordFlowList,
				placeholders,
				palletCodeStatus,
				popup,
				zaiju,
				isOk,
				getByGoodsNo,
				getBinIsFull,
				getBinIsFull1,
				goAbnormal,
				registerBroa,
				registerBroa1,
				destroyBroa,
				destroyBroa1,
				getScanId,
				pickRfid,
				changeFlowStatus,
				checkByStackNo,
				clickChangeFlowStatus,
				getScanId1,
				getScanId2,
				getMaterialList,
				getMaterialList1,
				goCheck,
				goCheck1,
				getNumCheck,
				naruFulfil,
				onNavigationBarButtonTap,
				showInputTip
			}
		}
	})
</script>

<style lang="less" scoped>
	.border-goods-type1 {
		width: 695rpx;
		height: 500rpx;
		display: flex;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
		padding-left: 330rpx;
		overflow-y: auto;
		flex-wrap: wrap;
		justify-content: space-between;
	}

	.task-location1 {
		width: 695rpx;
		height: 338rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		line-height: 338rpx;
		justify-content: center;
		text-align: center;
		font-size: 40rpx;
		margin-top: 20rpx;
	}

	.footer-box1 {
		display: flex;
		border-top: 1px solid rgba(187, 187, 187, 100);
		font-size: 32rpx;
		line-height: 112rpx;
		text-align: center;
	}

	.orange {
		width: 172.5rpx;
		color: rgba(255, 154, 59, 100);
		border-right: 1px solid rgba(187, 187, 187, 100);
	}

	.red {
		width: 172.5rpx;
		color: rgba(255, 50, 50, 100);
		border-right: 1px solid rgba(187, 187, 187, 100);
	}

	.blue {
		width: 172.5rpx;
		color: rgba(71, 136, 239, 100);
	}

	.green {
		width: 172.5rpx;
		color: #67C23A;
		border-right: 1px solid rgba(187, 187, 187, 100);
	}

	.input-RFID {
		margin-top: 30rpx;
		display: flex;

		.input-with-info {
			display: flex;
			align-items: center;
			position: relative;
			input {
				font-size: 28rpx;
				width: 230rpx;
				height: 74rpx;
				border: 1px solid rgba(187, 187, 187, 100);
			}
			.info-tooltip {
				margin-left: 10rpx;
				font-size: 24rpx;
				color: #4A90E2;
				cursor: pointer;
				position: relative;
				&:hover {
					color: #357ABD;
				}
			}
		}

		button {
			width: 240rpx;
			line-height: 74rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			margin-left: 30rpx;
		}
	}

	.border-desc {
		width: 232rpx;
		height: 112rpx;
		border-top: 1px solid rgba(187, 187, 187, 100);
	}

	.check-tip-box {
		width: 574rpx;
		height: 448rpx;
		background-color: #FFFFFF;
		padding-top: 20rpx;
		border-radius: 20rpx;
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
			height: 94rpx;
			color: #FFFFFF;
			font-size: 40rpx;
			border-radius: 20rpx;
		}
	}

	.yes {
		background-color: rgba(255, 0, 0, 100);
	}

	.active {
		background-color: #67C23A;
		border: red 1px solid;
	}

	.footBtn {
		display: flex;
		button {
			width: 30%;
		}
	}

	.footBtn button {
		background-color: #409EFF;
	}

	.tiptext {
		height: 100rpx;
		font-size: 50rpx;
		text-align: center;
	}

	.tiptext-tip-box {
		width: 574rpx;
		height: 224rpx;
		background-color: #FFFFFF;
		padding-top: 20rpx;
		border-radius: 20rpx;
	}

	.boders {
		margin: 10px 0;
		border: 1px solid #000;
	}
</style>