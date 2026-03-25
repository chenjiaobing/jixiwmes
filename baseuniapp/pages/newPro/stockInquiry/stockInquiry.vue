<template>
	<view class="box" :style="$store.state.skin">
		<titleBar title="库存查询"></titleBar>
		<view class="">
			<search v-model="value1" placeholder="请扫描库位/箱码" @confirm="getDetails1(1)" :isFocus="focus1" @close="clear1"></search>
			<search v-model="value2" placeholder="请扫描物料号/物料名称/箱码" @confirm="getDetails1(2)" :isFocus="focus2" @close="clear2"></search>	
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index">
				<template slot="content">
					<ArrangeText 
						v-for="(v,i) in Domlist" 
						:key="v.key" 
						:type="v.type" 
						:title="v.text" 
						v-model="item[v.key]"  
						:contentSize = "v.key=='data04Show' ? '18' : '14'"
					/>
				</template> 
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		onLoad:function(options){
			this.title = options.orderId
		},
		data() {
			return {
				value1:'',
				value2:'',
				focus1: true,
				focus2: false,
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:0, // 总页数
				status: 'more',
				data:[],
				Domlist:[{
					text:'货品编码',
					key:'data07Show',
					type:'text'
				},{
					text:'货品名称',
					key:'data01Show',
					type:'text'
				},{
					text:'批次',
					key:'data02Show',
					type:'text'
				},{
					text:'托码',
					key:'data04Show',
					type:'text'
				},{
					text:'库位编码',
					key:'data05Show',
					type:'text'
				},{
					text:'单位',
					key:'data06Show',
					type:'text'
				},
				{
					text:'数量',
					key:'data08Show',
					type:'text'
				}]
			}
		},
		onLoad() {
			// this.getDetails()
		},
		methods:{
			getDetails1(e){
				this.data = []
				this.params.pageNo = 1
				this.getDetails(e)
			},
			getDetails(e) {
				if(e == 1 && this.value1) {
					this.$nextTick(function(){
						this.focus2 = true
					})
				}
				uni.showLoading({
					title:'加载中....'
				})
				let data = {
					params: {
						reportType: 'KCCX',
						query01: this.value1,
						query02: this.value2,
						pageNo: this.params.pageNo,
						pageSize: this.params.pageSize
					}
				}
				this.$http.get('/base/report/query', data).then(res => {
					if (res.data.success) {
						uni.hideLoading()
						this.allNum = res.data.result.length
						this.data = [...this.data, ...res.data.result]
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
			scrollLower() {
				if (this.params.pageSize > this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				this.params.pageNo++
				this.getDetails()
			},
			clear1(e) {
				this.value1 = e
				this.getDetails1()
			},
			clear2(e) {
				this.value2 = e
				this.getDetails1()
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
		.pageList {
			overflow: hidden;
			flex: 1;
			.title {
				width: 100%;
				height: 80rpx;
				text-align: center;
				font-size: 40rpx;
				// background-color: pink;
			}
			.btn {
				// margin-top: 400rpx;
				position: fixed;
				bottom: 15rpx;
				left: 50%;
				transform: translateX(-50%);
			}
		}
		
	}
</style>

