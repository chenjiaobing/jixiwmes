<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('盘点')"></titleBar>
			<u-form  ref="uForm" class="Uform">
				<u-form-item label="仓位" label-width='200' prop="query2">
					<u-input v-model="value1" :placeholder="$t('请输入扫描仓位查询')" :focus="FocusObj.Focus1" @confirm="getDetails(1)" />
				</u-form-item>
				<u-form-item label="托盘" label-width='200' prop="query1" >
					<u-input v-model="value2" :placeholder="$t('请输入扫描托盘号查询')" :focus="FocusObj.Focus2" @confirm="getDetails(2)"/>
				</u-form-item>
			</u-form>
		<view class="hint"v-if="data.length !=0 && data[0].taskType != 'anpan'"><text>已扫箱数：{{XLHlist.length}}</text>  <text>已扫数量：{{dataTotality}}</text></view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard 
				v-for="(item,index) in data" 
				:key="index"  
				:title="item.query08" 
				:hasBtn="isbut" 
				:btnTitle="$t('盘点完成')" 
				:hasTab="true"
				:pdType="item.taskType == 'anpan'? $t('暗盘') : $t('SN')"
				:bgColor="item.taskType == 'anpan'? '#00a7f6' : ''"
				:data="item"
				@click="goComplete(item)"
			>
				<template slot="title">
					<view class="title" style="white-space:nowrap">
						{{$t('储位')}}：{{item.sourceStorage}}
					</view>
				</template>
				<template slot="content">
							<ArrangeText type="text" title="盘点单号" v-model="item.taskNo"></ArrangeText>
							<ArrangeText type="text" title="托盘号" v-model="item.imBatchNo"></ArrangeText>
							<ArrangeText type="text" title="货品编码" v-model="item.materialCode"></ArrangeText>
							<ArrangeText type="text" title="货品名称" v-model="item.materialName"></ArrangeText>
							<ArrangeText type="text" title="数量" v-model="item.taskNum" v-if="item.taskType == 'mingpan'"></ArrangeText>
							<ArrangeText :item="{index:0,key:'completeNum'}" :inputIndex="inputIndex" :aa="index" v-if="item.taskType == 'anpan' && warehouseCode == 'PMZ'" type="inputNumber" title="盘点数量" v-model="item.completeNum"></ArrangeText>
							<ArrangeText  
								v-if="item.taskType != 'anpan' && warehouseCode == 'PMZ'"
								:inputIndex="inputIndex"
								:item="{index:0,key:'SN'}"
								:aa="index"
								type="input" 
								title="序列号" 
								v-model="item.SN"
								@confirm="ArrangeTextConfirm(item,index)"
								>
							</ArrangeText>
					<!-- <ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' :isInteger='v.isInteger'/> -->
				</template>
				
				<!-- <template slot="rightBtn">	
					<view class="btnText"  style="color: red;">
						异常上报
					</view>	
				</template> -->
			</detailCard>
			
			<view class="itemText"  v-for="(v,i) in XLHlist" >
				<ArrangeText :key="i" type="text" :title="$t('序列号')"
					:value="v.query01" fontSize='14' />
			</view>
			
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
		
	<Ywatermark></Ywatermark>
	 <model ref='uniModel'></model>
	 </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				isbut:false,
				FocusObj:{
					Focus1:true,
					Focus2:false,
				},
				warehouseCode:'',
				dataTotality:0,
				inputIndex:-1,
				focus1: true,
				focus2:false,
				title: '',
				value1: '',
				value2: '',
				value3: '',
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:0, // 总页数
				status: 'more',
				data: [],
				XLHlist:[],
				Domlist:[{
					text:this.$t('盘点单号'),
					key:'taskNo',
					type:'text'
				},{
					text:this.$t('托盘号'),
					key:'stackNo',
					type:'text'
				},{
					text:this.$t('货品编码'),
					key:'materialCode',
					type:'text'
				},{
					text:this.$t('货品名称'),
					key:'materialName',
					type:'text'
				},{
					text:this.$t('数量'),
					key:'taskNum',
					type:'text'
				},{
					text:this.$t('盘点数量'),
					key:'completeNum',
					type:'text'
				}]
			}
		},
		onLoad:function(options){
			this.title = options.orderId

		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		methods:{
			// 输入框光标聚焦
			resetFocus(e){
				for(let key in this.FocusObj){
					this.FocusObj[key] = false
				}
				this.$nextTick(()=>{
					this.FocusObj[e] = true
				})
			},
			ArrangeTextConfirm(e,i){
				if(!e.SN) return  uni.showToast({title: "请扫描序列号！" ,icon: 'none'})
				let obj = utils.decode(e.SN)
				let data = {
					params:{
						listType:'lihuochaxxuliehao',
						query02:this.warehouseCode,
						query03:obj.query02,
						query04:e.stackNo,
						query07:obj.query01,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						  this.inputIndex = -1
						  this.$nextTick(()=>{
							  this.inputIndex = 0
						  })
						  this.data[i]['SN'] = ''
						  this.XLHlist.push({query01:obj.query02,query02:res.data.result.records[0].query04	})
						  this.jisuan(i)
					}else{
						  this.inputIndex = 0
						  this.$nextTick(()=>{
							  this.inputIndex = 1
						  })
						   return uni.showToast({title: "在叉板上查询不到此序列号信息！" ,icon: 'none'})
					}
				})
			},
			jisuan(i){
				console.log(i);
				let ind = 0;
				 this.XLHlist.map((item)=>{
					 ind = Number(ind) + Number(item.query02)
				 })
				 this.dataTotality = ind
				 this.data[i].completeNum = ind
			},
			qingkong(){
				this.warehouseCode = ''
				this.dataTotality = 0
				this.inputIndex = -1
				this.title =  ''
				// this.value1 =  ''
				this.value2 =  ''
				this.value3 =  ''
				this.params = {
					pageNo: 1,
					pageSize: 10
				}
				this.allNum = 0 // 总页数
				this.status =  'more'
				this.data =  []
				this.XLHlist = []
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
			
			getDetails(e) {
				this.isbut = false
				if(!this.value1){
					return uni.showToast({title: "请输入扫描仓位查询！" ,icon: 'none'})
				}
				if(e == 1) {
					this.resetFocus("Focus2")
					this.value2 = ""
				}else{
					if(e != 'scrollLower'){
						if(!this.value2){
							return uni.showToast({title: "请输入扫描托盘号查询！" ,icon: 'none'})
						}
					}
				}
				if(e == 1 || e == 2){this.params.pageNo = 1; this.data = [] }
				let data = {
					params:{
						qrcode:this.value1,
						imBatchNo:this.value2,
						taskNo:this.warehouseCode,
						query01:'wwc',
						...this.params
					}
				}
				 uni.showLoading({
				 	title: this.$t('加载中')
				 })
				 this.$http.get('/base/webGapi/scanPdQrcode',data).then(res => {
					 if(res.data.success) {
						uni.hideLoading()
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.inputIndex = 0
						this.status = "noMore"
						if(this.value2){
							this.isbut = true
						}
						if(this.data.length == 0){
							uni.showToast({title: "此仓位没有查询到盘点任务",icon: 'none'})
							this.value1 = ""
							this.resetFocus("Focus1")
						}
					 }
					 else{
						 uni.hideLoading()
					 	uni.showToast({
					 		title: "查询不到任务，请确认仓位和托盘是否正确或排查托盘是否属于扫描仓位",
					 		icon: 'none'
					 	})
					 }
					 
				})
			},
			goComplete(e) {
				console.log(e);
				if(this.warehouseCode != "PMZ"){
					e.completeNum = e.taskNum
				}
				if(e.completeNum) {
					e.chkBoxNum = '1'
					e.zeroBoxNum = '0'
					e.everyBoxNum = e.completeNum
					// e.taskNum = Number(e.completeNum) 
					let taht = this
					if(e.taskType == 'anpan'){
						this.$refs.uniModel.open({
							title:'提示',
							content:'是否确认收货数量一致?',
							success(ev) {
								if(ev.confirm){
									uni.showLoading({title: taht.$t('请稍后'),mask: true});
									taht.$http.post('/base/webPapi/pdFinish',e).then(res => {
										if (res.data.success) {
											uni.showToast({ title:taht.$t('操作成功'), icon: 'none'})
											taht.qingkong()
											taht.getDetails(1)
										} else {
											uni.showToast({ title:taht.$t('操作失败'), icon: 'none'})
										}
									})	
								}
							}
						})
					}else{
						this.$refs.uniModel.open({
							title:'提示',
							content:'是否盘点完成',
							success(ev) {
								if(ev.confirm){
									uni.showLoading({title: taht.$t('请稍后'),mask: true});
									taht.$http.post('/base/webPapi/pdFinish',e).then(res => {
										if (res.data.success) {
											uni.showToast({ title:taht.$t('操作成功'), icon: 'none'})
											taht.qingkong()
										} else {
											uni.showToast({ title:taht.$t('操作失败'), icon: 'none'})
										}
									})	
								}
							}
						})
					}
					
					
				} else {
					uni.showToast({ title:this.$t('盘点数量/序列号不能为空'), icon: 'none'})
				}
			},
			scrollLower() {
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				this.params.pageNo++
				this.getDetails('scrollLower')
			},
			
			
		}

	}
</script>

<style lang="less" scoped>
	.box {
		width: 100%;
		height:100vh;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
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
		.title {
			width: 50%;
			height: 50rpx;
			font-size: 35rpx;
			text-align: center;
			margin-bottom: 20rpx;
			// background-color: pink;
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
		}
		
		.hint{
			width: 100%;
			padding:0 20rpx;
			font-size: 32rpx;
			color:  var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
			display: flex;
			align-items: center;
			justify-content: space-between;
		}
	}
</style>
