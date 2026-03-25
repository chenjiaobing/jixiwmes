<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('异常理货')"></titleBar>
		<view class="search">
			<search v-model="value1" :isFocus="focus1" @confirm="loadData(1,1)" :placeholder="$t('请扫描单号')" @close="clear"></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index"  :data="item"  :hasBtn="true" :btnTitle="$t('去处理')" @click="myclick(item)">
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14'  
					:color="v.color"/>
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
				orderType:[],
				value1: '',
				value2: '',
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
					text: this.$t('单号'),
					key:'query06',
					type:'text'
				},{
					text: this.$t('库存类型'),
					key:'query12',
					type:'text',
				},{
					text: this.$t('理货维度'),
					key:'query07',
					type:'text',
					color:'#0793ff'
				},{
					text: this.$t('货品数'),
					key:'query10',
					type:'text',
				},{
					text: this.$t('货品总数量'),
					key:'query11',
					type:'text',
				},{
					text: this.$t('驳回理由'),
					key:'query13',
					type:'text',
				}]
			};
		},
		onShow:function(){
			this.getdistCode2()
		},
		methods:{
			distCodeExamine(e){
				let v = ''
				this.orderType.map((item,index)=>{
					if(item.value ==  e){
						 v = item.title
					}
				})
				if(!v){
					v = e
				}
				return v
			},
			getdistCode2(){
				this.$http.get('/sys/dict/getDictItems/order_type').then(res => {
					if(res.data.result.length > 0){
						this.orderType = res.data.result
						this.loadData(1)
					}
				})
			},
			loadData(e,v) {
				if(e == 1){this.params.pageNo=1; this.data = [] }
				let data = {
					params:{
						listType: 'yclh', 
						query02: this.value1,
						query03: this.value2,
						...this.params
					}
				}
				this.$http.get('/base/pdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.data.map((item,index)=>{
							item.query12 = this.distCodeExamine(item.query12)
						})
						if(v == 1){
							this.music.success()
						}
						this.status = "noMore"
						if(this.data.length > 0 && this.value1){
							this.value1 = ''
							this.myclick(this.data[0])
						}
					}else{
						if(v == 1){
							this.music.error()
						}
					}
				})
			},
			clear(e) {
				this.value1 = e
				this.loadData(1)
			},
			myclick(e) {
				uni.navigateTo({
					url:`/pages/newPro/tally/doubleTally_detail?orderId=${e.query06}`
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
