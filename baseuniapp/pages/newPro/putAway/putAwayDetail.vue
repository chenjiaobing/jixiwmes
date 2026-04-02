<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="title">
			<template slot="right">
				<view class="" style="font-size: 12px;" @click="Reporting">
					{{$t('异常上报')}}
				</view>
			</template>
		</titleBar>
		<search v-model="value" :placeholder="$t('请扫描拣货储位')" :isFocus="focus" @confirm="loadData(1,1)"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :data="item" :key="item.id" :ref="'detailCard'+item.id">
				<template slot="title">
					<view class="title">{{$t('拣货储位')}}{{item.query05}}</view>
				</template>
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text"
						v-model="item[v.key]" fontSize='14'
						:color="v.key=='query01'? '#0793ff':'#000'"/>
						
					<ArrangeText v-if="Number(EwnCount) < Number(item.query07) "  type="input" :title="$t('确认数量')" v-model="item.query32" fontSize='14' @confirm="save(item,index,1)"/>
					
					<ArrangeText v-if="Number(EwnCount) >= Number(item.query07) " :color="item.query32 == item.query07? '#0793ff':'#f00'"  type="text" :title="$t('已扫数量')" v-model="item.query32" fontSize='14'/>
					<ArrangeText ref="brInput33" v-if="Number(EwnCount) >= Number(item.query07) "  type="input" :title="$t('条码')" v-model="item.query33" fontSize='14' @confirm="save(item,index,2)"/>
					
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
		<model ref='uniModel'></model>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				focus: true,
				title: '',
				value: '',
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum: 3, // 总页数
				status: 'more',
				query20:'',
				scanData: [], // 存储已经扫描过的对象数组
				data: [],
				Domlist: [{
					text: this.$t('拣货提醒'),
					key: 'query01',
					type: 'text'
				}, {
					text: this.$t('商品名称'),
					key: 'query06',
					type: 'text'
				}, {
					text: this.$t('商品条码'),
					key: 'query12',
					type: 'text'
				},{
					text: this.$t('批次'),
					key: 'query03',
					type: 'text'
				}, {
					text: this.$t('数量'),
					key: 'query07',
					type: 'text'
				}, {
					text: this.$t('托盘'),
					key: 'query04',
					type: 'text'
				},
				],
				EwnCount:10
			}
		},
		onLoad: function(options) {
			this.title = options.orderId
			this.query20 = options.query20
			this.loadData()
			this.allNum = this.data.length
		},
		methods:{
			getWhControl(warehouseCode){
				let data = {
					params:{
						warehouseCode: warehouseCode, 
					}
				}
				this.$http.get('/wmsConfig/confWhControl/list', data).then(res => {
					if(res.data.result.records.length > 0){
						this.EwnCount =res.data.result.records[0].ewnCount
					}
				})
			},
			Reporting(){
				let path = this.$router.history.current.path
				let query = this.$router.history.current.query
				if(query){
					query = JSON.stringify(query)
				}
				uni.navigateTo({
					url: `/pages/newPro/reportAbnormal/reportAbnormal?path=${path}&query=${query}&linkType=下架`  
				});
			},
			loadData(e,v) {
				if(e == 1) {this.params.pageNo = 1;this.data = []}
				let that = this
				let data = {
					params:{
						listType: 'xjxq', 
						query02: that.title,
						// query03: that.value,
						query04: that.value,
						...this.params
					}
				}
				that.$http.get('/base/pdaGapi/getList', data).then(res => {
					if(res.data.success) {
						that.allNum = res.data.result.pages
						if(res.data.result.records.length > 0) {
							this.getWhControl(res.data.result.records[0].query21)
							that.data = [...that.data, ...res.data.result.records]
							that.data.map(item=>{
								item.query32 = 0
							})
							that.status = "noMore"
							if(v == 1){
								this.music.success()
							}
						} else {
							that.data = []
							if(v == 1){
								this.music.error()
							}
							uni.showToast({ title:this.$t('暂无下架任务！'), icon: 'none'})
							setTimeout(function(){
								let pages = getCurrentPages();
								let prevPage = pages[pages.length - 2]; //上一页页面实例
								prevPage.$vm.loadData(1)
								uni.navigateBack({delta: 1})
							},800)
						}
					}else{
						if(v == 1){
							this.music.error()
						}
					}
				})
			},
			save(e,i,type){
				let data = {
					listType: 'xiajia',
					...e,
					query11: e.query04,
					query20:this.query20
				}
				
				if(type == 1){ // 大于配置数量 输入数量保存
					if(Number(e.query32)  == Number(e.query07)){
						this.postData(data)
					}else{
						uni.showToast({ title:this.$t('输入数量不一致，请确认！'), icon: 'none'})
						this.music.error()
					}
				}else if(type == 2){ // 小于配置数量 扫条码计数保存
					let num =  this.data[i].query32
					if(e.query33 == e.query12){
						num = num + 1
						if(Number(num) <  Number(e.query07)){
							this.data.splice(i,1,{...this.data[i],query32:num,query33:''})
							this.music.success()
							this.$refs['brInput33'][0].setFocus(true)
						}else if(Number(num) ==  Number(e.query07)){
							this.data.splice(i,1,{...this.data[i],query32:num})
							this.postData(data)
						}
					}else{
						this.data.splice(i,1,{...this.data[i],query33:''})
						this.$refs['brInput33'][0].setFocus(true)
						uni.showToast({ title:this.$t('扫描条码不一致，请确认！'), icon: 'none'})
						this.music.error()
					}
				}
			},
			postData(data){
				uni.showLoading({title: this.$t('请稍后'),mask: true});
				this.$http.post('/base/pdaPapi/postdata2',data).then(v=>{
					uni.showToast({ title: v.data.message, icon: 'none'})
					if(v.data.success){
						this.music.success()
						this.loadData(1)
					}else{
						this.music.error()
					}
				})
			},
			clear(e) {
				this.value = e
				this.loadData(1)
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
		height: 100vh;
		display: flex;
		flex-direction: column;
		padding-bottom: 10rpx;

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

			// .btn {
			// 	// margin-top: 400rpx;
			// 	position: fixed;
			// 	bottom: 15rpx;
			// 	left: 50%;
			// 	transform: translateX(-50%);
			// }
		}

	}
</style>
