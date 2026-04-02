<template>
	<view class="box" :style="$store.state.skin">
		<title-bar title="到货审核" @errSubmit="errSubmit"></title-bar>
		<view class="searcher">
			<search v-model="value" :placeholder="$t('请扫描单号')" :isFocus="true" @confirm="loadData(1,1)" @close="clear"></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :data="item"  :key="index"  :hasBtn="true" :btnTitle="$t('去处理')" @click="myclick(item)" >
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key"  :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' :color="v.color" />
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
				value:'',
				params: {
					pageNo:1,
					pageSize:10
				},
				allNum:1, // 总页数
				status: 'more',
				data:[],
				Domlist:[{
					text:'单号',
					key:'linkNo',
					type:'text',
					color:'#0793ff'
				},{
					text:'货主编码',
					key:'supplierCode',
					type:'text',
				},{
					text:'货主',
					key:'supplierName',
					type:'text',
				},]
				
			};
		},
		onShow() {
			this.loadData(1)
		},
		methods:{
			loadData(e,v) {
				if(e == 1){this.params.pageNo=1; this.data = [] }
				let data = {
					params:{
						orderStatus:'在途',
						linkNo: this.value,
						...this.params
					}
				}
				this.$http.get('/busi/busiCarSeq/list',data).then(res => {
					if(res.data.success) {
						this.allNum = res.data.result.pages
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"
						if(v == 1){
							this.music.success()
						}
						if(res.data.result.records.length > 0 && this.value){
							this.value = ''
							this.myclick(res.data.result.records[0])
						}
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
				this.value = e
				this.loadData(1)
			},
			myclick(e) {
				uni.navigateTo({
					url:`/pages/newPro/check/checkNumLineUpDetail?orderId=${e.linkNo}&id=${e.id}`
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
