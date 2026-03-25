<template>
	<abnormalcondition></abnormalcondition>
</template>

<script>
	import { defineComponent } from 'vue';
	import abnormalcondition from '../abnormalcondition/abnormalcondition.vue';
	export default defineComponent({
		components: {
			abnormalcondition
		},
		setup() {
			return {
				// 返回需要在模板中使用的响应式数据和方法
			};
		}
	})
</script>

<style>

</style>
