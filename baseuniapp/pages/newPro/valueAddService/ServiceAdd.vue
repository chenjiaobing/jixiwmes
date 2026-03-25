<template>
	<view class="box" :style="$store.state.skin">
		<title-bar :title="$t('增值服务添加')"></title-bar>
		<view class="itrme" v-for="(v,i) in Domlist" @click="ArrangeTextClick(v)">
			<ArrangeText v-model="obj[v.key]" :key="v.key" :type="v.type" :title="v.text" :item="v" fontSize='14'
				color='#000' class="ArrangeText_t" :isInteger='v.isInteger'/>
			<text v-if="v.click" :class="['iconfont','icon-xiangyoujiantou','jiantou']" />
		</view>
		<!-- <button class="but_t" @click="save">{{$t('添加')}}</button> -->
		<view class="submitForm">
			<view class="btn">
				<myButton title="添加" width="100%" @click="save"></myButton>
			</view>
		</view>
		<model ref='uniModel'></model>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				ceshiData:'',
				obj: {},
				CsTypeList: [],
				SupplyList: [],
				UnitList: [],
				Domlist: [{
					text: this.$t('来源类型编号'),
					key: 'costSNo',
					type: 'text',
					click: true
				}, {
					text: this.$t('来源类型名称'),
					key: 'costSName',
					type: 'text',
				}, {
					text: this.$t('来源类型描述'),
					key: 'costSDesc',
					type: 'text',
				}, {
					text: this.$t('计费对象编号'),
					key: 'costObjNo',
					type: 'text',
					click: true
				}, {
					text: this.$t('计费对象名称'),
					key: 'costObjName',
					type: 'text',
				}, {
					text: this.$t('来源数量'),
					key: 'costSoSum',
					type: 'inputNumber',
					isInteger:true
				}, {
					text: this.$t('来源单位'),
					key: 'costSoUnit',
					type: 'text',
					click: true
				}, {
					text: '',
					key: 'accessoryNo',
					type: 'file'
				}, {
					text: this.$t('备注'),
					key: 'attr1',
					type: 'textArea'
				}, ],
			};
		},
		onShow() {},
		methods: {
			uploadFileChange(e) {
				this.ceshiData = e
			},
			getNowFormatDate() {
				let date = new Date(),
					seperator1 = '-', //格式分隔符
					year = date.getFullYear(), //获取完整的年份(4位)
					month = date.getMonth() + 1, //获取当前月份(0-11,0代表1月)
					strDate = date.getDate() // 获取当前日(1-31)
				if (month >= 1 && month <= 9) month = '0' + month // 如果月份是个位数，在前面补0
				if (strDate >= 0 && strDate <= 9) strDate = '0' + strDate // 如果日是个位数，在前面补0

				let currentdate = year + seperator1 + month + seperator1 + strDate
				return currentdate
			},
			save() {
				if(!this.obj.costSNo) return uni.showToast({ title: this.$t('来源类型编号不能为空'), icon: 'none' })
				if(!this.obj.costObjNo) return  uni.showToast({ title: this.$t('计费对象编号不能为空'), icon: 'none' }) 
				if(!this.obj.costSoSum) return  uni.showToast({ title: this.$t('来源数量不能为空'), icon: 'none' })
				if(!this.obj.costSoUnit) return  uni.showToast({ title: this.$t('来源单位不能为空'), icon: 'none' })
				let data = {
					...this.obj,
					costSoDate:this.getNowFormatDate(),
					status:'未计算',
					costObjType:'sup'
				}
				console.log(data)
				let that = this
				this.$refs.uniModel.open({
					title: this.$t('提示'),
					// content: `是否为${this.obj.costObjName}添加${this.obj.costSNo}项目`,
					content: this.$t('是否为') + this.obj.costObjName + this.$t('添加') + this.obj.costSNothis + this.$t('项目'),
					success(e) {
						that.$http.post('/bms/bmsCostSource/add', data).then(res => {
							uni.showToast({ title: res.data.message, icon: 'none' })
							if (res.data.success) {
								that.obj = {}
								uni.navigateBack({
									delta: 1
								})
							}
						})

					}
				})
			},
			ArrangeTextClick(e) {
				if (e.click) {
					uni.navigateTo({
						url: `/pages/newPro/valueAddService/ServiceSearch?item=${JSON.stringify(e)}`
					})
				}
			},
			ArrangeTextChange(e, v) {
				if (v.key) {

				}
				console.log(e, v)
			},
		}
	}
</script>

<style lang="less" scoped>
	.box {
		width: 100%;
		height: 100vh;
		padding: 20rpx 30rpx;
		// display: flex;
		// flex-direction: column;

		.ArrangeText_t {
			width: 100%;
		}

		.itrme {
			width: 95%;
			// padding: 20rpx;
			margin: 0 auto;
			margin-top: 20rpx;
			// margin: 10rpx 0;
			display: flex;
			// align-items: center;
			border-bottom: 2rpx solid #eee;
		}

		.but_t {
			background-color: var(--primary-color);
			color: #fff;
			margin-top: 150rpx;
			width: 90%;
		}
		.submitForm {
			padding: 0 50rpx;
			padding-bottom: 50rpx;
		
			.btn {
				margin: 0 auto;
				// margin-top: 100rpx;
			}
		
		}
		.iconfont {
			line-height: 66rpx;
		}
	}
</style>
