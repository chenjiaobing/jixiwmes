<template>
	<view class="contentinput">
		<view class="left">
			<slot></slot>
		</view>
		<input type="text" :focus="isFocus" v-model="inputValue" @input="dataInput" @confirm="geDetails" :placeholder="placeholder" placeholder-class="placeholderclass"/>
		<image class="clear" src="../../static/cancel.png" mode="" @click="close"  v-show="inputValue != ''" ></image>
	</view>
</template>

<script>
	import { defineComponent, ref, watch } from 'vue'
	export default defineComponent({
		name: "search",
		props:{
			value: {
				type: String,
				default: ''
			},
			placeholder: {
				type: String,
				default: ''
			},
			isFocus: {
				type: Boolean,
				default: false
			}
		},
		emits: ['change', 'confirm'],
		setup(props, { emit }) {
			const inputValue = ref('')

			// Watch for value changes
			watch(() => props.value, (val) => {
				inputValue.value = val
			}, { immediate: true })

			const dataInput = (e) => {
				emit('change', inputValue.value)
			}

			const geDetails = () => {
				emit('confirm')
			}

			const close = () => {
				inputValue.value = ''
				emit('change', inputValue.value)
			}

			return {
				inputValue,
				dataInput,
				geDetails,
				close
			}
		}
	})
</script>

<style lang="less" scoped>
	.contentinput {
		width: 90%;
		height: 70rpx;
		margin: 20rpx auto;
		display: flex;
		border-radius: 40rpx;
		align-items: center;
		border: 1px solid #CCCCCC;
		position: relative;
		.left{
			text-align: center;
			height: 70rpx;
			line-height: 70rpx;
			padding: 0 10rpx;
		}
		.clear {
			position: absolute;
			top: 50%;
			right: 20rpx;
			transform: translateY(-50%);
			width: 40rpx;
			height: 40rpx;
		}
		input {
			flex: 1;
			height: 100%;
			// padding-left: 10rpx;
			font-size: 28rpx;
		}
		
		.placeholderclass{
			font-size: 26rpx;
		}
	}

</style>
