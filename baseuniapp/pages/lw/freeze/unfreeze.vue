<template>
	<view class="box" :style="$store.state.skin">
		<title-bar title="解冻" @errSubmit="errSubmit"></title-bar>
		<view class="searcher">
<!-- 			<search v-model="storageCodevalue" :placeholder="$t('请扫描储位')" @confirm="loadData(1,1)" isFocus="focus" @close="clear('1')"></search>
			<search v-model="stackNoValue" :placeholder="$t('请扫描箱码')" @confirm="loadData(1,1)" @close="clear('2')"></search> -->
			<search v-model="attr1value" :placeholder="$t('请扫描单号')" @confirm="loadData(1,1)" isFocus="focus" @close="clear('1')"></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :data="item"  :key="index"  :hasBtn="true" :btnTitle="$t('去解冻')" @click="myclick(item.id)" >
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key"  :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' :color="v.color" />
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	// import {initScan,startScan,stopScan} from "@/components/scanTY.js";
	export default {
		data() {
			return {
				// stackNoValue:'',
				// storageCodevalue:'',
				attr1value:'',
				focus:true,
				params: {
					pageNo:1,
					pageSize:10
				},
				allNum:1, // 总页数
				status: 'more',
				data:[],
				Domlist:[{
					text:'单号',
					key:'attr3',
					type:'text',
					color:'#0793ff'
				},{
					text:'库位编码',
					key:'storageCode',
					type:'text',
				},{
					text:'箱码',
					key:'stackNo',
					type:'text',
				},{
					text:'供应商编码',
					key:'supplierCode',
					type:'text',
				},{
					text:'供应商名称',
					key:'supplierName',
					type:'text',
				},{
					text:'物料件号',
					key:'materialCode',
					type:'text',
				},{
					text:'商品名称',
					key:'materialName',
					type:'text',
				},{
					text:'生产批次',
					key:'produceBatchNo',
					type:'text',
				},{
					text:'单位',
					key:'unit',
					type:'text',
				},{
					text:'库存数量',
					key:'stockNum',
					type:'text',
				},]
				
			};
		},
		onShow() {
			this.loadData(1)
		},
		mounted() {
			// // #ifndef H5
			// 	initScan()
			// 	startScan();
			// 	uni.$on("SCAN_CODE", ({code}) => {
			// 		console.log(code,'----------');
			// 	});
			// // #endif
		},
		destroyed() {
			// #ifndef H5
			stopScan();
			// #endif
		},
		methods:{
			loadData(e,v) {
				if(e == 1){this.params.pageNo=1; this.data = [] }
				if(!this.attr1value) return uni.showToast({ title:"请扫描单号", icon:"none" })
				
				let data = {
					params:{
						freezeStatus : '0',
						attr2 : '1',
						// stackNo:this.stackNoValue,
						// storageCode:this.storageCodevalue,
						attr3: this.attr1value,
						...this.params
					}
				}
				this.$http.get('/busi/busiStockFreeze/list',data).then(res => {
					if(res.data.success) {
						this.allNum = res.data.result.pages
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"
						if(v == 1){
							this.music.success()
						}
						// if(res.data.result.records.length > 0 && this.storageCodevalue && this.stackNoValue){
						// 	this.storageCodevalue = ''
						// 	this.stackNoValue = ''
						// 	this.myclick(res.data.result.records[0])
						// }
					}else{
						if(v == 1){
							this.music.error()
						}
					}
				})
			},
			errSubmit() {
				uni.navigateTo({
					url: '/pages/newPro/reportAbnormal/reportAbnormal'
				})
			},
			clear(e) {
				if (e == '1') {
					// this.storageCodevalue = ''
					this.attr1value = ''
				}else{
					// this.stackNoValue = ''
				}
				this.loadData(1)
			},
			myclick(e){
				this.$http.post('/busi/busiStockFreeze/stockThawlw', {id:e}).then(res => {
					if (res.data.success) {
						uni.showToast({title:'成功',icon:'none'})
						this.loadData(1)
					} else {
						uni.showToast({title:res.data.message,icon:'none'})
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
			},
		}
	}
</script>

<style lang="less" scoped>
	.box{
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
