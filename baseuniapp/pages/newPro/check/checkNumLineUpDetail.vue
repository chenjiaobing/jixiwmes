<template>
	<view class="box" :style="$store.state.skin">
		<titleBar title="审核详情">
			<template slot="right">
				<view class="" style="font-size: 12px;" @click="Reporting">
					异常上报
				</view>
			</template>
		</titleBar>
		<view class="mine2">
			<ArrangeText 
			v-for="(v,i) in Domlist"  
			:type="v.type" 
			:title="v.text" 
			v-model="obj[v.key]"
			fontSize='14'  
			:color="v.color" 
			:previewData="v.key"></ArrangeText>
		</view>
		<view class="son">
			<view class="title1">
				货品详情(货品种类：{{item_list.length}}/总数:{{count}})
			</view>
			<view class="item">
				<view class="mine" v-for="(item,index) in item_list" :key="index">
					<ArrangeText type="text"  title="货品名称"  v-model="item.materialName" ></ArrangeText>
					<ArrangeText type="text"  title="货品编码"  v-model="item.materialCode" ></ArrangeText>
					<ArrangeText type="text"  title="数量"  v-model="item.planNum" ></ArrangeText>
				</view>
			</view>
		</view>
		<view class="submitForm">
			<view class="btn">
				<myButton title="确认" width="100%" @click="save"></myButton>
			</view>
		</view>	
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {		
		data() {
			return {
				count:0,
				value:'',
				item_list:[],
				obj: {},
				orderId:'',
				submitFrom:{},
				Domlist:[{
					text:'单号',
					key:'imNo',
					type:'text',
					color:'#0793ff'
				},{
					text:'货主编码',
					key:'supplierCode',
					type:'text'
				},{
					text:'货主名称',
					key:'supplierName',
					type:'text'
				}],
			}
		},
		
		onLoad:function(options){
			this.orderId = options.orderId
			this.id = options.id
			this.loadData()
		},
		methods:{
			Reporting(){
				let path = this.$router.history.current.path
				let query = this.$router.history.current.query
				if(query){
					query = JSON.stringify(query)
				}
				uni.navigateTo({
					url: `/pages/newPro/reportAbnormal/reportAbnormal?path=${path}&query=${query}&linkType=到货审核`  
				});
			},
			loadData() {
				this.count = 0
				let data = {
					params: {
						status: '未完成',
						imNo: this.orderId,
						pageNo: 1,
						pageSize:  10,
					}
				}
				this.$http.get('/busi/busiIm/list', data).then(res => {
					if (res.data.success && res.data.result.records.length > 0) {
						this.obj = res.data.result.records[0]
					}
				})
				let data2 = {
					params:{
						id: this.orderId
					}
				}
				this.$http.get('/busi/busiIm/queryBusiImInfoByMainId',data2).then(res => {
					if(res.data.success) {
						this.item_list = res.data.result.records
						this.item_list.map(item=>{
							this.count += item.planNum
						})
					}
				})
			},
			save() {
				// 调保存接口
				let data = {
					params:{
						id:this.id,
						status:'排队中'
					}
				}
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.get('/busi/busiCarSeq/changeStatusById',data).then(v=>{
					uni.showToast({ title: v.data.message, icon: 'none'})
					if(v.data.success){
						uni.navigateBack({ delta: 1 })
					}
				})
			},
		}
	}
</script>

<style lang="less">
	.box {
		width: 100%;
		height: 100vh;
		// background-color: #f7f7f7;
		
		.son {
			// background-color: pink;
			height: 1100rpx;
			margin-bottom: 50rpx;
			.title1{
				width: 90%;
				height: 70rpx;
				line-height: 70rpx;
				margin: 0 auto;
				// background-color: skyblue;
				// margin-bottom: 20rpx;
				font-size: 30rpx;
				font-weight: 700;
				padding-left: 20rpx;
			}
			.item {
				height: 1040rpx;
				overflow-y: scroll;
				.mine{
					width: 90%;
					padding: 40rpx 20rpx 20rpx;
					margin: 20rpx auto;
					border: 1px solid #ccc;
					border-radius: 10px;
					// overflow-y: scroll;
				}
			}
		}
		
		.mine2{
			width: 90%;
			padding: 20rpx;
			margin: 0 auto;
			margin-top: 20rpx;
			border-radius: 10px;
		}
		.submitForm {
			padding: 0 50rpx;
			padding-bottom: 50rpx;
			.btn {
				margin: 0 auto;
				// margin-top: 100rpx;
			}
			
		}
		.NG{
			view{
				width: 30%;
				height: 50rpx;
				border-radius: 20rpx;
				background-color: #fff;
				border: 2rpx solid #e3e3e3;
				text-align: center;
			}
		}
		.item_list{
			width: 90%;
			margin: 0 auto;
			padding: 20rpx;
		}
	}	
</style>
