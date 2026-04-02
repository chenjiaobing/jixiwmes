<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="理货"></titleBar>
		<search v-model="value" placeholder="请扫描源叉板" @confirm="searchConfirm" :isFocus="FocusObj.Focus1"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" 
					:key="v.key" 
					:type="v.type" 
					:title="v.text" 
					v-model="item[v.key]"
					fontSize='14' 
					color='#000'
					@confirm="ArrangeTextConfirm(v)"
					:inputIndex="inputIndex"
					:item='v'
					:aa="index"
				/>
				<ArrangeText 
					v-if="isBF"
					type="input"
					title="序列号" 
					v-model="query0222"
					fontSize='14' 
					color='#000'
					@change="changeInput"
					:inputIndex="inputIndex"
					:item="{
						text:'序列号',
						key:'query21',
						type:'input',
						index:1
					}"
					:aa="index"
				/>
				</template>
				<template slot="btn">
					<!--  -->
					<text v-if="isBF && warehouseCode == 'PMZ'">获取SN<u-switch size="30" v-model="checked" ></u-switch></text>	
					<u-button type="primary" @click="save(item)" size="medium">{{isBF?'完成':'确认理货'}}</u-button>
				</template>
			</detailCard>
			
			<!-- <view class="itemText"  v-for="(v,i) in XLHlist" >
				<ArrangeText :key="i" type="text" :title="$t('序列号')"
					:value="v" fontSize='14' />
			</view> -->
			
			<view class="ominfolistClass" v-if="ominfolist.length != 0">
				<view class="ominfolistClass_title">
					<view class="jiz">机种</view>
					<view class="">已扫</view>
				</view>
				<view class="ominfolistClass_boy" v-for="(v,i) in ominfolist" :key="i">
					<view class="jiz">{{v.query01}}</view>
					<view class="">{{v.count}}</view>
				</view>
			</view>
			
			<view class="" style="flex:1;" v-else>
				<u-empty  mode="list" ></u-empty>
			</view>
			
			
			
		</scroll-view>
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		<u-modal 
			v-model="show" 
			content="是否整板移动？" 
			:showCancelButton="true"
			confirm-text="是"
			cancel-text="否"
			cancel-color="#18b566"
			@confirm="modalConfirm"
			@cancel="modalCancel"
		>
		</u-modal>
		<u-popup v-model="popupshow" width="80%" mode="center" border-radius="20" :mask-close-able="false" :closeable="true">
			<view class="popupshow">
				<view class="" style="display: flex;width: 100%;margin-bottom: 20rpx;">
					<view class="">打印机</view>
					<view class="formItemBody2"  :style="{color:value2.label?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
						{{value2.label?value2.label:$t('请选择')}}
					</view>
				</view>
				<u-button type="primary" @click="print2">完成</u-button>
			</view>
		</u-popup>
		
		<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				checked:false,
				uSelectShow:false,
				popupshow:false,
				inputIndex:-1,
				warehouseCode:"",
				params: {
					pageNo: 1,
					pageSize: 10
				},
				show:false,
				isBF:false,
				value:'',
				value2:{},
				FocusObj:{
					Focus1:true
				},
				Domlist:[
					{
						text:'叉板铭板',
						key:'query34',
						type:'text',
					},{
						text:'数量',
						key:'query04',
						type:'text',
					},{
						text:'机种',
						key:'query05',
						type:'text',
					},{
						text:'目标叉板',
						key:'query20',
						type:'input',
						index:0
					}
				],
				data:[],
				XLHlist:[],
				ominfolist:[],
				selectkey:"",
				uSelectList:[],
				ominfolist2:[],
				oldScanEquip:'',
				query0222:"",
				CYXlhList:[]
			};
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			if(uni.getStorageSync("SX_DAYIN_JI")){
				this.value2 = uni.getStorageSync("SX_DAYIN_JI")
			}
		},
		methods: {
			getSn(e){
				let utie = -1
				this.ominfolist.map((item,index)=>{
					if(e.query01 == item.query01 && item.count > 0){
						utie =  item.query01
					}
				})
				if(utie != -1){
					this.music.error()
					return uni.showToast({title:"扫描物料数量不为空,请关闭开关再扫描",icon: 'none', duration: 2000})
				}
				let xb = this.value
				if(this.warehouseCode == 'PMZ' && this.value.substring(0,2) != '88'){
					xb = this.setVALUE()
				}
				let data = {
					params: {
						listType: 'sx_lihuo_get_sn',
						query02: xb,
						query03: e.query01,
						query04: this.warehouseCode,
					}
				}
				uni.showLoading({title: '请稍后,正在叉板中：'+e.query01 +"的序列号",mask: true});
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if (res.data.success) {
						uni.showToast({title:res.data.message,icon: 'none'})
						res.data.result.records.map((item,index)=>{
							let obj2 = {query01:item.query02,query02:item.query03,query03:item.query05} 
							this.XLHlist.push({...obj2})
							this.ominfolist2.push({...obj2,count:1})
						})
						this.jisuan([...this.ominfolist2])
						this.checked = false
						this.music.success()
					}else{
						this.music.error()
						uni.showToast({title:"未查询到序列号",icon: 'none', duration: 2000})
					}
				})
			},
			changeInput(e){
				setTimeout(() => {
					this.query0222 = "";
					this.inputIndex = 0
					this.$nextTick(()=>{
						this.inputIndex = 1
					})
				}, 10);
				if ((e.length - this.oldScanEquip.length) > 2) { 
					let value = e
					this.ces(value)
					this.oldScanEquip = ""
				} else {
					this.oldScanEquip = e 
				}
			},
			ces(e){
				let obj = utils.decode(e)
				if(!obj.query01 || !obj.query02){
				   this.music.error()
				   return uni.showToast({title: "序列号解析失败，请确认" ,icon: 'none'})
				} 
				if(this.checked){
					this.getSn(obj)
					return
				}
				
				let sjdk = -1
				this.ominfolist2.map((item,index)=>{
				    if(item.query01 == obj.query01 && item.query02 == obj.query02){
					   sjdk = item.query01
				    }
				})
				if(sjdk != -1){
					this.music.error()
					return uni.showToast({title: "扫描重复" ,icon: 'none'})
				}
				
				let itr = -1
				for (var i = 0; i < this.CYXlhList.length; i++) {
					let item = this.CYXlhList[i]
					if(item.query01 == obj.query01 && item.query02 == obj.query02){
						itr = item
					}
				}
				if(itr == -1){
					this.music.error()
					uni.showToast({title:"找不到序列号" + e,icon: 'none'})

				}else{
					this.music.success()
					this.XLHlist.push({...obj})
					this.ominfolist2.push({...obj,count:1})
					this.jisuan([...this.ominfolist2])
				}
			},
			SX_LH_XLH(str){
				let data = {
					params: {
						listType: 'SX_LH_XLH',
						query02: this.warehouseCode,
						query03: str,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if (res.data.success) {
						this.CYXlhList = res.data.result.records
					}
				})
			},
			// 点击库位属性和打印机选择框
			uInputClick2(e){
				this.selectkey = e
				this.$http.get('/sys/dict/getDictItems/' + e).then(res => {
					if (res.data.result.length > 0) {
						if(e == 'SX_KUWEI_SHUXING'){
							let arr = []
							res.data.result.map(item=>{
								if(item.text == this.warehouseCode){
									arr.push({value: item.value, label: item.value })
								}
							})
							this.uSelectList = arr
						}else{
							let arr = []
							res.data.result.map(item=>{
								arr.push({value: item.value, label: item.text })
							})
							console.log(arr);
							this.uSelectList = arr
						}
						this.uSelectShow = true
					}
				})
			},
			selectConfirm(e){
				if(this.selectkey == "SX_DAYIN_JI"){
					uni.setStorageSync('SX_DAYIN_JI', e[0]);
					this.value2 = e[0]
				}
			},
			// 整板移动调用事件
			modalConfirm(){
				if(!this.value) return uni.showToast({title: "请扫描源叉板！" ,icon: 'none'})
				if(!this.data[0].query20){
					let that = this
					this.$refs.uniModel.open({
						title:'提示',
						content:"目标叉板为空，是否确认理货?",
						success(e) {
							if(e.confirm){
								that.popupshow = true
							}
						}
					})
				}else{
					this.modalConfirm2()
				}
			},
			modalConfirm2(){
				let xb = this.value
				if(this.warehouseCode == 'PMZ' && this.value.substring(0,2) != '88'){
					xb = this.setVALUE()
				}
				let data = {
					listType:"SXliHuoBaoCun",// 操作类型
					query01:"SXliHuoBaoCun", // 操作类型
					query02:xb,// 源叉板
					query03:this.data[0].query20,// 新叉板
					query05:"",// 源叉板的上架任务单号
					query06:this.warehouseCode,// 仓库
					query07:this.value2.value,// 仓库
				}
				if(this.isBF){
					let arr = []
					this.XLHlist.map(item=>{
						arr.push(item.query01 + '-_' + item.query02)
					})
					data.query04 = arr.join(",")
				}
				console.log(data);
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.resetFocus('Focus1')
						this.empty()
					}
				})
			},
			empty(){
				this.data = []
				this.XLHlist = []
				this.value = ""
				this.isBF = false
				this.uSelectShow = false
				this.popupshow = false
				this.Domlist = [
					{
						text:'叉板铭板',
						key:'query34',
						type:'text',
					},{
						text:'数量',
						key:'query04',
						type:'text',
					},{
						text:'目标叉板',
						key:'query20',
						type:'input',
						index:0
					}
				]
			},
			resetFocus(e){
				for(let key in this.FocusObj){
					this.FocusObj[key] = false
				}
				this.$nextTick(()=>{
					this.FocusObj[e] = true
				})
			},
			// 部分移动调用事件
			modalCancel(){
				if(this.warehouseCode != 'PMZ' && this.value.substring(0,2) != '99'){
					return uni.showToast({title: "端数不可以扫描序列号理货，请确认" ,icon: 'none', duration: 3000})
				}
				// this.Domlist = [
				// 	{
				// 		text:'叉板铭板',
				// 		key:'query34',
				// 		type:'text',
				// 	},{
				// 		text:'数量',
				// 		key:'query04',
				// 		type:'text',
				// 	},{
				// 		text:'目标叉板',
				// 		key:'query20',
				// 		type:'input',
				// 		index:0
				// 	},{
				// 		text:'序列号',
				// 		key:'query21',
				// 		type:'input',
				// 		index:1
				// 	}
				// ]
				this.isBF = true
			  this.inputIndex = 0
			  this.$nextTick(()=>{
				  this.inputIndex = 1
			  })
			},
			setVALUE(){
				let a = this.value.split("|");
				let b = a[1].split("->");
				return b[0]
			},
			loadData(e){
				if(e == 1){
					this.data = []
				}
				let xb = this.value
				if(this.warehouseCode == 'PMZ' && this.value.substring(0,2) != '88'){
					xb = this.setVALUE()
				}
				let data = {
					params:{
						listType:'SXshangjia',
						query02:this.warehouseCode,
						query03:xb,
						...this.params
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						if(this.value.substring(0,2) == '00'){
							 return uni.showToast({title: "满板不允许理货" ,icon: 'none'})
						}else{
							this.inputIndex = 0
							res.data.result.records.map(item=>{
								item.query34 = utils.BoardNumberAnalysis(item.query02)
							})
							this.data = [...this.data,...res.data.result.records]	
							this.SX_LH_XLH(xb)
						}
					}
					uni.showToast({title:res.data.message ,icon: 'none'})
				})
			},
			print(e){
				this.popupshow = true
			},
			print2(){
				if(!this.value2.value) return uni.showToast({title: "请选择打印机" ,icon: 'none'})
				this.modalConfirm2()
				// let data = {
				// 	listType:"SXPBDYchabanbiaoq", // 操作类型
				// 	query02:this.warehouseCode,
				// 	query03:"",
				// 	query05:this.value2.value,
				// 	query06:"lihuo",
				// }
				// uni.showLoading({title: '请稍后',mask: true});
				// this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
				// 	uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
				// 	if(res1.data.success) {
				// 		this.popupshow = false
				// 	}
				// })
			},
		  // 搜索框回车事件
		  searchConfirm(e) {
			  this.params.pageNo = 1
			  if(!this.value){
				return uni.showToast({title: "请扫描叉板！" ,icon: 'none'})
			  }
			  this.loadData(1)
		  },
		  // 列表卡片中输入框的回车事件
		  ArrangeTextConfirm(e) {
			  if(e.key == "query21"){
				  let obj = utils.decode(this.data[0][e.key])
				  if(!obj.query01 || !obj.query02){
					  this.data[0][e.key] = ''
					  return uni.showToast({title: "序列号解析失败，请确认" ,icon: 'none'})
				  } 
				  let xb = this.value
				  if(this.warehouseCode == 'PMZ' && this.value.substring(0,2) != '88'){
				  	xb = this.setVALUE()
				  }
				  
				  let sjdk = -1
				  this.ominfolist2.map((item,index)=>{
					  if(item.query01 == obj.query01 && item.query02 == obj.query02){
						  sjdk = item.query01
					  }
				  })
				  if(sjdk != -1){
					  this.data[0][e.key] = ''
					  this.inputIndex = 0
					  this.$nextTick(()=>{
					  	this.inputIndex = 1
					  })
					  return uni.showToast({title: "扫描重复" ,icon: 'none'})
				  }
				  
				  let data = {
				  	params:{
				  		listType:'lihuochaxxuliehao2',
				  		query02:this.warehouseCode,
				  		query03:obj.query02,
				  		query04:xb,
				  		query05:'SXDaiShangJiaQu',
						query07:obj.query01,
				  	}
				  }
				  this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					  if(res.data.success) {
						  this.inputIndex = 0
						  this.$nextTick(()=>{
							  this.inputIndex = 1
						  })
						  this.data[0][e.key] = ''
						  this.XLHlist.push({...obj})
						  this.ominfolist2.push({...obj,count:1})
						  this.jisuan([...this.ominfolist2])
					  }else{
						  this.inputIndex = 0
						  this.$nextTick(()=>{
							  this.inputIndex = 1
						  })
						  this.data[0][e.key] = ''
						return uni.showToast({title: "在叉板上查询不到此序列号信息！" ,icon: 'none'})
					  }
				  })
			  }else{
				  if(this.data[0][e.key] == this.value){
					  this.inputIndex = 1
					  this.$nextTick(()=>{
						  this.inputIndex = 0
					  })
						this.data[0][e.key] = ''
						return uni.showToast({title: "源和目标叉板不可以一样" ,icon: 'none'})
				  }
				  if(this.data[0][e.key].substring(0,2) != '99' && this.data[0][e.key].substring(0,2) != '88'){
					  this.inputIndex = 1
					  this.$nextTick(()=>{
					  	 this.inputIndex = 0
					  })
					this.data[0][e.key] = ''
				  	return uni.showToast({title: "叉板规则不符，请重新打印再理货" ,icon: 'none'})
				  }
			  }
		  },
		  jisuan(arr){
		  	let sumMap = arr.reduce((acc, cur) => {
		  	  if (!acc[cur.query01]) {
		  	    acc[cur.query01] = { query01: cur.query01, count: cur.count };
		  	  } else {
		  	    acc[cur.query01].count += cur.count;
		  	  }
		  	  return acc;
		  	}, {});
		  	// 将结果转化为数组并去重
		  	let resultArr = Array.from(new Set(Object.values(sumMap)));
		  	this.ominfolist = resultArr
		  },
		  // 确认理货事件
		  save(e){
			  if(this.isBF){
				if(this.XLHlist.length == 0) return uni.showToast({title: "请扫描序列号" ,icon: 'none'})
			  	this.modalConfirm()
			  }else{
				  if(e.query20){
					  if(e.query20.substring(0,2) == '00'){
						 return uni.showToast({title: "满板不允许理货" ,icon: 'none'})
					  }
					  if(e.query20.substring(0,2) != '99' && e.query20.substring(0,2) != '88'){
					  	return uni.showToast({title: "叉板规则不符，请重新打印再理货" ,icon: 'none'})
					  }
					  if(e.query20 != this.value){
						  this.show = true
					  }else{
						  return uni.showToast({title: "源叉板和目标叉板不可以一样！" ,icon: 'none'})
					  }
				  }else{
					this.show = true
				  	// return uni.showToast({title: "请扫描目标叉板！" ,icon: 'none'})
				  }
			  }
		  },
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
		justify-content: center;
		flex-direction: column;
		/deep/ .u-form-item{
			padding: 2rpx 0;
		}	
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
		.pageList {
			overflow: hidden;
			flex: 1;
			.itemText{
				width: 90%;
				padding: 5rpx 10rpx;
				border-radius: 20rpx;
				border: 1px solid #42b983;
				background: rgba(66,185,131,0.1);
				margin: 0 auto;
				margin-top: 10rpx;
			}
			.title{
				font-size: 20px;
				color:var(--primary-color) ;
			}
			.btn{
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: space-around;
			}
		}
		
		.popupshow{
			width: 90%;
			background: #fff;
			padding: 30px 20px 10px 20px;
			border-radius: 20rpx;
			overflow: hidden;
			.formItemBody2{
				flex: 1;
				margin-left: 10rpx;
			}
		}
		.ominfolistClass{
			width: 90%;
			flex: 1;
			margin: 0 auto;
			margin-top: 10rpx;
			.ominfolistClass_title{
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: space-around;
				.jiz{
					width: 50%;
				}
				view{
					height: 50rpx;
					width: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
					border-top:1rpx solid #333;
					border-left: 1rpx solid #333;
				}
				border-right: 1rpx solid #333;
			}
			.ominfolistClass_boy{
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: space-around;
				border-right: 1rpx solid #333;
				.jiz{
					width: 50%;
				}
				view{
					border-top:1rpx solid #333;
					border-left: 1rpx solid #333;
					height: 50rpx;
					width: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
				}
				&:last-child{
					border-bottom: 1rpx solid #333;
				}
			}
		}
	}
</style>
