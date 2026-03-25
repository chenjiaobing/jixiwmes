<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('出库')"></titleBar>
		<view class="searcher">
			<search v-model="value1" :isFocus="focus1" :placeholder="this.$t('请扫描/输入袋号')" @confirm="getChecked">
				<!-- <view class="baggingCode">
					{{baggingCode}}
				</view> -->
			</search>
		</view>
		<view class="scan">
			{{$t('剩余未完成')}} <span class="num">{{this.data2.length}}</span>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard  :data="item" v-for="(item,index) in data":key="index">
				<template slot="title">
					<view class="title">{{$t('袋号')}}：{{item.query02}}</view>
				</template>
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14'  :color="v.key=='query03'? '#0793ff':'#000'"/>
				</template>
				<template slot="btn">
					<view class="foot" @click="checkDetail(item)">{{$t('查看面单详情')}}</view>
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
			<view class="btn">
				<myButton :title="$t('出库')" width="100%" @click="myClick"></myButton>
			</view>
		</scroll-view>
		<model ref='uniModel'></model>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				checkedArr:[],
				baggingCode: '',
				focus1: true,
				value1:'',
				value2:'',
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:3, // 总页数
				status: 'more',
				data:[],
				data2:[],
				Domlist:[{
					text:this.$t('面单数量'),
					key:'query01',
					type:'text'
				},]
			}
		},
		onLoad() {
			this.loadData(1)
			this.getdistCode()
		},
		methods:{
			// 获取数据字典
			getdistCode() {
				this.$http.get('/sys/dict/getDictItems/baggingCode').then(res => {
					if (res.data.result.length > 0) {
						this.baggingCode = res.data.result[0].value
					} else {
						this.baggingCode = "DHW"
					}
				})
			},
			checkDetail(item) {
				uni.navigateTo({
					url:`/pages/newPro/outing/outingDetail?bagNum=${item.query02}`
				})
			},
			myClick(){
				let that = this
				if(that.data.length > 0) {
					this.$refs.uniModel.open({
						title:this.$t('提示'),
						content:this.$t('确认出库吗'),
						success(e) {
							if(e.confirm){
								let strarr = []
								that.data.map((item,index)=>{
									strarr.push(item.query02)
								})
								let data = {
									query19:strarr.join(','),
									listType:'chuku'
								}
								uni.showLoading({title:that.$t('请稍后'),mask: true});
								that.$http.post('/base/pdaPapi/postdata2',data).then(res => {
									uni.showToast({ title: res.data.message, icon: 'none'})
									if(res.data.success){
										that.loadData(1)
										that.value1 = ''
										that.value2 = ''
										that.focus2 = false
										that.$nextTick(function(){
											that.focus1 = true
										})
										that.checkedArr = []
									}
								})
							}
						}
					})
				} else {
					uni.showToast({
						title:this.$t('请先扫描要出库的袋号'),
						icon: 'none'
					})
				}
			},
			getChecked(){
				if(!this.value1) {
					uni.showToast({title:this.$t('请先扫描袋号'),icon:"none"})
					this.focus1 = false
					this.$nextTick(function(){
						this.focus1 = true
					})
					this.music.error()
					return 
				}
				let bagValue = this.value1
				let hasValue1 = this.data2.some((item,index) => {
					return item.query02 == bagValue
				})
				if(hasValue1) {
					let ite = ''
					this.data2.map((item,index) => {
						if(item.query02 == bagValue ){
							ite = item
						}
					})
					var aa = this.data.some(v=> {
						return v.query02 == ite.query02
					})
					if(ite != '' && !aa){
						this.data.push(ite)
						this.music.success()
					}else{
						this.music.error()
						uni.showToast({ title:this.$t(`请勿重复输入袋号${ite.query02}`), icon: 'none'})
					}
					this.value1 = ''
					this.focus1 = false
					this.$nextTick(function(){
						this.focus1 = true
					})
				} else {
					this.music.error()
					uni.showToast({
						title:this.$t('不存在该货品/箱码/托盘，请重新扫描'),
						icon: 'none'
					})
					this.focus1 = false
					this.$nextTick(function(){
						this.focus1 = true
					})
				}
			},
			checkChange(e) {
				if(e.status) {
					this.checkedArr.push(e.item)
				}else{
					this.checkedArr.map((item,index)=>{
						if(item.query01 == e.item.query01){
							this.checkedArr.splice(index,1)
						}
					})
				}
			},
			loadData(e){
				let data = {
					params:{
						listType: 'chuku', 
						pageSize:10000,
						pageNo:1
					}
				}
				if(e == 1) {this.params.pageNo = 1; this.data = []}
				this.$http.get('/base/pdaGapi/getList', data).then(res => {
					if(res.data.success){
						this.allNum = res.data.result.total
						this.data2 = res.data.result.records
						this.status = "noMore"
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
		padding-bottom: 100rpx;
		.scan {
			padding: 0 30rpx;
			padding-bottom: 20rpx;
			color: #808080;
			display: flex;
			justify-content: flex-end;
		
			.num {
				line-height: 42rpx;
				color: #1890ff;
				margin: 0 10rpx;
			}
		}
		.pageList {
			overflow: hidden;
			flex: 1;
			.btn {
				width: 90%;
				position: fixed;
				bottom: 15rpx;
				left: 50%;
				transform: translateX(-50%);
			}
			.foot {
				width: 100%;
				// background-color: pink;
				text-align: center;
				color: #0793ff;
			}
		}
		
		.baggingCode {
			margin-left: 20rpx;
		}
		
	}
</style>