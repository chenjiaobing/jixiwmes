<template>
	<view class="task-wrapper">
		<view>
			<view class="text-input-box">
				<view>
					上线计划号：
				</view>
				<input type="text" placeholder="请输入上线计划号" v-model="planNo" :disabled="true" />
			</view>
			<view class="text-input-box">
				<view>
					VIN:
				</view>
				<input type="text" placeholder="请输入VIN" v-model="vin" :focus="focusVin" />
			</view>
			<view class="text-input-box">
				<view>
					RFID:
				</view>
				<input type="text" placeholder="请输入RFID" v-model="rfid" :focus="focusRfid" />
			</view>
			<view class="aaaa">
				<!-- <button :disabled="buttonFlag" class="cu-btn bg-green shadow" @tap="doSearch">
          确认绑定
        </button> -->
				<view class="total-num">
					合计:<text>{{showList.length}}</text>
				</view>
			</view>
			<view class="mid-line"></view>
			<view class="footer">
				<view class="footer-t1">
					计划号
				</view>
				<view class="footer-t2">
					VIN
				</view>
				<view class="footer-t3">
					RFID
				</view>
			</view>
			<view class="footer" v-for="(item,index) in showList" :key="index">
				<view class="footer-b1">
					{{item.mesNo}}
				</view>
				<view class="footer-b2">
					{{item.vin}}
				</view>
				<view class="footer-b3">
					{{item.epc}}
				</view>
			</view>
		</view>
		<scan></scan>
		<Ywatermark></Ywatermark>
	</view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import {
		dateFormat
	} from '@/common/util/tools.js'
	import {
		debounce
	} from '@/common/util/tools.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				buttonFlag: false,
				planNo: '',
				vin: '',
				rfid: '',
				showList: [],
				stackNo: '',
				focusRfid: false,
				focusVin: false

			}
		},
		onLoad() {
			this.focusChang('2')
		},
		onShow() {
			this.$store.commit("SET_RFID_TYPE", '')
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		watch: {
			vin: {
				handler(val) {
					if (val) {
						this.checkPlanNo()
					}
				},
			},
			rfid(val) {
				if (val) {
					console.log(val.length)
					if (val.length > 12) {
						setTimeout(() => {
							this.doSearch()
						}, 500)
					}
				}
			}

		},
		methods: {
			registerBroa() { // 仓位
				console.log("获取焦点")
			},
			doSearch() {
				console.log('我按下enter了')
				if (!this.planNo) {
					tip.error('请输入计划号')
					return
				}
				if (!this.vin) {
					tip.error('请输入VIN')
					return
				}
				if (!this.rfid) {
					tip.error('请输入RFID')
					return
				}
				this.buttonFlag = true
				this.$http.post('/busi/busiMesJoinEpc/addBinding', {
					mesNo: this.planNo,
					vin: this.vin,
					epc: this.rfid
				}).then(res => {
					this.planNo = ''
					this.vin = ''
					this.rfid = ''
					if (res.data.success) {
						this.getRfidList1()
						this.focusChang('2')
					} else {
						tip.error(res.data.message)
					}
					this.buttonFlag = false
				})

			},
			getScanId(id, newRssi) {
				if (id) {
					console.log(id, '监听事件')
					this.rfid = id
				}
			},
			getRfidList: debounce(function() {
				this.getRfidList1()
			}, 1000),
			getRfidList1() {
				this.$http.get('/busi/busiMesJoinEpc/list', {
					params: {
						mesNo: this.planNo,
						column: 'updateTime',
						order: 'desc'
					}
				}).then(res => {
					if (res.data.success) {
						this.showList = res.data.result.records
					} else {
						tip.error(res.data.message)
					}
				})
			},
			checkPlanNo: debounce(function() {
				this.checkVIN()
			}, 1000),
			checkVIN() {
				this.$http.get('/busi/busiMesJoinEpc/getVin', {
					params: {
						vin: this.vin
					}
				}).then(res => {
					if (res.data.success) {
						this.planNo = res.data.result.mesNo
						this.vin = res.data.result.vin
						this.getRfidList1()
						this.focusChang('1')
					} else {
						this.planNo = ''
						this.vin = ''
						tip.error(res.data.message)
					}
				})
			},
			focusChang(type) {
				if (type == '1') {
					this.focusRfid = false
					this.$nextTick(() => {
						this.focusRfid = true
					})
				} else if (type == '2') {
					this.focusVin = false
					this.$nextTick(() => {
						this.focusVin = true
					})
				}
			},
			pickRfid(id) {
				let preAll = this.$store.getters.rfidPre
				let flag = true
				outer: for (let name in preAll) {
					let arr = name.split(',')
					for (let i = 0; i < arr.length; i++) {
						let item = arr[i]
						let pre = id.substring(0, item.length)
						if (item.indexOf(pre) != -1) {
							flag = false
							console.log(pre, 'pre')
							if (preAll[name] == 'TP') {

								console.log(item, '托盘码')
								break outer
							} else if (preAll[name] == 'SJ') {

								break outer
							} else if (preAll[name] == 'KW') {

								break outer
							}
						} else {
							console.log(name, item, '前缀')
						}
					}
				}
				if (flag) {
					console.log(id, '商品码')
				}
			},
		}
	}
</script>

<style lang="less" scoped>
	.mid-line {
		width: 700rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
	}

	.footer {
		display: flex;
		justify-content: space-between;
		font-size: 28rpx;
	}

	.footer-t1,
	.footer-t2,
	.footer-t3 {
		margin-top: 20rpx;
	}

	.footer-b1,
	.footer-b2,
	.footer-b3 {
		font-size: 20rpx;
		padding-top: 15rpx;
	}

	.footer-b4 {
		color: green;
		padding-top: 15rpx;
	}

	.footer-b5 {
		color: red;
		padding-top: 15rpx;
	}

	.footer-t1 {
		margin-left: 50rpx;
		width: 100rpx;
		text-align: center;
	}

	.footer-b1 {
		width: 260rpx;
		text-align: center;
	}

	.footer-t2 {
		margin-left: 20rpx;
	}

	.footer-b2 {
		margin-right: 153rpx;
		margin-left: 40rpx;
		width: 80rpx;
		text-align: center;
	}

	.footer-t3 {
		padding-right: 30rpx;
	}

	.footer-b3 {
		padding-left: 10rpx;
		padding-right: 40rpx;
	}

	.aaaa {
		position: relative;

		.total-num {
			position: relative;
			// top: -40rpx;
			left: 500rpx;
		}
	}
</style>