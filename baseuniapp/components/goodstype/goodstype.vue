<template>
	<view class="goods-type" >
		<button :disabled="disabled" :class="orangeOrRed" @tap="goSecond()" >
			<view v-if="type1 !== true">
				{{name}}<text v-if="statusNum">({{state == 2 ? '' : '欠收:'}}{{num1}} {{unit}})</text><text style="color: red;">{{isYueku}}</text>
				<view class="triangle" v-if="state == 2 || flag == 1" ></view>
				<view class="triangle-text" v-if="state == 2">已检</view>
				<view class="triangle-text1" v-if="flag == 1">{{rightNum}}</view>
			</view>
			<view v-if="type1 == true">
				{{name}}<text v-if="statusNum">(欠翻：{{num1}} {{unit}})</text>:{{stackType}}
			</view>
		</button>
	</view>
</template>

<script>
	import { defineComponent, ref, computed } from 'vue'
	export default defineComponent({
		name: 'goodstype',
		props: {
			name: String,
			num: String,
			unit: String,
			rightNum: String,
			isSongjian: String,
			mianjianType: String,
			state: String,
			right: String,
			flag: Number,
			type: String,
			stackType: String,
			isYueku: String,
			disabled: {
				type: Boolean,
				default: false
			},
		},
		emits: ['goCheck'],
		setup(props, { emit }) {
			const num1 = ref(0)

			const statusNum = computed(() => {
				let number = new Number(props.num)
				num1.value = number.toFixed(0)
				return num1.value != 0
			})

			const type1 = computed(() => {
				return props.type == 'fanbao'
			})

			const orangeOrRed = computed(() => {
				return props.isSongjian == 1 ? 'orangeButton' : props.mianjianType == 'quanjian' ? 'redButton' : ''
			})

			const goSecond = () => {
				emit('goCheck')
			}

			return {
				num1,
				statusNum,
				type1,
				orangeOrRed,
				goSecond
			}
		}
	})
</script>

<style lang="less" scoped>
	.goods-type {
		button {
			width: 310rpx;
			line-height: 50rpx;
			border-radius: 15rpx;
			background-color: rgba(40, 138, 247, 100);
			color: rgba(255, 255, 255, 100);
			margin: 15rpx;
			padding: 10rpx 1px 10rpx 1px;
			font-size: 35rpx;
			font-weight: 600;
		}

		.orangeButton {
			background-color: rgba(255, 154, 59, 100);
		}
		.redButton {
			background-color: #FF0000;
		}
	}

	.check-btn {
		width: 690rpx;
		height: 374rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-left: 5rpx;
		display: flex;
		flex-wrap: wrap;
		justify-content: space-around;
		align-items: center;
		margin-top: 30rpx;

		button {
			width: 304rpx;
			height: 100rpx;
			border-radius: 20rpx;
			line-height: 100rpx;
			background-color: rgba(40, 138, 247, 100);
			color: #FFFFFF;
			text-align: center;
			margin: 10rpx 0;
			position: absolute;
			overflow: hidden;
		}
	}

	.triangle {
		width: 0;
		height: 0;
		border-color: #02D246 transparent transparent transparent;
		border-style: solid;
		border-width: 50px 0 0 50px;
		position: absolute;
		right: 0;
		top: 0;
		display: inline-block;
	}

	.triangle-text {
		padding: 5rpx 8rpx;
		color: #FFFFFF;
		position: absolute;
		right: 0;
		top: 0;
		font-size: 24rpx;
		height: 25px;
		line-height: 25px;
	}
	.triangle-text1 {
		padding: 10rpx 20rpx;
		color: #FFFFFF;
		position: absolute;
		right: 0;
		top: 0;
		font-size: 24rpx;
		height: 25px;
		line-height: 25px;
	}
</style>
