<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('质检')"></titleBar>
		<search :placeholder="$t('请扫描单号/货品条码/托码')" :isFocus="focus" @confirm="loadData(1)" v-model="value" @close="clear"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index" :hasBtn="true" :btnTitle="$t('去处理')" @click="myclick(item)">
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14'/>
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
				focus: true,
				value:'',
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:0, // 总页数
				status: 'more',
				data:[],
				Domlist:[{
					text:this.$t('检验类型'),
					key:'query06',
					type:'text',
					color:'#0793ff'
				},{
					text:this.$t('单号'),
					key:'query01',
					type:'text'
				},{
					text:this.$t('货品编码'),
					key:'query03',
					type:'text'
				},{
					text:this.$t('货品名称'),
					key:'query02',
					type:'text'
				},{
					text:this.$t('批次'),
					key:'query04',
					type:'text'
				},{
					text:this.$t('数量'),
					key:'query05',
					type:'text'
				},]
				}
			},
			onShow() {
				this.loadData(1)
			},
			methods:{
				loadData(e) {
					if(e == 1){this.params.pageNo=1; this.data = [] }
					let data = {
						params:{
							listType: 'zhijian', 
							query02: this.value,
							...this.params
						}
					}
					this.$http.get('/base/pdaGapi/getList',data).then(res => {
						if(res.data.success){
							this.allNum = res.data.result.total
							this.data = [...this.data, ...res.data.result.records]
							this.status = "noMore"
						}
					})
				},
				clear(e) {
					this.value = e
					this.loadData()
				},
				addOrGet(e){
					
				},
				myclick(e) {
					let obj = JSON.stringify(e)
					let data = {
						checkNum:e.query05,
						materialName:e.query02,
						materialCode:e.query03,
						linkLineItemNo:e.query08,
						linkNo:e.query01,
						linkType: e.query09,
					}
					this.$http.post('/busi/busiCheckLog/addOrGet',data).then(v=>{
						uni.navigateTo({
							url:'/pages/newPro/qualityTest/qualityDetail?obj='+ obj
						})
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
