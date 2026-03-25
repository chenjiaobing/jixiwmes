<template>
	<view class="fatherBox">
		<titleBar title="选择维修设备" bgColor="#288af7"></titleBar>
		<view class="top-input1">
			<input type="text" placeholder="请输入或扫描设备编号" class="in-pd" v-model="macNo" placeholder-class="phcl"
				:focus="true" />

			<input type="text" placeholder="请输入或扫描设备名称" class="in-pd" v-model="macName" placeholder-class="phcl"
				:focus="false" />
		</view>
		<view class="details-repair">
			<view class="title">
				<view class="tileItem">
					设备编号
				</view>
				<view class="tileItem">
					设备名称
				</view>
				<view class="tileItem">
					设备类型
				</view>
			</view>

			<radio-group class="radioGroup">
				<view class="content" v-for="(item,index) in data" :key="index" @click="currentClick(item)">
					<view class="radioBox">
						<radio color="#2DCF8C" :value="item.id" :checked="currentId == item.id" />
					</view>
					<view class="items">
						<view class="item">
							{{item.macNo}}
						</view>
						<view class="item">
							{{item.macName}}
						</view>
						<view class="item">
							{{item.macType}}
						</view>
					</view>
				</view>

			</radio-group>
		</view>

		<view class="confirm-button" @click="confirmChoose">
			确定
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import {
		debounce
	} from '@/common/util/tools.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				flag: 0,
				status: 0,
				macNo: '',
				macName: '',
				data: [],
				objectNo: {},
				pageNo: 1,
				pageSize: 10,
				total: 0,
				checkedItem: {},
				currentId: '',
				isChecked: false
			}
		},
		watch: {
			macNo: {
				handler(val) {
					this.getMacList()
				}
			},
			macName: {
				handler(val) {
					this.getMacList()
				}
			}
		},
		onShow() {
			this.inMacNo = ''
			this.macRepairList = []
			this.getMacList()
		},

		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		onPullDownRefresh() {
			this.pageNo = 1
			this.total = 0
			this.macRepairList = []
			this.getMacList();
		},
		onReachBottom() {
			if (this.macRepairList.length < this.total) {
				this.pageNo++
				this.getMacList();
			}
		},
		methods: {
			currentClick(e) {
				this.currentId = e.id
				this.checkedItem = e
			},
			confirmChoose() {
				if (!this.checkedItem) return  tip.alert('操作失败', 'error')
				let pages = getCurrentPages()
				let prevPage = pages[pages.length - 2]
				prevPage.$vm.getChoose(this.checkedItem)
				uni.navigateBack({
					delta: 1 // 返回的页面数
				})
			},
			getMacList() {
				let data = {
					params: {
						macName: this.macName,
						macNo: this.macNo,
						pageNo: this.pageNo,
						pageSize: this.pageSize
					}
				}
				this.$http.get('/base/baseDevice/list', data).then(res => {
					this.data = res.data.result.records
				})
			},
		}
	}
</script>

<style lang="less" scoped>
	page {
		background-color: rgba(247, 247, 247, 100);
	}

	.fatherBox {
		position: relative;
		height: 100vh;

		.top-input1 {
			padding: 0 30rpx;

			input {
				background-color: #FFFFFF;
				width: 695rpx;
				height: 80rpx;
				border: 1px solid rgba(187, 187, 187, 100);
				padding: 10rpx 10rpx;
				margin-top: 30rpx;
				border-radius: 15rpx;
			}

			.in-pd {
				text-indent: 20rpx;
			}

			.phcl {
				padding-left: 30rpx;
				font-size: 28rpx;
				color: #ccc;

			}
		}



		.confirm-button {
			position: fixed;
			left: 50%;
			bottom: 50rpx;
			transform: translateX(-50%);
			width: 650rpx;
			height: 94rpx;
			margin: 0 auto;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			border-radius: 20rpx;
			display: flex;
			justify-content: center;
			align-items: center;
			font-size: 40rpx;
		}
	}

	.retu-icon {
		position: absolute;
		top: 50rpx;
		left: 10rpx;
		z-index: 10;
		width: 50rpx;
		height: 40rpx;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.card-box {
		width: 100%;
		height: 100rpx;
		// margin-top: -10rpx;
		padding-bottom: calc(10px + 40rpx);
		background-color: pink;
		position: relative;
		// image{
		// 	width: 100%;
		// 	height: 100%;
		// }
	}

	.task-center1 {
		position: absolute;
		top: 50rpx;
		left: 287rpx;
		font-size: 32rpx;
		color: #FFFFFF;
	}

	.details-repair {
		background-color: #FFFFFF;
		width: 710rpx;
		margin: 0 auto;
		margin-top: 30rpx;
		// position: relative;
		// top: -51rpx;
		padding: 20rpx 30rpx;

		.title {
			display: flex;
			padding-left: 15%;
			width: 100%;
			// background-color: pink;
			font-weight: 700;
			font-size: 32rpx;

			.tileItem {
				flex: 1;
				text-align: center;
				// background-color: #fff;
			}
		}

		.radioGroup {
			width: 100%;

			.content {
				display: flex;

				.radioBox {
					// background-color: skyblue;
					width: 15%;
					margin-top: 20rpx;
					text-align: center;
				}

				.items {
					flex: 1;
					display: flex;
					// background-color: pink;
					width: 100%;
					margin-top: 20rpx;
					font-size: 32rpx;

					.item {
						flex: 1;
						text-align: center;
						// background-color: pink;
					}
				}

			}
		}

	}
</style>
