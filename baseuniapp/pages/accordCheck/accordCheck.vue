<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('盘点')"></titleBar>
			<u-form  ref="uForm" class="Uform">
				<u-form-item label="仓位" label-width='200' prop="query2">
					<u-input v-model="value1" :placeholder="$t('请输入扫描仓位查询')" :focus="FocusObj.Focus1" @confirm="getPdData(1)" />
				</u-form-item>
				<u-form-item label="托盘" label-width='200' prop="query1" >
					<u-input v-model="value2" :placeholder="$t('请输入扫描托盘号查询')" :focus="FocusObj.Focus2" @confirm="getPdData(2)"/>
				</u-form-item>
				<u-form-item label="物料" v-if="WhConf.attr2  == 1 || WhConf.attr3  == 1" label-width='200' prop="query1" >
					<u-input v-model="value3" :placeholder="$t('请输入扫描物料')" :focus="FocusObj.Focus3" @confirm="getPdData(3)"/>
				</u-form-item>
				
				<view class="" style="margin-top: 20rpx;justify-content: fn;width: 100%;">
					<u-button type="primary" @click="postdata" v-if="this.WhConf.attr2 == '1'">完成盘点</u-button>
				</view>
			</u-form>
		<view class="hint"v-if="data.length !=0 && this.WhConf.attr3 == '1'"><text>已扫箱数：{{XLHlist.length}}</text>  <text>已扫数量：{{dataTotality}}</text></view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30">
			<detailCard 
				v-for="(item,index) in data" 
				:key="index"  
				:hasBtn="isbut" 
				:btnTitle="$t('盘点完成')" 
				:hasTab="true"
				:pdType="$t('盘点')"
				:bgColor="'#00a7f6'"
				:data="item"
				@click="ConfirmPanDian(item,index)"
			>
				<template slot="content">
					<ArrangeText type="text" title="托盘号" v-model="item.query02"></ArrangeText>
					<ArrangeText type="text" title="货品编码" v-model="item.query08"></ArrangeText>
					<ArrangeText 
						:item="{index:0,key:'query26'}" 
						:inputIndex="inputIndex" 
						:aa="index" 
						v-if="WhConf.attr2  == 1" 
						type="inputNumber" 
						title="盘点数量" 
						v-model="item.query26"
						@confirm="ArrangeTextConfirm2(item,index)"
						>
					</ArrangeText>
					<ArrangeText  
						v-if="WhConf.attr3  == 1"
						:inputIndex="inputIndex"
						:item="{index:0,key:'SN'}"
						:aa="index"
						type="input" 
						title="序列号" 
						v-model="item.SN"
						@confirm="ArrangeTextConfirm(item,index)"
						>
					</ArrangeText>
				</template>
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
	import utils from "@/utils/utils.js"
	export default {
		data() {
			return {
				isbut:true,
				FocusObj:{
					Focus1:true,
					Focus2:false,
					Focus3:false,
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
				WhConf:{},
				CWConf:{},
				CWKC:[]
			}
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			this.getWhConf()
		},
		methods:{
			ArrangeTextConfirm2(){
				this.resetFocus("Focus3")
			},
			getCW(){
				let data = {
					params:{
						binNo: this.value1,
						warehouseCode: this.warehouseCode
					}
				}
				this.$http.get('/base/baseBin/list',data).then(res => {
					if(res.data.success) {
						this.CWConf = res.data.result.records[0]
					}else{
						uni.showToast({title: "查询不到此仓位" ,icon: 'none'})
						this.resetFocus("Focus1")
						this.value1 = ""

					}
				})
			},
			getCWKC(){
				let data = {
					params:{
						storageCode: this.value1,
						warehouseCode: this.warehouseCode
					}
				}
				this.$http.get('/busi/busiStock/getStockWvListPage',data).then(res => {
					if(res.data.success) {
						this.CWKC = res.data.result.records
					}else{
						uni.showToast({title: "此仓位查询不到货物" ,icon: 'none'})
						this.resetFocus("Focus1")
						this.value1 = ""

					}
				})
			},
			getWhConf(){
				let data = {
					params:{
						warehouseCode:this.warehouseCode,
					}
				}
				this.$http.get('/wmsConfig/confChkUnit/list',data).then(res => {
					this.WhConf = res.data.result.records[0]
				})
			},
			getPdData(e){
				if(!this.value1){
					return uni.showToast({title: "请输入扫描仓位" ,icon: 'none'})
				}
				if(e == 1){
					this.resetFocus("Focus2")
					this.value2 = ""
					this.value3 = ""
					this.data = []
					this.getCW()
					this.getCWKC()
					return
				}
				if(e == 2 && !this.value2){
					return uni.showToast({title: "请输入扫描托盘号" ,icon: 'none'})
				}
				if(this.WhConf.attr2  == 1 || this.WhConf.attr2  == 2){
					if(!this.value3){
						this.resetFocus("Focus3")
						return
					}
					if(e == 3 && !this.value3){
						return uni.showToast({title: "请扫描机种" ,icon: 'none'})
					}
				}
				
				let data = {
					params:{
						listType:"PD_kucunchaxun",
						query02:this.warehouseCode,
						query03:this.value2,
					}
				}
				if(this.value3){
					let obj = utils.decode(this.value3)
					data.params.query04 = obj.query01
					let isid = -1
					this.data.map(item=>{
						if(obj.query01 == item.query08){
							isid = obj.query01
						}
					})
					if(isid != -1){
						this.resetFocus("Focus3")
						this.value3 = ''
						this.music.error()
						return uni.showToast({title: isid + "：物料扫重复了" ,icon: 'none'})
					}
				}
				uni.showLoading({title: this.$t('加载中')})
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						uni.hideLoading()
						if(e == 3){
							this.data.unshift(...res.data.result.records)
							this.value3 = ""
							this.isbut = false
						}else{
							this.isbut = true
							this.data = res.data.result.records
						}
						this.inputIndex = -1
						this.$nextTick(()=>{
							this.inputIndex = 0
						})
						if(this.data.length != 0 && this.WhConf.attr1 == 1){
							if(this.WhConf.attr2 == 1 || this.WhConf.attr3 == 1){
								return uni.showToast({title: "配置出错，自动确认时请配置不输入数量和不扫描序列号",icon: 'none'})
							}
							this.ConfirmPanDian(this.data[0])
						}
					}else{
						uni.showToast({title: "查询不到此库存",icon: 'none'})
					}
				})
			},
			postdata(index){
				if(!this.value1){
					return uni.showToast({title: "请输入扫描仓位" ,icon: 'none'})
				}
				let turi = -1
				this.data.map((item,index)=>{
					if(!item.query26){
						turi = item.query08
					}
					item.query25 = this.value1
				})
				if(turi != -1){
					this.music.error()
					return  uni.showToast({title:turi +  "数量为空" ,icon: 'none'})
				}
				let arr = []
				let arr2 = []
				this.data.map(item=>{
					arr.push(item.query08)
				})
				this.CWKC.map(item=>{
					arr2.push(item.materialCode)
				})
				let notInB = arr2.filter(item => !arr.includes(item));
				let that = this
				if(notInB.length > 0){
					this.music.error()
					uni.showToast({title:"缺少物料："+ notInB.join(',')   ,icon: 'none'})
					this.$refs.uniModel.open({
						title:'提示',
						content:'当前物料没有全部扫描，是否保存？',
						success(e) {
							if(e.confirm){
								that.baocunjiekou(this.data)
							}
						},
						cancel(e){}
					})
				}else{
					that.baocunjiekou(this.data)
				}
			},
			baocunjiekou(data){
				uni.showLoading({title: this.$t('请稍后'),mask: true});
				this.$http.post('/busi/busiPandianCmpre/checkActPanDian',data).then(res => {
					if (res.data.success) {
						if(this.CWConf.maxTray > 1){
							this.resetFocus("Focus2")
							this.value2 = ""
						}else{
							this.resetFocus("Focus1")
							this.value1 = ""
							this.value2 = ""
						}
						this.data = []
						this.XLHlist = []
						uni.showToast({ title:this.$t('操作成功'), icon: 'none'})
						this.music.success()
					} else {
						this.music.error()
						uni.showToast({ title:res.data.message, icon: 'none'})
					}
				})	
			},
			ConfirmPanDian(e,index){
				if(!this.value1){
					return uni.showToast({title: "请输入扫描仓位" ,icon: 'none'})
				}
				if(this.WhConf.attr2 == 1){
					if(!e.query26){
						return uni.showToast({title: "请输入数量" ,icon: 'none'})
					}
				}else{
					e.query26 = e.query05
				}
				if(this.WhConf.attr3 == 1){
					if(this.XLHlist.length == 0){
						return uni.showToast({title: "请扫描序列号" ,icon: 'none'})
					}
					e.query26 = this.dataTotality
				}
				e.query25 = this.value1
				uni.showLoading({title: this.$t('请稍后'),mask: true});
				this.$http.post('/busi/busiPandianCmpre/checkActPanDian',[e]).then(res => {
					if (res.data.success) {
						if(this.CWConf.maxTray > 1){
							this.resetFocus("Focus2")
							this.value2 = ""
						}else{
							if(this.WhConf.attr2 == 1){
								this.value3 = ""
								this.resetFocus("Focus3")
							}else{
								this.resetFocus("Focus1")
								this.value1 = ""
								this.value2 = ""
							}
						}
						this.data = []
						this.XLHlist = []
						uni.showToast({ title:this.$t('操作成功'), icon: 'none'})
						this.music.success()
					} else {
						if(index != null){
							this.data[index].query26 = ""
							this.inputIndex = -1
							this.$nextTick(()=>{
								this.inputIndex = 0
							})
						}
						this.music.error()
						uni.showToast({ title:res.data.message, icon: 'none'})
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
						  this.music.success()
					}else{
						 this.music.error()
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
