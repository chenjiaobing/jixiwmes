<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="title"></titleBar>
		<search v-model="value" placeholder="请扫描货品条码"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index" :hasBtn="true" btnTitle="分拣完成">
				<template slot="title">
					<view class="title">大苹果（12）</view>
				</template>
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14'  :color="v.key=='query03'? '#0793ff':'#000'"/>
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		onLoad:function(options){
			this.title = options.orderId
		},
		data() {
			return {
				title:'',
				value:'',
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:3, // 总页数
				status: 'more',
				data:[{
					query01:'DPG01',
					query02:'2',
					query03:'10',
				},{
					query01:'DPG01',
					query02:'2',
					query03:'10',
				},{
					query01:'DPG01',
					query02:'2',
					query03:'10',
				},{
					query01:'DPG01',
					query02:'2',
					query03:'10',
				},{
					query01:'DPG01',
					query02:'2',
					query03:'10',
				}],
				Domlist:[{
					text:'货品编码',
					key:'query01',
					type:'text'
				},{
					text:'1号筐',
					key:'query02',
					type:'text'
				},{
					text:'2号筐',
					key:'query03',
					type:'text'
				},]
			}
		},
		methods:{
			myClick(e) {
				uni.navigateTo({
					url:`/pages/newPro/sorting/sortingDetail?orderId=${e.query01}`
				})
			},
			scrollLower() {
						  console.log(21312)
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				setTimeout(()=>{
					this.params.pageNo++
					this.data.push({
						query01:'DPG01',
						query02:'2',
						query03:'10',
					})
				},2000)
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
			.title {
				width: 100%;
				height: 80rpx;
				text-align: center;
				font-size: 30rpx;
				// background-color: pink;
			}
		}
		
	}
</style>