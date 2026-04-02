<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="入库"></titleBar>
		<u-form ref="uForm" class="Uform">
			<u-form-item label="传票号" label-width='200' prop="value">
				<u-input v-model="value" :placeholder="$t('请扫描/输入传票号')" :focus="FocusObj.Focu100" @confirm="searchConfirm" />
			</u-form-item>
		</u-form>
			<!-- <search v-model="value" placeholder="请扫描/输入传票号" @confirm="searchConfirm" :isFocus="FocusObj.Focu100"></search> -->
		<view class="hint" @click="rukuxq">剩余任务：{{data2.length}}</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="true" :btnTitle="$t('入库')" @click="save(item)">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" 
					:key="v.key" 
					:type="v.type" 
					:title="v.text" 
					v-model="item[v.key]"
					fontSize='14' 
					color='#000'
					@confirm="ArrangeTextConfirm(v,index)"
					:inputIndex="inputIndex"
					:item='v'
					:aa="index"
				/>
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
		<u-toast ref="uToast" />
		<u-popup v-model="popupshow" mode="center" border-radius="20" :mask-close-able="false" :closeable="true">
			<view class="popupshow">
				<ArrangeText type="input" :title="$t('客户叉板')"  v-model="KHCB" fontSize='14' :isFocus="FocusObj.Focu101"/>
				<u-button type="primary" @click="itemTextEditSave">完成</u-button>
			</view>
		</u-popup>
		<model ref='uniModel'></model>
	 </view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				warehouseCode:"",
				inputIndex:-1,
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:1, // 总页数
				status: 'more',
				value:'',
				FocusObj:{
					Focu100:true,
					Focu101:false,
				},
				Domlist:[
					{
						text:'传票号',
						key:'query01',
						type:'text',
					},{
						text:'叉板铭板',
						key:'query020',
						type:'text',
					},{
						text:'收货日期',
						key:'query03',
						type:'text',
					},{
						text:'机种',
						key:'query05',
						type:'text',
					},{
						text:'数量',
						key:'query04',
						type:'text',
					}
					,{
						text:'叉板',
						key:'query30',
						type:'input',
						index:0
					}
				],
				data:[],
				data2:[],
				popupshow:false,
				KHCB:"",
			};
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			// this.loadData(1)
			this.loadData2(1)
		},
		methods: {
			rukuxq(){
				uni.navigateTo({
					url:"/pages/SXMD/income/putInDetail"
				})
			},
			loadData2(e){
				if(e == 1){
					this.data2 = []
				}
				let data = {
					params:{
						listType:'SXruku',
						query02:this.warehouseCode,
						pageNo: 1,
						pageSize: 1000000
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.data2 = [...this.data2,...res.data.result.records]
					}
				})
			},
			loadData(e){
				if(e == 1){
					this.data = []
				}
				let data = {
					params:{
						listType:'SXruku',
						query02:this.warehouseCode,
						query03:this.value,
						...this.params
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.allNum = res.data.result.total
						res.data.result.records.map((item,index)=>{
							item.query020 = utils.BoardNumberAnalysis(item.query02)
						})
						if(this.value){
							this.inputIndex = 0
						}
						this.data = [...this.data,...res.data.result.records]
						this.status = "noMore"
					}
				})
			},
		  // 搜索框回车事件
		  searchConfirm(e) {
			  this.params.pageNo = 1
			  if(!this.value){
				this.FocusObj.Focu100 = false
				this.$nextTick(()=>{
					this.FocusObj.Focu100 = true
				})
			  	return this.$refs.uToast.show({title: "请先扫描传票号！",type: 'error',})
			  }
			  this.loadData(1)
		  },
		  // 列表卡片中输入框的回车事件
		  ArrangeTextConfirm(e,index) {
			  if(e.key == 'query30'){
				  if(this.data[0][e.key] != this.data[0].query02){
					  this.music.error()
					  return this.$refs.uToast.show({title: "叉板不一致请确认！",type: 'error',})
				  }else{
					  this.save(this.data[index])
				  }
			  }
		  },
		  // 入库事件
		  save(e){
			  this.dataobj = e
			if(!this.value){
				this.FocusObj.Focu100 = false
				this.$nextTick(()=>{
					this.FocusObj.Focu100 = true
				})
				return this.$refs.uToast.show({title: "请先扫描传票号！",type: 'error',})
			}
			if(this.value != e.query01){
				return this.$refs.uToast.show({title: "传票不一致请确认！",type: 'error',})
			}
			if(e.query30 != e.query02){
				return this.$refs.uToast.show({title: "扫描叉板不一致请确认！",type: 'error',})
			}
			let data = {
				params:{
					listType:'SXsaoMiaoSN',
					query02:e.query05,// 物料编码
				}
			}
			// this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
			// 	let item = res.data.result.records[0]
			// 	if(this.warehouseCode == 'PMP' && item.query06 == '日产'){
			// 		this.FocusObj = {
			// 			Focu100:false,
			// 			Focu101:false
			// 		}
			// 		this.$nextTick(()=>{
			// 			this.popupshow = true
			// 			this.FocusObj.Focu101 = true
			// 		})
			// 	}else{
			// 		this.postdata(e)
			// 	}
			// })
			
			this.postdata(e)
			
		  },
		  postdata(e){
			  let data = {
			  	listType:"SXshouHuoFuHe",// 操作类型
			  	query01:"SXshouHuoFuHe", // 操作类型
			  	query02:this.warehouseCode,
			  	query03:e.query05,
			  	query04:e.query02,
			  	query05:e.query01,
			  }
			  let that = this
			  this.$refs.uniModel.open({
			  	title:'提示',
			  	content:'是否确认入库？',
			  	success(e) {
			  		if(e.confirm){
			  			uni.showLoading({title: '请稍后',mask: true});
			  			that.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
			  				if(res1.data.success) {
								that.music.success()
			  					that.value = ''
								that.popupshow = false
								that.data = []
			  					// that.loadData(1)
			  					that.loadData2(1)
								uni.showToast({title: '成功入库过账',icon: 'none', duration: 3000})
								that.inputIndex = -1
								that.FocusObj.Focu100 = false
								that.$nextTick(()=>{
									that.FocusObj.Focu100 = true
								})
			  				}else{
								that.music.error()
								uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
							}
			  			})
			  		}
			  	}
			  })
		  },
		  itemTextEditSave(){
			  let obj = utils.decodeRC(this.KHCB)
			  console.log(obj);
			  let data = {
			  	params:{
			  		listType:'KHGLJZGMA',
			  		query03:obj.query01,// 客户编码
			  	}
			  }
			  this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
			  	if(res.data.success) {
			  		if(this.dataobj.query05 == res.data.result.records[0].query02){
						  this.KHCB = ''
						  this.postdata(this.dataobj)
			  		}else{
						 this.KHCB = ""
						 this.music.error()
						 this.$refs.uToast.show({title: '叉板和客户叉板数据不一致',type: 'error',})

			  		}
			  	}else{
			  		this.KHCB = ""
			  		this.music.error()
			  		this.$refs.uToast.show({title: '叉板和客户叉板数据不一致',type: 'error',})

			  	}
			  	
			  })
		  },
		  // 上拉加载更多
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
.content{
	
		width: 100%;
		height: 100vh;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		
		.Uform{
			width: 90%;
			.formItemBody{
				width: 100%;
				height: 100%;
			}
			.formItemBody2{
				flex: 1;
				margin-left: 10rpx;
			}
		}
		/deep/ .u-form-item{
			padding: 4rpx 0;
		}	
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
		.hint{
			width: 100%;
			padding-right: 20rpx;
			font-size: 32rpx;
			color:  var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
		}
		/deep/ .u-form-item{
			padding: 2rpx 0;
		}	
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
		.pageList {
			overflow: hidden;
			flex: 1;
		}
		
		.popupshow{
			background: #fff;
			padding: 30px 20px 10px 20px;
			border-radius: 20rpx;
			overflow: hidden;
		}
	}
</style>