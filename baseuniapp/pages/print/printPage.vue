<template>
	<view class="box"  :style="$store.state.skin">
		<titleBar title="打印" rightBtn="连接打印机"></titleBar>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :hasRadio="true">
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14'  color="#000"/>
				</template>
			</detailCard>
			<view class="btn">
				<myButton title="打印(1/10)" width="670rpx"></myButton>
			</view>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>		
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				title: '',
				value1: '',
				value2: '',
				params: {
					pageNo: 1,
					pageSize: 2
				},
				allNum:3, // 总页数
				status: 'more',
				data:[{
					query01:'X0001',
					query02:'10个',
					query03:'20220823',
					query04:'个'
				},{
					query01:'X0001',
					query02:'10个',
					query03:'20220823',
					query04:'个'
				},{
					query01:'X0001',
					query02:'10个',
					query03:'20220823',
					query04:'个'
				},{
					query01:'X0001',
					query02:'10个',
					query03:'20220823',
					query04:'个'
				},{
					query01:'X0001',
					query02:'10个',
					query03:'20220823',
					query04:'个'
				}],
				Domlist:[{
					text:'箱码',
					key:'query01',
					type:'text'
				},{
					text:'物料',
					key:'query02',
					type:'text'
				},{
					text:'批次',
					key:'query03',
					type:'text'
				},{
					text:'单位',
					key:'query04',
					type:'text'
				}],
				radioCurrent: null,
				dataFrom: {
					query03: null //传的id
				}
			};
		},
		
		methods:{
			myClick(e) {
				uni.navigateTo({
					url:`/pages/newPro/rising/risingDetail?binId=${e.query03}`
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
						query01:'X0001',
						query02:'10个',
						query03:'20220823',
						query04:'个'
					})
				},2000)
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
		padding-top: 30rpx;
		padding-bottom: 100rpx;
		.pageList {
			overflow: hidden;
			flex: 1;
			.title {
				width: 100%;
				height: 80rpx;
				text-align: center;
				font-size: 40rpx;
				// background-color: pink;
			}
			// .foot {
			// 	width: 100%;
			// 	// background-color: pink;
			// 	text-align: center;
			// 	color: #0793ff;
			// }
			.btn {
				// margin-top: 400rpx;
				position: fixed;
				bottom: 15rpx;
				left: 50%;
				transform: translateX(-50%);
			}
		}
	}
	

</style>
