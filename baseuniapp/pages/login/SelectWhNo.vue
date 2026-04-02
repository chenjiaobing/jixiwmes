<template>
		<u-popup v-model="show" mode="center" width ="80%" border-radius="10" height="500rpx">
			<view class="content">
				<view class="title">仓库</view>
				<view class="body">
					<u-radio-group v-model="value" @change="radioGroupChange" :wrap="true" size="50" active-color="#42b983">
								<u-radio 
									v-for="(item, index) in list" :key="index" 
									:name="item.warehouseCode_dictText"
									label-size="40"
								>
									{{item.warehouseCode_dictText}}
								</u-radio>
							</u-radio-group>
				</view>
				<view class="but">
					<u-button size="medium" @click="cancel">取消</u-button>
					<u-button type="primary"  size="medium" @click="success">确认</u-button>
				</view>
			</view>
		</u-popup>
</template>

<script>
	import { defineComponent, ref, onMounted, getCurrentInstance } from 'vue'
	export default defineComponent({
		name:"SelectWhNo",
		emits: ['checkVersion'],
		setup(props, { emit }) {
			const instance = getCurrentInstance()
			const globalProperties = instance.appContext.config.globalProperties
			
			// 响应式数据
			const show = ref(false)
			const list = ref([])
			const value = ref("车载")
			const userName = ref("")
			
			// 生命周期钩子
			onMounted(() => {
				// mounted逻辑
			})
			
			// 方法
			const getlist = () => {
				globalProperties.$http.get('/wmsConfig/confWhPick/list',{params:{column: 'warehouseCode',order:'desc'}}).then(res => {
					list.value = res.data.result.records
				})
			}
			
			const SelectWhNoShow = (e) => {
				userName.value = e
				show.value = true
				getlist()
				if(uni.getStorageSync("SelectWhNo" + userName.value)){
					value.value = JSON.parse(uni.getStorageSync("SelectWhNo" + userName.value)).warehouseCode_dictText
				}
			}
			
			const radioGroupChange = (e) => {
				value.value = e
			}
			
			const cancel = () => {
				value.value = "车载"
				show.value = false
			}
			
			const success = () => {
				let obj = null
				list.value.map(item => {
					if(item.warehouseCode_dictText == value.value) {
						obj = item
					}
				})
				uni.setStorageSync('SelectWhNo' + userName.value, JSON.stringify(obj))
				show.value = false
				emit("checkVersion")
			}
			
			return {
				show,
				list,
				value,
				userName,
				getlist,
				SelectWhNoShow,
				radioGroupChange,
				cancel,
				success
			}
		}
	})
</script>

<style scoped  lang="less">
	.content{
		width: 100%;
		height: 100%;
		padding: 20rpx;
		font-size: 16px;
		.title{
			font-size: 20px;
			text-align: center;
		}
		.body{
			padding: 20rpx;
			font-size: 30px;
		}
		.but{
			display: flex;
			align-items: flex-end;
			justify-content: center;
			width: 100%;
			height: 130rpx;
		}
	}
</style>