<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="下架">
		</titleBar>
		<!-- <search v-model="value" placeholder="请选择系统柜号" @confirm="searchConfirm" :isFocus="FocusObj.Focu100"></search> -->
		<u-form ref="uForm" class="Uform">
			<u-form-item label="系统柜号" label-width='200' prop="query1">
				<view 
					class="formItemBody" 
					:style="{color:value?'#000':'#bbb'}"  
					@click="uInputClick(1)">
					{{value?value:$t('请选择系统柜号')}}
				</view>
				<u-button type="primary" @click="generateFlTask">生成任务</u-button>
			</u-form-item>
			<u-form-item label="仓位" label-width='200' prop="query1">
				<u-input v-model="form.query1" :placeholder="$t('请扫描仓位')" :focus="FocusObj.Focus1" @confirm="ScanConfirm(1)" />
			</u-form-item>
		</u-form>
		<view class="hint">此柜剩余任务：{{data.length}}</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="false" :btnTitle="$t('去下架')" @click="checkByStackNo(item)">
				<template slot="title">
					<view class="title"><text selectable="true">{{$t('下架仓位：') + item.query10}}</text></view>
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
				/>
				</template>
			</detailCard>
		</scroll-view>
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		<u-toast ref="uToast" />
		<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				form:{},
				warehouseCode:"",
				uSelectList:[],
				uSelectShow:false,
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:1, // 总页数
				status: 'more',
				value:'',
				FocusObj:{
					Focus1:true,
				},
				Domlist:[
						{
							text:'叉板铭板',
							key:'query020',
							type:'text',
						},{
							text:'入库日期',
							key:'query07',
							type:'text',
						},{
							text:'物料编码',
							key:'query14',
							type:'text',
						},{
							text:'库位属性',
							key:'query13',
							type:'text',
						},{
							text:'数量',
							key:'query05',
							type:'text',
						}
					],
				data:[
					
				],
			};
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			if(this.value){
				this.resetFocus("Focus1")
				this.loadData(1)
			}
		},
		methods: {
			ScanConfirm(){
				if(!this.form.query1){
					this.resetFocus("Focus1")
					return this.$refs.uToast.show({title: '请扫码仓位',type: 'error',})
				}
				this.loadData(1,1)
			},
			generateFlTask(){
				let data = {
					query02:this.warehouseCode,
					query03:this.value
				}
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.post('/pda/pdaPost/SXshengchengfalioa',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none'})
					if(res1.data.success) {
						this.loadData(1)
					}
				})
			},
			checkByStackNo(e){
				this.form.query1 = ""
				let a =  encodeURIComponent(JSON.stringify(e))
				uni.navigateTo({
					url:"/pages/SXMD/putOff/putOffDetail?item=" + a
				})
			},
			uInputClick(){
				let data = {
					params:{
						listType:'guihao_xiajia',
						query02:"jipei",
						query03:this.warehouseCode,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.uSelectShow = true
						let arr = []
						res.data.result.records.map(item=>{
							arr.push({ value: item.query01, label:  item.query01 })
						})
						this.uSelectList = arr
					}else{
						this.$refs.uToast.show({title: '查询不到可以下架的柜号！',type: 'error',})
					}
				})
			},
			selectConfirm(e){
				let value =  e[0].value
				this.value = value
				this.resetFocus("Focus1")
				this.loadData(1)
			},
			resetFocus(e) {
				for (let key in this.FocusObj) {
					this.FocusObj[key] = false
				}
				this.$nextTick(() => {
					this.FocusObj[e] = true
				})
				console.log(this.FocusObj);
			},
			loadData(e,i){
				if(e == 1){
					this.data = []
				}
				let data = {
					params:{
						listType:'SX_xiajia',
						query02:this.value,
						query05:this.warehouseCode,
						query07:uni.getStorageSync('login_user_info').username,
						...this.params
					}
				}
				if(this.form.query1){
					data.params.query06 = this.form.query1
				}
				if(this.warehouseCode == 'PMZ') {
					data.params.listType = 'sx_pmz_xiajiaxiangqing'
					this.Domlist = [{
							text:'叉板铭板',
							key:'query08',
							type:'text',
						},
						// {
						// 	text:'物料编码',
						// 	key:'query03',
						// 	type:'text',
						// },
						{
							text:'入库日期',
							key:'query07',
							type:'text',
						},{
							text:'数量',
							key:'query05',
							type:'text',
						},{
							text:'机种',
							key:'query13',
							type:'text',
						}
					]
				}else{
					this.Domlist = [
						{
							text:'叉板铭板',
							key:'query020',
							type:'text',
						},{
							text:'入库日期',
							key:'query07',
							type:'text',
						},{
							text:'物料编码',
							key:'query14',
							type:'text',
						},{
							text:'库位属性',
							key:'query13',
							type:'text',
						},{
							text:'数量',
							key:'query05',
							type:'text',
						}
					]
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						if(this.warehouseCode != 'PMZ'){
							res.data.result.records.map((item)=>{
								item.query020 = utils.BoardNumberAnalysis(item.query02)
								item.query14 = item.query14?item.query14:""
							})
							this.data = this.paixu([...this.data,...res.data.result.records])
						}else{
							this.data = [...this.data,...res.data.result.records]
						}
						if(i){
							this.checkByStackNo(this.data[0])
						}
					}
				})
			},
			paixu(arr){
				arr.sort((a, b) => {
				    return a.query14.localeCompare(b.query14);
				});
				return arr
			},
		  // 搜索框回车事件
		  searchConfirm(){
			  this.params.pageNo = 1
			  if(!this.value){
				this.FocusObj.Focu100 = false
				this.$nextTick(()=>{
					this.FocusObj.Focu100 = true
				})
			  	return uni.showToast({title: "请先扫描叉板！" ,icon: 'none'})
			  }
			  this.loadData(1)
		  },
		  // 列表卡片中输入框的回车事件
		  ArrangeTextConfirm(e,index) {
			  if(e.key == 'query20'){
				  if(this.data[index][e.key] != this.data[index].query10){
					  this.music.error()
					  return uni.showToast({title: "仓位不一致请确认！" ,icon: 'none'})
				  }else{
					  this.music.success()
				  }
			  }
			  if(e.key == 'query21'){
				  if(this.data[index][e.key] != this.data[index].query02){
					  this.music.error()
					  return uni.showToast({title: "叉板不一致请确认！" ,icon: 'none'})
				  }else{
					  this.music.success()
					  this.save(this.data[index])
				  }
			  }
		  },
		  // 入库事件
		  save(e){
			uni.showLoading({title: '请稍后',mask: true});
			let arr = []
			let data = {
			  listType:"SXxiajiabaocun",// 操作类型
			  query01:e.query01,// 交货单
			  query04:e.query03,// sku
			  query05:e.query04,// 物料名称
			  query06:e.query10,// 下架仓位
			  query07:e.query05,// 数量
			  query08:e.query06,// 单位
			  query10:e.query08,// 批次
			  query11:e.query02,// 叉板
			  query12:e.query05,// 数量
			  query13:this.warehouseCode,// 仓库
			  query14:e.query11,// 柜号
			  query30:'确认'
			}
			this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
				uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
				if(res1.data.success) {
					this.loadData(1)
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
		align-items: center;
		justify-content: center;
		flex-direction: column;
		.but{
			border: 1px solid  var(--primary-color);
			margin: 5rpx 0 5rpx 40rpx ;
			padding: 0 5rpx;
			border-radius: 10rpx;
		}
		.Uform{
			width: 90%;
			.Uinput{
				::placeholder{
					text-align: right;
				}
			}
			.formItemBody{
				flex: 1;
			}
		}
		/deep/ .u-form-item{
			padding: 2rpx 0;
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
