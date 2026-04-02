<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('下架退回-组托')">
			<template slot="right">
				<view class="" style="font-size: 12px;" @click="titleBarRightClick">{{$t('重新上架')}}</view>
			</template>
		</titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="系统柜号" label-width='200' prop="query1">
				<view 
					class="formItemBody" 
					:style="{color:form.query2?'#000':'#bbb'}"  
					@click="uInputClick(2)">
					{{form.query2?form.query2:$t('请选择系统柜号')}}
				</view>
			</u-form-item>
			<u-form-item label="交货单" label-width='200' prop="query2">
				<view
					class="formItemBody" 
					:style="{color:form.query3?'#000':'#bbb'}"  
					@click="uInputClick(3)">
					{{form.query3?form.query3:$t('请选择交货单')}}
				</view>
			</u-form-item>
			<u-form-item label="机种铭板" label-width='200' prop="query4">
				<input v-model="query0222" :focus="FocusObj.Focus1" :placeholder="$t('请扫描序列号')" @input="shuruScanCode"/>
				<!-- <u-input v-model="form.query1" :placeholder="$t('请扫描机种铭板')" :focus="FocusObj.Focus1" @confirm="ScanConfirm(1)"/> -->
			</u-form-item>
			
			<u-form-item label="" label-width='200' prop="query4">	
				<view class="" style="display: flex;width: 100%;">
					<!-- <view class="" style="display: flex;width: 40%;">
						<view class="">库位属性</view>
						<view class="formItemBody2"  :style="{color:form.query6?'#000':'#bbb'}" @click="uInputClick2('SX_KUWEI_SHUXING')">
							{{form.query6?form.query6:$t('请选择')}}
						</view>
					</view> -->
					<view class="" style="display: flex;width: 60%;">
						<view class="">打印机</view>
						<view class="formItemBody2"  :style="{color:form.query7.label?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
							{{form.query7.label?form.query7.label:$t('请选择')}}
						</view>
					</view>
				</view>
			</u-form-item>
			<view class="" style="margin-top: 20rpx;justify-content: fn;">
				<u-button type="primary" @click="save">退回组托</u-button>
			</view>
		</u-form>
		<view class="ominfolistClass" v-if="ominfolist.length != 0">
			<view class="ominfolistClass_title">
				<view class="jiz">机种</view>
				<view class="jiz">数量</view>
				<view class="">已扫</view>
			</view>
			<view class="ominfolistClass_boy" v-for="(v,i) in ominfolist" :key="i">
				<view class="jiz">{{v.query01}}</view>
				<view class="jiz">{{v.query03}}</view>
				<view class="" :style="{color:v.query03 == v.query04?'#F00':'#000'}">{{v.query04}}</view>
			</view>
		</view>
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
		<u-toast ref="uToast" />
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				ominfolist:[],
				warehouseCode:"",
				dataobj:{},
				uSelectList:[],
				uSelectShow:false,
				popupshow2:false,
				data:[],
				form:{
					query1:'',
					query2:'',
					query3:'',
					query4:'',
					query5:'',
					query6:'',
					query7:{},
				},
				FocusObj:{
					Focus1:false,
					Focus2:true,
					Focus3:false,
					Focus4:false
				},
				uSelectIndex:-1,
				query0222:'',
				oldScanEquip:'',
				XLHlist:[],
				CYXlhList:[]
			}
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			if(uni.getStorageSync("SX_DAYIN_JI")){
				this.form.query7 = uni.getStorageSync("SX_DAYIN_JI")
			}
		},
		methods: {
			shuruScanCode(e){
				setTimeout(() => {
					this.query0222 = "";
					this.resetFocus('Focus1')
				}, 10);
				if ((e.detail.value.length - this.oldScanEquip.length) > 2) { //pda扫描的是多个字符（3个以上），自己输入是一个一个(有可能会有2个)
					let value = e.detail.value
					this.ces(value)
					this.oldScanEquip = ""
				} else {
					this.oldScanEquip = e.detail.value 
				}
			},
			ces(value){
				if(!this.form.query2){
					uni.showToast({title: "请选择系统柜号",icon: 'none'})
					this.music.error()
					return 
				}  
				if(!this.form.query3){
					uni.showToast({title: "请选择交货单",icon: 'none'})
					this.music.error()
					return 
				} 
				let obj = utils.decode(value)
				
				
				let io = ""
				let io2= ""
				this.ominfolist.map(item=>{
					if(obj.query01 == item.query01){
						if(Number(item.query10)  == Number(item.query03)){
							io = value
						}
						io2 = obj.query01
					}
				})
				if(!io2){
					uni.showToast({title: "此交货单没有该物料",icon: 'none'})
					this.music.error()
					return 
				}
				if(io){
					uni.showToast({title: "此交货单" + io + '物料已全部扫描',icon: 'none'})
					this.music.error()
					return 
				}
				
				let ind = ''
				this.XLHlist.map(item=>{
					if(item.query02 == obj.query02 && item.query01 == obj.query01){
						ind = item.query02
					}
				})
				
				if(ind){
					uni.showToast({title:value + '重复',icon: 'none'})
					this.music.error()
					return 
				}
				
				// 查询当前扫码的序列号是否存在在当前插板
				let itr = -1
				for (var i = 0; i < this.CYXlhList.length; i++) {
					let item = this.CYXlhList[i]
					if(item.query02 == obj.query01 && item.query03 == obj.query02){
						itr = item
					}
				}
				if(itr == -1){
					this.music.error()
					uni.showToast({title:"未捆包机种找不到" + value,icon: 'none'})

				}else{
					this.XLHlist.push({...obj,query03:itr.query04,query04:itr.query05,query05:itr.query06})
					this.music.success()
					this.ominfolist.map(item=>{
						if(item.query01 == obj.query01){
							item.query10 = Number(item.query10) + 1
						}
					})
					this.jisuan()
				}
				
				
				
			},
			getJIEKUNOMInfo(e){
				let	data = {
					params:{
						listType:"SXdaikunbaorenw",
						query02:this.warehouseCode,
						query03:e,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					this.XLHlist = []
					let arr = JSON.parse( JSON.stringify(res.data.result.records))
					arr.map(item=>{
						item.query10 = 0
						item.query04 = 0
					})
					this.SX_XIAJIA_XLH(arr)
					this.ominfolist = arr
				})
			},
			uInputClick(e){
				this.uSelectIndex = e
				let data = {}
				if(e == 2){
					data = {
						params:{
							listType:"guihao_jipei_kunbao",
							query02:"jipei",
							query03:this.warehouseCode,
						}
					}
				}else if(e == 3){
					if(!this.form.query2) return this.$refs.uToast.show({title: '请先选择系统柜号',type: 'error',})
					data = {
						params:{
							listType:"kunbao_jiaohuodan",
							query02:this.form.query2,
							query03:this.warehouseCode,
						}
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.uSelectShow = true
						let arr = []
						if(e == 5){
							res.data.result.records.map(item=>{
								arr.push({ value: item.query03, label:  item.query03 })
							})
						}else{
							res.data.result.records.map(item=>{
								arr.push({ value: item.query01, label:  item.query01 })
							})
						}
						this.uSelectList = arr
						this.uSelectShow = true
					}else{
						this.$refs.uToast.show({title: '查询不到数据',type: 'error',})
					}
				})
			},
			jisuan(){
				this.ominfolist.map(item=>{
					let ids = 0
					this.XLHlist.map(v=>{
						if(item.query01 == v.query01){
							ids = Number(ids) + Number(v.query04) 
						}
					})
					item.query04 = ids
				})
			},
			save(){
				if(this.XLHlist.length == 0) return this.$refs.uToast.show({title: '请先扫描需要上架的序列号',type: 'error',})
				if(!this.form.query2) return this.$refs.uToast.show({title: '请选择柜号',type: 'error',})
				if(!this.form.query3) return this.$refs.uToast.show({title: '请选择交货单',type: 'error',})
				if(!this.form.query7.value) return this.$refs.uToast.show({title: '请扫描打印机',type: 'error',})
				let arr = []
				let arr2 = []
				this.XLHlist.map(item=>{
					arr.push(item.query01+"_-"+item.query02)
					if (!arr2.includes(item.query05)) {
						arr2.push(item.query05)
					}
				})
				
				let data = {
				  listType:"SXxiajiatuihui",// 操作类型
				  query02:this.warehouseCode,
				  query03:arr.join(','),
				  query05:arr2.join(','),
				  query07:this.form.query7.value,
				  query08:this.form.query3
				}
				
				console.log(data,'----');
				let that = this
				this.$refs.uniModel.open({
					title:'提示',
					content:'是否进行退回',
					success(e) {
						if(e.confirm){
							uni.showLoading({title: '请稍后',mask: true});
							that.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
								uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
								if(res1.data.success) {
									that.data = []
									that.form = {
										query1:'',
										query2:'',
										query3:'',
										query4:'',
										query5:'',
										query6:'',
										query7:{},
									}
									that.uSelectIndex = -1
									that.query0222 = ''
									that.oldScanEquip = ''
									that.XLHlist = []
									that.CYXlhList = []
									that.ominfolist = []
									that.resetFocus("Focus2")
								}
							})
						}
					}
				})
			},
			checkChange(){
				if(e.status) {
					this.checkedArr.push(e.item)
				}else{
					this.checkedArr.map((item,index)=>{
						if(item.query03 == e.item.query03){
							this.checkedArr.splice(index,1)
						}
					})
				}
			},
			// 下拉框选择后赋值
			selectConfirm(e) {
				if(this.selectkey == "SX_KUWEI_SHUXING"){
					this.form.query6 = e[0].value
				}else if(this.selectkey == "SX_DAYIN_JI"){
					uni.setStorageSync('SX_DAYIN_JI', e[0]);
					this.form.query7 = e[0]
				}else{
					this.form['query' + this.uSelectIndex] = e[0].value
					if(this.uSelectIndex == 2){
						// this.SX_XIAJIA_XLH(e[0].value)
					}else if(this.uSelectIndex == 3){
						this.getJIEKUNOMInfo(e[0].value)
					}
				}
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
			// 输入框光标聚焦
			resetFocus(e){
				for(let key in this.FocusObj){
					this.FocusObj[key] = false
				}
				this.$nextTick(()=>{
					this.FocusObj[e] = true
				})
			},
			ScanConfirm(e){
				if(!this.form.query1) return this.$refs.uToast.show({title: '请扫描机种铭板',type: 'error',})
				let obj = utils.decode(this.form.query1)
				let uit = -1
				this.data.map((item,index)=>{
					if(item.query01 == obj.query01 && item.query02 == obj.query02){
						uit = this.form.query1
					}
				})
				if(uit != -1){
					this.resetFocus('Focus1')
					this.$refs.uToast.show({title:this.form.query1 + '扫描重复',type: 'error',})
					this.form.query1 = '';
					return 
				}
				this.getxlhList(obj)
			},
			SX_XIAJIA_XLH(str){
				let ar1 = []
				str.map((item,index)=>{
					ar1.push(item.query09)
				})
				let data = {
					params: {
						listType: 'SX_XIAJIA_XLH2',
						query02: this.warehouseCode,
						// query03: ar1.join(","),
						query04: this.form.query2,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if (res.data.success) {
						this.CYXlhList = res.data.result.records
					}
				})
			},
			getxlhList(e){
				let data = {
					params:{
						listType:'SXkunbaojiechuxlh',
						query02:this.warehouseCode,
						query03:e.query01, // sku
						query04:e.query02, // 序列号
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.data.push({...e,count:e.query03?e.query03:1})
						this.jisuan()
					}else{
						this.$refs.uToast.show({title: '查询不到此机种铭板',type: 'error',})
					}
					this.form.query1 = '';
					this.resetFocus('Focus1')
				})
			},
			// 跳转退回上架
			titleBarRightClick(e){
				uni.navigateTo({
					url:"/pages/SXMD/reverse/GoBackPutIn"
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
		.Uform{
			width: 90%;
			.Uinput{
				::placeholder{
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
		.hint{
			width: 100%;
			padding-right: 20rpx;
			// font-size: 24rpx;
			color:  var(--primary-color);
			margin-bottom: 10rpx;
			margin-left: 10rpx;
		}
		.pageList2{
			width: 100%;
			flex: 1;
			overflow: hidden;
			margin-top: 20rpx;
			.itemText{
				width: 90%;
				padding: 20rpx 10rpx 10rpx 10rpx;
				border-radius: 20rpx;
				border: 1px solid #42b983;
				background: rgba(66,185,131,0.1);
				margin: 0 auto;
				margin-top: 10rpx;
				position: relative;
			}
		}
		.btn{
			width: 90%;
			bottom: 20rpx;
		}
		.popupshow{
			background: #fff;
			padding: 20px;
			padding-top: 30px;
			border-radius: 20rpx;
			overflow: hidden;
		}
		.hint{
			width: 100%;
			padding-right: 20rpx;
			font-size: 24rpx;
			color:  var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
		}.ominfolistClass{
			width: 90%;
			flex: 1;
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