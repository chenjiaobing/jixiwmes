<template>
	<view class="content" :style="$store.state.skin">
		<view class="title">
			<text v-show="dataobj.query01" @click="cut(0,null)">日期{{dataobj.query01}}</text>
			<text v-show="dataobj.query03"  @click="cut(1,null)">-柜号{{dataobj.query03}}</text>
			<text v-show="dataobj.query04"  @click="cut(2,null)">-交货单{{dataobj.query04}}</text>
			<text v-show="sj">-刷新时间{{sj}}</text> 
			<text v-show="jhd" class="tex" style="cursor: pointer;" @click="print">确认箱数并打印唛头</text> 
		</view>
		<view class="" style="display: flex;width: 100%;align-items: center;margin-bottom: 20rpx;" v-show="dataobj.query04">
			<view class="" style="display: flex;;width: 20%;">
				出厂日：<input style="border-bottom: 1px solid #333;height:40rpx;" type="text" value="" disabled v-model="dataobj3.query12"/>
			</view>
			<view class="" style="display: flex;width: 60%;">
				捆包要求：<input style="flex: 1;border-bottom: 1px solid #333;height:40rpx;" type="text" value="" disabled v-model="dataobj3.query10"/> 
			</view>
			<view class="" style="display: flex;;width: 20%;">
				每板(KG)：<input style="border-bottom: 1px solid #333;height:40rpx;" type="text" value="" disabled v-model="dataobj3.query11"/>
			</view>
		</view>
		<!-- 按日期查询柜号 -->
		<u-table v-if="cxindex == 0" style="height: 86%;width: 100%;display: flex;flex-direction: column;">
			<u-tr>
				<u-th>操作</u-th>
				<u-th>柜号</u-th>
				<u-th>库位</u-th>
				<u-th>已下架</u-th>
				<u-th>未下架</u-th>
				<u-th>差货</u-th>
				<u-th>已捆包</u-th>
				<u-th>未捆包</u-th>
				<u-th>已装车</u-th>
				<u-th>未装车</u-th>
				<u-th>未装板</u-th>
				<u-th>已装板</u-th>
				<u-th>未装箱</u-th>
				<u-th>已装箱</u-th>
				<u-th>装车信息</u-th>
				<u-th>装车日期</u-th>
				<u-th>装车时间库</u-th>
			</u-tr>
			<scroll-view scroll-y="true"  style="width: 100%;flex: 1;overflow: auto;">
				<u-tr v-for="(item,index) in data" :key="index"  :style="{background:index == trindex?'rgba(0,170,255,0.2)':''}">
					<u-td style="color: #0081ff;" ><view @click="cut(1,item)">详情</view></u-td>
					<u-td>{{item.query01}}</u-td>
					<u-td>{{item.query02}}</u-td>
					<u-td>{{Number(item.query03)}}</u-td>
					<u-td>{{Number(item.query04)}}</u-td>
					<u-td>{{Number(item.query05)}}</u-td>
					<u-td>{{Number(item.query06)}}</u-td>
					<!-- 其他表格列... -->
				</u-tr>
			</scroll-view>
		</u-table>
		
		<!-- 其他模板内容... -->
		
		<u-popup v-model="popupshow" mode="center" border-radius="20" :mask-close-able="false" :closeable="true"> 
			<view class="popupshow">
				<u-form :model="dataobj1" ref="uForm" class="Uform">
					<u-form-item label="打印机" label-width='200' prop="query1" >
							<view class="formItemBody2"  :style="{color:dataobj1.query01.label?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
								{{dataobj1.query01.label?dataobj1.query01.label:$t('请选择')}}
							</view>
					</u-form-item>
					<u-form-item label="唛头类型" label-width='200' prop="query1" >
							<view class="formItemBody2"  :style="{color:dataobj1.query02?'#000':'#bbb'}" @click="uInputClick2()">
								{{dataobj1.query02?dataobj1.query02:$t('请选择')}}
							</view>
					</u-form-item>
					<u-form-item label="出口GM-B" label-width='200' prop="query1"  v-if="query02 !== 'PMZ' && item.query20 == '出口GM'">
						<view class="" style="display: flex;width: 60%;" >
							<view class="formItemBody3"  :style="{color:dataobj1.query03?'#000':'#bbb'}" @click="uInputClick3('PMPGMDayYin')">
								{{dataobj1.query03?dataobj1.query03:$t('请选择')}}
							</view>
						</view>
					</u-form-item>
				</u-form>
				<u-button type="primary" @click="Save">打印</u-button>
			</view>
		</u-popup>
		
		 <u-calendar v-model="calendarShow" mode="range" @change="calendarChange" max-date='2099-12-01'></u-calendar>
		<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
		<u-toast ref="uToast" />
	</view>
</template>

<script>
	import { defineComponent, ref, reactive, onMounted, onUnmounted, getCurrentInstance } from 'vue'
	export default defineComponent({
		name: 'PBHome',
		setup() {
			// 组件引用
			const uForm = ref(null)
			const uToast = ref(null)
			
			// 响应式数据
			const item = ref({})
			const warehouseCode = ref('')
			const cxindex = ref(0)
			const uSelectList = ref([])
			const uSelectShow = ref(false)
			const popupshow = ref(true)
			const popupshow2 = ref(false)
			const gh = ref('')
			const jhd = ref('')
			const sj = ref('')
			const trindex = ref(-1)
			const calendarShow = ref(false)
			const interval = ref(null)
			
			// 复杂数据对象
			const dataobj = reactive({
				query01: '',
				query03: '',
				query04: ''
			})
			
			const dataobj1 = reactive({
				query01: {},
				query02: '',
				query03: ''
			})
			
			const dataobj3 = reactive({
				query01: "11231",
				query02: "11231",
				query03: "11231",
				query10: '',
				query11: '',
				query12: ''
			})
			
			const data = ref([])
			
			// 生命周期钩子
			onMounted(() => {
				warehouseCode.value = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
				if(uni.getStorageSync("SX_DAYIN_JI")){
					dataobj1.query01 = uni.getStorageSync("SX_DAYIN_JI")
				}
			})
			
			onUnmounted(() => {
				if(interval.value) {
					clearInterval(interval.value)
				}
			})
			
			// 方法定义
			const uInputClick3 = (e) => {
				if(e != 'PMPGMDayYin') {
					uSelectList.value = [
						{value: "ZC01", label: '出口B版' },
					]
					uSelectShow.value = true
					// this.selectkey = e
				} else {
					// 使用全局属性中的$http
					const appContext = getCurrentInstance().appContext
					const $http = appContext.config.globalProperties.$http
					$http.get('/sys/dict/getDictItems/' + e).then(res => {
						if (res.data.result.length > 0) {
							let arr = []
							res.data.result.map(item => {
								arr.push({value: item.value, label: item.text })
							})
							uSelectList.value = arr
							uSelectShow.value = true
							// this.selectkey = e
						}
					})
				}
			}
			
			const shijianclick = (e) => {
				calendarShow.value = true
			}
			
			const calendarChange = (e) => {
				console.log(e);
				dataobj.query01 = e.startDate
				dataobj.query02 = e.endDate
				calendarShow.value = false
			}
			
			const cut = (e, item) => {
				if(cxindex.value == e) return
				if(item) {
					if(e == 1) {
						dataobj.query03 = item.query01
						// 其他逻辑...
					}
				}
			}
			
			const uInputClick2 = (key) => {
				// 实现uInputClick2方法
			}
			
			const selectConfirm = (e) => {
				// 实现selectConfirm方法
			}
			
			const print = () => {
				// 实现print方法
			}
			
			const Save = () => {
				// 实现Save方法
			}
			
			return {
				// 响应式数据
				item,
				warehouseCode,
				cxindex,
				uSelectList,
				uSelectShow,
				popupshow,
				popupshow2,
				dataobj,
				dataobj1,
				gh,
				jhd,
				sj,
				trindex,
				dataobj3,
				data,
				calendarShow,
				
				// 组件引用
				uForm,
				uToast,
				
				// 方法
				uInputClick3,
				shijianclick,
				calendarChange,
				cut,
				uInputClick2,
				selectConfirm,
				print,
				Save
			}
		}
	})
</script>

<style lang="less" scoped>
	/* 样式保持不变 */
	.content {
		padding: 20rpx;
		background-color: #f5f5f5;
	}
	
	.title {
		font-size: 32rpx;
		font-weight: bold;
		margin-bottom: 20rpx;
		color: #333;
	}
	
	.tex {
		color: #0081ff;
		margin-left: 20rpx;
	}
	
	.popupshow {
		padding: 30rpx;
		background-color: #fff;
		border-radius: 20rpx;
	}
	
	.formItemBody2 {
		width: 200rpx;
		height: 58rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		position: relative;
		line-height: 58rpx;
		padding: 0 10rpx;
	}
	
	.formItemBody3 {
		width: 200rpx;
		height: 58rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		position: relative;
		line-height: 58rpx;
		padding: 0 10rpx;
	}
	
	.Uform {
		margin-top: 30rpx;
	}
</style>