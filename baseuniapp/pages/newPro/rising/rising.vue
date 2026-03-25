<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="imOn"></titleBar>
		<view class="searcher">
			<search v-model="value1" :isFocus="focus1" @confirm="getChecked(1)" :placeholder="$t('请扫描托码')" @close="clear"></search>
			<search v-model="value2" :isFocus="focus2" @confirm="getRising(2)"  :placeholder="$t('请扫描储位')"></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard :ref="'detailCard'+index" :data="item" v-for="(item,index) in data"  :hasRadio="true" :key="index" @checkChange="checkChange">
				<template slot="title">
					<view class="title1">{{$t('建议库位')}}{{item.query01}}</view>
				</template>
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' />
				</template>
				<template slot="btn">
					<view class="foot" @click="myClick(item)">{{$t('查看货品详情')}}</view>
				</template>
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
				Domlist:[{
					text:this.$t('数量'),
					key:'query03',
					type:'text'
				},{
					text:this.$t('托盘'),
					key:'query02',
					type:'text'
				}],
				radioCurrent: null,
				dataFrom: {
					query03: null //传的id
				},
				imOn:''
				
			};
		},
		onLoad(options) {
			this.imOn = options.imOn
			this.userList = uni.getStorageSync(USER_INFO)
			this.loadData(1)
		},
		methods:{
			loadData(e) {
				if(e == 1){this.params.pageNo = 1; this.data = [] }
				let data = {
					params:{
						listType: 'shangjias', 
						query02: this.value1,
						query04: this.imOn,
						...this.params
					}
				}
				this.$http.get('/base/pdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"
					}
				})
			},
			clear(e) {
				this.value = e
				this.loadData(1)
			},
			checkChange(e) {
				if(e.status) {
					this.checkedArr.push(e.item)
				}else{
					this.checkedArr.map((item,index)=>{
						if(item.id == e.item.id){
							this.checkedArr.splice(index,1)
						}
					})
				}
			},
			getChecked() {
				if(!this.value1) {
					uni.showToast({title:this.$t('请先扫描托码'),icon:"none"})
					this.focus1 = false
					this.$nextTick(function(){
						this.focus1 = true
					})
					return 
				}
				let hasValue1 = this.data.some((item,index) => {
					return item.query02 == this.value1
				})
				if(hasValue1) {
					this.data.map((item,index) => {
						if(item.query02 == this.value1 ){
						   let hasChecked = this.checkedArr.some((v,i) => {
							   return item.query02 == v.query02
						   })
						   if(!hasChecked) {
							   this.$refs['detailCard' + index][0].checkChange()
							   this.value1 = ''
							   this.focus1 = false
							   this.$nextTick(function(){
							   		this.focus1 = true
							   })
							   this.music.success()
						   } else {
							   this.music.error()
							   uni.showToast({
							   	title: this.$t('该货品/箱码/托盘已选择，请重新扫描'),
							   	icon: 'none'
							   })
							   this.value1 = ''
							   this.focus1 = false
							   this.$nextTick(function(){
							   	this.focus1 = true
							   })
						   }
						} 
					})
				} else {
					this.music.error()
					uni.showToast({
						title: this.$t('不存在该货品/箱码/托盘，请重新扫描'),
						icon: 'none'
					})
					this.focus1 = false
					this.$nextTick(function(){
						this.focus1 = true
					})
				}	
			},
			getRising(){
				let that = this
				if(that.checkedArr.length > 0) {
					if(that.value2) {
						that.$refs.uniModel.open({
							title:this.$t('提示'),
							content:this.$t('是否上架到')+ that.value2,
							success(e) {
								if(e.confirm){
									let strarr = []
									that.checkedArr.map((item,index)=>{
										strarr.push(item.query02)
									})
									let data = {
										query01:strarr.join(','),
										query02:that.value2,
										query03:that.imOn,
										userNo:that.userList.username,
										listType:'shangjia'
									}
									uni.showLoading({title: that.$t('请稍后'),mask: true});
									that.$http.post('/base/pdaPapi/postdata2',data).then(res => {
										uni.showToast({ title: res.data.message, icon: 'none'})
										if(res.data.success){
											that.music.success()
											that.value2 = ''
											that.loadData(1)
											that.checkedArr = []
											that.params =  {
												pageNo: 1,
												pageSize: 10
											}
										}else{
											that.music.error()
										}
									})
									console.log('上架成功')
								}
							}
						})
					} else {
						that.music.error()
						that.focus2 = false
						that.$nextTick(function(){
							that.focus2 = true
						})
						uni.showToast({
							title: this.$t('请扫描/输入上架库位'),
							icon: 'none'
						})
					}
				} else {
					that.music.error()
					uni.showToast({
						title:this.$t('请先选择要上架的货品'),
						icon: 'none'
					})
				}
			},
			myClick(e) {
				uni.navigateTo({
					url:`/pages/newPro/rising/risingDetail?binId=${e.query02}&orderCode=${this.imOn}`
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
			.title1 {
				width: 100%;
				height: 80rpx;
				text-align: center;
				font-size: 40rpx;
				// background-color: pink;
			}
			.foot {
				width: 100%;
				// background-color: pink;
				text-align: center;
				color: #0793ff;
			}
		}
	}
	

</style>
