<template>
	<view class="footer-info">
		<view class="ic1" v-for="(scan,index) in scanProcess" :key="index">
			<view class="icon1">
				<image v-if="scan.status == 1" src="../../static/arrowdown.png" mode=""></image>
				<image v-if="scan.status == 2" src="../../static/downblue.png" mode=""></image>
				<image v-if="scan.status == 3" src="../../static/downblack.png" mode=""></image>
			</view>
			<view :class="scan.status == 1 ? 'goods-code' : scan.status == 2 ? 'pallet-code' : 'tag-code'">
				{{scan.title}}<text class="text-red" v-if="scan.desc">({{scan.desc}})</text> <text
					class="text_particulars" v-if="scan.descs" @click="shows">({{scan.descs}})</text>
			</view>
		</view>
		<unipoPup ref="particulars" type="center" :maskClick="true">
			<view class="tiptext-tip-box">
				<view class="titles">
					<view>
						临时标签贴附标准
					</view>
					<view class="exit" @click="exit(refss)">
						X
					</view>
				</view>
				<view class="head-nav">
					<view :class="navIndex==0?'activite':''" @click="checkIndex(0)">托盘</view>
					<view :class="navIndex==1?'activite':''" @click="checkIndex(1)">纸箱</view>
					<view :class="navIndex==2?'activite':''" @click="checkIndex(2)">围板箱</view>
					<view :class="navIndex==3?'activite':''" @click="checkIndex(3)">料架</view>
					<view :class="navIndex==4?'activite':''" @click="checkIndex(4)">网箱</view>
				</view>
				<view class="content" v-if="navIndex==0">
					<image src="./tuopan.png"></image>
				</view>
				<view class="content" v-if="navIndex==1">
					<image src="./daiban.png"></image>
				</view>
				<view class="content" v-if="navIndex==2">
					<image src="./weibanxiang.png"></image>
				</view>
				<view class="content" v-if="navIndex==3">
					<image src=""></image>
				</view>
				<view class="content" v-if="navIndex==4">
					<image src=""></image>
				</view>
			</view>
		</unipoPup>
	</view>
</template>

<script>
	import unipoPup from '../uni-popup/uni-popup.vue'
	export default {
		components: {
			unipoPup
		},
		props: {
			scanProcess: Array,
		},
		data() {
			return {
				navIndex: 0,
			}
		},
		methods: {
			shows() {
				this.$refs.particulars.open();
			},
			checkIndex(index) {
				this.navIndex = index;
			},
			exit() {
				this.$refs.particulars.close()
			}
		}
	}
</script>

<style lang="less" scoped>
	.footer-info {
		font-size: 50rpx;
		margin-left: 5rpx;
	}

	.ic1,
	.ic2,
	.ic3,
	.ic4 {
		display: flex;
		align-items: center;

		image {
			width: 50rpx;
			height: 50rpx;

		}

		view {
			margin-top: 15rpx;
		}
	}

	.goods-code {
		color: rgba(189, 189, 189, 100);

	}

	.pallet-code {
		color: rgba(40, 138, 247, 100);
	}

	.text-red {
		color: #F43F3B;
	}

	.text-gray {
		color: rgba(189, 189, 189, 100);
	}

	.tiptext-tip-box {
		width: 600rpx;
		height: 700rpx;
		background-color: #FFFFFF;
		padding: 20rpx;
		border-radius: 20rpx;
		margin: 50rpx;

		.titles {
			font-size: 30rpx;
			display: flex;
			justify-content: space-between;
			align-items: center;

			.exit {
				width: 20px;
				text-align: center;
			}

			.exit:hover {
				border: 1px solid #CCCCCC;
			}
		}
	}

	.text_particulars {
		color: #409EFF;
	}

	.head-nav {
		font-size: 40rpx;
		margin: 20rpx auto;
		display: flex;
		justify-content: space-between;
		align-items: center;
		color: #CCCCCC;
	}

	.activite {
		color: #04c9c3;
	}

	.head-nav>view {
		padding-bottom: 10rpx;
	}

	.content {
		/* background: #008000; */
		height: 100%;
	}
</style>