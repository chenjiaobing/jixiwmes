<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="包材收货"></titleBar>
		<search v-model="value1" placeholder="请扫描收货单号" @confirm="searchConfirm(1)" :isFocus="FocusObj.Focus1"></search>
		<search v-model="value2" placeholder="请扫描包材编码" @confirm="searchConfirm(2)" :isFocus="FocusObj.Focus2"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="true" :btnTitle="$t('收货')" @click="save(item)">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" 
					:key="v.key" 
					:type="v.type" 
					:title="v.text" 
					v-model="item[v.key]"
					fontSize='14' 
					color='#000'
					@confirm="ArrangeTextConfirm(v)"
					:item='v'
					:inputIndex="inputIndex"
					:aa="index"
				/>
				</template>
			</detailCard>
		</scroll-view>
		
		
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		
		
		<u-popup v-model="popupshow2" mode="center" border-radius="20" :mask-close-able="false" :closeable="true" width="80%">
			<view class="popupshow">
				<ArrangeText type="textArea" :title="$t('备注')"  v-model="value3" fontSize='14' />
				<u-button type="primary" @click="postdata">完成</u-button>
			</view>
		</u-popup>
		<u-toast ref="uToast" />
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				inputIndex:-1,
				popupshow2:false,
				dataobj:{},
				warehouseCode:"",
				params: {
					pageNo: 1,
					pageSize: 10
				},
				value1:'',
				value2:'',
				value3:'',
				FocusObj:{
					Focus1:true,
					Focus2:false,
				},
				Domlist:[{
						text:'计划单号',
						key:'query06',
						type:'text',
					},{
						text:'包材编码',
						key:'query02',
						type:'text',
					},{
						text:'包材名称',
						key:'query03',
						type:'text',
					},{
						text:'单位',
						key:'query07',
						type:'text',
					},{
						text:'计划数量',
						key:'query04',
						type:'text',
					},{
						text:'实际数量',
						key:'query05',
						type:'input',
						index:0
					}
				],
				data:[],
			};
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		methods: {
			empty(){
				this.data = []
				this.value3 = ""
				this.value2 = ""
				this.popupshow2 = false
				this.dataobj = {}
			},
			save(e){
				this.dataobj = e
				if(Number(e.query05)  == Number(e.query04)){
					this.postdata(e)
				}else{
					let that =this
					this.$refs.uniModel.open({
						title:'提示',
						content:'实际数量和计划数量不符，是否继续收货',
						success(e) {
							if(e.confirm){
								that.popupshow2 = true
							}
						},
						cancel(){
							that.dataobj = {}
						}
					})
				}
			},
			postdata(e){
				if(!e){
					if(!this.value3) return this.$refs.uToast.show({title: '请输入备注',type: 'error'})
				}
				let whno = "";
				if(this.warehouseCode == "PMZ"){
				  whno = "A001";
				}else if(this.warehouseCode == "PMP"){
				  whno = "A003";
				}else if(this.warehouseCode == "PMC"){
				  whno = "A002";
				}
				let data = {
					params:{
						query02:whno,
						query03:this.dataobj.query02,
					}
				}
				let str = ''
				if(this.dataobj.query09 == 'BCQXRK'){
					data.params.listType = 'SX_QINGXI_KUCUN'
					str = '清洗'
				}else if(this.dataobj.query09 == 'BCFXRK'){
					data.params.listType = 'SX_FANXIU_KUCUN'
					str = '维修'
				}else{
					this.postdata2()
					return
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						let obj = res.data.result.records[0]
						if(Number(obj.query02)  >= Number(this.dataobj.query05)){
							this.postdata2()
						}else{
							this.$refs.uToast.show({title: str + '数量为 ' + obj.query02+ '，超过收货数量',type: 'error'})
						}
					}else{
						this.$refs.uToast.show({title: str + '数量为 ' + obj.query02+ '，超过收货数量',type: 'error'})
					}
				})
			},
			postdata2(){
				uni.showLoading({title: '请稍后',mask: true});
				let arr = []
				let data = {
					listType:"SXbaocairuku",// 操作类型
					query02:this.warehouseCode,// 仓库
					query03:this.dataobj.query06,// 计划单号
					query04:this.dataobj.query02,// 包材编码
					query05:this.dataobj.query05,// 实际数量
					query06:this.value3,// 备注
					query07:this.dataobj.query08,// 备注
				}
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.empty()
						this.resetFocus("Focus2")
					}
				})
			},
		  // 搜索框回车事件
		  searchConfirm(e) {
			  if(e == 1){
				  if(!this.value1) return this.$refs.uToast.show({title: '请扫描请扫描收货单号',type: 'error'})
				  this.resetFocus("Focus2")
			  }else if(e == 2){
				  if(!this.value1) return this.$refs.uToast.show({title: '请扫描请扫描收货单号',type: 'error'})
				  if(!this.value2) return this.$refs.uToast.show({title: '请扫描请扫描收货单号',type: 'error'})
				  let whno = "";
				  // 先写死在这边  后面再想办法做成活的
				  if(this.warehouseCode == "PMZ"){
					  whno = "A001";
				  }else if(this.warehouseCode == "PMP"){
					  whno = "A003";
				  }else if(this.warehouseCode == "PMC"){
					  whno = "A002";
				  }
				  let data = {
				  	params:{
				  		listType:'SXbaocairuku',
				  		query02:whno,
				  		query03:this.value1,
				  		query04:this.value2,
				  	}
				  }
				  this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
				  	this.data = res.data.result.records
					this.inputIndex = 0
				  })
			  }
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
		  }
	}
</script>

<style lang="less" scoped>
.content{
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;
		.pageList {
			overflow: hidden;
			flex: 1;
			.title{
				font-size: 20px;
				color:var(--primary-color) ;
			}
		}
		
		.popupshow{
			background: #fff;
			padding: 20px;
			border-radius: 20rpx;
			overflow: hidden;
		}
	}
</style>
