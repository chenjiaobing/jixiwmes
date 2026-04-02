<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="称重"></titleBar>
		<search v-model="value" placeholder="请扫描叉板" @confirm="searchConfirm" :isFocus="FocusObj.Focus1"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="true" :btnTitle="$t('称重完成')" @click="save(item)">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" 
					:key="v.key" 
					:type="v.type" 
					:title="v.text" 
					v-model="item[v.key]"
					fontSize='14' 
					color='#000'
					@confirm="ArrangeTextConfirm(v)"
					:inputIndex="inputIndex"
					:item='v'
					:aa="index"
					:info="v.info"
				/>
				</template>
			</detailCard>
		</scroll-view>
		
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		<u-toast ref="uToast" />
		<model ref='uniModel'></model>
	</view>
</template>

<script>
import { defineComponent, ref, reactive, onShow, nextTick, getCurrentInstance } from 'vue'
import utils from "../../../utils/utils.js"
	export default defineComponent({
		setup() {
			const { proxy } = getCurrentInstance()
			const inputIndex = ref(-1)
			const warehouseCode = ref("")
			const params = reactive({
				pageNo: 1,
				pageSize: 10
			})
			const allNum = ref(1) // 总页数
			const status = ref('more')
			const value = ref('')
			const FocusObj = reactive({
				Focus1: true,
				Focus2: false,
			})
			const data = ref([])
			const uToast = ref(null)
			const uniModel = ref(null)
			
			const Domlist = [{
				text: '叉板铭板',
				key: 'query34',
				type: 'text',
				info: '叉板铭板信息'
			}, {
				text: '入库日期',
				key: 'query03',
				type: 'text',
				info: '入库日期信息'
			}, {
				text: '数量',
				key: 'query02',
				type: 'text',
				info: '数量信息'
			}, {
				text: '重量',
				key: 'query30',
				type: 'input',
				index: 0,
				info: '请输入重量，支持小数格式'
			}]
			
			onShow(() => {
				warehouseCode.value = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			})
			
			const resetFocus = (e) => {
				for(let key in FocusObj) {
					FocusObj[key] = false
				}
				nextTick(() => {
					FocusObj[e] = true
				})
			}
			
			const empty = () => {
				data.value = []
				value.value = ""
			}
			
			const save = (e) => {
				if(!e.query30) {
					return uToast.value.show({title: '重量不能为空', type: 'error'})
				}
				let exp = /^[+-]?\d*(\.\d*)?(e[+-]?\d+)?$/;
				if(!exp.test(e.query30)) {
					return uToast.value.show({title: '重量格式有误', type: 'error'})
				}
				uni.showLoading({title: '请稍后', mask: true});
				let data = {
					listType: "SXchengzhong",// 操作类型
					query02: warehouseCode.value,// 仓库
					query03: e.query01,// 叉板
					query04: e.query30,// 重量
				}
				proxy.$http.post('/base/lwpdaPapi/postdata', data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						empty()
					}
				})
			}
			
			// 搜索框回车事件
			const searchConfirm = (e) => {
				if(!value.value) {
					resetFocus("Focus1")
					return uToast.value.show({title: '请扫描源仓位', type: 'error'})
				}
				let data = {
					params: {
						listType: 'sxchengzhing',
						query02: warehouseCode.value,
						query04: value.value,
					}
				}
				proxy.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if(value.value) {
						inputIndex.value = 0
						res.data.result.records.map(item => {
							if(value.value.substring(0, 2) == '99' || value.value.substring(0, 2) == '00') {
								item.query34 = utils.BoardNumberAnalysis(item.query01)
							} else {
								item.query34 = item.query01
							}
						})
					}
					data.value = res.data.result.records
				})
			}
			
			// 列表卡片中输入框的回车事件
			const ArrangeTextConfirm = (e) => {}
			
			// 上拉加载更多
			const scrollLower = () => {
				if (params.pageNo >= allNum.value) {
					status.value = "noMore"
					return
				} else {
					status.value = "loading"
				}
				setTimeout(() => {
					params.pageNo++
					data.value.push({
						query01: 'FA23456',
						query02: '大苹果',
						query03: '2022-09-01',
						query04: 'a',
						query05: '4',
						query06: '2',
						query07: '1',
						query08: '个',
					})
				}, 2000)
			}
			
			return {
				inputIndex,
				params,
				allNum,
				status,
				value,
				FocusObj,
				Domlist,
				data,
				uToast,
				uniModel,
				resetFocus,
				empty,
				save,
				searchConfirm,
				ArrangeTextConfirm,
				scrollLower
			}
		}
	})
</script>

<style lang="less" scoped>
.content{
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;
		.pageList {
			overflow: hidden;
			flex: 1;
			.title{
				font-size: 20px;
				color:var(--primary-color) ;
			}
		}
		
	}

</style>