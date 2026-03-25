<template>
	<view class="box" :style="$store.state.skin">
		<titleBar title="报工">
			<template slot="right">
				<view class="" style="font-size: 12px;" @click="Reporting">
					{{$t('异常上报')}}
				</view>
			</template>
		</titleBar>
		<search v-model="value" placeholder="请扫描加工工序" @confirm="loadData(1)" :isFocus="focus"></search>
		<search v-model="value2" placeholder="请扫描人员/设备/机台储位" @confirm="SXMconfirm" :isFocus="focus2"></search>
		<detailCard v-for="(item,index) in data" :key="index">
			<template class="" slot="content">
				<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"
					fontSize='14' :color="v.key=='query03'? '#0793ff':'#000'" />
			</template>
		</detailCard>
		<view class=""
			style="width: 100%;height: 30rpx; padding: 20rpx; color: aqua;font-size: 12rpx;text-align: right;">
			{{SXMList.length > 0?SXMList.length:""}}
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30">
			<view class="pageListitem" style="" v-for="(item,index) in SXMList">
				<text class="iconfont icon-shanchu" @click="SXMListdelItem(item,index)"></text>
				<text class="iconfont icon-jiqishebei iconfontS" v-if="item.query07 == '1'">人员:</text>
				<text class="iconfont icon-dianlirenyuan iconfontS" v-else-if="item.query07 == '2'">设备:</text>
				<text class="iconfont icon-jizhuangxiang iconfontS" v-else-if="item.query07 == '3'">机台储位:</text>
				{{item.query05}} (
				{{item.query06}})
			</view>
		</scroll-view>
		<view class="but">
			<view :class="item == '暂停'?'red':''" v-for="item,index in butLsit" :key="index" @click="myClick(item)">
				{{item}}</view>
		</view>
		<Ywatermark></Ywatermark>
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				butLsit: [],
				SXMList: [],
				value2: "",
				isSXM: false,
				focus2: false,
				focus: true,
				value: '',
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum: 3, // 总页数
				status: 'more',
				data: [],
				Domlist: [{
					text: '工序号',
					key: 'query05',
					type: 'text'
				}, {
					text: '工序名称',
					key: 'query06',
					type: 'text'
				}, {
					text: '物料编码',
					key: 'query07',
					type: 'text'
				}, {
					text: '物料名称',
					key: 'query08',
					type: 'text'
				}, {
					text: '数量',
					key: 'query09',
					type: 'input'
				}, {
					text: '不良品数量',
					key: 'query20',
					type: 'input'
				}]
			}
		},
		onShow() {},
		methods: {
			SXMListdelItem(item, index) {
				let that = this
				this.$refs.uniModel.open({
					title: this.$t('提示'),
					content: this.$t('是否确认删除' + item.query05),
					success(ev) {
						that.SXMList.splice(index, 1)
					}
				})
			},
			SXMconfirm() {
				if (this.value2) {
					let i = '';
					this.SXMList.map(item => {
						if (item.query05 == this.value2) {
							i = item.query05
						}
					})
					if (i) {
						uni.showToast({
							title: "请不要重复扫描",
							icon: "none"
						})
					} else {
						let data = {
							params: {
								listType: "yuangong_shebei",
								query02: this.value2
							}
						}
						uni.showLoading({
							title: '加载中',
							mask: true
						})
						this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
							uni.hideLoading()
							uni.showToast({
								title: this.$t(res.data.message),
								icon: 'none'
							})
							if (res.data.success) {
								this.SXMList.push(res.data.result.records[0])
							}
						})
					}

				}
				this.value2 = ""
				this.SXMClick()
			},
			SXMClick() {
				this.focus = false
				this.focus2 = false
				this.$nextTick(() => {
					this.focus2 = true
				})
			},
			loadData(e) {
				if (e == 1) {
					this.params.pageNo = 1;
					this.data = []
				}
				let data = {
					params: {
						listType: "gongxu",
						query02: this.value
					}
				}
				uni.showLoading({
					title: '加载中',
					mask: true
				})
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					uni.hideLoading()
					uni.showToast({
						title: this.$t(res.data.message),
						icon: 'none'
					})
					if (res.data.success) {
						this.data = res.data.result.records
						if (res.data.result.records.length > 0 && res.data.result.records[0].query10) {
							this.butLsit = res.data.result.records[0].query10.split(',')
						}
						this.SXMClick()
					}
				})
			},
			// 异常上报
			Reporting() {
				let path = this.$router.history.current.path + '/' + this.urlParam.listType
				let query = this.$router.history.current.query
				if (query) {
					query = JSON.stringify(query)
				}
				uni.navigateTo({
					url: `/pages/newPro/reportAbnormal/reportAbnormal?path=${path}&query=${query}`
				});
			},
			myClick(e) {
				let that = this
				let data = this.data[0]
				if (!data.query09) return uni.showToast({
					title: "请输入数量",
					icon: "none"
				})
				let shebei = []
				let renyuan = []
				let chuwei = []
				that.SXMList.map(item => {
					if (item.query07 == 1) {
						renyuan.push(item.query05)
					} else if (item.query07 == 2) {
						shebei.push(item.query05)
					} else if (item.query07 == 3) {
						chuwei.push(item.query05)
					}
				})
				if (e == '开工') {
					if (chuwei.length == 0) return uni.showToast({
						title: "请扫描机台储位",
						icon: "none",
						duration: 5000
					})
				}
				if (e == '完工') {
					if (renyuan.length == 0) return uni.showToast({
						title: "请扫描人员",
						icon: "none",
						duration: 5000
					})
					if (shebei.length == 0) return uni.showToast({
						title: "请扫描设备",
						icon: "none",
						duration: 5000
					})
				}
				this.$refs.uniModel.open({
					title: this.$t('提示'),
					content: this.$t('是否确认' + e),
					success(ev) {
						let params = {
							...data,
							query10: renyuan.join(','),
							query11: shebei.join(','),
							query12: e,
							query15: chuwei.join(','),
						}
						that.$http.post('/busi/busiWork/saveworklog', params).then(res => {
							uni.showToast({
								title: that.$t(res.data.message),
								icon: 'none'
							})
							if (res.data.success) {
								that.data = []
								that.SXMList = []
								that.butLsit = []
								that.value = ''
								that.value2 = ''
								that.focus2 = false
								that.$nextTick(() => {
									that.focus = true
								})
							}
						})
					}
				})
			},
			// 分页
			scrollLower() {
				console.log(123123)
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				// this.params.pageNo++
				// this.loadData(2)
			},
		}
	}
</script>

<style lang="less" scoped>
	.box {
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;

		.pageList {
			overflow: hidden;
			flex: 1;
		}

		.pageListitem {
			width: 90%;
			margin: 10rpx auto;
			box-shadow: 0px 0px 6px #ccc;
			border-radius: 20rpx;
			line-height: 50rpx;
			padding-left: 20rpx;

			.icon-shanchu {
				font-size: 35rpx;
				color: #f00;
				float: right;
				margin-right: 30rpx;
			}

			.iconfontS {
				margin: 0 20rpx 0 10rpx;
				color: var(--primary-color);
			}
		}

		.but {
			width: 100%;
			height: 100rpx;
			display: flex;
			align-items: center;
			justify-content: space-around;
			margin-bottom: 20rpx;

			view {
				width: 32%;
				height: 80%;
				display: flex;
				align-items: center;
				justify-content: center;
				background-color: var(--primary-color);
				border-radius: 30rpx;
				color: #fff;
				font-size: 32rpx;

				&.red {
					background-color: red;
				}
			}
		}

	}

	.contentinput {
		width: 90%;
		height: 70rpx;
		margin: 20rpx auto;
		display: flex;
		border-radius: 40rpx;
		align-items: center;
		border: 1px solid #CCCCCC;
		position: relative;

		.left {
			text-align: center;
			height: 70rpx;
			line-height: 70rpx;
			padding: 0 10rpx;
		}

		.clear {
			position: absolute;
			top: 50%;
			right: 20rpx;
			transform: translateY(-50%);
			width: 40rpx;
			height: 40rpx;
		}

		input {
			flex: 1;
			height: 100%;
			padding-left: 10rpx;
			font-size: 28rpx;
		}

		.placeholderclass {
			font-size: 26rpx;
		}
	}
</style>