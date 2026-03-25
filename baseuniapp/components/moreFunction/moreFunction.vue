<template>
	<view class="content" @click.stop>
		<view class="moreTitle" @click="chooseFun">
			<text class="iconfont icon-gengduo"></text>
		</view>
		<view class="moreBody" v-show="isShow">
			<view class="border"></view>
			<view class="moreContent">
				<view class="item" :class="{Selected: item.key == selectedKey}" @click="goPage(item)" v-for="(item, index) in option" :key="item.key">{{item.value}}</view>
			</view>	
		</view>
	</view>
</template>

<script>
	export default {
		name:"moreFunction",
		data() {
			return {
				selectedKey:'',
				isShow: false
			};
		},
		props:{
			option: {
				type: Array,
				required: true
			},
		},
		methods:{
			goPage(e) {
				this.selectedKey = e.key
				setTimeout(() => {
					this.$emit('click', e )
					this.chooseFun()
				},100)
			},
			chooseFun(e) {
				this.isShow =e == false?e:!this.isShow
			}
		}
	}
</script>

<style lang="less">
	.content {
		position: relative;
		.moreTitle {
		  width: 100rpx;
		  text-align: right;
		  padding: ;
		  // background-color: yellow;
		  color: white;
		  font-size: 16px;
		  .iconfont{
			  font-size: 50rpx;
		  }
		}
		.moreBody {
			position: absolute;
			right: 0;
			top: 30rpx;
			z-index: 1000;
			width: 200rpx;
			color: #000;
			display: flex;
			align-items: flex-end;
			justify-content: center;
			flex-direction: column;
			margin-top: 10rpx;
			.border{
				position: relative;
				top:2rpx;
				right: 2rpx;
				width: 0;
				height: 0;
				border-top: 15rpx solid transparent;
				border-right: 15rpx solid transparent;
				border-left: 15rpx solid transparent;
				border-bottom: 15rpx solid #FFFFFF;
			}
			.moreContent{
				box-shadow: 0 0 0 2rpx #e3e3e3;
				border-radius: 10rpx;
				background-color: #FFFFFF;
				padding: 20rpx 0;
				.item{
					padding: 0 20rpx;
					// text-align: center;
					text-align: center;
					font-size: 30rpx;
					min-height: 60rpx;
					line-height: 60rpx;
					// border-bottom: 1rpx solid #EBEEF5;
				}
				.Selected {
					background-color: var(--primary-color);
					color: #fff;
				}
			}
		}
	}

</style>
