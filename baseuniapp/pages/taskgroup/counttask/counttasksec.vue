<template>
	<view class="container">
		<view class="card-box">
			<view class="retu-icon" @click="goBack()">
				<image src="../../../static/left-arrow.png" mode=""></image>
			</view>
			<image src="../../../static/indexImage/backgroundBlue.png" mode=""></image>
			<view class="task-center">
				自主盘点
			</view>
			<view class="top-input1">
				<input type="text" placeholder="请输入/扫描仓位编码或托盘号查询" class="in-pd" v-model='zzPdNo'
					placeholder-class="phcl" @focus="registerBroa" @blur="destroyBroa" focus="true" />
			</view>
			<scan></scan>
		</view>
		<view v-if="zzPdList && zzPdList.length > 0" class="detail-info-boxs">
			<view v-for="(item,index) in zzPdList" :key="index">
				<view class="top-detail">
					<view class="task-type1">
						自主盘点
					</view>
					<view class="pandian-task">
						盘点任务(高架库)
					</view>
					<view class="right-report" @tap="abnormalReport(item)">
						异常上报
					</view>
				</view>
				<view class="mid-info">
					<view class="info-detail">
						仓位编码：<text>{{item.storageCode}}</text>
					</view>
					<view class="info-detail">
						托盘号：<text>{{item.stackNo}}</text>
					</view>
					<view class="info-detail">
						物料件号:<text>{{item.materialCode}}</text>
					</view>
					<view class="info-detail">
						物料名称：<text>{{item.materialName}}</text>
					</view>
					<view class="info-detail">
						批次：<text>{{item.produceBatchNo}}</text>
					</view>
					<view class="text-input-box">
						每箱数量：
						<input type="number" pattern="\d*" value="" v-model="item.everyBoxNum" />
					</view>
					<view class="text-input-box">
						盘点箱数：
						<input type="number" pattern="\d*" value="" v-model="item.chkBoxNum" />
					</view>
					<view class="text-input-box">
						零箱数：
						<input type="number" pattern="\d*" value="" v-model="item.zeroBoxNum" />
					</view>
				</view>
			</view>
			<button class="confirm-button" @tap="zzPdComplete()" :disabled="butDisable">
				确定
			</button>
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
				zzPdList: [],
				pageNo: 1,
				pageSize: 10,
				total: 0,
				zzPdNo: '',
				everyBoxNum: '',
				chkBoxNum: '',
				zeroBoxNum: '',
				butDisable: false,
				objectNo: {},
			}
		},
		watch: {
			zzPdNo: {
				handler(val) {
					this.getZzPdList(val)
				}
			},
		},
		onPullDownRefresh() {
			this.pageNo = 1
			this.total = 0
			this.zzPdList = []
			this.getZzPdList()
		},
		onReachBottom() {
			if (this.zzPdList.length < this.total) {
				this.pageNo++
				this.getZzPdList()
			}
		},
		onShow() {
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
			uni.hideLoading()
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		methods: {
			registerBroa() { // 仓位
				console.log("获取焦点")
			},
			destroyBroa() {
				console.log("失去焦点")
			},
			getScanId(id, newRssi) {
				if (id) {
					console.log(id, '监听事件')
					// this.pickRfid(id)
					this.zzPdNo = id
				}
			},
			pickRfid(id) {
				let preAll = this.$store.getters.rfidPre
				for (let name in preAll) {
					name.split(',').forEach(item => {
						let pre = id.substring(0, item.length)
						console.log(pre, 'pre')
						if (preAll[name] == 'TP') {
							this.zzPdNo = id
						} else if (preAll[name] == 'SJ') {

						} else if (preAll[name] == 'KW') {
							this.zzPdNo = id
						} else {
							console.log(item, '未匹配')
						}
					})
				}
			},
			// 获取列表
			getZzPdList: debounce(function() {
				if (!this.zzPdNo) {
					uni.stopPullDownRefresh()
					return
				}
				uni.showLoading({
					title: '加载中....'
				})
				this.$http.get('/base/webGapi/scanPdZzQrcode', {
					params: {
						qrcode: this.zzPdNo
					}
				}).then(res => {
					uni.hideLoading()
					if (res.data.success) {
						uni.stopPullDownRefresh()
						this.zzPdList = res.data.result
						for(let i=0;i < this.zzPdList.length;i++){
							this.zzPdList[i].zeroBoxNum = ''
							this.zzPdList[i].chkBoxNum = ''
							this.zzPdList[i].everyBoxNum = ''
						}
					} else {
						tip.alert(res.data.message, 'error')
					}
				})
			}, 1000),
			abnormalReport(item) {
				console.log(item, '我是item')
				this.objectNo.linkNo = item.uniqueNo
				this.objectNo.linkType = item.taskType
				this.objectNo.lineItemNo = item.lineItemNo
				this.objectNo.taskType = 'zzpd'
				console.log(this.objectNo, "我被点击了")
				// if(!this.objectNo.lineItemNo){
				// 	return
				// }
				this.goAbnormal()
			},
			goAbnormal() {
				let item1 = JSON.stringify(this.objectNo)
				console.log('我在这里')
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			zzPdComplete() {
				for(let i = 0; i < this.zzPdList.length; i++){
					let item = this.zzPdList[i]
					if(!item.everyBoxNum){
						tip.error("请填写每箱数量")
						return
					}
					if(!item.chkBoxNum && !item.zeroBoxNum){
						tip.error("请填写盘点箱数/零数")
						return
					}
				}
				this.butDisable = true
				this.$http.post('/base/webPapi/ZzPdFinish', {
					list01: this.zzPdList,
					pdType:'zizhupan'
				}).then(res => {
					if (res.data.success) {
						tip.success("操作成功")
						this.zzPdNo = ''
						this.zzPdList = []
						
						this.butDisable = false
					} else {
						tip.alert(res.data.message, 'error')
						this.butDisable = false
					}
				})
			},
			goBack() {
				uni.navigateBack(1)
			}
		}
	}
</script>

<style lang="less" scoped>
	page {
		background-color: rgba(247, 247, 247, 100);
	}

	.container {
		position: relative;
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
		height: 460rpx;
		margin-top: -10rpx;
		padding-bottom: calc(10px + 40rpx);
		position: relative;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.task-center {
		position: absolute;
		top: 50rpx;
		left: 306rpx;
		font-size: 32rpx;
		color: #FFFFFF;
	}

	.top-input1 {
		position: relative;
		top: -290rpx;
		left: 20rpx;

		input {
			background-color: #FFFFFF;
			width: 695rpx;
			height: 80rpx;
			border: 1px solid rgba(187, 187, 187, 100);
			padding: 10rpx 0;
			margin-top: 30rpx;
			border-radius: 15rpx;
		}
	}

	.in-pd {
		text-indent: 20rpx;
	}

	.phcl {
		padding-left: 30rpx;
		font-size: 28rpx;
		color: #dddddd;

	}

	.task-details {
		display: flex;
		justify-content: space-around;
		font-size: 30rpx;
		background-color: #FFFFFF;
		position: relative;
		top: -246rpx;
		line-height: 120rpx;
		border-top-right-radius: 50rpx;
		border-top-left-radius: 50rpx;

	}

	.task-text {}

	.detail-info-boxs {
		background-color: #FFFFFF;
		position: relative;
		top: -160rpx;
		width: 710rpx;
		padding-top: 20rpx;
		padding-left: 20rpx;
		padding-bottom: 20rpx;
		margin-left: 20rpx;
		border-radius: 20rpx;
		margin-bottom: 20rpx;
	}

	.top-detail {
		display: flex;
		padding-left: 9rpx;
		font-size: 28rpx;
		font-weight: bold;
	}

	.task-type1 {
		width: 125rpx;
		line-height: 45rpx;
		border-style: solid;
		border-width: 1px;
		text-align: center;
		border-radius: 10rpx;
		color: #FFFFFF;
		margin-right: 10rpx;
		background-color: #00A7F6;
	}

	.pandian-task {
		padding-top: 2px;
		margin-right: 200rpx;
	}

	.right-report {
		padding-top: 2px;
		color: #FF0000;
		font-weight: bold;
	}

	.text-input-box {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-top: 20rpx;
		text-align: end;
		font-size: 28rpx;
		padding: 0 12rpx;
		font-family: PingFangSC-regular;

		input {
			font-size: 30rpx;
			width: 300rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}
	}

	.phc {
		text-align: center;
	}

	.confirm-button {
		margin-top: 30rpx;
		width: 650rpx;
		height: 94rpx;
		margin-left: 10rpx;
		color: rgba(255, 255, 255, 100);
		background-color: rgba(40, 138, 247, 100);
		border-radius: 20rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		font-size: 40rpx;
	}
</style>
