<template>
	<view class="box" :style="$store.state.skin">
		<title-bar :title="title"></title-bar>
		<search v-model="value" placeholder="请输入/扫描货品条码" :isFocus="focus" @confirm="getDetail(1)" @close="clear" ></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard :data="item" v-for="(item,index) in data" :key="index"  :title="item.query08" :hasBtn="true" btnTitle="确认无误" @click="save(item)">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key"  :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14'  :color="v.key=='query01'? '#0793ff':'#000'"/>
				</template>
			</detailCard>
			<uni-load-more  :status="status"></uni-load-more>
		</scroll-view>
		<model ref='uniModel'></model>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				focus: true,
				isShow: false,
				title: '',
				value: '',
				params: {
					pageNo: 1,
					pageSize:10
				},
				allNum:1, // 总页数
				status: 'more',
				data:[],
				checkedData: [],
				Domlist:[
					{
						text:'货品编码',
						key:'query02',
						type:'text'
					},{
						text:'理货维度',
						key:'query01',
						type:'text'
					},{
						text:'批次',
						key:'query03',
						type:'text'
					},{
						text:'单位',
						key:'query09',
						type:'text'
					},{
						text:'数量',
						key:'query04',
						type:'text'
					},{
						text:'箱',
						key:'query06',
						type:'text'
					},{
						text:'托',
						key:'query07',
						type:'text'
					},
				],
			}
		},
		onLoad:function(options){
			this.title = options.orderId
			this.allNum = this.data.length
			this.loadData(1)
		},
		methods:{
			loadData(e,type) {
				// 调接口 
				let data = {
					params:{
						listType: 'dhshxq', 
						query02: this.title,
						query03: this.value,
						...this.params
					}
				}
				if(e == 1){this.params.pageNo = 1;  this.data = []}
				this.$http.get('/base/pdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.status = "noMore"
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						if(type && res.data.result.records.length == 0){
							uni.navigateBack({delta: 1})
						}
					}
				})
			},
			clear(e) {
				this.value = e
				this.loadData(1)
			},
			save(item) {
				let that = this
				this.$refs.uniModel.open({
					title:'提示',
					content:'是否确认无误？',
					success(e) {
						if(e.confirm){
							uni.showLoading({title: '请稍后',mask: true});
							let data = {id:item.query05}
							that.$http.post('/base/pdaPapi/postdhcheck', data).then(res => {
								uni.showToast({title:res.data.message,icon:'none'})
								if(res.data.success) {
									that.loadData(1,true)
								}
							})
						}
					}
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
		.title {
			width: 100%;
			height: 50rpx;
			font-size: 35rpx;
			text-align: center;
			margin-bottom: 20rpx;
			// background-color: pink;
		}
		.pageList {
			overflow: hidden;
			flex: 1;
		}
		
	}
</style>
