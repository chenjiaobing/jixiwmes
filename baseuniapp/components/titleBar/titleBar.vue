<template>
	<view class="title_Bar" @click.stop>
		<view class="content" :style="{background:bgColor?bgColor:'',color:fontColor?fontColor:''}">
			<view class="backIcon" >
				<text v-show="backIcon" class="iconfont icon-fanhuijiantou" @click="LeftClick()"/>
			</view>
			<view class="title">{{title}}</view>
			<view class="right">
				<slot name="right">
					<view v-show="showRight" class="btn" @click="errSubmit">{{rightBtn}}</view>
				</slot>
			</view>
		</view>
		<view class="posis"></view>
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	import { defineComponent, ref, getCurrentInstance } from 'vue'
	export default defineComponent({
		name:"titleBar", 
		props:{
			title: {
				type: String,
				required: true
			},
			backIcon: {
				type: Boolean,
				default: true
			},
			bgColor: {
				type:String,
			},
			fontColor: {
				type:String,
			},
			rightBtn: {
				type:String,
				default:"异常上报"
			},
			showRight: {
				type: Boolean,
				default: false
			}
		},
		setup(props) {
			const instance = getCurrentInstance()
			const globalProperties = instance.appContext.config.globalProperties
			
			// 组件引用
			const uniModel = ref(null)
			
			// 方法
			const navigateBack = () => {
				uni.navigateBack()
			}
			
			const errSubmit = () => {
				console.log('异常上报')
			}
			
			const LeftClick = () => {
				if(globalProperties.SYSTEM == 'SXMD'){
					uniModel.value.open({
						title:'提示',
						content:'是否确定退出',
						success(e) {
							if(e.confirm){
								let pages = getCurrentPages()
								let prevPage = pages[pages.length -2]
								if(prevPage.route == 'pages/index/index'){
									prevPage.$vm.tabbarIndex = prevPage.$vm.tabbarIndex
								}
								uni.navigateBack({
									delta: 1
								})
							}
						}
					})
				}else{
					let pages = getCurrentPages()
					let prevPage = pages[pages.length -2]
					if(prevPage.route == 'pages/index/index'){
						prevPage.$vm.tabbarIndex = prevPage.$vm.tabbarIndex
					}
					uni.navigateBack({
						delta: 1
					})
				}
			}
			
			return {
				uniModel,
				navigateBack,
				errSubmit,
				LeftClick
			}
		}
	})
</script>

<style lang="less" scoped>
	.title_Bar{
		overflow: hidden;
		min-height: 100rpx;
		padding-top: var(--status-bar-height);
		.posis{
			min-height: 100rpx;
		}
	}
	.content {
		padding-top: var(--status-bar-height);
		box-sizing: content-box;
		position: fixed;
		top: 0;
		left: 0;
		z-index: 1000;
		width: 100%;
		min-height: 100rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
		color: #FFF;
		background: var(--primary-color);
		font-size: 20px;
		.title {
			font-size: 18px;
			flex:1;
			min-height: 100rpx;
			display: flex;
			justify-content: center;
			align-items: center;
		}
		.backIcon {
			margin-left: 20rpx;
			width: 20%;
			min-height: 100rpx;
			display: flex;
			justify-content: flex-start;
			align-items: center;
			.iconfont{
				font-size: 40rpx;
			}
			// .img {
			// 	width: 40rpx;
			// 	height: 40rpx;
			// }
		}
		.right{
			display: flex;
			justify-content: flex-end;
			align-items: center;
			width: 20%;
			min-height: 100rpx;
			margin-right: 20rpx;
			.btn {
				font-size: 12px;
			}
		}
		
	}

</style>
