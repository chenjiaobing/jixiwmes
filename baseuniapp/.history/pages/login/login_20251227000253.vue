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
  				for (let i = 0; i < TenantLsit.value.length; i++) {
  					if (TenantLsit.value[i].id == evt.id) {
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