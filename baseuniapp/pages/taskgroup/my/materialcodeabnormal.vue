<template>
	<view class="task-wrapper">
		<view v-if="type == 'ycxx'" class="his-box" v-for="(item,index) in abDetail" :key="index"
			:class="item.data04Show=='是'?'border-black':'border-red'">
			<view class="info-detail">
				关联单号：<text>{{item.data01Show}}</text>
			</view>
			<view v-if="flag ==  index">
				<view class="info-detail">
					异常信息：<text>{{item.data02Show}}</text>
				</view>
				<view class="info-detail">
					操作人：<text>{{item.data03Show}}</text>
				</view>
				<view class="info-detail">
					操作时间：<text>{{item.data04Show}}</text>
				</view>
				<view class="pic-wrapper">
					<view class="pic-box" v-if="item.data04Show == '是'"
						v-for="(imgUrl) in item.data05Show ? item.data05Show.split(',') :[]">
						<image :src="imgUrl" mode=""></image>
					</view>
				</view>
			</view>
			<view class="footer-open" :class="item.data04Show =='否'? 'footer-blue' :'footer-red'"
				@tap="openMoreAbInfo(index)">
				{{flag ==  index ? "收起" : "展开"}}
			</view>
		</view>
		<view v-if="type == 'zygc'" class="his-box" v-for="(item,index) in abDetail" :key="index"
			:class="item.data04Show=='是'?'border-black':'border-red'">
			<view class="info-detail">
				库存类型：<text>{{item.data02Show}}</text>
			</view>
			<view v-if="flag ==  index">
				<view class="info-detail">
					托盘码：<text>{{item.data01Show}}</text>
				</view>
				<view class="info-detail">
					库存数量：<text>{{item.data03Show}}</text>
				</view>
				<view class="info-detail">
					库位：<text>{{item.data04Show}}</text>
				</view>
				<view class="pic-wrapper">
					<view class="pic-box" v-if="item.data04Show == '是'"
						v-for="(imgUrl) in item.data05Show ? item.data05Show.split(',') :[]">
						<image :src="imgUrl" mode=""></image>
					</view>
				</view>
			</view>
			<view class="footer-open" :class="item.data04Show =='否'? 'footer-blue' :'footer-red'"
				@tap="openMoreAbInfo(index)">
				{{flag ==  index ? "收起" : "展开"}}
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';

	export default {
		data() {
			return {
				isFold: true,
				open: false,
				abDetail: [],
				flag: -1,
				type: '',

			}
		},
		onLoad(option) {
			this.abDetail = JSON.parse(option.abDetail)
			this.type = option.type
		},
		methods: {
			openMoreAbInfo(index) {
				if (this.flag == index) {
					this.flag = -1
				} else {
					this.flag = index
				}
			},

		}
	}
</script>

<style lang="less" scoped>
	.his-box {
		width: 682rpx;
		font-size: 32rpx;
		padding: 0 15rpx;
		margin-top: 30rpx;
		margin-bottom: 30rpx;
		border: 1px solid rgba(187, 187, 187, 100);

		text {
			float: right;
		}
	}

	.border-black {
		border: 1px solid rgba(187, 187, 187, 100);
	}

	.border-red {
		border: 1px solid rgba(255, 0, 0, 100);
	}

	.footer-open {
		text-align: center;
		margin: 20rpx 0;
	}

	.footer-blue {
		color: rgba(40, 138, 247, 100);
	}

	.footer-red {
		color: rgba(255, 0, 0, 100);
	}

	.pic-wrapper {
		display: flex;
	}

	.pic-box {
		margin-top: 20rpx;
		margin-left: 20rpx;
		margin-bottom: 30rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		width: 202rpx;
		height: 184rpx;

		image {
			width: 100%;
			height: 100%;
		}
	}
</style>
