<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="序列号分箱"></titleBar>
		<search v-model="value" placeholder="请扫描序列号" @confirm="searchConfirm" :isFocus="FocusObj.Focus1"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="true" :btnTitle="$t('称重完成')" @click="save(item)">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" 
					:key="v.key" 
					:type="v.type" 
					:title="v.text" 
					v-model="item[v.key]"
					fontSize='14' 
					color='#000'
					@confirm="ArrangeTextConfirm(v,item,index)"
					:inputIndex="inputIndex"
					:item='v'
					:aa="index"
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
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				inputIndex:-1,
				warehouseCode:"",
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:1, // 总页数
				status: 'more',
				value:'',
				FocusObj:{
					Focus1:true,
					Focus2:false,
				},
				Domlist:[{
						text:'物料',
						key:'query03',
						type:'text',
					},{
						text:'序列号',
						key:'query01',
						type:'text',
					},{
						text:'数量',
						key:'query04',
						type:'text',
					},{
						text:'分箱码1',
						key:'query29',
						type:'input',
						index:0
					},{
						text:'分箱码2',
						key:'query30',
						type:'input',
						index:1
					}
				],
				data:[],
			};
		},
		onShow(){
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		methods: {
			empty(){
				this.data = []
				this.value = ""
				this.resetFocus("Focus1")
			},
			save(e){
				if(!e.query30)  return this.$refs.uToast.show({title: '重量不能为空',type: 'error'})
				uni.showLoading({title: '请稍后',mask: true});
				let arr = []
				let obj1 = utils.decode(e.query29)
				let obj = utils.decode(e.query30)
				let data = {
					listType:"sxxuliehaofenxiang",// 操作类型
					query02:this.warehouseCode,// 仓库
					query03:e.query03,// 物料
					query04:e.query01,// 源序列号
					query05:obj1.query02,// 新序列号1
					query06:Number(obj1.query03),// 新数量1
					query07:obj.query02,// 新序列号2
					query08:Number(obj.query03) ,// 新数量2
				}
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.empty()
					}
				})
			},
		  // 搜索框回车事件
		  searchConfirm(e) {
			if(!this.value) return this.$refs.uToast.show({title: '请扫描序列号',type: 'error'})
			let obj = utils.decode(this.value)
			let data = {
				params:{
					listType:'lihuochaxxuliehao',
					query02:this.warehouseCode,
					query03:obj.query02,
					query05:'SXGaoJiaQu',
					query07:obj.query01,
				}
			}
			this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
				this.inputIndex = 0
				this.data = res.data.result.records
			})
		  },
		  // 列表卡片中输入框的回车事件
		  ArrangeTextConfirm(e,v,i) {
			  if(!v.query29) return this.$refs.uToast.show({title: '请扫描分箱码1',type: 'error'})
			  if(e.key == 'query29'){
				  let obj = utils.decode(v.query29)
				  if(obj.query01 != v.query03){
					  this.inputIndex = 1
					  this.$nextTick(()=>{
						  this.inputIndex = 0
					  })
					  this.data[i].query29 = ""
					  return this.$refs.uToast.show({title: '物料不匹配',type: 'error'})
				  }
				  if(obj.query02 == v.query01){
					  this.inputIndex = 1
					  this.$nextTick(()=>{
						  this.inputIndex = 0
					  })
					  this.data[i].query29 = ""
				  	return this.$refs.uToast.show({title: '序列号跟库存中序列号一致，请重新扫描',type: 'error'})
				  }
				  if(Number(obj.query03)  >= Number(v.query04)){
					  this.inputIndex = 1
					  this.$nextTick(()=>{
					  	this.inputIndex = 0
					  })
					  this.data[i].query29 = ""
				  	return this.$refs.uToast.show({title: '数量需小于库存数量',type: 'error'})
				  }
				  this.inputIndex = 0
				  this.$nextTick(()=>{
					  this.inputIndex = 1
				  })
			  }else{
				  if(!v.query30) return this.$refs.uToast.show({title: '请扫描分箱码2',type: 'error'})
				  let obj1 = utils.decode(v.query29)
				  let obj = utils.decode(v.query30)
				  if(obj.query01 != v.query03){
					  this.inputIndex = 0
					  this.$nextTick(()=>{
						  this.inputIndex = 1
					  })
					  this.data[i].query30 = ""
					  return this.$refs.uToast.show({title: '物料不匹配',type: 'error'})
				  }
				  if(obj.query02 == v.query01){
				  	this.inputIndex = 0
				  	this.$nextTick(()=>{
				  		this.inputIndex = 1
				  	})
				  	this.data[i].query30 = ""
				  	return this.$refs.uToast.show({title: '序列号跟库存中序列号一致，请重新扫描',type: 'error'})
				  }
				  let uit = Number(obj.query03) +  Number(obj1.query03) 
				  if(Number(uit)  != Number(v.query04)){
				  	this.inputIndex = 0
				  	this.$nextTick(()=>{
				  		this.inputIndex = 1
				  	})
				  	this.data[i].query30 = ""
				  	return this.$refs.uToast.show({title: '数量=分箱码1+分箱码2',type: 'error'})
				  }
			  }
		  },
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
		
	}
</style>
