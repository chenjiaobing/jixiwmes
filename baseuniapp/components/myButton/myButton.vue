<template>
	<button @click="goSubmit" :disabled="disabled" class="btn" :style="{width: width,height: height}">
		{{title}}
	</button>
</template>

<script>
	import { defineComponent } from 'vue'
	export default defineComponent({
		name:"myButton",
		props:{
			title: {
				type: String,
				required: true
			},
			width: {
				type: String,
				default: '130px'
			},
			height: {
				type: String,
				default: '35px'
			},
			disabled: {
				type: Boolean,
				default:false
			}
		},
		emits: ['click'],
		setup(props, { emit }) {
			// 方法
			const goSubmit = () => {
				emit('click')
			}
			
			return {
				goSubmit
			}
		}
	})
</script>

<style lang="less" scoped>
	.btn {
		margin: 10rpx 0;
		background-color:var(--primary-color);
		color: #FFF;
		font-size: 14px;
	}

</style>
