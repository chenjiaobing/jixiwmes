<template>
	<view class="zai-box" @click="status = false">
		<view class="language-choose" @click.stop="status = (status ? false : true)">
			<view class="locale-setting">{{$t(lang)}}</view>
			<view class="img-size">
				<image src="../../static/littlearrowdown.png" mode=""></image>
			</view>
		</view>
		<view class="locale-list" v-if="status">
			<view class="locale-item" v-for="(item, index) in locales" :key="index" @click="onLocaleChange(item)">
				<text class="text">{{item.text}}</text>
				<text class="icon-check" v-if="item.code == applicationLocale"></text>
			</view>
		</view>


		<scroll-view scroll-y class="page">
			<view class="text-center" :style="[{animation: 'show ' + 0.4+ 's 1'}]">
				<image src="../../static/icon-login.png" mode='aspectFit' class="zai-logo " @click="goUpdate()">
				</image>
				<!-- <view class="zai-title text-shadow ">WMS睿博</view> -->
			</view>
			<view class="box padding-lr-xl login-paddingtop" :style="[{animation: 'show ' + 0.6+ 's 1'}]">
				<block v-if="loginWay==1">
					<view class="cu-form-group margin-top  shadow-warp" :class="[shape=='round'?'round':'']">
						<view class="title"><text class="cuIcon-people margin-right-xs"></text>{{$t('login.account')}}
						</view>
						<input :placeholder="$t('login.account-placeholder')" name="input" v-model="userName"></input>
					</view>
					<view class="cu-form-group margin-top shadow-warp" :class="[shape=='round'?'round':'']">
						<view class="title"><text class="cuIcon-lock margin-right-xs"></text>{{$t('login.password')}}
						</view>
						<input class="uni-input" :placeholder="$t('login.password-placeholder')"
							:password="!showPassword" v-model="password" />
						<view class="action text-lg">
							<text :class="[showPassword ? 'cuIcon-attention' : 'cuIcon-attentionforbid']"
								@click="changePassword"></text>
						</view>
					</view>
					<view class="Checkradio" @click="isCheck = !isCheck">
						<radio color="#2DCF8C" :checked="isCheck" class="Checkradio_b"/>
						记住密码
					</view>
					<view class="padding text-center margin-top">
						<button class="cu-btn bg-blue lg margin-right shadow" :loading="loading"
							:class="[shape=='round'?'round':'']" @tap="ConfirmLogin"><text
								space="emsp">{{loading ? $t('login.confirming'): $t('login.confirm')}}</text>
						</button>
					</view>
				</block>
				<block v-else>
					<view class="cu-form-group margin-top  shadow-warp" :class="[shape=='round'?'round':'']">
						<view class="title"><text class="cuIcon-mobile margin-right-xs"></text>手机号:</view>
						<input placeholder="请输入手机号" type="number" maxlength="11" v-model="phoneNo"></input>
					</view>
					<view class="cu-form-group margin-top shadow-warp" :class="[shape=='round'?'round':'']">
						<view class="title"><text class="cuIcon-lock margin-right-xs"></text>验证码:</view>
						<input class="uni-input" placeholder="请输入验证码" v-model="smsCode" />
						<view class="action">
							<button class="cu-btn line-blue sm" :disabled="!isSendSMSEnable" @click="onSMSSend">
								{{ getSendBtnText }}</button>
						</view>
					</view>
					<view class="padding text-center margin-top">
						<button class="cu-btn bg-blue lg margin-right shadow" :loading="loading"
							:class="[shape=='round'?'round':'']" @tap="onSMSLogin"><text
								space="emsp">{{loading ? "登录中...":" 登录 "}}</text>
						</button>
						<button class="cu-btn line-blue lg margin-left shadow" :loading="loading"
							:class="[shape=='round'?'round':'']" @tap="loginWay=1">账户登录
						</button>
					</view>
				</block>

				<!-- #ifdef APP-PLUS -->
				<!-- 	<view class="padding flex flex-direction  text-center">
					当前版本:{{version}}
				</view> -->
				<!-- #endif -->

			</view>
		</scroll-view>

		<uni-popup type='center' animation maskClick ref="popupRef">
			<view class="show-box-bg wx-login-box">
				<view class="conten2">
					<radio-group @change="radioChange">
						<view style="flex: 1;overflow: auto;">
							<view class="titl">
								租户
							</view>
							<view class="body_item" v-for="(item,index) in TenantLsit" :key="index"
								@click="listClick(item.id)">
								<view class="radioBox">
									<radio color="#2DCF8C" :value="item.id + ''" :checked="index == radioCurrent" />
								</view>
								<view class="popup_text">
									{{item.name}}
								</view>
							</view>
						</view>
					</radio-group>
					<view class="btn-box">
						<view class="cancel" @tap="cancel()">
							取消登录
						</view>
						<view class="confirm" @tap="success()">
							确认
						</view>
					</view>
				</view>
			</view>
		</uni-popup>
		<SelectWhNo ref="selectWhNoRef" @checkVersion="checkVersion"></SelectWhNo>
		<!-- 登录加载弹窗 -->
		<view class="cu-load load-modal" v-if="loading">
			<view class="cuIcon-emojifill text-orange"></view>
			<!-- <image src="../../static/ruibo.png" mode="aspectFit" class="round"></image>-->
			<view class="gray-text">{{$t('login.confirming')}}</view>
		</view>
	</view>

  </template>

  <script>
  	import { defineComponent, ref, reactive, computed, onMounted, onUnmounted, onLoad } from 'vue'
  	import { useStore } from 'vuex'
  	import {
  		ACCESS_TOKEN,
  		USER_NAME,
  		USER_INFO
  	} from "@/common/util/constants"
  	import configService from '@/common/service/config.service.js';
	import SelectWhNo from "./SelectWhNo.vue"
  	export default defineComponent({
		components:{
			SelectWhNo
		},
  		setup() {
  			const store = useStore()
  			const appContext = getApp()._context
  			const globalProperties = appContext.config.globalProperties
  			const SYSTEM = globalProperties.SYSTEM
  			const $http = globalProperties.$http
  			const $tip = globalProperties.$tip
  			const $Router = globalProperties.$Router
  			const $i18n = globalProperties.$i18n
  			
  			// 响应式数据
  			const isCheck = ref(false)
  			const radioCurrent = ref(null)
  			const TenantLsit = ref([])
  			const dataFrom = ref({})
  			const lang = ref('locale.zh-Hans')
  			const shape = ref('') //round 圆形
  			const loading = ref(false)
  			const userName = ref('')
  			const password = ref('')
  			const phoneNo = ref('')
  			const smsCode = ref('')
  			const showPassword = ref(false) //是否显示明文
  			const loginWay = ref(1) //1: 账密，2：验证码
  			const smsCountDown = ref(0)
  			let smsCountInterval = null
  			const toggleDelay = ref(false)
  			const version = ref('')
  			const newVersion = ref('')
  			const systemLocale = ref('')
  			const applicationLocale = ref('')
  			const status = ref(false)
  			
  			// 组件引用
  			const popupRef = ref(null)
  			const selectWhNoRef = ref(null)
  			
  			// 初始化
  			onLoad(() => {
  				// #ifdef APP-PLUS
  				plus.runtime.getProperty(plus.runtime.appid, function(wgtinfo) {
  					version.value = wgtinfo.version
  				});
  				// #endif

  				const systemInfo = uni.getSystemInfoSync()
  				const savedUser = uni.getStorageSync('userName')
  				if (savedUser && savedUser.username) {
  					userName.value = savedUser.username
  					password.value = savedUser.password
  				}
  				systemLocale.value = systemInfo.language
  				applicationLocale.value = uni.getLocale()
  				lang.value = 'locale.' + applicationLocale.value
  				
  				uni.onLocaleChange((e) => {
  					applicationLocale.value = e.locale
  				})
  			})
  			
  			// 清理定时器
  			onUnmounted(() => {
  				if (smsCountInterval) {
  					clearInterval(smsCountInterval)
  				}
  			})
  			
  			// 计算属性
  			const isSendSMSEnable = computed(() => {
  				return smsCountDown.value <= 0 && phoneNo.value.length > 4
  			})
  			
  			const getSendBtnText = computed(() => {
  				if (smsCountDown.value > 0) {
  					return smsCountDown.value + '秒后发送'
  				} else {
  					return '发送验证码'
  				}
  			})
  			
  			const canSMSLogin = computed(() => {
  				return userName.value.length > 4 && smsCode.value.length > 4
  			})
  			
  			const canPwdLogin = computed(() => {
  				return userName.value.length > 4 && password.value.length > 4
  			})
  			
  			const locales = computed(() => {
  				return [
  					{ text: 'English', code: 'en' },
  					{ text: '简体中文', code: 'zh-Hans' },
  					{ text: '日本語', code: 'ja' },
  					{ text: 'Magyar', code: 'hungarian' }
  				]
  			})
  			
  			// 方法
  			const ConfirmLogin = () => {
  				if(SYSTEM == "SXMD" || SYSTEM == "SXMDPB") {
  					if(selectWhNoRef.value) {
  						selectWhNoRef.value.SelectWhNoShow(userName.value)
  					}
  				} else {
  					checkVersion()
  				}
  			}
  			
  			const cancel = () => {
  				radioCurrent.value = null
  				dataFrom.value = {}
  				TenantLsit.value = []
  				if(popupRef.value) {
  					popupRef.value.close()
  				}
  			}
  			
  			const checkVersion = () => {
  				// #ifdef APP-PLUS
  				$http.get('/sys/dict/getDictItems/version_info').then(res => {
  					if (res.data.success) {
  						plus.runtime.getProperty(plus.runtime.appid, function(wgtinfo) {
  							version.value = wgtinfo.version
  							let versionStr = ''
  							let url = ''
  							res.data.result.forEach(item => {
  								if (item.value === 'version') {
  									versionStr = item.title
  								}
  								if (item.value === 'path') {
  									url = item.title
  								}
  							})
  							newVersion.value = versionStr
  							if (version.value != newVersion.value) {
  								goUpdate()
  							} else {
  								onLogin()
  							}
  						});
  					} else {
  						uni.showToast({
  							icon: 'none',
  							title: '信息获取失败，请重新进入！',
  						});
  					}
  				})
  				// #endif

  				// #ifdef H5
  				onLogin()
  				// #endif
  			}
  			
  			const success = () => {
  				if (dataFrom.value) {
  					uni.setStorageSync('TENANT_ID', dataFrom.value.id);
  					$tip.success('登录成功')
  					$Router.replaceAll({
  						name: 'index'
  					})
  				} else {
  					uni.showToast({
  						title: "请选择租户",
  						icon: 'none'
  					})
  				}
  			}
  			
  			const radioChange = (evt) => {
				const selectedId = evt.detail.value;
				for (let i = 0; i < TenantLsit.value.length; i++) {
					if (TenantLsit.value[i].id == selectedId) {
						radioCurrent.value = i;
						dataFrom.value = TenantLsit.value[i]
						break;
					}
				}
			}
  			
  			const listClick = (e) => {
  				for (let i = 0; i < TenantLsit.value.length; i++) {
  					if (TenantLsit.value[i].id == e) {
  						radioCurrent.value = i;
  						dataFrom.value = TenantLsit.value[i]
  						break;
  					}
  				}
  			}
  			
  			const onLocaleChange = (e) => {
  				uni.setLocale(e.code);
  				lang.value = 'locale.' + e.code
  				$i18n.locale = e.code
  			}
  			
  			const onLogin = () => {
  				if (!userName.value || userName.value.length == 0) {
  					$tip.toast('请填写用户名');
  					return;
  				}
  				if (!password.value || password.value.length == 0) {
  					$tip.toast('请填写密码');
  					return;
  				}
  				const loginParams = {
  					username: userName.value,
  					password: password.value
  				}
  				loading.value = true;
  				store.dispatch("mLogin", loginParams).then((res) => {
  					console.log(res)
  					loading.value = false;
  					if (res.data.success) {
  						if(isCheck.value){
  							uni.setStorageSync('userName', loginParams);
  						}else{
  							uni.setStorageSync('userName', "");
  						}
  						getTenant(res.data.result.userInfo.relTenantIds)
  					} else {
  						$tip.alert(res.data.message);
  					}
  				}).catch((err) => {
  					const msg = err.data.message || "请求出现错误，请稍后再试"
  					loading.value = false;
  					$tip.alert(msg);
  				}).finally(() => {
  					loading.value = false;
  				})
  			}
  			
  			const getTenant = (e) => {
  				const data = {
  					params: {
  						ids: e,
  					}
  				}
  				if (e) {
  					$http.get('/sys/tenant/queryList', data).then(res => {
  						if (res.data.result.length > 1) {
  							if(popupRef.value) {
  								popupRef.value.open()
  							}
  							TenantLsit.value = res.data.result
  						} else {
  							uni.setStorageSync('TENANT_ID', 0);
  							$tip.success('登录成功')
  							$Router.replaceAll({
  								name: 'index'
  							})
  						}
  					})
  				} else {
  					uni.setStorageSync('TENANT_ID', 0);
  					$tip.success('登录成功')
  					$Router.replaceAll({
  						name: 'index'
  					})
  				}
  			}
  			
  			const saveClientId = () => {
  				const info = plus.push.getClientInfo();
  				const cid = info.clientid;
  				$http.get("/sys/user/saveClientId", {
  					params: {
  						clientId: cid
  					}
  				}).then(res => {
  					console.log("res::saveClientId>", res)
  					$tip.success('登录成功!')
  					$Router.replaceAll({
  						name: 'index'
  					})
  				})
  			}
  			
  			const changePassword = () => {
  				showPassword.value = !showPassword.value;
  			}
  			
  			const onSMSSend = () => {
  				let smsParams = {};
  				smsParams.mobile = phoneNo.value;
  				smsParams.smsmode = "0";
  				const checkPhone = new RegExp(/^[1]([3-9])[0-9]{9}$/);
  				if (!smsParams.mobile || smsParams.mobile.length == 0) {
  					$tip.toast('请输入手机号');
  					return false
  				}
  				if (!checkPhone.test(smsParams.mobile)) {
  					$tip.toast('请输入正确的手机号');
  					return false
  				}
  				$http.post("/sys/sms", smsParams).then(res => {
  					if (res.data.success) {
  						smsCountDown.value = 60;
  						startSMSTimer();
  					} else {
  						smsCountDown.value = 0;
  						$tip.toast(res.data.message);
  					}
  				});
  			}
  			
  			const startSMSTimer = () => {
  				smsCountInterval = setInterval(() => {
  					smsCountDown.value--;
  					if (smsCountDown.value <= 0) {
  						clearInterval(smsCountInterval);
  					}
  				}, 1000);
  			}
  			
  			const onSMSLogin = () => {
  				const checkPhone = new RegExp(/^[1]([3-9])[0-9]{9}$/);

  				if (!phoneNo.value || phoneNo.value.length == 0) {
  					$tip.toast('请填写手机号');
  					return;
  				}
  				if (!checkPhone.test(phoneNo.value)) {
  					$tip.toast('请输入正确的手机号');
  					return false
  				}
  				if (!smsCode.value || smsCode.value.length == 0) {
  					$tip.toast('请填短信验证码');
  					return;
  				}
  				const loginParams = {
  					mobile: phoneNo.value,
  					captcha: smsCode.value
  				};
  				store.dispatch("PhoneLogin", loginParams).then((res) => {
  					console.log("res====》", res)
  					if (res.data.success) {
  						$tip.success('登录成功!')
  						$Router.replaceAll({
  							name: 'index'
  						})
  					} else {
  						$tip.error(res.data.message);
  					}
  				}).catch((err) => {
  					const msg = ((err.response || {}).data || {}).message || err.data.message || "请求出现错误，请稍后再试"
  					$tip.error(msg);
  				});
  			}
  			
  			const loginSuccess = () => {
  				$Router.replace({
  					name: 'index'
  				})
  			}
  			
  			const requestFailed = (err) => {
  				uni.showToast({
  					title: "登录失败",
  					icon: 'none'
  				})
  			}
  			
  			const goUpdate = () => {
  				console.log("进入了")
  				uni.navigateTo({
  					url: "/pages/user/userdetail"
  				})
  			}
  			
  			// 返回需要在模板中使用的变量和方法
  			return {
  				isCheck,
  				radioCurrent,
  				TenantLsit,
  				dataFrom,
  				lang,
  				shape,
  				loading,
  				userName,
  				password,
  				phoneNo,
  				smsCode,
  				showPassword,
  				loginWay,
  				smsCountDown,
  				toggleDelay,
  				version,
  				newVersion,
  				systemLocale,
  				applicationLocale,
  				status,
  				popupRef,
  				selectWhNoRef,
  				isSendSMSEnable,
  				getSendBtnText,
  				canSMSLogin,
  				canPwdLogin,
  				locales,
  				ConfirmLogin,
  				cancel,
  				checkVersion,
  				success,
  				radioChange,
  				listClick,
  				onLocaleChange,
  				onLogin,
  				getTenant,
  				saveClientId,
  				changePassword,
  				onSMSSend,
  				startSMSTimer,
  				onSMSLogin,
  				loginSuccess,
  				requestFailed,
  				goUpdate
  			}
  		}
  	})
  </script>

  <style lang="less">
  	page {
  		background-color: rgba(247, 247, 247, 100);
  	}

  	.language-choose {
  		display: flex;
  		position: absolute;
  		top: -40rpx;
  		left: 530rpx;
  		border-bottom: 1px solid #f0f0f0;
  		margin-bottom: 10rpx;
  	}

  	.locale-setting {
  		font-size: 27rpx;
  		margin-top: 60rpx;
  	}

  	.img-size {
  		width: 30rpx;
  		height: 30rpx;
  		position: absolute;
  		left: 117rpx;
  		top: 65rpx;

  		image {
  			width: 100%;
  			height: 100%;
  		}
  	}

  	.locale-list {
  		width: 170rpx;
  		position: absolute;
  		left: 530rpx;
  		top: 60rpx;
  		font-size: 27rpx;
  		z-index: 10;

  	}

  	.locale-item {
  		display: flex;
  		flex-direction: row;
  		padding: 10rpx 0;
  	}

  	.locale-item .text {
  		flex: 1;
  	}

  	.icon-check {
  		margin-right: 2px;
  		border: 2px solid #007aff;
  		border-left: 0;
  		border-top: 0;
  		height: 12px;
  		width: 6px;
  		transform-origin: center;
  		/* #ifndef APP-NVUE */
  		transition: all 0.3s;
  		/* #endif */
  		transform: rotate(45deg);
  	}

  	.login-paddingtop {
  		padding-top: 100upx;
  	}

  	.zai-box {
  		padding: 0 20upx;
  		padding-top: 100upx;
  		position: relative;
  	}

  	.zai-logo {
  		width: 200upx;
  		height: 150px;
  	}

  	.zai-title {
  		font-size: 58upx;
  		color: #000000;
  		text-align: center;
  	}

  	.input-placeholder,
  	.zai-input {
  		color: #94afce;
  	}

  	.zai-label {
  		padding: 60upx 0;
  		text-align: center;
  		font-size: 30upx;
  		color: #a7b6d0;
  	}

  	.zai-btn {
  		background: #ff65a3;
  		color: #fff;
  		border: 0;
  		border-radius: 100upx;
  		font-size: 36upx;
  	}

  	.zai-btn:after {
  		border: 0;
  	}

  	/*按钮点击效果*/
  	.zai-btn.button-hover {
  		transform: translate(1upx, 1upx);
  	}

  	.wx-login-box {
  		width: 100%;
  		position: fixed;
  		top: 0;
  		left: 0;
  		height: 100%;
  		background-color: rgba(0, 0, 0, 0.6);
  		z-index: 1000;

  		.conten2 {
  			width: 80%;
  			min-height: 200rpx;
  			background-color: #fff;
  			z-index: 1;
  			display: flex;
  			flex-direction: column;
  			position: absolute;
  			top: 50%;
  			left: 50%;
  			transform: translate(-50%, -50%);
  			border-radius: 14upx;

  			.titl {
  				width: 100%;
  				height: 110rpx;
  				font-size: 35rpx;
  				padding: 0 5%;
  				color: black;
  				text-align: center;
  				line-height: 110rpx;
  			}

  			.btn-box {
  				width: 100%;
  				height: 90rpx;
  				display: flex;
  				border-top: 2rpx solid #d5d5d6;

  				.cancel {
  					width: 50%;
  					height: 100%;
  					font-size: 40rpx;
  					color: #999;
  					text-align: center;
  					line-height: 89rpx;
  					border-right: 2rpx solid #d5d5d6;
  				}

  				.confirm {
  					width: 50%;
  					height: 100%;
  					font-size: 40rpx;
  					color: #1890ff;
  					text-align: center;
  					line-height: 99rpx;
  				}
  			}
  		}

  	}

  	.body_item {
  		display: flex;
  		align-items: center;
  		padding: 20rpx;
  		margin-bottom: 20rpx;
  		.popup_text {
  			margin-left: 20rpx;
  		}
  	}
	.Checkradio{
		width: 40%;
		margin-top: 20rpx;
		.Checkradio_b{
			margin-right: 10rpx;
		}
	}
  </style>