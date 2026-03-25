<template>
	<view>
		<scroll-view :scroll-y="modalName==null" class="page" :class="modalName!=null?'show':''">
			<cu-custom bgColor="bg-gradual-pink" :isBack="true">
				<block slot="backText">{{back}}</block>
				<block slot="content">{{title}}</block>
			</cu-custom>
			<slot></slot>
		</scroll-view>
	</view>
</template>

<script>
	import { defineComponent } from 'vue'
	export default defineComponent({
		name: 'MyPage',
		props: {
			title: {
				type: String,
				default: '标题'
			},
			back: {
				type: String,
				default: '返回'
			},
			modalName:  {
				type: String,
				default: null
			},
		},
		setup(props) {
			// 方法
			
			return {
				// 返回需要在模板中使用的变量和方法
			}
		}
	})
</script>

<style>
</style>
