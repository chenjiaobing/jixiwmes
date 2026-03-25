<template>
	<view class="main" :class="{changeBorderColor: isChanged}">	
		<radio-group @change="radioChange">
			<view class="dataInfo">
				<view class="header">
					<view class="leftBox">
						<slot name="leftTab">
							<view class="tab" v-if="hasTab" :style="{backgroundColor: bgColor}">{{pdType}}</view>
						</slot>
					</view>
					
					<slot name="title">
						<view class="title" v-if="title">
							{{$t('商品名称')}}：{{title}}
						</view>
					</slot>
	
					
					<view class="radioBox">
						<slot name="rightBtn">
						    <radio color="#2DCF8C" :checked="isCheck" @click="checkChange" v-if="hasRadio"/>
						</slot>
					</view>
				</view>
				
				<slot name="content"></slot>
				
				<view class="footer">
					<slot name="btn">
						<myButton :title="btnTitle" width="500rpx" @click="myclick" v-show="hasBtn" :disabled="disabled"></myButton>
					</slot>
				</view>
			</view>
		</radio-group>
	</view>
</template>

<script>
	import { defineComponent, ref, watch, onLoad } from 'vue'
	export default defineComponent({
		name:"detailCard",
		props:{
			data: { // 卡片数据
				type: Object,
				default: ()=>{ return {}}
			},
			title: { // 卡片标题
				type: String,
				default: ''
			},
			hasBtn: { // 是否添加底部按钮
				type: Boolean,
				default: false
			},
			btnTitle: { // 底部按钮标题
				type: String,
				default: ''
			},
			hasRadio: { // 是否添加选择按钮
				type: Boolean,
				default: false
			},
			pdType: { // 左侧顶部文本值
			    type: String,
				default: ''
			},
			bgColor: { // 左侧顶部标签背景颜色
				type: String,
				default: ''
			},
			hasTab: { // 是否添加左侧顶部标签
				type: Boolean,
				default: false
			},
			isChanged: { // 是否改变边框颜色
				type: Boolean,
				default: false
			},
			disabled: { // 是否禁用底部按钮
				type: Boolean,
				default: false
			},
		},
		emits: ['clickEvent', 'click', 'radioChange', 'checkChange'],
		setup(props, { emit }) {
			// 响应式数据
			const isCheck = ref(false)
			
			// 生命周期钩子
			onLoad(() => {
				// onLoad 逻辑
			})
			
			// 监听 data 属性变化
			watch(() => props.data, (new__, old__) => {
				console.log('--------------')
				if(new__.check){
					isCheck.value = new__.check
				}
			}, { immediate: true, deep: true })
			
			// 方法
			const clickEvent = () => {
				emit('clickEvent', props.data)
			}
			
			const myclick = () => {
				emit('click', props.data)
			}
			
			const radioChange = () => {
				emit('radioChange')
			}
			
			const checkChange = () => {
				isCheck.value = !isCheck.value
				emit('checkChange', { item: props.data, status: isCheck.value })
			}
			
			return {
				isCheck,
				clickEvent,
				myclick,
				radioChange,
				checkChange
			}
		}
	})
</script>

<style lang="less" scoped>
	.main {
		margin: 0 auto;
		margin-bottom: 30rpx;
		width: 90%;
		padding: 20rpx;
		border: 1px solid #CCCCCC;
		border-radius: 20rpx;

		uni-radio-group {
			width: 100%;
			.dataInfo {
				width: 100%;
				
				.header {
					display: flex;
					justify-content: space-between;
					width: 100%;
					.leftBox {
						flex: 1;
						display: flex;
						justify-content: flex-start;
						margin-bottom: 20rpx;
						.tab {
							display: flex;
							justify-content: center;
							align-items: center;
							width: 90rpx;
							height: 45rpx;
							background-color: #3fca86;	
							border-radius: 10rpx;
							color: #fff;
						}
					}
					.title {
						width: 100%;
						height: 50rpx;
						text-align: center;
						font-size: 35rpx;
						text-align: center;
						margin-bottom: 20rpx;
						// background-color: pink;
					}
					.radioBox {
						flex: 1;
						display: flex;
						justify-content: flex-end;
						margin-bottom: 20rpx;
						// position: relative;
						// left: 300rpx;
						// bottom:10rpx
					}
				}
				
				.footer {
					display: flex;
					justify-content: center;
					align-items: center;
					width: 100%;
				}
				
				
			}
		}
			
		    
		// }
		
	}
	
	.changeBorderColor {
		border: 1px solid #3fca86;
		border-radius: 20rpx;
	}
</style>
