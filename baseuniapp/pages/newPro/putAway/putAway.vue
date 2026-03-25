<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('下架')" :showRight="false"></titleBar>
		<search v-model="value" :placeholder="$t('请扫描出库单号/波次单号')" :isFocus="focus" @confirm="loadData(1,1)" @close="clear"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :data="item" :key="index">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14'  :color="v.key=='query03'? '#0793ff':'#000'"/>
				</template>
				
				<template slot="btn">
					<myButton :title="$t('去处理')" width="800rpx" @click="myClick(item)"></myButton>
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
					text:this.$t('单号'),
					key:'query01',
					type:'text'
				},{
					text:this.$t('数量'),
					key:'query02',
					type:'text'
				}]
			}
		},
		onLoad() {
			this.loadData(1)
		},
		methods:{
			loadData(e,v) {
				if(e == 1){this.params.pageNo=1; this.data = [] }
				let that = this
				let data = {
					params:{
						listType: 'xiajia', 
						query02: that.value,
						...this.params
					}
				}
				that.$http.get('/base/pdaGapi/getList', data).then(res => {
					if(res.data.success) {
						that.allNum = res.data.result.pages
						that.data = [...that.data, ...res.data.result.records]
						that.status = "noMore"
						if(v == 1){
							this.music.success()
						}
						if(that.data.length > 0 && that.value){
							that.value = ''
							that.myClick(that.data[0])
						}
					}else{
						if(v == 1){
							this.music.error()
						}
					}
				})
			},
			clear(e) {
				this.value = e
				this.loadData(1)
			},
			myClick(e) {
				uni.navigateTo({
					url:`/pages/newPro/putAway/putAwayDetail?orderId=${e.query01}&query20=${e.query03}`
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