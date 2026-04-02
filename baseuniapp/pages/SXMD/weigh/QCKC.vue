<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="期初入库"></titleBar>
		<u-form ref="uForm" class="Uform">
			<u-form-item label="仓位" label-width='200' prop="query1">
				<u-input v-model="form.query01" :placeholder="$t('请扫描仓位')" :focus="FocusObj.Focus1"
					@confirm="ScanConfirm(1)" />
			</u-form-item>
			<u-form-item label="序列号" label-width='200' prop="query2">
				<input v-model="query0222" :focus="FocusObj.Focus2" @input="shuruScanCode" ref="input"/>
			</u-form-item>
			<u-form-item label="重量" label-width='200' prop="query5">
				<u-input v-model="form.query05" :placeholder="$t('请扫描重量')" :focus="FocusObj.Focus5"
					@confirm="ScanConfirm(5)" />
			</u-form-item>
			<u-form-item label="" label-width='200' prop="query4">
				<view class="" style="display: flex;width: 100%;">
					<!-- <view class="" style="display: flex;width: 40%;">
						<view class="">库位属性</view>
						<view class="formItemBody2"  :style="{color:form.query03?'#000':'#bbb'}" @click="uInputClick2('SX_KUWEI_SHUXING')">
							{{form.query03?form.query03:$t('请选择')}}
						</view>
					</view> -->
					<view class="" style="display: flex;width: 60%;">
						<view class="">打印机</view>
						<view class="formItemBody2" :style="{color:form.query04.label?'#000':'#bbb'}"
							@click="uInputClick2('SX_DAYIN_JI')">
							{{form.query04.label?form.query04.label:$t('请选择')}}
						</view>
					</view>
				</view>
			</u-form-item>
			<view class="" style="margin-top: 20rpx;justify-content: fn;">
				<u-button type="primary" @click="save">确定</u-button>
			</view>
			<view class="hint">已扫箱数：{{data.length}}</view>
		</u-form>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower"
			v-if="data.length != 0">
			<view class="itemText" v-for="(v,i) in data"
				:style="{border:'1px solid #42b983',background:'rgba(66,185,131,0.1)'}">
				<text>{{v.query01}}</text>
				<text>{{v.query02}}</text>
				<text>{{v.query03}}</text>
				<u-icon name="close" style="position: absolute;right: 0rpx;top: 0rpx;color: red;padding-top: 10rpx;"
					@click="itemTextClose(v)"></u-icon>
			</view>
		</scroll-view>

		<view class="" style="flex:1;" v-else>
			<u-empty mode="list"></u-empty>
		</view>
		<u-toast ref="uToast" />
		<model ref='uniModel'></model>
		<u-select v-model="uSelectShow" z-index="10078" mode="single-column" :list="uSelectList"
			@selectConfirm="selectConfirm"></u-select>
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				query0222: "",
				oldScanEquip: '',

				warehouseCode: "",
				form: {
					query04: {}
				},
				FocusObj: {
					Focus1: true,
					Focus2: false,
					Focus5: false,
					Focus20: false
				},
				Domlist: [{
					text: '叉板铭板',
					key: 'query34',
					type: 'text',
				}, {
					text: '入库日期',
					key: 'query03',
					type: 'text',
				}, {
					text: '数量',
					key: 'query02',
					type: 'text',
				}, {
					text: '重量',
					key: 'query30',
					type: 'input',
					index: 0
				}],
				data: [],
				uSelectList: [],
				selectkey: "",
				uSelectShow: false
			};
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			if (uni.getStorageSync("SX_DAYIN_JI")) {
				this.form.query04 = uni.getStorageSync("SX_DAYIN_JI")
			}
		},
		methods: {
			shuruScanCode(e) {
				if ((e.detail.value.length - this.oldScanEquip.length) > 2) { //pda扫描的是多个字符（3个以上），自己输入是一个一个(有可能会有2个)
					let value = e.detail.value
					setTimeout(() => {
					  this.query0222 = ""
					  this.resetFocus('Focus2')
					}, 0);
					this.ces(value)
					this.oldScanEquip = ""
				} else {
					this.oldScanEquip = e.detail.value 
				}
			},
			ces(value) {
				let obj = utils.decode(value)
				let idj = -1
				this.data.map(item => {
					if (item.query01 == obj.query01 && item.query02 == obj.query02) {
						idj = value
					}
				})
				if (idj != -1 || !obj.query01) {
					this.music.error()
					if (idj != -1) {
						uni.showToast({
							title: "序列号重复",
							icon: 'none'
						})
					} else {
						uni.showToast({
							title: "序列号解析失败",
							icon: 'none'
						})
					}
					return
				}
				this.music.success()
				this.data.push({
					query01: obj.query01,
					query02: obj.query02,
					query03: obj.query03 ? obj.query03 : 1,
				})

				// let data = {
				// 	params: {
				// 		listType: 'SXsaoMiaoSN2',
				// 		query02: obj.query02, // 物料编码
				// 		query03: obj.query01, // 物料编码
				// 	}
				// }
				// this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
				// 	if (res.data.success) {
				// 		this.music.success()
				// 		this.data.push({
				// 			query01: obj.query01,
				// 			query02: obj.query02,
				// 			query03: obj.query03 ? obj.query03 : 1,
				// 		})
				// 	} else {
				// 		this.music.error()
				// 		uni.showToast({
				// 			title: "查询不到物料或序列号已操作过，请确认",
				// 			icon: 'none'
				// 		})
				// 	}

				// })
			},
			// 点击删除序列号
			itemTextClose(vb) {
				let that = this
				this.$refs.uniModel.open({
					title: '提示',
					content: "确认删除" + vb.query02 + "?",
					success(e) {
						if (e.confirm) {
							let arr = JSON.parse(JSON.stringify(that.data))
							that.data.map((item, index) => {
								console.log(item.query01, vb.query01, item.query02, vb.query02);
								if (item.query01 == vb.query01 && item.query02 == vb.query02) {
									that.data.splice(index, 1)
								}
							})
							console.log(arr);
							// that.data = arr
						}
					},
					cancel(e) {}
				})
			},
			// 下拉框选择后赋值
			selectConfirm(e) {
				if (this.selectkey == "SX_KUWEI_SHUXING") {
					this.form.query03 = e[0].value
				} else if (this.selectkey == "SX_DAYIN_JI") {
					uni.setStorageSync('SX_DAYIN_JI', e[0]);
					this.form.query04 = e[0]
				}
			},
			// 点击库位属性和打印机选择框
			uInputClick2(e) {
				this.selectkey = e
				this.$http.get('/sys/dict/getDictItems/' + e).then(res => {
					if (res.data.result.length > 0) {
						if (e == 'SX_KUWEI_SHUXING') {
							let arr = []
							res.data.result.map(item => {
								if (item.text == this.warehouseCode) {
									arr.push({
										value: item.value,
										label: item.value
									})
								}
							})
							this.uSelectList = arr
						} else {
							let arr = []
							res.data.result.map(item => {
								arr.push({
									value: item.value,
									label: item.text
								})
							})
							this.uSelectList = arr
						}
						this.uSelectShow = true
					}
				})
			},
			ScanConfirm2: utils.simpleDebounce(function(e, i) {
				if (!e) {
					return
				}
				let obj = utils.decode(e)
				if (!obj.query01) {
					this.form["query02"] = ""
					this.music.error()
					this.resetFocus('Focus2')
					uni.showToast({
						title: "序列号解析失败",
						icon: 'none'
					})
					return
				}
				let idj = -1
				this.data.map(item => {
					if (item.query01 == obj.query01 && item.query02 == obj.query02) {
						idj = e
					}
				})
				if (idj != -1) {
					this.form["query02"] = ""
					this.music.error()
					this.resetFocus('Focus2')
					uni.showToast({
						title: "序列号重复",
						icon: 'none'
					})
					return
				}

				let data = {
					params: {
						listType: 'SXsaoMiaoSN2',
						query02: obj.query02, // 物料编码
						query03: obj.query01, // 物料编码
					}
				}
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if (res.data.success) {
						this.data.push({
							query01: obj.query01,
							query02: obj.query02,
							query03: obj.query03 ? obj.query03 : 1,
						})
						this.form["query02"] = ""
						this.music.success()
						this.resetFocus('Focus2')
					} else {
						this.form["query02"] = ""
						this.music.error()
						this.resetFocus('Focus2')
						uni.showToast({
							title: "查询不到物料或序列号已操作过，请确认",
							icon: 'none'
						})
					}
				})

			}, 50),
			ScanConfirm(e) {
				if (!this.form.query01) return this.$refs.uToast.show({
					title: "请扫描仓位",
					type: 'error',
				})
				if (e == 1) {
					this.resetFocus("Focus2")
				}
			},
			save() {
				if (!this.form.query01) return this.$refs.uToast.show({
					title: "请扫描仓位",
					type: 'error',
				})
				// if(!this.form.query03) return this.$refs.uToast.show({title: "请选择库位属性",type: 'error',})
				if (!this.form.query04.label) return this.$refs.uToast.show({
					title: "请选择打印机",
					type: 'error',
				})
				if (this.data.length == 0) return this.$refs.uToast.show({
					title: "请扫描序列号",
					type: 'error',
				})

				// ATTR2：重量
				// ATTR3：仓库
				// ATTR4：物料
				// ATTR5：数量
				// MARK_NO：序列号
				// REMARK：仓位
				// LINK_TYPE：库位属性
				// LINK_LINE_ITEM_NO：打印机 
				this.data.map((item, index) => {
					item.attr4 = item.query01
					item.attr5 = item.query03
					item.markNo = item.query02
					item.attr2 = this.form.query05
					item.attr3 = this.warehouseCode
					item.remark = this.form.query01
					item.linkType = this.form.query03
					item.linkLineItemNo = this.form.query04.value
				})
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.post('/pda/pdaPost/addInitStock', this.data).then(res1 => {
					uni.hideLoading();
					this.$refs.uToast.show({ title: res1.data.message, type: 'error', })
					if (res1.data.success) {
						this.data = []
						this.form = {
							query04: this.form.query04
						}
						this.FocusObj = { Focus1: true, Focus2: false, Focus5: false, },
						this.music.success()
					} else {
						this.music.error()
					}
				})
			},
			resetFocus(e) {
				for (let key in this.FocusObj) {
					this.FocusObj[key] = false
				}
				this.$nextTick(() => {
					this.FocusObj[e] = true
				})
			},
		}
	}
</script>

<style lang="less" scoped>
	.content {
		width: 100%;
		height: 100vh;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;

		/deep/ .u-form-item {
			padding: 4rpx 0;
		}

		/deep/ .u-form-item--left__content__label {
			font-size: 40rpx;
		}

		.Uform {
			width: 90%;

			.formItemBody {
				width: 100%;
				height: 100%;
			}

			.formItemBody2 {
				flex: 1;
				margin-left: 10rpx;
			}
		}

		/deep/ .u-form-item {
			padding: 4rpx 0;
		}

		.hint {
			width: 100%;
			padding-right: 20rpx;
			font-size: 32rpx;
			color: var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
		}

		.pageList {
			overflow: hidden;
			flex: 1;

			.itemText {
				width: 90%;
				padding: 30rpx 10rpx 10rpx 10rpx;
				border-radius: 20rpx;
				border: 1px solid #eee;
				margin: 0 auto;
				margin-top: 10rpx;
				position: relative;
				display: flex;
				align-items: center;
				justify-content: space-between;
			}
		}

	}
</style>