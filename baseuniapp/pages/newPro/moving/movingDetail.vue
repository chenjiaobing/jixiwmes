<template>
	<view class="box" :style="$store.state.skin">
		<title-bar title="移库详情"></title-bar>
		<!-- <scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower"> -->
			<detailCard class="card" v-for="(item,index) in data" :data="item" :key="index" :title="item.query08" :hasBtn="true" btnTitle="开始转移" @click="save(item)" >
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' />
				</template>
			</detailCard>
			
		<!-- 	<uni-load-more :status="status"></uni-load-more>
		</scroll-view> -->
		
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				status: 'more',
				taskYiku:{},
				data: [],
				Domlist:[{
					text:'货品编码',
					key:'materialCode',
					type:'text'
				},{
					text:'货品名称',
					key:'materialName',
					type:'text'
				},{
					text:'源库位',
					key:'sourceStorage',
					type:'text'
				},{
					text:'单位',
					key:'taskUnit',
					type:'text'
				},{
					text:'托码',
					key:'stackNo',
					type:'text'
				},{
					text:'移动数量',
					key:'completeNum',
					type:'input'
				},{
					text:'盛具',
					key:'tarStackNo',
					type:'input'
				},{
					text:'目标储位',
					key:'tarStorage',
					type:'input'
				}]
			}
		},
		onLoad(option) {
			this.taskYiku = JSON.parse(option.taskYiku)
			console.log(this.taskYiku,'详情')
		},
		onShow() {
			this.getTaskYikuList()
		},
		
		methods: {
			save(item) {
				if(!this.taskYiku.tarStackNo) return uni.showToast({title:'请扫描/输入盛具', icon:'none'})
				if(!this.taskYiku.tarStorage) return uni.showToast({title:'请扫描/输入目标储位', icon:'none'})
				let param = {
					params: {
						stackNo: this.taskYiku.tarStackNo
					}
				}
				
				this.$http.get('/base/pdaGapi/checkByStackNo',param).then(res => {
					if(res.data.success){
						this.updateTaskYiku()
					}else{
						this.taskYiku.tarStackNo = ''
						uni.showToast({title:res.data.message, icon:'none'})
					}
				})
				
			},
			
			fulfilYiku() {
				let that = this
				if(this.taskYiku.tarStorage) {
					this.$http.post('/busi/busiTaskYiku/fulfilYiku',this.taskYiku).then(res => {
						if(res.data.success){
							uni.showToast({title:'保存成功', icon:'none'})
							that.getTaskYikuList2()
						}else{
							that.taskYiku.tarStorage = ''
							uni.showToast({title:res.data.message, icon:'none'})
						}
					})	
				}
				
			},	
			
			updateTaskYiku(){
				let that = this
				this.$http.post('/busi/busiTaskYiku/updateTaskYiku',this.taskYiku).then(res => {
				if(res.data.success){
					that.fulfilYiku()
				}else{
					uni.showToast({title: res.data.message, icon:'none'})
				}
				})
			},
			
			getTaskYikuList2() {
			  this.$http.get('/busi/busiTaskYiku/getWwcList1', {
			 }).then(res => {
			 	if (res.data.success) {
			 		console.log(res.data.result, '数据')
			 		let arr = res.data.result
					if(arr && arr.length > 0){
						this.taskYiku = arr[0]
					}else{
						uni.showToast({title: '移库任务已完成', icon:'none'})
						setTimeout(function(){
							let pages = getCurrentPages();
							let prevPage = pages[pages.length - 2]; //上一页页面实例
							prevPage.$vm.getDetails()
							uni.navigateBack({delta: 1})
							// uni.navigateBack(1)
						},1500)
					}
			 	} else {
					uni.showToast({title: '操作失败', icon:'none'})
			 	}
			 })
			},
			
			
			getTaskYikuList() {
			  this.$http.get('/busi/busiTaskYiku/getWwcList', {
				  params:{
					  taskNo:this.taskYiku.taskNo
				  }
			 }).then(res => {
			 	if (res.data.success) {
			 		console.log(res.data.result, '数据')
			 		let arr = res.data.result
					if(arr && arr.length > 0){
						this.taskYiku = arr[0]
						this.data = arr
					}else{
						this.getTaskYikuList1()
					}
			 	} else {
					uni.showToast({title: '操作失败', icon: 'none'})
			 	}
			 })
			},
			
			getTaskYikuList1() {
			  this.$http.get('/busi/busiTaskYiku/getWwcList1', {
			 }).then(res => {
			 	if (res.data.success) {
			 		console.log(res.data.result, '数据')
			 		let arr = res.data.result
					if(arr && arr.length > 0){
						uni.showToast({title: '移库任务已收取完', icon: 'none'})
					}else{
						uni.showToast({title: '移库任务已完成', icon: 'none'})
						setTimeout(function(){
							uni.navigateBack(1)
						},1500)
					}
			 	} else {
					uni.showToast({title: '操作失败', icon: 'none'})
			 	}
			 })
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
		.card {
			margin-top: 20rpx;
		}
		.pageList {
			overflow: hidden;
			flex: 1;
		}
		
	}
</style>