<template>
	<view class="box" :style="$store.state.skin">
		<titleBar title="打包-复核"></titleBar>
		<search v-model="value" placeholder="请扫描面单单号"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14'  :color="v.key=='query03'? '#0793ff':'#000'"/>
				</template>
				
				<template slot="btn">
					<myButton title="去处理" width="800rpx" @click="myClick(item)"></myButton>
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
				allNum:3, // 总页数
				status: 'more',
				data:[{
					query01:'KD-20220818-0001',
					query02:'100',
					query03:'纸箱',
				},{
					query01:'KD-20220818-0001',
					query02:'100',
					query03:'纸箱',
				},{
					query01:'KD-20220818-0001',
					query02:'100',
					query03:'纸箱',
				},{
					query01:'KD-20220818-0001',
					query02:'100',
					query03:'纸箱',
				}],
				Domlist:[{
					text:'面单号',
					key:'query01',
					type:'text'
				},{
					text:'数量',
					key:'query02',
					type:'text'
				},{
					text:'推荐包材',
					key:'query03',
					type:'text'
				},]
			}
		},
		methods:{
			myClick(e) {
				uni.navigateTo({
					url:`/pages/newPro/packing/packingDetail?orderId=${e.query01}`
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
						query01:'KD-20220818-0001',
						query02:'100',
						query03:'纸箱',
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
		}
		
	}
</style>