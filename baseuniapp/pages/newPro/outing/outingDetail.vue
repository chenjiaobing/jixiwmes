<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('袋子详情')"></titleBar>
		<view class="searcher">
			<search v-model="value1" :isFocus="focus1" :placeholder="$t('请扫描/输入袋号')"  @confirm="getChecked"></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard :ref="'detailCard'+index" :data="item" v-for="(item,index) in data" :key="index" @checkChange="checkChange" @clickEvent="checkDetail">
				<template slot="content">
					<ArrangeText 
						v-for="(v,i) in Domlist" 
						:key="v.key" 
						:type="v.type" 
						:title="v.text" 
						v-model="item[v.key]" 
						fontSize='14'  
						:color='v.color'></ArrangeText>
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
		<model ref='uniModel'></model>
	</view>
	
</template>

<script>
	export default {
		data() {
			return {
				focus1: true,
				params: {
					pageNo: 1,
					pageSize: 10
				},
				value1: '',
				allNum:3, // 总页数
				status: 'more',
				data:[],
				bagNum: '', // 袋号
				Domlist:[{
					text:this.$t('面单号'),
					key:'query03',
					type:'text'
				}
				]
			}
		},
		onLoad:function(options){
			this.bagNum = options.bagNum
			this.loadData(1)
			this.allNum = this.data.length
		},
		methods:{
			loadData(e){
				let data = {
					params:{
						listType: 'DZXQ', 
						query02: this.bagNum
					}
				}
				if(e == 1) {this.params.pageNo = 1; this.data = []}
				this.$http.get('/base/pdaGapi/getList', data).then(res => {
					if(res.data.success){
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"
					}
				})
			},
			
		}	
	}
</script>

<style>
</style>