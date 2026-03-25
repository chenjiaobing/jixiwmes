<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="title" :showRight="false">
			<template slot="right">
				<view class="" style="font-size: 12px;" @click="Reporting">
					{{$t('异常上报')}}
				</view>
			</template>
		</titleBar>
		<search v-model="value" :placeholder="$t('请扫描货品/箱号')"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14'  color='#000'/>
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		
		data() {
			return {
				binId:'',
				title:'',
				value:'',
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:3, // 总页数
				status: 'more',
				data:[],
				Domlist:[{
					text:this.$t('货品名称'),
					key:'query01',
					type:'text'
				},{
					text:this.$t('货品编码'),
					key:'query02',
					type:'text'
				},{
					text:this.$t('批次'),
					key:'query03',
					type:'text'
				},{
					text:this.$t('生产日期'),
					key:'query04',
					type:'text'
				},{
					text:this.$t('数量'),
					key:'query05',
					type:'text'
				},{
					text:this.$t('单位'),
					key:'query07',
					type:'text'
				}],
				orderCode:''
			}
		},
		onLoad(options) {
			this.binId = options.binId
			this.orderCode = options.orderCode
			this.title = this.$t('托盘详情') + this.binId
			this.loadData(1)
		},
		methods:{
			Reporting(){
				let path = this.$router.history.current.path
				let query = this.$router.history.current.query
				if(query){
					query = {...query,orderId:this.data[0].query08}
					query = JSON.stringify(query)
				}
				uni.navigateTo({
					url: `/pages/newPro/reportAbnormal/reportAbnormal?path=${path}&query=${query}&linkType=上架`  
				});
			},
			loadData(e){
				let data = {
					params:{
						listType: 'sjxq', 
						query03: this.binId,
						query04: this.value1,
						query05: this.orderCode
					}
				}
				if(e == 1){this.params.pageNo = 1;  this.data = []}
				this.$http.get('/base/pdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"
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
				this.loadData()
			}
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
		}
		
	}
</style>

