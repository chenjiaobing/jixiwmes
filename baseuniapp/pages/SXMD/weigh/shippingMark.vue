<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="打印唛头">
			<template slot="right">
				<view class="" style="font-size: 16px;" @click="titleBarRightClick">{{$t('未打印')}}</view>
			</template>
		</titleBar>
		<u-form ref="uForm" class="Uform">
			<!-- <u-form-item label="系统柜号" label-width='200' prop="query1">
				<u-input v-model="value" :placeholder="$t('请输入系统柜号')" :focus="FocusObj.Focus1"
					@confirm="searchConfirm(1)" />
			</u-form-item>
			<u-form-item label="交货单号" label-width='200' prop="query2">
				<u-input v-model="value1" :placeholder="$t('请输入交货单号')" :focus="FocusObj.Focus2"
					@confirm="searchConfirm(2)" />
			</u-form-item> -->
			<u-form-item label="叉板" label-width='200' prop="query4">
				<u-input v-model="value2" :placeholder="$t('请扫描叉板')" :focus="FocusObj.Focus3"
					@confirm="searchConfirm(3)" />
			</u-form-item>
			<u-form-item label="序列号" label-width='200' prop="query4">
				<u-input v-model="value10" :placeholder="$t('请扫描序列号')" :focus="FocusObj.Focus4"
					@confirm="searchConfirm(4)" />
			</u-form-item>
			<u-form-item label="" label-width='200' prop="query1" >
					<view class="" style="display: flex;width: 100%;">
						<view class="" style="display: flex;width: 40%;">
							<view class="">唛头类型</view>
							<view class="formItemBody2"  :style="{color:value4?'#000':'#bbb'}" @click="uInputClick2()">
								{{value4?value4:$t('请选择')}}
							</view>
						</view>
						<view class="" style="display: flex;width: 60%;">
							<view class="">打印机</view>
							<view class="formItemBody2"  :style="{color:value3.label?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
								{{value3.label?value3.label:$t('请选择')}}
							</view>
						</view>
					</view>
			</u-form-item>
			<u-form-item label="" label-width='200' prop="query1" v-if="warehouseCode !== 'PMZ' && query07=='出口GM'">
			<view class="" style="display: flex;width: 60%;" >
				<view class="">出口GM打印机</view>
				<view class="formItemBody3"  :style="{color:value5?'#000':'#bbb'}" @click="uInputClick3('PMPGMDayYin')">
					{{value5?value5:$t('请选择')}}
				</view>
			</view>
			</u-form-item>
		</u-form>
		
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="isbut" :btnTitle="$t('打印')" @click="save(item)">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" 
					:key="v.key" 
					:type="v.type" 
					:title="v.text" 
					v-model="item[v.key]"
					fontSize='14' 
					color='#000'
					@confirm="ArrangeTextConfirm(v)"
				/>
				</template>
			</detailCard>
		</scroll-view>
		
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
			<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				query07:'',
				uSelectShow:false,
				uSelectList:[],
				warehouseCode:"",
				params: {
					pageNo: 1,
					pageSize: 10
				},
				isbut:false,
				allNum:1, // 总页数
				status: 'more',
				value:'',
				value1:'',
				value2:'',
				value3:{},
				value4:'',
				value5:'',
				value10:'',
				FocusObj:{
					Focus3:true,
					Focus2:false,
					Focus4:false,
				},
				Domlist:[{
						text:'系统柜号',
						key:'query04',
						type:'text',
					},{
							text:'C/NO',
							key:'query08',
							type:'text',		
					},{
						text:'交货单',
						key:'query03',
						type:'text',
					},{
						text:'叉板',
						key:'query020',
						type:'text',
					},{
						text:'数量',	
						key:'query02',
						type:'text',
					}
				],
				data:[],
				selectkey:"",
				selectkeys:"",
			};
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			if(uni.getStorageSync("SX_DAYIN_JI")){
				this.value3 = uni.getStorageSync("SX_DAYIN_JI")
			}
		},
		methods: {
			// 跳转入库
			titleBarRightClick(e){
				uni.navigateTo({
					url:"/pages/SXMD/weigh/shippingMark2"
				})
			},
			// 输入框光标聚焦
			resetFocus(e){
				for(let key in this.FocusObj){
					this.FocusObj[key] = false
				}
				this.$nextTick(()=>{
					this.FocusObj[e] = true
				})
			},
			// 下拉框选择后赋值
			selectConfirm(e) {
				if(this.selectkey == "SX_DAYIN_JI"){
					uni.setStorageSync('SX_DAYIN_JI', e[0]);
					this.value3 = e[0]
				}else if(this.selectkey == "PMPGMDayYin"){
					this.value5 = e[0].value
				}else{
					this.value4 = e[0].value
				}
			},
			
			uInputClick2(e){
				this.selectkey = e
				if(e != 'SX_DAYIN_JI'){
					this.uSelectList = [
						{value: "ZC01", label: '正唛头' },
						{value: "ZC02", label: '副唛头' },
						{value: "ZC03", label: '双唛头' },
					]
					this.uSelectShow = true
				}else{
					this.$http.get('/sys/dict/getDictItems/' + e).then(res => {
						if (res.data.result.length > 0) {
							let arr = []
							res.data.result.map(item=>{
								arr.push({value: item.value, label: item.text })
							})
							this.uSelectList = arr
							this.uSelectShow = true
						}
					})
				}
			},
		uInputClick3(e){
		    if(e != 'PMPGMDayYin'){
		        this.uSelectList = [
		            {value: "ZC01", label: '出口B版' },
		        ]
		        this.uSelectShow = true
		        this.selectkey = e
		    }else{
		        this.$http.get('/sys/dict/getDictItems/' + e).then(res => {
		            if (res.data.result.length > 0) {
		                let arr = []
		                res.data.result.map(item=>{
		                    arr.push({value: item.value, label: item.text })
		                })
		                this.uSelectList = arr
		                this.uSelectShow = true
		                this.selectkey = e
		            }
		        })
		    }
		},

			empty(){
				this.data = []
				this.value = ""
				this.value2 = ""
			},
			save(e){
				if(!this.value3.value) return this.$refs.uToast.show({title: '请选择打印机',type: 'error'}) 
				// if(!this.value4) return this.$refs.uToast.show({title: '请选择唛头类型',type: 'error'}) 
				uni.showLoading({title: '请稍后',mask: true});
				let arr = []
				let data = {
					listType:"SXPBDYmaitou",// 操作类型
					query02:this.warehouseCode,// 仓库
					query03:e.query01,// 板号
					query04:e.query05,// 物料
					query05:e.query06,// 类型
					query06:this.value3.value,// 打印机
					query07:this.value4,// 类型
					query08:e.query03,// 交货单
					query10:this.value5,  //出口B版
				}
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 2000})
					if(res1.data.success) {
						this.resetFocus('Focus3')
						this.empty()
					}
				})
			},
		  // 搜索框回车事件
		  searchConfirm(e) {
			  if(!this.value2){
				  uni.showToast({title: "叉板不能为空",icon: 'none'})
				  this.resetFocus('Focus4')
				  return
			  } 
			  if(e == 3){
				  let data = {
				  	params:{
				  		listType:'pda_dayinmaitou',
				  		query02:this.warehouseCode,
				  		query03:this.value2,
				  		query04:this.value1,
				  		query05:this.value,
				  	}
				  }
				  this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
				  	if(res.data.success) {
				  		res.data.result.records.map((item)=>{
				  			item.query020 = utils.BoardNumberAnalysis(item.query01)
				  		})
				  		this.data = res.data.result.records
				  		this.query07 = this.data[0].query07;
						this.resetFocus('Focus4')
						this.isbut = false
						this.value10 = ""
				  	}else{
				  		uni.showToast({title: "查询不到任务信息",icon: 'none'})
				  		this.data = []
				  	}
				  })
			  }else if(e == 4){
				  if(!this.value10){
					  uni.showToast({title: "序列号不能为空",icon: 'none'})
					  this.resetFocus('Focus4')
					  return
				  } 
				  let obj = utils.decode(this.value10)
				  let data = {
				  	params:{
				  		listType:'SXchazhaoxuliehchaban',
				  		query02:obj.query01,
				  		query03:obj.query02,
				  	}
				  }
				  this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
				  	if(res.data.success) {
						let item = res.data.result.records[0]
				  		let data = {
				  			params:{
				  				listType:'pda_dayinmaitou',
				  				query02:this.warehouseCode,
				  				query06:item.query01,
				  			}
				  		}
				  		this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
				  			if(res.data.success) {
								let item2 = res.data.result.records[0]
				  				if(item2.query01 == this.value2){
									this.isbut = true
								}
								this.value10 = ""
				  			}else{
								this.value10 = ""
								this.resetFocus('Focus4')
				  				uni.showToast({title: "叉板中没有此序列号",icon: 'none'})
				  			}
				  		})
				  	}else{
						this.value10 = ""
						this.resetFocus('Focus4')
				  		uni.showToast({title: "查询不到序列号信息",icon: 'none'})
				  	}
				  	
				  })
			  }
			
		  },
		  // 列表卡片中输入框的回车事件
		  ArrangeTextConfirm(e) {},
		  // 上拉加载更多
		  scrollLower() {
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
		flex-direction: column;
		.pageList {
			overflow: hidden;
			flex: 1;
			.title{
				font-size: 20px;
				color:var(--primary-color) ;
			}
		}
		.Uform {
			width: 90%;
			.Uinput {
				::placeholder {
					text-align: right;
				}
			}
		}
		
		/deep/ .u-form-item{
			padding: 2rpx 0;
		}	
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
			.formItemBody2{
				flex: 1;
				margin-left: 10rpx;
			}
			.formItemBody3{
				flex: 1;
				margin-left: 10rpx;
			}
	}
</style>
