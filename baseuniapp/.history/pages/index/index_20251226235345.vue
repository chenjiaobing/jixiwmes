<template>
	<view class="uniuiHome" :style="$store.state.skin" v-if="SYSTEM != 'TY'">
		<view class="wmsComp" v-if="SYSTEM == 'RB'">
			<receive ref="receiveRef" v-if="tabbarIndex == 0" />
			<center v-if="tabbarIndex == 1" />
		</view>
		<view class="wmsComp" v-if="SYSTEM == 'BDT'">
			<newProHome  ref="newProHomeRef"  v-if="tabbarIndex == 0" />
			<linkman :mesList="mesList" :mesListT="mesListT" @dispose="dispose" v-if="tabbarIndex == 1" />
			<message v-if="tabbarIndex == 2" />
			<mine v-if="tabbarIndex == 3" />
		</view>
		<view class="wmsComp" v-if="SYSTEM == 'SXMD'">
			<SXHome  ref="sxHomeRef"  v-if="tabbarIndex == 0" />
			<mine v-if="tabbarIndex == 1" />
		</view>
		
		<view class="wmsComp2" v-if="SYSTEM == 'SXMDPB'">
			<PBHome  ref="pbHomeRef" />
		</view>
		
		<view class="wmsComp" v-if="SYSTEM == 'TYQT'">
			<TYQThome  ref="tyqtHomeRef"  v-if="tabbarIndex == 0"/>
			<mine v-if="tabbarIndex == 1" />
		</view>
		<view class="tabbar" v-if="showInFrame == 2 && tabbar.length != 0">
			<view v-for="item,index in tabbar"
				:class="['item',tabbarIndex == index?'pitchOn':'']" @click="tabbarSwitch(item,index)">
				<image v-if="item.iconPath" :src="tabbarIndex == index?item.selectedIconPath:item.iconPath" mode="">
				</image>
				<text v-else :class="['iconfont',item.iconType,'']" />
				<view>{{item.title}}</view>
			</view>
		</view>
		<view class="posis" v-if="SYSTEM != 'SXMDPB'"></view>
		<Ywatermark></Ywatermark>
	</view>
	<!-- 通用首页 -->
	<view class="uniuiHome2" v-else> 
		<TYhome />
	</view>
</template>

<script>
	import { defineComponent, ref, computed, onMounted, onLoad, onShow, watch } from 'vue'
	import { useStore } from 'vuex'
	import receive from '@/pages/taskgroup/receive/index.vue' // 睿博首页
	import center from '@/pages/taskgroup/my/center.vue' // 睿博我的
	import newProHome from '@/pages/newPro/newProHome/newProHome.vue' // 八达通首页
	import SXHome from '@/pages/SXMD/SXHome/SXHome.vue' // 松下马达首页
	import PBHome from '@/pages/SXMD/PBHome/PBHome.vue' // 松下马达首页
	import mine from '@/pages/newPro/mine/mine.vue' // 八达通我的
	import linkman from '@/pages/newPro/linkman/linkman.vue' // 八达通通讯录
	import message from '@/pages/newPro/message/message.vue' // 八达通消息
	import PinyinUtils from '@/utils/utils.js'
	import TYhome from '@/pages/home/TYhome.vue'
	import TYQThome from '@/pages/home/TYQThome.vue'
	
	import mySocket from '@/common/js-sdk/socket/socket.js'
	import { createAlarm } from "@/utils/nativeMsg.js";
	import {setCurrentDeviceAction} from "@/components/scanTY.js";
	
	export default defineComponent({
		components: {
			receive,
			center,
			newProHome,
			mine,
			message,
			linkman,
			TYhome,
			SXHome,
			PBHome,
			TYQThome
		},
		setup() {
			const store = useStore()
			const appContext = getApp()._context
			const SYSTEM = appContext.config.globalProperties.SYSTEM
			
			// 响应式数据
			const showInFrame = ref(2)
			const params = ref('')
			const mesList = ref([])
			const mesListT = ref([])
			const tabbarIndex = ref(0)
			let alarmMsgInstance = null
			
			// 组件引用
			const receiveRef = ref(null)
			const newProHomeRef = ref(null)
			const sxHomeRef = ref(null)
			const pbHomeRef = ref(null)
			const tyqtHomeRef = ref(null)
			
			// 导航栏配置
			const RBtabbar = [
				{
					iconType: 'icon-renwu',
					title: '任务'
				},
				{
					iconType: 'icon-wode',
					title: '我的'
				}
			]
			
			const BDTtabbar = [{
					iconType: 'icon-shouye',
					title: '首页'
				},
				{
					iconType: 'icon-tongxunlu',
					title: '通讯录'
				},
				{
					iconType: 'icon-xiaoxi',
					title: '消息'
				},
				{
					iconType: 'icon-wode',
					title: '我的'
				}
			]
			
			const SXMDtabbar = [{
					iconType: 'icon-shouye',
					title: '首页'
				},
				{
					iconType: 'icon-wode',
					title: '我的'
				}
			]
			
			const TYQTtabbar = [{
					iconType: 'icon-shouye',
					title: '首页'
				},
				{
					iconType: 'icon-wode',
					title: '我的'
				}
			]
			
			// 计算属性
			const tabbar = computed(() => {
				if(SYSTEM == 'RB'){
					return RBtabbar
				}else if(SYSTEM == 'BDT'){
					return BDTtabbar
				}else if(SYSTEM == 'SXMD'){
					return SXMDtabbar
				}else if(SYSTEM == 'TYQT'){
					return TYQTtabbar
				}else{
					return []
				}
			})
			
			// 监听
			watch(showInFrame, (newVal) => {
				console.log('-1230213sdksck')
			})
			
			// 方法
			const getDictItems = (e) => {
				appContext.config.globalProperties.$http.get('/sys/dict/getDictItems/' + e).then(res => {
					if (res.data.result.length > 0) {
						let arr = []
						res.data.result.map(item => {
							arr.push({
								deviceBrand: item.value.split('-')[1],
								action: item.text,
								stringExtra: item.value.split('-')[0],
							})
						})
						setCurrentDeviceAction(arr)
					}
				})
			}
			
			const initSocket = () => {
				mySocket.init('websocket', (e) => {
					console.log("e: " + e)
				})
				mySocket.acceptMessage = function(res) {
					if(res.cmd == "topic") {
						loadmsg(res, '系统通知')
					} else if(res.cmd == "user") {
						loadmsg(res, '消息通知')
					} else if(res.cmd == 'email') {
					}
					getNewsCount()
				}
			}
			
			const loadmsg = (e) => {
				let data = {
					params: {
						anntId: e.msgId
					}
				}
				let readUrl = '/sys/sysAnnouncementSend/getMyAnnouncementSend'
				appContext.config.globalProperties.$http.get(readUrl, data).then(res => {
					if(res.data.result.records.length != 0) {
						let obj = res.data.result.records[0]
						store.commit("SET_NEWS_STR", obj.msgAbstract)
						if(res.data.result.records[0].readFlag != 0) return
						if(obj.msgCategory == 1) {
							obj.warningTypeStr = '通知公告'
						} else if(obj.msgCategory == 2) {
							obj.warningTypeStr = '通知公告'
						} else {
							obj.warningTypeStr = '消息'
						}
						obj.description = obj.msgAbstract
						obj.projectName = obj.titile
						showAlarmMsg(obj)
					}
				})
			}
			
			const getNewsCount = () => {
				appContext.config.globalProperties.$http.get("/sys/annountCement/listByUser").then(res => {
					let count = res.data.result.anntMsgTotal + res.data.result.sysMsgTotal
					store.commit("SET_NEWS_COUNT", count)
				})
			}
			
			const showAlarmMsg = (item) => {
				// #ifdef APP-PLUS
				if (alarmMsgInstance && alarmMsgInstance.getStatus() === "active") {
					let _oldIns = alarmMsgInstance
					alarmMsgInstance = null
					setTimeout(() => {
						_oldIns.hide()
					}, 300)
				}
				// 创建一个新的弹窗（新的会覆盖在旧的上面）
				alarmMsgInstance = createAlarm(item, res => {
					// 这里是点击或者滑动的回调 type 点击是click,滑动是move
					const { type, result } = res
					if (type === "move") return
					if(result.readFlag == '0') {
						let readUrl = '/sys/sysAnnouncementSend/editByAnntIdAndUserId'
						appContext.config.globalProperties.$http.put(readUrl, { anntId: result.anntId }).then(() => {})						
					}
					uni.navigateTo({
						url: '/pages/newPro/message/mesDet?item=' + JSON.stringify(result) 
					})
				})
				// #endif
			}
			
			const clearTabber = () => {
				// #ifdef APP-PLUS
				plus.globalEvent.addEventListener('message', handleMessage)
				// #endif
				// #ifdef H5
				window.addEventListener('message', handleMessage) 	
				// #endif
			}
			
			const handleMessage = (event) => {
				if(event.data.params == 'open') {
					showInFrame.value = 1
					uni.setStorageSync('show', 1)
				}
				console.log(event.data, 'event')
			}
			
			const tabbarSwitch = (item, index) => {
				if(tabbarIndex.value != index) {
					tabbarIndex.value = index
				}
			}
			
			const refreshRbIndex = () => {
				if(receiveRef.value) {
					receiveRef.value.onshowIndex()
				}
			}
			
			const taskNum = () => {
				if(newProHomeRef.value) {
					newProHomeRef.value.getTaskNum()
				}
			}
			
			const getLinkman = () => {
				let params = {
					params: {
						pageNo: 1,
						pageSize: 4000
					}
				}
				appContext.config.globalProperties.$http.get('/sys/user/list', params).then(res => {
					dispose(res.data.result.records)
					mesList.value = res.data.result.records
				})
			}
			
			const dispose = (arr) => {
				let EARR = []
				PinyinUtils.EARR.map((v, i) => {
					let arr3 = []
					arr.map((item, index) => {
						let str = item.realname
						let a = str[0] ? str[0] : ''
						if (!/^[A-Za-z]+$/.test(a)) {
							a = PinyinUtils.chineseToPinYinFirst(item.realname)[0]
						}
						if (v.title == a.toUpperCase()) {
							arr3.push(item)
						}
					})
					if (arr3.length > 0) {
						EARR.push({
							title: v.title,
							list: arr3
						})
					}
				})
				mesListT.value = EARR
			}
			
			// 生命周期
			onMounted(() => {
				
			})
			
			onLoad(() => {
				// #ifndef H5
				getDictItems('PDAActionData')
				// #endif
				if(SYSTEM == 'RB' || SYSTEM == 'BDT') {
					getLinkman()
				}
				// initSocket()
			})
			
			onShow(() => {
				if(store.getters.onShowFlag && SYSTEM == 'RB') {
					refreshRbIndex() 
					const route = getCurrentPages().slice(-1)[0].route
					const routeParams = getCurrentPages().slice(-1)[0].options
					if(routeParams && routeParams.query) {
						let option1 = JSON.parse(decodeURIComponent(routeParams.query))
						if(option1.tabbarIndex) {
							tabbarIndex.value = option1.tabbarIndex
						}
					}
				}
				if(store.getters.onShowFlag && SYSTEM == 'BDT') {
					taskNum()
				}
				if(uni.getStorageSync('show')) {
					showInFrame.value = uni.getStorageSync('show')
				}
				// getNewsCount()
			})
			
			return {
				showInFrame,
				params,
				mesList,
				mesListT,
				tabbarIndex,
				tabbar,
				tabbarSwitch,
				SYSTEM,
				receiveRef,
				newProHomeRef,
				sxHomeRef,
				pbHomeRef,
				tyqtHomeRef
			}
		}
	})
</script>

<style lang="less" scoped>
	.uniuiHome2{
		width: 100%;
		height: 100vh;
		overflow: hidden;
	}
	.uniuiHome {
		width: 100%;
		height: 100vh;
		display: flex;
		align-items: center;
		flex-direction: column;

		.wmsComp {
			width: 100%;
			flex: 1;
			overflow: auto;
		}
		.wmsComp2 {
			width: 100%;
			flex: 1;
			overflow: hidden;
		}

		.tabbar {
			width: 100%;
			height: 100rpx;
			display: flex;
			align-items: center;
			justify-content: space-around;
			color: #333;
			background-color: #fff;
			position: fixed;
			bottom: 0;
			left: 0;

			.iconfont {
				font-size: 40rpx;
			}

			.item {
				display: flex;
				justify-content: center;
				align-items: center;
				flex-direction: column;
			}

			.pitchOn {
				color: var(--primary-color);
			}

			image {
				width: 45rpx;
				height: 45rpx;
			}
		}

		.posis {
			width: 100%;
			height: 100rpx;
		}
	}
</style>
