<template>
	<view class="content" :style="$store.state.skin">
		<title-bar title="装箱"></title-bar>
		<search v-model="value" placeholder="请扫描货品条码" ></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index">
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
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:1, // 总页数
				status: 'more',
				value:'',
				Domlist:[
					{
						text:'货品编码',
						key:'query01',
						type:'text',
					},{
						text:'货品名称',
						key:'query02',
						type:'text',
					},{
						text:'生产日期',
						key:'query03',
						type:'text',
					},{
						text:'批次',
						key:'query04',
						type:'text',
					},{
						text:'数量',
						key:'query05',
						type:'text',
					},{
						text:'单位',
						key:'query08',
						type:'text',
					}
				],
				data:[{
					query01:'FA23456',
					query02:'大苹果',
					query03:'2022-09-01',
					query04:'a',
					query05:'4',
					query06:'2',
					query07:'1',
					query08:'个',
				}],
			};
		},
		methods: {
		  change(e) {
		    console.log("e:", e);
		  },
		  change2(e) {
		    console.log("e:", e);
		  },
		  scrollLower() {
		  	if (this.params.pageNo >= this.allNum) {
		  		this.status = "noMore"
		  		return
		  	} else {
		  		this.status = "loading"
		  	}
			setTimeout(()=>{
				this.params.pageNo++
				this.data.push({
					query01:'FA23456',
					query02:'大苹果',
					query03:'2022-09-01',
					query04:'a',
					query05:'4',
					query06:'2',
					query07:'1',
					query08:'个',
				})
			},2000)
		  },
		  }
	}
</script>

<style lang="less">
.content{
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;
		.pageList {
			overflow: hidden;
			flex: 1;
		}
	}
</style>
