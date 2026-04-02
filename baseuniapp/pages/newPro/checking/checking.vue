<template>
	<view class="box" :style="$store.state.skin">
		<title-bar :title="$t('盘点')"></title-bar>
		<view class="searcher">
			<search v-model="value3" :isFocus="focus1" @confirm="getDetails(2)" :placeholder="$t('请扫描单号')" @close="clear1"></search>
			<search v-model="value1" :placeholder="$t('请输入/扫描仓位编码或托盘号查询')" @confirm="getDetails(1)" @close="clear2" :isFocus="focus2"></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard 
				v-for="(item,index) in data" 
				:key="index"  
				:title="item.query08" 
				:hasBtn="true" 
				:btnTitle="$t('盘点完成')" 
				:hasTab="true"
				:pdType="item.taskType == 'anpan'? $t('暗盘') : $t('明盘')"
				:bgColor="item.taskType == 'anpan'? '#00a7f6' : ''"
				:data="item"
				@click="goComplete(item)"
			>
				<template slot="title">
					<view class="title" style="white-space:nowrap">
						{{$t('储位')}}：{{item.sourceStorage}}
					</view>
				</template>
				<template slot="content">
							<ArrangeText type="text" title="盘点单号" v-model="item.taskNo"></ArrangeText>
							<ArrangeText type="text" title="托盘号" v-model="item.stackNo"></ArrangeText>
							<ArrangeText type="text" title="货品编码" v-model="item.materialCode"></ArrangeText>
							<ArrangeText type="text" title="货品名称" v-model="item.materialName"></ArrangeText>
							<ArrangeText type="text" title="数量" v-model="item.taskNum" v-if="item.taskType == 'mingpan'"></ArrangeText>
							<ArrangeText type="inputNumber" title="盘点数量" v-model="item.completeNum"></ArrangeText>
					<!-- <ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' :isInteger='v.isInteger'/> -->
				</template>
				
				<!-- <template slot="rightBtn">	
					<view class="btnText"  style="color: red;">
						异常上报
					</view>	
				</template> -->
			</detailCard>
			
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
		
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	export default {
		data() {
			return {
				focus1: true,
				title: '',
				value1: '',
				value2: '',
				value3: '',
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:0, // 总页数
				status: 'more',
				data: [],
				Domlist:[{
					text:this.$t('盘点单号'),
					key:'taskNo',
					type:'text'
				},{
					text:this.$t('托盘号'),
					key:'stackNo',
					type:'text'
				},{
					text:this.$t('货品编码'),
					key:'materialCode',
					type:'text'
				},{
					text:this.$t('货品名称'),
					key:'materialName',
					type:'text'
				},{
					text:this.$t('数量'),
					key:'taskNum',
					type:'text'
				},{
					text:this.$t('盘点数量'),
					key:'completeNum',
					type:'text'
				}]
			}
		},
		onLoad:function(options){
			this.title = options.orderId
			this.getDetails(1)

		},
		
		methods:{
			qingkong(){
				this.value1=''
				this.focus2 = true
			},
			scrollLower() {
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				this.params.pageNo++
				this.getDetails()
			},
			
			getDetails(e) {
				if(e == 2 && this.value3) {
					this.$nextTick(function(){
						this.focus2 = true
					})
				}
				 if(e == 1 || e == 2){this.params.pageNo = 1; this.data = [] }
				let data = {
					params:{
						qrcode:this.value1,
						taskNo:this.value3,
						query01:'wwc',
						...this.params
					}
				}
				 uni.showLoading({
				 	title: this.$t('加载中')
				 })
				 this.$http.get('/base/webGapi/scanPdQrcode',data).then(res => {
					 if(res.data.success) {
						uni.hideLoading()
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"
					 }
					 else{
						 uni.hideLoading()
					 	uni.showToast({
					 		title: res.data.message  ,
					 		icon: 'none'
					 	})
					 }
					 
				})
			},
			goComplete(e) {
				if(e.completeNum) {
					e.chkBoxNum = '1'
					e.zeroBoxNum = '0'
					e.everyBoxNum = e.completeNum
					// e.taskNum = Number(e.completeNum) 
					console.log(e,118)
					uni.showLoading({title: this.$t('请稍后'),mask: true});
					this.$http.post('/base/webPapi/pdFinish',e).then(res => {
						if (res.data.success) {
							uni.showToast({ title:this.$t('操作成功'), icon: 'none'})
							this.data = []
							this.qingkong()
							this.getDetails(1)
							this.focus2 = true
						} else {
							uni.showToast({ title:this.$t('操作失败'), icon: 'none'})
						}
						
					})	
				} else {
					uni.showToast({ title:this.$t('盘点数量不能为空'), icon: 'none'})
				}
			},
			clear(e) {
				this.data = []
				this.value1 = e
				this.getDetails()
			},
			clear1(e) {
				this.data = []
				this.value3 = e
				this.getDetails()
			},
			// clear2(e) {
			// 	this.data = []
			// 	this.value1 = e
			// 	this.getDetails()
			// },
			scrollLower() {
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				this.params.pageNo++
				console.log(this.params.pageNo,150)
				this.getDetails()
			},
			
			
		}

	}
</script>

<style lang="less" scoped>
	.box {
		width: 100%;
		height:100vh;
		display: flex;
		flex-direction: column;
		.title {
			width: 50%;
			height: 50rpx;
			font-size: 35rpx;
			text-align: center;
			margin-bottom: 20rpx;
			// background-color: pink;
		}
		.pageList {
			overflow: hidden;
			flex: 1;
		}
		
	}
</style>
