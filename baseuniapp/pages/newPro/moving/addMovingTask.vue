<template>
	<view class="box" :style="$store.state.skin">
		<title-bar :title="$t('新建移库任务')"></title-bar>
		<view class="searcher">
			<!-- <search v-model="barCode" :placeholder="$t('输入或扫描货品条码查询')" @confirm="getDetails(1)" :isFocus="focus1" @close="clear('barCode')" ></search> -->
			<search v-model="storageCode" :placeholder="$t('输入或扫描箱码/储位')" @confirm="getDetails(1)" :isFocus="focus1" @close="clear('storageCode')" ></search>
			<!-- <search v-model="supplierCode" :placeholder="$t('输入货品名称查询')" @confirm="getDetails(1)" :isFocus="focus2" @close="clear('supplierCode')" ></search> -->
			<!-- <search v-model="storageCode" :placeholder="$t('输入或扫描仓位查询')" @confirm="getDetails(1)" :isFocus="focus3" @close="clear('storageCode')" ></search> -->
			<search v-model="barCode" :placeholder="$t('输入或扫描物料号/物料名称')" @confirm="getDetails(1)" :isFocus="focus3" @close="clear('barCode')" ></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :data="item" :key="index" :title="item.query08" :hasBtn="true" :btnTitle="$t('选择移库')" @click="save(item)" >
				<template slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' />
				</template>
			</detailCard>
			
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		components:{
			
		},
		data() {
			return {
				allNum: '',
				barCode: '',
				supplierCode: '',
				storageCode: '',
				storageType:'',
				type: '',
				total: 0,
				status: 'more',
				focus1: true,
				focus2: false,
				focus3: false,
				data: [],
				params: {
					pageNo: 1,
					pageSize: 10
				},
				Domlist:[
					{
					text:this.$t('客户编码'),
					key:'supplierCode',
					type:'text'
				},
					{
					text:this.$t('客户名称'),
					key:'supplierName',
					type:'text'
				},
					{
					text:this.$t('商品条码'),
					key:'barCode',
					type:'text'
				}
				,{
					text:this.$t('商品名称'),
					key:'materialName',
					type:'text'
				},{
					text:this.$t('仓位'),
					key:'storageCode',
					type:'text'
				},{
					text:this.$t('单位'),
					key:'unit',
					type:'text'
				},{
					text:this.$t('数量'),
					key:'stockNum',
					type:'text'
				}]
			}
		},
		
		onLoad(){	
			this.getDetails(1)
		},
		
		methods:{
			getDetails(e) {
				if(e == 1){this.params.pageNo = 1; this.data = [] }
				// if (!this.barCode && !this.storageCode) {
				//   uni.showToast({title: res.data.message,icon: 'none'})
				// }
				let data = {
					params:{
						barCode:this.barCode,
						supplierCode:this.supplierCode,
						storageType:this.storageType,
						storageCode:this.storageCode,
						pageSize:this.params.pageSize,
						pageNo:this.params.pageNo
					}
				}
				this.$http.get('/busi/busiStock/getViewPage', data).then(res => {
					if (res.data.success) {
						this.allNum = res.data.result.pages
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"	
					}
					
				})
			},
			
			save(item) {
				let that = this
				uni.showModal({
				    title: this.$t('确认信息'),
				    content: this.$t('确定新建移库任务？'),
					cancelText: this.$t('取消'), // 取消按钮的文字  
					confirmText: this.$t('确认'),
				    success: function (res) {
				        if (res.confirm) {
							that.$http.post('/busi/busiTaskYiku/addYikuTask',item).then(res => {
								console.log(res,110)
								if(res.data.success){
									uni.showToast({title:that.$t('保存成功'),icon:'none'})
									setTimeout(function(){
										let pages = getCurrentPages();
										let prevPage = pages[pages.length - 2]; //上一页页面实例
										prevPage.$vm.queryCondition = {
											stackNo: item.stackNo,
											sourceStorage: item.storageCode,
											materialCode: item.materialCode
										}
										prevPage.$vm.value = item.stackNo
										prevPage.$vm.mbnum = item.useableNum
										prevPage.$vm.getDetails(1)
										uni.navigateBack({delta: 1})
										// uni.navigateBack(1)
									},500)
								}else{
									uni.showToast({title:res.data.message,icon:'none'})
								}
							})
							// that.addYikuTask(item)
				        } else if (res.cancel) {
				            console.log('用户点击取消');
				        }
				    }
				})
				
			},
			
			clear(e) {
				this.data = []
				if(e == 'barCode') {
					this.barCode = ''
				} else if(e == 'supplierCode') {
					this.supplierCode = ''
				} else {
					this.storageCode = ''
				}
				this.getDetails(1)
			},
			
			scrollLower() {
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				this.params.pageNo++
				this.getDetails()
			},
			
		}
	}
</script>

<style lang="less" scoped>
	.box{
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
