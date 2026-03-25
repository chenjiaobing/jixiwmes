<template>
	<view class="task-wrapper">
			<view class="task-location">
				<view class="sp-text">
					请扫描物料码
				</view>
			</view>
			<view class="locate-code">
				<view class="locate-title">
				   物料码：
				</view>
				<input @focus="registerBroa" @blur="destroyBroa" type="text" v-model="matCode" />
			</view>
			<scan @getScanId='getScanId'></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import scan from '@/components/scan.vue';
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				index:0,
				rfidList:[],
				matCode:'',
			}
		},
		onShow(){
				uni.$off('scan')
				let that = this
				uni.$on('scan', function(data) {
					that.getScanId(data.code)
				})
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		methods: {
			registerBroa() { // 仓位
					console.log("获取焦点")
					this.index = 1
				},
				destroyBroa() {
					console.log("失去焦点")
                    uni.navigateTo({
                    	url:'/pages/taskgroup/my/materialcodecheck?matCode=' + this.matCode
                    })
				},
				getScanId(id, newRssi) {
					if (id) {
						this.rfidList.push(id);
					}
				},
			
		}
	}
</script>

<style lang="less" scoped>
	.locate-code{
		display: flex;
		margin-top: 30rpx;
		input{
			border: 1px solid rgba(187, 187, 187, 100);
			height: 60rpx;
			width: 300rpx;
			margin-top: -6rpx;
			margin-left: 300rpx;
		}
	}
	.locate-title{
		width: 200rpx;
	}
	
</style>
