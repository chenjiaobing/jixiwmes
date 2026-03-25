<template>
	<view class="box_Arrang">
		
		<!-- 文本 -->
		<view class="text row" v-if="type === 'text'" :style="{fontSize:fontSize +'px',color:color}">
			<view class="titleContainer">
				<view class="title" :style="{fontSize:titleSize +'px',color:titleColor}">{{title}}</view>
				<view class="infoIcon" v-if="info" @click="toggleInfo">
					<text class="iconfont icon-info-circle"></text>
					<view class="infoTooltip" v-if="showInfo">{{info}}</view>
				</view>
			</view>
			<view class="textRight" :style="{fontSize:contentSize +'px',color:contentColor}">
				<slot><view class="">{{value}}</view></slot>
			</view>	
		</view>
		<!-- 输入框 -->
		<view class="input row" v-if="type === 'input'">
			<view class="titleContainer">
				<view class="title" :style="{fontSize:titleSize +'px',color:titleColor}">{{title}}</view>
				<view class="infoIcon" v-if="info" @click="toggleInfo">
					<text class="iconfont icon-info-circle"></text>
					<view class="infoTooltip" v-if="showInfo">{{info}}</view>
				</view>
			</view>
			<view class="inputBox">
				<input type="text" v-model="inputValue" @input="dataInput" :placeholder="$t('请输入')" @confirm="confirm" :focus="focus"/>
			</view>
		</view>
		<!-- 数字输入框 -->
		<view class="input row" v-if="type === 'inputNumber'">
			<view class="titleContainer">
				<view class="title" :style="{fontSize:titleSize +'px',color:titleColor}">{{title}}</view>
				<view class="infoIcon" v-if="info" @click="toggleInfo">
					<text class="iconfont icon-info-circle"></text>
					<view class="infoTooltip" v-if="showInfo">{{info}}</view>
				</view>
			</view>
			<view class="inputBox">
				<input type="number" v-model="inputValue" @input="dataInput" :placeholder="$t('请输入/扫描')" @confirm="confirm" :focus="focus"/>
			</view>
		</view>
		<!-- 日期选择框 -->
		<view class="DatePicker row"  v-if="type === 'DatePicker'">
			<view class="titleContainer">
				<view class="title" :style="{fontSize:titleSize +'px',color:titleColor}">{{title}}</view>
				<view class="infoIcon" v-if="info" @click="toggleInfo">
					<text class="iconfont icon-info-circle"></text>
					<view class="infoTooltip" v-if="showInfo">{{info}}</view>
				</view>
			</view>
			<myDate v-model="inputValue" @input="dataInput" fields='day'></myDate>
		</view>
		
		<!-- 下拉选择框 -->
		<view class="DatePicker row"  v-if="type === 'downSearchInput'">
			<view class="titleContainer">
				<view class="title" :style="{fontSize:titleSize +'px',color:titleColor}">{{title}}</view>
				<view class="infoIcon" v-if="info" @click="toggleInfo">
					<text class="iconfont icon-info-circle"></text>
					<view class="infoTooltip" v-if="showInfo">{{info}}</view>
				</view>
			</view>
			<cuihaiCombox :candidates="item.list"  v-model="inputValue" :placeholder="$t('请选择')" @getValue="downSearchInput($event)"></cuihaiCombox>
		</view>
		
		<!-- 多文本框 -->
		<view class="textArea" v-if="type === 'textArea'">
			<view class="titleContainer">
				<view class="title" :style="{fontSize:titleSize +'px',color:titleColor}">{{title}}</view>
				<view class="infoIcon" v-if="info" @click="toggleInfo">
					<text class="iconfont icon-info-circle"></text>
					<view class="infoTooltip" v-if="showInfo">{{info}}</view>
				</view>
			</view>
			<textarea value=""  @input="dataInput()" v-model="inputValue" :placeholder="$t('请输入')" :focus="focus"/>
		</view>
		
		<!-- 单选框 -->
		<view class="radio" v-if="type === 'radio'">
			<view class="titleContainer">
				<view class="title" :style="{fontSize:titleSize +'px',color:titleColor}">{{title}}</view>
				<view class="infoIcon" v-if="info" @click="toggleInfo">
					<text class="iconfont icon-info-circle"></text>
					<view class="infoTooltip" v-if="showInfo">{{info}}</view>
				</view>
			</view>
			<view class="labelRadio">
				<view class="radioItem"  v-for="(v,index) in item.list" :key="index" @click="radioInput(v)">
					<text v-if="inputValue == v.value" :class="['iconfont','icon-webicon19','']" />
					<text v-else :class="['iconfont','icon-webicon206','']" />
					{{v.text}}
				</view>
			</view>
		</view>
		<!-- 上传文件 -->
		<view class="file" v-if="type === 'file'">
			<view class="titleContainer">
				<view class="title" :style="{fontSize:titleSize +'px',color:titleColor}">{{title}}</view>
				<view class="infoIcon" v-if="info" @click="toggleInfo">
					<text class="iconfont icon-info-circle"></text>
					<view class="infoTooltip" v-if="showInfo">{{info}}</view>
				</view>
			</view>
			<uploadFile  @change='uploadFileChange' ></uploadFile>
		</view>
		<!--  -->
		<view class="input row" v-if="type === 'popup'">
			<view class="titleContainer">
				<view class="title" :style="{fontSize:titleSize +'px',color:titleColor}">{{title}}</view>
				<view class="infoIcon" v-if="info" @click="toggleInfo">
					<text class="iconfont icon-info-circle"></text>
					<view class="infoTooltip" v-if="showInfo">{{info}}</view>
				</view>
			</view>
			<view class="inputBox">
				<input type="text" v-model="inputValue" @input="dataInput2" :placeholder="$t('请选择')" @click="clickInput" />
				<uni-popup ref="popup" type="bottom">
					<view class="popupcen">
						
					</view>
				</uni-popup>
			</view>
		</view>
	</view>
</template>

<script>
	import { defineComponent, ref, watch, onMounted } from 'vue'
	export default defineComponent({
		name:"ArrangeText",
		props:{
			type: String,
			title: String,
			value: [String, Number],
			fontSize: [String, Number],
			color: String,
			previewData: [Object, Array],
			contentSize: [String, Number],
			titleSize: [String, Number],
			titleColor: String,
			contentColor: String,
			item: Object,
			isInteger: Boolean,
			inputIndex: [String, Number],
			aa: [String, Number],
			info: String
		},
		emits: ['change', 'confirm'],
		setup(props, { emit }) {
			const inputValue = ref('')
			const focus = ref(false)
			const popup = ref(null)
			const showInfo = ref(false)
			
			const toggleInfo = () => {
				showInfo.value = !showInfo.value
			}

			// Watch for value changes
			watch(() => props.value, (val) => {
				inputValue.value = val	
				if(val == '其他'){
					inputValue.value = ''	
					if(props.item) {
						props.item.type = 'input'
					}
				}
			}, { immediate: true })

			// Watch for inputIndex changes
			watch(() => props.inputIndex, (newN, oldN) => {
				if(props.aa != 0) return;
				if (newN == props.item?.index) {
					focus.value = true
				} else {
					focus.value = false
				}
			}, { immediate: true, deep: true })

			// Mounted lifecycle
			onMounted(() => {
				if(!inputValue.value && props.item && props.item.defaultValue){
					inputValue.value = props.item.defaultValue
				}
			})

			const setFocus = (type) => {
				focus.value = !type
				setTimeout(() => {
					focus.value = type
				}, 0)
			}

			const uploadFileChange = (e) => {
				inputValue.value = e.join(',')
				dataInput(e)
			}

			const radioInput = (e) => {
				inputValue.value = e.value
				dataInput(e)
			}

			const downSearchInput = (e) => {
				inputValue.value = e
				dataInput()
			}

			const dataInput = () => {
				let num = inputValue.value
				if(props.isInteger){
					num = num.replace(/[^\d]/g,'').replace(/^0{1,}/g,'')
				}
				emit('change', num)
			}

			const confirm = () => {
				emit('confirm')
			}

			const dataInput2 = () => {
				emit('change', inputValue.value)
			}

			const clickInput = () => {
				// Handle click input logic
			}

			return {
				inputValue,
				focus,
				popup,
				showInfo,
				toggleInfo,
				setFocus,
				uploadFileChange,
				radioInput,
				downSearchInput,
				dataInput,
				confirm,
				dataInput2,
				clickInput
			}
		}
	})
</script>

<style lang="less" scoped>
	.box_Arrang {
		width: 100%;
		// margin-bottom: 10rpx;
		.titleContainer {
			display: flex;
			align-items: center;
			.title {
				text-align:justify;
				text-justify:distribute-all-lines;
				text-align-last:justify;
				width:180rpx;
			}
			.infoIcon {
				position: relative;
				margin-left: 8rpx;
				text {
					font-size: 24rpx;
					color: #4A90E2;
				}
				.infoTooltip {
					position: absolute;
					left: 100%;
					top: 50%;
					transform: translateY(-50%);
					background-color: rgba(0, 0, 0, 0.8);
					color: #fff;
					padding: 12rpx 16rpx;
					border-radius: 8rpx;
					font-size: 24rpx;
					white-space: nowrap;
					z-index: 999;
					margin-left: 8rpx;
					box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.2);
					&::before {
						content: '';
						position: absolute;
						right: 100%;
						top: 50%;
						transform: translateY(-50%);
						border-top: 8rpx solid transparent;
						border-bottom: 8rpx solid transparent;
						border-right: 8rpx solid rgba(0, 0, 0, 0.8);
					}
				}
			}
		}
		.textRight{
			width:60%;
			text-align: right;
		}
		.row {
			width: 100%;
			font-size: 28rpx;
			display: flex;
			align-items: center;
			color: #000;
			justify-content: space-between;
			margin:15rpx 0 ;
			.inputBox {
				flex: 1;
				position: relative;
				text-align: right;
				height: 60rpx;
				display: flex;
				align-items: center;
				justify-content: flex-end;
				input {
					top: -10px;
					height: 100%;
					border: 1px solid #ccc;
					width: 60%;
					padding-right: 10px;
					caret-color:#000;
				}
			}
		}
		textarea{
			width: 100% !important;
			border: 2rpx solid #e3e3e3;
			height: 150rpx;
			margin-bottom: 30rpx;
			margin-top: 20rpx;
			padding: 10rpx;
			font-size: 26rpx;
			caret-color:#000;
		}
		
		.radio{
			display: flex;
			align-items: center;
			justify-content: space-between;
			.labelRadio{
				display: flex;
				align-items: center;
				.radioItem{
					display: flex;
					align-items: center;
					margin-right: 30rpx;
					.icon-webicon19,.icon-webicon206{
						font-size: 40rpx;
						color: var(--primary-color);
					}
				}
			}
		}
	}
</style>
