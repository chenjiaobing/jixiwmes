<!-- <template>
	<view class="" style="position: absolute;z-index: -10000;top: -100rpx;opacity: 0;">
		<input  type="text" @input="scanInput"  inputmode='none' :focus="focusState" @focus="GetFocus"  @blur="GetBlur" v-model="scanCode"  />
	</view>
</template>

<script>
	export default {
		data() {
			return {
				scanCode: '',
				focusState:false,
			}
		},
		created: function(option) {
			let that = this
			plus.key.addEventListener('keydown', event => {
				if(event.keyCode != 24 || event.keyCode != 25){
					that.GetFocus()
				}
			});
		},
		methods: {
			scanInput(){
				let that = this
				let str = that.scanCode
				that.$nextTick(function(){
					that.scanCode = ''
				})
				if(str){
					that.$emit('getScanId', str)
				}
			},
			GetBlur(){
				this.focusState = false
			},
			GetFocus(){
				this.focusState = true
				uni.hideKeyboard();//隐藏软键盘
				uni.hideKeyboard();//隐藏软键盘
				uni.hideKeyboard();//隐藏软键盘
			},
		}
	}
</script> -->




<template>
	<view></view>
</template>

<script>
import { USER_INFO } from "@/common/util/constants"
import { getRoute } from '@/common/util/tools.js';
import { RFID_SCAN,RFID_TYPE } from "@/common/util/constants"
import tip from '@/common/util/tip.js';
import {
	debounce
} from '@/common/util/tools.js';
import { defineComponent, ref, onMounted, onUnmounted, onCreated, getCurrentInstance, useStore } from 'vue'

var main, receiver, filter;
var _codeQueryTag = false;
	export default defineComponent({
	setup() {
		const instance = getCurrentInstance()
		const globalProperties = instance.appContext.config.globalProperties
		const store = useStore()
		
		// 响应式数据
		const scanCode = ref('')
		const routePath = ref('')
		const rfidScan = ref(uni.getStorageSync(RFID_SCAN))
		const rfidType = ref('')
		const scanArr = ref([])
		
		// 生命周期钩子
		onMounted(() => {
			//#ifdef APP-PLUS
			initScan()
			startScan()
			//#endif
			getScanType()
		})
		
		onUnmounted(() => {
			//#ifdef APP-PLUS
			stopScan()
			//#endif
		})
		
		// 方法
		const initScan = () => {
			let _this = instance.proxy
			main = plus.android.runtimeMainActivity()
			console.log(main,'监听1')
			var IntentFilter = plus.android.importClass('android.content.IntentFilter')
			filter = new IntentFilter()
			//下面的addAction内改为自己的广播动作
			// filter.addAction("com.android.serial.BARCODEPORT_RECEIVEDDATA_ACTION")
			// filter.addAction("android.intent.ACTION_DECODE_DATA")
			filter.addAction('com.ubx.scan.rfid')
			// filter.addAction("android.rfid.epccode")
			// filter.addAction("nlscan.action.SCANNER_RESULT")
			receiver = plus.android.implements('io.dcloud.feature.internal.reflect.BroadcastReceiver', {
				onReceive: function(context, intent) {
					plus.android.importClass(intent)
					//下面的getStringExtra内改为自己的广播标签
					// let code = intent.getStringExtra("value")
					let code = intent.getExtra('rfid_data')
					
					// let code = intent.getStringExtra("SCAN_BARCODE1")
					queryCode(code)
				}
			})
		}
		
		const getScanType = () => {
			routePath.value = getRoute()
		}
		
		const startScan = () => {
			main.registerReceiver(receiver, filter)
		}
		
		const stopScan = () => {
			main.unregisterReceiver(receiver)
		}
		
		const queryCode = (code) => {
			if (_codeQueryTag) return false
			_codeQueryTag = true
			setTimeout(function() {
				_codeQueryTag = false
			}, 150)
			code = code.split(/[\t\r\f\n\s]*/g).join('')
			var id = code
			var rssi = '0'
			var ant = ''
			
			globalProperties.$http.post('/busi/busiScanLog/addScan', {
					macId: uni.getStorageSync(USER_INFO).workNo,
					markNo: id,
					readNum:1,
					attr2: routePath.value
				}).then(res => {
				if (res.data.success) {
					console.log(res, '数据')
				} else {
				}
			})
			
			if(code.indexOf(',') != -1){
				let arr = code.split(',')
				id = arr[0]
				rssi = arr[1]
				ant = arr[2]
				
				let item = {
					code: id,
					rssi: rssi,
					ant: ant
				}
				pickRfid(item)
				filterMinRssi()
			}else{
				let item = {
					code: id
				}
				pickRfid(item)
				filterMin()
			}
		}
		
		const pickRfid = (obj) => {
			rfidType.value = store.getters.rfidType
			if (process.env.NODE_ENV == 'development') {
				tip.error(rfidType.value)  // 开发环境
			}
			var id = obj.code
			let preAll = store.getters.rfidPre
			outer:for(let name in preAll){
				let arr = name.split(',')
				for(let i = 0; i < arr.length; i++){
					let item = arr[i]
					let pre = id.substring(0,item.length)
					if(item.indexOf(pre) != -1){
						if(preAll[name] == 'TP' && (rfidType.value.indexOf('TP') != -1 || !rfidType.value)){
							scanArr.value.push(obj)
							break outer
						}else if(preAll[name] == 'SJ' && (rfidType.value.indexOf('SJ') != -1 || !rfidType.value)){
							scanArr.value.push(obj)
							break outer
						}else if(preAll[name] == 'KW' && (rfidType.value.indexOf('KW') != -1 || !rfidType.value)){
							scanArr.value.push(obj)
							break outer
						}else if(preAll[name] == 'WL' && (rfidType.value.indexOf('WL') != -1 || !rfidType.value)){
							scanArr.value.push(obj)
							break outer
						}else if(preAll[name] == 'QT' && (rfidType.value.indexOf('QT') != -1 || !rfidType.value)){
							scanArr.value.push(obj)
							break outer
						}
					}
				}
			}
		}
		
		const filterMinRssi = debounce(function(){
			let item 
			let rssi
			for(item of scanArr.value){
				if(!rssi || rssi > item.rssi){
					rssi = item.rssi
					item = item
				}
			}
			
			scanArr.value = []
			uni.$emit('scan', item)
		},1000)
		
		const filterMin = () => {
			let item = scanArr.value[0]
			scanArr.value = []
			uni.$emit('scan', item)
		}
		
		return {
			scanCode,
			routePath,
			rfidScan,
			rfidType,
			scanArr
		}
	}
})
</script>