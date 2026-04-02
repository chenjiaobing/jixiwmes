<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="上架"></titleBar>
		<search v-model="value" placeholder="请扫描叉板" @confirm="searchConfirm" :isFocus="FocusObj.Focu100"></search>
		<view class="hint">剩余任务：{{data2.length}}</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="false" :btnTitle="$t('上架')" @click="save(item)">
				<template slot="title">
					<view class="title" v-show="item.query08">{{$t('推荐仓位：')+ item.query08}}</view>
				</template>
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
				itme_index:-1,
				allNum:1, // 总页数
				status: 'more',
				value:'',
				FocusObj:{
					Focu100:true,
				},
				Domlist:[
					{
						text:'机种号',
						key:'query05',
						type:'text',
					},{
						text:'叉板铭板',
						key:'query020',
						type:'text',
					},{
						text:'入库日期',
						key:'query03',
						type:'text',
					},{
						text:'数量',
						key:'query04',
						type:'text',
					},{
						text:'仓位',
						key:'query20',
						type:'input',
						index:0
					}
				],
				data:[],
				data2:[],
			};
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			this.loadData(1)
			this.loadData2(1)
			if(this.warehouseCode == 'PMZ'){
				this.Domlist = [
					{
						text:'叉板铭板',
						key:'query020',
						type:'text',
					},{
						text:'入库日期',
						key:'query03',
						type:'text',
					},{
						text:'数量',
						key:'query04',
						type:'text',
					},{
						text:'仓位',
						key:'query20',
						type:'input',
						index:0
					}
				]
			}
		},
		methods: {
			getCW(){
				let data = {
					params:{
						listType:'sx_huoqu_cangwei',
						query02:this.warehouseCode,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.data[0].query08 = res.data.result.records[0].query01
					}
				})
			},
			loadData2(e){
				if(e == 1){
					this.data2 = []
				}
				let data = {
					params:{
						listType:'SXshangjia',
						query02:this.warehouseCode,
						pageNo: 1,
						pageSize: 1000000
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.data2 = res.data.result.records
					}
				})
			},
			loadData(e){
				if(e == 1){
					this.data = []	
				}
				let data = {
					params:{
						listType:'SXshangjia',
						query02:this.warehouseCode,
						query03:this.value,
						...this.params
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						res.data.result.records.map((item)=>{
							if(this.warehouseCode != 'PMZ'){
								item.query020 = utils.BoardNumberAnalysis(item.query02)
							}else{
								item.query020 = item.query02
							}
							item.query08 = ""
						})
						this.data = [...this.data,...res.data.result.records]
						if(this.value){
							this.inputIndex = 0
							this.getCW()
						}
						
					}
				})
			},
		  // 搜索框回车事件
		  searchConfirm(){
			  this.params.pageNo = 1
			  if(!this.value){
				this.FocusObj.Focu100 = false
				this.$nextTick(()=>{
					this.FocusObj.Focu100 = true
				})
			  	return this.$refs.uToast.show({title: '请扫描叉板',type: 'error'}) 
			  }
			  if(this.value.substring(0,2) != '99' && this.value.substring(0,2) != '88' && this.value.substring(0,2) != '00'){
				this.FocusObj.Focu100 = false
				this.$nextTick(()=>{
					this.FocusObj.Focu100 = true
				})
				this.value = ''
				return this.$refs.uToast.show({title: '叉板规则不符合要求，请先理货生成WMS系统板号',type: 'error'}) 
			  }
			  this.loadData(1)
		  },
		  ArrangeTextConfirm(e,index) {
			  if(this.data[index].query09 == 'RH'){
				  let str = this.data[index].query20
				  let a = str[str.length - 1]
				  console.log(a);
				  if(a != 'R'){
					  return this.$refs.uToast.show({title: this.data[index].query09 + '机种请上架到仓位最后为R的仓位',type: 'error'})
				  }
			  }
			  if(this.data[index].query02.substring(0,2) != '99' && this.data[index].query02.substring(0,2) != '88' && this.data[index].query02.substring(0,2) != '00'){
				  this.FocusObj.Focu100 = false
				  this.$nextTick(()=>{
					this.FocusObj.Focu100 = true
				  })
				this.value = ''
				this.data[index][e.key] = ''
			  	return this.$refs.uToast.show({title: '叉板规则不符合要求，请先理货生成WMS系统板号',type: 'error'}) 
			  }
			  
			  if(this.value != this.data[index].query02){
				  this.data[index][e.key] = ""
				  return this.$refs.uToast.show({title: '叉板与当前任务不对应，请确认！',type: 'error'}) 
			  }
			  this.itme_index = index
			  if(this.data[index][e.key]){
				  
				  let that = this
				  this.$refs.uniModel.open({
				  	title:'提示',
				  	content:'是否上架到' + that.data[index].query20 + "?",
				  	success(e) {
				  		if(e.confirm){
							let data = {
								params:{
									listType:'SXlpkucun2',
									query02:this.warehouseCode,
									query03:that.data[index].query20,
								}
							}
							that.$http.get('/base/lwpdaGapi/getList',data).then(res1 => {
								if(!res1.data.success){
									that.postData()
								}else{
									if(that.warehouseCode == 'PMZ'){
										that.$refs.uniModel.open({
											title:'提示',
											content:"当前仓位已存放货物，请确认是否合板?",
											success(e) {
												if(e.confirm){
													console.log(res1.data);
													that.postData(res1.data.result.records[0].query01)
													// 需要接口修改为可以上架到目标仓位叉板上
												}
											}
										})
									}else{
										return that.$refs.uToast.show({title: '该仓位已有叉板，请重新扫描！',type: 'error'}) 
									}
								}
							})
				  		}
				  	}
				  })
			  }else{
				  this.music.error()
				  return this.$refs.uToast.show({title: '请扫描仓位',type: 'error'}) 
			  }
		  },
		  postData(e){
			  uni.showLoading({title: '请稍后',mask: true});
			  let data = {
			  	  listType:"SXsahngjia",// 操作类型
			  	  query02:this.data[this.itme_index].query01, // 传票
			  	  query03:this.data[this.itme_index].query02, // 箱码
			  	  query04:this.warehouseCode, // 仓库
			  	  query05:JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).factory, // 工厂
			  	  query06:JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).addrNo, // 库存地点
			  	  query07:this.data[this.itme_index].query03, // 入库日期
			  	  query12:this.data[this.itme_index].query20, // 目标仓位
			  	  query13:e, // 是否合板
			  }
			  this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
			  	uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
			  	if(res1.data.success) {
					this.value = ''
					this.inputIndex = -1
					this.FocusObj.Focu100 = false
					this.$nextTick(()=>{
						this.FocusObj.Focu100 = true
					})
					this.itme_index = -1
			  		this.loadData(1)
			  		this.loadData2(1)
			  	}
			  })
		  },
		  // 上拉加载更多
		  scrollLower() {
		  	if (this.params.pageNo >= this.allNum) {
		  		this.status = "noMore"

		  	} else {
		  		this.status = "loading"
		  	}
			
		  },
		  }
	}
</script>

<style lang="less" scoped>
.content{
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;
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
			.title{
				font-size: 20px;
				color:var(--primary-color) ;
			}
		}
		
	}
</style>
