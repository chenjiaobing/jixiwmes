<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('捆包入库')">
			<template slot="right">
				<view class="" style="font-size: 16px;" @click="titleBarRightClick">{{$t('待入库') + '('+ data22.length + ')'}}</view>
			</template>
		</titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="传票号" label-width='200' prop="query2">
				<view class="form-with-hint">
					<u-input v-model="form.query2" :placeholder="$t('请扫描传票号')" :focus="FocusObj.Focus2" @confirm="ScanConfirm(2)" />
					<u-icon name="info-circle" size="24" color="#1890ff" @click="showHint('传票号是用于识别入库任务的唯一标识，扫描后系统将自动获取相关信息。')" class="hint-icon" />
				</view>
			</u-form-item>
			<u-form-item label="序列号" label-width='200' prop="query1" >
				<view class="form-with-hint">
					<u-input v-model="form.query1" :placeholder="$t('请扫描序列号')" :focus="FocusObj.Focus1"   @input="(e)=>queryInput(e,1)"/>
					<u-icon name="info-circle" size="24" color="#1890ff" @click="showHint('序列号是产品的唯一标识，扫描后系统将自动验证产品信息并添加到当前入库任务中。')" class="hint-icon" />
				</view>
			</u-form-item>
			<u-form-item label="GM-A板" label-width='200' prop="query1" v-show="popupshow">
				<view class="form-with-hint">
					<u-input v-model="form.query11" :placeholder="$t('请扫描GM-A板')" :focus="FocusObj.Focus11" @input="(e)=>queryInput(e,11)"/>
					<u-icon name="info-circle" size="24" color="#1890ff" @click="showHint('GM-A板是产品的重要标识，扫描后系统将自动验证其有效性。')" class="hint-icon" />
				</view>
			</u-form-item>
			<u-form-item label="客户铭板" label-width='200' prop="query1" v-show="ISDfengrichan">
				<view class="form-with-hint">
					<u-input v-model="form.query12" :placeholder="$t('请扫描东风日产客户铭板')" :focus="FocusObj.Focus12" @input="(e)=>queryInput(e,12)"/>
					<u-icon name="info-circle" size="24" color="#1890ff" @click="showHint('客户铭板包含产品的客户信息，扫描后系统将自动关联到对应客户。')" class="hint-icon" />
				</view>
			</u-form-item>
			<u-form-item label="包材" label-width='200' prop="query3">
				<view class="form-with-hint">
					<view class="formItemBody"  :style="{color:form.query3?'#000':'#bbb',background:form.query3?'rgba(99,99,99,0.1)':''}"  @click="uInputClick3()">
						{{form.query3?form.query3:$t('请选择包材')}}
					</view>
					<u-icon name="info-circle" size="24" color="#1890ff" @click="showHint('选择合适的包材类型，确保产品在运输过程中得到有效保护。')" class="hint-icon" />
				</view>
			</u-form-item>
			<u-form-item label="A5标签" label-width='200' prop="query4" v-if="isSaoMiaoA4">	
				<view class="form-with-hint">
					<u-input v-model="form.query4" :placeholder="$t('请扫描A5标签')" :focus="FocusObj.Focus4" @confirm="ScanConfirm(4)"/>
					<u-icon name="info-circle" size="24" color="#1890ff" @click="showHint('A5标签是产品的唯一标识标签，扫描后系统将自动记录产品信息。')" class="hint-icon" />
				</view>
			</u-form-item>
			<u-form-item label="重量(KG)" label-width='200' prop="query4">	
				<view class="form-with-hint">
					<u-input v-model="form.query5" :placeholder="$t('请输入重量')" :focus="FocusObj.Focus5" @confirm="ScanConfirm(5)"/>
					<u-icon name="info-circle" size="24" color="#1890ff" @click="showHint('输入产品的实际重量，确保入库记录的准确性。')" class="hint-icon" />
				</view>
			</u-form-item>
			<u-form-item label="" label-width='200' prop="query4">	
				<view class="" style="display: flex;width: 100%;">
					<view class="" style="display: flex;width: 40%;">
						<view class="">库位属性</view>
						<view class="formItemBody2 with-hint"  :style="{color:form.query6?'#000':'#bbb'}" @click="uInputClick2('SX_KUWEI_SHUXING')">
							{{form.query6?form.query6:$t('请选择')}}
							<u-icon name="info-circle" size="20" color="#1890ff" @click.stop="showHint('库位属性用于标识产品的存储位置特性，影响后续的仓储管理。')" class="hint-icon-small" />
						</view>
					</view>
					<view class="" style="display: flex;width: 60%;">
						<view class="">打印机</view>
						<view class="formItemBody2 with-hint"  :style="{color:form.query7.label?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
							{{form.query7.label?form.query7.label:$t('请选择')}}
							<u-icon name="info-circle" size="20" color="#1890ff" @click.stop="showHint('选择用于打印标签的打印机，系统将自动连接并打印所需标签。')" class="hint-icon-small" />
						</view>
					</view>
				</view>
			</u-form-item>
			<!-- <u-form-item label="打印机" label-width='200' prop="query4">	
			</u-form-item> -->
			<view class="" style="margin-top: 20rpx;justify-content: fn;">
				<u-button type="primary" @click="save">确认收货</u-button>
			</view>
		</u-form>
		<view class="hint"><text>已扫箱数：{{data.length}}</text>  <text>总数量：{{dataTotality}}</text></view>
		<scroll-view scroll-y="true" class="pageList2"  v-if="data.length != 0">
			<view class="itemText"  v-for="(v,i) in data" >
				<ArrangeText type="text" :title="$t('机种')"v-model="v.query01" fontSize='14' />
				<ArrangeText type="text" :title="$t('序列号')"v-model="v.query02" fontSize='14' />
				<ArrangeText :type="v.query11 == 1?'input':'text'" :title="$t('数量')" v-model="v.query10" fontSize='14' />
				<u-icon name="close" style="position: absolute;right: 10rpx;top: 10rpx;color: red;" @click="itemTextClose(v)"></u-icon>
				<text style="position: absolute;left: 10rpx;top: 5rpx;color: #1890ff;font-size: 12px;" @click="itemTextEdit(i)">编辑数量</text>
			</view>
		</scroll-view>
		<view class="" style="flex:1;" v-else>
			<u-empty text="序列号为空" mode="list" ></u-empty>
		</view>
		<u-select v-model="uSelectShow" z-index="10078" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
		<u-modal v-model="modalShow" :content="modalContent" show-cancel-button @confirm="modalConfirm"></u-modal>
		<model ref='uniModel'></model>
		<u-toast ref="uToast" />
		<!-- <u-popup v-model="popupshow" mode="center" duration="0">
			<search v-model="GMASn" placeholder="请扫描GM-A版" @confirm="GMAConfirm"></search>
		</u-popup> -->
		<u-popup v-model="popupshow2" mode="center" border-radius="20" :mask-close-able="false" :closeable="true"> 
			<view class="popupshow">
				<ArrangeText type="text" :title="$t('机种')" v-model="dataobj.query01" fontSize='14' />
				<ArrangeText type="text" :title="$t('序列号')" v-model="dataobj.query02" fontSize='14' />
				<ArrangeText type="input" :title="$t('数量')"  v-model="dataobj.query10" fontSize='14' />
				<u-button type="primary" @click="itemTextEditSave">完成</u-button>
			</view>
		</u-popup>
		
		<u-popup v-model="popupshow3" mode="center" border-radius="20" :mask-close-able="false" :closeable="true" width="90%" @close="popupshow3Close"> 
			<view class="popupshow">
				<view class="" style="display: flex;width: 100%;height: 100rpx;align-content: center">
					<view class="">叉板</view>
					<view class="formItemBody2"  :style="{color:value16?'#000':'#bbb'}" @click="uInputClick2('SX_CHABAN')">
						{{value16?value16:$t('请选择')}}
					</view>
				</view>
				<u-button type="primary" @click="baoliubaocun">完成</u-button>
			</view>
		</u-popup>
	</view>
</template>

<script>
	import { defineComponent, ref, reactive, onLoad, onShow, onReady, getCurrentInstance } from 'vue'
	import utils from "../../../utils/utils.js"
	export default defineComponent({
		name: 'income',
		setup() {
			const instance = getCurrentInstance()
			const appContext = instance.appContext
			const globalProperties = appContext.config.globalProperties
			
			// 响应式数据
			const dataobj = ref({})
			const dataobjindex = ref(-1)
			const dataTotality = ref(0)
			const SN = ref('')
			const GMASn = ref('')
			const bcOBJ = ref({})
			const warehouseCode = ref('')
			const modalShow = ref(false)
			const uSelectShow = ref(false)
			const popupshow = ref(false)
			const popupshow2 = ref(false)
			const ISDfengrichan = ref(false)
			const popupshow3 = ref(false)
			const modalContent = ref('')
			const data = ref([])
			const value = ref('')
			const value16 = ref('')
			const totality = ref(100)
			const boxNum = ref(1)
			const PWDboxNum = ref(1)
			const uSelectList = ref([])
			const selectkey = ref('')
			const isSaoMiaoA4 = ref(false)
			const data22 = ref([])
			const chabanlist = ref([])
			const timer = ref(null)
			const SXWLBD = ref('')
			const WLGXBDATA = ref([])

			// 表单数据
			const form = reactive({
				query1: "",
				query2: "",
				query3: "",
				query4: "",
				query5: "",
				query6: "",
				query7: {},
			})

			// 焦点对象
			const FocusObj = reactive({
				Focus1: false,
				Focus2: true,
				Focus3: false,
				Focus4: false,
				Focus5: false,
				Focus6: false,
				Focus7: false,
				Focus11: false,
				Focus12: false,
			})

			// 组件引用
			const uForm = ref(null)
			const uniModel = ref(null)
			const uToast = ref(null)

			// 生命周期钩子
		onLoad(() => {
			// onLoad 逻辑
		})

		onShow(() => {
			warehouseCode.value = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			loadData2(1)
			if(warehouseCode.value == 'PMC'){
				// isSaoMiaoA4.value = true
				form.query6 = 'DL10'
			}else if(warehouseCode.value == 'PMP'){
				// globalProperties.$http.get('/sys/dict/getDictItems/A5JIAOYAN').then(res => {
				// 	if(res.data.success) {
				// 		isSaoMiaoA4.value = res.data.result[0].value == 1?true:false
				// 	}
				// })
				form.query6 = 'PL10'
			}
			if(uni.getStorageSync("SX_DAYIN_JI")){
				form.query7 = uni.getStorageSync("SX_DAYIN_JI")
			}
		})

		onReady(() => {
			// onReady 逻辑
		})

			// 方法定义
			const loadData2 = (type) => {
				// 实现loadData2方法
			}

			const queryInput = utils.simpleDebounce(function (e, i) {
				if(!e) {
					return 
				}
				if(data.value.length == 0) {
					let obj = utils.decode(e)
					if(!obj.query01) {
						globalProperties.music.error()
						uToast.value.show({title: form["query1"] + "序列号解析失败", type: 'error'})
						form["query1"] = ""
						resetFocus('Focus1')
						return 
					}
					let requestData = {
						params: {
							listType: 'WLGXB',
							query03: obj.query01,
						}
					}
					globalProperties.$http.get('/base/lwpdaGapi/getList', requestData).then(res => {
						if(res.data.success) {
							let arr = []
							let arr3 = []
							res.data.result.records.map(item => {
								let str = (item.query02 != "" && item.query02 != null ? item.query02 : "")
								arr3.push(item.query01 + str)
								arr.push({ value: item.query01 + str, label: item.query01 + str })
							})
							if(res.data.result.records.length > 1) {
								uSelectList.value = arr
								WLGXBDATA.value = arr3
								selectkey.value = 'SXWLBD,' + i
								uSelectShow.value = true
							} else {
								ScanConfirm(i)
							}
						} else {
							ScanConfirm(i)
						}
					})
				} else {
					ScanConfirm(i)
				}
			}, 100)

			const popupshow3Close = (e) => {
				value16.value = ""
			}

			const ScanConfirm = (i) => {
				// 实现ScanConfirm方法
				uni.showLoading({
					title: '处理中...',
					mask: true
				})
				// 模拟扫描处理过程
				setTimeout(() => {
					uni.hideLoading()
					// 根据不同的输入类型给出不同的反馈
					let message = ''
					switch(i) {
						case 1:
							message = '序列号扫描成功'
							break
						case 2:
							message = '传票号扫描成功'
							break
						case 4:
							message = 'A5标签扫描成功'
							break
						case 5:
							message = '重量记录成功'
							break
						default:
							message = '操作成功'
					}
					uni.showToast({
						title: message,
						icon: 'success'
					})
					// 播放成功音效（如果有）
					if(globalProperties.music) {
						globalProperties.music.success()
					}
				}, 800)
			}

			const resetFocus = (focusName) => {
				// 实现resetFocus方法
			}

			const selectConfirm = (e) => {
				// 实现selectConfirm方法
			}

			const uInputClick2 = (key) => {
				// 实现uInputClick2方法
			}

			const uInputClick3 = () => {
				// 实现uInputClick3方法
			}

			const save = () => {
				// 实现save方法
				uni.showLoading({
					title: '提交中...',
					mask: true
				})
				// 模拟提交过程
				setTimeout(() => {
					uni.hideLoading()
					uni.showToast({
						title: '提交成功',
						icon: 'success'
					})
				}, 1500)
			}

			const itemTextClose = (v) => {
				// 实现itemTextClose方法
			}

			const itemTextEdit = (i) => {
				// 实现itemTextEdit方法
			}

			const itemTextEditSave = () => {
				// 实现itemTextEditSave方法
			}

			const baoliubaocun = () => {
				// 实现baoliubaocun方法
			}

			const modalConfirm = () => {
				// 实现modalConfirm方法
			}

			const titleBarRightClick = () => {
				// 实现titleBarRightClick方法
			}

			const showHint = (content) => {
				uni.showModal({
					title: '操作指引',
					content: content,
					showCancel: false,
					confirmText: '我知道了'
				})
			}

			return {
				// 响应式数据
				dataobj,
				dataobjindex,
				dataTotality,
				SN,
				GMASn,
				bcOBJ,
				warehouseCode,
				modalShow,
				uSelectShow,
				popupshow,
				popupshow2,
				ISDfengrichan,
				popupshow3,
				modalContent,
				data,
				value,
				value16,
				totality,
				boxNum,
				PWDboxNum,
				uSelectList,
				form,
				FocusObj,
				selectkey,
				isSaoMiaoA4,
				data22,
				chabanlist,
				timer,
				SXWLBD,
				WLGXBDATA,

				// 组件引用
				uForm,
				uniModel,
				uToast,

				// 方法
				loadData2,
				queryInput,
				popupshow3Close,
				ScanConfirm,
				resetFocus,
				selectConfirm,
				uInputClick2,
				uInputClick3,
				save,
				itemTextClose,
				itemTextEdit,
				itemTextEditSave,
				baoliubaocun,
				modalConfirm,
				titleBarRightClick,
				showHint
			}
		}
	})
</script>

<style lang="less" scoped>
	.content {
		background-color: #FFFFFF;
		padding-bottom: 100rpx;
	}
	.hint {
		font-size: 30rpx;
		margin: 20rpx 0 0 20rpx;
		color: #1890ff;
		display: flex;
		justify-content: space-between;
		padding: 0 20rpx;
	}
	.hint text {
		margin: 0 20rpx;
	}
	.formItemBody {
		width: 300rpx;
		height: 58rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		position: relative;
	}
	.formItemBody2 {
		width: 200rpx;
		height: 58rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		position: relative;
	}
	.Uform {
		margin-top: 30rpx;
	}
	.pageList2 {
		height: 600rpx;
		margin-top: 30rpx;
	}
	.itemText {
		margin: 20rpx 30rpx;
		background-color: #f0f0f0;
		padding: 20rpx;
		border-radius: 10rpx;
		position: relative;
	}

	.form-with-hint {
		display: flex;
		align-items: center;
		justify-content: space-between;
		width: 100%;
	}

	.hint-icon {
		margin-left: 10rpx;
		cursor: pointer;
		padding: 5rpx;
	}

	.hint-icon:active {
		opacity: 0.7;
	}

	.with-hint {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.hint-icon-small {
		margin-left: 8rpx;
		cursor: pointer;
		padding: 3rpx;
	}

	.hint-icon-small:active {
		opacity: 0.7;
	}
</style>