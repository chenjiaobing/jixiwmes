<template>
		<view class="cu-form-group" @click.native="timechange">
			<view class="title"><text class="text-red" v-if="required">*</text>{{label}}</view>
			<view class="" :style="{color:selected?'#000':'#bbb',width:'80%'}">{{selected?selected:placeholder}}</view>
			<!-- <input
				@click.native="timechange"
			  :placeholder="placeholder"
			   name="input"
			   v-model="selected"
			></input> -->
			<w-picker
			    :visible.sync="visible"
				ref="picker" 
			    mode="date" 
			    startYear="2020" 
			    endYear="2100"
				:value="value"
			    :fields="fields"
			    :confirm="confirm"
			 ></w-picker>
		</view>
</template>

<script>
	import { defineComponent, ref, watch, onMounted, getCurrentInstance } from 'vue'
	export default defineComponent({
		name: "AppSecelt",
		props:{
			placeholder:{
				type:String,
				default:'请选择',
				required:false
			},
			label:{
				type:String,
				default:'',
				required:false
			},
			fields:{
				type:String,
				default:'second',
				required:false
			},
			value:{
				type:String,
				required:false
			} ,
			required:{
				type:Boolean,
				default:false,
				required:false
			}
		},
		emits: ['input'],
		setup(props, { emit }) {
			const instance = getCurrentInstance()
			const globalProperties = instance.appContext.config.globalProperties
			
			// 响应式数据
			const visible = ref(false)
			const selected = ref('')
			// 组件引用
			const pickerRef = ref(null)
			
			// 监听value变化
			watch(() => props.value, (val) => {
				if(!val) {
					selected.value = ''
				} else {
					selected.value = val;
				}
			}, { immediate: true })
			
			// 方法
			const timechange = () => {
				pickerRef.value.show()
			}
			
			const confirm = (e, a, b) => {
				console.log(e, a, b);
				let backString = e.value;
				selected.value = e.value;
				emit('input', backString);
			}
			
			return {
				visible,
				selected,
				picker: pickerRef,
				timechange,
				confirm
			}
		}
	})
</script>
	
<style scoped>
	.cu-form-group{
		min-height: 45rpx;
		text-align: right;
		padding: 0;
		border: 1px solid #CCCCCC;
		width: 44%;
		.title{
			/* width: 100%; */
			
		}
	}
</style>