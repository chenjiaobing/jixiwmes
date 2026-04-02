<template>
	<view class="box" :style="$store.state.skin">
		<titleBar title="生产">
			<template slot="right">
				<view class="" style="font-size: 12px;" @click="Reporting">
					{{$t('异常上报')}}
				</view>
			</template>
		</titleBar>
		<search v-model="value" placeholder="请扫描加工单号" @confirm="loadData(1)"  :isFocus="focus2"></search>
		<detailCard v-for="(item,index) in data" :key="index">
			<template class="" slot="content">
				<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text"
					v-model="item[v.key]" fontSize='14' :color="v.key=='query03'? '#0793ff':'#000'" />
			</template>
			<template slot="btn">
				<myButton  title="确认" width="800rpx" @click="myClick(item)" ></myButton>
				<!-- <view style="width: 20rpx;height: 100%;" v-if="saoshengju != 'no'"></view> -->
				<!-- <myButton title="扫盛具" width="800rpx" v-if="saoshengju != 'no'"  @click="SXMClick(item)"></myButton> -->
			</template>
		</detailCard>
		<view class="" style="width: 100%;height: 30rpx; padding: 20rpx; color: aqua;font-size: 12rpx;text-align: right;">
			{{SXMList.length > 0?SXMList.length:""}}
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<view class="pageListitem" style="" v-for="(item,index) in SXMList">
				{{item}}
				<text class="iconfont icon-shanchu" @click="SXMListdelItem(item,index)"></text>
			</view>
		</scroll-view>
		<view class="contentinput" v-if="saoshengju != 'no'" >
			<input type="text" :focus="focus" v-model="value2" @confirm="SXMconfirm" placeholder-class="placeholderclass"/>
		</view>
		<Ywatermark></Ywatermark>
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				SXMList:[],
				value2:"",
				isSXM:false,
				focus2:true,
				focus:false,
				value: '',
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum: 3, // 总页数
				status: 'more',
				data: [],
				Domlist: [{
					text: '物料编码',
					key: 'workGoodsNo',
					type: 'text'
				}, {
					text: '物料描述',
					key: 'materialName',
					type: 'text'
				}, {
					text: '工单号',
					key: 'workNo',
					type: 'text'
				}, {
					text: '加工数量',
					key: 'planNum',
					type: 'text'
				}, {
					text: '收货数量',
					key: 'imNum',
					type: 'input'
				}, {
					text: '每箱数量',
					key: 'everyBoxNum',
					type: 'input'
				}, {
					text: '工厂',
					key: 'factory',
					type: 'input'
				}, {
					text: '库存地点',
					key: 'lgort',
					type: 'input'
				}, {
					text: '生产批次',
					key: 'proBatchNo',
					type: 'input'
				}, {
					text: '入库批次',
					key: 'imBatchNo',
					type: 'input'
				}, ],
				saoshengju:'',
			}
		},
		onLoad(e) {
			console.log(e);
			this.saoshengju = e.saoshengju
		},
		onShow() {
			// this.loadData(1)
		},
		methods: {
			SXMListdelItem(item,index){
				let that = this
				this.$refs.uniModel.open({
					title: this.$t('提示'),
					content: this.$t('是否确认删除'+ item),
					success(ev) {
						that.SXMList.splice(index,1)
					}})
			},
			SXMconfirm(){
				if(this.value2){
					if(this.SXMList.indexOf(this.value2) == -1){
						this.SXMList.push(this.value2)
					}else{
						uni.showToast({
							title: "箱码已扫过请不要重复扫描",
							icon:"none"
						})
					}
				}
				
				this.value2 = ""
				this.focus = false
				this.$nextTick(()=>{
					this.focus = true
				})
			},
			SXMClick(){
				this.focus2 = false
				this.focus = false
				this.$nextTick(()=>{
					this.focus = true
				})
				this.isSXM = true
			},
			loadData(e) {
				if (e == 1) {
					this.params.pageNo = 1;
					this.data = []
				}
				let data = {
					params: {
						workNo: this.value,
						...this.params
					}
				}
				uni.showLoading({
					title: '加载中',
					mask: true
				})
				this.$http.get('/busi/busiWork/queryByIdcj', data).then(res => {
					uni.hideLoading()
					uni.showToast({ title: this.$t(res.data.message), icon: 'none' })
					if(res.data.success){
						this.data = res.data.result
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
				if(this.isSXM){
					let boxidleng = this.SXMList.length
					let num = e.imNum/e.everyBoxNum
					console.log(Number(boxidleng), Number(num));
					if(Number(boxidleng) != Math.ceil(Number(num))){
						return uni.showToast({
								title: `箱码扫描数量不一致，请确认箱码:${boxidleng},箱数:${num}`,
								icon:"none"
							})
					}
				}
				if (!e.imNum) return uni.showToast({
					title: "请输入收货数量",
					icon:"none"
				})
				if (!e.everyBoxNum) return uni.showToast({
					title: "请输入每箱数量",
					icon:"none"
				})
				if (!e.factory) return uni.showToast({
					title: "请输入工厂",
					icon:"none"
				})
				if (!e.lgort) return uni.showToast({
					title: "请输入库存地点",
					icon:"none"
				})
				if (!e.proBatchNo) return uni.showToast({
					title: "请输入生产批次",
					icon:"none"
				})
				if (!e.imBatchNo) return uni.showToast({
					title: "请输入入库批次",
					icon:"none"
				})
				if (Number(e.everyBoxNum) <= 0) return uni.showToast({
					title: "每箱数量必须大于0",
					icon:"none"
				})
        // if(this.saoshengju != 'no'){
        //   if(this.SXMList.length > 0){
        //   }else{
        //     return uni.showToast({
        //       title: `请扫描盛具`,
        //       icon:"none"
        //     })
        //   }
        // }
				let that = this
				this.$refs.uniModel.open({
					title: this.$t('提示'),
					content: this.$t('是否确认装箱数据'),
					success(ev) {
						let params= {
							...e,
							attr1:that.isSXM?that.SXMList.join(','):null
						}
						that.$http.post('/busi/busiWork/busiimboxcj', params).then(res => {
							uni.showToast({ title: that.$t(res.data.message), icon: 'none' })
							if(res.data.success){
								uni.navigateTo({
									url:`/pages/lw/freeze/SelectPrintData? listType=dayin&title=打印& search=&button=&content=供应商,物料编码,物料名称,批次,单位,箱码,数量&result=`+ JSON.stringify(res.data.result)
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
				this.params.pageNo++
				this.loadData(2)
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
		.pageListitem{
			width: 90%;
			margin: 10rpx auto;
			box-shadow: 0px 0px 6px #ccc;
			border-radius: 20rpx;
			line-height: 50rpx;
			padding-left: 20rpx;
			.iconfont{
				font-size: 35rpx;
				color: #f00;
				float: right;
				margin-right: 30rpx;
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
			.left{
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
			
			.placeholderclass{
				font-size: 26rpx;
			}
		}
</style>
