<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('上架')"></titleBar>
		<view class="searcher">
			<search v-model="value1" :isFocus="focus1" @confirm="loadData(1,1)" :placeholder="$t('请扫描单号')" @close="clear"></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard :ref="'detailCard'+index" :data="item" v-for="(item,index) in data"  :key="index" :hasBtn="true" :btnTitle="$t('去处理')" @click="myClick(item)">
				<!-- <template slot="title">
					<view class="title">建议库位{{item.query01}}</view>
				</template> -->
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' />
				</template>
				<!-- <template slot="btn">
					<view class="foot" @click="myClick(item)">查看货品详情</view>
				</template> -->
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>		
		<model ref='uniModel'></model>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import { USER_INFO } from "@/common/util/constants"
	export default {
		data() {
			return {
				userList:{},
				title: '',
				value1: '',
				value2: '',
				focus1: true,
				focus2: false,
				params: {
					pageNo: 1,
					pageSize: 50
				},
				allNum:0, // 总页数
				status: 'more',
				copyData: [],
				checkedArr:[],
				data:[],
				Domlist:[
					{
						text:this.$t('单号'),
						key:'query01',
						type:'text'
					},
					{
						text:this.$t('客户编码'),
						key:'query02',
						type:'text'
					},
					{
						text:this.$t('客户名称'),
						key:'query03',
						type:'text'
					},
					{
						text:this.$t('数量'),
						key:'query04',
						type:'text'
					},
				],
				radioCurrent: null,
				dataFrom: {
					query03: null //传的id
				}

				
			};
		},
		onLoad() {
			this.userList = uni.getStorageSync(USER_INFO)
			this.loadData(1)
		},
		methods:{
			loadData(e,v) {
				if(e == 1){this.params.pageNo = 1; this.data = [] }
				let data = {
					params:{
						listType: 'shangjiaListOrder', 
						query02: this.value1,
						...this.params
					}
				}
				this.$http.get('/base/pdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"
						if(v == 1){
							this.music.success()
						}
						if(this.data.length > 0 && this.value1){
							this.value1 = ''
							this.myClick(this.data[0])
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
					url:`/pages/newPro/rising/rising?imOn=${e.query01}`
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

<style lang="less">
	.box {
		width: 100%;
		height:100vh;
		display: flex;
		flex-direction: column;
		.pageList {
			overflow: hidden;
			flex: 1;
			// .title {
			// 	width: 100%;
			// 	height: 80rpx;
			// 	text-align: center;
			// 	font-size: 40rpx;
			// 	// background-color: pink;
			// }
			.foot {
				width: 100%;
				// background-color: pink;
				text-align: center;
				color: #0793ff;
			}
		}
	}
	

</style>
