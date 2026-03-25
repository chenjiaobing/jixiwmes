<template>
		<view class="cu-form-group">
			<view class="title">{{label}}</view>
		<picker @change="PickerChange" :value="index" :range-key="rangeKey" :range="dictOptions">
			<view class="picker">
				{{index>-1?dictOptions[index][rangeKey]:'请选择'}}
			</view>
		</picker>
		</view>
</template>

<script>
	import { defineComponent, ref, watch, onMounted, getCurrentInstance } from 'vue'
	export default defineComponent({
		name: 'MySelect',
		props: {
			dictCode: String,
			value: String,
			label:String,
			rangeKey:{type:String,default:'label'},
			valueKey:{type:String,default:'value'},
			searchUrl:String,
		},
		emits: ['input'],
		setup(props, { emit }) {
			const instance = getCurrentInstance()
			const globalProperties = instance.appContext.config.globalProperties
			
			// 响应式数据
			const dictOptions = ref([])
			const index = ref(-1)
			
			// 监听dictCode变化
			watch(() => props.dictCode, (newVal) => {
				initDictData()
			}, { immediate: true })
			
			// 监听value变化
			watch(() => props.value, (newVal) => {
				getIndex()
			})
			
			// 方法
			const initDictData = () => {
				//根据字典Code, 初始化字典数组
				if (props.searchUrl){
					globalProperties.$http.get(props.searchUrl,{"code":props.dictCode}).then(res=>{
						if(res.data.success){
							dictOptions.value = res;
							getIndex()
						}
					})
				}else{
					let code = props.dictCode;
					globalProperties.$http.get(`/sys/dict/getDictItems/${code}`).then(res=>{
						if(res.data.success){
							dictOptions.value = res.data.result;
							getIndex()
						}
					})
				}
			}
			
			const PickerChange = (e) => {
				index.value=e.detail.value
				if(index.value==-1){
					index.value=0
					emit('input',dictOptions.value[0][props.valueKey])
				}else{
					emit('input', dictOptions.value[index.value][props.valueKey]);
				}
			}
			
			const getIndex = () => {
				for (var i = 0; i < dictOptions.value.length; i++) {
					if (dictOptions.value[i].value == props.value) {
						index.value = i
						return
					}
				}
				index.value=-1
			}
			
			return {
				dictOptions,
				index,
				PickerChange
			}
		}
	})
</script>

<style>

</style>
