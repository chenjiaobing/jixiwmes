<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('装袋')"></titleBar>
		<view class="searcher">
			<search v-model="value2" :placeholder="$t('请输入袋号')" :isFocus="focus2" @confirm="getRising(1)">
				<view class="baggingCode">
					{{baggingCode}}
				</view>
			</search>
			<search v-model="value1" :placeholder="$t('请扫描面单单号')" :isFocus="focus1" @confirm="getChecked(1)"></search>
		</view>
		<view class="scan">
			{{$t('剩余未完成')}} <span class="num">{{this.data2.length}}</span>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<!-- :hasRadio="true"  @checkChange="checkChange"-->
			<detailCard :ref="'detailCard'+index" :data="item" v-for="(item,index) in data" :key="index">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text"
						v-model="item[v.key]" fontSize='14' />
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
		<view class="btn" v-if="hasBaggingCode">
			<myButton :title="$t('装袋结束')" width="100%" @click="myClick"></myButton>
		</view>
		<model ref='uniModel'></model>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				checkedArr: [],
				value1: '',
				value2: '',
				focus1: false,
				focus2: true,
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum: 0, // 总页数
				status: 'more',
				data: [],
				data2: [],
				baggingCode: '',
				hasBaggingCode: true ,
				Domlist: [{
					text: this.$t('面单号'),
					key: 'query01',
					type: 'text'
				}]
			}
		},
		onLoad() {
			this.loadData2()
			this.getdistCode()
			this.getdistCode2()
		},
		methods: {
			// 获取数据字典,是否添加装袋结束按钮
			getdistCode2() {
				this.$http.get('/sys/dict/getDictItems/bagging_config').then(res => {
					if (res.data.result.length > 0) {
						this.hasBaggingCode = false
					} else {
						this.hasBaggingCode = true
					}
				})
			},
			loadData(e) {
				if (e == 1) {
					this.params.pageNo = 1
					this.data = []
				}
				if (e == 2) {
					this.params.pageNo = 1
					this.data = []
					return false
				}
				if (!this.value2) return uni.showToast({
					title: this.$t('请先输入袋号'),
					icon: "none"
				})
				let data = {
					params: {
						listType: 'DZXQ',
						query02: this.baggingCode + this.value2,
					}
				}
				this.$http.get('/base/pdaGapi/getList', data).then(res => {
					if (res.data.success) {
						this.focus2 = false
						this.$nextTick(function() {
							this.focus1 = true
						})
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.data.map(item=>{
							item.query01 = item.query03
						})
						this.status = "noMore"
					}
				})
			},
			// 查询未完成列表
			loadData2() {
				this.data2 = []
				let data = {
					params: {
						listType: 'zhuangdai',
						query04:'wwc',
						pageNo: 1,
						pageSize: 100000000
					}
				}
				this.$http.get('/base/pdaGapi/getList', data).then(res => {
					if (res.data.success) {
						this.data2 = res.data.result.records
					}
				})
			},
			// 分页
			scrollLower() {
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				this.params.pageNo++
				this.loadData()
			},
			// 获取数据字典
			getdistCode() {
				this.$http.get('/sys/dict/getDictItems/baggingCode').then(res => {
					if (res.data.result.length > 0) {
						this.baggingCode = res.data.result[0].value
					} else {
						this.baggingCode = "DHW"
					}
				})
			},
			// 输入袋号
			getRising() {
				this.loadData(1)
			},
			// 扫描面单
			getChecked() {
				if (!this.value2) return uni.showToast({
					title: this.$t('请先输入袋号'),
					icon: "none"
				})
				if (!this.value1) return uni.showToast({
					title: this.$t('请先扫描面单'),
					icon: "none"
				})
				let data = {
					query19: this.value1,
					query20: this.baggingCode + this.value2,
					listType: 'zhuangdai'
				}
				let that = this
				uni.showLoading({
					title: this.$t('请稍后'),
					mask: true
				});
				that.$http.post('/base/pdaPapi/postdata2', data).then(res => {
					if(res.data.message == '该单人工放行中' || res.data.message == '该单查验中' || res.data.message == '该单人工审核中'){
						this.music.error()
						uni.hideLoading();
						this.$refs.uniModel.open({
							title: this.$t('提示'),
							content: res.data.message,
							cancelbtn:1,
							success(e) {
								that.loadData(1)
								that.value1 = ''
								that.focus1 = false
								that.$nextTick(function() {
									that.focus1 = true
								})
								that.checkedArr = []
							}
						})
						return
					}
					uni.showToast({
						title: res.data.message,
						icon: 'none'
					})
					if (res.data.success) {
						this.music.success()
						that.loadData(1)
						that.loadData2()
						that.value1 = ''
						that.focus1 = false
						that.$nextTick(function() {
							that.focus1 = true
						})
						that.checkedArr = []
					}
				})
			},
			myClick() {
				if (!this.value2) return uni.showToast({
					title: this.$t('请先输入袋号'),
					icon: "none"
				})
				let data = {
					params: {
						StackNo: this.baggingCode + this.value2
					}
				}
				let that = this
				this.$refs.uniModel.open({
					title: this.$t('提示'),
					content: this.$t('是否装袋完成'),
					success(e) {
						that.$http.get('/busi/busiOm/getuseStackNo', data).then(res => {
							uni.showToast({
								title: res.data.message,
								icon: 'none'
							})
							if (res.data.success) {
								that.loadData(2)
								that.value1 = ''
								that.value2 = ''
								that.focus1 = false
								that.$nextTick(function() {
									that.focus2 = true
								})
							}
						})

					}
				})
			},
			// getRising(){
			// 	let that = this
			// 	if(that.checkedArr.length > 0) {
			// 		if(that.value2) {
			// 			this.$refs.uniModel.open({
			// 				title:'提示',
			// 				content:'是否装袋到'+ this.baggingCode+that.value2,
			// 				success(e) {
			// 					if(e.confirm){
			// 						let strarr = []
			// 						that.checkedArr.map((item,index)=>{
			// 							strarr.push(item.query01)
			// 						})
			// 						let data = {
			// 							query19:strarr.join(','),
			// 							query20:that.baggingCode + that.value2,
			// 							listType:'zhuangdai'
			// 						}
			// 						uni.showLoading({title: '请稍后',mask: true});
			// 						that.$http.post('/base/pdaPapi/postdata2',data).then(res => {
			// 							uni.showToast({ title: res.data.message, icon: 'none'})
			// 							if(res.data.success){
			// 								that.loadData(1)
			// 								// that.getdistCode()
			// 								that.value1 = ''
			// 								that.value2 = ''
			// 								that.focus2 = false
			// 								that.$nextTick(function(){
			// 									that.focus1 = true
			// 								})
			// 								that.checkedArr = []
			// 							}
			// 						})
			// 					}
			// 				}
			// 			})
			// 		} else {
			// 			that.focus2 = false
			// 			that.$nextTick(function(){
			// 				that.focus2 = true
			// 			})
			// 			uni.showToast({
			// 				title: '请扫描/输入上架库位',
			// 				icon: 'none'
			// 			})
			// 		}
			// 	} else {
			// 		uni.showToast({
			// 			title:'请先选择要上架的货品',
			// 			icon: 'none'
			// 		})
			// 	}
			// },
			// getChecked(){
			// 	console.log(this.checkedArr,119)
			// 	if(!this.value1) {
			// 		uni.showToast({title:'请先扫描面单',icon:"none"})
			// 		this.focus1 = false
			// 		this.$nextTick(function(){
			// 			this.focus1 = true
			// 		})
			// 		return 
			// 	}
			// 	let hasValue1 = this.data.some((item,index) => {
			// 		return item.query01 == this.value1  
			// 	})
			// 	if(hasValue1) {
			// 		this.data.map((item,index) => {
			// 			if(item.query01 == this.value1 ){
			// 			   let hasChecked = this.checkedArr.some((v,i) => {
			// 				   return item.query01 == v.query01
			// 			   })
			// 			   if(!hasChecked) {
			// 				   this.$refs['detailCard' + index][0].checkChange()
			// 				   this.value1 = ''
			// 				   this.focus1 = false
			// 				   this.$nextTick(function(){
			// 				   		this.focus1 = true
			// 				   })
			// 			   } else {
			// 				   uni.showToast({
			// 						title: '该货品/箱码/托盘已选择，请重新扫描',
			// 						icon: 'none'
			// 				   })
			// 				   this.value1 = ''
			// 				   this.focus1 = false
			// 				   this.$nextTick(function(){
			// 						this.focus1 = true
			// 				   })
			// 			   }
			// 			} 
			// 		})
			// 	} else {
			// 		uni.showToast({
			// 			title: '不存在该货品/箱码/托盘，请重新扫描',
			// 			icon: 'none'
			// 		})
			// 		this.focus1 = false
			// 		this.$nextTick(function(){
			// 			this.focus1 = true
			// 		})
			// 	}
			// },
			// checkChange(e) {
			// 	if(e.status) {
			// 		this.checkedArr.push(e.item)
			// 	}else{
			// 		this.checkedArr.map((item,index)=>{
			// 			if(item.query01 == e.item.query01){
			// 				this.checkedArr.splice(index,1)
			// 			}
			// 		})
			// 	}
			// 	console.log(this.checkedArr,178)
			// },
		}
	}
</script>

<style lang="less" scoped>
	.box {
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;
		padding-bottom: 10rpx;

		.scan {
			padding: 0 30rpx;
			padding-bottom: 20rpx;
			color: #808080;
			display: flex;
			justify-content: flex-end;

			.num {
				line-height: 42rpx;
				color: #1890ff;
				margin: 0 10rpx;
			}
		}

		.pageList {
			overflow: hidden;
			flex: 1;
		}

		.btn {
			width: 90%;
			position: fixed;
			bottom: 15rpx;
			left: 50%;
			transform: translateX(-50%);
		}

		.baggingCode {
			margin-left: 20rpx;
		}
	}
</style>
