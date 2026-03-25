<template>
	<view class="box" :style="$store.state.skin">
		<titleBar title="未完成任务查询"></titleBar>
		<view class="content">
				
					<select-lay  :zindex="1211" :value="tval" name="name" placeholder="请选择状态" :options="datalist"
						@selectitem="selectitem">
					</select-lay>
		<!-- 			<form @submit="formSubmit" method="get">
					<button class="btn" >查询</button>
					</form> -->
				</view>
		<view>	
		
			<search v-model="value1" placeholder="请输入仓库" @confirm="getDetails(1)" :isFocus="focus1" @close="clear1"></search>
			
			<search v-model="value3" placeholder="请扫描单号或物料" @confirm="getDetails(3)" :isFocus="focus3" @close="clear3"></search>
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
						:contentSize = "v.key=='query03' ? '18' : '14'"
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
				
				
				//模拟数据列表
				datalist: [],
				//模拟初始数据
				tval: "",
				//模拟数据列表
				datalist2: [],
				
				
				value1:'',
				value2:'',
				value3:'',
				focus1: true,
				focus2: false,
				focus3: false,
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:3, // 总页数
				status: 'more',
				data:[],
				Domlist:[{
					text:'仓库',
					key:'query01',
					type:'text'
				},{
					text:'任务类型',
					key:'query02',
					type:'text'
				},{
					text:'单号',
					key:'query03',
					type:'text'
				},{
					text:'箱码',
					key:'query04',
					type:'text'
				},{
					text:'物料件号',
					key:'query06',
					type:'text'
				},{
					text:'物料名称',
					key:'query07',
					type:'text'
				},
				{
					text:'任务数量',
					key:'query08',
					type:'text'
				},
				{
					text:'已完成数量',
					key:'query09',
					type:'text'
				},
				{
					text:'单位',
					key:'query10',
					type:'text'
				}]
			}
		},
		onLoad() {
			 // this.getDetails()
		},
		
		onReady() {
			this.datalist = [{
					label: "发料",
					value: "faliao"
				},
				{
					label: "集配",
					value: "jipei"
				},
				{
					label: "纳入",
					value: "naru"
				},
				{
					label: "上架",
					value: "shangjia"
				}
			];
			
		},
		
		methods:{
			
			// formSubmit(e) {
			// 	console.log('form发生了submit事件，携带数据为：' + JSON.stringify(e.detail.value))
			// },
			selectitem(index, item) {
				console.log(item)
				if (index >= 0) {
					this.tval = item.value;
				} else {
					this.tval = ""
				}
			},
			
			
			getDetails(e) {
				if(e == 1 && this.query01) {
					this.$nextTick(function(){
						this.focus2 = true
					})
				}
				uni.showLoading({
					title:'加载中....'
				})
				let data = {
					params: {
						listType: 'wwcrw',
						query02: this.value1,
						query03: this.tval,
						query04: this.value3
					} 
				}
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					console.log(res);
					if (res.data.success) {
						
						uni.hideLoading()
						this.data = []
						let data = res.data.result;
						if(res.data.result.records){
							this.data = [...this.data, ...res.data.result.records]
						}else{
							
							uni.showToast({
								icon:'none',
								title:data
							})
						}
						
					}else{
						uni.hideLoading()
						this.data = []
						uni.showToast({
							icon:'none',
							title:res.data.message
						})
					}
				})	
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
			clear1(e) {
				this.value1 = e
				this.getDetails()
			},
			clear2(e) {
				this.value2 = e
				this.getDetails()
			},
			clear3(e) {
				this.value3 = e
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
		.content {
			// width: 370px;
			padding: 0px 0;
			margin: 10px;
		
			.item {
				margin-bottom: 10px;
			}
		
			.btn {
				margin-top: 15px;
			}
		}
	}
</style>

