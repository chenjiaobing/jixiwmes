<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="下架"></titleBar>
		<u-form ref="uForm" class="Uform">
			<u-form-item label="拣货单" label-width='100' prop="query1" >
				<u-input v-model="form.query01" :placeholder="$t('请扫描拣货单/面单')" :focus="FocusObj.Focus1"  @confirm="searchConfirm(1)"/>
			</u-form-item>
			<u-form-item label="储位" label-width='100' prop="query1" >
				<u-input v-model="form.query02" :placeholder="$t('请扫描储位')" :focus="FocusObj.Focus2"  @confirm="searchConfirm(2)"/>
			</u-form-item>
			<u-form-item label="物料" label-width='100' prop="query1" >
				<u-input v-model="form.query03" :placeholder="$t('请扫描物料')" :focus="FocusObj.Focus3"  @confirm="searchConfirm(3)"/>
			</u-form-item>
			<u-form-item label="面单" label-width='100' prop="query1" >
				<u-input v-model="form.query04" :placeholder="$t('请扫描面单')" :focus="FocusObj.Focus4"  @confirm="searchConfirm(4)"/>
			</u-form-item>
		</u-form>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="true" :btnTitle="$t('下架')" @click="postdata(item)">
				<template slot="title">
					<view class="title" v-show="item.query08">{{$t('下架储位：')+ item.query08}}</view>
				</template>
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
		<u-toast ref="uToast" />
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				popupshow2:false,
				dataobj:{},
				warehouseCode:"",
				params: {
					pageNo: 1,
					pageSize: 10
				},
				form:{
					query01:"",
					query02:"",
					query03:"",
					query04:"",
				},
				FocusObj:{
					Focus1:true,
					Focus2:false,
					Focus3:false,
					Focus4:false,
					Focus5:false,
				},
				Domlist:[{
						text:'物料编码',
						key:'query01',
						type:'text',
					},{
						text:'物料名称',
						key:'query02',
						type:'text',
					},{
						text:'单位',
						key:'query03',
						type:'text',
					},{
						text:'入库批次',
						key:'query04',
						type:'text',
					},{
						text:'生产批次',
						key:'query05',
						type:'text',
					},{
						text:'下架数量',
						key:'query06',
						type:'text',
					},{
						text:'已拿数量',
						key:'query20',
						type:'inputNumber',
					},{
						text:'面单数量',
						key:'query07',
						type:'text',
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
			postdata(e){
				if ((e.query06 - e.query20) >0) return this.$refs.uToast.show({title: '下架数量与已拿数量不匹配',type: 'error'})
				if(!this.form.query01) return this.$refs.uToast.show({title: '请扫描拣货单号',type: 'error'})
			    if(!this.form.query02) return this.$refs.uToast.show({title: '请扫描储位',type: 'error'})
			    if(!this.form.query03) return this.$refs.uToast.show({title: '请扫描物料',type: 'error'})
			    if(!this.form.query04) return this.$refs.uToast.show({title: '请扫描面单',type: 'error'})
				let arr = []
				let data = {
					listType:"xiajia",// 操作类型
					query01:e.query10, // 单号
					query04:e.query01, // 物料件号
					query05:e.query02, // 物料名称
					query06:e.query08, // 原仓位
					query10:e.query04, // 入库批次号
					query11:e.query09, // 箱号
					query02:e.query11, // 供应商
					query30:'确认',
				}
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.empty();
						this.loadData(1);
						this.resetFocus("Focus2")
					}
				})
			},
		  // 搜索框回车事件
		  searchConfirm(e) {
			  if(!this.form.query01) return this.$refs.uToast.show({title: '请扫描拣货单号',type: 'error'})
			  if(e == 1){
				  this.resetFocus("Focus2")
			  }else if(e == 2){
				  if(!this.form.query02) return this.$refs.uToast.show({title: '请扫描储位',type: 'error'})
				  this.resetFocus("Focus3")
			  }else if(e == 3){
				  if(!this.form.query02) return this.$refs.uToast.show({title: '请扫描储位',type: 'error'})
				  if(!this.form.query03) return this.$refs.uToast.show({title: '请扫描物料',type: 'error'})
				  this.resetFocus("Focus4")
			  }else if(e == 4){
				  if(!this.form.query02) return this.$refs.uToast.show({title: '请扫描储位',type: 'error'})
				  if(!this.form.query03) return this.$refs.uToast.show({title: '请扫描物料',type: 'error'})
				  if(!this.form.query04) return this.$refs.uToast.show({title: '请扫描面单',type: 'error'})
			  }
			  this.loadData(1)
		  },
		  loadData(e){
			  if(e == 1){
			  	this.data = []	
			  }
			  let data = {
			  	params:{
			  		listType:'nbxiajia',
			  		query02:this.form.query01,
			  		query03:this.form.query02,
			  		query04:this.form.query03,
			  		query05:this.form.query04,
			  		...this.params
			  	}
			  }
			  this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
			  	if(res.data.success){
			  		this.data = [...this.data,...res.data.result.records]
			  	}else{
					if(this.form.query04){
						this.form.query04 = ""
						 this.resetFocus("Focus4")
						 this.loadData(1)
					}else if(this.form.query03){
						this.form.query03 = ""
						 this.resetFocus("Focus3")
						 this.loadData(1)
					}else if(this.form.query02){
						this.form.query02 = ""
						 this.resetFocus("Focus2")
						 this.loadData(1)
					}else if(this.form.query01){
						this.form.query01 = ""
						this.resetFocus("Focus1")
					}
				}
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
		.pageList {
			overflow: hidden;
			flex: 1;
			.title{
				font-size: 20px;
				color:var(--primary-color) ;
			}
		}
		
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
	}
</style>
