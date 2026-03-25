<template>
	<view class="box" :style="$store.state.skin">
		<title-bar :title="$t('增值服务')">
			<template slot="right">
				<text :class="['iconfont','icon-jia']" @click="rightClick"/>
			</template>
		</title-bar>
		<view class="searcher">
			<search v-model="value" :placeholder="$t('请扫描附件单号')" :isFocus="true" @confirm="loadData(1)" @close="clear"></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index" :hasBtn="true" :btnTitle="$t('去处理')" @click="myclick(item)" >
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' color='#000'/>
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
					pageNo: 1,
					pageSize: 10
				},
				allNum:1, // 总页数
				status: 'more',
				data:[],
					Domlist:[
						{
							text:this.$t('单号'),
							key:'query01',
							type:'text'
						},
						{
							text:this.$t('来源名称'),
							key:'query02',
							type:'text'
						},{
							text:this.$t('来源编号'),
							key:'query03',
							type:'text'
						},
					],
			};
		},
		
		onShow() {
			this.loadData(1)
		},
		
		methods:{
			rightClick(){
				uni.navigateTo({
					url:`/pages/newPro/valueAddService/ServiceAdd`
				})
			},
			loadData(e) {
				if(e == 1){this.params.pageNo=1; this.data = [] }
				let data = {
					params:{
						listType: 'jfly', 
						query02: this.value,
						...this.params
					}
				}
				this.$http.get('/base/pdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"
						if(res.data.result.records.length > 0 && this.value){
							this.value = ''
							this.myclick(res.data.result.records[0])
						}
					}
				})
			},
			myclick(e) {
				uni.navigateTo({
					url:`/pages/newPro/valueAddService/valueAdd_detail?accessoryNo=${e.query01}`
				})
			},
			clear(e) {
				this.value = e
				this.loadData(1)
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
